# Technical Audit & Refactoring Roadmap — QuickRent Management BE

> **Vai trò đánh giá:** Tech Lead  
> **Phạm vi kiểm toán:** Toàn bộ cấu trúc thư mục, 141 file nguồn Java, 11 template Thymeleaf, cấu hình Spring Boot / Maven / Docker / TiDB Cloud trên nhánh `main` (`91d1d19`).  
> **Tech Stack hiện tại:** Java 21 · Spring Boot 3.5.3 · Spring Security 6 · Spring Data JPA (Hibernate 6.6) · MySQL 8 / TiDB Cloud · Nimbus JWT · MapStruct 1.6.3 · Lombok 1.18.38 · Thymeleaf · Cloudinary · Firebase Admin SDK · Google GenAI · Springdoc OpenAPI · Docker.

---

## Tóm tắt điều hành (Executive Summary)

Dự án đã có nền tảng nghiệp vụ phong phú (thuê đồ P2P, quản lý giao dịch & ảnh đối chứng, vận chuyển ghép chuyến, thông báo FCM đa thiết bị, trợ lý AI Gemini, Admin Dashboard Thymeleaf) và đã có thể biên dịch, khởi chạy, kết nối TiDB Cloud và hiển thị Swagger UI.

Tuy nhiên, qua kiểm toán sâu toàn bộ mã nguồn, dự án hiện tồn tại **nhiều lỗi logic nghiêm trọng ở tầng Service (đặc biệt toàn bộ phân hệ Transport đang bị liệt do lỗi so sánh `String` với `Enum`)**, **thiếu ràng buộc quan hệ dữ liệu quan trọng**, **lỗ hổng IDOR trên nhiều endpoint**, **thiếu xử lý exception phổ biến trong `GlobalExceptionHandler`**, và **vi phạm phân tầng kiến trúc / coding convention**.

Tài liệu này trình bày chi tiết:
1. Danh mục đầy đủ các vấn đề đang tồn tại kèm vị trí mã nguồn chính xác.
2. Đề xuất cấu trúc thư mục và bộ coding convention chuẩn doanh nghiệp cho stack Spring Boot 3.5 / Java 21.
3. Lộ trình refactor và bổ sung tính năng chia thành **6 Phase độc lập**, an toàn để duyệt và triển khai từng bước.

---

## Phần 1: Kiểm toán các vấn đề đang tồn tại

### 1.1. Lỗi logic nghiêm trọng (Critical Logic & Runtime Bugs — P0)

#### A. Toàn bộ luồng nghiệp vụ Transport bị liệt do so sánh `String` với `Enum` (8 vị trí)
`TransportService.getStatus()` trả về enum `TransportStatus`, nhưng code lại dùng `"PENDING".equals(service.getStatus())` hoặc `"COMPLETED".equals(service.getStatus())`. Trong Java, `String.equals(Enum)` biên dịch không báo lỗi nhưng **luôn trả về `false`**:

| File | Dòng | Biểu thức lỗi | Hậu quả thực tế |
|---|---|---|---|
| `TransportServiceServiceImpl.java` | L205 | `!"PENDING".equals(service.getStatus())` | `confirmTrip()` **luôn báo lỗi**, không bao giờ xác nhận được chuyến |
| `TransportServiceServiceImpl.java` | L235 | `!"CONFIRMED".equals(service.getStatus())` | `startTrip()` **luôn báo lỗi** |
| `TransportServiceServiceImpl.java` | L258 | `!"IN_PROGRESS".equals(service.getStatus())` | `completeTrip()` **luôn báo lỗi** |
| `TransportServiceServiceImpl.java` | L281 | `"COMPLETED".equals(service.getStatus())` | `cancelTrip()` **cho phép hủy cả chuyến đã hoàn thành** |
| `TransportPassengerServiceImpl.java` | L222 | `!"PENDING".equals(service.getStatus())` | `bookRide()` **luôn báo lỗi**, khách không đặt chỗ được |
| `TransportPassengerServiceImpl.java` | L273 | `"COMPLETED".equals(service.getStatus())` | `cancelBooking()` cho phép hủy sau khi chuyến đã hoàn thành |
| `TransportPackageServiceImpl.java` | L256 | `!"PENDING".equals(service.getStatus())` | `requestDelivery()` **luôn báo lỗi**, không gửi được hàng |
| `TransportPackageServiceImpl.java` | L298 | `"COMPLETED".equals(service.getStatus())` | `cancelDeliveryRequest()` cho phép hủy sau khi giao xong |

#### B. Lưu Entity thiếu khóa ngoại bắt buộc (`PropertyValueException`)
- `TransportPassengerServiceImpl.bookRide()` (L245–246): gọi `transportPassengerMapper.toEntity(request)` rồi `save(passenger)` ngay, trong khi `TransportPassengerMapper` đang `@Mapping(..., ignore = true)` cho cả `transportService` và `user` → chắc chắn crash NOT NULL khi lưu xuống DB (và thiếu `createdAt`).
- `TransportPackageServiceImpl.requestDelivery()` (L267–268): lỗi tương tự — `TransportPackageMapper` ignore `sender`, `receipt`, `transportService`, nhưng `requestDelivery()` không set bất kỳ quan hệ nào trước khi `save(pkg)`.

#### C. Lỗi tìm kiếm sản phẩm trong `ItemSpecification.java`
- `ItemSpecification.java:31`: `cb.equal(root.get("conditionStatus"), request.getConditionStatus())` so sánh thuộc tính entity kiểu `ItemCondition` (Enum) với `String` → gây lỗi kiểu dữ liệu (`IllegalArgumentException`) trong Hibernate 6 khi lọc theo `conditionStatus`.
- `ItemSpecification.java:12–36`: **bỏ sót hoàn toàn điều kiện lọc theo `categoryId`, `ownerId`, `availabilityStatus`, `isActive`**. Hậu quả: chức năng lọc theo danh mục trên Admin `ItemController` (`req.setCategoryId(categoryId)`) không có tác dụng.

#### D. Lỗ hổng logic nghiệp vụ thuê đồ (`RentalRequestServiceImpl`)
- **Tin tưởng tuyệt đối `totalPrice` từ client:** `createRentalRequest()` nhận thẳng `totalPrice` từ JSON request mà không tính lại từ `item.rentalPricePerHour × thời gian thuê` → client có thể sửa giá thành `0`.
- **Thiếu kiểm tra thời gian & trùng lịch khi tạo đơn:** Chưa kiểm tra `rentalStartTime != null`, `rentalEndTime != null`, `rentalEndTime.isAfter(rentalStartTime)`, và chưa chặn đặt trùng khung giờ với đơn đang hiệu lực.
- **Khóa cứng sản phẩm (`ItemAvailability.RENTED`):** Khi xác nhận 1 đơn (`confirmRentalRequest` L160), toàn bộ `Item` bị chuyển sang `RENTED`, khiến người khác không thể đặt lịch cho các khung giờ/ngày khác trong tương lai.
- **Thiếu `@Transactional` khi tạo sản phẩm kèm ảnh:** `ItemServiceImpl.addItem()` chưa có `@Transactional`; nếu upload ảnh Cloudinary lỗi sau khi `itemRepository.save(newItem)`, bản ghi `Item` rác vẫn tồn tại trong DB.

#### E. Lỗi màn hình & đường dẫn trên Admin Portal (Thymeleaf)
- `UserController.java:248`: `editUserForm()` trả về template `"pages/manage_user_edit"` nhưng file này **không tồn tại** trong `src/main/resources/templates/pages/` → lỗi 500 khi bấm sửa user.
- `base.html:85–87`: Menu mobile trỏ tới 3 đường dẫn sai (`/admin/item-manager`, `/admin/rental-request`, `/admin/transport-service`) trong khi controller map `/admin/items`, `/admin/rental-requests`, `/admin/transport-services` → lỗi 404 trên mobile.

#### F. Các phương thức nghiệp vụ bị bỏ trống (Empty Stubs)
- `NotificationServiceImpl.java:57–75`: 4 phương thức `deleteNotification()`, `sendNotification()`, `markAsRead()`, `markAsUnread()` được khai báo trên interface nhưng thân hàm để trống hoàn toàn.

---

### 1.2. Vấn đề Thiết kế Database & Mối quan hệ

| Vấn đề | Vị trí | Ảnh hưởng |
|---|---|---|
| **Tách rời luồng thuê đồ & giao hàng** | `TransportPackage.java` | Không có khóa ngoại `rental_request_id` → không liên kết được gói giao hàng với đơn thuê tương ứng. |
| **Chưa tách trạng thái tiền cọc & phạt** | `RentalTransaction.java` | Chỉ có 1 cột `payment_status`; thiếu `deposit_status`, `penalty_amount`, `updated_at` để quản lý giữ cọc / hoàn cọc / khấu trừ hư hỏng. |
| **Thiếu đánh giá sản phẩm & chống spam** | `Rating.java` | Liên kết đa hình (`transactionType` + `transactionId`) không có FK; thiếu `item_id` để chấm điểm sản phẩm; thiếu ràng buộc `UNIQUE(transaction_type, transaction_id, rater_id)` nên 1 người có thể spam nhiều đánh giá cho cùng 1 giao dịch. |
| **Xóa cứng gây lỗi FK & mất lịch sử** | `Item.java`, `User.java`, `ItemServiceImpl`, `UserServiceImpl` | Dùng `delete()` / `deleteById()` vật lý sẽ bị lỗi ràng buộc khóa ngoại nếu đã phát sinh đơn thuê/giao dịch, hoặc làm mất dấu vết kế toán. Cần Soft Delete (`deleted_at`). |
| **Thiếu Composite Index cho truy vấn nóng** | `RentalRequest`, `Notification`, `TransportService` | Thiếu index `(item_id, status, rental_start_time, rental_end_time)`, `(user_id, is_read, created_at)`, `(status, depart_time)`. |
| **Quản lý schema bằng `ddl-auto=update`** | `application.properties` | Không an toàn cho production, không kiểm soát được lịch sử thay đổi schema và rollback. Cần chuyển sang **Flyway**. |

---

### 1.3. Lỗ hổng Bảo mật & Phân quyền còn tồn tại

- **IDOR (Broken Object Level Authorization) diện rộng:**
  - `ApiRentalRequestController`: `GET /{id}`, `PATCH /{id}`, `DELETE /{id}` không kiểm tra người gọi là `renter` hay `owner` của đơn.
  - `ApiRentalTransactionController`: `GET /{id}`, `GET /code/{code}`, `GET /by-request/{requestId}`, `PATCH /{id}/status`, `DELETE /{id}`, `POST/GET/DELETE /{transactionId}/images` không kiểm tra quyền truy cập.
  - `ApiNotificationController`: `GET /notifications/user/{userId}`, `GET /notifications/{id}`, `PUT /notifications/{id}` cho phép user bất kỳ đọc/sửa thông báo của user khác.
  - `ApiRatingController`: `POST /ratings` tin `raterId` từ request body; `PATCH /{id}` và `DELETE /ratings/delete/{id}` không kiểm tra người gọi có phải `rater` hay không.
  - `ApiTransportServiceController`, `ApiTransportPackageController`, `ApiTransportPassengerController`: các API `PATCH`, `DELETE`, `updateStatus` chưa kiểm tra `driver`/`sender`/`user` từ `@AuthenticationPrincipal`.
- **Trả trực tiếp JPA Entity ra REST API:**
  - `ApiCategoryController` (`Category`), `ApiNotificationController` (`Notification`), `ApiRatingController` (`Rating`), `ApiRentalTransactionController` (`List<TransactionsImage>`) trả Entity trực tiếp ra JSON → nguy cơ `LazyInitializationException` khi tắt `open-in-view` và lộ cấu trúc bảng / thông tin nhạy cảm (`User.password` nếu proxy bị serialize).
- **Thiếu cơ chế thu hồi Refresh Token:**
  - Khi user logout, đổi mật khẩu hoặc bị admin khóa (`blockUser`), refresh token cũ (hạn 7 ngày) vẫn có thể dùng để cấp lại access token mới vì hệ thống chưa lưu/kiểm tra trạng thái token trong DB hoặc Redis.
- **CORS & Open-in-View:**
  - `SpringSecurityConfigs.java:51` hardcode danh sách CORS localhost thay vì cấu hình theo biến môi trường.
  - `spring.jpa.open-in-view` đang để mặc định `true` (gây cảnh báo khi boot và giữ DB connection lâu trong suốt quá trình render JSON/View).

---

### 1.4. Thiếu xử lý lỗi & Chuẩn hóa Exception

- **`GlobalExceptionHandler.java` bỏ sót nhiều exception chuẩn của Spring:**
  - `AccessDeniedException` / `AuthorizationDeniedException` (từ `@PreAuthorize`) chưa được bắt → rơi vào `Exception.class` và trả **HTTP 500 `SERVER_999`** thay vì **HTTP 403 `AUTH_003`**.
  - `IllegalArgumentException` (phát sinh từ 14+ vị trí gọi `Enum.valueOf(...)` khi client truyền sai giá trị enum) → trả **HTTP 500** thay vì **HTTP 400**.
  - Chưa bắt `HttpMessageNotReadableException` (JSON lỗi cú pháp), `MethodArgumentTypeMismatchException` (truyền chữ vào ID số), `MissingServletRequestParameterException`, `DataIntegrityViolationException` (vi phạm unique/FK), `MaxUploadSizeExceededException` (file > 10MB).
- **Ném raw `RuntimeException`:** `NotificationServiceImpl.java:45, 80` ném `new RuntimeException(...)` thay vì `BusinessException` → trả 500 thay vì 404.
- **Lạm dụng `ErrorCode.ITEM_NOT_FOUND` (`NOT_FOUND_002`):** Hơn 30 vị trí ở `RentalRequest`, `RentalTransaction`, `Category`, `Rating`, `Notification`, `Transport*` đều dùng chung `ErrorCode.ITEM_NOT_FOUND` thay vì mã lỗi đúng domain (`CATEGORY_NOT_FOUND`, `RENTAL_REQUEST_NOT_FOUND`, `TRANSACTION_NOT_FOUND`, `TRANSPORT_NOT_FOUND`, `RATING_NOT_FOUND`, `NOTIFICATION_NOT_FOUND`).
- **Xử lý lỗi không đồng nhất ở Controller:** `ApiUserController.updateLocation()` (L115–128) và `refreshToken()` (L77–102) vẫn tự `try-catch` và trả `String` / `Map` khác format với `GlobalExceptionHandler`.

---

### 1.5. Code trùng lặp, Code chết & Vi phạm Convention

- **Class rỗng / Code chết:**
  - `src/main/java/.../services/NotificationPushService.java`: file rỗng 4 dòng, trùng tên với class thật `services/impl/NotificationPushService.java` (class thật không implement interface).
  - `src/main/java/.../controllers/server/RentalTransactionController.java`: file rỗng 4 dòng.
- **Vi phạm kiến trúc phân tầng (Layering Violations):**
  - `UserController` (Admin) inject trực tiếp **5 Repository** (`RentalRequestRepository`, `RentalTransactionRepository`, `TransportServiceRepository`, `ItemRepository`, `UserRepository`) để tính thống kê ngay trong Controller thay vì tách ra `DashboardService`, đồng thời trộn lẫn constructor injection với `@Autowired` field injection trong cùng 1 class.
  - `ApiFcmController` gọi thẳng `UserFcmTokenRepository` và `UserRepository` (thiếu `FcmTokenService`).
  - `ApiItemController` inject trực tiếp `ItemMapper` để convert `Page` thành `PageResponse` trong khi `searchItems` lại trả raw `Page<ItemResponse>`.
- **Thiếu nhất quán Dependency Injection & Return Types:**
  - Còn **88 vị trí** dùng `@Autowired` field injection (khó viết unit test, dễ gây circular dependency).
  - Còn **25 endpoint** khai báo `ResponseEntity<?>` khiến Swagger/OpenAPI không tự sinh được response schema chi tiết.
  - Bean `Cloudinary` nằm lẫn trong `SpringSecurityConfigs.java` (vi phạm Single Responsibility Principle).
- **Cảnh báo biên dịch & Typo:**
  - **14 cảnh báo MapStruct** (`Unmapped target property`) khi compile do chưa cấu hình `unmappedTargetPolicy` hoặc `@Mapping(..., ignore = true)` đầy đủ.
  - Typo tên method: `TransportPassengerMapper.toLResponseList()` (dư chữ `L`).
- **Code trùng lặp trong Service:**
  - Lặp lại logic `findUserById`, `findServiceById`, `buildDisplayName`, và cập nhật từng field thủ công bằng chuỗi `if (x != null)` trong `ItemServiceImpl`, `TransportServiceServiceImpl`, `TransportPackageServiceImpl`, `TransportPassengerServiceImpl` thay vì dùng MapStruct `@BeanMapping(nullValuePropertyMappingStrategy = IGNORE)`.
- **REST API Naming & Binding không nhất quán:**
  - URL chứa động từ: `DELETE /api/ratings/delete/{id}`, `GET /api/ratings/get/{id}`, `GET /api/ratings/all`.
  - Sai HTTP Method: `POST /api/transport-passengers/{id}` để update, `POST /api/transport-services/{id}/status` để đổi trạng thái (chuẩn phải là `PATCH`).
  - Trộn lẫn `@ModelAttribute`, `@RequestBody`, `@RequestParam` giữa các endpoint tương tự nhau.
  - Thiếu `@Valid` và Bean Validation trên hầu hết Request DTO (`ItemRequest`, `RentalRequestRequest`, `RatingRequest`, `TransportServiceRequest`, `TransportPackageRequest`, `TransportPassengerRequest`, `NotificationRequest`, `CategoryRequest`).
- **Thiếu bộ Test tự động:** Toàn dự án mới có 1 file test `QuickRentManagementBeApplicationTests.contextLoads()`, chưa có Unit Test (Service/Security) hay Integration Test (`MockMvc`).

---

## Phần 2: Đề xuất Cấu trúc Thư mục & Bộ Convention Chuẩn Doanh Nghiệp

Với quy mô và stack hiện tại (**Spring Boot 3.5 / Java 21 / Monolith phân tầng + Thymeleaf Admin**), khuyến nghị **giữ kiến trúc Modular Layered Monolith** (rõ ràng, dễ bảo trì, không over-engineer) nhưng tổ chức lại gọn gàng theo chuẩn doanh nghiệp:

### 2.1. Cấu trúc thư mục mục tiêu

```text
quickrent-management-be/
├── .github/
│   └── workflows/
│       └── ci.yml                          # GitHub Actions: build + unit test trên mỗi PR
├── src/
│   ├── main/
│   │   ├── java/com/bxt/quickrent_management_be/
│   │   │   ├── common/                     # Thành phần dùng chung toàn hệ thống
│   │   │   │   ├── constants/              # AppConstants
│   │   │   │   ├── dto/                    # ApiResponse<T>, PageResponse<T>, ErrorResponse
│   │   │   │   ├── enums/                  # Chuyển từ dto/enums sang common/enums
│   │   │   │   └── utils/                  # EnumUtils (safe parse), GeoUtils, DateUtils
│   │   │   ├── configs/
│   │   │   │   ├── CloudinaryConfig.java   # Tách khỏi SpringSecurityConfigs
│   │   │   │   ├── FirebaseAdminConfig.java
│   │   │   │   ├── GeminiConfig.java
│   │   │   │   ├── JpaAuditingConfig.java  # @EnableJpaAuditing cho createdAt/updatedAt
│   │   │   │   ├── OpenApiConfig.java
│   │   │   │   └── SecurityConfig.java     # Đổi tên rõ nghĩa, CORS đọc từ properties
│   │   │   ├── controllers/
│   │   │   │   ├── api/                    # REST API (/api/v1/** hoặc /api/**)
│   │   │   │   └── admin/                  # SSR Thymeleaf Admin (/admin/**)
│   │   │   ├── dto/
│   │   │   │   ├── request/                # Request DTO kèm Jakarta Validation
│   │   │   │   └── response/               # Response DTO (100% đúng chính tả)
│   │   │   ├── entities/                   # BaseAuditableEntity + JPA Entities
│   │   │   ├── exception/                  # BusinessException, ErrorCode, GlobalExceptionHandler
│   │   │   ├── mappers/                    # MapStruct Mappers (zero compiler warnings)
│   │   │   ├── repositories/               # JPA Repositories & Specifications
│   │   │   ├── security/                   # JwtUtils, JwtAuthenticationFilter, JwtPrincipal
│   │   │   └── services/
│   │   │       ├── *.java                  # Service interfaces (kèm DashboardService, FcmTokenService)
│   │   │       └── impl/                   # Implementations
│   │   └── resources/
│   │       ├── db/migration/               # Flyway SQL scripts: V1__init.sql, V2__...sql
│   │       ├── templates/                  # Thymeleaf views (sửa đủ fragment & menu)
│   │       ├── application.properties      # Cấu hình chung
│   │       ├── application-dev.properties  # Profile phát triển (show-sql, Swagger on)
│   │       └── application-prod.properties # Profile production (validate DDL, logs gọn)
│   └── test/
│       ├── java/com/bxt/quickrent_management_be/
│       │   ├── services/                   # Unit Tests (JUnit 5 + Mockito)
│       │   ├── controllers/                # Slice/WebMvc Tests (MockMvc + Security)
│       │   └── QuickRentManagementBeApplicationTests.java
│       └── resources/
│           └── application-test.properties # Cấu hình test độc lập (H2/Testcontainers)
├── Dockerfile
├── docker-compose.yml
├── .env.example
├── AUDIT_AND_PLAN.md
└── README.md
```

### 2.2. Bộ Coding Convention chuẩn cho dự án

1. **Dependency Injection & Phân tầng:**
   - **100% Constructor Injection** bằng `@RequiredArgsConstructor` + `private final` (cấm `@Autowired` trên field).
   - **Strict Layering:** `Controller` chỉ gọi `Service` (tuyệt đối không inject `Repository` vào `Controller`).
   - **Transaction Boundary:** Đọc dữ liệu dùng `@Transactional(readOnly = true)`, ghi dữ liệu dùng `@Transactional` ở tầng Service.

2. **REST API & Response Contract:**
   - **URL chuẩn RESTful (danh từ số nhiều, không dùng động từ trong CRUD):**
     - `GET /api/ratings`, `GET /api/ratings/{id}`, `POST /api/ratings`, `PATCH /api/ratings/{id}`, `DELETE /api/ratings/{id}`.
     - Hành động chuyển trạng thái dùng `PATCH /api/{resource}/{id}/{action}` (vd: `PATCH /api/rental-requests/{id}/confirm`).
   - **Response thống nhất:** Không dùng `ResponseEntity<?>`, không trả JPA Entity trực tiếp. Bọc nhất quán bằng `ApiResponse<T>`:
     ```json
     {
       "success": true,
       "code": "SUCCESS",
       "message": "Operation completed successfully",
       "data": { },
       "timestamp": "2026-12-14T08:00:00Z"
     }
     ```
   - **Phân trang thống nhất:** Mọi danh sách đều dùng `PageResponse<T>` với tham số `page` (mặc định `0`) và `size` (mặc định `10`, giới hạn tối đa `50`–`100`).

3. **Validation & Error Handling:**
   - Mọi endpoint nhận body đều có `@Valid` kết hợp ràng buộc Jakarta Validation (`@NotNull`, `@NotBlank`, `@Positive`, `@Min`, `@Max`, `@Email`, `@Size`).
   - Không bao giờ gọi trực tiếp `Enum.valueOf()` không kiểm soát; dùng `EnumUtils.parseOrThrow(Class<E>, String, ErrorCode)` trả HTTP 400.
   - Mọi lỗi nghiệp vụ ném `BusinessException(ErrorCode, detailMessage)` với `ErrorCode` đúng thực thể. Cấm ném raw `RuntimeException`.
   - `GlobalExceptionHandler` xử lý đầy đủ: `BusinessException`, `MethodArgumentNotValidException` (400), `IllegalArgumentException` / `HttpMessageNotReadableException` / `MethodArgumentTypeMismatchException` (400), `AccessDeniedException` (403), `DataIntegrityViolationException` (409), `MaxUploadSizeExceededException` (413), `Exception` (500 — chỉ ghi log SLF4J, không lộ stack trace).

4. **Database & Entity:**
   - Dùng `BaseAuditableEntity` (`@MappedSuperclass` + `@CreatedDate` / `@LastModifiedDate`) thay cho việc set `Instant.now()` thủ công ở mọi nơi.
   - **Soft Delete** cho các thực thể có lịch sử (`User`, `Item`) bằng cột `deleted_at`; các truy vấn đọc tự động lọc `deleted_at IS NULL`.
   - Mọi thay đổi schema đi qua **Flyway** (`V1__...`, `V2__...`), tắt `ddl-auto=update` ở môi trường `prod` (`ddl-auto=validate`).
   - Đặt `spring.jpa.open-in-view=false` để tránh lỗi ẩn N+1 và nghẽn connection pool.

5. **Security & Authorization:**
   - Luôn lấy danh tính người dùng từ `@AuthenticationPrincipal JwtPrincipal`, không bao giờ tin `userId`/`ownerId`/`raterId`/`senderId` từ body.
   - Mọi endpoint đọc/sửa/xóa tài nguyên riêng tư phải kiểm tra quyền sở hữu hoặc `ROLE_ADMIN`.
   - Cấu hình CORS đọc từ `app.cors.allowed-origins` trong `application.properties` / `.env`.

6. **MapStruct, Logging & Git Workflow:**
   - MapStruct đạt **0 warning** khi biên dịch (`unmappedTargetPolicy = ReportingPolicy.IGNORE` hoặc ignore tường minh từng field).
   - Dùng `@Slf4j` chuẩn (cấm `System.out`, `System.err`, `printStackTrace`).
   - **GitHub Flow + Conventional Commits:** Mỗi Phase là 1 nhánh ngắn (`fix/...`, `refactor/...`, `feat/...`), pass `./mvnw clean test` trước khi mở PR, merge vào `main` rồi xóa nhánh.

---

## Phần 3: Lộ trình Refactor & Bổ sung Feature theo từng Phase

Mỗi Phase được thiết kế **nhỏ, độc lập, kiểm thử được ngay**, ưu tiên sửa lỗi đang làm hỏng chức năng trước rồi mới nâng cấp kiến trúc và thêm feature.

### Phase 1 — Vá lỗi Logic chí mạng & Hoàn thiện Exception Handling
- **Nhánh Git:** `fix/core-logic-and-exceptions`
- **Mức ưu tiên:** P0 (Bắt buộc làm đầu tiên)
- **Công việc cụ thể:**
  1. Sửa toàn bộ **8 lỗi so sánh `String` vs `TransportStatus` Enum** trong `TransportServiceServiceImpl`, `TransportPassengerServiceImpl`, `TransportPackageServiceImpl` (đổi sang so sánh Enum trực tiếp `service.getStatus() != TransportStatus.PENDING`, `service.getStatus() == TransportStatus.COMPLETED`).
  2. Sửa lỗi thiếu gán quan hệ FK (`transportService`, `user`/`sender`/`receipt`, `createdAt`) trong `TransportPassengerServiceImpl.bookRide()` và `TransportPackageServiceImpl.requestDelivery()`.
  3. Sửa `ItemSpecification`: parse `conditionStatus` sang `ItemCondition` an toàn, bổ sung bộ lọc `categoryId`, `ownerId`, `availabilityStatus`, `isActive`.
  4. Bổ sung `@Transactional` cho `ItemServiceImpl.addItem()`.
  5. Tạo `EnumUtils` parse enum an toàn và mở rộng `ErrorCode` theo từng domain (`CATEGORY_NOT_FOUND`, `RENTAL_REQUEST_NOT_FOUND`, `TRANSACTION_NOT_FOUND`, `TRANSPORT_NOT_FOUND`, `RATING_NOT_FOUND`, `NOTIFICATION_NOT_FOUND`).
  6. Nâng cấp `GlobalExceptionHandler` bắt đầy đủ: `AccessDeniedException` (403), `IllegalArgumentException` / `HttpMessageNotReadableException` / `MethodArgumentTypeMismatchException` / `MissingServletRequestParameterException` (400), `DataIntegrityViolationException` (409), `MaxUploadSizeExceededException` (413); thay 2 chỗ `RuntimeException` ở `NotificationServiceImpl`.
  7. Sửa lỗi Admin UI: tạo template `pages/manage_user_edit.html` (hoặc điều hướng đúng modal edit) và sửa 3 link 404 trong mobile menu của `base.html`.
- **Tiêu chí hoàn thành (DoD):** Toàn bộ luồng Transport (confirm/start/complete/cancel/bookRide/requestDelivery), lọc Item theo Category, và xử lý lỗi 400/403/404/409 hoạt động đúng; `./mvnw clean test` pass.

---

### Phase 2 — Nâng cấp Database Schema, Mối quan hệ & Flyway Migration
- **Nhánh Git:** `refactor/db-schema-and-flyway`
- **Mức ưu tiên:** P1
- **Công việc cụ thể:**
  1. Bổ sung `rental_request_id` (FK optional) + index vào `TransportPackage` và đồng bộ DTO/Mapper/Service.
  2. Thêm `DepositStatus` enum và các cột `deposit_status`, `penalty_amount`, `updated_at` vào `RentalTransaction`.
  3. Thêm `item_id` (FK optional) + `UNIQUE(transaction_type, transaction_id, rater_id)` vào `Rating`, bổ sung query tính điểm trung bình cho `Item`.
  4. Thêm `deleted_at` vào `User` và `Item`, chuyển `deleteUser` / `deleteItem` sang **Soft Delete** và lọc `deletedAt IS NULL` ở các query đọc.
  5. Thêm composite index cho `rental_requests`, `notifications`, `transport_services`.
  6. Thiết lập **Flyway** (`V1__baseline_schema.sql`, `V2__domain_enhancements.sql`) với `baseline-on-migrate=true` để không mất dữ liệu hiện có trên TiDB Cloud.
- **Tiêu chí hoàn thành (DoD):** Schema cập nhật sạch trên TiDB Cloud không lỗi DDL; xóa mềm user/item không gây lỗi khóa ngoại; các quan hệ mới hoạt động đúng qua API.

---

### Phase 3 — Chuẩn hóa Bảo mật (IDOR/RBAC), Validation & REST API Contract
- **Nhánh Git:** `refactor/api-security-and-validation`
- **Mức ưu tiên:** P1
- **Công việc cụ thể:**
  1. Vá triệt để IDOR trên `RentalRequest`, `RentalTransaction`, `Notification`, `Rating`, `TransportService`, `TransportPackage`, `TransportPassenger` (lấy `userId` từ `JwtPrincipal` và kiểm tra quyền sở hữu / `ROLE_ADMIN`).
  2. Bổ sung **Server-side Price Calculation & Slot Conflict Validation** trong `RentalRequestServiceImpl.createRentalRequest()`: validate `rentalEndTime > rentalStartTime`, kiểm tra trùng lịch với các đơn đang hoạt động (`CONFIRMED`, `READY_FOR_PICKUP`, `RENTING`), tự tính `totalPrice`.
  3. Chuyển các REST endpoint đang trả Entity trực tiếp (`Category`, `Notification`, `Rating`, `TransactionsImage`) sang Response DTO.
  4. Bổ sung Jakarta Validation + `@Valid` cho toàn bộ Request DTO.
  5. Chuẩn hóa URL RESTful (giữ alias chuyển tiếp hoặc cập nhật đồng bộ tài liệu cho `/ratings/**`, `/transport-passengers/**`, `/notifications/**`), thay toàn bộ `ResponseEntity<?>` bằng kiểu tường minh `ResponseEntity<ApiResponse<T>>` và thống nhất `PageResponse<T>` (hỗ trợ tham số `size` có trần tối đa).
  6. Externalize danh sách CORS origins ra `application.properties` / `.env`.
- **Tiêu chí hoàn thành (DoD):** Swagger UI sinh đầy đủ schema request/response; không còn IDOR; client không thể giả mạo `totalPrice` hay `userId`.

---

### Phase 4 — Clean Architecture, Constructor Injection & Tối ưu Hiệu năng
- **Nhánh Git:** `refactor/clean-architecture-and-di`
- **Mức ưu tiên:** P2
- **Công việc cụ thể:**
  1. Xóa 2 file rỗng (`services/NotificationPushService.java`, `controllers/server/RentalTransactionController.java`) và tạo interface chuẩn cho `NotificationPushService`.
  2. Tách `DashboardService` (gỡ 5 Repository khỏi `UserController`), `FcmTokenService` (gỡ 2 Repository khỏi `ApiFcmController`), `CloudinaryConfig` (tách khỏi `SpringSecurityConfigs`).
  3. Chuyển toàn bộ **88 vị trí `@Autowired` field injection** sang Constructor Injection (`@RequiredArgsConstructor` + `private final`).
  4. Cấu hình `JpaAuditingConfig` + `BaseAuditableEntity`, xử lý hết **14 cảnh báo MapStruct** và sửa typo `toLResponseList` → `toResponseList`.
  5. Chuyển các hàm update thủ công sang MapStruct `@BeanMapping(nullValuePropertyMappingStrategy = IGNORE)`.
  6. Tắt `spring.jpa.open-in-view=false`, rà soát các query tránh N+1 bằng `@EntityGraph` / `JOIN FETCH` khi cần, bổ sung phân trang cho các API `findAll()`.
- **Tiêu chí hoàn thành (DoD):** `0` cảnh báo MapStruct, `0` `@Autowired` field injection, `0` Repository bị inject trực tiếp trong Controller, `open-in-view=false` chạy mượt không phát sinh `LazyInitializationException`.

---

### Phase 5 — Hoàn thiện & Nâng cấp Tính năng Cốt lõi (Feature Enhancements)
- **Nhánh Git:** `feat/core-rental-enhancements`
- **Mức ưu tiên:** P2
- **Công việc cụ thể:**
  1. **Quản lý lịch thuê theo khung giờ (Time-slot Booking):** Cho phép đặt trước nhiều khung giờ không trùng nhau trên cùng 1 `Item` thay vì khóa cứng `ItemAvailability.RENTED`.
  2. **Hoàn thiện luồng tiền cọc & phí phạt:** API hoàn cọc (`REFUNDED`) / khấu trừ phí phạt (`PARTIALLY_REFUNDED` / `FORFEITED`) khi kết thúc đơn thuê.
  3. **Hoàn thiện Notification API:** Triển khai các hàm đang bỏ trống (`markAsRead`, `markAsUnread`, `markAllAsRead`, `deleteNotification`, đếm số thông báo chưa đọc `unreadCount`).
  4. **Đánh giá sản phẩm:** API xem danh sách đánh giá và điểm trung bình theo `itemId` (`GET /api/items/{itemId}/ratings`).
  5. **Refresh Token Revocation:** Lưu bảng `refresh_tokens` (hash token, `expires_at`, `revoked`) + API `POST /api/logout`, tự động thu hồi token cũ khi đổi mật khẩu hoặc khóa tài khoản.
  6. **Hoàn thiện trang quản lý giao dịch trên Admin Portal:** Triển khai `RentalTransactionController` + view Thymeleaf danh sách/chi tiết giao dịch.
- **Tiêu chí hoàn thành (DoD):** Đầy đủ luồng thuê đồ end-to-end từ đặt lịch → bàn giao → trả đồ → hoàn cọc → đánh giá → đăng xuất thu hồi token.

---

### Phase 6 — Automated Testing, Spring Profiles & CI/CD
- **Nhánh Git:** `chore/testing-ci-and-profiles`
- **Mức ưu tiên:** P3
- **Công việc cụ thể:**
  1. Tách cấu hình Spring Profiles: `application-dev.properties`, `application-prod.properties`, `application-test.properties` (chạy test với H2 hoặc Testcontainers để CI không phụ thuộc DB thật).
  2. Viết **Unit Tests (JUnit 5 + Mockito)** cho các luồng nghiệp vụ trọng yếu: `AuthServiceImpl`, `RentalRequestServiceImpl` (tính giá, chống trùng lịch, chuyển trạng thái), `RentalTransactionServiceImpl`, `TransportServiceServiceImpl`, `ItemServiceImpl`.
  3. Viết **WebMvc Integration Tests (`MockMvc`)** kiểm tra xác thực JWT, `@PreAuthorize`, IDOR, Validation 400 và `GlobalExceptionHandler`.
  4. Thiết lập **GitHub Actions (`.github/workflows/ci.yml`)** tự động chạy `./mvnw clean test` cho mỗi Pull Request vào `main`.
  5. Cập nhật `README.md` đồng bộ với toàn bộ cấu trúc, API mới và hướng dẫn CI/Test.
- **Tiêu chí hoàn thành (DoD):** Bộ Unit + Integration test pass 100% độc lập không cần kết nối mạng ngoài; GitHub Actions xanh trên PR.

---

## Thứ tự khuyến nghị khi bắt đầu

1. **Duyệt kế hoạch** trong tài liệu này (bạn có thể điều chỉnh phạm vi hoặc bỏ bớt mục không cần ở từng Phase).
2. Bắt đầu triển khai **Phase 1 (`fix/core-logic-and-exceptions`)** trước vì đây là các lỗi logic đang làm hỏng trực tiếp tính năng Transport, lọc sản phẩm và Admin UI.
3. Sau mỗi Phase: review diff → chạy `./mvnw clean test` → tạo PR merge vào `main` → xóa nhánh cũ → sang Phase tiếp theo.
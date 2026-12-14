package com.bxt.quickrent_management_be.controllers;

import com.bxt.quickrent_management_be.configs.SpringSecurityConfigs;
import com.bxt.quickrent_management_be.controllers.client.ApiCategoryController;
import com.bxt.quickrent_management_be.controllers.client.ApiFcmController;
import com.bxt.quickrent_management_be.controllers.client.ApiGeminiController;
import com.bxt.quickrent_management_be.controllers.client.ApiItemController;
import com.bxt.quickrent_management_be.controllers.client.ApiItemImageController;
import com.bxt.quickrent_management_be.controllers.client.ApiNotificationController;
import com.bxt.quickrent_management_be.controllers.client.ApiRatingController;
import com.bxt.quickrent_management_be.controllers.client.ApiRentalRequestController;
import com.bxt.quickrent_management_be.controllers.client.ApiRentalTransactionController;
import com.bxt.quickrent_management_be.controllers.client.ApiTransportPackageController;
import com.bxt.quickrent_management_be.controllers.client.ApiTransportPassengerController;
import com.bxt.quickrent_management_be.controllers.client.ApiTransportServiceController;
import com.bxt.quickrent_management_be.controllers.client.ApiUserController;
import com.bxt.quickrent_management_be.dto.request.SettleDepositRequest;
import com.bxt.quickrent_management_be.dto.response.CategoryResponse;
import com.bxt.quickrent_management_be.dto.response.ItemRatingsResponse;
import com.bxt.quickrent_management_be.dto.response.NotificationResponse;
import com.bxt.quickrent_management_be.dto.response.PageResponse;
import com.bxt.quickrent_management_be.dto.response.RatingResponse;
import com.bxt.quickrent_management_be.dto.response.RentalTransactionResponse;
import com.bxt.quickrent_management_be.dto.response.TransactionImageResponse;
import com.bxt.quickrent_management_be.dto.response.TransportPackageResponse;
import com.bxt.quickrent_management_be.dto.response.TransportServiceResponse;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.exception.GlobalExceptionHandler;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.filters.JwtAuthenticationFilter;
import com.bxt.quickrent_management_be.security.utils.JwtUtils;
import com.bxt.quickrent_management_be.services.AuthService;
import com.bxt.quickrent_management_be.services.CategoryService;
import com.bxt.quickrent_management_be.services.FcmTokenService;
import com.bxt.quickrent_management_be.services.GeminiService;
import com.bxt.quickrent_management_be.services.ItemImageService;
import com.bxt.quickrent_management_be.services.ItemService;
import com.bxt.quickrent_management_be.services.NotificationService;
import com.bxt.quickrent_management_be.services.RatingService;
import com.bxt.quickrent_management_be.services.RentalRequestService;
import com.bxt.quickrent_management_be.services.RentalTransactionService;
import com.bxt.quickrent_management_be.services.TransactionImageService;
import com.bxt.quickrent_management_be.services.TransportPackageService;
import com.bxt.quickrent_management_be.services.TransportPassengerService;
import com.bxt.quickrent_management_be.services.TransportServiceService;
import com.bxt.quickrent_management_be.services.UserService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        ApiUserController.class,
        ApiCategoryController.class,
        ApiItemController.class,
        ApiItemImageController.class,
        ApiRentalRequestController.class,
        ApiRentalTransactionController.class,
        ApiNotificationController.class,
        ApiRatingController.class,
        ApiTransportServiceController.class,
        ApiTransportPackageController.class,
        ApiTransportPassengerController.class,
        ApiFcmController.class,
        ApiGeminiController.class
})
@Import({
        SpringSecurityConfigs.class,
        JwtAuthenticationFilter.class,
        GlobalExceptionHandler.class
})
@TestPropertySource(properties = {
        "app.cors.allowed-origins=http://localhost:3000"
})
class SecurityAndApiControllerMockMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean private UserService userService;
    @MockitoBean private AuthService authService;
    @MockitoBean private CategoryService categoryService;
    @MockitoBean private ItemService itemService;
    @MockitoBean private ItemImageService itemImageService;
    @MockitoBean private RentalRequestService rentalRequestService;
    @MockitoBean private RentalTransactionService rentalTransactionService;
    @MockitoBean private TransactionImageService transactionImageService;
    @MockitoBean private NotificationService notificationService;
    @MockitoBean private RatingService ratingService;
    @MockitoBean private TransportServiceService transportServiceService;
    @MockitoBean private TransportPackageService transportPackageService;
    @MockitoBean private TransportPassengerService transportPassengerService;
    @MockitoBean private FcmTokenService fcmTokenService;
    @MockitoBean private GeminiService geminiService;

    private static String userToken;
    private static String adminToken;

    @BeforeAll
    static void setUpTokens() throws Exception {
        new JwtUtils().setSecret("0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef");
        userToken = JwtUtils.generateAccessToken("alice", 10L, "USER");
        adminToken = JwtUtils.generateAccessToken("root", 1L, "ADMIN");
    }

    @Test
    void getUserLocation_shouldRequireAuthenticationAndWrapInApiResponse() throws Exception {
        mockMvc.perform(get("/api/users/10/location"))
                .andExpect(status().isForbidden());

        when(userService.getUserLocation(10L)).thenReturn(Map.of(
                "lat", new BigDecimal("10.762622"),
                "lng", new BigDecimal("106.660172")
        ));

        mockMvc.perform(get("/api/users/10/location")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.lat").value(10.762622));
    }

    @Test
    void changePassword_shouldValidateJsonBodyAndEnforceAntiIdor() throws Exception {
        mockMvc.perform(post("/api/users/10/change-password")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"oldPassword\":\"old123\",\"newPassword\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("BAD_REQUEST_001"));

        mockMvc.perform(post("/api/users/20/change-password")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"oldPassword\":\"old123\",\"newPassword\":\"newpass123\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("AUTH_003"));

        when(userService.changePassword(10L, "old123", "newpass123")).thenReturn(true);
        mockMvc.perform(post("/api/users/10/change-password")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"oldPassword\":\"old123\",\"newPassword\":\"newpass123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void categoriesAndTransactionImages_shouldReturnDtosWithClampedPagination() throws Exception {
        CategoryResponse cat = new CategoryResponse();
        cat.setId(1L);
        cat.setName("Electronics");
        PageResponse<CategoryResponse> pageResp = new PageResponse<>(List.of(cat), 0, 50, 1, 1, true);
        when(categoryService.getCategoriesPage(0, 50)).thenReturn(pageResp);

        mockMvc.perform(get("/api/categories").param("page", "0").param("size", "200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.size").value(50))
                .andExpect(jsonPath("$.data.content[0].name").value("Electronics"));

        TransactionImageResponse imgResp = new TransactionImageResponse();
        imgResp.setTransactionId(50L);
        imgResp.setImageUrl("https://cdn.example/img.jpg");
        when(transactionImageService.getImageResponsesByTransactionId(eq(50L), any(JwtPrincipal.class)))
                .thenReturn(List.of(imgResp));

        mockMvc.perform(get("/api/rental-transactions/50/images")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].transactionId").value(50));
    }

    @Test
    void rentalTransactionPaymentAndDepositEndpoints_shouldReturnApiResponseAndValidate() throws Exception {
        RentalTransactionResponse txResponse = new RentalTransactionResponse();
        txResponse.setId(50L);
        when(rentalTransactionService.confirmPickupAndUpdateStatus(eq(50L), eq("PAID"), any(JwtPrincipal.class)))
                .thenReturn(txResponse);
        when(rentalTransactionService.settleDeposit(eq(50L), any(SettleDepositRequest.class), any(JwtPrincipal.class)))
                .thenReturn(txResponse);

        mockMvc.perform(patch("/api/rental-transactions/50/confirm-payment")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PAID\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(50));

        mockMvc.perform(patch("/api/rental-transactions/50/settle-deposit")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"depositStatus\":\"REFUNDED\",\"penaltyAmount\":-10}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        mockMvc.perform(patch("/api/rental-transactions/50/settle-deposit")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"depositStatus\":\"REFUNDED\",\"penaltyAmount\":0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(50));
    }

    @Test
    void restfulRoutesAndValidation_shouldEnforcePatchActionsAndRatingConstraints() throws Exception {
        // Out-of-range rating score (6 > max 5) fails validation
        mockMvc.perform(post("/api/ratings")
                        .header("Authorization", "Bearer " + userToken)
                        .param("transactionType", "RENTAL")
                        .param("transactionId", "1")
                        .param("ratedUserId", "20")
                        .param("ratingScore", "6"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("BAD_REQUEST_001"));

        // RESTful DELETE /api/ratings/{id}
        mockMvc.perform(delete("/api/ratings/5")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Old verb route DELETE /api/ratings/delete/{id} is gone
        mockMvc.perform(delete("/api/ratings/delete/5")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().is4xxClientError());

        // RESTful PATCH /api/transport-services/{id}/confirm
        TransportServiceResponse tsResp = new TransportServiceResponse();
        tsResp.setId(1L);
        when(transportServiceService.confirmTrip(1L, 10L)).thenReturn(tsResp);

        mockMvc.perform(patch("/api/transport-services/1/confirm")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));

        // Old POST /api/transport-services/{id}/confirm is rejected (405)
        mockMvc.perform(post("/api/transport-services/1/confirm")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isMethodNotAllowed());

        // RESTful PATCH cancel endpoints for package & passenger
        mockMvc.perform(patch("/api/transport-packages/2/cancel-delivery")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(patch("/api/transport-passengers/3/cancel-booking")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void adminOnlyEndpointsAndFcmValidation_shouldBeEnforced() throws Exception {
        mockMvc.perform(post("/api/notifications")
                        .header("Authorization", "Bearer " + userToken)
                        .param("userId", "20")
                        .param("notificationType", "SYSTEM")
                        .param("title", "Hi"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("AUTH_003"));

        NotificationResponse notifResp = new NotificationResponse();
        notifResp.setId(1L);
        when(notificationService.createNotificationResponse(any())).thenReturn(notifResp);
        mockMvc.perform(post("/api/notifications")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("userId", "20")
                        .param("notificationType", "SYSTEM")
                        .param("title", "Hi"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));

        mockMvc.perform(get("/api/ratings")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        PageResponse<RatingResponse> ratingsPage = new PageResponse<>(List.of(), 0, 10, 0, 0, true);
        when(ratingService.getAllRatingsPage(0, 10)).thenReturn(ratingsPage);
        mockMvc.perform(get("/api/ratings")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(get("/api/transport-packages")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        PageResponse<TransportPackageResponse> pkgsPage = new PageResponse<>(List.of(), 0, 10, 0, 0, true);
        when(transportPackageService.getTransportPackagesPage(0, 10)).thenReturn(pkgsPage);
        mockMvc.perform(get("/api/transport-packages")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Blank FCM token rejected by @Valid -> 400
        mockMvc.perform(post("/api/fcm/register")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fcmToken\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        // Valid FCM token delegates to FcmTokenService
        mockMvc.perform(post("/api/fcm/register")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fcmToken\":\"tok-123\",\"deviceInfo\":\"Android\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        verify(fcmTokenService).registerToken(10L, "tok-123", "Android");
    }

    @Test
    void removedStatusBypassEndpointsAndIdor_shouldBeBlocked() throws Exception {
        mockMvc.perform(post("/api/transport-services/1/status")
                        .param("status", "COMPLETED")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().is4xxClientError());

        mockMvc.perform(patch("/api/transport-packages/1/status")
                        .param("status", "COMPLETED")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().is4xxClientError());

        mockMvc.perform(patch("/api/transport-passengers/1/status")
                        .param("status", "COMPLETED")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().is4xxClientError());

        doThrow(new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Forbidden"))
                .when(itemImageService).deleteImage(eq(5L), eq(7L), any(JwtPrincipal.class));

        mockMvc.perform(delete("/api/items/5/images/7")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("AUTH_003"));
    }

    @Test
    void productionNotificationLogoutAndItemRatingsEndpoints_shouldWorkAndEnforceAuth() throws Exception {
        // Logout requires authentication
        mockMvc.perform(post("/api/logout"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/logout")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"sample-refresh\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        verify(authService).logout(any(), any(JwtPrincipal.class));

        // Notification read-all, unread-count, single read, delete
        when(notificationService.markAllAsRead(any(JwtPrincipal.class))).thenReturn(3);
        mockMvc.perform(patch("/api/notifications/read-all")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.updatedCount").value(3));

        when(notificationService.getUnreadCount(any(JwtPrincipal.class))).thenReturn(5L);
        mockMvc.perform(get("/api/notifications/unread-count")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unreadCount").value(5));

        NotificationResponse readDto = new NotificationResponse();
        readDto.setId(7L);
        readDto.setIsRead(true);
        when(notificationService.markAsReadResponse(eq(7L), any(JwtPrincipal.class))).thenReturn(readDto);
        mockMvc.perform(patch("/api/notifications/7/read")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isRead").value(true));

        mockMvc.perform(delete("/api/notifications/7")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Public GET /api/items/{itemId}/ratings
        ItemRatingsResponse itemRatings = new ItemRatingsResponse(
                10L, 4.75, 2L, new PageResponse<>(List.of(), 0, 10, 2L, 1, true));
        when(ratingService.getItemRatings(10L, 0, 10)).thenReturn(itemRatings);

        mockMvc.perform(get("/api/items/10/ratings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.itemId").value(10))
                .andExpect(jsonPath("$.data.averageRating").value(4.75));
    }
}

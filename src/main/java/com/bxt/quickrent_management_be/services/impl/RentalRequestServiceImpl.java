package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.reponse.RentalRequestResponse;
import com.bxt.quickrent_management_be.dto.request.RentalRequestRequest;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.RentalRequestMapper;
import com.bxt.quickrent_management_be.repositories.ItemRepository;
import com.bxt.quickrent_management_be.repositories.RentalRequestRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.RentalRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;


@Service
@Transactional
public class RentalRequestServiceImpl implements RentalRequestService {

    @Autowired
    private RentalRequestRepository rentalRequestRepository;


    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private RentalRequestMapper rentalRequestMapper;

    @Override
    public RentalRequestResponse createRentalRequest(RentalRequestRequest requestDto,Long userId) {
        Item item = itemRepository.findById(requestDto.getItemId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Item not found"));

        User renter = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found"));

        if (item.getOwner().getId().equals(renter.getId())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Bạn không thể thuê sản phẩm của chính mình.");
        }

        RentalRequest rentalRequest = rentalRequestMapper.toEntity(requestDto);
        rentalRequest.setItem(item);
        rentalRequest.setRenter(renter);
        rentalRequest.setStatus("PENDING");
        rentalRequest.setLatFrom(item.getOwner().getLatitude());
        rentalRequest.setLngFrom(item.getOwner().getLongitude());
        rentalRequest.setCreatedAt(Instant.now());

        RentalRequest savedRequest = rentalRequestRepository.save(rentalRequest);
        return rentalRequestMapper.toResponse(savedRequest);
    }



    @Override
    public RentalRequestResponse getRentalRequestById(Long id) {
        RentalRequest rentalRequest = rentalRequestRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Không tìm thấy RentalRequest với id: " + id));
        return rentalRequestMapper.toResponse(rentalRequest);
    }


    @Override
    public RentalRequestResponse updateRentalRequest(Long id, RentalRequestRequest requestDto) {
        RentalRequest existing = rentalRequestRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Không tìm thấy RentalRequest với id: " + id));

        rentalRequestMapper.updateRentalRequestFromDto(existing ,requestDto);
        existing.setUpdatedAt(Instant.now());

        RentalRequest saved = rentalRequestRepository.save(existing);
        return rentalRequestMapper.toResponse(saved);
    }

    @Override
    public RentalRequestResponse updateRentalRequestStatus(Long id, String newStatus, JwtPrincipal principal) {
        RentalRequest request = rentalRequestRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Không tìm thấy RentalRequest với id: " + id));

        User currentUser = userRepository.findById(principal.userId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found"));

        switch (newStatus.toUpperCase()) {
            case "CONFIRMED":
                if (!request.getItem().getOwner().getId().equals(currentUser.getId())) {
                    throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Chỉ chủ sở hữu mới có quyền xác nhận yêu cầu.");
                }
                if (!"PENDING".equals(request.getStatus())) {
                    throw new BusinessException(ErrorCode.INVALID_REQUEST, "Chỉ có thể xác nhận các yêu cầu đang chờ.");
                }
                request.setStatus("CONFIRMED");
                Item item = request.getItem();
                item.setAvailabilityStatus("RENTED");
                itemRepository.save(item);
                List<RentalRequest> conflictingRequests = rentalRequestRepository.findConflictingRequests(
                        item.getId(),
                        request.getId(),
                        request.getRentalStartTime(),
                        request.getRentalEndTime()
                );
                conflictingRequests.forEach(req -> req.setStatus("REJECTED"));
                rentalRequestRepository.saveAll(conflictingRequests);
                // TODO: Gửi notification cho các user bị từ chối
                break;

            case "CANCELLED":
                if (!request.getRenter().getId().equals(currentUser.getId())) {
                    throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Bạn không có quyền hủy yêu cầu này.");
                }
                if (!"PENDING".equals(request.getStatus()) && !"CONFIRMED".equals(request.getStatus())) {
                    throw new BusinessException(ErrorCode.INVALID_REQUEST, "Không thể hủy yêu cầu ở trạng thái này.");
                }
                request.setStatus("CANCELLED");
                // Nếu hủy khi đã CONFIRMED, cần cập nhật lại item thành AVAILABLE
                if ("CONFIRMED".equals(request.getStatus())) {
                    request.getItem().setAvailabilityStatus("AVAILABLE");
                }
                break;

            case "COMPLETED":
                if (!request.getItem().getOwner().getId().equals(currentUser.getId())) {
                    throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Chỉ chủ sở hữu mới có quyền hoàn thành yêu cầu.");
                }
                if (!"CONFIRMED".equals(request.getStatus())) {
                    throw new BusinessException(ErrorCode.INVALID_REQUEST, "Yêu cầu phải được xác nhận trước khi hoàn thành.");
                }
                request.setStatus("COMPLETED");
                request.getItem().setAvailabilityStatus("AVAILABLE");
                break;


            default:
                throw new BusinessException(ErrorCode.INVALID_REQUEST, "Trạng thái cập nhật không hợp lệ: " + newStatus);
        }

        request.setUpdatedAt(Instant.now());
        RentalRequest saved = rentalRequestRepository.save(request);
        return rentalRequestMapper.toResponse(saved);
    }

    @Override
    public void deleteRentalRequest(Long id) {
        RentalRequest existing = rentalRequestRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Không tìm thấy RentalRequest với id: " + id));

        rentalRequestRepository.delete(existing);
    }

    @Override
    public Page<RentalRequestResponse> getRentalRequestByUser(Long id, int page, int size) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "Không tìm thấy người dùng với id: " + id));

        // Tạo đối tượng Pageable để phân trang và sắp xếp
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<RentalRequest> rentalRequestPage = rentalRequestRepository.findByItemOwner(user, pageable);

        // Dùng map để chuyển đổi Page<Entity> sang Page<DTO>
        return rentalRequestPage.map(rentalRequestMapper::toResponse);
    }

    @Override
    public Page<RentalRequestResponse> getRentalRequestByRenterUser(Long renterId, int page, int size) {
        User renter = userRepository.findById(renterId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "Không tìm thấy người dùng với id: " + renterId));

        // Tạo đối tượng Pageable
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<RentalRequest> rentalRequestPage = rentalRequestRepository.findByRenter(renter, pageable);

        return rentalRequestPage.map(rentalRequestMapper::toResponse);
    }

}

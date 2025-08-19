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
import com.bxt.quickrent_management_be.services.RentalRequestService;
import org.springframework.beans.factory.annotation.Autowired;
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
    public RentalRequestResponse updateRentalRequestStatus(Long id, String status) {
        RentalRequest existing = rentalRequestRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Không tìm thấy RentalRequest với id: " + id));

        existing.setStatus(status);
        existing.setUpdatedAt(Instant.now());

        RentalRequest saved = rentalRequestRepository.save(existing);
        return rentalRequestMapper.toResponse(saved);
    }


    @Override
    public void deleteRentalRequest(Long id) {
        RentalRequest existing = rentalRequestRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Không tìm thấy RentalRequest với id: " + id));

        rentalRequestRepository.delete(existing);
    }

    @Override
    public List<RentalRequestResponse> getRentalRequestByUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "Không tìm thấy người dùng với id: " + id));

        List<RentalRequest> rentalRequests = rentalRequestRepository.findByRenter(user);
        return rentalRequestMapper.toResponseList(rentalRequests);
    }


}

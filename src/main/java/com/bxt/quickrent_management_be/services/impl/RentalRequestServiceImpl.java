package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.reponse.RentalRequestResponse;
import com.bxt.quickrent_management_be.dto.request.RentalRequestRequest;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.mappers.RentalRequestMapper;
import com.bxt.quickrent_management_be.repositories.RentalRequestRepository;
import com.bxt.quickrent_management_be.services.RentalRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


@Service
@Transactional
public class RentalRequestServiceImpl implements RentalRequestService {

    @Autowired
    private RentalRequestRepository rentalRequestRepository;

    @Autowired
    private RentalRequestMapper rentalRequestMapper;

    @Override
    public RentalRequestResponse createRentalRequest(RentalRequestRequest requestDto) {
        RentalRequest rentalRequest = rentalRequestMapper.toEntity(requestDto);
        RentalRequest saved = rentalRequestRepository.save(rentalRequest);
        return rentalRequestMapper.toResponse(saved);
    }


    @Override
    public RentalRequestResponse getRentalRequestById(Long id) {
        RentalRequest rentalRequest = rentalRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy RentalRequest với id: " + id));
        return rentalRequestMapper.toResponse(rentalRequest);
    }


    @Override
    public RentalRequestResponse updateRentalRequest(Long id, RentalRequestRequest requestDto) {
        RentalRequest existing = rentalRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy RentalRequest với id: " + id));

        // Ví dụ kiểm tra trùng username
        if (/* username đã tồn tại */ false) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username đã tồn tại");
        }

        RentalRequest updated = rentalRequestMapper.toEntity(requestDto);
        updated.setId(existing.getId());

        RentalRequest saved = rentalRequestRepository.save(updated);
        return rentalRequestMapper.toResponse(saved);
    }


    @Override
    public void deleteRentalRequest(Long id) {
        RentalRequest existing = rentalRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy RentalRequest với id: " + id));

        rentalRequestRepository.delete(existing);
    }


}

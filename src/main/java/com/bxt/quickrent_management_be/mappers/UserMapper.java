package com.bxt.quickrent_management_be.mappers;


import com.bxt.quickrent_management_be.dto.reponse.RegisterResponse;
import com.bxt.quickrent_management_be.dto.request.RegisterRequest;
import com.bxt.quickrent_management_be.entities.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    // Map từ DTO đăng ký sang entity để lưu DB
    User toEntity(RegisterRequest request);

    // Map từ entity sang DTO phản hồi sau khi đăng ký (nếu cần)
    RegisterResponse toRegisterResponse(User user);
}
package com.bxt.quickrent_management_be.mappers;

import com.bxt.quickrent_management_be.dto.response.LoginResponse;
import com.bxt.quickrent_management_be.dto.response.RegisterResponse;
import com.bxt.quickrent_management_be.dto.response.UserResponse;
import com.bxt.quickrent_management_be.dto.request.RegisterRequest;
import com.bxt.quickrent_management_be.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "avatarUrl", ignore = true)
    @Mapping(target = "createdAt",ignore = true)
    @Mapping(target = "role",ignore = true)
    @Mapping(target = "isActive",ignore = true)
    User toEntity(RegisterRequest request);

    UserResponse toResponse(User user);

    RegisterResponse toRegisterResponse(User savedUser);

    List<UserResponse> toResponseList(List<User> users);

    @Mapping(target = "userId", source = "id")
    LoginResponse toLoginResponse(User user);
}

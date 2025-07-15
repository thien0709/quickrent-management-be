package com.bxt.quickrent_management_be.mappers;


import com.bxt.quickrent_management_be.dto.reponse.RegisterResponse;
import com.bxt.quickrent_management_be.dto.reponse.UserResponse;
import com.bxt.quickrent_management_be.dto.request.RegisterRequest;
import com.bxt.quickrent_management_be.entities.User;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {


    // Đăng ký: từ form => entity
    User toEntity(RegisterRequest request);

    // Sau khi đăng ký xong => trả lại frontend
    RegisterResponse toRegisterResponse(User user);

    // Get thông tin user, update xong return,...
    UserResponse toResponse(User user);

    // Nếu có update từ UserRequest => User thì cần thêm:
//    User updateEntity(UserRequest request); // nếu bạn cần dùng

    List<UserResponse> toResponseList(List<User> users);


}
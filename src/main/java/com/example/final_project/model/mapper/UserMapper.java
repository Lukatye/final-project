package com.example.final_project.model.mapper;


import com.example.final_project.model.domain.database.UserEntity;
import com.example.final_project.model.dto.UserDetailDto;

public class UserMapper {


    public static UserDetailDto toUserDetailDto(UserEntity userEntity) {
        return new UserDetailDto(userEntity.getId(), userEntity.getUsername(), userEntity.getFirstName(),
                userEntity.getLastName(), userEntity.getEmail(), userEntity.getUserStatus());
    }

}

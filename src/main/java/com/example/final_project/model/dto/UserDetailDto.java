package com.example.final_project.model.dto;

import com.example.final_project.model.enums.UserStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
public class UserDetailDto extends UserDto {

    private Long userId;

    private UserStatus userStatus;

    public UserDetailDto(Long userId, String username, String firstName, String lastName, String email, UserStatus userStatus) {
        this.userId = userId;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.userStatus = userStatus;
    }

}

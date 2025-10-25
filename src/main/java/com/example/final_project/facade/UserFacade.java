package com.example.final_project.facade;

import com.example.final_project.model.domain.database.UserEntity;
import com.example.final_project.model.dto.UserDetailDto;
import com.example.final_project.model.mapper.UserMapper;
import com.example.final_project.model.param.filterparams.UserFilterParam;
import com.example.final_project.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserFacade {

    private final UserService userService;



    public Page<UserDetailDto> getFilteredUsers(UserFilterParam userFilterParam) {

        return userService.getFilteredUsers(userFilterParam).map(UserMapper::toUserDetailDto);
    }

    public UserDetailDto getUserById(Long userId) {

        UserEntity user = userService.findByUserId(userId).orElseThrow(()->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found!"));

        return UserMapper.toUserDetailDto(user);
    }

}

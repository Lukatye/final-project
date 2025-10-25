package com.example.final_project.util;

import com.example.final_project.service.AuthService;
import com.example.final_project.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("UserValidator")
@RequiredArgsConstructor
public class UserValidator {
    private final UserService userService;

    public boolean checkOwnership(Long userId) {
        return userId == AuthService.getPrincipalDatabaseId();
    }

    public boolean hasStatus(Long userId, String status) {
        return userService.findByUserId(userId)
                .map(u -> u.getUserStatus().name().equalsIgnoreCase(status))
                .orElse(false);
    }

    public boolean checkIfAdmin(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));


    }

}

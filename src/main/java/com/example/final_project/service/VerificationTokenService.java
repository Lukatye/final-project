package com.example.final_project.service;

import com.example.final_project.model.domain.database.UserEntity;
import com.example.final_project.model.domain.database.VerificationTokenEntity;
import com.example.final_project.repository.VerificationTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VerificationTokenService {
    private final VerificationTokenRepository tokenRepo;

    public VerificationTokenEntity findByToken(String token){
        return tokenRepo.findByToken(token).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid token"));
    }

    public VerificationTokenEntity findByUser(UserEntity user){
        return tokenRepo.findByUser(user).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid token"));
    }

    public void deleteToken(VerificationTokenEntity vt){
        tokenRepo.delete(vt);
    }
}

package com.example.final_project.repository;

import com.example.final_project.model.domain.database.UserEntity;
import com.example.final_project.model.domain.database.VerificationTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VerificationTokenRepository extends JpaRepository<VerificationTokenEntity, Long> {
    Optional<VerificationTokenEntity> findByToken(String token);
    Optional<VerificationTokenEntity> findByUser(UserEntity user);
    void deleteByUser(UserEntity user);
    void deleteByToken(String token);
}

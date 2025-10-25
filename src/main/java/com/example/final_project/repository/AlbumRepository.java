package com.example.final_project.repository;

import com.example.final_project.model.domain.database.AlbumEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlbumRepository extends JpaRepository<AlbumEntity, Long> {


    @Query("select a from AlbumEntity a where a.createdBy.id = :userId")
    Page<AlbumEntity> findAllAlbumsByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("select a from AlbumEntity a where a.createdBy.id = :userId")
    List<AlbumEntity> findAllAlbumsByUserIdList(@Param("userId") Long userId);

    Page<AlbumEntity> findAllByCreatedByUsernameContainingIgnoreCase(String username, Pageable pageable);
}

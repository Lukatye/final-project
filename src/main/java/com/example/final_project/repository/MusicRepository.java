package com.example.final_project.repository;

import com.example.final_project.model.domain.database.AlbumEntity;
import com.example.final_project.model.domain.database.MusicEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MusicRepository extends JpaRepository<MusicEntity, Long> {

    List<MusicEntity> findAllByAlbums(AlbumEntity album);

    Page<MusicEntity> findAllByAlbumsAlbumId(Long albumId, Pageable pageable);

    List<MusicEntity> findAllByCreatedById(Long userId);

    Page<MusicEntity> findAllByCreatedByUsernameContainingIgnoreCase(String username, Pageable pageable);
}

package com.example.final_project.service;

import com.example.final_project.model.domain.database.AlbumEntity;
import com.example.final_project.repository.AlbumRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AlbumService {

    private final AlbumRepository albumRepository;

    @Transactional
    public List<AlbumEntity> getAllAlbums() {
        return albumRepository.findAll();
    }

    @Transactional
    public AlbumEntity saveAlbum(AlbumEntity album) {
        return albumRepository.saveAndFlush(album);
    }

    @Transactional
    public Optional<AlbumEntity> findAlbumById(Long albumId) {
        return albumRepository.findById(albumId);
    }

    @Transactional
    public Page<AlbumEntity> getAlbumsByUsername(String username, Pageable pageable) {
        return albumRepository.findAllByCreatedByUsernameContainingIgnoreCase(username, pageable) ;
    }

    @Transactional
    public Page<AlbumEntity> getAlbumsByUserId(Long userId, Pageable pageable) {
        return albumRepository.findAllAlbumsByUserId(userId, pageable);
    }

    @Transactional
    public List<AlbumEntity> getAlbumsByUserIdList(Long userId) {
        return albumRepository.findAllAlbumsByUserIdList(userId);
    }


}

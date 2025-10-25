package com.example.final_project.service;

import com.example.final_project.model.domain.database.AlbumEntity;
import com.example.final_project.model.domain.database.MusicEntity;
import com.example.final_project.model.domain.database.UserEntity;
import com.example.final_project.model.enums.MusicStatus;
import com.example.final_project.repository.MusicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MusicService {

    private final MusicRepository musicRepository;

    @Transactional
    public Optional<MusicEntity> findByMusicId(Long musicId) {
        return musicRepository.findById(musicId);
    }

    @Transactional
    public void saveMusic(MusicEntity music) {
        musicRepository.saveAndFlush(music);
    }

    public void userDeactivate(UserEntity user) {
        List<MusicEntity> musics = musicRepository.findAllByCreatedById(user.getId()).stream()
                .filter(m-> m.getMusicStatus() == MusicStatus.ACTIVE).toList();

        for (MusicEntity music : musics) {
            music.setMusicStatus(MusicStatus.USERDEACTIVATED);
        }

        musicRepository.saveAllAndFlush(musics);
    }

    public void userActivate(UserEntity user) {
        List<MusicEntity> musics = musicRepository.findAllByCreatedById(user.getId()).stream()
                .filter(m-> m.getMusicStatus() == MusicStatus.USERDEACTIVATED).toList();
        MusicEntity musicEntity = new MusicEntity();
        for (MusicEntity music : musics) {
            music.setMusicStatus(MusicStatus.ACTIVE);
        }

        musicRepository.saveAllAndFlush(musics);
    }

    public void deleteAlbumMusics(AlbumEntity album) {
        List<MusicEntity> musics = musicRepository.findAllByAlbums(album).stream()
                .filter(m-> m.getMusicStatus() == MusicStatus.ACTIVE).toList();

        for (MusicEntity music : musics) {
            music.setMusicStatus(MusicStatus.DELETED);
        }

        musicRepository.saveAllAndFlush(musics);
    }


    public Page<MusicEntity> getMusicsByAlbumId(Long albumId, Pageable pageable) {
        return musicRepository.findAllByAlbumsAlbumId(albumId, pageable);
    }
}

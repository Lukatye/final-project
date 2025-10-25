package com.example.final_project.model.mapper;


import com.example.final_project.model.domain.database.MusicEntity;
import com.example.final_project.model.dto.MusicDetailDto;
import com.example.final_project.model.dto.MusicDto;

public class MusicMapper {

    public static MusicDto toMusicDto(MusicEntity musicEntity) {
        return new MusicDto(musicEntity.getMusicId(), musicEntity.getMusicName(), musicEntity.getMusicGenre());
    }

    public static MusicDetailDto toMusicDetailDto(MusicEntity musicEntity) {
        return new MusicDetailDto(musicEntity.getMusicName(), musicEntity.getMusicGenre(),
                musicEntity.getAlbums(), musicEntity.getCreatedAt(), musicEntity.getUpdatedAt());
    }

}

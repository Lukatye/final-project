package com.example.final_project.model.mapper;


import com.example.final_project.model.domain.database.AlbumEntity;
import com.example.final_project.model.dto.AlbumDto;

public class AlbumMapper {

    public static AlbumDto toAlbumDto(AlbumEntity albumEntity) {

        return new AlbumDto(albumEntity.getAlbumName());
    }

}

package com.example.final_project.model.dto;

import com.example.final_project.model.domain.database.AlbumEntity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Set;

@Getter
@Setter
public class MusicDetailDto extends MusicDto {

    private Set<AlbumEntity> albums;

    private LocalDate addTime;

    private LocalDate updateTime;

    public MusicDetailDto(String musicName, String musicGenre, Set<AlbumEntity> albums, LocalDate addTime, LocalDate updateTime) {
        this.musicName=musicName;
        this.musicGenre=musicGenre;
        this.albums=albums;
        this.addTime=addTime;
        this.updateTime=updateTime;
    }

}

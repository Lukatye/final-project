package com.example.final_project.model.domain.database;

import com.example.final_project.model.enums.AlbumStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@RequiredArgsConstructor
@Entity
@Table(name = "albums")
public class AlbumEntity extends TableDates {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long albumId;

    private String albumName;

    @Enumerated(EnumType.STRING)
    private AlbumStatus albumStatus;

    @ManyToMany
    @JoinTable(
            name = "album_musics",
            joinColumns = @JoinColumn(name = "album_id"),
            inverseJoinColumns = @JoinColumn(name = "music_id")
    )
    private Set<MusicEntity> musics;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private UserEntity createdBy;
}

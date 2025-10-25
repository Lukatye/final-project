package com.example.final_project.model.domain.database;

import com.example.final_project.model.enums.MusicStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Entity
@Table
@Getter
@Setter
@RequiredArgsConstructor
public class MusicEntity extends TableDates {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long musicId;

    private String musicName;
    private String musicGenre;
    private String authorName;

    @Enumerated(EnumType.STRING)
    private MusicStatus musicStatus;

    @ManyToMany(mappedBy = "musics")
    private Set<AlbumEntity> albums;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private UserEntity createdBy;
}

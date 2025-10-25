package com.example.final_project.model.param;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MoveCopyMusicParam {
    private Long musicId;
    private Long toAlbumId;
}

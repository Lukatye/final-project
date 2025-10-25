package com.example.final_project.controller;

import com.example.final_project.facade.MusicFacade;
import com.example.final_project.model.dto.MusicDetailDto;
import com.example.final_project.model.dto.MusicDto;
import com.example.final_project.model.param.AddMusicParam;
import com.example.final_project.model.param.ModifyMusicParam;
import com.example.final_project.model.param.MoveCopyMusicParam;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/{albumId}/musics")
@RequiredArgsConstructor
public class MusicController {

    private final MusicFacade musicFacade;

    @GetMapping
    @Operation(security = @SecurityRequirement(name = "bearer-token"))
    public ResponseEntity<List<MusicDto>> getAllMusics(@PathVariable Long albumId,
                                                       @RequestParam(value = "page", defaultValue = "0", required = false) int page,
                                                       @RequestParam(value = "size", defaultValue = "10", required = false) int size,
                                                       @RequestParam(value = "direction", defaultValue = "ASC", required = false) Sort.Direction direction,
                                                       @RequestParam(value = "sort", defaultValue = "musicId", required = false) String sort) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort));
        return new ResponseEntity<>(musicFacade.getAllMusics(albumId, pageable), HttpStatus.OK);
    }

    @GetMapping("/music")
    @Operation(security = @SecurityRequirement(name = "bearer-token"))
    public ResponseEntity<MusicDetailDto> getMusicById(@PathVariable Long albumId,
                                                       @RequestParam("music_id") Long musicId) {
        return new ResponseEntity<>(musicFacade.getMusicById(albumId, musicId), HttpStatus.OK);
    }

    @PostMapping("/add")
    @Operation(security = @SecurityRequirement(name = "bearer-token"))
    @PreAuthorize("hasRole('ADMIN') or hasRole('ARTIST')")
    public ResponseEntity<MusicDetailDto> addMusic(@PathVariable Long albumId,
                                                   @RequestBody AddMusicParam addMusicParam) {
        return new ResponseEntity<>(musicFacade.addMusic(albumId, addMusicParam), HttpStatus.CREATED);
    }

    @PatchMapping("/modify")
    @Operation(security = @SecurityRequirement(name = "bearer-token"))
    @PreAuthorize("hasRole('ADMIN') or hasRole('ARTIST')")
    public ResponseEntity<MusicDetailDto> modifyMusic(@RequestBody ModifyMusicParam modifyMusicParam) {
        return new ResponseEntity<>(musicFacade.modifyMusic(modifyMusicParam), HttpStatus.OK);
    }

    @PostMapping("/copy")
    @Operation(security = @SecurityRequirement(name = "bearer-token"))
    @PreAuthorize("hasRole('ADMIN') or hasRole('ARTIST')")
    public ResponseEntity<MusicDetailDto> copyMusic(@PathVariable Long albumId,
                                                    @RequestBody MoveCopyMusicParam moveCopyMusicParam) {
        return new ResponseEntity<>(musicFacade.copyMusic(albumId, moveCopyMusicParam), HttpStatus.CREATED);
    }

    @PostMapping("/move")
    @Operation(security = @SecurityRequirement(name = "bearer-token"))
    @PreAuthorize("hasRole('ADMIN') or hasRole('ARTIST')")
    public ResponseEntity<MusicDetailDto> moveMusic(@PathVariable Long albumId,
                                                    @RequestBody MoveCopyMusicParam moveCopyMusicParam) {
        return new ResponseEntity<>(musicFacade.moveMusic(albumId, moveCopyMusicParam), HttpStatus.OK);
    }

    @DeleteMapping("/delete")
    @Operation(security = @SecurityRequirement(name = "bearer-token"))
    @PreAuthorize("hasRole('ADMIN') or hasRole('ARTIST')")
    public ResponseEntity<Void> deleteMusic(@RequestParam("music_id") Long musicId) {
        musicFacade.deleteMusic(musicId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

}

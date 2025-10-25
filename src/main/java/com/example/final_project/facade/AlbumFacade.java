package com.example.final_project.facade;

import com.example.final_project.model.domain.database.AlbumEntity;
import com.example.final_project.model.domain.database.UserEntity;
import com.example.final_project.model.dto.AlbumDto;
import com.example.final_project.model.enums.AlbumStatus;
import com.example.final_project.model.enums.UserStatus;
import com.example.final_project.model.mapper.AlbumMapper;
import com.example.final_project.model.param.AddAlbumParam;
import com.example.final_project.service.AlbumService;
import com.example.final_project.service.AuthService;
import com.example.final_project.service.UserService;
import com.example.final_project.util.UserValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AlbumFacade {

    private final AlbumService albumService;
    private final UserService userService;
    private final UserValidator userValidator;

    @Transactional
    public List<AlbumDto> getAlbums(Long userId, Pageable pageable) {

        Long principalId = AuthService.getPrincipalDatabaseId();

        UserEntity user = userService.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found!"));

        if (user.getUserStatus() == UserStatus.DEACTIVATED)
            throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "User deactivated!");

        if (userValidator.checkIfAdmin() || Objects.equals(user.getId(), principalId)) {
            List<AlbumEntity> allAlbums = albumService.getAlbumsByUserId(userId, pageable).stream()
                    .filter(a -> a.getAlbumStatus() == AlbumStatus.ACTIVE)
                    .toList();

            return allAlbums.stream().map(AlbumMapper::toAlbumDto).toList();
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "You have no access to this user's albums!");
        }
    }

    public AlbumDto addAlbum(Long userId, AddAlbumParam addAlbumParam) {

        Long principalId = AuthService.getPrincipalDatabaseId();

        UserEntity user = userService.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found!"));

        if (user.getUserStatus() == UserStatus.DEACTIVATED)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User deactivated!");

        if (userValidator.checkIfAdmin() || Objects.equals(user.getId(), principalId)) {

            List<AlbumEntity> sameNameAlbums = albumService.getAlbumsByUserIdList(userId).stream()
                    .filter(a -> a.getAlbumName().equals(addAlbumParam.getAlbumName()) && a.getAlbumStatus() == AlbumStatus.ACTIVE)
                    .toList();
            if (!sameNameAlbums.isEmpty())
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Album with this name already exists!");

            AlbumEntity album = new AlbumEntity();
            album.setAlbumName(addAlbumParam.getAlbumName());
            album.setCreatedBy(user);
            album.setAlbumStatus(AlbumStatus.ACTIVE);
            albumService.saveAlbum(album);

            return AlbumMapper.toAlbumDto(album);
        } else {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You have no access to create an album for this user!");
        }
    }

    @Transactional
    public AlbumDto deleteAlbum(Long albumId) {

        Long principalId = AuthService.getPrincipalDatabaseId();

        AlbumEntity album = albumService.findAlbumById(albumId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Album not found!"));

        if (album.getCreatedBy().getUserStatus() == UserStatus.DEACTIVATED)
            throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "User deactivated!");

        if (userValidator.checkIfAdmin() || Objects.equals(album.getCreatedBy().getId(), principalId)) {

            if (album.getAlbumStatus() == AlbumStatus.DELETED)
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Album already deleted!");

            album.setAlbumStatus(AlbumStatus.DELETED);
            albumService.saveAlbum(album);

            return AlbumMapper.toAlbumDto(album);
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "You have no access to this album!");
        }
    }

    @Transactional
    public List<AlbumDto> getAllAlbumsByUserId(Long userId, Pageable pageable) {

        UserEntity user = userService.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found!"));

        if (user.getUserStatus() == UserStatus.DEACTIVATED)
            throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "User deactivated!");

        return albumService.getAlbumsByUserId(user.getId(), pageable).map(AlbumMapper::toAlbumDto).toList();
    }

}

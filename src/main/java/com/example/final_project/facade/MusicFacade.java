package com.example.final_project.facade;

import com.example.final_project.model.domain.database.AlbumEntity;
import com.example.final_project.model.domain.database.MusicEntity;
import com.example.final_project.model.domain.database.UserEntity;
import com.example.final_project.model.dto.MusicDto;
import com.example.final_project.model.dto.MusicDetailDto;
import com.example.final_project.model.enums.AlbumStatus;
import com.example.final_project.model.enums.MusicStatus;
import com.example.final_project.model.enums.UserRole;
import com.example.final_project.model.enums.UserStatus;
import com.example.final_project.model.mapper.MusicMapper;
import com.example.final_project.model.param.AddMusicParam;
import com.example.final_project.model.param.ModifyMusicParam;
import com.example.final_project.model.param.MoveCopyMusicParam;
import com.example.final_project.service.AlbumService;
import com.example.final_project.service.AuthService;
import com.example.final_project.service.MusicService;
import com.example.final_project.service.UserService;
import com.example.final_project.util.UserValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class MusicFacade {

    private final MusicService musicService;
    private final AlbumService albumService;
    private final UserService userService;
    private final UserValidator userValidator;

    private void isPrincipalActivated() {
        Long principalId = AuthService.getPrincipalDatabaseId();

        UserEntity principal = userService.findByUserId(principalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found!"));
        if (principal.getUserStatus() == UserStatus.DEACTIVATED)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User deactivated!");
        if (principal.getUserStatus() == UserStatus.PENDING)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account not verified!");
    }

    @Transactional
    public List<MusicDto> getAllMusics(Long albumId, Pageable pageable) {
        isPrincipalActivated();
        Long principalId = AuthService.getPrincipalDatabaseId();

        AlbumEntity album = albumService.findAlbumById(albumId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Album not found!"));

        Long albumOwnerId = album.getCreatedBy().getId();

        if (userValidator.checkIfAdmin() || userValidator.checkOwnership(albumOwnerId)) {

            if (album.getCreatedBy().getUserStatus() == UserStatus.DEACTIVATED)
                throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "Owner deactivated!");
            if (album.getCreatedBy().getUserStatus() == UserStatus.PENDING)
                throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "Account not verified!");
            else if (album.getAlbumStatus() == AlbumStatus.DELETED)
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Album deleted!");
            else
                // keep using service paged query if you have one
                return musicService.getMusicsByAlbumId(albumId, pageable).stream()
                        .filter(m -> m.getMusicStatus() == MusicStatus.ACTIVE)
                        .map(MusicMapper::toMusicDto)
                        .toList();

        } else
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have permission to access " + album.getAlbumName() + "!");
    }

    @Transactional
    public MusicDetailDto getMusicById(Long albumId, Long musicId) {
        isPrincipalActivated();

        MusicEntity music = musicService.findByMusicId(musicId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Music not found!"));

        boolean belongs = music.getAlbums().stream().anyMatch(a -> Objects.equals(a.getAlbumId(), albumId));
        if (!belongs)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wrong album!");

        AlbumEntity album = albumService.findAlbumById(albumId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Album not found!"));

        Long albumOwnerId = album.getCreatedBy().getId();

        if (userValidator.checkIfAdmin() || userValidator.checkOwnership(albumOwnerId)) {

            if (album.getCreatedBy().getUserStatus() == UserStatus.DEACTIVATED)
                throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "Owner deactivated!");
            else if (music.getMusicStatus() == MusicStatus.DELETED)
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Music deleted!");
            else
                return MusicMapper.toMusicDetailDto(music);

        } else
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have permission to access " + album.getAlbumName() + "!");
    }

    @Transactional
    public MusicDetailDto addMusic(Long albumId, AddMusicParam addMusicParam) {
        isPrincipalActivated();
        Long principalId = AuthService.getPrincipalDatabaseId();

        AlbumEntity album = albumService.findAlbumById(albumId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Album not found!"));

        Long albumOwnerId = album.getCreatedBy().getId();

        if (userValidator.checkIfAdmin() || userValidator.checkOwnership(albumOwnerId)) {

            if (album.getCreatedBy().getUserStatus() == UserStatus.DEACTIVATED)
                throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "Owner deactivated!");
            else if (album.getAlbumStatus() == AlbumStatus.DELETED)
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Album deleted!");
            else if (album.getCreatedBy().getRole() == UserRole.ROLE_LISTENER){
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User not artist!");
            }
            else{

                List<MusicEntity> sameNameMusics = album.getMusics().stream()
                        .filter(m -> m.getMusicName().equals(addMusicParam.getMusicName()) && m.getMusicStatus() == MusicStatus.ACTIVE)
                        .toList();

                if (!sameNameMusics.isEmpty())
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Music with the same name already exists!");

                MusicEntity music = new MusicEntity();
                music.setMusicName(addMusicParam.getMusicName());
                music.setMusicGenre(addMusicParam.getMusicGenre());
                music.setAuthorName(addMusicParam.getAuthorName());
                music.setMusicStatus(MusicStatus.ACTIVE);

                UserEntity principal = userService.findByUserId(principalId)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found!"));
                music.setCreatedBy(principal);

                music.setAlbums(new HashSet<>());
                music.getAlbums().add(album);
                album.getMusics().add(music);

                musicService.saveMusic(music);
                albumService.saveAlbum(album);

                return MusicMapper.toMusicDetailDto(music);
            }

        } else
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have permission to access this album!");
    }

    @Transactional
    public MusicDetailDto modifyMusic(ModifyMusicParam modifyMusicParam) {
        isPrincipalActivated();
        MusicEntity music = musicService.findByMusicId(modifyMusicParam.getMusicId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Music not found!"));

        AlbumEntity album = music.getAlbums().stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Music is not in any album!"));

        Long albumOwnerId = album.getCreatedBy().getId();

        if (userValidator.checkIfAdmin() || userValidator.checkOwnership(albumOwnerId)) {

            if (music.getMusicStatus() == MusicStatus.DELETED)
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Music deleted!");
            else {

                List<MusicEntity> sameNameMusics = album.getMusics().stream()
                        .filter(m -> m.getMusicName().equals(modifyMusicParam.getMusicName()) && m.getMusicStatus() == MusicStatus.ACTIVE && !Objects.equals(m.getMusicId(), music.getMusicId()))
                        .toList();

                if (!sameNameMusics.isEmpty())
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Music with the same name already exists!");

                music.setMusicName(modifyMusicParam.getMusicName());
                music.setMusicGenre(modifyMusicParam.getMusicGenre());
                music.setAuthorName(modifyMusicParam.getAuthorName());
                musicService.saveMusic(music);

                return MusicMapper.toMusicDetailDto(music);
            }

        } else
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have permission to access " + album.getAlbumName() + "!");
    }

    @Transactional
    public MusicDetailDto copyMusic(Long albumId, MoveCopyMusicParam param) {
        isPrincipalActivated();

        AlbumEntity fromAlbum = albumService.findAlbumById(albumId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Album not found!"));
        AlbumEntity toAlbum = albumService.findAlbumById(param.getToAlbumId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Album not found!"));
        MusicEntity music = musicService.findByMusicId(param.getMusicId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Music not found!"));

        if (fromAlbum.getAlbumId().equals(toAlbum.getAlbumId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Same album!");

        Long fromOwnerId = fromAlbum.getCreatedBy().getId();
        Long toOwnerId = toAlbum.getCreatedBy().getId();

        if (userValidator.checkIfAdmin() || userValidator.checkOwnership(fromOwnerId)) {

            if (userValidator.checkIfAdmin() || userValidator.checkOwnership(toOwnerId)) {

                if (fromAlbum.getAlbumStatus() == AlbumStatus.DELETED)
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, fromAlbum.getAlbumName() + " deleted!");
                else if (toAlbum.getAlbumStatus() == AlbumStatus.DELETED)
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, toAlbum.getAlbumName() + " deleted!");
                else if (music.getMusicStatus() == MusicStatus.DELETED)
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Music deleted!");
                else {
                    List<MusicEntity> sameNameMusics = toAlbum.getMusics().stream()
                            .filter(m -> m.getMusicName().equals(music.getMusicName()) && m.getMusicStatus() == MusicStatus.ACTIVE)
                            .toList();

                    if (!sameNameMusics.isEmpty())
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Music with the same name already exists!");

                    MusicEntity newMusic = new MusicEntity();
                    newMusic.setMusicName(music.getMusicName());
                    newMusic.setMusicGenre(music.getMusicGenre());
                    newMusic.setAuthorName(music.getAuthorName());
                    newMusic.setMusicStatus(MusicStatus.ACTIVE);

                    // createdBy -> copy owner is the principal
                    UserEntity principal = userService.findByUserId(AuthService.getPrincipalDatabaseId())
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found!"));
                    newMusic.setCreatedBy(principal);

                    newMusic.setAlbums(new HashSet<>());
                    newMusic.getAlbums().add(toAlbum);
                    toAlbum.getMusics().add(newMusic);

                    musicService.saveMusic(newMusic);
                    albumService.saveAlbum(toAlbum);

                    return MusicMapper.toMusicDetailDto(newMusic);
                }

            } else
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have permission to access " + toAlbum.getAlbumName() + "!");

        } else
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have permission to access " + fromAlbum.getAlbumName() + "!");
    }

    @Transactional
    public MusicDetailDto moveMusic(Long albumId, MoveCopyMusicParam param) {
        isPrincipalActivated();

        AlbumEntity fromAlbum = albumService.findAlbumById(albumId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Album not found!"));
        AlbumEntity toAlbum = albumService.findAlbumById(param.getToAlbumId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Album not found!"));
        MusicEntity music = musicService.findByMusicId(param.getMusicId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Music not found!"));

        if (fromAlbum.getAlbumId().equals(toAlbum.getAlbumId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Same album!");

        Long fromOwnerId = fromAlbum.getCreatedBy().getId();
        Long toOwnerId = toAlbum.getCreatedBy().getId();

        if (userValidator.checkIfAdmin() || userValidator.checkOwnership(fromOwnerId)) {

            if (userValidator.checkIfAdmin() || userValidator.checkOwnership(toOwnerId)) {

                if (fromAlbum.getAlbumStatus() == AlbumStatus.DELETED)
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, fromAlbum.getAlbumName() + " deleted!");
                else if (toAlbum.getAlbumStatus() == AlbumStatus.DELETED)
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, toAlbum.getAlbumName() + " deleted!");
                else if (music.getMusicStatus() == MusicStatus.DELETED)
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Music deleted!");
                else {

                    List<MusicEntity> sameNameMusics = toAlbum.getMusics().stream()
                            .filter(m -> m.getMusicName().equals(music.getMusicName()) && m.getMusicStatus() == MusicStatus.ACTIVE)
                            .toList();

                    if (!sameNameMusics.isEmpty())
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Music with the same name already exists!");

                    fromAlbum.getMusics().removeIf(m -> Objects.equals(m.getMusicId(), music.getMusicId()));
                    toAlbum.getMusics().add(music);

                    music.getAlbums().removeIf(a -> Objects.equals(a.getAlbumId(), fromAlbum.getAlbumId()));
                    music.getAlbums().add(toAlbum);

                    albumService.saveAlbum(fromAlbum);
                    albumService.saveAlbum(toAlbum);
                    musicService.saveMusic(music);

                    return MusicMapper.toMusicDetailDto(music);
                }

            } else
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have permission to access " + toAlbum.getAlbumName() + "!");

        } else
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have permission to access " + fromAlbum.getAlbumName() + "!");
    }

    @Transactional
    public void deleteMusic(Long musicId) {
        isPrincipalActivated();

        MusicEntity music = musicService.findByMusicId(musicId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Music not found!"));

        AlbumEntity album = music.getAlbums().stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Music is not in any album!"));

        Long albumOwnerId = album.getCreatedBy().getId();

        if (userValidator.checkIfAdmin() || userValidator.checkOwnership(albumOwnerId)) {

            if (album.getCreatedBy().getUserStatus() == UserStatus.DEACTIVATED)
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, album.getAlbumName() + "'s owner deactivated!");
            else if (album.getAlbumStatus() == AlbumStatus.DELETED)
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, album.getAlbumName() + " deleted!");
            else if (music.getMusicStatus() == MusicStatus.DELETED)
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Music not found!");

            music.setMusicStatus(MusicStatus.DELETED);
            musicService.saveMusic(music);

        } else
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have permission to access " + album.getAlbumName() + "!");
    }
}

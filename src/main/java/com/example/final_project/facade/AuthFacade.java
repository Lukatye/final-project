package com.example.final_project.facade;

import com.example.final_project.model.domain.database.UserEntity;
import com.example.final_project.model.domain.database.VerificationTokenEntity;
import com.example.final_project.model.dto.ResponseTokensDto;
import com.example.final_project.model.dto.UserDetailDto;
import com.example.final_project.model.enums.UserRole;
import com.example.final_project.model.enums.UserStatus;
import com.example.final_project.model.mapper.ResponseTokensMapper;
import com.example.final_project.model.mapper.UserMapper;
import com.example.final_project.model.param.LoginParam;
import com.example.final_project.model.param.SendVerificationTokenParam;
import com.example.final_project.model.param.SignUpParam;
import com.example.final_project.model.param.VerificationTokenParam;
import com.example.final_project.repository.UserRepository;
import com.example.final_project.repository.VerificationTokenRepository;
import com.example.final_project.security.CustomAuthentication;
import com.example.final_project.service.EmailSenderService;
import com.example.final_project.service.UserService;
import com.example.final_project.service.VerificationTokenService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthFacade {

    private final VerificationTokenService verificationTokenService;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final EmailSenderService emailSender;
    private final VerificationTokenRepository tokenRepo;
    public static final String secret="19239444419ASDASASasdpopasda11ff";



    public UserDetailDto signUp(SignUpParam signUpParam) {
        UserEntity user = new UserEntity();
        user.setUsername(signUpParam.getUsername());
        user.setFirstName(signUpParam.getFirstName());
        user.setLastName(signUpParam.getLastName());
        user.setEmail(signUpParam.getEmail());
        if (signUpParam.getUserStatus() == 1)
            user.setRole(UserRole.ROLE_LISTENER);
        if (signUpParam.getUserStatus() == 2)
            user.setRole(UserRole.ROLE_ARTIST);
        user.setPassword(passwordEncoder.encode(signUpParam.getPassword()));
        user.setUserStatus(UserStatus.PENDING);
        user = userService.saveUserInDatabase(user);

        String token = UUID.randomUUID().toString();
        VerificationTokenEntity vt = new VerificationTokenEntity();
        vt.setToken(token);
        vt.setUser(user);
        vt.setExpiresAt(Instant.now().plus(15, ChronoUnit.MINUTES));
        tokenRepo.save(vt);

        String body = "Welcome! Verify your account by using this code:\n" + token;
        emailSender.sendMail(user.getEmail(), "Verify your account", body);

        return UserMapper.toUserDetailDto(user);
    }

    public void verifyToken(VerificationTokenParam verificationTokenParam) {
        VerificationTokenEntity vt = verificationTokenService.findByToken(verificationTokenParam.getToken());
        if (vt.getUser().getUserStatus() == UserStatus.ACTIVE){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is already verified");
        }
        if (vt.getUser().getUserStatus() == UserStatus.DEACTIVATED){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This account is deactivated");
        }
        if (vt.getExpiresAt().isBefore(Instant.now())) {
            tokenRepo.delete(vt);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token expired");
        }

        UserEntity user = vt.getUser();
        user.setUserStatus(UserStatus.ACTIVE);
        userService.saveUserInDatabase(user);

        verificationTokenService.deleteToken(vt);
    }

    public void sendVerificationToken(SendVerificationTokenParam sendVerificationTokenParam){
        UserEntity user = verificationTokenService.findByUser(userService.findByUserName(sendVerificationTokenParam.getUsername())).getUser();
        if (user.getUserStatus() == UserStatus.ACTIVE)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is already verified");
        if (user.getUserStatus() == UserStatus.DEACTIVATED){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This account is deactivated");
        }
        if (verificationTokenService.findByUser(user).getToken() != null){
            verificationTokenService.deleteToken(verificationTokenService.findByUser(user));
        }
        String token = UUID.randomUUID().toString();
        VerificationTokenEntity vt = new VerificationTokenEntity();
        vt.setToken(token);
        vt.setUser(user);
        vt.setExpiresAt(Instant.now().plus(15, ChronoUnit.MINUTES));
        tokenRepo.save(vt);

        String body = "Welcome! Verify your account by using this code:\n" + token;
        emailSender.sendMail(user.getEmail(), "Verify your account", body);
    }

    public ResponseTokensDto login(LoginParam loginParam) {
        UserEntity user = userService.findByUserName(loginParam.getUsername());
        boolean matches = passwordEncoder.matches(loginParam.getPassword(), user.getPassword());
        if (!matches) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User or password is incorrect");
        }
        if (user.getUserStatus() == UserStatus.PENDING){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This account is not verified");
        }
        if(user.getUserStatus() == UserStatus.DEACTIVATED){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This account is deactivated");
        }
        String token = Jwts.builder()
                .claim("username", user.getUsername())
                .claim("id", user.getId())
                .claim("role", user.getRole())
                .claim("firstName", user.getFirstName())
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(Instant.now().plus(1, ChronoUnit.HOURS)))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes())).compact();
        return ResponseTokensMapper.toResponseTokensDto(token,3600L);
    }

    public Authentication authenticate(String token) {
        Jws<Claims> claimsJws = Jwts.parser().verifyWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .build().parseSignedClaims(token);
        Claims payload = claimsJws.getPayload();
        String username = payload.get("username", String.class);
        String role = payload.get("role", String.class);
        Long id = payload.get("id", Long.class);
        return new CustomAuthentication(role, username, id);
    }

}

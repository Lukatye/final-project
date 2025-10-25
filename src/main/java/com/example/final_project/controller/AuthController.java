package com.example.final_project.controller;

import com.example.final_project.facade.AuthFacade;
import com.example.final_project.model.domain.database.VerificationTokenEntity;
import com.example.final_project.model.dto.ResponseTokensDto;
import com.example.final_project.model.dto.UserDetailDto;
import com.example.final_project.model.param.LoginParam;
import com.example.final_project.model.param.SendVerificationTokenParam;
import com.example.final_project.model.param.SignUpParam;
import com.example.final_project.model.param.VerificationTokenParam;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthFacade authFacade;

    @PostMapping("/signup") //anonymous
    public ResponseEntity<UserDetailDto> singUp(@RequestBody @Valid SignUpParam signUpParam) {
        return new ResponseEntity<>(authFacade.signUp(signUpParam), HttpStatus.CREATED);
    }

    @PostMapping("/login") //anonymous
    public ResponseEntity<ResponseTokensDto> login(@RequestBody @Valid LoginParam loginParam) {
        return new ResponseEntity<>(authFacade.login(loginParam), HttpStatus.OK);
    }

    @PostMapping("/verify")
    public ResponseEntity<Void> verifyCode(@RequestBody @Valid VerificationTokenParam verificationTokenParam) {
        authFacade.verifyToken(verificationTokenParam);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/send-verification")
    public ResponseEntity<Void> sendVerification(@RequestBody @Valid SendVerificationTokenParam sendVerificationTokenParam){
        authFacade.sendVerificationToken(sendVerificationTokenParam);
        return ResponseEntity.ok().build();
    }


}

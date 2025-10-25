package com.example.final_project.model.param;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;

@Getter
public class SendVerificationTokenParam {

    @Pattern(regexp = "^[a-zA-Z0-9]{3,25}$")
    private String username;

    @NotBlank
    @Email
    @Pattern(regexp = "^[a-zA-Z0-9@.]{5,30}$")
    private String Email;
}

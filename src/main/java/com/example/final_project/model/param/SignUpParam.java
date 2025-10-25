package com.example.final_project.model.param;

import jakarta.validation.constraints.*;
import lombok.Data;


@Data
public class SignUpParam {

    @Pattern(regexp = "^[a-zA-Z0-9]{3,25}$")
    private String username;

    private String firstName;

    private String lastName;

    @Max(value = 2, message = "Invalid choice. 1 for listener, 2 for artist")
    private Long userStatus;

    @NotBlank
    @Email
    @Pattern(regexp = "^[a-zA-Z0-9@.]{5,30}$")
    private String email;

    @NotBlank
    @Size(min = 8, max = 60)
    private String password;

}

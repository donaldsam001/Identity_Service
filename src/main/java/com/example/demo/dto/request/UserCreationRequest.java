package com.example.demo.dto.request;

import com.example.demo.validator.DobConstraint;
import com.example.demo.validator.PasswordConstraint;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Data // generate getter, setter, constructor...
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE) // ATTRIBUTE DEFAULT IS PRIVATE
public class UserCreationRequest {
    @Size(min = 3, max = 20, message = "USERNAME_INVALID")
    String username;

//    test invalid key when massage do not match
//    @Size(min = 8, message = "PASWORD_INVALID")
//    @Size(min = 8, message = "PASSWORD_INVALID")
    @PasswordConstraint( message = "PASSWORD_INVALID")
    String password;

    @Pattern(regexp = "^[A-Za-z]+$", message = "First name must contain only letters")
    String firstName;

    @Pattern(regexp = "^[A-Za-z]+$", message = "Last name must contain only letters")
    String lastName;

//    @NotEmpty(message = "Day of birth must not be empty.")
    @DobConstraint(min = 18, message = "INVALID_DOB")
    LocalDate dob;
}

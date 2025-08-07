package com.example.demo.dto.response;

import com.example.demo.entity.User;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Data // generate getter, setter, constructor...
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE) // ATTRIBUTE DEFAULT IS PRIVATE
public class UserResponse  {
    String id;
    String username;
    String password;
    String firstName;
    String lastName;
    LocalDate dob;
}

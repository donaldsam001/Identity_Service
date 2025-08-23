package com.example.demo.service;

import com.example.demo.dto.request.UserCreationRequest;
import com.example.demo.dto.response.UserResponse;
import com.example.demo.entity.User;
import com.example.demo.exception.AppException;
import com.example.demo.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
public class UserServiceIntegrationTest {

    @Container
    static final MySQLContainer<?> MY_SQL_CONTAINER = new MySQLContainer<>("mysql:8.0.33");

    @DynamicPropertySource
    static void configuration(DynamicPropertyRegistry registry){
        registry.add("spring.datasource.url", MY_SQL_CONTAINER::getJdbcUrl);
        registry.add("spring.datasource.username", MY_SQL_CONTAINER::getUsername);
        registry.add("spring.datasource.password", MY_SQL_CONTAINER::getPassword);
        registry.add("spring.datasource.driverClassName", ()->"com.mysql.cj.jdbc.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", ()->"update");
    }

    @Autowired
    private UserService userService;

    @MockitoBean
    private UserRepository userRepository;


    private UserCreationRequest userCreationRequest;
    private UserResponse userResponse;
    private LocalDate dob;
    private User user;

    @BeforeEach
    public void initData(){
        dob = LocalDate.of(2000, 1, 1);

        userCreationRequest = UserCreationRequest.builder()
                .username("donaldsam")
                .password("Sam123456@")
                .firstName("Donald")
                .lastName("Sam")
                .dob(dob)
                .build();

        userResponse = UserResponse.builder()
                .id("5348ed11fed4")
                .username("donaldsam")
                .firstName("Donald")
                .lastName("Sam")
                .dob(dob)
                .build();

        user = User.builder()
                .id("5348ed11fed4")
                .username("donaldsam")
                .firstName("Donald")
                .lastName("Sam")
                .dob(dob)
                .build();
    }

    @Test
    void createUser_success(){
        // GIVEN
        Mockito.when(userRepository.existsByUsername(anyString())).thenReturn(false);
        Mockito.when(userRepository.save(any())).thenReturn(user);

        // WHEN
        var response = userService.createUser(userCreationRequest);

        // THEN
//        Assertions.assertThat(userResponse.getId()).isEqualTo("5348ed11fed4");
        Assertions.assertThat(userResponse.getUsername()).isEqualTo("donaldsam");
    }

    @Test
    void createUser_fail(){
        // GIVEN
        Mockito.when(userRepository.existsByUsername(anyString())).thenReturn(true);

        // WHEN
        var exception = assertThrows(AppException.class,
        ()-> userService.createUser(userCreationRequest));

        // THEN
        Assertions.assertThat(exception.getErrorCode().getCode()).isEqualTo(1005);
    }

    @Test
    @WithMockUser( username = "donaldsam")
    void getMyInfo_success(){
        Mockito.when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));

        var response = userService.getMyInfo();

        Assertions.assertThat(response.getUsername()).isEqualTo("donaldsam");
        Assertions.assertThat(response.getId()).isEqualTo("5348ed11fed4");

    }

    @Test
    @WithMockUser( username = "donaldsam")
    void getMyInfo_fail(){
        Mockito.when(userRepository.findByUsername(anyString())).thenReturn(Optional.ofNullable(null));

        var exception = assertThrows(AppException.class,
                ()-> userService.getMyInfo()
                );

        Assertions.assertThat(exception.getErrorCode().getCode()).isEqualTo(1004);
    }

    @Test
    @WithMockUser( username = "admin", roles = "ADMIN")
    void getUsers_success(){
        User user= User.builder()
                .username("admin")
                .password("admin")
                .build();

        Mockito.when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));

        List<UserResponse> response = userService.getUsers();

        Assertions.assertThat(response).isNotNull();
    }

//    @Test
//    @WithMockUser( username = "admin", roles = "ADMIN")
//    void getUsers_fail(){
//        User user= User.builder()
//                .username("admin")
//                .password("admin")
//                .build();
//
//        Mockito.when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
//
//        var exception = assertThrows(AppException.class,
//                ()-> userService.getUsers());
//
//        Assertions.assertThat(exception.getErrorCode().getCode()).isEqualTo(9999);
//    }
}

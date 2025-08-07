package com.example.demo.service;

import com.example.demo.dto.request.AuthenticationRequest;
import com.example.demo.dto.response.AuthenticationResponse;
import com.example.demo.dto.response.UserResponse;
import com.example.demo.entity.User;
import com.example.demo.exception.AppException;
import com.example.demo.exception.ErrorCode;
import com.example.demo.repository.UserRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationService {
    UserRepository userRepository;

    public boolean authenticate(AuthenticationRequest request) {
        var user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(()-> new AppException(ErrorCode.USER_NOT_EXITED));

        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);
        return passwordEncoder.matches(request.getPassword(), user.getPassword());
    }

    @NonFinal
    protected static final String SIGNER_KEY =
            "EBCJ8goF8JkOx9H7nIwWRKfxMCK3vlI6liBUC/PoWP5/QpUdidJ8z8/NXhUH7Wul";

//    public AuthenticationResponse authenticate(AuthenticationRequest request){
//
//        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);
//        String username = request.getUsername();
//        if (username == null || username.isBlank()) {
//            log.error("Username is missing");
//            throw new RuntimeException("invalid"); // <-- define this code
//        }
//
//        var user = userRepository.findByUsername(username)
//                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXITED));
//
//////  lỗi tại dòng 41, 42 và hiện ra errorcode     UNCATEGORIZED_EXCEPTION(9999, "Uncategorized error");
////        var user = userRepository.findByUsername(request.getUsername())
////                .orElseThrow(()-> new AppException(ErrorCode.USER_NOT_EXITED));
//
//        log.info("Username: {}", request.getUsername());
//        log.info("Password (raw): {}", request.getPassword());
//        log.info("Password (hash from DB): {}", user.getPassword());
//
//        if (user.getPassword() == null) {
//            log.error("User password is null for username: {}", user.getUsername());
//            throw new AppException(ErrorCode.UNAUTHENTICATED);
//        }
//
////        boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPassword());
//
//        boolean authenticated;
//        try {
//            authenticated = passwordEncoder.matches(request.getPassword(), user.getPassword());
//        } catch (IllegalArgumentException e) {
//            log.error("Invalid password format", e);
//            throw new AppException(ErrorCode.UNAUTHENTICATED);
//        }
//
//        if(!authenticated)
//            throw new AppException(ErrorCode.UNAUTHENTICATED);
//
//        String token = null;
//        try {
//            token = generateToken(request.getUsername());
//        } catch (JOSEException e) {
//            log.error("Token generation failed", e);
//
//            throw new RuntimeException(e);
//        }
//
//        return AuthenticationResponse.builder()
//                .token(token)
//                .authenticated(true)
//                .build();
//    }

//    public String generateToken(String username) throws JOSEException {
//        JWSHeader jwsHeader = new JWSHeader(JWSAlgorithm.HS512);
//
//        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
//                .subject(username)
//                .issuer("donaldsam.com")
//                .issueTime(new Date())
//                .expirationTime(new Date(
//                        Instant.now().plus(1, ChronoUnit.HOURS).toEpochMilli()
//                ))
//                .build();
//
//        Payload payload = new Payload(jwtClaimsSet.toJSONObject());
//
//        JWSObject jwsObject = new JWSObject(jwsHeader, payload);
//
//        try {
//            jwsObject.sign(new MACSigner(SIGN_KEY.getBytes()));
//            return jwsObject.serialize();
//        } catch (JOSEException e) {
//            log.error("Cannot create token", e);
//            throw new RuntimeException(e);
//        }
//    }

//    public AuthenticationResponse authenticate(AuthenticationRequest request) {
//        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);
//        var user = userRepository
//                .findByUsername(request.getUsername())
//                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXITED));
//
//        boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPassword());
//
//        if (!authenticated) throw new AppException(ErrorCode.UNAUTHENTICATED);
//
//        var token = generateToken(user);
//
//        return AuthenticationResponse.builder().token(token).authenticated(true).build();
//    }
//
//    private String generateToken(User user) {
//        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);
//
//        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
//                .subject(user.getUsername())
//                .issuer("devteria.com")
//                .issueTime(new Date())
//                .expirationTime(new Date(
//                        Instant.now().plus(60, ChronoUnit.SECONDS).toEpochMilli())) //VALID_DURATION
//                .jwtID(UUID.randomUUID().toString())
////                .claim("scope", buildScope(user))
//                .build();
//
//        Payload payload = new Payload(jwtClaimsSet.toJSONObject());
//
//        JWSObject jwsObject = new JWSObject(header, payload);
//
//        try {
//            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
//            return jwsObject.serialize();
//        } catch (JOSEException e) {
//            log.error("Cannot create token", e);
//            throw new RuntimeException(e);
//        }
//    }

}

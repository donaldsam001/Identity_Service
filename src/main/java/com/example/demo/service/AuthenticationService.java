package com.example.demo.service;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.StringJoiner;
import java.util.UUID;

import com.example.demo.dto.request.AuthenticationRequest;
import com.example.demo.dto.request.IntrospectRequest;
import com.example.demo.dto.request.LogoutRequest;
import com.example.demo.dto.request.RefreshRequest;
import com.example.demo.dto.response.AuthenticationResponse;
import com.example.demo.dto.response.IntrospectResponse;
import com.example.demo.entity.InValidatedToken;
import com.example.demo.entity.User;
import com.example.demo.exception.AppException;
import com.example.demo.exception.ErrorCode;
import com.example.demo.repository.InvalidatedTokenRepository;
import com.example.demo.repository.UserRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationService {
    UserRepository userRepository;

    InvalidatedTokenRepository invalidatedTokenRepository;

    @NonFinal
    @Value("${jwt.signerKey}")
    protected String SIGNER_KEY;

    @NonFinal
    @Value("${jwt.valid-duration}")
    protected long VALID_DURATION;

    @NonFinal
    @Value("${jwt.refreshable-duration}")
    protected long REFRESH_DURATION;

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        log.info("Signer key: {}", SIGNER_KEY);
        var user = userRepository
                .findByUsername(request.getUsername())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXITED));

        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);

        boolean authenticate = passwordEncoder.matches(request.getPassword(), user.getPassword());

        if (!authenticate) throw new AppException(ErrorCode.UNAUTHENTICATED);

        var token = generateToken(user);

        return AuthenticationResponse.builder().token(token).authenticated(true).build();
    }

    public AuthenticationResponse refreshToken(RefreshRequest request) throws ParseException, JOSEException {
        var signedJWT = verifyToken(request.getToken(), true);
        String jit = signedJWT.getJWTClaimsSet().getJWTID();
        Date expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime();

        InValidatedToken inValidatedToken =
                InValidatedToken.builder().id(jit).expiryTime(expiryTime).build();

        invalidatedTokenRepository.save(inValidatedToken);

        var username = signedJWT.getJWTClaimsSet().getSubject();
        var user =
                userRepository.findByUsername(username).orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));

        var token = generateToken(user);

        return AuthenticationResponse.builder().token(token).authenticated(true).build();
    }

    public void logout(LogoutRequest request) throws ParseException, JOSEException {
        var signToken = verifyToken(request.getToken(), false);
        try {
            String jit = signToken.getJWTClaimsSet().getJWTID();
            Date expiryTime = signToken.getJWTClaimsSet().getExpirationTime();
            InValidatedToken inValidatedToken =
                    InValidatedToken.builder().id(jit).expiryTime(expiryTime).build();
            invalidatedTokenRepository.save((inValidatedToken));
        } catch (AppException e) {
            log.info("Error ", e);
        }
    }

    public IntrospectResponse introspect(IntrospectRequest request) throws JOSEException, ParseException {
        boolean isValid = true;

        var token = request.getToken();

        try {
            verifyToken(token, false);
        } catch (AppException e) {
            isValid = false;
        }

        return IntrospectResponse.builder().valid(isValid).build();
    }

    private SignedJWT verifyToken(String token, boolean isRefresh) throws JOSEException, ParseException {
        JWSVerifier jwsVerifier = new MACVerifier(SIGNER_KEY.getBytes());

        SignedJWT signedJWT = SignedJWT.parse(token);

        Date expiryTime;

        if (isRefresh) {
            expiryTime = Date.from(
                    signedJWT.getJWTClaimsSet().getIssueTime().toInstant().plus(REFRESH_DURATION, ChronoUnit.SECONDS));
        } else {
            expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime();
        }

        var verified = signedJWT.verify(jwsVerifier);

        // token was exp, wrong
        if (!(verified && expiryTime.after(new Date()))) throw new AppException(ErrorCode.UNAUTHENTICATED);

        if (invalidatedTokenRepository.existsById(signedJWT.getJWTClaimsSet().getJWTID()))
            throw new AppException(ErrorCode.UNAUTHENTICATED);

        return signedJWT;
    }

    private String generateToken(User user) {
        JWSHeader jwsHeader = new JWSHeader(JWSAlgorithm.HS512);

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(user.getUsername())
                .issuer("donaldsam.com")
                .issueTime(new Date())
                .expirationTime(new Date(
                        Instant.now().plus(VALID_DURATION, ChronoUnit.SECONDS).toEpochMilli()))
                .claim("scope", buildScope(user))
                .jwtID(UUID.randomUUID().toString())
                .build();

        Payload payload = new Payload(jwtClaimsSet.toJSONObject());

        JWSObject jwsObject = new JWSObject(jwsHeader, payload);

        try {
            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            log.error("Can not generate token", e);
            throw new RuntimeException(e);
        }
    }

    private String buildScope(User user) {
        StringJoiner stringJoiner = new StringJoiner(" ");
        if (!CollectionUtils.isEmpty(user.getRoles()))
            user.getRoles().forEach(role -> {
                stringJoiner.add("ROLE_" + role.getName());
                if (!CollectionUtils.isEmpty(role.getPermissions()))
                    role.getPermissions().forEach(permission -> stringJoiner.add(permission.getName()));
            });
        return stringJoiner.toString();
    }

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

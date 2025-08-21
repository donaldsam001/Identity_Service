package com.example.demo;

import jakarta.xml.bind.DatatypeConverter;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Slf4j

class DemoApplicationTests {

	@Test
	void hash() throws NoSuchAlgorithmException {
		String password = "123456";

		MessageDigest md = MessageDigest.getInstance("MD5");
		md.update(password.getBytes());
		byte[] digest = md.digest();
		String md5Hash = DatatypeConverter.printHexBinary(digest);

		log.info("MD5: {}", md5Hash);

		PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);
		log.info("Bcrypt 1: {}", passwordEncoder.encode(password));
		log.info("Bcrypt 2: {}", passwordEncoder.encode(password));
	}

}

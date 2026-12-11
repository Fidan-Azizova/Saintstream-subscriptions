package com.saintstream.controller;

import com.saintstream.dto.ApiResponse;
import com.saintstream.dto.LoginRequest;
import com.saintstream.exception.ApiException;
import com.saintstream.repository.UserRepository;
import com.saintstream.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// Tapşırığa daxil deyil: test üçün token almaq lazımdır.
// Əsas layihədə login varsa, bu faylı silib onu istifadə edin.
@RestController
@Tag(name = "Auth (test üçün)")
public class AuthController {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(UserRepository userRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @Operation(summary = "Login və token almaq")
    @PostMapping("/api/auth/login")
    public ApiResponse<Map<String, String>> login(@RequestBody LoginRequest request) {
        if (request.email() == null || request.password() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "email and password are required");
        }
        UserRepository.Credentials user = userRepository.findCredentials(request.email())
                .filter(c -> encoder.matches(request.password(), c.passwordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        return ApiResponse.ok(Map.of("token", jwtService.createToken(user.id())));
    }
}

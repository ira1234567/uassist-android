package com.assist.server.controller;


import com.assist.server.model.User;
import com.assist.server.model.dto.FirebaseUserPrincipal;
import com.assist.server.model.dto.UserProfileDto;
import com.assist.server.repo.UserRepository;
import com.assist.server.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<?> login(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).body("Токен не знайдено");
        }
        FirebaseUserPrincipal principal = (FirebaseUserPrincipal) authentication.getPrincipal();
        User user = authService.authenticateOrRegister(principal.uid(), principal.email());
        return ResponseEntity.ok(user);
    }


    @PatchMapping("/user/profile")
    public ResponseEntity<?> updateProfile(@RequestBody UserProfileDto dto, Authentication auth) {
        FirebaseUserPrincipal principal = (FirebaseUserPrincipal) auth.getPrincipal();

        User user = userRepository.findByFirebaseUid(principal.uid())
                .orElseThrow(() -> new RuntimeException("Юзера не знайдено"));

        if (dto.getName() != null) user.setName(dto.getName());
        if (dto.getPhone() != null) user.setPhone(dto.getPhone());
        if (dto.getVpoNumber() != null) user.setVpoNumber(dto.getVpoNumber());

        userRepository.save(user);

        return ResponseEntity.ok(user);
    }
}

package com.debasis.smartspend.security.auth;

import com.debasis.smartspend.dto.AdminUserDto;
import com.debasis.smartspend.entity.User;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationService authService;

    public AuthController(AuthenticationService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthenticationResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody AuthenticationRequest request, HttpServletResponse response) {
        var res=authService.login(request);
        Cookie cookie = new Cookie("accessToken", res.getAccessToken());
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60);

        response.addCookie(cookie);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthenticationResponse> refresh(@RequestParam String refreshToken) {
        return ResponseEntity.ok(authService.refreshToken(refreshToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestParam String email) {
        authService.logout(email);
        return ResponseEntity.ok().build();
    }
    @PostMapping("/me")
    public ResponseEntity<AdminUserDto> getCurrentUser() {
        User user = authService.getCurrentUser();
        AdminUserDto userDto = new AdminUserDto();
        userDto.setId(user.getId());
        userDto.setName(user.getFullName());
        userDto.setEmail(user.getEmail());
        userDto.setRole(user.getRoles().toString());
        return ResponseEntity.ok(userDto);
    }
    @PutMapping("/update")
    public ResponseEntity<AdminUserDto> updateProfile(@AuthenticationPrincipal UserDetails user,
                                                 @RequestBody AdminUserDto updatedUser) {
        return ResponseEntity.ok(authService.updateUserProfile(user.getUsername(), updatedUser));
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        try {
            authService.changePassword(userDetails.getUsername(), request);
            return ResponseEntity.ok("Password changed successfully.");
        } catch (RuntimeException e) {
            // Return 400 Bad Request with the exception message
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

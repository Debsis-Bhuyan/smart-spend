package com.debasis.smartspend.security.auth;

import com.debasis.smartspend.dto.AdminUserDto;
import com.debasis.smartspend.dto.ApiResponse;
import com.debasis.smartspend.entity.User;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    public ResponseEntity<ApiResponse<AuthenticationResponse>> register(@RequestBody RegisterRequest request) {
        AuthenticationResponse response = authService.register(request);
        ApiResponse<AuthenticationResponse> apiResponse = ApiResponse.<AuthenticationResponse>builder()
                .success(true)
                .message("User registered successfully")
                .data(response)
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthenticationResponse>> login(@RequestBody AuthenticationRequest request, HttpServletResponse response) {
        var res = authService.login(request);
        Cookie cookie = new Cookie("accessToken", res.getAccessToken());
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60);

        response.addCookie(cookie);
        ApiResponse<AuthenticationResponse> apiResponse = ApiResponse.<AuthenticationResponse>builder()
                .success(true)
                .message("User logged in successfully")
                .data(res)
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthenticationResponse>> refresh(@RequestParam String refreshToken) {
        AuthenticationResponse response = authService.refreshToken(refreshToken);
        ApiResponse<AuthenticationResponse> apiResponse = ApiResponse.<AuthenticationResponse>builder()
                .success(true)
                .message("Token refreshed successfully")
                .data(response)
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestParam String email) {
        authService.logout(email);
        ApiResponse<Void> apiResponse = ApiResponse.<Void>builder()
                .success(true)
                .message("User logged out successfully")
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/me")
    public ResponseEntity<ApiResponse<AdminUserDto>> getCurrentUser() {
        User user = authService.getCurrentUser();
        AdminUserDto userDto = new AdminUserDto();
        userDto.setId(user.getId());
        userDto.setName(user.getFullName());
        userDto.setEmail(user.getEmail());
        userDto.setRole(user.getRoles().toString());
        ApiResponse<AdminUserDto> apiResponse = ApiResponse.<AdminUserDto>builder()
                .success(true)
                .message("User profile retrieved successfully")
                .data(userDto)
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/update")
    public ResponseEntity<ApiResponse<AdminUserDto>> updateProfile(@AuthenticationPrincipal UserDetails user,
                                                              @RequestBody AdminUserDto updatedUser) {
        AdminUserDto response = authService.updateUserProfile(user.getUsername(), updatedUser);
        ApiResponse<AdminUserDto> apiResponse = ApiResponse.<AdminUserDto>builder()
                .success(true)
                .message("User profile updated successfully")
                .data(response)
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        authService.changePassword(userDetails.getUsername(), request);
        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .success(true)
                .message("Password changed successfully.")
                .data("Password changed successfully.")
                .build();
        return ResponseEntity.ok(apiResponse);
    }
}

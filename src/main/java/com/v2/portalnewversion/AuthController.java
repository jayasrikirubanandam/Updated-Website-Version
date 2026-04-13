package com.v2.portalnewversion;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserAccountRepository userAccountRepository, PasswordEncoder passwordEncoder) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/signup")
    public ResponseEntity<Map<String, String>> signUp(@RequestBody UserAccount request) {
        System.out.println("Received signup request: " + request.getUserName() + " (" + request.getUserId() + ") - Role: " + request.getSelectRole());
        if (isBlank(request.getUserName()) || isBlank(request.getUserId()) || isBlank(request.getPassword())
            || isBlank(request.getEmail()) || isBlank(request.getSecretKey()) || isBlank(request.getSelectRole())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Please fill in all signup fields"));
        }

        if (userAccountRepository.existsByUserName(request.getUserName())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Username already exists"));
        }
        if (userAccountRepository.existsByUserId(request.getUserId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "User ID already exists"));
        }
        if (userAccountRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Email already exists"));
        }

        UserAccount user = new UserAccount();
        user.setUserName(request.getUserName().trim());
        user.setUserId(request.getUserId().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail().trim());
        user.setSecretKey(passwordEncoder.encode(request.getSecretKey().trim()));
        user.setSelectRole(request.getSelectRole().trim());
        user.setStatus("pending");

        userAccountRepository.save(user);
        System.out.println("New user signed up: " + user.getUserName() + " (" + user.getUserId() + ") - Role: " + user.getSelectRole());
        return ResponseEntity.ok(Map.of("message", "Sign up successful"));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> request, HttpSession session) {
        String userName = request.get("userName");
        String password = request.get("password");

        if (isBlank(userName) || isBlank(password)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Username and password are required"));
        }

        return userAccountRepository.findByUserName(userName.trim())
            .filter(user -> passwordEncoder.matches(password, user.getPassword()))
            .map(user -> {
                if (!"approved".equalsIgnoreCase(user.getStatus())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Admin not approved yet, Contact admin team."));
                }
                session.setAttribute(SessionConstants.AUTHENTICATED_USER, user.getUserName());
                return ResponseEntity.ok(Map.of(
                    "message", "Login successful",
                    "userName", user.getUserName(),
                    "role", user.getSelectRole(),
                "redirectUrl", "/landingPage.html?userName="
                    + URLEncoder.encode(user.getUserName(), StandardCharsets.UTF_8)));
            })
            .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Invalid username or password")));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.ok(Map.of("message", "Logout successful"));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String secretKey = request.get("secretKey");

        if (isBlank(email) || isBlank(secretKey)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email and secret key are required"));
        }

        return userAccountRepository.findByEmail(email.trim())
            .filter(user -> passwordEncoder.matches(secretKey.trim(), user.getSecretKey()))
            .map(user -> ResponseEntity.ok(Map.of("message", "Verification successful")))
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "Email and secret key do not match our records")));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String secretKey = request.get("secretKey");
        String newPassword = request.get("newPassword");

        if (isBlank(email) || isBlank(secretKey) || isBlank(newPassword)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email, secret key, and new password are required"));
        }

        return userAccountRepository.findByEmail(email.trim())
            .filter(user -> passwordEncoder.matches(secretKey.trim(), user.getSecretKey()))
            .map(user -> {
                user.setPassword(passwordEncoder.encode(newPassword));
                userAccountRepository.save(user);
                return ResponseEntity.ok(Map.of("message", "Password reset successful"));
            })
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "Unable to reset password with the provided details")));
    }

    @PostMapping("/pending-users")
    public ResponseEntity<?> getPendingUsers(@RequestBody Map<String, String> request) {
        String adminUserName = request.get("adminUserName");
        String adminPassword = request.get("adminPassword");

        if (!isValidAdmin(adminUserName, adminPassword)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Admin credentials are invalid"));
        }

        List<UserAccount> users = userAccountRepository.findByStatusIn(List.of("pending", "approved"));
        return ResponseEntity.ok(users.stream()
                .map(user -> Map.of(
                        "userId", user.getUserId(),
                        "userName", user.getUserName(),
                        "role", user.getSelectRole(),
                        "email", user.getEmail(),
                        "status", user.getStatus()))
                .toList());
    }

    @PostMapping("/approve-user")
    public ResponseEntity<Map<String, String>> approveUser(@RequestBody Map<String, String> request) {
        String adminUserName = request.get("adminUserName");
        String adminPassword = request.get("adminPassword");
        String userIdToApprove = request.get("userId");

        if (isBlank(userIdToApprove)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Admin credentials and user ID are required"));
        }

        if (!isValidAdmin(adminUserName, adminPassword)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Admin credentials are invalid"));
        }

        return userAccountRepository.findByUserId(userIdToApprove.trim())
                .map(user -> {
                    if ("approved".equalsIgnoreCase(user.getStatus())) {
                        return ResponseEntity.ok(Map.of("message", "User is already approved"));
                    }
                    user.setStatus("approved");
                    userAccountRepository.save(user);
                    return ResponseEntity.ok(Map.of("message", "User approved successfully"));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "User not found")));
    }

    @PostMapping("/cancel-access")
    public ResponseEntity<Map<String, String>> cancelAccess(@RequestBody Map<String, String> request) {
        String adminUserName = request.get("adminUserName");
        String adminPassword = request.get("adminPassword");
        String userId = request.get("userId");

        if (isBlank(userId)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Admin credentials and user ID are required"));
        }

        if (!isValidAdmin(adminUserName, adminPassword)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Admin credentials are invalid"));
        }

        return userAccountRepository.findByUserId(userId.trim())
                .map(user -> {
                    user.setStatus("pending");
                    userAccountRepository.save(user);
                    return ResponseEntity.ok(Map.of("message", "User access revoked and set to pending"));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "User not found")));
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private boolean isValidAdmin(String adminUserName, String adminPassword) {
        if (isBlank(adminUserName) || isBlank(adminPassword)) {
            return false;
        }

        return userAccountRepository.findByUserName(adminUserName.trim())
            .filter(admin -> "admin".equalsIgnoreCase(admin.getSelectRole()))
            .filter(admin -> passwordEncoder.matches(adminPassword, admin.getPassword()))
            .isPresent();
    }
}

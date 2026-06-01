package btvn.it211_ss15_ex5.controller;

import btvn.it211_ss15_ex5.dto.AuthRequest;
import btvn.it211_ss15_ex5.dto.AuthResponse;
import btvn.it211_ss15_ex5.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody AuthRequest request) {
        if (userService.existsByUsername(request.username())) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(new AuthResponse("Username already exists", request.username()));
        }

        boolean registered = userService.register(request.username(), request.password());

        if (!registered) {
            return ResponseEntity
                    .badRequest()
                    .body(new AuthResponse("Username and password must not be blank", request.username()));
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new AuthResponse("Register successfully", request.username()));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        boolean authenticated = userService.login(request.username(), request.password());

        if (!authenticated) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthResponse("Invalid username or password", request.username()));
        }

        return ResponseEntity
                .ok(new AuthResponse("Login successfully", request.username()));
    }
}
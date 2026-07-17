package com.hostel.smarthostel.controller;

import com.hostel.smarthostel.dto.AuthResponse;
import com.hostel.smarthostel.dto.LoginRequest;
import com.hostel.smarthostel.dto.RegisterRequest;
import com.hostel.smarthostel.dto.StudentRegisterRequest;
import com.hostel.smarthostel.entity.Student;
import com.hostel.smarthostel.service.AuthService;
import com.hostel.smarthostel.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final StudentService studentService;

    // Use this for PARENT, WARDEN, and ADMIN accounts.
    // Register the parent BEFORE registering their child via /register/student.
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    // Dedicated flow for students: links the new student account to an existing parent account.
    @PostMapping("/register/student")
    public ResponseEntity<Student> registerStudent(@Valid @RequestBody StudentRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.registerStudent(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}

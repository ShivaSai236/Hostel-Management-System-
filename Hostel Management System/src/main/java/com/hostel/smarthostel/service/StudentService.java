package com.hostel.smarthostel.service;

import com.hostel.smarthostel.dto.StudentRegisterRequest;
import com.hostel.smarthostel.entity.Role;
import com.hostel.smarthostel.entity.Student;
import com.hostel.smarthostel.entity.User;
import com.hostel.smarthostel.repository.StudentRepository;
import com.hostel.smarthostel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public Student registerStudent(StudentRegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalStateException("Email is already registered");
        }

        User parent = userRepository.findByEmail(request.getParentEmail())
                .orElseThrow(() -> new IllegalStateException(
                        "No parent account found with email " + request.getParentEmail() + " - register the parent first"));

        if (parent.getRole() != Role.PARENT) {
            throw new IllegalStateException("The linked account must have role PARENT");
        }

        User studentUser = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(Role.STUDENT)
                .enabled(true)
                .build();
        userRepository.save(studentUser);

        Student student = Student.builder()
                .user(studentUser)
                .rollNo(request.getRollNo())
                .roomNo(request.getRoomNo())
                .parent(parent)
                .build();

        return studentRepository.save(student);
    }
}

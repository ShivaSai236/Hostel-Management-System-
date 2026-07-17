package com.hostel.smarthostel.repository;

import com.hostel.smarthostel.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUser_Email(String email);
    Optional<Student> findByRollNo(String rollNo);
}

package com.hostel.smarthostel.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class StudentRegisterRequest {

    @NotBlank
    private String name;

    @NotBlank @Email
    private String email;

    @NotBlank
    private String password;

    private String phone;

    @NotBlank
    private String rollNo;

    private String roomNo;

    @NotBlank @Email(message = "Parent must already be registered with this email")
    private String parentEmail;
}

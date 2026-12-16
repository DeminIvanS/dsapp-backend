package org.dance.dsappbackend.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.dance.dsappbackend.dto.*;
import org.dance.dsappbackend.entity.User;
import org.dance.dsappbackend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final StudentService studentService;
    private final TeacherService teacherService;
    private final UserRepository userRepository;
    private final TemporaryPasswordGenerator passwordGenerator;
    private final PasswordEncoder passwordEncoder;

    public UserService(StudentService studentService, TeacherService teacherService, PasswordEncoder passwordEncoder, UserRepository userRepository, TemporaryPasswordGenerator passwordGenerator) {
        this.studentService = studentService;
        this.teacherService = teacherService;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.passwordGenerator = passwordGenerator;
    }
    public CreatedUserDto createStudent(CreateStudentDto dto){
        return studentService.createStudent(dto);
    }
    public CreatedUserDto createTeacher(CreateTeacherDto dto){
        return teacherService.createTeacher(dto);
    }
    @Transactional
    public ResetPasswordResponse resetPassword(Long userId){
        User user = userRepository.findById(userId)
                .orElseThrow(()-> new EntityNotFoundException("User with id=" + userId + " not found"));
        if (!user.isActive()) {
            throw new IllegalArgumentException("Cannot reset password for a deactivated user");
        }
        String newTempPassword = passwordGenerator.generatePassword();
        user.setPassword(passwordEncoder.encode(newTempPassword));
        user.setShouldChangePassword(true);
        userRepository.save(user);

        return new ResetPasswordResponse(user.getUsername(), newTempPassword);
    }
    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        if (request == null || request.currentPassword() == null || request.currentPassword().isBlank()) {
            throw new IllegalArgumentException("Current password is required");
        }
        if (request.newPassword() == null || request.newPassword().isBlank()) {
            throw new IllegalArgumentException("New password must not be empty");
        }
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + username));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Incorrect current password");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPassword())) {
            throw new IllegalArgumentException("The new password must be different from the current one");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        user.setShouldChangePassword(false);
        userRepository.save(user);
    }
}

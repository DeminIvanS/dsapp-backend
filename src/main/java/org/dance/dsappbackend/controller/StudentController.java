package org.dance.dsappbackend.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.dance.dsappbackend.dto.StudentDto;
import org.dance.dsappbackend.service.StudentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Ученики", description = "Управление учениками школы")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
    @Operation(summary = "Получить ученика по id", description = "возвращает ученика по id, доступно для ROLE_ADMIN, ROLE_STUDENT и ROLE_TEACHER")
    public StudentDto getById(@PathVariable Long id) {
        return studentService.findById(id);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Operation(summary = "Получить список учеников", description = "возвращает список учеников, доступно только для ROLE_ADMIN")
    public List<StudentDto> getAll() {
        return studentService.findAll();
    }

    @PutMapping("/{id}")@PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    @Operation(summary = "Изменить ученика по id", description = "изменяет ученика по id, доступно для ROLE_ADMIN и ROLE_STUDENT")
    public void update(@PathVariable Long id, @RequestBody StudentDto dto) {
       studentService.update(id,dto);
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Деактивировать ученика по id", description = "Деактивирует ученика, доступно только для ROLE_ADMIN")
    public void deactivate(@PathVariable Long id) {
        studentService.deactivate(id);
    }

    @PatchMapping("/{id}/restore")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Восстановить ученика по id", description = "Восстанавливает ученика, доступно только для ROLE_ADMIN")
    public void restore(@PathVariable Long id) {
        studentService.restore(id);
    }
}

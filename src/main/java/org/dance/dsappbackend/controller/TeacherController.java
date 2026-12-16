package org.dance.dsappbackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.dance.dsappbackend.dto.TeacherDto;
import org.dance.dsappbackend.service.TeacherService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@Tag(name = "Преподаватели", description = "Управление преподавателями школы")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/teachers")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Получить преподавателя по id", description = "возвращает преподавателя по id, доступно для ROLE_ADMIN и ROLE_TEACHER")
    public TeacherDto getById(@PathVariable Long id) {
        return teacherService.findById(id);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Получить список преподавателей", description = "возвращает список преподавателей, доступно только для ROLE_ADMIN")
    public List<TeacherDto> getAll() {
        return teacherService.findAll();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Operation(summary = "Изменить преподавателя по id", description = "изменяет преподавателя по id, доступно для ROLE_ADMIN и ROLE_TEACHER")
    public void update(@PathVariable Long id, @RequestBody TeacherDto dto) {
       teacherService.update(id,dto);
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Деактивировать учителя по id", description = "Деактивирует учителя, доступно только для ROLE_ADMIN")
    public void deactivate(@PathVariable Long id) {
        teacherService.deactivate(id);
    }

    @PatchMapping("/{id}/restore")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Восстановить учителя по id", description = "Восстанавливает учителя, доступно только для ROLE_ADMIN")
    public void restore(@PathVariable Long id) {
        teacherService.restore(id);
    }
}

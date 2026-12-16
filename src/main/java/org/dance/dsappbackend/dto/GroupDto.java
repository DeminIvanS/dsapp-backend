package org.dance.dsappbackend.dto;

import java.time.LocalDateTime;


public record GroupDto (
        Long id,
        Long branchId,
        Long teacherId,
        String name,
        String ageRange,
        boolean isActive,
        LocalDateTime createdAt
){
}

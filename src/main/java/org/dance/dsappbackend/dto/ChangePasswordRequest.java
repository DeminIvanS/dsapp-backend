package org.dance.dsappbackend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record ChangePasswordRequest(
        @NotBlank(message = "Текущий пароль обязателен")
        @Schema(description = "Текущий пароль", requiredMode = Schema.RequiredMode.REQUIRED)
        String currentPassword,

        @NotBlank(message = "Новый пароль не может быть пустым")
        @Schema(description = "Новый непустой пароль", requiredMode = Schema.RequiredMode.REQUIRED)
        String newPassword
) {
}

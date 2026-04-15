package com.acme.droneboxes.dto;

import jakarta.validation.constraints.*;
import lombok.*;

public class ItemDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {
        @NotBlank(message = "name is required")
        @Pattern(
            regexp = "^[a-zA-Z0-9_-]+$",
            message = "name can only contain letters, numbers, hyphens and underscores"
        )
        private String name;

        @NotNull(message = "weight is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "weight must be positive")
        private Double weight;

        @NotBlank(message = "code is required")
        @Pattern(
            regexp = "^[A-Z0-9_]+$",
            message = "code can only contain uppercase letters, underscores and numbers"
        )
        private String code;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private String name;
        private Double weight;
        private String code;
    }
}

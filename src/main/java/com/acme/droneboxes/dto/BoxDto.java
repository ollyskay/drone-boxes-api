package com.acme.droneboxes.dto;


import com.acme.droneboxes.model.BoxState;
import jakarta.validation.constraints.*;
import lombok.*;


public class BoxDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateRequest {
        @NotBlank(message = "txref is required")
        @Size(max = 20, message = "txref must not exceed 20 characters")
        private String txref;

        @NotNull(message = "weightLimit is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "weightLimit must be positive")
        @DecimalMax(value = "500.0", message = "weightLimit cannot exceed 500gr")
        private Double weightLimit;

        @NotNull(message = "batteryCapacity is required")
        @Min(0) @Max(100)
        private Integer batteryCapacity;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long id;
        private String txref;
        private Double weightLimit;
        private Integer batteryCapacity;
        private BoxState state;
        private Double currentLoad;
    }
}

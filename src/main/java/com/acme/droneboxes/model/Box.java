package com.acme.droneboxes.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "boxes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Box {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Serial number (txref) is required")
    @Size(max = 20, message = "Serial number must not exceed 20 characters")
    @Column(unique = true, nullable = false, length = 20)
    private String txref;

    @NotNull(message = "Weight limit is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Weight limit must be positive")
    @DecimalMax(value = "500.0", message = "Weight limit cannot exceed 500gr")
    @Column(nullable = false)
    private Double weightLimit;

    @NotNull(message = "Battery capacity is required")
    @Min(value = 0, message = "Battery capacity cannot be negative")
    @Max(value = 100, message = "Battery capacity cannot exceed 100%")
    @Column(nullable = false)
    private Integer batteryCapacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private BoxState state = BoxState.IDLE;

    @OneToMany(mappedBy = "box", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Item> items = new ArrayList<>();
}

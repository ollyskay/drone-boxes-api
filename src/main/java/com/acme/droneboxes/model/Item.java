package com.acme.droneboxes.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Item name is required")
    @Pattern(
        regexp = "^[a-zA-Z0-9_-]+$",
        message = "Item name can only contain letters, numbers, hyphens and underscores"
    )
    @Column(nullable = false)
    private String name;

    @NotNull(message = "Item weight is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Item weight must be positive")
    @Column(nullable = false)
    private Double weight;

    @NotBlank(message = "Item code is required")
    @Pattern(
        regexp = "^[A-Z0-9_]+$",
        message = "Item code can only contain uppercase letters, underscores and numbers"
    )
    @Column(nullable = false)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "box_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Box box;
}

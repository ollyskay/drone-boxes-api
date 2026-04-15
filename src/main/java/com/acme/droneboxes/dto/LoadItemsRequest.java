package com.acme.droneboxes.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoadItemsRequest {
    @NotEmpty(message = "Items list must not be empty")
    @Valid
    private List<ItemDto.Request> items;
}

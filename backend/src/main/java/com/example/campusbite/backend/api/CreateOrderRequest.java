package com.example.campusbite.backend.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record CreateOrderRequest(
        @NotBlank String studentName,
        @NotBlank String studentId,
        @NotBlank String pickupTime,
        @NotEmpty List<@NotNull @Valid Item> items) {
    public record Item(@NotBlank String menuItemId, @Positive int quantity) { }
}

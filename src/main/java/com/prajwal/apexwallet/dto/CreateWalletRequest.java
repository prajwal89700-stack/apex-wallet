package com.prajwal.apexwallet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateWalletRequest(
        @NotBlank(message = "Owner name is required")
        String ownerName,
    
        @NotNull(message = "Intital balance is required")
        @DecimalMin(value = "0.00", message = "Balance cannot be negative")
        BigDecimal initialBalance
) {
}

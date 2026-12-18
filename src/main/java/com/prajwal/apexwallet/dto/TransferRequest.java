package com.prajwal.apexwallet.dto;


import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransferRequest(
        @NotNull(message = "Source wallet ID is required")
        Long fromWalletId,
        @NotNull(message = "Destination wallet ID is required")
        Long toWalletId,
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be at least 0.01")
        BigDecimal amount
) {
}
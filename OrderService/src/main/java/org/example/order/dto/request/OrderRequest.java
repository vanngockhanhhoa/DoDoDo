package org.example.order.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderRequest {

    @NotBlank
    private String customerName;

    private String customerEmail;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal totalAmount;

    private String note;
}

package com.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequestDto {
    @NotBlank
    @Size(max = 150)
    private String name;
    private String description;
    @NotBlank
    @Size(max=50)
    private String  sku	;
    @NotNull
    @Positive
    private BigDecimal price;
    @NotNull
    private Long categoryId;
}

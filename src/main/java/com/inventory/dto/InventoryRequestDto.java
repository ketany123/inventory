package com.inventory.dto;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InventoryRequestDto {

    @NotNull
    private Long productId;

    @NotNull
    private Long warehouseId;

    @NotNull
    @PositiveOrZero
    private Integer quantity;
}

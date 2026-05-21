package com.minicommerce.dto;
import javax.validation.constraints.*;
import lombok.Data;

@Data
public class OrderRequest {
    @NotNull
    private Long productId;
    @NotNull @Min(1)
    private Integer quantity;
}

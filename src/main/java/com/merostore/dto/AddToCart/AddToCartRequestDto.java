package com.merostore.dto.AddToCart;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddToCartRequestDto {
    private Long productId;
    private Integer qty;
}

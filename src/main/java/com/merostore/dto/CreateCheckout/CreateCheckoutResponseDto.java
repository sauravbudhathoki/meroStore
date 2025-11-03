package com.merostore.dto.CreateCheckout;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateCheckoutResponseDto {
    private String checkoutUrl; // or clientSecret
    private Long orderId;
}

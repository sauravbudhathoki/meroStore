package com.merostore.dto.CreateCheckout;

import lombok.*;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateCheckoutRequestDto {
    private Long cartId;
    private Map<String, Object> shippingAddress;
    private String currency;
}

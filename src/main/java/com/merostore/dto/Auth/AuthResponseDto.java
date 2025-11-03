package com.merostore.dto.Auth;

import com.merostore.entity.Role;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDto {
    private String token;
    private Long expiresAt;
    private Long userId;
    private String email;
    private Role role;
}

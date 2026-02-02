package com.pulse.util.payload;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ForgotPasswordTokenPayload {

    @NotBlank
    private Long userId;

    @NotBlank
    private String email;
}

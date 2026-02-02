package com.pulse.util.payload;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefreshTokenPayload {

    @NotBlank
    private UUID rtId;

    @NotBlank
    private Long sessionId;

}

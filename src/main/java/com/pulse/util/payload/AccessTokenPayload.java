package com.pulse.util.payload;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccessTokenPayload {

    @NotBlank
    private Long UserId;

    @NotBlank
    private Long sessionId;

    @NotBlank
    private Integer tokenVersion;
}

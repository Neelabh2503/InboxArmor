package com.InboxArmorr.InboxArmor.Dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class TokenPair {
    @NotEmpty
    String rerefreshToken;
    @NotEmpty
    String AccessToken;
}

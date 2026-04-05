package com.InboxArmorr.InboxArmor.Dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class refreshRequestDto
{
    @NotEmpty
    String oldRefreshToken;
}

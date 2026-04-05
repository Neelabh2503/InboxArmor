package com.InboxArmorr.InboxArmor.Dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class changePasswordDto
{
    private String oldPassword;
    private String newPassword;
}

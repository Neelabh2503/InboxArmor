package com.InboxArmorr.InboxArmor.Dto;

import com.InboxArmorr.InboxArmor.Entity.User;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Setter
@Getter
public class OauthResultDto
{
    private String AccessToken;
    private String RefreshToken;
    private Long userId;
    private String email;
    private Long ExpiresIn;
}

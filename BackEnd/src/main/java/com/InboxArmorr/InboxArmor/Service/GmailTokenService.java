package com.InboxArmorr.InboxArmor.Service;

import com.InboxArmorr.InboxArmor.Entity.OauthTokens;
import com.InboxArmorr.InboxArmor.Entity.User;
import org.springframework.stereotype.Service;

@Service
public interface GmailTokenService
{
    public OauthTokens getValidTokens(User user, String gmail);
}

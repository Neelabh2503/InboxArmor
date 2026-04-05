package com.InboxArmorr.InboxArmor.Service;

import com.InboxArmorr.InboxArmor.Entity.OauthTokens;
import com.InboxArmorr.InboxArmor.Entity.OauthWatch;
import org.springframework.stereotype.Service;

@Service
public interface fetchEmailService
{
    public void fetchNew(Long lastHistoryId, String email, OauthWatch watch, OauthTokens tokens);
}

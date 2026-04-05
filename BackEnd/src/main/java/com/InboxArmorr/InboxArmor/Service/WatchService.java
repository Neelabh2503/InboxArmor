package com.InboxArmorr.InboxArmor.Service;


import com.InboxArmorr.InboxArmor.Dto.GmailWatchResponse;
import com.InboxArmorr.InboxArmor.Dto.OauthResultDto;
import com.InboxArmorr.InboxArmor.Entity.OauthTokens;
import com.InboxArmorr.InboxArmor.Entity.User;
import com.InboxArmorr.InboxArmor.Repository.OAuthTokensRepository;
import com.google.api.services.gmail.model.WatchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
public interface WatchService
{
    public GmailWatchResponse getOrRefreshWatch(User user, String gmail);
    public void getWatch(OauthResultDto result);
}

package com.InboxArmorr.InboxArmor.Service.Implementation;

import com.InboxArmorr.InboxArmor.Entity.OauthTokens;
import com.InboxArmorr.InboxArmor.Entity.User;
import com.InboxArmorr.InboxArmor.Exceptions.invalidCredentialException;
import com.InboxArmorr.InboxArmor.Repository.OAuthTokensRepository;
import com.InboxArmorr.InboxArmor.Service.GmailTokenService;
import com.InboxArmorr.InboxArmor.Service.GoogleOAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class GmailTokenImplementations implements GmailTokenService
{
    private final OAuthTokensRepository tokensRepo;
    private final GoogleOAuthService googleOAuthClient;

    public OauthTokens getValidTokens(User user, String gmail) {

        OauthTokens tokens = tokensRepo.findByUserAndEmail(user, gmail).orElseThrow(() -> new invalidCredentialException("No linked account"));

        if (isExpired(tokens))
            refresh(tokens);

        tokens=tokensRepo.findByUserAndEmail(user, gmail).orElseThrow(() -> new invalidCredentialException("No linked account"));
        return tokens;
    }

    private boolean isExpired(OauthTokens tokens)
    {
        return tokens.getAccessTokenExpiry().isBefore(Instant.now());
    }

    private void refresh(OauthTokens tokens) {
        googleOAuthClient.refreshGoogle(tokens);
    }
}

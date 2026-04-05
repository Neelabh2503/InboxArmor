package com.InboxArmorr.InboxArmor.Service.Implementation;
import com.InboxArmorr.InboxArmor.Dto.GmailWatchResponse;
import com.InboxArmorr.InboxArmor.Dto.OauthResultDto;
import com.InboxArmorr.InboxArmor.Dto.WatchRequestBody;
import com.InboxArmorr.InboxArmor.Entity.OauthTokens;
import com.InboxArmorr.InboxArmor.Entity.OauthWatch;
import com.InboxArmorr.InboxArmor.Entity.User;
import com.InboxArmorr.InboxArmor.Entity.refreshToken;
import com.InboxArmorr.InboxArmor.Enum.WatchStatus;
import com.InboxArmorr.InboxArmor.Repository.OAuthTokensRepository;
import com.InboxArmorr.InboxArmor.Repository.OauthWatchRepository;
import com.InboxArmorr.InboxArmor.Repository.refreshTokenRepository;
import com.InboxArmorr.InboxArmor.Repository.userRepository;
import com.InboxArmorr.InboxArmor.Service.GmailTokenService;
import com.InboxArmorr.InboxArmor.Service.WatchService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WatchImplementations implements WatchService {

    private final OAuthTokensRepository tokensRepo;
    private final userRepository userRepo;
    private final OauthWatchRepository oauthWatchRepo;
    private final GmailTokenService gmailTokenService;

    @Value("${google.oauth.watch-uri}")
    private String watchUri;

    @Value("${google.oauth.topic.name}")
    private String topicName;

    private final RestTemplate restTemplate = new RestTemplate();


    @Override
    @Transactional
    public GmailWatchResponse getOrRefreshWatch(User user, String gmail)
    {
        OauthTokens tokens=gmailTokenService.getValidTokens(user, gmail);
        String accessToken = tokens.getAccessToken();
        String refreshToken = tokens.getRefreshToken();

        WatchRequestBody body = new WatchRequestBody();
        body.setTopicName(topicName);
        body.setLabelIds(List.of("INBOX"));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        HttpEntity<WatchRequestBody> entity = new HttpEntity<>(body, headers);
        ResponseEntity<GmailWatchResponse> response =
                restTemplate.exchange(
                        watchUri,
                        HttpMethod.POST,
                        entity,
                        GmailWatchResponse.class
                );

        GmailWatchResponse res = response.getBody();

        if (res == null) {
            throw new RuntimeException("Empty watch response");
        }

        System.out.println(res);
        Long expiry = Long.parseLong(res.getExpiration());
        Long historyId = Long.parseLong(res.getHistoryId());

        OauthWatch watch = oauthWatchRepo.findByUserAndEmail(user, gmail).orElseGet(OauthWatch::new);

        watch.setUser(user);
        watch.setEmail(gmail);

        watch.setRefreshToken(refreshToken);
        watch.setWatchExpiry(expiry);
        watch.setStatus(WatchStatus.ACTIVE);
        watch.setLastHistoryId(historyId);

        oauthWatchRepo.save(watch);
        return res;
    }


    @Override
    public void getWatch(OauthResultDto result)
    {
        Long userId = result.getUserId();
        String email=result.getEmail();

        User currentUser=userRepo.findById(userId).orElseThrow(()->new RuntimeException("User not found"));
        getOrRefreshWatch(currentUser,email);
    }
}

package com.InboxArmorr.InboxArmor.Service.Implementation;

import com.InboxArmorr.InboxArmor.Entity.OauthTokens;
import com.InboxArmorr.InboxArmor.Entity.OauthWatch;
import com.InboxArmorr.InboxArmor.Service.RedisQueueService;
import com.InboxArmorr.InboxArmor.Service.fetchEmailService;
import com.InboxArmorr.InboxArmor.Utils.GmailMessageMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;


@Service
@RequiredArgsConstructor
public class fetchEmailImplementations implements fetchEmailService
{
//    private final RestTemplate restTemplate;
    private final GmailMessageMapper gmailMessageMapper;
    private final RedisQueueService redisQueueService;
    @Override
    @Transactional
    public void fetchNew(
            Long lastHistoryId,
            String email,
            OauthWatch watch,
            OauthTokens tokens
    ) {

        try {
            if (tokens == null)
                return;

            String accessToken = tokens.getAccessToken();

            String pageToken = null;
            Long latestHistoryId = lastHistoryId;
            do
            {
                String url = "https://gmail.googleapis.com/gmail/v1/users/me/history" + "?startHistoryId=" + lastHistoryId;
                if (pageToken != null)
                {
                    url += "&pageToken=" + pageToken;
                }

                HttpHeaders headers = new HttpHeaders();
                headers.setBearerAuth(accessToken);

                HttpEntity<Void> entity =new HttpEntity<>(headers);
                RestTemplate rest = new RestTemplate();
                ResponseEntity<String> response =
                        rest.exchange(
                                url,
                                HttpMethod.GET,
                                entity,
                                String.class
                        );
                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(response.getBody());
                if (root.has("historyId")) {
                    latestHistoryId =
                            root.path("historyId").asLong();
                }
                JsonNode historyArray = root.path("history");
                if (historyArray.isArray())
                {
                    for (JsonNode history : historyArray) {
                        JsonNode added =
                                history.path("messagesAdded");

                        for (JsonNode msg : added) {

                            String messageId =
                                    msg.path("message")
                                            .path("id")
                                            .asText();
                            fetchFullEmail(accessToken, messageId,watch);
                        }
                    }
                }
                pageToken = root.path("nextPageToken").asText(null);
            }
            while (pageToken != null);
            watch.setLastHistoryId(latestHistoryId);

        }
        catch (HttpClientErrorException.NotFound e)
        {
            System.out.println("History expired. Full resync required.");
//            fullResync(email, watch);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }


    @Transactional
    private void fetchFullEmail(String accessToken, String messageId,OauthWatch watch)
    {
        try
        {
            String messageUrl = "https://gmail.googleapis.com/gmail/v1/users/me/messages/"+ messageId + "?format=full";
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            RestTemplate rest = new RestTemplate();
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = rest.exchange(
                            messageUrl,
                            HttpMethod.GET,
                            entity,
                            String.class
                    );

            ObjectMapper mapper = new ObjectMapper();
            JsonNode message = mapper.readTree(response.getBody());

            System.out.println(message);
            gmailMessageMapper.saveMessage(message, watch);
            System.out.println("Inserting message in Redis");
            redisQueueService.push(messageId);
        } catch (Exception e)
        {
            e.printStackTrace();
        }
    }
}

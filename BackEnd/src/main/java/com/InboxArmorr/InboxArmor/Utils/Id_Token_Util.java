package com.InboxArmorr.InboxArmor.Utils;

import com.InboxArmorr.InboxArmor.Configuration.GoogleOAuthConfig;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class Id_Token_Util
{
    private final GoogleOAuthConfig config;
    public String extractEmailFromIdToken(String idTokenString) {

        try {

            GoogleIdTokenVerifier verifier =
                    new GoogleIdTokenVerifier.Builder(
                            new NetHttpTransport(),
                            JacksonFactory.getDefaultInstance()
                    )
                            .setAudience(List.of(config.getClientId()))
                            .build();

            GoogleIdToken idToken = verifier.verify(idTokenString);

            if (idToken == null) {
                throw new RuntimeException("Invalid ID Token");
            }

            GoogleIdToken.Payload payload = idToken.getPayload();

            return payload.getEmail();

        } catch (Exception e) {
            throw new RuntimeException("Failed to verify ID token", e);
        }
    }
}
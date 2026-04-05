package com.InboxArmorr.InboxArmor.Service.Implementation;

import com.InboxArmorr.InboxArmor.Configuration.GoogleOAuthConfig;
import com.InboxArmorr.InboxArmor.Dto.OauthResultDto;
import com.InboxArmorr.InboxArmor.Entity.OauthTokens;
import com.InboxArmorr.InboxArmor.Entity.OauthWatch;
import com.InboxArmorr.InboxArmor.Entity.User;
import com.InboxArmorr.InboxArmor.Enum.OAuthProvider;
import com.InboxArmorr.InboxArmor.Enum.OAuthStatus;
import com.InboxArmorr.InboxArmor.Exceptions.invalidCredentialException;
import com.InboxArmorr.InboxArmor.Repository.OAuthTokensRepository;
import com.InboxArmorr.InboxArmor.Repository.OauthWatchRepository;
import com.InboxArmorr.InboxArmor.Repository.userRepository;
import com.InboxArmorr.InboxArmor.Service.GmailTokenService;
import com.InboxArmorr.InboxArmor.Service.GoogleOAuthService;
import com.InboxArmorr.InboxArmor.Service.fetchEmailService;
import com.InboxArmorr.InboxArmor.Utils.Id_Token_Util;
import com.InboxArmorr.InboxArmor.Utils.JwtUtil;
import com.InboxArmorr.InboxArmor.Utils.StateTokenUtil;
import com.InboxArmorr.InboxArmor.Utils.base64Decoder;
import com.google.api.client.auth.oauth2.TokenResponse;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class GoogleOAuthImplementations implements GoogleOAuthService
{
    private final GoogleAuthorizationCodeFlow flow;
    private final GoogleOAuthConfig config;
    private final ModelMapper modelMapper;
    private final JwtUtil jwtUtil;
    private final StateTokenUtil stateUtil;
    private final Id_Token_Util idTokenUtil;
    private final userRepository userRepository;
    private final OAuthTokensRepository oAuthTokensRepository;
    private final base64Decoder base64Decoder;
    private final OauthWatchRepository oauthWatchRepository;
    @Lazy
    @Autowired
    private fetchEmailService fetchEmailService;
    @Lazy
    @Autowired
    private  GmailTokenService gmailTokenService;
    @Override
    public String redirection(HttpServletRequest request, HttpServletResponse response) throws IOException
    {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer "))
        {
            response.sendError(401, "Unauthorized");
            return " ERROR ";
        }
        String token = authHeader.substring(7).trim(); //"Bearer ".length()=7
        Claims claim = jwtUtil.parseToken(token);
        Long userId = Long.parseLong(claim.getSubject());
        String state = stateUtil.generateState(Map.of("userId", userId));
        String authUrl = flow.newAuthorizationUrl().setRedirectUri(config.getRedirectUri()).setState(state).build();

//        response.sendRedirect(authUrl); //Uncomment this line when deploying...
        return authUrl;
    }


    @Override
    @Transactional
    public OauthResultDto callback(String code,String state) throws IOException
    {
        TokenResponse tokenResponse = flow.newTokenRequest(code).setRedirectUri(config.getRedirectUri()).execute();
        String idToken = (String) tokenResponse.get("id_token");
        String email = (String) idTokenUtil.extractEmailFromIdToken(idToken);
//        System.out.println("Singing in EMIAL::  " + email);
        String accessToken = tokenResponse.getAccessToken();
        String refreshToken = tokenResponse.getRefreshToken();
        Long userId = stateUtil.getUserId(state);
        User currentUser = userRepository.findByUserId(userId).orElseThrow(()->new invalidCredentialException("User not found"));
        Long expiresIn = tokenResponse.getExpiresInSeconds();
        Long expirySeconds = (expiresIn != null) ? expiresIn : 3600L;
        Instant expiry =
                Instant.now().plusSeconds(expirySeconds);

        Optional<OauthTokens> existing =
                oAuthTokensRepository.findByUserAndProviderAndEmail(
                        currentUser,
                        OAuthProvider.GOOGLE,
                        email
                );

        OauthTokens oauthTokens;

        if (existing.isPresent()) {
            oauthTokens = existing.get();

            oauthTokens.setAccessToken(accessToken);
            if(refreshToken!=null) {
                oauthTokens.setRefreshToken(refreshToken);
            }
            oauthTokens.setEmail(email);
            oauthTokens.setStatus(OAuthStatus.ACTIVE);
            oauthTokens.setAccessTokenExpiry(expiry);
            oauthTokens.setUpdatedAt(Instant.now());

        }
        else {
            oauthTokens = new OauthTokens();
            oauthTokens.setUser(currentUser);
            oauthTokens.setProvider(OAuthProvider.GOOGLE);
            oauthTokens.setAccessToken(accessToken);
            if(refreshToken!=null) {
                oauthTokens.setRefreshToken(refreshToken);
            }
            oauthTokens.setEmail(email);
            oauthTokens.setStatus(OAuthStatus.ACTIVE);
            oauthTokens.setAccessTokenExpiry(expiry);
            oauthTokens.setCreatedAt(Instant.now());
        }
        oAuthTokensRepository.save(oauthTokens);
        OauthResultDto result = new OauthResultDto();
        modelMapper.map(tokenResponse, result);
        result.setUserId(userId);
        result.setEmail(email);
        return result;
    }

    @Transactional
    public void refreshGoogle(OauthTokens tokenEntity) {

        RestTemplate rest = new RestTemplate();

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("client_id", config.getClientId());
        body.add("client_secret", config.getClientSecret());
        body.add("refresh_token", tokenEntity.getRefreshToken());
        body.add("grant_type", "refresh_token");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request =
                new HttpEntity<>(body, headers);

        ResponseEntity<Map> response =
                rest.postForEntity(
                        "https://oauth2.googleapis.com/token",
                        request,
                        Map.class
                );

        Map<String, Object> responseBody = response.getBody();
        if (responseBody == null || responseBody.containsKey("error")) {
            throw new RuntimeException("Failed to refresh Google token");
        }
        String newAccessToken = (String) responseBody.get("access_token");
        Number expiresInNumber = (Number) responseBody.get("expires_in");

        long expiresIn = expiresInNumber.longValue();
        tokenEntity.setAccessToken(newAccessToken);
        tokenEntity.setAccessTokenExpiry(Instant.now().plusSeconds(expiresIn));
        if (responseBody.containsKey("refresh_token")) {
            tokenEntity.setRefreshToken(
                    (String) responseBody.get("refresh_token")
            );
        }
        oAuthTokensRepository.save(tokenEntity);
    }

    @Transactional
    public String getValidGoogleToken(User user, String email) {

        OauthTokens token =
                oAuthTokensRepository
                        .findByUserAndProviderAndEmail(user, OAuthProvider.GOOGLE, email)
                        .orElseThrow(() ->
                                new RuntimeException("Google account not linked")
                        );

        if (token.getStatus() != OAuthStatus.ACTIVE) {
            throw new RuntimeException("Google account inactive");
        }

        if (token.getRefreshToken() == null) {
            throw new RuntimeException("No refresh token available");
        }

        if (token.getAccessTokenExpiry().isBefore(Instant.now())) {
            try {
                refreshGoogle(token);
            } catch (Exception e) {
                token.setStatus(OAuthStatus.REVOKED);
                oAuthTokensRepository.save(token);
                throw new RuntimeException("Google re-authentication required");
            }
        }

        return token.getAccessToken();
    }







    @Override
    @Transactional
    public void notifyBackend(JsonNode message)
    {
        JsonNode data=message.get("data");
        if(data.isMissingNode() || data.isNull())
        {
            return ;
        }
        String dataB64=base64Decoder.decode(data.asText());
        ObjectMapper mapper = new ObjectMapper();
        JsonNode decodedNode =mapper.readTree(dataB64);
        String email =
                decodedNode.path("emailAddress").asText(null);
        long historyId =
                decodedNode.path("historyId").asLong(-1);
        List<OauthWatch> watches =
                oauthWatchRepository.findAllByEmail(email);

        for (OauthWatch currentWatch : watches) {

            long lastHistoryId = currentWatch.getLastHistoryId();

            User user = currentWatch.getUser();

            OauthTokens tokens =
                    gmailTokenService.getValidTokens(user, email);

            if (lastHistoryId < historyId) {

                fetchEmailService.fetchNew(
                        lastHistoryId,
                        email,
                        currentWatch,
                        tokens
                );

                currentWatch.setLastHistoryId(historyId);
            }

            oauthWatchRepository.save(currentWatch);
        }

        System.out.println("dataB64:"+dataB64);

    }


    @Override
    @Transactional
    public String deleteAccount(String email, HttpServletRequest request) {

        Long userId = jwtUtil.getUserId(request);
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "User not found"));

        OauthWatch watch = oauthWatchRepository
                .findByUserAndEmail(user, email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Account not linked"));

        oauthWatchRepository.delete(watch);
        return "Account Deleted";
    }
}

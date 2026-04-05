package com.InboxArmorr.InboxArmor.Service.Implementation;

import com.InboxArmorr.InboxArmor.Dto.*;
import com.InboxArmorr.InboxArmor.Entity.OauthWatch;
import com.InboxArmorr.InboxArmor.Entity.User;
import com.InboxArmorr.InboxArmor.Exceptions.ResourceNotFoundException;
import com.InboxArmorr.InboxArmor.Repository.EmailsRepository;
import com.InboxArmorr.InboxArmor.Repository.OauthWatchRepository;
import com.InboxArmorr.InboxArmor.Repository.refreshTokenRepository;
import com.InboxArmorr.InboxArmor.Repository.userRepository;
import com.InboxArmorr.InboxArmor.Utils.JwtUtil;
import com.InboxArmorr.InboxArmor.Utils.refreshTokenUtil;
import com.InboxArmorr.InboxArmor.Service.userService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import com.InboxArmorr.InboxArmor.Exceptions.invalidCredentialException;
import org.springframework.beans.factory.annotation.Value;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.JsonNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;


@Service
@RequiredArgsConstructor
public class userImplementations implements userService
{
    private final PasswordEncoder passwordEncoder;
    private final userRepository userRepository;
    private final refreshTokenUtil refreshGenerator;
    private final JwtUtil jwtUtil;
    private final ModelMapper modelMapper;
    private final refreshTokenRepository refreshTokenRepository;
    private final OauthWatchRepository oauthWatchRepository;
    private final EmailsRepository emailsRepository;

    @Value("${spring.cyberTrendsUri}")
    private String trendUri;

    @Override
    public void RegisterUser(UserDto userDto)
    {
        String passwordHash=passwordEncoder.encode(userDto.getPassword());
        User user=new User();
        user.setUsername(userDto.getName());
        user.setRegisteredEmail(userDto.getEmail());
        user.setPasswordHash(passwordHash);
        user.setIsVerified(false);
        userRepository.save(user);
    }

    @Override
    public TokenPair Login(loginDto userloginDto)
    {
        User user = userRepository.findByRegisteredEmail(userloginDto.getEmail()).orElseThrow(() -> new invalidCredentialException("Invalid credentials"));
        if (!passwordEncoder.matches(userloginDto.getPassword(), user.getPasswordHash()))
        {
            throw new invalidCredentialException("Invalid credentials");
        }

        if(!user.getIsVerified())
            throw new invalidCredentialException("User Verification Pending");

        String accessToken=jwtUtil.generateToken(user);
        String refreshToken=refreshGenerator.generaterefreshToken(user.getUserId());


        TokenPair newTokens=new TokenPair();
        newTokens.setRerefreshToken(refreshToken);
        newTokens.setAccessToken(accessToken);

        return newTokens;
    }
    @Override
    public boolean changePassword(HttpServletRequest request, changePasswordDto changePassDto)
    {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new invalidCredentialException("Missing token");
        }
        String token = authHeader.substring(7).trim(); //"Bearer ".length()=7
        Claims claim = jwtUtil.parseToken(token);
        Long userId = Long.parseLong(claim.getSubject());
        User user=userRepository.findByUserId(userId).orElseThrow(() -> new ResourceNotFoundException("No user found"));

        System.out.println(changePassDto.getOldPassword());
        if (!passwordEncoder.matches(changePassDto.getOldPassword(), user.getPasswordHash()))
        {
            throw new invalidCredentialException("Invalid credentials");
        }
        String passwordHash=passwordEncoder.encode(changePassDto.getNewPassword());
        user.setPasswordHash(passwordHash);
        userRepository.save(user);
        return true;
    }


    @Override
    public dashBoardDto getDashBoardStats(HttpServletRequest request)
    {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new invalidCredentialException("Missing token");
        }

        String token = authHeader.substring(7).trim();
        Claims claim = jwtUtil.parseToken(token);
        Long userId = Long.parseLong(claim.getSubject());
        User user=userRepository.findByUserId(userId).orElseThrow(() -> new ResourceNotFoundException("No user found"));
        List<OauthWatch> watches = oauthWatchRepository.findAllByUser(user);
        if(watches.isEmpty())
            return new dashBoardDto(0L,0L,0L,0L);

        List<Long> watchIds = watches.stream()
                .map(OauthWatch::getId)
                .toList();

        List<Double> scores = emailsRepository.findConfidenceScoresByWatchIds(watchIds);

        Long safe = 0L,lowRisk = 0L,mediumRisk = 0L,highRisk = 0L;

        for(Double score : scores)
        {
            if(score == null)
                continue;
            if(score <= 25)
                safe++;
            else if(score <= 50)
                lowRisk++;
            else if(score <= 75)
                mediumRisk++;
            else
                highRisk++;
        }
        return new dashBoardDto(safe, lowRisk, mediumRisk, highRisk);
    }

    @Override
    @Transactional
    public String Logout(HttpServletRequest request, HttpServletResponse response, logoutDto logoutDto)
    {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new invalidCredentialException("Missing token");
        }
        String token = authHeader.substring(7).trim(); //"Bearer ".length()=7
        Claims claim = jwtUtil.parseToken(token);
        Long userId = Long.parseLong(claim.getSubject());
        int deleted=refreshTokenRepository.deleteByRefreshToken(logoutDto.getRefreshToken(),userId);
        if (deleted == 0) {
            throw new invalidCredentialException("Invalid refresh token");
        }
        return "Logout Succesfully Completed";
    }


    public UserInfoDto  getUserInfo(HttpServletRequest request)
    {
        Long userId=jwtUtil.getUserId(request);
        User user=userRepository.findByUserId(userId).orElseThrow(()-> new invalidCredentialException("User Not Found"));
        return modelMapper.map(user, UserInfoDto.class);
    }


    @Override
    public String uploadProfilePhoto(HttpServletRequest request, MultipartFile file) throws IOException {

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new invalidCredentialException("Missing token");
        }
        String token = authHeader.substring(7).trim(); //"Bearer ".length()=7
        Claims claim = jwtUtil.parseToken(token);
        Long userId = Long.parseLong(claim.getSubject());
        User user=userRepository.findByUserId(userId).orElseThrow(() -> new ResourceNotFoundException("No user found"));

        String uploadDir = "uploads/profile/";
        Files.createDirectories(Paths.get(uploadDir));

        String fileName = userId + ".jpg";
        Path filePath = Paths.get(uploadDir + fileName);

        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        String photoUrl = "/uploads/profile/" + fileName;

        user.setProfilePhotoUrl(photoUrl);
        userRepository.save(user);

        return photoUrl;
    }

    @Override
    public String getProfilePhoto(HttpServletRequest request) {

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new invalidCredentialException("Missing token");
        }
        String token = authHeader.substring(7).trim(); //"Bearer ".length()=7
        Claims claim = jwtUtil.parseToken(token);
        Long userId = Long.parseLong(claim.getSubject());
        User user=userRepository.findByUserId(userId).orElseThrow(() -> new ResourceNotFoundException("No user found"));

        return user.getProfilePhotoUrl();
    }


    @Override
    public List<TrendDto> fetchCyberTrends() {

        RestTemplate restTemplate = new RestTemplate();

        System.out.println("Trend URL: " + trendUri);

        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", "InboxArmorBot/1.0");
        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<JsonNode> response = restTemplate.exchange(
                trendUri,
                HttpMethod.GET,
                entity,
                JsonNode.class
        );

        JsonNode body = response.getBody();

        List<TrendDto> trends = new ArrayList<>();

        JsonNode posts = body.get("data").get("children");

        int count = 0;

        for (JsonNode post : posts) {

            if (count == 2) break;

            JsonNode data = post.get("data");

            String id = data.get("id").asText();
            String title = data.get("title").asText();
            String selfText = data.get("selftext").asText("");

            String summary = selfText.length() > 150
                    ? selfText.substring(0,150) + "..."
                    : selfText;

            String severity = "warning";

            String lower = title.toLowerCase();

            if(lower.contains("vulnerability")
                    || lower.contains("zero-day")
                    || lower.contains("exploit")
                    || lower.contains("ransomware"))
            {
                severity = "critical";
            }

            trends.add(new TrendDto(id, title, summary, severity));

            count++;
        }

        return trends;
    }
}

package com.InboxArmorr.InboxArmor.Service;

import com.InboxArmorr.InboxArmor.Dto.OauthResultDto;
import com.InboxArmorr.InboxArmor.Entity.OauthTokens;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

import java.io.IOException;

@Service
public interface GoogleOAuthService
{
   String redirection(HttpServletRequest request,HttpServletResponse response) throws IOException;
   OauthResultDto callback(String code,String state) throws IOException;
   void refreshGoogle(OauthTokens tokenEntity);
   void notifyBackend(JsonNode message);
   String deleteAccount(String email,HttpServletRequest request);
}

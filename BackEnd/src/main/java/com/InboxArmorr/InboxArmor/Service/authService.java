package com.InboxArmorr.InboxArmor.Service;


import com.InboxArmorr.InboxArmor.Dto.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

@Service
public interface authService
{
    public String getRefreshToken(loginDto userloginDto);
    public TokenPair refreshAccessToken(refreshRequestDto oldAccessToken);
    public String getEmailVerificationToken(emailVerificationDto emailVerificationDto);
    public boolean verifyEmailToken(String token);
    public void sendPasswordResetLink(String email);
    public void updatePassword(String token,String password,String confirmPassword);
}

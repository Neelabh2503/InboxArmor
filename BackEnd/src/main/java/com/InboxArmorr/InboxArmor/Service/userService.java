package com.InboxArmorr.InboxArmor.Service;

import com.InboxArmorr.InboxArmor.Dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;


@Service
public interface userService
{
    public void RegisterUser(UserDto userDto);
    public TokenPair Login(loginDto userloginDto);
    public String Logout(HttpServletRequest httpServletRequest, HttpServletResponse response, logoutDto logoutDto);
    public UserInfoDto getUserInfo(HttpServletRequest request);
    public boolean changePassword(HttpServletRequest request, changePasswordDto changePassDto);
    public dashBoardDto getDashBoardStats(HttpServletRequest request);
    public List<TrendDto> fetchCyberTrends();
    public String uploadProfilePhoto(HttpServletRequest request, MultipartFile file) throws IOException;
    public String getProfilePhoto(HttpServletRequest request);
}

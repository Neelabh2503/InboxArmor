package com.InboxArmorr.InboxArmor.Controller;

import com.InboxArmorr.InboxArmor.Dto.TrendDto;
import com.InboxArmorr.InboxArmor.Dto.UserInfoDto;
import com.InboxArmorr.InboxArmor.Dto.changePasswordDto;
import com.InboxArmorr.InboxArmor.Dto.dashBoardDto;
import com.InboxArmorr.InboxArmor.Service.userService;
import com.InboxArmorr.InboxArmor.Utils.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController
{
    final JwtUtil jwtUtil;
    final userService userService;
    @GetMapping("/start")
    public String CheckConnection(HttpServletRequest request)
    {
        System.out.println("start");
        Claims claim=jwtUtil.parseToken(request.getHeader("Authorization").substring(7).trim());
        System.out.println("Claim:"+claim);
        return "The Connection is Secure!!";
    }

    @GetMapping("userInfo")
    UserInfoDto getUsrInfo(HttpServletRequest request)
    {
        System.out.println("USER Info hit!!");
        return userService.getUserInfo(request);
    }

    @PostMapping("/changePassword")
    public ResponseEntity<?> changePassword(HttpServletRequest request,@RequestBody changePasswordDto changePassDto)
    {
        System.out.println("Change Password hit!!");
        System.out.println(changePassDto.getOldPassword());
        System.out.println(changePassDto.getNewPassword());
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(userService.changePassword(request,changePassDto));
    }

    @GetMapping("/dashBoardStats")
    public ResponseEntity<dashBoardDto> getDashBoardStats(HttpServletRequest request)
    {
        return ResponseEntity.status(HttpStatus.OK).body(userService.getDashBoardStats(request));
    }

    @GetMapping("/cyberTrends")
    public ResponseEntity<List<TrendDto>> getCyberTrends()
    {
        return ResponseEntity.status(HttpStatus.OK).body(userService.fetchCyberTrends());
    }
    @PostMapping("/uploadProfilePhoto")
    public ResponseEntity<?> uploadProfilePhoto(
            HttpServletRequest request,
            @RequestParam("file") MultipartFile file) throws IOException {

        String url = userService.uploadProfilePhoto(request, file);

        return ResponseEntity.ok(
                java.util.Map.of("profilePhotoUrl", url)
        );
    }

    @GetMapping("/profilePhoto")
    public ResponseEntity<?> getProfilePhoto(HttpServletRequest request) {

        String url = userService.getProfilePhoto(request);

        return ResponseEntity.ok(
                java.util.Map.of("profilePhotoUrl", url)
        );
    }
}



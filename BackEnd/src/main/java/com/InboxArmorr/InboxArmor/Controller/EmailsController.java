package com.InboxArmorr.InboxArmor.Controller;

import com.InboxArmorr.InboxArmor.Dto.EmailMetaDto;

import com.InboxArmorr.InboxArmor.Dto.connectedAccountsDto;
import com.InboxArmorr.InboxArmor.Dto.fullEmailDto;
import com.InboxArmorr.InboxArmor.Service.EmailDeliveryService;
import com.InboxArmorr.InboxArmor.Service.GoogleOAuthService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("emails")
@RequiredArgsConstructor
public class EmailsController
{
    private final EmailDeliveryService emailDeliveryService;
    private final GoogleOAuthService googleOAuthService;
    @GetMapping("/getEmails")
    Page<EmailMetaDto> fetchEmails(@RequestParam int PageNo,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam String targetEmail
            , HttpServletRequest request)
    {
        return emailDeliveryService.getEmails(targetEmail,PageNo,size,request);
    }

    @GetMapping("/deleteAccount")
    ResponseEntity<String> deleteLinkedAccount(@RequestParam String email, HttpServletRequest request)
    {
        return ResponseEntity.status(HttpStatus.OK).body(googleOAuthService.deleteAccount(email,request));
    }

    @GetMapping("/getConnectedAccounts")
    ResponseEntity<connectedAccountsDto> fetchConnectedAccounts(HttpServletRequest request)
    {
        return ResponseEntity.status(HttpStatus.OK).body(emailDeliveryService.fetchConnectedAccounts(request));
    }

    @GetMapping("getFullEmail")
    ResponseEntity<fullEmailDto>  getFullEmail(@RequestParam String gmailId)
    {
        return ResponseEntity.status(HttpStatus.OK).body(emailDeliveryService.fetchFullEmail(gmailId));
    }
}

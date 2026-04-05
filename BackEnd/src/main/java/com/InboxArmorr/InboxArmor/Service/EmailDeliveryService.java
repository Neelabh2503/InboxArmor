package com.InboxArmorr.InboxArmor.Service;

import com.InboxArmorr.InboxArmor.Dto.EmailMetaDto;
import com.InboxArmorr.InboxArmor.Dto.connectedAccountsDto;
import com.InboxArmorr.InboxArmor.Dto.fullEmailDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface EmailDeliveryService
{
    public Page<EmailMetaDto> getEmails(String targetEmail, int PageNo, int size, HttpServletRequest httpServletRequest);
    public connectedAccountsDto fetchConnectedAccounts(HttpServletRequest httpServletRequest);
    public fullEmailDto fetchFullEmail(String gmailId);
}

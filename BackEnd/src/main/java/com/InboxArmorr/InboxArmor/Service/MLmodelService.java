package com.InboxArmorr.InboxArmor.Service;


import com.InboxArmorr.InboxArmor.Entity.Emails;
import org.springframework.stereotype.Service;

@Service
public interface MLmodelService
{
    public void SendRequest(String gmailId);
}

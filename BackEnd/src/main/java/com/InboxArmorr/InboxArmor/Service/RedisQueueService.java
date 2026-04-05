package com.InboxArmorr.InboxArmor.Service;


import org.springframework.stereotype.Service;

@Service
public interface RedisQueueService
{
    public void push(String gmailId);
}

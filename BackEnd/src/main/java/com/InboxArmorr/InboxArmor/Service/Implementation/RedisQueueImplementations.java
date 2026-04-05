package com.InboxArmorr.InboxArmor.Service.Implementation;


import com.InboxArmorr.InboxArmor.Service.RedisQueueService;
import com.InboxArmorr.InboxArmor.Utils.RedisQueueConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RedisQueueImplementations implements RedisQueueService
{
    private final StringRedisTemplate redisTemplate;
    static final String RedisQueueName=RedisQueueConstants.MAIN_QUEUE;
    static final String PROCESSING_QUEUE = RedisQueueConstants.PROCESSING_QUEUE;
    static final String RETRY_QUEUE = RedisQueueConstants.DEAD_LETTER_QUEUE;

    @Override
    public void push(String gmailId)
    {
        redisTemplate.opsForList().leftPush(RedisQueueName,gmailId);
    }
}

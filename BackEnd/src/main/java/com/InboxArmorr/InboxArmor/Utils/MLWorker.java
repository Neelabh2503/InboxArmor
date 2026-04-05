package com.InboxArmorr.InboxArmor.Utils;

import com.InboxArmorr.InboxArmor.Entity.Emails;
import com.InboxArmorr.InboxArmor.Repository.EmailsRepository;

import com.InboxArmorr.InboxArmor.Service.MLmodelService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.core.task.TaskExecutor;

import java.time.Duration;


@Component
@RequiredArgsConstructor
public class MLWorker implements ApplicationRunner {

    private final TaskExecutor mlTaskExecutor;
    private final StringRedisTemplate redisTemplate;
    private final EmailsRepository emailsRepository;
    private final MLmodelService mlmodelService;
    private static final String MAIN_QUEUE = RedisQueueConstants.MAIN_QUEUE;
    private static final String PROCESSING_QUEUE = RedisQueueConstants.PROCESSING_QUEUE;
    private static final String DEAD_LETTER_QUEUE = RedisQueueConstants.DEAD_LETTER_QUEUE;

    @Override
    public void run(ApplicationArguments args) {
        System.out.println("Starting MLWorker...");
        mlTaskExecutor.execute(this::consume);
    }

    private void consume() {
        while (true) {
            try {

                String gmailId = redisTemplate.opsForList()
                        .rightPopAndLeftPush(
                                MAIN_QUEUE,
                                PROCESSING_QUEUE,
                                Duration.ofSeconds(5)
                        );

                if (gmailId != null) {
                    process(gmailId);
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void process(String gmailId) {
        try {

            Emails email = emailsRepository
                    .findByGmailId(gmailId)
                    .orElseThrow();

            applyRateLimit();
            mlmodelService.SendRequest(gmailId);
            removeFromProcessing(gmailId);
        }
        catch (Exception e)
        {
            handleFailure(gmailId);
        }
    }

    private void removeFromProcessing(String gmailId) {
        redisTemplate.opsForList()
                .remove(PROCESSING_QUEUE, 1, gmailId);
    }

    private void handleFailure(String gmailId) {

        String retryKey = "retry:" + gmailId;

        Long retries = redisTemplate.opsForValue().increment(retryKey);

        if (retries == 1) {
            redisTemplate.expire(retryKey, Duration.ofHours(1));
        }

        if (retries > 3)
        {
            redisTemplate.opsForList()
                    .leftPush(DEAD_LETTER_QUEUE, gmailId);

            removeFromProcessing(gmailId);
            return;
        }
        redisTemplate.opsForList()
                .leftPush(MAIN_QUEUE, gmailId);

        removeFromProcessing(gmailId);
    }

    private void applyRateLimit() throws InterruptedException {
        Thread.sleep(12000); // 5 per minute
    }
}
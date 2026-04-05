package com.InboxArmorr.InboxArmor.Utils;

public class RedisQueueConstants {

    public static final String MAIN_QUEUE = "ML_QUEUE";
    public static final String PROCESSING_QUEUE = "ML_PROCESSING";
    public static final String DEAD_LETTER_QUEUE = "ML_DLQ";

    private RedisQueueConstants() {}
}
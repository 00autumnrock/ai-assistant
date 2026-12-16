package com.shanyangcode.common.constant;

/**
 * Kafka 主题常量
 */
public class KafkaTopicConstant {
    /**
     * 好友请求创建事件主题
     */
    public static final String FRIEND_REQUEST_CREATION = "friend-request-creation";
    
    /**
     * 好友请求过期事件主题
     */
    public static final String FRIEND_REQUEST_EXPIRATION = "friend-request-expiration";
    
    /**
     * 系统通知主题
     */
    public static final String SYSTEM_NOTIFICATION = "system-notification-topic";
    public static final String SYSTEM_NOTIFICATION_TOPIC = "system-notification-topic";
    
    /**
     * 好友请求过期任务消费者组
     */
    public static final String GROUP_FRIEND_REQUEST_ENQUEUER = "friend-request-enqueuer-group";
}

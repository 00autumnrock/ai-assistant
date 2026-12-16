package com.shanyangcode.common.model.dto;

import lombok.Data;

import java.util.Map;

/**
 * 系统通知消息
 */
@Data
public class SystemNotificationMessage {
    /**
     * 消息ID
     */
    private String messageId;
    
    /**
     * 会话ID
     */
    private Long sessionId;
    
    /**
     * 发送者ID
     */
    private Long senderId;
    
    /**
     * 接收者ID
     */
    private Long receiverId;
    
    /**
     * 消息类型
     */
    private Integer type;
    
    /**
     * 会话类型
     */
    private Integer sessionType;
    
    /**
     * 时间戳
     */
    private Long timestamp;
    
    /**
     * 消息内容
     */
    private String message;
    
    /**
     * 扩展数据
     */
    private Map<String, Object> body;
}

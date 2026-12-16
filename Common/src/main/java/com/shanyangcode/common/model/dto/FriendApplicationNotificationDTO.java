package com.shanyangcode.common.model.dto;

import lombok.Data;

/**
 * 好友申请通知 DTO
 */
@Data
public class FriendApplicationNotificationDTO {
    /**
     * 申请人用户名
     */
    private String applyUserName;
    
    /**
     * 申请人用户ID
     */
    private Long applyUserId;
    
    /**
     * 申请人头像
     */
    private String applyFriendAvatar;
    
    /**
     * 申请消息
     */
    private String message;
    
    /**
     * 接收人用户ID
     */
    private Long receiverId;
}

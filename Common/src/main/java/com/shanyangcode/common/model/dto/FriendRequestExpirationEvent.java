package com.shanyangcode.common.model.dto;

import lombok.Data;

/**
 * 好友请求过期事件
 */
@Data
public class FriendRequestExpirationEvent {
    /**
     * 好友申请ID
     */
    private Long applyFriendId;
    
    /**
     * 过期时间
     */
    private Long expireTime;
}

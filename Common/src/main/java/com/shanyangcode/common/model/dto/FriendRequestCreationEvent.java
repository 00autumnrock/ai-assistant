package com.shanyangcode.common.model.dto;

import lombok.Data;

/**
 * 好友请求创建事件
 */
@Data
public class FriendRequestCreationEvent {
    /**
     * 好友申请ID
     */
    private Long applyFriendId;
    
    /**
     * 创建时间
     */
    private Long createTime;
    
    /**
     * 过期时间
     */
    private Long expireTime;
}

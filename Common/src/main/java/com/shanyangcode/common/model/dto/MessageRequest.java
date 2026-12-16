package com.shanyangcode.common.model.dto;

import lombok.Data;

import java.util.Date;

/**
 * 消息请求数据传输对象
 *
 * @author xieha
 */
@Data
public class MessageRequest {
    private Long sessionId;
    private Long receiverId;
    private Long senderId;
    private Integer type;
    private Integer sessionType;
    private Date createTime;
    private Long messageId;
    private String clientMessageId;
    private MessageBody body;

    /**
     * 兼容实时服务中历史的拼写，实际字段统一使用 receiverId。
     */
    public Long getRecieverId() {
        return receiverId;
    }

    public void setRecieverId(Long recieverId) {
        this.receiverId = recieverId;
    }
}

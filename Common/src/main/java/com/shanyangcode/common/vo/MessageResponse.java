package com.shanyangcode.common.vo;

import com.shanyangcode.common.model.dto.MessageBody;
import lombok.Data;

/**
 * 消息响应视图对象
 *
 * @author xieha
 */
@Data
public class MessageResponse {
    private Long sessionId;
    private Long receiverId;
    private Long senderId;
    private Integer type;
    private Integer sessionType;
    private String createdTime;
    private Long messageId;
    private String clientMessageId;
    private String nickname;
    private String avatar;
    private Integer role;

    /**
     * 消息体，包含 content、replyId 以及红包消息专用字段
     */
    private MessageBody body;
}

package com.shanyangcode.common.model.dto;

import lombok.Data;

/**
 * 消息体数据传输对象
 * <p>
 * 统一的消息体结构，适用于聊天消息与红包消息。
 * 红包消息专用字段与 {@link MessageRequest#getBody()} 配合使用。
 *
 * @author xieha
 */
@Data
public class MessageBody {
    /**
     * 文本内容
     */
    private String content;

    /**
     * 回复的消息 ID
     */
    private Long replyId;

    /**
     * 红包 ID（红包消息专用）
     */
    private String redPacketId;

    /**
     * 红包封面文案（红包消息专用）
     */
    private String redPacketWrapperText;
}

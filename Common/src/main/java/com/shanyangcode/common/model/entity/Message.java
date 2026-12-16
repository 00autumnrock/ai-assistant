package com.shanyangcode.common.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@TableName(value  ="message")
@Data
public class Message implements Serializable {
    @TableId
    private Long messageId;
    private Long sessionId;
    private Long senderId;
    private Integer Type;
    private String content;
    private Long replyId;
    private Date createTime;
    private Date updateTime;
    private Integer sessionType;
    @TableField(exist = false)
    @Serial
    private static final long serialVersionUID = 1L;
}

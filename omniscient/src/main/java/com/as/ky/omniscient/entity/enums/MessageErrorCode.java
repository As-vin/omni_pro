package com.as.ky.omniscient.entity.enums;

import lombok.Getter;

/**
 * @ClassName DatabaseErrorCode
 * @Description TODO 消息服务错误码枚举  格式: M-XX-XXX
 * @Author ***shenjinwen***
 * @Date 2025/12/19
 * @Version 1.0
 */
@Getter
public enum MessageErrorCode {

    // ================== 消息发送错误 M-01-XXX ==================
    MESSAGE_SEND_FAILED("M-01-001", "消息发送失败"),
    MESSAGE_RECEIVER_INVALID("M-01-002", "消息接收方无效"),
    MESSAGE_CONTENT_EMPTY("M-01-003", "消息内容为空"),
    MESSAGE_CONTENT_TOO_LONG("M-01-004", "消息内容过长"),
    MESSAGE_TEMPLATE_NOT_FOUND("M-01-005", "消息模板不存在"),

    TODO_SEND_FAILED("M-01-101", "待办发送失败"),
    TODO_RECEIVER_INVALID("M-01-102", "待办接收方无效"),
    TODO_CONTENT_EMPTY("M-01-103", "待办内容为空"),
    TODO_CONTENT_TOO_LONG("M-01-104", "待办内容过长"),

    // 邮件相关 M-01-2XX
    EMAIL_SEND_FAILED("M-01-201", "邮件发送失败"),
    EMAIL_ADDRESS_INVALID("M-01-202", "邮箱地址无效"),
    EMAIL_TEMPLATE_INVALID("M-01-203", "邮件模板无效"),
    EMAIL_ATTACHMENT_TOO_LARGE("M-01-204", "邮件附件过大"),

    // 推送相关 M-01-3XX
    PUSH_SEND_FAILED("M-01-301", "推送消息发送失败"),
    PUSH_TOKEN_INVALID("M-01-302", "推送令牌无效"),
    PUSH_PLATFORM_NOT_SUPPORTED("M-01-303", "推送平台不支持"),
    PUSH_CERTIFICATE_INVALID("M-01-304", "推送证书无效"),

    // 短信相关 M-01-4XX
    SMS_SEND_FAILED("M-01-401", "短信发送失败"),
    SMS_TEMPLATE_INVALID("M-01-402", "短信模板无效"),

    // ================== 消息队列错误 M-02-XXX ==================
    MQ_ERROR("M-02-001", "消息队列异常"),
    MQ_PRODUCE_FAILED("M-02-002", "消息生产失败"),
    MQ_CONSUME_FAILED("M-02-003", "消息消费失败"),
    MQ_ACK_FAILED("M-02-004", "消息确认失败"),
    MQ_DLQ_FAILED("M-02-005", "死信队列处理失败"),

    // 队列相关 M-02-1XX
    QUEUE_NOT_FOUND("M-02-101", "消息队列不存在"),
    QUEUE_CREATE_FAILED("M-02-102", "消息队列创建失败"),
    QUEUE_DELETE_FAILED("M-02-103", "消息队列删除失败"),
    QUEUE_PURGE_FAILED("M-02-104", "消息队列清空失败"),

    // 主题相关 M-02-2XX
    TOPIC_NOT_FOUND("M-02-201", "消息主题不存在"),
    TOPIC_CREATE_FAILED("M-02-202", "消息主题创建失败"),
    TOPIC_DELETE_FAILED("M-02-203", "消息主题删除失败"),
    TOPIC_SUBSCRIBE_FAILED("M-02-204", "主题订阅失败"),

    // ================== 消息存储错误 M-03-XXX ==================
    MESSAGE_STORAGE_ERROR("M-03-001", "消息存储异常"),
    MESSAGE_SAVE_FAILED("M-03-002", "消息保存失败"),
    MESSAGE_QUERY_FAILED("M-03-003", "消息查询失败"),
    MESSAGE_DELETE_FAILED("M-03-004", "消息删除失败"),
    MESSAGE_UPDATE_FAILED("M-03-005", "消息更新失败"),

    // 消息状态相关 M-03-1XX
    MESSAGE_STATUS_INVALID("M-03-101", "消息状态无效"),
    MESSAGE_ALREADY_READ("M-03-102", "消息已读"),
    MESSAGE_ALREADY_DELETED("M-03-103", "消息已删除"),
    MESSAGE_EXPIRED("M-03-104", "消息已过期");

    /**
     * 错误码
     */
    private final String code;

    /**
     * 错误描述
     */
    private final String message;

    MessageErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 通过code获取枚举
     */
    public static MessageErrorCode getByCode(String code) {
        for (MessageErrorCode errorCode : MessageErrorCode.values()) {
            if (errorCode.getCode().equals(code)) {
                return errorCode;
            }
        }
        return MESSAGE_SEND_FAILED;
    }
}

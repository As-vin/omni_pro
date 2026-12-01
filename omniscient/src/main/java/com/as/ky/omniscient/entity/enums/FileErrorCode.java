package com.as.ky.omniscient.entity.enums;

import lombok.Getter;

/**
 * @ClassName DatabaseErrorCode
 * @Description TODO 文件服务错误码枚举  格式: F-XX-XXX
 * @Author ***shenjinwen***
 * @Date 2025/12/19
 * @Version 1.0
 */
@Getter
public enum FileErrorCode {

    FILE_UN_KNOWN_ERROR("F-01-001", "未知的文件错误类型"),
    // ================== 文件上传错误 F-01-XXX ==================
    FILE_UPLOAD_FAILED("F-01-002", "文件上传失败"),
    FILE_TOO_LARGE("F-01-003", "文件大小超过限制"),
    FILE_TYPE_NOT_SUPPORTED("F-01-004", "文件类型不支持"),
    FILE_NAME_INVALID("F-01-005", "文件名无效"),
    FILE_EMPTY("F-01-006", "文件为空"),

    // 文件格式相关 F-01-1XX
    FILE_FORMAT_ERROR("F-01-101", "文件格式错误"),
    FILE_CORRUPTED("F-01-102", "文件已损坏"),
    FILE_ENCODING_ERROR("F-01-103", "文件编码错误"),

    // 文件分片上传 F-01-2XX
    CHUNK_UPLOAD_FAILED("F-01-201", "文件分片上传失败"),
    CHUNK_MISSING("F-01-202", "文件分片缺失"),
    CHUNK_ORDER_ERROR("F-01-203", "文件分片顺序错误"),
    CHUNK_MERGE_FAILED("F-01-204", "文件分片合并失败"),

    // ================== 文件存储错误 F-02-XXX ==================
    FILE_STORAGE_ERROR("F-02-001", "文件存储异常"),
    FILE_SAVE_FAILED("F-02-002", "文件保存失败"),
    FILE_READ_FAILED("F-02-003", "文件读取失败"),
    FILE_DELETE_FAILED("F-02-004", "文件删除失败"),
    FILE_NOT_FOUND("F-02-005", "文件不存在"),

    // 存储空间相关 F-02-1XX
    STORAGE_SPACE_INSUFFICIENT("F-02-101", "存储空间不足"),

    // ================== 文件处理错误 F-03-XXX ==================
    FILE_PROCESS_ERROR("F-03-001", "文件处理异常"),
    FILE_COMPRESS_FAILED("F-03-002", "文件压缩失败"),
    FILE_DECOMPRESS_FAILED("F-03-003", "文件解压失败"),
    FILE_CONVERT_FAILED("F-03-004", "文件转换失败"),

    // 图片处理相关 F-03-1XX
    IMAGE_PROCESS_FAILED("F-03-101", "图片处理失败"),
    IMAGE_RESIZE_FAILED("F-03-102", "图片缩放失败"),
    IMAGE_CROP_FAILED("F-03-103", "图片裁剪失败"),
    IMAGE_WATERMARK_FAILED("F-03-104", "图片水印添加失败"),

    // 文档处理相关 F-03-2XX
    DOCUMENT_PROCESS_FAILED("F-03-201", "文档处理失败"),
    DOCUMENT_CONVERT_FAILED("F-03-202", "文档转换失败"),
    DOCUMENT_EXTRACT_FAILED("F-03-203", "文档内容提取失败"),

    // ================== 文件安全错误 F-04-XXX ==================
    FILE_SECURITY_ERROR("F-04-001", "文件安全异常"),
    FILE_VIRUS_DETECTED("F-04-002", "检测到病毒文件"),
    FILE_MALICIOUS_CONTENT("F-04-003", "文件包含恶意内容"),
    FILE_ENCRYPT_FAILED("F-04-004", "文件加密失败"),
    FILE_DECRYPT_FAILED("F-04-005", "文件解密失败"),

    // 权限控制相关 F-04-1XX
    FILE_PERMISSION_DENIED("F-04-101", "文件访问权限不足"),
    FILE_ACCESS_FORBIDDEN("F-04-102", "文件访问被禁止"),
    FILE_SHARE_FAILED("F-04-103", "文件分享失败"),
    FILE_SHARE_EXPIRED("F-04-104", "文件分享已过期");

    /**
     * 错误码
     */
    private final String code;

    /**
     * 错误描述
     */
    private final String message;

    FileErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 通过code获取枚举
     */
    public static FileErrorCode getByCode(String code) {
        for (FileErrorCode errorCode : FileErrorCode.values()) {
            if (errorCode.getCode().equals(code)) {
                return errorCode;
            }
        }
        return FILE_UN_KNOWN_ERROR;
    }
}

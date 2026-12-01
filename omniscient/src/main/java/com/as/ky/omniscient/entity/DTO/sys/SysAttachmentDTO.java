package com.as.ky.omniscient.entity.DTO.sys;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;
/**
 * @ClassName SysAttachmentDTO
 * @Description TODO 文件附件表 DTO
 * @Author ***shenjinwen***
 * @Date 2025/12/20
 * @Version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysAttachmentDTO extends BaseDTO {

    /**
     * 附件ID，主键（雪花算法）
     */
    private Long attachmentId;

    /**
     * 原始文件名
     */
    private String fileName;

    /**
     * 文件存储路径（上传到文件服务器时使用）
     */
    private String filePath;

    /**
     * 文件内容（存储在数据库中时使用）
     */
    private byte[] fileContent;

    /**
     * 存储类型：1-文件服务器，2-数据库
     */
    private String storageType;

    /**
     * 文件类型（MIME类型）
     */
    private String fileType;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 文件扩展名
     */
    private String fileExt;

    /**
     * 文件MD5哈希值
     */
    private String md5Hash;

    /**
     * 存储桶名称
     */
    private String bucketName;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 业务ID
     */
    private Long businessId;

    /**
     * 上传用户ID
     */
    private Long uploadUserId;

    /**
     * 上传时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime uploadTime;

    /**
     * 下载次数
     */
    private Integer downloadCount;

    /**
     * 状态：0-已删除，1-正常
     */
    private String status;
}

package com.campus.library.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 逾期罚金实体，对应表 fine_record。
 * 罚金金额由 FineStrategy 计算，不同规则可通过配置切换。
 */
@Data
@TableName("fine_record")
public class FineRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long borrowId;

    private Long userId;

    private Integer overdueDays;

    private BigDecimal amount;

    private String ruleCode;

    /** 0未缴纳 1已缴纳 */
    private String payStatus;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String userName;

    @TableField(exist = false)
    private String cardNo;

    @TableField(exist = false)
    private String bookTitle;

    @TableField(exist = false)
    private String borrowNo;
}

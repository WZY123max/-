package com.campus.library.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 借阅记录实体，对应表 borrow_record。
 * 状态取值：BORROWED 借出中、RETURNED 已归还、OVERDUE 已逾期。
 */
@Data
@TableName("borrow_record")
public class BorrowRecord {

    public static final String STATUS_BORROWED = "BORROWED";
    public static final String STATUS_RETURNED = "RETURNED";
    public static final String STATUS_OVERDUE = "OVERDUE";

    @TableId(type = IdType.AUTO)
    private Long id;

    private String borrowNo;

    private Long bookId;

    private Long userId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate borrowDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dueDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate returnDate;

    private Integer renewCount;

    private String status;

    private Long operatorId;

    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String bookTitle;

    @TableField(exist = false)
    private String bookIsbn;

    @TableField(exist = false)
    private String userName;

    @TableField(exist = false)
    private String cardNo;

    /** 距应还日期的剩余天数，负数表示已逾期，由服务层计算 */
    @TableField(exist = false)
    private Integer remainDays;
}

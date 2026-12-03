package com.campus.library.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 借书请求参数。
 */
@Data
public class BorrowDTO {

    @NotNull(message = "请选择读者")
    private Long userId;

    @NotNull(message = "请选择图书")
    private Long bookId;

    private String remark;
}

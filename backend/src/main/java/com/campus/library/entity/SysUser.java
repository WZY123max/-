package com.campus.library.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体，对应表 sys_user。管理员、图书管理员与读者统一存放，用 roleId 区分。
 */
@Data
@TableName("sys_user")
public class SysUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    /** BCrypt 加密后的密码，序列化时不返回前端 */
    @JsonIgnore
    private String password;

    private String realName;

    /** 0未知 1男 2女 */
    private String gender;

    private String phone;

    private String email;

    private Long roleId;

    private String cardNo;

    private Integer maxBorrow;

    /** 0正常 1停用 */
    private String status;

    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 角色名称，联表查询时填充，不参与持久化 */
    @TableField(exist = false)
    private String roleName;

    /** 当前在借册数，列表展示时填充 */
    @TableField(exist = false)
    private Long borrowingCount;
}

package com.campus.library.dto;

import lombok.Data;

/**
 * 登录成功后返回给前端的信息，token 由前端保存在 localStorage 并随请求头携带。
 */
@Data
public class LoginVO {

    private String token;

    private Long userId;

    private String username;

    private String realName;

    private String roleCode;

    private String roleName;

    private String cardNo;
}

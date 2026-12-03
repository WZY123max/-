package com.campus.library.security;

/**
 * 当前登录用户信息，由 JWT 解析后放入线程上下文，供业务层与日志使用。
 */
public class LoginUser {

    private Long id;
    private String username;
    private String realName;
    private Long roleId;
    private String roleCode;
    private String cardNo;

    public LoginUser() {
    }

    public LoginUser(Long id, String username, String realName, Long roleId, String roleCode, String cardNo) {
        this.id = id;
        this.username = username;
        this.realName = realName;
        this.roleId = roleId;
        this.roleCode = roleCode;
        this.cardNo = cardNo;
    }

    public boolean isReader() {
        return "READER".equals(roleCode);
    }

    public boolean isAdmin() {
        return "ADMIN".equals(roleCode);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(String roleCode) {
        this.roleCode = roleCode;
    }

    public String getCardNo() {
        return cardNo;
    }

    public void setCardNo(String cardNo) {
        this.cardNo = cardNo;
    }
}

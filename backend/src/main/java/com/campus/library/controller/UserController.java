package com.campus.library.controller;

import com.campus.library.common.OperationLog;
import com.campus.library.common.R;
import com.campus.library.entity.SysRole;
import com.campus.library.entity.SysUser;
import com.campus.library.service.UserService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户与权限接口：账号维护、角色分配、密码重置与状态切换。
 */
@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public R<List<SysUser>> list(@RequestParam(required = false) String keyword,
                                 @RequestParam(required = false) String roleCode,
                                 @RequestParam(required = false) String status) {
        return R.ok(userService.list(keyword, roleCode, status));
    }

    @GetMapping("/roles")
    public R<List<SysRole>> roles() {
        return R.ok(userService.listRoles());
    }

    @PostMapping("/users")
    @OperationLog(module = "用户与权限", value = "新增账号")
    public R<Void> save(@RequestBody SysUser user) {
        userService.save(user);
        return R.ok("新增成功，初始密码 123456", null);
    }

    @PutMapping("/users")
    @OperationLog(module = "用户与权限", value = "修改账号")
    public R<Void> update(@RequestBody SysUser user) {
        userService.update(user);
        return R.ok("修改成功", null);
    }

    @PutMapping("/users/{id}/password")
    @OperationLog(module = "用户与权限", value = "重置密码")
    public R<Void> resetPassword(@PathVariable Long id,
                                 @RequestParam(required = false) String password) {
        userService.resetPassword(id, password);
        return R.ok("密码已重置", null);
    }

    @PutMapping("/users/{id}/status")
    @OperationLog(module = "用户与权限", value = "启用/停用账号")
    public R<Void> toggleStatus(@PathVariable Long id) {
        userService.toggleStatus(id);
        return R.ok("状态已更新", null);
    }

    @DeleteMapping("/users/{id}")
    @OperationLog(module = "用户与权限", value = "删除账号")
    public R<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return R.ok("删除成功", null);
    }
}

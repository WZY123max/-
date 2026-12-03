package com.campus.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.library.common.BizException;
import com.campus.library.entity.BorrowRecord;
import com.campus.library.entity.SysRole;
import com.campus.library.entity.SysUser;
import com.campus.library.mapper.BorrowRecordMapper;
import com.campus.library.mapper.SysRoleMapper;
import com.campus.library.mapper.SysUserMapper;
import com.campus.library.security.UserContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户与权限服务：账号维护、角色分配与密码管理。
 */
@Service
public class UserService {

    private static final String DEFAULT_PASSWORD = "123456";

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final BorrowRecordMapper borrowRecordMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(SysUserMapper userMapper, SysRoleMapper roleMapper,
                       BorrowRecordMapper borrowRecordMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.borrowRecordMapper = borrowRecordMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public List<SysUser> list(String keyword, String roleCode, String status) {
        return userMapper.selectUserList(keyword, roleCode, status);
    }

    public List<SysRole> listRoles() {
        return roleMapper.selectList(new LambdaQueryWrapper<SysRole>().orderByAsc(SysRole::getId));
    }

    public void save(SysUser user) {
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            throw new BizException("用户名不能为空");
        }
        long sameName = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, user.getUsername().trim()));
        if (sameName > 0) {
            throw new BizException("用户名已存在");
        }
        checkCardNo(user.getCardNo(), null);
        if (user.getRoleId() == null) {
            throw new BizException("请选择角色");
        }
        user.setUsername(user.getUsername().trim());
        user.setPassword(passwordEncoder.encode(
                user.getPassword() == null || user.getPassword().isBlank()
                        ? DEFAULT_PASSWORD : user.getPassword()));
        user.setStatus(user.getStatus() == null ? "0" : user.getStatus());
        user.setMaxBorrow(user.getMaxBorrow() == null ? 5 : user.getMaxBorrow());
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insert(user);
    }

    public void update(SysUser user) {
        SysUser exist = userMapper.selectById(user.getId());
        if (exist == null) {
            throw new BizException("用户不存在");
        }
        checkCardNo(user.getCardNo(), user.getId());
        // 密码单独通过重置接口维护，这里不允许直接覆盖
        user.setPassword(null);
        user.setUsername(null);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }

    public void resetPassword(Long id, String newPassword) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        String pwd = (newPassword == null || newPassword.isBlank()) ? DEFAULT_PASSWORD : newPassword;
        SysUser update = new SysUser();
        update.setId(id);
        update.setPassword(passwordEncoder.encode(pwd));
        update.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(update);
    }

    public void toggleStatus(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if (id.equals(UserContext.currentUserId())) {
            throw new BizException("不能停用当前登录账号");
        }
        SysUser update = new SysUser();
        update.setId(id);
        update.setStatus("1".equals(user.getStatus()) ? "0" : "1");
        update.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(update);
    }

    public void delete(Long id) {
        if (id.equals(UserContext.currentUserId())) {
            throw new BizException("不能删除当前登录账号");
        }
        long borrowing = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getUserId, id)
                .in(BorrowRecord::getStatus, BorrowRecord.STATUS_BORROWED, BorrowRecord.STATUS_OVERDUE));
        if (borrowing > 0) {
            throw new BizException("该读者仍有未归还的图书，不能删除");
        }
        userMapper.deleteById(id);
    }

    private void checkCardNo(String cardNo, Long excludeId) {
        if (cardNo == null || cardNo.isBlank()) {
            return;
        }
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getCardNo, cardNo);
        if (excludeId != null) {
            wrapper.ne(SysUser::getId, excludeId);
        }
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BizException("借阅证号已存在");
        }
    }
}

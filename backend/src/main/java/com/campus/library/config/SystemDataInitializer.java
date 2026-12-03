package com.campus.library.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.library.entity.SysRole;
import com.campus.library.entity.SysUser;
import com.campus.library.mapper.SysRoleMapper;
import com.campus.library.mapper.SysUserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 系统数据初始化器。
 * 首次启动时补齐三个角色与演示账号，密码统一使用 BCrypt 加密，
 * 避免把明文密码或固定散列值直接写进 SQL 脚本。
 */
@Component
public class SystemDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SystemDataInitializer.class);
    private static final String DEFAULT_PASSWORD = "123456";

    private final SysRoleMapper roleMapper;
    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public SystemDataInitializer(SysRoleMapper roleMapper, SysUserMapper userMapper,
                                 PasswordEncoder passwordEncoder) {
        this.roleMapper = roleMapper;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        SysRole adminRole = ensureRole("ADMIN", "系统管理员", "拥有全部功能权限");
        ensureRole("LIBRARIAN", "图书管理员", "负责图书、借阅与逾期处理");
        SysRole readerRole = ensureRole("READER", "读者", "查询图书与个人借阅记录");

        if (countByUsername("admin") == 0) {
            SysUser admin = new SysUser();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
            admin.setRealName("系统管理员");
            admin.setGender("1");
            admin.setPhone("13800000000");
            admin.setEmail("admin@campus.edu.cn");
            admin.setRoleId(adminRole.getId());
            admin.setMaxBorrow(10);
            admin.setStatus("0");
            admin.setRemark("系统内置账号");
            admin.setCreateTime(LocalDateTime.now());
            admin.setUpdateTime(LocalDateTime.now());
            userMapper.insert(admin);
            log.info("已初始化管理员账号 admin / {}", DEFAULT_PASSWORD);
        }

        createReaderIfAbsent("reader01", "张小明", "R20260001", readerRole.getId());
        createReaderIfAbsent("reader02", "李静", "R20260002", readerRole.getId());
        createReaderIfAbsent("reader03", "王强", "R20260003", readerRole.getId());
    }

    private SysRole ensureRole(String code, String name, String remark) {
        SysRole role = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, code));
        if (role != null) {
            return role;
        }
        role = new SysRole();
        role.setRoleCode(code);
        role.setRoleName(name);
        role.setRemark(remark);
        role.setCreateTime(LocalDateTime.now());
        roleMapper.insert(role);
        return role;
    }

    private long countByUsername(String username) {
        return userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
    }

    private void createReaderIfAbsent(String username, String realName, String cardNo, Long roleId) {
        if (countByUsername(username) > 0) {
            return;
        }
        SysUser reader = new SysUser();
        reader.setUsername(username);
        reader.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
        reader.setRealName(realName);
        reader.setGender("0");
        reader.setPhone("13900000000");
        reader.setRoleId(roleId);
        reader.setCardNo(cardNo);
        reader.setMaxBorrow(5);
        reader.setStatus("0");
        reader.setRemark("演示读者");
        reader.setCreateTime(LocalDateTime.now());
        reader.setUpdateTime(LocalDateTime.now());
        userMapper.insert(reader);
        log.info("已初始化演示读者 {} / {}", username, DEFAULT_PASSWORD);
    }
}

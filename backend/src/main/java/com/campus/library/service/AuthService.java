package com.campus.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.library.common.BizException;
import com.campus.library.dto.LoginDTO;
import com.campus.library.dto.LoginVO;
import com.campus.library.entity.SysRole;
import com.campus.library.entity.SysUser;
import com.campus.library.mapper.SysRoleMapper;
import com.campus.library.mapper.SysUserMapper;
import com.campus.library.security.JwtUtil;
import com.campus.library.security.LoginUser;
import com.campus.library.security.UserContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 认证服务：校验账号密码并签发 JWT。
 */
@Service
public class AuthService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(SysUserMapper userMapper, SysRoleMapper roleMapper,
                       PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public LoginVO login(LoginDTO dto) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername().trim()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException(401, "用户名或密码错误");
        }
        if ("1".equals(user.getStatus())) {
            throw new BizException(401, "该账号已停用，请联系管理员");
        }
        SysRole role = roleMapper.selectById(user.getRoleId());
        String roleCode = role == null ? "READER" : role.getRoleCode();

        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getRealName(),
                user.getRoleId(), roleCode, user.getCardNo());

        LoginVO vo = new LoginVO();
        vo.setToken(jwtUtil.generate(loginUser));
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRoleCode(roleCode);
        vo.setRoleName(role == null ? "" : role.getRoleName());
        vo.setCardNo(user.getCardNo());
        return vo;
    }

    public LoginVO currentUser() {
        LoginUser loginUser = UserContext.require();
        SysUser user = userMapper.selectById(loginUser.getId());
        if (user == null) {
            throw new BizException(401, "账号不存在");
        }
        SysRole role = roleMapper.selectById(user.getRoleId());
        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRoleCode(role == null ? "" : role.getRoleCode());
        vo.setRoleName(role == null ? "" : role.getRoleName());
        vo.setCardNo(user.getCardNo());
        return vo;
    }
}

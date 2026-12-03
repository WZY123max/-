package com.campus.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.library.entity.SysUser;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 读者列表（含角色名称与当前在借册数），用于读者管理页面。
     */
    @Select("""
            <script>
            select u.id, u.username, u.real_name, u.gender, u.phone, u.email, u.role_id,
                   u.card_no, u.max_borrow, u.status, u.remark, u.create_time, u.update_time,
                   r.role_name,
                   (select count(*) from borrow_record br
                     where br.user_id = u.id and br.status in ('BORROWED', 'OVERDUE')) as borrowing_count
            from sys_user u
                     left join sys_role r on r.id = u.role_id
            <where>
                <if test="keyword != null and keyword != ''">
                    and (u.username like concat('%', #{keyword}, '%')
                         or u.real_name like concat('%', #{keyword}, '%')
                         or u.card_no like concat('%', #{keyword}, '%'))
                </if>
                <if test="roleCode != null and roleCode != ''">
                    and r.role_code = #{roleCode}
                </if>
                <if test="status != null and status != ''">
                    and u.status = #{status}
                </if>
            </where>
            order by u.id asc
            </script>
            """)
    List<SysUser> selectUserList(@org.apache.ibatis.annotations.Param("keyword") String keyword,
                                 @org.apache.ibatis.annotations.Param("roleCode") String roleCode,
                                 @org.apache.ibatis.annotations.Param("status") String status);
}

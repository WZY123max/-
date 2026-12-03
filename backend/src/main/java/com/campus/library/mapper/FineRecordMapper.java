package com.campus.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.library.entity.FineRecord;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface FineRecordMapper extends BaseMapper<FineRecord> {

    /**
     * 罚金记录分页查询：联表读者、借阅记录与图书。
     */
    @Select("""
            <script>
            select f.id, f.borrow_id, f.user_id, f.overdue_days, f.amount, f.rule_code,
                   f.pay_status, f.pay_time, f.create_time,
                   u.real_name as user_name, u.card_no,
                   b.title as book_title, r.borrow_no
            from fine_record f
                     join sys_user u on u.id = f.user_id
                     join borrow_record r on r.id = f.borrow_id
                     join book b on b.id = r.book_id
            <where>
                <if test="payStatus != null and payStatus != ''">
                    and f.pay_status = #{payStatus}
                </if>
                <if test="keyword != null and keyword != ''">
                    and (u.real_name like concat('%', #{keyword}, '%')
                         or u.card_no like concat('%', #{keyword}, '%')
                         or b.title like concat('%', #{keyword}, '%'))
                </if>
            </where>
            order by f.create_time desc
            </script>
            """)
    IPage<FineRecord> selectPageVo(IPage<FineRecord> page,
                                   @Param("payStatus") String payStatus,
                                   @Param("keyword") String keyword);
}

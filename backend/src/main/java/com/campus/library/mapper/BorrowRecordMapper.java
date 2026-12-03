package com.campus.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.campus.library.entity.BorrowRecord;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {

    /**
     * 借阅记录分页查询：联表图书与用户，支持按状态、读者、关键字与是否逾期过滤。
     */
    @Select("""
            <script>
            select r.id, r.borrow_no, r.book_id, r.user_id, r.borrow_date, r.due_date,
                   r.return_date, r.renew_count, r.status, r.operator_id, r.remark, r.create_time,
                   b.title as book_title, b.isbn as book_isbn,
                   u.real_name as user_name, u.card_no
            from borrow_record r
                     join book b on b.id = r.book_id
                     join sys_user u on u.id = r.user_id
            <where>
                <if test="status != null and status != ''">
                    and r.status = #{status}
                </if>
                <if test="userId != null">
                    and r.user_id = #{userId}
                </if>
                <if test="keyword != null and keyword != ''">
                    and (b.title like concat('%', #{keyword}, '%')
                         or u.real_name like concat('%', #{keyword}, '%')
                         or u.card_no like concat('%', #{keyword}, '%')
                         or r.borrow_no like concat('%', #{keyword}, '%'))
                </if>
                <if test="overdueOnly != null and overdueOnly">
                    and r.status in ('BORROWED', 'OVERDUE') and r.due_date &lt; current_date
                </if>
            </where>
            order by r.create_time desc
            </script>
            """)
    IPage<BorrowRecord> selectPageVo(IPage<BorrowRecord> page,
                                     @Param("status") String status,
                                     @Param("userId") Long userId,
                                     @Param("keyword") String keyword,
                                     @Param("overdueOnly") Boolean overdueOnly);

    /**
     * 统计某读者当前在借（含逾期）册数，用于借阅上限校验。
     */
    @Select("""
            select count(*) from borrow_record
            where user_id = #{userId} and status in ('BORROWED', 'OVERDUE')
            """)
    long countBorrowingByUser(@Param("userId") Long userId);
}

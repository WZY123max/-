package com.campus.library.mapper;

import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 统计查询，直接返回 Map 结构（name/value），便于前端图表与排行展示。
 */
public interface StatMapper {

    @Select("""
            select b.title as name, count(*) as value
            from borrow_record r
                     join book b on b.id = r.book_id
            group by b.title
            order by value desc, b.title
            limit 10
            """)
    List<Map<String, Object>> borrowRank();

    @Select("""
            select c.category_name as name, count(*) as value
            from borrow_record r
                     join book b on b.id = r.book_id
                     join book_category c on c.id = b.category_id
            group by c.category_name
            order by value desc, c.category_name
            """)
    List<Map<String, Object>> categoryFlow();

    @Select("""
            select count(*) from borrow_record
            where status in ('BORROWED', 'OVERDUE') and due_date < current_date
            """)
    long countOverdue();

    @Select("""
            select count(*) from borrow_record where status in ('BORROWED', 'OVERDUE')
            """)
    long countBorrowing();

    @Select("""
            select count(*) from borrow_record where borrow_date = current_date
            """)
    long countTodayBorrow();

    @Select("""
            select coalesce(sum(total_copies), 0) from book
            """)
    long countTotalCopies();

    @Select("""
            select count(*) from sys_user u
                     join sys_role r on r.id = u.role_id
            where r.role_code = 'READER'
            """)
    long countReaders();
}

-- =============================================================
-- 校园图书借阅管理系统 建表脚本（PostgreSQL）
-- 说明：以 ServBay 自带的 PostgreSQL 为运行环境，库名 campus_library
-- 执行方式：psql -U postgres -d campus_library -f 01_schema.sql
-- =============================================================

DROP TABLE IF EXISTS fine_record CASCADE;
DROP TABLE IF EXISTS borrow_record CASCADE;
DROP TABLE IF EXISTS book CASCADE;
DROP TABLE IF EXISTS book_category CASCADE;
DROP TABLE IF EXISTS sys_log CASCADE;
DROP TABLE IF EXISTS sys_dict CASCADE;
DROP TABLE IF EXISTS sys_user CASCADE;
DROP TABLE IF EXISTS sys_role CASCADE;

-- 1. 角色表
CREATE TABLE sys_role (
    id          BIGSERIAL PRIMARY KEY,
    role_code   VARCHAR(32)  NOT NULL UNIQUE,
    role_name   VARCHAR(64)  NOT NULL,
    remark      VARCHAR(255),
    create_time TIMESTAMP    NOT NULL DEFAULT NOW()
);
COMMENT ON TABLE sys_role IS '角色表';
COMMENT ON COLUMN sys_role.role_code IS '角色编码：ADMIN/LIBRARIAN/READER';

-- 2. 用户表（管理员、图书管理员与读者统一存放，用 role_id 区分）
CREATE TABLE sys_user (
    id          BIGSERIAL PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,
    real_name   VARCHAR(50)  NOT NULL,
    gender      CHAR(1)      NOT NULL DEFAULT '0',
    phone       VARCHAR(20),
    email       VARCHAR(100),
    role_id     BIGINT       NOT NULL REFERENCES sys_role (id),
    card_no     VARCHAR(30)  UNIQUE,
    max_borrow  INT          NOT NULL DEFAULT 5,
    status      CHAR(1)      NOT NULL DEFAULT '0',
    remark      VARCHAR(255),
    create_time TIMESTAMP    NOT NULL DEFAULT NOW(),
    update_time TIMESTAMP    NOT NULL DEFAULT NOW()
);
COMMENT ON TABLE sys_user IS '用户表';
COMMENT ON COLUMN sys_user.password IS 'BCrypt 加密后的密码';
COMMENT ON COLUMN sys_user.gender IS '0未知 1男 2女';
COMMENT ON COLUMN sys_user.card_no IS '借阅证号，读者必填，全局唯一';
COMMENT ON COLUMN sys_user.max_borrow IS '允许同时借阅的册数上限';
COMMENT ON COLUMN sys_user.status IS '0正常 1停用';

-- 3. 数据字典表
CREATE TABLE sys_dict (
    id          BIGSERIAL PRIMARY KEY,
    dict_type   VARCHAR(50) NOT NULL,
    dict_label  VARCHAR(64) NOT NULL,
    dict_value  VARCHAR(64) NOT NULL,
    sort_no     INT         NOT NULL DEFAULT 0,
    status      CHAR(1)     NOT NULL DEFAULT '0',
    remark      VARCHAR(255),
    CONSTRAINT uk_dict_type_value UNIQUE (dict_type, dict_value)
);
COMMENT ON TABLE sys_dict IS '数据字典表，用于借阅规则等参数配置';
COMMENT ON COLUMN sys_dict.dict_type IS '字典类型：borrow_rule/fine_rule/book_status';

-- 4. 操作日志表
CREATE TABLE sys_log (
    id          BIGSERIAL PRIMARY KEY,
    username    VARCHAR(50),
    module      VARCHAR(64),
    operation   VARCHAR(128),
    method      VARCHAR(255),
    params      TEXT,
    ip          VARCHAR(64),
    cost_ms     INT,
    result      CHAR(1) NOT NULL DEFAULT '0',
    create_time TIMESTAMP NOT NULL DEFAULT NOW()
);
COMMENT ON TABLE sys_log IS '操作日志表';
COMMENT ON COLUMN sys_log.result IS '0成功 1失败';

-- 5. 图书分类表
CREATE TABLE book_category (
    id            BIGSERIAL PRIMARY KEY,
    category_name VARCHAR(64) NOT NULL UNIQUE,
    category_code VARCHAR(32) UNIQUE,
    sort_no       INT         NOT NULL DEFAULT 0,
    status        CHAR(1)     NOT NULL DEFAULT '0',
    create_time   TIMESTAMP   NOT NULL DEFAULT NOW()
);
COMMENT ON TABLE book_category IS '图书分类表';

-- 6. 图书表
CREATE TABLE book (
    id               BIGSERIAL PRIMARY KEY,
    isbn             VARCHAR(20)  NOT NULL UNIQUE,
    title            VARCHAR(200) NOT NULL,
    author           VARCHAR(100),
    publisher        VARCHAR(100),
    publish_date     DATE,
    category_id      BIGINT REFERENCES book_category (id),
    price            NUMERIC(10, 2) DEFAULT 0,
    location         VARCHAR(64),
    total_copies     INT          NOT NULL DEFAULT 0,
    available_copies INT          NOT NULL DEFAULT 0,
    summary          TEXT,
    status           CHAR(1)      NOT NULL DEFAULT '0',
    create_time      TIMESTAMP    NOT NULL DEFAULT NOW(),
    update_time      TIMESTAMP    NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_book_copies CHECK (available_copies >= 0 AND available_copies <= total_copies)
);
COMMENT ON TABLE book IS '图书表';
COMMENT ON COLUMN book.location IS '馆藏位置，如 A区3排2层';
COMMENT ON COLUMN book.total_copies IS '馆藏总册数';
COMMENT ON COLUMN book.available_copies IS '当前可借册数';
COMMENT ON COLUMN book.status IS '0在架 1下架';

-- 7. 借阅记录表
CREATE TABLE borrow_record (
    id           BIGSERIAL PRIMARY KEY,
    borrow_no    VARCHAR(32) NOT NULL UNIQUE,
    book_id      BIGINT      NOT NULL REFERENCES book (id),
    user_id      BIGINT      NOT NULL REFERENCES sys_user (id),
    borrow_date  DATE        NOT NULL DEFAULT CURRENT_DATE,
    due_date     DATE        NOT NULL,
    return_date  DATE,
    renew_count  INT         NOT NULL DEFAULT 0,
    status       VARCHAR(16) NOT NULL DEFAULT 'BORROWED',
    operator_id  BIGINT,
    remark       VARCHAR(255),
    create_time  TIMESTAMP   NOT NULL DEFAULT NOW()
);
COMMENT ON TABLE borrow_record IS '借阅记录表';
COMMENT ON COLUMN borrow_record.status IS 'BORROWED借出中 RETURNED已归还 OVERDUE已逾期';

-- 8. 罚金记录表
CREATE TABLE fine_record (
    id           BIGSERIAL PRIMARY KEY,
    borrow_id    BIGINT      NOT NULL REFERENCES borrow_record (id),
    user_id      BIGINT      NOT NULL REFERENCES sys_user (id),
    overdue_days INT         NOT NULL DEFAULT 0,
    amount       NUMERIC(10, 2) NOT NULL DEFAULT 0,
    rule_code    VARCHAR(32),
    pay_status   CHAR(1)     NOT NULL DEFAULT '0',
    pay_time     TIMESTAMP,
    create_time  TIMESTAMP   NOT NULL DEFAULT NOW()
);
COMMENT ON TABLE fine_record IS '逾期罚金记录表';
COMMENT ON COLUMN fine_record.rule_code IS '计费规则编码：DAILY 按天累加 / CAPPED 封顶';
COMMENT ON COLUMN fine_record.pay_status IS '0未缴纳 1已缴纳';

-- 索引
CREATE INDEX idx_book_title ON book (title);
CREATE INDEX idx_book_category ON book (category_id);
CREATE INDEX idx_borrow_user ON borrow_record (user_id);
CREATE INDEX idx_borrow_book ON borrow_record (book_id);
CREATE INDEX idx_borrow_status ON borrow_record (status);
CREATE INDEX idx_borrow_due ON borrow_record (due_date);
CREATE INDEX idx_fine_user ON fine_record (user_id);
CREATE INDEX idx_log_create_time ON sys_log (create_time);

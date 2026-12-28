-- 纳税人基本信息表（列名与实体类 Taxpayer 及 Application 查询保持一致）
CREATE TABLE sys_taxpayer (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    taxpayer_code VARCHAR(50)  NOT NULL COMMENT '纳税人识别号(统一社会信用代码)',
    taxpayer_name VARCHAR(100) NOT NULL COMMENT '企业名称',
    legal_person  VARCHAR(50)  DEFAULT NULL COMMENT '法定代表人',
    phone         VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    status        TINYINT      DEFAULT 1 COMMENT '状态(1正常 0停用)',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted       TINYINT      DEFAULT 0 COMMENT '逻辑删除(0未删除/1已删除)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_taxpayer_code (taxpayer_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '纳税人基本信息表';

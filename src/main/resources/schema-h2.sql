CREATE TABLE IF NOT EXISTS sys_role (
    role_id     INT PRIMARY KEY AUTO_INCREMENT,
    role_code   VARCHAR(32) NOT NULL UNIQUE,
    role_name   VARCHAR(64) NOT NULL
);

CREATE TABLE IF NOT EXISTS sys_dept (
    dept_id     INT PRIMARY KEY AUTO_INCREMENT,
    dept_name   VARCHAR(128) NOT NULL,
    parent_id   INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS sys_user (
    user_id     BIGINT PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(64) NOT NULL UNIQUE,
    password    VARCHAR(128) NOT NULL,
    role_id     INT NOT NULL,
    real_name   VARCHAR(64) NOT NULL,
    dept_id     INT,
    phone       VARCHAR(20),
    email       VARCHAR(128),
    status      TINYINT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS student_profile (
    profile_id      BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL UNIQUE,
    student_no      VARCHAR(32) NOT NULL UNIQUE,
    college         VARCHAR(128),
    major           VARCHAR(128),
    class_name      VARCHAR(64),
    bank_card       VARCHAR(32),
    poverty_level   VARCHAR(32),
    is_registered   TINYINT DEFAULT 0,
    gpa             DECIMAL(3,2),
    counselor_id    BIGINT,
    id_card         VARCHAR(32),
    home_address    VARCHAR(256),
    family_income   DECIMAL(12,2),
    create_time     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS subsidy_batch (
    batch_id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    batch_name          VARCHAR(128) NOT NULL,
    start_time          TIMESTAMP NOT NULL,
    end_time            TIMESTAMP NOT NULL,
    counselor_deadline  TIMESTAMP,
    total_budget        DECIMAL(12,2) DEFAULT 0,
    status              VARCHAR(32) DEFAULT 'DRAFT',
    create_by           BIGINT,
    create_time         TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS hanyi_application (
    app_id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id      BIGINT NOT NULL,
    batch_id        BIGINT NOT NULL,
    reason          CLOB,
    item_type       VARCHAR(32),
    cloth_style     VARCHAR(16),
    cloth_size      VARCHAR(16),
    cloth_color     VARCHAR(32),
    audit_status    VARCHAR(32) DEFAULT 'DRAFT',
    current_node    VARCHAR(64),
    reject_reason   VARCHAR(512),
    is_draft        TINYINT DEFAULT 1,
    receive_status  TINYINT DEFAULT 0,
    feedback        CLOB,
    create_time     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (student_id, batch_id)
);

CREATE TABLE IF NOT EXISTS audit_log (
    log_id      BIGINT PRIMARY KEY AUTO_INCREMENT,
    app_id      BIGINT NOT NULL,
    auditor_id  BIGINT NOT NULL,
    action      VARCHAR(32) NOT NULL,
    opinion     VARCHAR(512),
    from_status VARCHAR(32),
    to_status   VARCHAR(32),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sys_announcement (
    ann_id       BIGINT PRIMARY KEY AUTO_INCREMENT,
    title        VARCHAR(256) NOT NULL,
    content      CLOB NOT NULL,
    ann_type     VARCHAR(32) DEFAULT 'NOTICE',
    publish_by   BIGINT,
    publish_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status       TINYINT DEFAULT 1
);

CREATE TABLE IF NOT EXISTS poverty_supplement (
    supp_id     BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id  BIGINT NOT NULL,
    reason      CLOB NOT NULL,
    proof_desc  VARCHAR(512),
    status      VARCHAR(32) DEFAULT 'PENDING',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

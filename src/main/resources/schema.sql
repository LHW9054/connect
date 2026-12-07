-- Connect テーブル定義（起動時に毎回実行、既存なら何もしない）

CREATE TABLE IF NOT EXISTS member (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  login_id      VARCHAR(50)  NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  name          VARCHAR(50)  NOT NULL,
  name_kana     VARCHAR(50),
  dept          VARCHAR(20)  NOT NULL,          -- MANAGER / SALES / GE
  position      VARCHAR(50),
  email         VARCHAR(100),
  phone         VARCHAR(30),
  role          VARCHAR(20)  NOT NULL DEFAULT 'USER',     -- ADMIN / USER
  status        VARCHAR(20)  NOT NULL DEFAULT 'PENDING',  -- PENDING / ACTIVE / REJECTED
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  approved_at   DATETIME
) DEFAULT CHARSET=utf8mb4;

-- 営業訪問スケジュール（営業 + 同行GE）
CREATE TABLE IF NOT EXISTS visit (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  title       VARCHAR(200) NOT NULL,
  client      VARCHAR(200) NOT NULL,
  location    VARCHAR(200),
  start_at    DATETIME     NOT NULL,
  end_at      DATETIME     NOT NULL,
  sales_id    BIGINT       NOT NULL,
  ge_id       BIGINT,
  purpose     VARCHAR(30)  NOT NULL DEFAULT 'MEETING',  -- MEETING / DEMO / SUPPORT / INSTALL / OTHER
  status      VARCHAR(20)  NOT NULL DEFAULT 'PLANNED',  -- PLANNED / DONE / CANCELLED
  memo        TEXT,
  created_by  BIGINT       NOT NULL,
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_visit_start (start_at)
) DEFAULT CHARSET=utf8mb4;

-- 勤怠記録（1日1行）
CREATE TABLE IF NOT EXISTS attendance (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  member_id  BIGINT      NOT NULL,
  work_date  DATE        NOT NULL,
  clock_in   DATETIME,
  clock_out  DATETIME,
  work_type  VARCHAR(20) NOT NULL DEFAULT 'OFFICE',  -- OFFICE / VISIT / REMOTE
  note       VARCHAR(300),
  UNIQUE KEY uk_att (member_id, work_date)
) DEFAULT CHARSET=utf8mb4;

-- 学習記録
CREATE TABLE IF NOT EXISTS study_log (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  member_id  BIGINT       NOT NULL,
  study_date DATE         NOT NULL,
  category   VARCHAR(30)  NOT NULL,   -- PRODUCT / TECH / LANGUAGE / SALES / CERT / OTHER
  title      VARCHAR(200) NOT NULL,
  minutes    INT          NOT NULL DEFAULT 0,
  content    TEXT,
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_study_date (study_date)
) DEFAULT CHARSET=utf8mb4;

-- 掲示板（意見交換）
CREATE TABLE IF NOT EXISTS post (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  member_id  BIGINT       NOT NULL,
  category   VARCHAR(20)  NOT NULL,   -- NOTICE / IDEA / QUESTION / FREE
  title      VARCHAR(200) NOT NULL,
  content    TEXT         NOT NULL,
  views      INT          NOT NULL DEFAULT 0,
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_post_created (created_at)
) DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS post_comment (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  post_id    BIGINT   NOT NULL,
  member_id  BIGINT   NOT NULL,
  content    TEXT     NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_comment_post (post_id)
) DEFAULT CHARSET=utf8mb4;

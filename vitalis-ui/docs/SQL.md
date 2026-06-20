# 健康管家 — 数据库表结构（DDL）

> 本文档给出「健康管家」后端建表 SQL，与 [API.md](./API.md) 配套使用。
> 数据库示例采用 MySQL 8.0+，语法可平移到 PostgreSQL（去除 `ENGINE=InnoDB DEFAULT CHARSET=utf8mb4`、
> `AUTO_INCREMENT` 等差异即可）。

---

## 0. 总体说明

- 所有业务表都包含 `user_id` 字段做租户隔离。
- 主键统一使用 `id` 字符串（`VARCHAR(64)`），格式 `{prefix}-{timestamp}-{rand6}`，与前端 `newId()` 一致。
- 软删除：本系统直接物理删除（不做 soft delete），因为用户操作都期望"立即消失"。
- 时间：
    - `created_at DATETIME`（精确到秒，UTC）
    - `updated_at DATETIME`（带 ON UPDATE CURRENT_TIMESTAMP）
    - 业务日期（`date`）使用 `DATE` 类型
    - 业务时间（`time`、`taken_at`）使用 `TIME` 类型
- 字符集：`utf8mb4` / `utf8mb4_unicode_ci`（兼容 emoji 头像）。

---

## 1. 用户表 `users`

```sql
CREATE TABLE `users` (
  `id`            VARCHAR(64)  NOT NULL                COMMENT '用户ID',
  `nickname`      VARCHAR(32)  NOT NULL                COMMENT '昵称',
  `password_hash` VARCHAR(128) NOT NULL                COMMENT 'SHA-256 hex of password',
  `avatar`        MEDIUMTEXT            DEFAULT NULL   COMMENT 'base64 或 URL',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_users_nickname` (`nickname`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';
```

> 注：本系统账户体系为「本地单用户」模型的延伸；如需多端同步，可直接扩展此表加 `email` / `phone` / 第三方登录字段。

---

## 2. 病种表 `diseases`

```sql
CREATE TABLE `diseases` (
  `id`          VARCHAR(64)  NOT NULL                COMMENT '病种ID',
  `user_id`     VARCHAR(64)  NOT NULL                COMMENT '所属用户',
  `name`        VARCHAR(64)  NOT NULL                COMMENT '病种名称',
  `description` VARCHAR(500)          DEFAULT NULL   COMMENT '描述',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_diseases_user` (`user_id`),
  CONSTRAINT `fk_diseases_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='病种';
```

---

## 3. 药物表 `medications`

```sql
CREATE TABLE `medications` (
  `id`                  VARCHAR(64)  NOT NULL                COMMENT '药物ID',
  `user_id`             VARCHAR(64)  NOT NULL,
  `disease_id`          VARCHAR(64)  NOT NULL                COMMENT '所属病种',
  `name`                VARCHAR(64)  NOT NULL                COMMENT '名称',
  `dosage`              VARCHAR(32)  NOT NULL DEFAULT ''     COMMENT '剂量描述',
  `frequency`           VARCHAR(32)  NOT NULL DEFAULT ''     COMMENT '频次描述',
  `reminder_time`       TIME                  DEFAULT NULL   COMMENT '提醒时间 HH:mm:ss',
  `stock`               INT          NOT NULL DEFAULT 0      COMMENT '当前库存',
  `stock_warning_level` INT          NOT NULL DEFAULT 0      COMMENT '低库存阈值',
  `is_active`           TINYINT(1)   NOT NULL DEFAULT 1      COMMENT '是否正在服用',
  `created_at`          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_meds_user` (`user_id`),
  KEY `idx_meds_disease` (`disease_id`),
  CONSTRAINT `fk_meds_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_meds_disease` FOREIGN KEY (`disease_id`) REFERENCES `diseases` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='药物';
```

---

## 4. 用药打卡表 `medication_logs`

```sql
CREATE TABLE `medication_logs` (
  `id`             VARCHAR(64) NOT NULL                COMMENT '日志ID',
  `user_id`        VARCHAR(64) NOT NULL,
  `medication_id`  VARCHAR(64) NOT NULL                COMMENT '对应药物',
  `log_date`       DATE        NOT NULL                COMMENT '打卡日期',
  `taken`          TINYINT(1)  NOT NULL DEFAULT 0      COMMENT '是否已服',
  `taken_at`       TIME                 DEFAULT NULL   COMMENT '打卡时间 HH:mm:ss',
  `note`           VARCHAR(500)         DEFAULT NULL   COMMENT '备注',
  `created_at`     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_log_med_date` (`medication_id`, `log_date`) COMMENT '每天/每药唯一',
  KEY `idx_logs_user` (`user_id`),
  KEY `idx_logs_date` (`log_date`),
  CONSTRAINT `fk_logs_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_logs_med`  FOREIGN KEY (`medication_id`) REFERENCES `medications` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='每日打卡';
```

---

## 5. 检测指标表 `health_indicators`

```sql
CREATE TABLE `health_indicators` (
  `id`           VARCHAR(64)  NOT NULL                COMMENT '指标ID',
  `user_id`      VARCHAR(64)  NOT NULL,
  `disease_id`   VARCHAR(64)  NOT NULL                COMMENT '所属病种',
  `name`         VARCHAR(64)  NOT NULL                COMMENT '指标名',
  `unit`         VARCHAR(16)  NOT NULL DEFAULT ''     COMMENT '单位',
  `normal_min`   DECIMAL(12,4)         DEFAULT NULL   COMMENT '正常下限',
  `normal_max`   DECIMAL(12,4)         DEFAULT NULL   COMMENT '正常上限',
  `description`  VARCHAR(500)          DEFAULT NULL,
  `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_inds_user` (`user_id`),
  KEY `idx_inds_disease` (`disease_id`),
  CONSTRAINT `fk_inds_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_inds_disease` FOREIGN KEY (`disease_id`) REFERENCES `diseases` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='检测指标';
```

---

## 6. 检测记录表 `health_records`

```sql
CREATE TABLE `health_records` (
  `id`           VARCHAR(64)  NOT NULL                COMMENT '记录ID',
  `user_id`      VARCHAR(64)  NOT NULL,
  `indicator_id` VARCHAR(64)  NOT NULL                COMMENT '对应指标',
  `record_date`  DATE         NOT NULL                COMMENT '记录日期',
  `value`        DECIMAL(14,4) NOT NULL               COMMENT '数值',
  `note`         VARCHAR(500)          DEFAULT NULL,
  `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_recs_user` (`user_id`),
  KEY `idx_recs_indicator` (`indicator_id`),
  KEY `idx_recs_date` (`record_date`),
  CONSTRAINT `fk_recs_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_recs_indicator` FOREIGN KEY (`indicator_id`) REFERENCES `health_indicators` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='检测数值记录';
```

---

## 7. 复诊日程表 `appointments`

```sql
CREATE TABLE `appointments` (
  `id`         VARCHAR(64)  NOT NULL                COMMENT '日程ID',
  `user_id`    VARCHAR(64)  NOT NULL,
  `disease_id` VARCHAR(64)  NOT NULL                COMMENT '关联病种',
  `appt_date`  DATE         NOT NULL                COMMENT '复诊日期',
  `appt_time`  TIME                  DEFAULT NULL   COMMENT '复诊时间 HH:mm:ss',
  `hospital`   VARCHAR(64)           DEFAULT NULL,
  `doctor`     VARCHAR(32)           DEFAULT NULL,
  `purpose`    VARCHAR(200) NOT NULL DEFAULT ''     COMMENT '复诊目的',
  `completed`  TINYINT(1)   NOT NULL DEFAULT 0      COMMENT '是否已完成',
  `note`       VARCHAR(500)          DEFAULT NULL,
  `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_appts_user` (`user_id`),
  KEY `idx_appts_disease` (`disease_id`),
  KEY `idx_appts_date` (`appt_date`),
  CONSTRAINT `fk_appts_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_appts_disease` FOREIGN KEY (`disease_id`) REFERENCES `diseases` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='复诊日程';
```

---

## 8. 推送设备表 `push_devices`（可选）

> 仅当后续要切换为服务端推送时使用。结构如下：

```sql
CREATE TABLE `push_devices` (
  `id`           VARCHAR(64)  NOT NULL                COMMENT '设备ID',
  `user_id`      VARCHAR(64)  NOT NULL,
  `endpoint`     VARCHAR(500) NOT NULL                COMMENT 'Web Push endpoint',
  `p256dh`       VARCHAR(128) NOT NULL,
  `auth`         VARCHAR(64)  NOT NULL,
  `user_agent`   VARCHAR(255)          DEFAULT NULL,
  `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_used_at` DATETIME              DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_push_user` (`user_id`),
  CONSTRAINT `fk_push_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='推送设备';
```

---

## 9. 关系总览

```
users (1) ─┬─ (N) diseases
          ├─ (N) medications ─ (N) medication_logs
          ├─ (N) health_indicators ─ (N) health_records
          └─ (N) appointments

diseases (1) ─┬─ (N) medications
              ├─ (N) health_indicators
              └─ (N) appointments
```

所有 `ON DELETE CASCADE` 保证业务删除病种时能级联清理下属数据，与前端 `useDiseaseCrud.remove()` 行为一致。

---

## 10. 索引与查询优化建议

1. 列表 / 统计查询常带 `user_id` 过滤，因此每张业务表都建了 `idx_xxx_user`。
2. 时间区间查询（日历视图、依从率）走 `idx_xxx_date` / `idx_xxx_log_date`。
3. 「每天/每药唯一」由 `uk_log_med_date` 保障，避免重复打卡。
4. 大表（`health_records`）未来若按时间分区可考虑：
   ```sql
   ALTER TABLE health_records
     PARTITION BY RANGE (YEAR(record_date) * 100 + MONTH(record_date)) (
       PARTITION p202604 VALUES LESS THAN (202605),
       PARTITION p202605 VALUES LESS THAN (202606),
       ...
     );
   ```

---

## 11. 初始化种子数据

应用首次启动时会调用 `createInitialAppData()`（见 [src/lib/presets.ts](../src/lib/presets.ts)）
插入「乙型肝炎」病种 + 3 个示例药物 + 8 个示例指标。后端实现 `POST /api/diseases` 等接口后，
可由前端 `useEffect` 检测到 `initialized=false` 时一次性调用这些接口来播种。
也可在迁移阶段使用以下 SQL 手动插入（注意把 `<USER_ID>` 替换为真实用户 ID）：

```sql
INSERT INTO diseases(id, user_id, name, description) VALUES
  ('disease-hbv', '<USER_ID>', '乙型肝炎', '慢性乙型病毒性肝炎 (CHB)');

INSERT INTO medications(id, user_id, disease_id, name, dosage, frequency, reminder_time, stock, stock_warning_level, is_active) VALUES
  ('med-entecavir', '<USER_ID>', 'disease-hbv', '恩替卡韦',  '0.5mg',  '每日一次', '08:00:00', 30, 7, 1),
  ('med-tenofovir', '<USER_ID>', 'disease-hbv', '替诺福韦',  '300mg',  '每日一次', '08:00:00', 30, 7, 0),
  ('med-taf',       '<USER_ID>', 'disease-hbv', '丙酚替诺福韦', '25mg', '每日一次', '08:00:00', 30, 7, 0);

INSERT INTO health_indicators(id, user_id, disease_id, name, unit, normal_min, normal_max, description) VALUES
  ('ind-hbv-dna', '<USER_ID>', 'disease-hbv', 'HBV-DNA', 'IU/mL',   NULL, NULL, '乙肝病毒载量'),
  ('ind-hbsag',   '<USER_ID>', 'disease-hbv', 'HBsAg',   'IU/mL',   NULL, NULL, '乙肝表面抗原定量'),
  ('ind-hbeag',   '<USER_ID>', 'disease-hbv', 'HBeAg',   'S/CO',    NULL, NULL, '乙肝e抗原'),
  ('ind-alt',     '<USER_ID>', 'disease-hbv', 'ALT',     'U/L',     0,    40,   '谷丙转氨酶'),
  ('ind-ast',     '<USER_ID>', 'disease-hbv', 'AST',     'U/L',     0,    40,   '谷草转氨酶'),
  ('ind-plt',     '<USER_ID>', 'disease-hbv', 'PLT',     '10^9/L',  125,  350,  '血小板计数'),
  ('ind-tbil',    '<USER_ID>', 'disease-hbv', 'TBIL',    'umol/L',  0,    21,   '总胆红素'),
  ('ind-afp',     '<USER_ID>', 'disease-hbv', 'AFP',     'ng/mL',   0,    7,    '甲胎蛋白');
```

---

## 12. 备份与恢复

`GET /api/backup` 接口直接用上述表 `SELECT` + `users` 组合，组装为前端 `AppData` 结构。
`POST /api/backup/import` 用单事务 `DELETE` + `INSERT` 重建（注意先按依赖关系排序）。

> 安全提示：恢复操作会清空当前用户的所有数据，必须二次确认，且应当记录操作日志。

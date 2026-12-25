-- user_info 增加 avatar_url、bio（已有库升级；新库由 02-user-service.sql 初始化）
-- 幂等：列已存在则跳过

SET @db := DATABASE();

SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'user_info' AND COLUMN_NAME = 'avatar_url'
);
SET @sql := IF(
  @col_exists = 0,
  'ALTER TABLE user_info ADD COLUMN avatar_url VARCHAR(512) NULL COMMENT ''avatar image URL'' AFTER name',
  'SELECT ''avatar_url column already exists'' AS info'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'user_info' AND COLUMN_NAME = 'bio'
);
SET @sql := IF(
  @col_exists = 0,
  'ALTER TABLE user_info ADD COLUMN bio VARCHAR(200) NULL COMMENT ''personal introduction'' AFTER avatar_url',
  'SELECT ''bio column already exists'' AS info'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

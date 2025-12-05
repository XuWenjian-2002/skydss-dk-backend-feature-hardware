-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS flight_data KEEP 3650;  -- 数据保留10年

-- 切换数据库
USE iot_db;

-- 创建超级表（定义设备数据结构）
CREATE STABLE IF NOT EXISTS smart_tdengine (
    ts TIMESTAMP,          -- 时间戳（必填）
    name DOUBLE,    -- 名称
    type FLOAT         -- 型号
) TAGS();  -- 标签（可选，如设备位置、型号等）
-- 创建数据库（若不存在）
CREATE DATABASE if not exists root.smart;

-- 创建设备组（按设备类型分组）
CREATE DEVICE GROUP if not exists root.smart.sensor;

-- 创建时间序列（与模板中的iotdbPath匹配）
CREATE TIMESERIES root.smart.sensor.*.temperature
    WITH DATATYPE=DOUBLE, ENCODING=RLE, COMPRESSOR=SNAPPY;

CREATE TIMESERIES root.smart.sensor.*.humidity
    WITH DATATYPE=FLOAT, ENCODING=PLAIN, COMPRESSOR=SNAPPY;


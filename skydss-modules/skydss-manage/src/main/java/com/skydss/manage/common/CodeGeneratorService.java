package com.skydss.manage.common;

import com.skydss.common.redis.service.RedisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class CodeGeneratorService {

    private static final Logger log = LoggerFactory.getLogger(CodeGeneratorService.class);
    private static final String PREFIX_DEMAND = "DEMAND-";
    private static final String PREFIX_TASK = "TASK-";
    private static final String PREFIX_PLAN = "PLAN-";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Autowired
    private RedisService redisService;

    private final ReentrantLock lock = new ReentrantLock();

    public String generateDemandNo() {
        return generateNo(PREFIX_DEMAND);
    }

    public String generateTaskNo() {
        return generateNo(PREFIX_TASK);
    }

    public String generatePlanNo() {
        return generateNo(PREFIX_PLAN);
    }

    private String generateNo(String prefix) {
        // 获取当前日期
        String dateStr = LocalDate.now().format(FORMATTER);
        String key = prefix + dateStr;

        lock.lock();
        try {
            // 尝试从Redis获取或设置计数器
            String counter = (String) redisService.get(key);

            if (counter == null) {
                // 如果不存在，则初始化计数器
                redisService.setCacheObject(key, "0", 1L, TimeUnit.DAYS);
                counter = "0";
            }
            long newCounter = Long.parseLong(counter) + 1;
            // 更新计数器
            redisService.setCacheObject(key, String.valueOf(newCounter));
            return prefix + dateStr + String.format("%04d", newCounter);
        } catch (Exception e) {
            // Redis不可用时的降级处理
            log.info("Redis error: " + e.getMessage());
            throw new RuntimeException("Failed to generate ID", e);
            /*return fallbackGenerateId(prefix);*/
        } finally {
            lock.unlock();
        }

    }

    private String fallbackGenerateId(String prefix) {
        // 本地计数器实现
        String dateStr = LocalDate.now().format(FORMATTER);
        String key = prefix + dateStr;
        // 假设这里有一个本地计数器的实现
        // 这里仅做示例，实际应用中需要具体实现
        return prefix + dateStr + "0001"; // 示例返回值
    }
}

package com.southxs.jiujia.sms.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * 短信服务配置管理类
 * 用于管理硬编码的配置值
 *
 * @author BugBot
 * @date 2025/1/27
 */
public class SmsConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(SmsConfig.class);
    private static final Properties properties = new Properties();
    
    static {
        loadConfig();
    }
    
    private static void loadConfig() {
        try (InputStream input = SmsConfig.class.getClassLoader().getResourceAsStream("sms-config.properties")) {
            if (input == null) {
                logger.warn("未找到配置文件 sms-config.properties，使用默认配置");
                loadDefaultConfig();
                return;
            }
            properties.load(input);
            logger.info("成功加载短信服务配置文件");
        } catch (IOException e) {
            logger.error("加载配置文件失败，使用默认配置", e);
            loadDefaultConfig();
        }
    }
    
    private static void loadDefaultConfig() {
        properties.setProperty("sms.send.url", "https://eh.jj-mob.com:28000/v2/sms/send");
        properties.setProperty("sms.pull.url", "https://eh.jj-mob.com:28000/v2/sms/mo/pull");
        properties.setProperty("http.connection.timeout", "60");
        properties.setProperty("http.read.timeout", "120");
        properties.setProperty("http.write.timeout", "60");
        properties.setProperty("http.connection.pool.size", "50");
        properties.setProperty("http.connection.pool.keepalive", "30");
        properties.setProperty("dns.timeout", "60");
        properties.setProperty("dns.thread.pool.size", "2");
    }
    
    // API地址配置
    public static String getSmsSendUrl() {
        return properties.getProperty("sms.send.url", "https://eh.jj-mob.com:28000/v2/sms/send");
    }
    
    public static String getSmsPullUrl() {
        return properties.getProperty("sms.pull.url", "https://eh.jj-mob.com:28000/v2/sms/mo/pull");
    }
    
    // HTTP客户端配置
    public static int getConnectionTimeout() {
        return Integer.parseInt(properties.getProperty("http.connection.timeout", "60"));
    }
    
    public static int getReadTimeout() {
        return Integer.parseInt(properties.getProperty("http.read.timeout", "120"));
    }
    
    public static int getWriteTimeout() {
        return Integer.parseInt(properties.getProperty("http.write.timeout", "60"));
    }
    
    public static int getConnectionPoolSize() {
        return Integer.parseInt(properties.getProperty("http.connection.pool.size", "50"));
    }
    
    public static int getConnectionPoolKeepAlive() {
        return Integer.parseInt(properties.getProperty("http.connection.pool.keepalive", "30"));
    }
    
    // DNS配置
    public static int getDnsTimeout() {
        return Integer.parseInt(properties.getProperty("dns.timeout", "60"));
    }
    
    public static int getDnsThreadPoolSize() {
        return Integer.parseInt(properties.getProperty("dns.thread.pool.size", "2"));
    }
}
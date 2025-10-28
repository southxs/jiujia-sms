package com.southxs.jiujia.sms.utils;

import okhttp3.Dns;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.*;

/**
 * OkHttp3Dns.java
 * 修复资源泄漏问题，使用线程池管理线程
 *
 * @author Liuxipu
 * @date 2021/9/24
 */
public class OkHttp3DnsUtils implements Dns {
    private static final Logger logger = LoggerFactory.getLogger(OkHttp3DnsUtils.class);

    private final long timeout;
    private final TimeUnit unit;
    private final ExecutorService executorService;

    public OkHttp3DnsUtils(long timeout, TimeUnit unit) {
        this.timeout = timeout;
        this.unit = unit;
        // 使用固定大小的线程池，避免创建过多线程
        this.executorService = Executors.newFixedThreadPool(2, r -> {
            Thread t = new Thread(r, "dns-lookup-" + System.currentTimeMillis());
            t.setDaemon(true); // 设置为守护线程
            return t;
        });
    }

    @Override
    public List<InetAddress> lookup(String hostname) throws UnknownHostException {
        if (null == hostname || hostname.trim().isEmpty()) {
            logger.error("OkHttp3 DNS 解析失败: hostname为空");
            throw new UnknownHostException("hostname == null");
        }
        
        try {
            Future<List<InetAddress>> future = executorService.submit(() -> {
                try {
                    return Arrays.asList(InetAddress.getAllByName(hostname));
                } catch (UnknownHostException e) {
                    throw new RuntimeException(e);
                }
            });
            
            return future.get(timeout, unit);
        } catch (TimeoutException e) {
            logger.error("OkHttp3 DNS 解析超时: {}", hostname);
            throw new UnknownHostException("DNS lookup timeout for " + hostname);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException && cause.getCause() instanceof UnknownHostException) {
                throw (UnknownHostException) cause.getCause();
            }
            logger.error("OkHttp3 DNS 解析失败: {}", hostname, e);
            throw new UnknownHostException("DNS lookup failed for " + hostname);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("OkHttp3 DNS 解析被中断: {}", hostname);
            throw new UnknownHostException("DNS lookup interrupted for " + hostname);
        }
    }

    /**
     * 关闭线程池资源
     * 注意：在应用程序关闭时应该调用此方法
     */
    public void shutdown() {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}
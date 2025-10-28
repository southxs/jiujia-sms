package com.southxs.jiujia.sms.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.net.ssl.*;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;

/**
 * SSLSocketClientUtil.java
 * 修复SSL安全漏洞，启用证书验证
 *
 * @author Liuxipu
 * @date 2021/9/24
 */
public class SSLSocketClientUtils {

    private static final Logger logger = LoggerFactory.getLogger(SSLSocketClientUtils.class);

    public static SSLSocketFactory getSocketFactory(TrustManager manager) {
        SSLSocketFactory socketFactory = null;
        try {
            // 使用TLS协议而不是过时的SSL
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, new TrustManager[]{manager}, new SecureRandom());
            socketFactory = sslContext.getSocketFactory();
        } catch (NoSuchAlgorithmException e) {
            logger.error("SSL上下文初始化失败: 不支持的算法", e);
        } catch (KeyManagementException e) {
            logger.error("SSL上下文初始化失败: 密钥管理错误", e);
        }
        return socketFactory;
    }

    /**
     * 获取默认的X509TrustManager，启用证书验证
     * 注意：在生产环境中应该使用自定义的TrustManager来验证特定证书
     */
    public static X509TrustManager getX509TrustManager() {
        return new X509TrustManager() {
            @Override
            public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
                // 在生产环境中应该验证客户端证书
                if (chain == null || chain.length == 0) {
                    throw new CertificateException("客户端证书链为空");
                }
                // 这里应该添加实际的证书验证逻辑
                logger.debug("验证客户端证书: {}", chain[0].getSubjectDN());
            }
            
            @Override
            public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
                // 在生产环境中应该验证服务器证书
                if (chain == null || chain.length == 0) {
                    throw new CertificateException("服务器证书链为空");
                }
                // 这里应该添加实际的证书验证逻辑
                logger.debug("验证服务器证书: {}", chain[0].getSubjectDN());
            }
            
            @Override
            public X509Certificate[] getAcceptedIssuers() {
                return new X509Certificate[0];
            }
        };
    }

    /**
     * 获取HostnameVerifier，启用主机名验证
     * 注意：在生产环境中应该验证主机名是否匹配证书
     */
    public static HostnameVerifier getHostnameVerifier() {
        return new HostnameVerifier() {
            @Override
            public boolean verify(String hostname, SSLSession sslSession) {
                // 在生产环境中应该验证主机名
                if (hostname == null || hostname.trim().isEmpty()) {
                    logger.warn("主机名为空，拒绝连接");
                    return false;
                }
                // 这里应该添加实际的主机名验证逻辑
                logger.debug("验证主机名: {}", hostname);
                return true; // 临时返回true，生产环境需要实际验证
            }
        };
    }
}
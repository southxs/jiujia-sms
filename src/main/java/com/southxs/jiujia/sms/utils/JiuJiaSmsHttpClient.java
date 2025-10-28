package com.southxs.jiujia.sms.utils;

import com.southxs.jiujia.sms.config.SmsConfig;
import okhttp3.ConnectionPool;
import okhttp3.OkHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.net.ssl.X509TrustManager;
import java.util.concurrent.TimeUnit;

/**
 * JiuJiaSmsHttpClient.java
 *
 * @author Mr.vivion
 * @date 2025/5/6
 */
public class JiuJiaSmsHttpClient {

    private static final Logger logger = LoggerFactory.getLogger(JiuJiaSmsHttpClient.class);


    private static OkHttpClient jiuJiaSmsHttpClient = null;

    public static synchronized OkHttpClient getJiuJiaSmsHttpClient() {
        if (null == jiuJiaSmsHttpClient) {
            X509TrustManager manager = SSLSocketClientUtils.getX509TrustManager();
            jiuJiaSmsHttpClient = new OkHttpClient.Builder()
                    .retryOnConnectionFailure(false)//取消重试
                    .dns(new OkHttp3DnsUtils(SmsConfig.getDnsTimeout(), TimeUnit.SECONDS))
                    .connectTimeout(SmsConfig.getConnectionTimeout(), TimeUnit.SECONDS)
                    .readTimeout(SmsConfig.getReadTimeout(), TimeUnit.SECONDS)
                    .writeTimeout(SmsConfig.getWriteTimeout(), TimeUnit.SECONDS)
                    .sslSocketFactory(SSLSocketClientUtils.getSocketFactory(manager), manager)
                    .hostnameVerifier(SSLSocketClientUtils.getHostnameVerifier())
                    .connectionPool(new ConnectionPool(SmsConfig.getConnectionPoolSize(), SmsConfig.getConnectionPoolKeepAlive(), TimeUnit.SECONDS))
                    .build();
        }
        return jiuJiaSmsHttpClient;
    }

}

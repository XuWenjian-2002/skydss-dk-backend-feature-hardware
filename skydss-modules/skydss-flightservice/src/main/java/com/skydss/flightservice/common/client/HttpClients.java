package com.skydss.flightservice.common.client;

import lombok.extern.slf4j.Slf4j;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Map;

/**
 * @author BigC chenbing@skydss.com
 * @since 2025-06-17
 */
@Slf4j
@Component
public class HttpClients {

    @Autowired
    private HttpClient client;

    public String httpGet(String url, Map<String, String> headMap) {
        try {
            HttpGet httpGet = new HttpGet(url);

            if (headMap != null) {
                for (String key : headMap.keySet()) {
                    httpGet.setHeader(key, headMap.get(key));
                }
            }
            HttpResponse response = client.execute(httpGet);
            HttpEntity resEntity = response.getEntity();
            if (resEntity != null) {
                return EntityUtils.toString(resEntity, "utf-8");
            }
            int statusCode = response.getStatusLine().getStatusCode();
            return "{\"code\":" + statusCode + ",\"msg\":\"响应实体为空\"}";
        } catch (IOException e) {
            log.error("HTTP GET request failed, url: {}", url, e); // 记录完整堆栈
            return "{\"code\":500,\"msg\":\"接口调用失败：" + e.getMessage() + "\"}";
        }
    }

    public String httpPost(String url, String data, Map<String, String> headMap) {
        try {
            StringBuilder rdata = new StringBuilder();
            HttpPost post = new HttpPost(url);
            if (headMap != null && headMap.size() > 0) {
                for (String key : headMap.keySet()) {
                    post.setHeader(key, headMap.get(key));
                }
            }
            Header header = new BasicHeader("accept-encoding", "gzip");
            StringEntity reqEntity = new StringEntity(data, "UTF-8");
            reqEntity.setContentEncoding(header);
            reqEntity.setContentType("application/json; charset=utf-8");
            reqEntity.setContentEncoding("UTF-8");

            post.setEntity(reqEntity);
            HttpResponse response = client.execute(post);
            HttpEntity entity = response.getEntity();
            if (entity != null) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(entity.getContent(), "UTF-8"));
                String line = null;
                while ((line = reader.readLine()) != null) {
                    rdata.append(line.trim());
                }
                reader.close();
                return rdata.toString();
            } else {
                int statusCode = response.getStatusLine().getStatusCode();
                return "{\"code\":" + statusCode + ",\"msg\":\"响应实体为空\"}";
            }
        } catch (IOException e) {
            log.error("HTTP POST request failed, url: {}", url, e); // 记录完整堆栈
            return "{\"code\":500,\"msg\":\"接口调用失败：" + e.getMessage() + "\"}";
        }
    }
}

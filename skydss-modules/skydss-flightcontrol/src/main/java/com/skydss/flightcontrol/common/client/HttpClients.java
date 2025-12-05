package com.skydss.flightcontrol.common.client;

import lombok.extern.slf4j.Slf4j;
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
                for (String key: headMap.keySet()) {
                    httpGet.setHeader(key, headMap.get(key));
                }
            }
            log.info("HttpGet url: {}, headMap: {}", url, headMap);
            HttpResponse response = client.execute(httpGet);
            log.info("HttpGet response: {}", response);
            if (response != null) {
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    return EntityUtils.toString(entity,"utf-8");
                }
                return "";
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("httpGet String error: {}", e.getMessage());
        }
        return null;
    }

    public String httpPost(String url, String data, Map<String, String> headMap) {
        try {
            StringEntity reqEntity = new StringEntity(data,"UTF-8");
            reqEntity.setContentEncoding(new BasicHeader("accept-encoding","gzip"));
            reqEntity.setContentType("application/json; charset=utf-8");
            reqEntity.setContentEncoding("UTF-8");

            HttpPost post = new HttpPost(url);
            post.setEntity(reqEntity);
            if (headMap != null && !headMap.isEmpty()) {
                for (String key: headMap.keySet()) {
                    post.setHeader(key, headMap.get(key));
                }
            }
            log.info("httpPost url: {}, headMap: {}, body: {}", url, headMap, data);
            HttpResponse response = client.execute(post);
            log.info("httpPost response: {}", response);
            if (response != null) {
                HttpEntity entity = response.getEntity();
                StringBuilder result = new StringBuilder();
                if (entity != null) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(entity.getContent(),"UTF-8"));
                    String line;
                    while ((line = reader.readLine()) != null) {
                        result.append(line.trim());
                    }
                    reader.close();
                }
                return result.toString();
            }
        } catch (Exception e) {
            log.error("httpPost error: {}", e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public String httpPostMultipart(String url, HttpEntity data) {
        try {
            HttpPost httpPost = new HttpPost(url);
            httpPost.setEntity(data);

            HttpResponse response = client.execute(httpPost);
            log.info("httpPostMultipart response: {}", response);
            if (response != null) {
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    return EntityUtils.toString(entity,"utf-8");
                }
                return "";
            }
        } catch (IOException e) {
            e.printStackTrace();
            log.error("httpPostMultipart error: {}", e.getMessage());
        }
        return null;
    }
}

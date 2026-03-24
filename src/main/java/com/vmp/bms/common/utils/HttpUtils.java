package com.vmp.bms.common.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class HttpUtils {

    public static String sendGetRequest(String url, Map<String, String> params) throws IOException {
        // 构建带参数的 URL
        String encodedUrl = buildUrlWithParams(url, params);
        URL obj = new URL(encodedUrl);
        HttpURLConnection connection = (HttpURLConnection) obj.openConnection();

        // 设置请求方法
        connection.setRequestMethod("GET");

        // 获取响应码
        int responseCode = connection.getResponseCode();
        System.out.println("GET Response Code : " + responseCode);

        // 读取响应内容
        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

            return response.toString();
        } else {
            return "GET request failed with response code: " + responseCode;
        }
    }

    private static String buildUrlWithParams(String url, Map<String, String> params) throws IOException {
        if (params == null || params.isEmpty()) {
            return url;
        }

        StringBuilder urlBuilder = new StringBuilder(url);
        urlBuilder.append("?");

        for (Map.Entry<String, String> entry : params.entrySet()) {
            String encodedKey = entry.getKey();
            // Correct way: URL-encode the parameter value using UTF-8
            String encodedParam = URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8.toString());
            String encodedValue = encodedParam;
            urlBuilder.append(encodedKey).append("=").append(encodedValue).append("&");
        }

        // 去掉最后一个 '&'
        if (urlBuilder.charAt(urlBuilder.length() - 1) == '&') {
            urlBuilder.deleteCharAt(urlBuilder.length() - 1);
        }

        return urlBuilder.toString();
    }
}

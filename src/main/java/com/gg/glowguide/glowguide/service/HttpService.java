package com.gg.glowguide.glowguide.service;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
// 此service只提供打對外的http方法
public class HttpService {

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 發送 POST 請求並取得 String 回應
     */
    public String postJson(String url, String jsonBody) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

        if (response.getStatusCode() == HttpStatus.OK) {
            return response.getBody();
        } else {
            throw new RuntimeException("HTTP 呼叫失敗，狀態碼: " + response.getStatusCode());
        }
    }
}
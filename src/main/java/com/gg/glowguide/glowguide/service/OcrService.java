package com.gg.glowguide.glowguide.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.Base64;

@Service
// 此service是給打外部處理Ocr使用
public class OcrService {

    @Autowired
    private HttpService httpService;

    @Value("${googleCloudApi.key}")
    private String API_KEY;

    @Value("${googleCloudApi.api}")
    private String API_URL;

    private final ObjectMapper mapper = new ObjectMapper();

    private String getVisionApiUrl() {
        if (API_KEY == null || API_KEY.isBlank()) {
            throw new IllegalStateException("GOOGLE_CLOUD_VISION_API_KEY is not configured");
        }
        return API_URL + API_KEY;
    }

    public String detectTextFromImage(MultipartFile file) throws Exception {
        // 1. 將圖片轉為 Base64
        byte[] imgBytes = file.getBytes();
        String base64Image = Base64.getEncoder().encodeToString(imgBytes);

        // 2. 構建 Google Vision API 所需的 JSON Request
        ObjectNode rootNode = mapper.createObjectNode();
        ArrayNode requestsNode = rootNode.putArray("requests");
        ObjectNode requestNode = requestsNode.addObject();
        requestNode.putObject("image").put("content", base64Image);
        ArrayNode featuresNode = requestNode.putArray("features");
        featuresNode.addObject().put("type", "DOCUMENT_TEXT_DETECTION");

        // 3. 透過 HttpService 發送請求
        String responseBody = httpService.postJson(getVisionApiUrl(), rootNode.toString());

        // 4. 解析回傳的 JSON 拿到辨識出的文字
        JsonNode responseJson = mapper.readTree(responseBody);
        JsonNode firstResponse = responseJson.path("responses").path(0);
        JsonNode error = firstResponse.path("error").path("message");
        if (!error.isMissingNode()) {
            throw new RuntimeException("Google Vision API error: " + error.asText());
        }

        return firstResponse.path("fullTextAnnotation").path("text").asText("");
    }
}

package com.it_springboot.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.google.gson.Gson;
import com.it_springboot.dto.AiChatMessageDTO;
import com.it_springboot.dto.AiChatRequest;
import com.it_springboot.dto.AiChatResponse;
import com.it_springboot.entity.AiChatMessage;
import com.it_springboot.mapper.AiChatMessageMapper;
import com.it_springboot.service.AiChatService;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Service
public class AiChatServiceImpl implements AiChatService {

    @Autowired
    private AiChatMessageMapper aiChatMessageMapper;

    @Value("${spark.ai.hostUrl}")
    private String hostUrl;

    @Value("${spark.ai.domain}")
    private String domain;

    @Value("${spark.ai.appid}")
    private String appid;

    @Value("${spark.ai.apiSecret}")
    private String apiSecret;

    @Value("${spark.ai.apiKey}")
    private String apiKey;

    private static final Gson gson = new Gson();

    @Override
    public AiChatResponse chat(Long userId, String userType, AiChatRequest request) {
        AiChatResponse response = new AiChatResponse();
        String userMessage = request.getMessage();

        try {
            List<AiChatMessage> historyMessages = aiChatMessageMapper.selectByUserId(userId, userType);

            String authUrl = getAuthUrl(hostUrl, apiKey, apiSecret);
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build();

            String wsUrl = authUrl.replace("http://", "ws://").replace("https://", "wss://");
            Request httpRequest = new Request.Builder().url(wsUrl).build();

            final String[] reply = {""};
            final boolean[] isComplete = {false};
            final CountDownLatch latch = new CountDownLatch(1);

            WebSocket ws = client.newWebSocket(httpRequest, new WebSocketListener() {
                @Override
                public void onOpen(WebSocket webSocket, Response response) {
                    sendChatRequest(webSocket, historyMessages, userMessage);
                }

                @Override
                public void onMessage(WebSocket webSocket, String text) {
                    JsonParse myJsonParse = gson.fromJson(text, JsonParse.class);

                    if (myJsonParse.header.code != 0) {
                        webSocket.close(1000, "");
                        latch.countDown();
                        return;
                    }

                    List<Text> textList = myJsonParse.payload.choices.text;
                    for (Text temp : textList) {
                        reply[0] = reply[0] + temp.content;
                    }

                    if (myJsonParse.header.status == 2) {
                        webSocket.close(1000, "");
                        isComplete[0] = true;
                        latch.countDown();
                    }
                }

                @Override
                public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                    t.printStackTrace();
                    latch.countDown();
                }
            });

            latch.await(60, TimeUnit.SECONDS);

            AiChatMessage userMsg = new AiChatMessage();
            userMsg.setUserId(userId);
            userMsg.setUserType(userType);
            userMsg.setRole("user");
            userMsg.setContent(userMessage);
            userMsg.setCreateTime(new Date());
            aiChatMessageMapper.insert(userMsg);

            if (reply[0] != null && !reply[0].isEmpty()) {
                AiChatMessage assistantMsg = new AiChatMessage();
                assistantMsg.setUserId(userId);
                assistantMsg.setUserType(userType);
                assistantMsg.setRole("assistant");
                assistantMsg.setContent(reply[0]);
                assistantMsg.setCreateTime(new Date());
                aiChatMessageMapper.insert(assistantMsg);
            }

            response.setReply(reply[0]);
            response.setHistory(convertToDTOList(aiChatMessageMapper.selectByUserId(userId, userType)));

        } catch (Exception e) {
            response.setReply("抱歉，AI客服暂时无法响应，请稍后再试。");
        }

        return response;
    }

    private void sendChatRequest(WebSocket webSocket, List<AiChatMessage> historyMessages, String newMessage) {
        JSONObject requestJson = new JSONObject();

        JSONObject header = new JSONObject();
        header.put("app_id", appid);
        header.put("uid", UUID.randomUUID().toString().substring(0, 10));

        JSONObject parameter = new JSONObject();
        JSONObject chat = new JSONObject();
        chat.put("domain", domain);
        chat.put("temperature", 0.5);
        chat.put("max_tokens", 4096);
        parameter.put("chat", chat);

        JSONObject payload = new JSONObject();
        JSONObject message = new JSONObject();
        JSONArray text = new JSONArray();

        for (AiChatMessage msg : historyMessages) {
            JSONObject roleContent = new JSONObject();
            roleContent.put("role", msg.getRole());
            roleContent.put("content", msg.getContent());
            text.add(roleContent);
        }

        JSONObject newMsg = new JSONObject();
        newMsg.put("role", "user");
        newMsg.put("content", newMessage);
        text.add(newMsg);

        message.put("text", text);
        payload.put("message", message);

        requestJson.put("header", header);
        requestJson.put("parameter", parameter);
        requestJson.put("payload", payload);

        webSocket.send(requestJson.toJSONString());
    }

    @Override
    public List<AiChatMessageDTO> getHistory(Long userId, String userType) {
        List<AiChatMessage> messages = aiChatMessageMapper.selectByUserId(userId, userType);
        return convertToDTOList(messages);
    }

    @Override
    public boolean clearHistory(Long userId, String userType) {
        int result = aiChatMessageMapper.deleteByUserId(userId, userType);
        return result > 0;
    }

    private List<AiChatMessageDTO> convertToDTOList(List<AiChatMessage> messages) {
        List<AiChatMessageDTO> dtoList = new ArrayList<>();
        for (AiChatMessage msg : messages) {
            AiChatMessageDTO dto = new AiChatMessageDTO();
            dto.setId(msg.getId());
            dto.setRole(msg.getRole());
            dto.setContent(msg.getContent());
            dto.setCreateTime(msg.getCreateTime());
            dtoList.add(dto);
        }
        return dtoList;
    }

    private String getAuthUrl(String hostUrl, String apiKey, String apiSecret) throws Exception {
        URL url = new URL(hostUrl);
        SimpleDateFormat format = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("GMT"));
        String date = format.format(new Date());

        String preStr = "host: " + url.getHost() + "\n" +
                "date: " + date + "\n" +
                "GET " + url.getPath() + " HTTP/1.1";

        Mac mac = Mac.getInstance("hmacsha256");
        SecretKeySpec spec = new SecretKeySpec(apiSecret.getBytes(StandardCharsets.UTF_8), "hmacsha256");
        mac.init(spec);

        byte[] hexDigits = mac.doFinal(preStr.getBytes(StandardCharsets.UTF_8));
        String sha = Base64.getEncoder().encodeToString(hexDigits);

        String authorization = String.format("api_key=\"%s\", algorithm=\"%s\", headers=\"%s\", signature=\"%s\"",
                apiKey, "hmac-sha256", "host date request-line", sha);

        HttpUrl httpUrl = Objects.requireNonNull(HttpUrl.parse("https://" + url.getHost() + url.getPath()))
                .newBuilder()
                .addQueryParameter("authorization", Base64.getEncoder().encodeToString(authorization.getBytes(StandardCharsets.UTF_8)))
                .addQueryParameter("date", date)
                .addQueryParameter("host", url.getHost())
                .build();

        return httpUrl.toString();
    }

    static class JsonParse {
        Header header;
        Payload payload;
    }

    static class Header {
        int code;
        int status;
        String sid;
    }

    static class Payload {
        Choices choices;
    }

    static class Choices {
        List<Text> text;
    }

    static class Text {
        String role;
        String content;
    }
}

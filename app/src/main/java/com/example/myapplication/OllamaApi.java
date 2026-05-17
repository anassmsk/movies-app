package com.example.myapplication;

import android.os.Handler;
import android.os.Looper;
import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;

public class OllamaApi {

    private static final String BASE_URL = "https://washhouse-tiptop-backing.ngrok-free.dev";
    private static final String MODEL = "llama3.2";
    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .build();

    public interface StreamCallback {
        void onToken(String token);
        void onComplete(String fullResponse);
        void onError(String error);
    }

    public static void chat(String userMessage, StreamCallback callback) {
        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("model", MODEL);
                body.put("stream", false);

                JSONArray messages = new JSONArray();

                JSONObject systemMsg = new JSONObject();
                systemMsg.put("role", "system");
                systemMsg.put("content",
                        "Tu es un assistant expert en films. Tu recommandes des films, " +
                                "expliques les synopsis, donnes des avis et aides les utilisateurs " +
                                "à choisir quoi regarder. Réponds toujours en français de manière " +
                                "concise et enthousiaste.");
                messages.put(systemMsg);

                JSONObject userMsg = new JSONObject();
                userMsg.put("role", "user");
                userMsg.put("content", userMessage);
                messages.put(userMsg);

                body.put("messages", messages);

                Request request = new Request.Builder()
                        .url(BASE_URL + "/api/chat")
                        .addHeader("Content-Type", "application/json")
                        .addHeader("ngrok-skip-browser-warning", "true")
                        .post(RequestBody.create(
                                body.toString(),
                                MediaType.parse("application/json")))
                        .build();

                Response response = client.newCall(request).execute();
                String responseBody = response.body().string();

                JSONObject json = new JSONObject(responseBody);
                String content = json.getJSONObject("message")
                        .getString("content");

                new Handler(Looper.getMainLooper()).post(() ->
                        callback.onComplete(content));

            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() ->
                        callback.onError(e.getMessage()));
            }
        }).start();
    }
}
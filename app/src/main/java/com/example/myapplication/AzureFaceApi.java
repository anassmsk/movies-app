package com.example.myapplication;

import android.graphics.Bitmap;
import java.io.ByteArrayOutputStream;
import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;

public class AzureFaceApi {

    private static final String ENDPOINT = "https://movies-face-api.cognitiveservices.azure.com/";
    private static final String API_KEY = "YOUR_API_KEY";    private static final String PERSON_GROUP_ID = "movies_app_users";
    private static final OkHttpClient client = new OkHttpClient();



    public interface Callback {
        void onSuccess(String result);
        void onError(String error);
    }

    // Créer le groupe de personnes (appeler une seule fois)
    public static void createPersonGroup(Callback callback) {
        String url = ENDPOINT + "face/v1.0/persongroups/" + PERSON_GROUP_ID;

        JSONObject body = new JSONObject();
        try {
            body.put("name", "Movies App Users");
        } catch (Exception e) {
            callback.onError(e.getMessage());
            return;
        }

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Ocp-Apim-Subscription-Key", API_KEY)
                .addHeader("Content-Type", "application/json")
                .put(RequestBody.create(body.toString(),
                        MediaType.parse("application/json")))
                .build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(Call call, java.io.IOException e) {
                callback.onError(e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws java.io.IOException {
                callback.onSuccess("Group created");
            }
        });
    }

    // Créer une personne dans le groupe
    public static void createPerson(String name, Callback callback) {
        String url = ENDPOINT + "face/v1.0/persongroups/" + PERSON_GROUP_ID + "/persons";

        JSONObject body = new JSONObject();
        try {
            body.put("name", name);
        } catch (Exception e) {
            callback.onError(e.getMessage());
            return;
        }

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Ocp-Apim-Subscription-Key", API_KEY)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(body.toString(),
                        MediaType.parse("application/json")))
                .build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(Call call, java.io.IOException e) {
                callback.onError(e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws java.io.IOException {
                try {
                    String responseBody = response.body().string();
                    JSONObject json = new JSONObject(responseBody);
                    String personId = json.getString("personId");
                    callback.onSuccess(personId);
                } catch (Exception e) {
                    callback.onError(e.getMessage());
                }
            }
        });
    }

    // Ajouter un visage à une personne
    public static void addFace(String personId, Bitmap bitmap, Callback callback) {
        String url = ENDPOINT + "face/v1.0/persongroups/" + PERSON_GROUP_ID
                + "/persons/" + personId + "/persistedFaces";

        byte[] imageBytes = bitmapToBytes(bitmap);

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Ocp-Apim-Subscription-Key", API_KEY)
                .addHeader("Content-Type", "application/octet-stream")
                .post(RequestBody.create(imageBytes,
                        MediaType.parse("application/octet-stream")))
                .build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(Call call, java.io.IOException e) {
                callback.onError(e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws java.io.IOException {
                callback.onSuccess("Face added");
            }
        });
    }

    // Entraîner le groupe
    public static void trainGroup(Callback callback) {
        String url = ENDPOINT + "face/v1.0/persongroups/" + PERSON_GROUP_ID + "/train";

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Ocp-Apim-Subscription-Key", API_KEY)
                .post(RequestBody.create("", MediaType.parse("application/json")))
                .build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(Call call, java.io.IOException e) {
                callback.onError(e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws java.io.IOException {
                callback.onSuccess("Training started");
            }
        });
    }

    // Détecter un visage et obtenir son faceId
    public static void detectFace(Bitmap bitmap, Callback callback) {
        String url = ENDPOINT + "face/v1.0/detect?returnFaceId=true";

        byte[] imageBytes = bitmapToBytes(bitmap);

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Ocp-Apim-Subscription-Key", API_KEY)
                .addHeader("Content-Type", "application/octet-stream")
                .post(RequestBody.create(imageBytes,
                        MediaType.parse("application/octet-stream")))
                .build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(Call call, java.io.IOException e) {
                callback.onError(e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws java.io.IOException {
                try {
                    String responseBody = response.body().string();
                    JSONArray faces = new JSONArray(responseBody);
                    if (faces.length() > 0) {
                        String faceId = faces.getJSONObject(0).getString("faceId");
                        callback.onSuccess(faceId);
                    } else {
                        callback.onError("Aucun visage détecté");
                    }
                } catch (Exception e) {
                    callback.onError(e.getMessage());
                }
            }
        });
    }

    // Identifier une personne
    public static void identifyFace(String faceId, Callback callback) {
        String url = ENDPOINT + "face/v1.0/identify";

        JSONObject body = new JSONObject();
        try {
            JSONArray faceIds = new JSONArray();
            faceIds.put(faceId);
            body.put("faceIds", faceIds);
            body.put("personGroupId", PERSON_GROUP_ID);
            body.put("maxNumOfCandidatesReturned", 1);
            body.put("confidenceThreshold", 0.6);
        } catch (Exception e) {
            callback.onError(e.getMessage());
            return;
        }

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Ocp-Apim-Subscription-Key", API_KEY)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(body.toString(),
                        MediaType.parse("application/json")))
                .build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(Call call, java.io.IOException e) {
                callback.onError(e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws java.io.IOException {
                try {
                    String responseBody = response.body().string();
                    JSONArray results = new JSONArray(responseBody);
                    if (results.length() > 0) {
                        JSONArray candidates = results.getJSONObject(0)
                                .getJSONArray("candidates");
                        if (candidates.length() > 0) {
                            String personId = candidates.getJSONObject(0)
                                    .getString("personId");
                            callback.onSuccess(personId);
                        } else {
                            callback.onError("Personne non reconnue");
                        }
                    } else {
                        callback.onError("Aucun résultat");
                    }
                } catch (Exception e) {
                    callback.onError(e.getMessage());
                }
            }
        });
    }

    private static byte[] bitmapToBytes(Bitmap bitmap) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
        return stream.toByteArray();
    }
}
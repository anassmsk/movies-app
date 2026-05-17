package com.example.myapplication;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.concurrent.ExecutionException;

public class FaceLoginActivity extends AppCompatActivity {

    private PreviewView previewView;
    private TextView statusText;
    private Button captureButton;

    private ImageCapture imageCapture;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private boolean isProcessing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_face_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        previewView = findViewById(R.id.previewView);
        statusText = findViewById(R.id.statusText);
        captureButton = findViewById(R.id.captureButton);

        if (ContextCompat.checkSelfPermission(this,
                android.Manifest.permission.CAMERA)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.CAMERA}, 100);
        } else {
            startCamera();
        }

        captureButton.setOnClickListener(v -> capturePhoto());
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build();

                CameraSelector cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA;

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector,
                        preview, imageCapture);

            } catch (ExecutionException | InterruptedException e) {
                e.printStackTrace();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void capturePhoto() {
        if (imageCapture == null || isProcessing) return;

        isProcessing = true;
        captureButton.setEnabled(false);
        statusText.setText("📸 Capture en cours...");

        imageCapture.takePicture(ContextCompat.getMainExecutor(this),
                new ImageCapture.OnImageCapturedCallback() {
                    @Override
                    public void onCaptureSuccess(@NonNull ImageProxy image) {
                        Bitmap bitmap = imageProxyToBitmap(image);
                        image.close();
                        loginWithFace(bitmap);
                    }

                    @Override
                    public void onError(@NonNull ImageCaptureException exception) {
                        isProcessing = false;
                        captureButton.setEnabled(true);
                        statusText.setText("❌ Erreur de capture");
                    }
                });
    }

    private void loginWithFace(Bitmap bitmap) {
        statusText.setText("⏳ Vérification du visage...");

        AzureFaceApi.detectFace(bitmap, new AzureFaceApi.Callback() {
            @Override
            public void onSuccess(String faceId) {
                AzureFaceApi.identifyFace(faceId, new AzureFaceApi.Callback() {
                    @Override
                    public void onSuccess(String personId) {
                        findUserByPersonId(personId);
                    }

                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> {
                            statusText.setText("❌ Visage non reconnu");
                            isProcessing = false;
                            captureButton.setEnabled(true);
                            Toast.makeText(FaceLoginActivity.this,
                                    "Visage non reconnu, réessayez",
                                    Toast.LENGTH_SHORT).show();
                        });
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    statusText.setText("❌ " + error);
                    isProcessing = false;
                    captureButton.setEnabled(true);
                });
            }
        });
    }

    private void findUserByPersonId(String personId) {
        db.collection("users")
                .whereEqualTo("azurePersonId", personId)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        runOnUiThread(() -> {
                            statusText.setText("✅ Visage reconnu !");
                            Toast.makeText(this, "Connexion réussie !",
                                    Toast.LENGTH_SHORT).show();
                        });

                        previewView.postDelayed(() -> {
                            Intent intent = new Intent(this, HomeActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                    | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        }, 1000);
                    } else {
                        runOnUiThread(() -> {
                            statusText.setText("❌ Utilisateur non trouvé");
                            isProcessing = false;
                            captureButton.setEnabled(true);
                        });
                    }
                })
                .addOnFailureListener(e -> {
                    runOnUiThread(() -> {
                        statusText.setText("❌ Erreur: " + e.getMessage());
                        isProcessing = false;
                        captureButton.setEnabled(true);
                    });
                });
    }

    @androidx.camera.core.ExperimentalGetImage
    private Bitmap imageProxyToBitmap(ImageProxy imageProxy) {
        android.media.Image mediaImage = imageProxy.getImage();
        if (mediaImage == null) return null;

        android.graphics.YuvImage yuvImage = new android.graphics.YuvImage(
                imageToByte(mediaImage),
                android.graphics.ImageFormat.NV21,
                imageProxy.getWidth(),
                imageProxy.getHeight(),
                null);

        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        yuvImage.compressToJpeg(
                new android.graphics.Rect(0, 0,
                        imageProxy.getWidth(), imageProxy.getHeight()),
                100, out);

        byte[] imageBytes = out.toByteArray();
        return android.graphics.BitmapFactory.decodeByteArray(
                imageBytes, 0, imageBytes.length);
    }

    private byte[] imageToByte(android.media.Image image) {
        android.media.Image.Plane[] planes = image.getPlanes();
        java.nio.ByteBuffer yBuffer = planes[0].getBuffer();
        java.nio.ByteBuffer uBuffer = planes[1].getBuffer();
        java.nio.ByteBuffer vBuffer = planes[2].getBuffer();

        int ySize = yBuffer.remaining();
        int uSize = uBuffer.remaining();
        int vSize = vBuffer.remaining();

        byte[] nv21 = new byte[ySize + uSize + vSize];
        yBuffer.get(nv21, 0, ySize);
        vBuffer.get(nv21, ySize, vSize);
        uBuffer.get(nv21, ySize + vSize, uSize);

        return nv21;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100 && grantResults.length > 0
                && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            startCamera();
        }
    }
}
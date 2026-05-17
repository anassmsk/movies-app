package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ChatActivity extends AppCompatActivity {

    private TextView chatHistory;
    private EditText etMessage;
    private ImageButton btnSend;
    private ProgressBar progressBar;
    private ScrollView scrollView;
    private StringBuilder conversation = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("🎬 Assistant Films");
        }

        chatHistory = findViewById(R.id.chatHistory);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        progressBar = findViewById(R.id.progressBar);
        scrollView = findViewById(R.id.scrollView);

        // Message de bienvenue
        appendMessage("🤖 Assistant", "Bonjour ! Je suis votre assistant cinéma. " +
                "Posez-moi des questions sur les films, demandez des recommandations " +
                "ou parlez-moi de vos genres préférés !");

        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {
        String message = etMessage.getText().toString().trim();
        if (message.isEmpty()) return;

        appendMessage("👤 Vous", message);
        etMessage.setText("");

        progressBar.setVisibility(View.VISIBLE);
        btnSend.setEnabled(false);

        OllamaApi.chat(message, new OllamaApi.StreamCallback() {
            @Override
            public void onToken(String token) {}

            @Override
            public void onComplete(String fullResponse) {
                progressBar.setVisibility(View.GONE);
                btnSend.setEnabled(true);
                appendMessage("🤖 Assistant", fullResponse);
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(View.GONE);
                btnSend.setEnabled(true);
                appendMessage("❌ Erreur",
                        "Impossible de contacter l'IA. Vérifiez qu'Ollama tourne.");
            }
        });
    }

    private void appendMessage(String sender, String message) {
        conversation.append("\n**").append(sender).append("**\n")
                .append(message).append("\n\n─────────────────\n");
        chatHistory.setText(conversation.toString());

        // Scroll vers le bas
        scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
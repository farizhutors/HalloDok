package com.example.hallodok;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView rvChatMessages;
    private EditText etMessage;
    private TextView btnSend, btnBack, tvDoctorName, tvDoctorStatus, tvTypingIndicator;
    private List<ChatMessage> messageList;
    private ChatAdapter chatAdapter;
    private boolean isDoctorOnline = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // Get doctor info from intent
        Intent intent = getIntent();
        String doctorName = intent.getStringExtra("DOCTOR_NAME");
        String doctorSpecialization = intent.getStringExtra("DOCTOR_SPECIALIZATION");
        String doctorStatus = intent.getStringExtra("DOCTOR_STATUS");
        isDoctorOnline = intent.getBooleanExtra("DOCTOR_ONLINE", true);

        // Initialize views
        initializeViews();

        // Set doctor info
        tvDoctorName.setText(doctorName);
        tvDoctorStatus.setText(doctorStatus);
        tvDoctorStatus.setTextColor(isDoctorOnline ?
                getResources().getColor(android.R.color.holo_green_dark) :
                getResources().getColor(android.R.color.holo_orange_dark));

        // Setup chat
        setupChat();

        // Add welcome message
        if (isDoctorOnline) {
            addDoctorMessage("Halo! Saya " + doctorName.split(",")[0] +
                    ". Ada yang bisa saya bantu hari ini?");
        } else {
            addDoctorMessage("Maaf, saya sedang offline. Silakan tinggalkan pesan, " +
                    "saya akan membalas saat online.");
        }

        // Setup new back press handler (for Android 13+)
        setupBackPressedHandler();
    }

    private void setupBackPressedHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Perform custom back action with animation
                finishWithAnimation();
            }
        });
    }

    private void finishWithAnimation() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    private void initializeViews() {
        rvChatMessages = findViewById(R.id.rv_chat_messages);
        etMessage = findViewById(R.id.et_message);
        btnSend = findViewById(R.id.btn_send);
        btnBack = findViewById(R.id.btn_back);
        tvDoctorName = findViewById(R.id.tv_doctor_name);
        tvDoctorStatus = findViewById(R.id.tv_doctor_status);
        tvTypingIndicator = findViewById(R.id.tv_typing_indicator);

        // Back button
        btnBack.setOnClickListener(v -> finishWithAnimation());

        // Send button
        btnSend.setOnClickListener(v -> sendMessage());

        // Enter key to send
        etMessage.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                sendMessage();
                return true;
            }
            return false;
        });
    }

    private void setupChat() {
        messageList = new ArrayList<>();
        chatAdapter = new ChatAdapter(messageList);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        rvChatMessages.setLayoutManager(layoutManager);
        rvChatMessages.setAdapter(chatAdapter);
    }

    private void sendMessage() {
        String message = etMessage.getText().toString().trim();
        if (!message.isEmpty()) {
            // Add user message
            addUserMessage(message);
            etMessage.setText("");

            // Show typing indicator
            if (isDoctorOnline) {
                showTypingIndicator();

                // Auto-reply from doctor after delay
                new Handler().postDelayed(() -> {
                    hideTypingIndicator();
                    simulateDoctorReply(message);
                }, 1500);
            }
        }
    }

    private void showTypingIndicator() {
        tvTypingIndicator.setVisibility(View.VISIBLE);
        rvChatMessages.scrollToPosition(messageList.size() - 1);
    }

    private void hideTypingIndicator() {
        tvTypingIndicator.setVisibility(View.GONE);
    }

    private void simulateDoctorReply(String userMessage) {
        String reply = generateDoctorReply(userMessage);
        addDoctorMessage(reply);
    }

    private String generateDoctorReply(String userMessage) {
        // Simple reply logic based on keywords
        String lowerMessage = userMessage.toLowerCase();
        Random random = new Random();
        String[] greetings = {"Halo juga!", "Selamat datang!", "Hai, apa kabar?"};
        String[] thanksReplies = {"Sama-sama!", "Dengan senang hati.", "Semoga lekas sembuh!"};
        String[] symptomReplies = {
                "Saya sarankan Anda beristirahat yang cukup dan minum air putih.",
                "Apakah Anda sudah mengonsumsi obat?",
                "Mungkin Anda perlu berkonsultasi langsung dengan dokter.",
                "Coba ukur suhu tubuh Anda terlebih dahulu."
        };
        String[] defaultReplies = {
                "Saya mengerti. Bisa Anda jelaskan lebih detail?",
                "Terima kasih telah memberikan informasi.",
                "Apakah ada gejala lain yang Anda rasakan?",
                "Saya akan catat keluhan Anda."
        };

        if (lowerMessage.contains("halo") || lowerMessage.contains("hai") || lowerMessage.contains("selamat")) {
            return greetings[random.nextInt(greetings.length)];
        } else if (lowerMessage.contains("terima kasih") || lowerMessage.contains("makasih")) {
            return thanksReplies[random.nextInt(thanksReplies.length)];
        } else if (lowerMessage.contains("sakit") || lowerMessage.contains("demam") ||
                lowerMessage.contains("pilek") || lowerMessage.contains("batuk") ||
                lowerMessage.contains("pusing") || lowerMessage.contains("mual")) {
            return symptomReplies[random.nextInt(symptomReplies.length)];
        } else {
            return defaultReplies[random.nextInt(defaultReplies.length)];
        }
    }

    private void addUserMessage(String message) {
        ChatMessage chatMessage = new ChatMessage(message, ChatMessage.TYPE_USER, System.currentTimeMillis());
        messageList.add(chatMessage);
        chatAdapter.notifyItemInserted(messageList.size() - 1);
        rvChatMessages.scrollToPosition(messageList.size() - 1);
    }

    private void addDoctorMessage(String message) {
        ChatMessage chatMessage = new ChatMessage(message, ChatMessage.TYPE_DOCTOR, System.currentTimeMillis());
        messageList.add(chatMessage);
        chatAdapter.notifyItemInserted(messageList.size() - 1);
        rvChatMessages.scrollToPosition(messageList.size() - 1);
    }

    // OPTIONAL: Untuk device lama (pre-Android 13)
    // Hapus method ini jika tidak ingin support device lama
    @Override
    public void onBackPressed() {
        // Call super untuk mematuhi warning
        super.onBackPressed();

        // Atau gunakan custom handler dengan memanggil dispatcher
        // getOnBackPressedDispatcher().onBackPressed();
    }
}
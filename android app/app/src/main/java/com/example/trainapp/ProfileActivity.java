package com.example.trainapp;

import android.os.Bundle;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        setLink(R.id.linkLinkedIn, "https://linkedin.com/in/chetan-gupta-1608a8344");
        setLink(R.id.linkGitHub, "https://github.com/Chetan2025");
        setEmailLink();
        setLink(R.id.linkProject, "https://github.com/Chetan2025/train-tracking-app-");
        setLink(R.id.linkPortfolio, "https://chetan-gupta-portfolio.vercel.app/");
    }

    private void setLink(int viewId, String url) {
        findViewById(viewId).setOnClickListener(v -> openLink(url));
    }

    private void setEmailLink() {
        findViewById(R.id.linkEmail).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:chetangupta9764@gmail.com"));
            openIntent(intent);
        });
    }

    private void openLink(String url) {
        openIntent(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    private void openIntent(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, "No app available to open this link", Toast.LENGTH_SHORT).show();
        }
    }
}
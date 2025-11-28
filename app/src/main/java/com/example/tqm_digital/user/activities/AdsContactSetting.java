package com.example.tqm_digital.user.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tqm_digital.R;

import com.example.tqm_digital.common.activities.BaseActivity;

public class AdsContactSetting extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.setting_ads_contact);

        // Xử lý sự kiện click
        findViewById(R.id.ads_phone).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:0945540303"));
            startActivity(intent);
        });

        findViewById(R.id.ads_email).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:quangcao@dantri.com.vn"));
            startActivity(intent);
        });

        findViewById(R.id.ads_website).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://quangcaodantri.vn"));
            startActivity(intent);
        });

        findViewById(R.id.back_icon).setOnClickListener(v -> finish());
    }
}

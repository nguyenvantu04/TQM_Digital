package com.example.tqm_digital.user.activities;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tqm_digital.R;

import com.example.tqm_digital.common.activities.BaseActivity;

public class FeedbackSetting extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.setting_feedback);

        findViewById(R.id.back_icon).setOnClickListener(v -> {
            finish();
        });
    }
}

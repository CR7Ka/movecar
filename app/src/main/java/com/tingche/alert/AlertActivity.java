package com.tingche.alert;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

public class AlertActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
                | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_alert);

        String sender = getIntent().getStringExtra("sender");
        String body = getIntent().getStringExtra("body");

        TextView tvSender = findViewById(R.id.tv_sender);
        TextView tvBody = findViewById(R.id.tv_body);
        tvSender.setText("发件人：" + (sender == null ? "" : sender));
        tvBody.setText(body == null ? "" : body);

        findViewById(R.id.btn_stop).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopService(new Intent(AlertActivity.this, AlertService.class));
                finish();
            }
        });
    }

    @Override
    public void onBackPressed() {
        stopService(new Intent(this, AlertService.class));
        finish();
    }
}

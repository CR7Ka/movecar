package com.tingche.alert;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final int REQ_PERM = 100;

    private Switch swEnabled;
    private EditText etPrefix;
    private EditText etKeywords;
    private SeekBar sbVolume;
    private TextView tvVolumeValue;
    private Switch swVibrate;
    private Switch swDnd;
    private EditText etDndStart;
    private EditText etDndEnd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        swEnabled = findViewById(R.id.sw_enabled);
        etPrefix = findViewById(R.id.et_prefix);
        etKeywords = findViewById(R.id.et_keywords);
        sbVolume = findViewById(R.id.sb_volume);
        tvVolumeValue = findViewById(R.id.tv_volume_value);
        swVibrate = findViewById(R.id.sw_vibrate);
        swDnd = findViewById(R.id.sw_dnd);
        etDndStart = findViewById(R.id.et_dnd_start);
        etDndEnd = findViewById(R.id.et_dnd_end);

        Button btnSave = findViewById(R.id.btn_save);
        Button btnPerm = findViewById(R.id.btn_perm);
        Button btnBattery = findViewById(R.id.btn_battery);
        Button btnTest = findViewById(R.id.btn_test);

        loadConfig();

        sbVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvVolumeValue.setText(progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveConfig();
            }
        });

        swEnabled.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                ConfigStore.setEnabled(MainActivity.this, isChecked);
            }
        });

        btnPerm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requestPerms();
            }
        });

        btnBattery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requestIgnoreBattery();
            }
        });

        btnTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent s = new Intent(MainActivity.this, AlertService.class);
                s.putExtra("sender", "12123测试");
                s.putExtra("body", "这是一条测试提醒，请点停止。");
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(s);
                } else {
                    startService(s);
                }
            }
        });

        refreshStatus();
    }

    private void loadConfig() {
        swEnabled.setChecked(ConfigStore.isEnabled(this));
        etPrefix.setText(ConfigStore.getNumberPrefix(this));
        etKeywords.setText(ConfigStore.getKeywordsRaw(this));
        int vol = ConfigStore.getVolume(this);
        sbVolume.setProgress(vol);
        tvVolumeValue.setText(vol + "%");
        swVibrate.setChecked(ConfigStore.isVibrateEnabled(this));
        swDnd.setChecked(ConfigStore.isDndEnabled(this));
        etDndStart.setText(ConfigStore.getDndStart(this));
        etDndEnd.setText(ConfigStore.getDndEnd(this));
    }

    private void saveConfig() {
        ConfigStore.save(this,
                swEnabled.isChecked(),
                etPrefix.getText().toString(),
                etKeywords.getText().toString());
        ConfigStore.setVolume(this, sbVolume.getProgress());
        ConfigStore.setVibrateEnabled(this, swVibrate.isChecked());
        ConfigStore.setDndConfig(this,
                swDnd.isChecked(),
                etDndStart.getText().toString(),
                etDndEnd.getText().toString());
        Toast.makeText(this, "设置已保存 ✅", Toast.LENGTH_SHORT).show();
    }

    private void refreshStatus() {
        TextView tvStatus = findViewById(R.id.tv_status);
        if (tvStatus == null) return;
        boolean sms = checkSelfPermission("android.permission.RECEIVE_SMS")
                == PackageManager.PERMISSION_GRANTED;
        boolean notify = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                == PackageManager.PERMISSION_GRANTED;
        String s = "短信权限：" + (sms ? "已开启 ✅" : "未开启 ❌") + "\n"
                + "通知权限：" + (notify ? "已开启 ✅" : "未开启 ❌") + "\n\n"
                + "下方可自定义规则与提醒方式，保存后立即生效。";
        tvStatus.setText(s);
    }

    private void requestPerms() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            String[] perms = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    ? new String[]{"android.permission.RECEIVE_SMS", "android.permission.POST_NOTIFICATIONS"}
                    : new String[]{"android.permission.RECEIVE_SMS"};
            requestPermissions(perms, REQ_PERM);
        }
    }

    private void requestIgnoreBattery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                i.setData(Uri.parse("package:" + getPackageName()));
                startActivity(i);
            } catch (Exception e) {
                Intent i = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
                startActivity(i);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        refreshStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }
}

package com.example.dsd;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private TextView tvStatusOverlay, tvStatusNotification;
    private Spinner spinnerScript;
    private MediaProjectionManager projectionManager;

    private final ActivityResultLauncher<Intent> screenCaptureLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Intent serviceIntent = new Intent(this, FloatingBubbleService.class);
                    serviceIntent.putExtra("RESULT_CODE", result.getResultCode());
                    serviceIntent.putExtra("DATA", result.getData());
                    serviceIntent.putExtra("SCRIPT_MODE", spinnerScript.getSelectedItemPosition());

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(serviceIntent);
                    } else {
                        startService(serviceIntent);
                    }
                    Toast.makeText(this, "Đã bật Auto-Dịch Game! Hãy mở game lên chơi.", Toast.LENGTH_LONG).show();
                    moveTaskToBack(true);
                } else {
                    Toast.makeText(this, "Bạn cần cho phép chụp màn hình để app đọc chữ trong game!", Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        projectionManager = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);

        tvStatusOverlay = findViewById(R.id.tvStatusOverlay);
        tvStatusNotification = findViewById(R.id.tvStatusNotification);
        spinnerScript = findViewById(R.id.spinnerScript);

        String[] scripts = new String[]{
                "Tiếng Anh / Latinh (Game quốc tế)",
                "Tiếng Trung (Game Trung Quốc)",
                "Tiếng Nhật (Game Anime / JRPG)",
                "Tiếng Hàn (Game Hàn Quốc)"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, scripts);
        spinnerScript.setAdapter(adapter);

        Button btnGrantOverlay = findViewById(R.id.btnGrantOverlay);
        Button btnGrantNotification = findViewById(R.id.btnGrantNotification);
        Button btnStartBubble = findViewById(R.id.btnStartBubble);
        Button btnStopBubble = findViewById(R.id.btnStopBubble);

        btnGrantOverlay.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            } else {
                Toast.makeText(this, "Đã cấp quyền hiển thị nổi!", Toast.LENGTH_SHORT).show();
            }
        });

        btnGrantNotification.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
                } else {
                    Toast.makeText(this, "Đã cấp quyền thông báo!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Thiết bị đã tự động bật thông báo", Toast.LENGTH_SHORT).show();
            }
        });

        btnStartBubble.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Vui lòng cấp quyền hiển thị nổi trước!", Toast.LENGTH_LONG).show();
                return;
            }
            screenCaptureLauncher.launch(projectionManager.createScreenCaptureIntent());
        });

        btnStopBubble.setOnClickListener(v -> {
            stopService(new Intent(this, FloatingBubbleService.class));
            Toast.makeText(this, "Đã tắt bong bóng dịch game", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Settings.canDrawOverlays(this)) {
            tvStatusOverlay.setText("1. Quyền hiển thị nổi trên game: ĐÃ CẤP ✓");
            tvStatusOverlay.setTextColor(Color.parseColor("#4ADE80"));
        } else {
            tvStatusOverlay.setText("1. Quyền hiển thị nổi trên game: CHƯA CẤP ✗");
            tvStatusOverlay.setTextColor(Color.parseColor("#F87171"));
        }

        boolean notifGranted = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        }
        if (notifGranted) {
            tvStatusNotification.setText("2. Quyền thông báo chạy ngầm: ĐÃ CẤP ✓");
            tvStatusNotification.setTextColor(Color.parseColor("#4ADE80"));
        } else {
            tvStatusNotification.setText("2. Quyền thông báo chạy ngầm: CHƯA CẤP ✗");
            tvStatusNotification.setTextColor(Color.parseColor("#F87171"));
        }
    }
}

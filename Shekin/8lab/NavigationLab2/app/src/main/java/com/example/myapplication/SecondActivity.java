package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.RadioButton;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class SecondActivity extends AppCompatActivity {

    private Switch switchFlash;
    private Button buttonToMain, buttonToThird, buttonFlash;
    private RadioButton radioButtonOption;
    private CameraManager cameraManager;
    private String cameraId;
    private boolean isFlashOn = false;
    private static final int REQUEST_CAMERA_PERMISSION = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

        // Инициализация элементов
        buttonToMain = findViewById(R.id.button_to_main);
        buttonToThird = findViewById(R.id.button_to_third);
        switchFlash = findViewById(R.id.switch_flash);
        buttonFlash = findViewById(R.id.button_flash);
        radioButtonOption = findViewById(R.id.radiobutton_option);

        // Настройка навигации
        setupNavigation();

        // Настройка фонарика
        setupFlashlight();

        // Обработка RadioButton
        radioButtonOption.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                Toast.makeText(this, "RadioButton выбран", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupNavigation() {
        buttonToMain.setOnClickListener(v -> {
            Intent intent = new Intent(SecondActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        buttonToThird.setOnClickListener(v -> {
            Intent intent = new Intent(SecondActivity.this, ThirdActivity.class);
            startActivity(intent);
        });
    }

    private void setupFlashlight() {
        boolean hasFlash = getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH);
        if (!hasFlash) {
            switchFlash.setEnabled(false);
            buttonFlash.setEnabled(false);
            Toast.makeText(this, "Фонарик недоступен на вашем устройстве", Toast.LENGTH_LONG).show();
            return;
        }

        cameraManager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
        try {
            cameraId = cameraManager.getCameraIdList()[0];
        } catch (CameraAccessException e) {
            e.printStackTrace();
        }

        switchFlash.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.CAMERA},
                        REQUEST_CAMERA_PERMISSION);
                switchFlash.setChecked(false);
            } else {
                toggleFlashLight(isChecked);
            }
        });

        buttonFlash.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.CAMERA},
                        REQUEST_CAMERA_PERMISSION);
            } else {
                isFlashOn = !isFlashOn;
                toggleFlashLight(isFlashOn);
                switchFlash.setChecked(isFlashOn);
            }
        });
    }

    private void toggleFlashLight(boolean enable) {
        try {
            if (cameraId != null) {
                cameraManager.setTorchMode(cameraId, enable);
                isFlashOn = enable;
                Toast.makeText(this, enable ? "Фонарик включен" : "Фонарик выключен",
                        Toast.LENGTH_SHORT).show();
            }
        } catch (CameraAccessException e) {
            e.printStackTrace();
            Toast.makeText(this, "Ошибка при управлении фонариком", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Разрешение получено", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Нет разрешения на использование камеры",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isFlashOn) {
            toggleFlashLight(false);
        }
    }
}
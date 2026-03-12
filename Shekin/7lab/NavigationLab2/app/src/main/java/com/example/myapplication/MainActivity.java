package com.example.myapplication;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

public class MainActivity extends AppCompatActivity {

    private Button buttonToSecond, buttonToThird, buttonCamera;
    private Button buttonLocationStart, buttonLocationStop;
    private TextView textViewLocationStatus, textViewLocationResult;

    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private boolean isLocationActive = false;

    private static final int REQUEST_LOCATION_PERMISSION = 101;
    private static final int REQUEST_GMS_UPDATE = 102;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupNavigation();
        setupLocation();
    }

    private void initViews() {
        buttonToSecond = findViewById(R.id.button_to_second);
        buttonToThird = findViewById(R.id.button_to_third);
        buttonCamera = findViewById(R.id.button_camera);
        buttonLocationStart = findViewById(R.id.button_location_start);
        buttonLocationStop = findViewById(R.id.button_location_stop);
        textViewLocationStatus = findViewById(R.id.textView_location_status);
        textViewLocationResult = findViewById(R.id.textView_location_result);
    }

    private void setupNavigation() {
        buttonToSecond.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SecondActivity.class);
            startActivity(intent);
        });

        buttonToThird.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ThirdActivity.class);
            startActivity(intent);
        });

        buttonCamera.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CameraActivity.class);
            startActivity(intent);
        });
    }

    private void setupLocation() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location location = locationResult.getLastLocation();
                if (location != null) {
                    displayLocation(location);
                }
            }
        };

        buttonLocationStart.setOnClickListener(v -> startLocationUpdates());
        buttonLocationStop.setOnClickListener(v -> stopLocationUpdates());

        checkGooglePlayServices();
    }

    private void checkGooglePlayServices() {
        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
        int resultCode = googleApiAvailability.isGooglePlayServicesAvailable(this);

        if (resultCode != ConnectionResult.SUCCESS) {
            if (googleApiAvailability.isUserResolvableError(resultCode)) {
                googleApiAvailability.getErrorDialog(this, resultCode, REQUEST_GMS_UPDATE).show();
            } else {
                textViewLocationStatus.setText("Google Play Services недоступны");
                buttonLocationStart.setEnabled(false);
            }
        }
    }

    private void startLocationUpdates() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_LOCATION_PERMISSION);
            return;
        }

        LocationRequest locationRequest = new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                5000
        ).setMinUpdateDistanceMeters(10).build();

        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
                .addOnSuccessListener(this, aVoid -> {
                    isLocationActive = true;
                    updateLocationUI(true);
                    Toast.makeText(this, "Геолокация запущена", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(this, e -> {
                    Toast.makeText(this, "Ошибка запуска геолокации: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
                .addOnSuccessListener(this, aVoid -> {
                    isLocationActive = false;
                    updateLocationUI(false);
                    textViewLocationResult.setText("Геолокация остановлена");
                    Toast.makeText(this, "Геолокация остановлена", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(this, e -> {
                    Toast.makeText(this, "Ошибка остановки: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void updateLocationUI(boolean isActive) {
        isLocationActive = isActive;
        textViewLocationStatus.setText(isActive ? "Геолокация: активна" : "Геолокация: не активна");
        buttonLocationStart.setEnabled(!isActive);
        buttonLocationStop.setEnabled(isActive);
    }

    private void displayLocation(Location location) {
        String latitude = String.format("%.6f", location.getLatitude());
        String longitude = String.format("%.6f", location.getLongitude());
        float accuracy = location.getAccuracy();
        long time = location.getTime();

        String locationText = String.format(
                "Широта: %s\nДолгота: %s\nТочность: %.1f м\nВремя: %s",
                latitude,
                longitude,
                accuracy,
                android.text.format.DateFormat.format("dd.MM.yyyy HH:mm:ss", time)
        );

        textViewLocationResult.setText(locationText);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startLocationUpdates();
            } else {
                Toast.makeText(this, "Разрешение на геолокацию не получено",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isLocationActive) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }
}

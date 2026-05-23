package com.example.lab4;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.location.LocationProvider;
import android.os.Bundle;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_CODE = 2024;

    private TextView latDisplay, lonDisplay;
    private RequestQueue networkQueue;
    private LocationManager tracker;

    // TODO: Mettre à jour avec votre IP locale
    private final String DATA_UPLOAD_ENDPOINT = "http://192.168.1.100/localisation/push_data.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        latDisplay = findViewById(R.id.label_latitude);
        lonDisplay = findViewById(R.id.label_longitude);
        Button viewMapButton = findViewById(R.id.button_view_map);

        networkQueue = Volley.newRequestQueue(this);
        tracker = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        viewMapButton.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, MapsActivity.class);
            startActivity(intent);
        });

        checkPermissionsAndStart();
    }

    private void checkPermissionsAndStart() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE);
        } else {
            initiateLocationTracking();
        }
    }

    @SuppressLint("MissingPermission")
    private void initiateLocationTracking() {
        tracker.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                60000,
                150,
                new LocationListener() {
                    @Override
                    public void onLocationChanged(@NonNull Location loc) {
                        double latitude = loc.getLatitude();
                        double longitude = loc.getLongitude();
                        double altitude = loc.getAltitude();
                        float precision = loc.getAccuracy();

                        latDisplay.setText("Latitude: " + latitude);
                        lonDisplay.setText("Longitude: " + longitude);

                        String feedback = String.format(
                                getString(R.string.location_info),
                                latitude, longitude, altitude, precision
                        );

                        uploadLocationToServer(latitude, longitude);
                        Toast.makeText(getApplicationContext(), feedback, Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onStatusChanged(String provider, int status, Bundle extras) {
                        String stateLabel;
                        switch (status) {
                            case LocationProvider.OUT_OF_SERVICE: stateLabel = "Indisponible"; break;
                            case LocationProvider.TEMPORARILY_UNAVAILABLE: stateLabel = "Temporairement Indisponible"; break;
                            case LocationProvider.AVAILABLE: stateLabel = "Disponible"; break;
                            default: stateLabel = "Inconnu";
                        }
                        String msg = String.format(getString(R.string.status_changed), provider, stateLabel);
                        Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onProviderEnabled(@NonNull String provider) {
                        Toast.makeText(getApplicationContext(), 
                                String.format(getString(R.string.status_enabled), provider), 
                                Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onProviderDisabled(@NonNull String provider) {
                        Toast.makeText(getApplicationContext(), 
                                String.format(getString(R.string.status_disabled), provider), 
                                Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void uploadLocationToServer(final double lat, final double lng) {
        StringRequest postRequest = new StringRequest(
                Request.Method.POST,
                DATA_UPLOAD_ENDPOINT,
                response -> {
                    // Succès silencieux
                },
                (VolleyError err) -> Toast.makeText(getApplicationContext(),
                        "Erreur Serveur: " + err.getMessage(),
                        Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> data = new HashMap<>();
                SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.FRANCE);

                data.put("latitude", String.valueOf(lat));
                data.put("longitude", String.valueOf(lng));
                data.put("date", fmt.format(new Date()));
                data.put("imei", fetchUniqueId());

                return data;
            }
        };

        networkQueue.add(postRequest);
    }

    private String fetchUniqueId() {
        String id = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        if (id == null || id.isEmpty()) {
            id = "DEVICE_ID_UNAVAILABLE";
        }
        return id;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == LOCATION_PERMISSION_CODE && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
            initiateLocationTracking();
        } else {
            Toast.makeText(this, "Accès localisation nécessaire", Toast.LENGTH_LONG).show();
        }
    }
}
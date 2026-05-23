package com.example.lab4;

import android.os.Bundle;
import android.widget.Toast;

import androidx.fragment.app.FragmentActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap googleMapInstance;
    private RequestQueue volleyQueue;

    // TODO: Mettre à jour avec votre IP locale
    private final String DATA_FETCH_ENDPOINT = "http://192.168.1.100/localisation/fetch_markers.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        volleyQueue = Volley.newRequestQueue(this);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map_fragment_container);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap map) {
        this.googleMapInstance = map;
        loadMarkersFromServer();
    }

    private void loadMarkersFromServer() {
        JsonObjectRequest fetchRequest = new JsonObjectRequest(
                Request.Method.POST,
                DATA_FETCH_ENDPOINT,
                null,
                response -> {
                    try {
                        // Le serveur renvoie un objet contenant une clé "positions"
                        JSONArray dataList = response.getJSONArray("positions");

                        for (int i = 0; i < dataList.length(); i++) {
                            JSONObject item = dataList.getJSONObject(i);

                            double lat = item.getDouble("latitude");
                            double lng = item.getDouble("longitude");
                            String timestamp = item.getString("date");

                            googleMapInstance.addMarker(new MarkerOptions()
                                    .position(new LatLng(lat, lng))
                                    .title("Date: " + timestamp));
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Erreur de parsing JSON", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Erreur de connexion : " + error.getMessage(), Toast.LENGTH_SHORT).show()
        );

        volleyQueue.add(fetchRequest);
    }
}
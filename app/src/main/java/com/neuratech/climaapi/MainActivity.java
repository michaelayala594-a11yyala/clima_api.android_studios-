package com.neuratech.climaapi;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

public class MainActivity extends AppCompatActivity {

    private TextView textViewClima;
    private MapView mapView;
    private LocationManager locationManager;
    private String ciudadActual = "Ibarra";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        Configuration.getInstance().setUserAgentValue(getPackageName());

        textViewClima = findViewById(R.id.textView);
        mapView = findViewById(R.id.mapView);

        Button btnAlertas = findViewById(R.id.btnAlertas);
        btnAlertas.setOnClickListener(v -> {
            startActivity(new Intent(this, AlertasActivity.class));
        });

        mapView.setMultiTouchControls(true);
        IMapController controller = mapView.getController();
        controller.setZoom(12);

        // Solicitar permisos
        requestPermissionsIfNeeded();

        // Iniciar GPS
        iniciarGPS();

        // Obtener clima
        obtenerClima(ciudadActual);
    }

    private void requestPermissionsIfNeeded() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 1);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2);
            }
        }
    }

    private void iniciarGPS() {

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Permiso de ubicación requerido para usar el GPS", Toast.LENGTH_SHORT).show();
            return;
        }

        try {

            locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
            locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    2000,
                    5,
                    new LocationListener() {
                        @Override
                        public void onLocationChanged(Location location) {
                            double lat = location.getLatitude();
                            double lon = location.getLongitude();
                            mostrarUbicacionActual(lat, lon);
                        }
                    }
            );
        } catch (SecurityException e) {

            Toast.makeText(this, "Acceso denegado a la ubicación", Toast.LENGTH_SHORT).show();
        }
    }

    private void mostrarUbicacionActual(double lat, double lon) {
        GeoPoint punto = new GeoPoint(lat, lon);
        mapView.getController().setCenter(punto);

        mapView.getOverlays().clear();
        Marker marker = new Marker(mapView);
        marker.setPosition(punto);
        marker.setTitle("Mi ubicación actual");
        mapView.getOverlays().add(marker);
    }

    private void obtenerClima(String ciudad) {
        this.ciudadActual = ciudad;
        String apiKey = "ad1fa58f17701b06287748a8dad36310";

        String url = "https://api.openweathermap.org/data/2.5/weather?q=" + ciudad +
                "&appid=" + apiKey + "&units=metric&lang=es";

        StringRequest req = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        JSONObject main = json.getJSONObject("main");
                        double temp = main.getDouble("temp");
                        int humedad = main.getInt("humidity");

                        JSONArray weather = json.getJSONArray("weather");
                        String descripcion = weather.getJSONObject(0).getString("description");

                        textViewClima.setText(
                                "Ciudad: " + ciudad +
                                        "\nTemperatura: " + temp + " °C" +
                                        "\nHumedad: " + humedad + "%" +
                                        "\nClima: " + descripcion
                        );

                        verificarAlertas(temp, ciudad);

                        JSONObject coord = json.getJSONObject("coord");
                        mostrarCiudad(coord.getDouble("lat"), coord.getDouble("lon"), ciudad);

                    } catch (JSONException e) {
                        textViewClima.setText("Error JSON: " + e.getMessage());
                    }
                },
                error -> textViewClima.setText("Error de red: " + error.toString())
        );

        Volley.newRequestQueue(this).add(req);
    }

    private void mostrarCiudad(double lat, double lon, String ciudad) {
        GeoPoint gp = new GeoPoint(lat, lon);
        mapView.getController().setCenter(gp);

        mapView.getOverlays().clear();
        Marker marker = new Marker(mapView);
        marker.setPosition(gp);
        marker.setTitle("Ciudad: " + ciudad);
        mapView.getOverlays().add(marker);
    }

    private void verificarAlertas(double temperaturaActual, String ciudad) {
        SharedPreferences prefs = getSharedPreferences("ALERTAS", MODE_PRIVATE);

        String tempMinStr = prefs.getString("TEMP_MIN", null);
        String tempMaxStr = prefs.getString("TEMP_MAX", null);

        double tempMin = Double.MAX_VALUE;
        double tempMax = Double.MIN_VALUE;

        if (tempMinStr != null) {
            try {
                tempMin = Double.parseDouble(tempMinStr);
            } catch (NumberFormatException e) {
                tempMin = Double.MAX_VALUE;
            }
        }

        if (tempMaxStr != null) {
            try {
                tempMax = Double.parseDouble(tempMaxStr);
            } catch (NumberFormatException e) {
                tempMax = Double.MIN_VALUE;
            }
        }

        if (tempMin == Double.MAX_VALUE && tempMax == Double.MIN_VALUE) {
            return;
        }

        boolean alerta = false;
        String titulo = "", mensaje = "";

        if (temperaturaActual < tempMin) {
            alerta = true;
            titulo = "❄️ Alerta de Frío";
            mensaje = "La temperatura en " + ciudad + " está por debajo de " + tempMin + "°C.";
        } else if (temperaturaActual > tempMax) {
            alerta = true;
            titulo = "🔥 Alerta de Calor";
            mensaje = "La temperatura en " + ciudad + " está por encima de " + tempMax + "°C.";
        }

        if (alerta) {
            mostrarNotificacion(titulo, mensaje);
        }
    }

    private void mostrarNotificacion(String titulo, String mensaje) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "CLIMA_ALERT_CHANNEL")
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(titulo)
                .setContentText(mensaje)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Clima Alertas";
            String description = "Canal para alertas de clima";
            int importance = android.app.NotificationManager.IMPORTANCE_HIGH;
            android.app.NotificationChannel channel = new android.app.NotificationChannel("CLIMA_ALERT_CHANNEL", name, importance);
            channel.setDescription(description);
            notificationManager.createNotificationChannel(channel);
        }

        notificationManager.notify(1, builder.build());
    }
}
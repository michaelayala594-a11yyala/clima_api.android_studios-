package com.neuratech.climaapi;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class AlertasActivity extends AppCompatActivity {

    private EditText etTempMin, etTempMax;
    private Button btnGuardarAlertas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alertas);

        etTempMin = findViewById(R.id.etTempMin);
        etTempMax = findViewById(R.id.etTempMax);
        btnGuardarAlertas = findViewById(R.id.btnGuardarAlertas);

        // Solicitar permiso de notificaciones
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
            }
        }

        btnGuardarAlertas.setOnClickListener(v -> guardarAlertas());
    }

    private void guardarAlertas() {
        String tempMinStr = etTempMin.getText().toString().trim();
        String tempMaxStr = etTempMax.getText().toString().trim();

        if (tempMinStr.isEmpty() || tempMaxStr.isEmpty()) {
            Toast.makeText(this, "Ingresa valores para temperatura mínima y máxima", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validar que sean números válidos
        try {
            Double.parseDouble(tempMinStr);
            Double.parseDouble(tempMaxStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Ingresa números válidos", Toast.LENGTH_SHORT).show();
            return;
        }


        getSharedPreferences("ALERTAS", MODE_PRIVATE)
                .edit()
                .putString("TEMP_MIN", tempMinStr)
                .putString("TEMP_MAX", tempMaxStr)
                .apply();

        Toast.makeText(this, "Alertas guardadas correctamente", Toast.LENGTH_SHORT).show();

        // Mostrar notificación de confirmacion
        mostrarNotificacion("Alertas guardadas", "Tu configuración de alertas ha sido guardada.");
    }

    private void mostrarNotificacion(String titulo, String mensaje) {

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {

                return;
            }
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "CLIMA_ALERT_CHANNEL")
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(titulo)
                .setContentText(mensaje)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);

        // Crear canal
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            CharSequence name = "Clima Alertas";
            String description = "Canal para alertas de clima";
            int importance = android.app.NotificationManager.IMPORTANCE_DEFAULT;
            android.app.NotificationChannel channel = new android.app.NotificationChannel("CLIMA_ALERT_CHANNEL", name, importance);
            channel.setDescription(description);
            notificationManager.createNotificationChannel(channel);
        }

        notificationManager.notify(1, builder.build());
    }
}
package com.neuratech.climaapi;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    EditText txtEmail, txtPassword;
    Button btnRegistrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        txtEmail = findViewById(R.id.txtEmail);
        txtPassword = findViewById(R.id.txtPassword);
        btnRegistrar = findViewById(R.id.btnRegistrar);

        btnRegistrar.setOnClickListener(v -> registrarUsuario());
    }

    private void registrarUsuario() {
        String email = txtEmail.getText().toString().trim();
        String pass = txtPassword.getText().toString().trim();

        if(email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_LONG).show();
            return;
        }

        String url = "http://192.168.120.111:8082/appclima/registro.php";

        StringRequest req = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        String status = json.getString("status");

                        if(status.equals("NEED_2FA")) {
                            int userId = json.getInt("user_id");
                            Intent i = new Intent(this, TwoFactorActivity.class);
                            i.putExtra("user_id", userId);
                            startActivity(i);
                            finish();
                        } else if(status.equals("EMPTY")) {
                            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_LONG).show();
                        } else if(status.equals("EXISTS")) {
                            Toast.makeText(this, "El correo ya está registrado", Toast.LENGTH_LONG).show();
                        } else {
                            String message = json.has("message") ? json.getString("message") : "Error desconocido";
                            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> Toast.makeText(this, "Error de red: " + error.toString(), Toast.LENGTH_LONG).show()
        ){
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("email", email);
                params.put("password", pass);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(req);
    }
}

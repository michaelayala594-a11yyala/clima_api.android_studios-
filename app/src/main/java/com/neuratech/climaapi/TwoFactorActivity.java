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

public class TwoFactorActivity extends AppCompatActivity {

    EditText txtCodigo;
    Button btnVerificar;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_twofactor);

        txtCodigo = findViewById(R.id.txtCodigo);
        btnVerificar = findViewById(R.id.btnVerificar);

        userId = getIntent().getIntExtra("user_id", -1);

        btnVerificar.setOnClickListener(v -> verificarCodigo());
    }

    private void verificarCodigo() {

        String codigo = txtCodigo.getText().toString();
        String url = "http://192.168.120.111:8082/appclima/verificar_2fa.php";

        StringRequest req = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);

                        if (json.getString("status").equals("OK")) {

                            startActivity(new Intent(this, MainActivity.class));
                            finish();

                        } else {
                            Toast.makeText(this, json.getString("message"), Toast.LENGTH_LONG).show();
                        }

                    } catch (Exception e) {}
                },
                error -> Toast.makeText(this, "Error: "+error.toString(), Toast.LENGTH_LONG).show()
        ){
            @Override
            protected Map<String,String> getParams() {
                Map<String,String> params = new HashMap<>();
                params.put("user_id", String.valueOf(userId));
                params.put("codigo", codigo);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(req);
    }
}

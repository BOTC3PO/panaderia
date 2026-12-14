package com.net.quaso;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class LoginActivity extends AppCompatActivity {

    private boolean modoRegistro = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText etEmail = findViewById(R.id.editTextTextEmailAddress);
        EditText etPass = findViewById(R.id.editTextTextPassword);
        EditText etPass2 = findViewById(R.id.editTextTextPassword2);
        Button btnIngresar = findViewById(R.id.button);
        Button btnRegistro = findViewById(R.id.button2);
        TextView iniciar_texto = findViewById(R.id.textView);

        Superbase.Respuesta respuesta = new Superbase.Respuesta() {
            @Override
            public void ok(String rol) {
                Class<?> destino = rol.equals("panadero") ? PanelActivity.class : ProductosActivity.class;
                startActivity(new Intent(LoginActivity.this, destino));
                finish();
            }

            @Override
            public void error(String mensaje) {
                Toast.makeText(LoginActivity.this, mensaje, Toast.LENGTH_LONG).show();
            }
        };

        // Ingresar (o Volver, si estamos en modo registro)
        btnIngresar.setOnClickListener(v -> {
            if (modoRegistro) {
                modoRegistro = false;
                etPass2.setVisibility(View.GONE);
                etPass2.setText("");
                btnIngresar.setText(R.string.login);
                btnRegistro.setText(R.string.registro);
                iniciar_texto.setText(R.string.iniciar_sesi_n);
                return;
            }
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString();
            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, R.string.completar_datos, Toast.LENGTH_SHORT).show();
                return;
            }
            Superbase.ingresar(email, pass, respuesta);
        });

        // Registrarse (el primer toque muestra el campo, el segundo crea la cuenta)
        btnRegistro.setOnClickListener(v -> {
            if (!modoRegistro) {
                modoRegistro = true;
                etPass2.setVisibility(View.VISIBLE);
                btnIngresar.setText(R.string.volver);
                btnRegistro.setText(R.string.crear_cuenta);
                iniciar_texto.setText(R.string.registro);
                return;
            }
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString();
            String pass2 = etPass2.getText().toString();
            if (email.isEmpty() || pass.length() < 6) {
                Toast.makeText(this, R.string.pass_corta, Toast.LENGTH_SHORT).show();
                return;
            }
            if (!pass.equals(pass2)) {
                Toast.makeText(this, R.string.pass_no_coinciden, Toast.LENGTH_SHORT).show();
                return;
            }
            Superbase.registrar(email, pass, respuesta);
        });
    }
}
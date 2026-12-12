package com.net.quaso;




import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.EditText;

public class LoginActivity extends AppCompatActivity {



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

        Button btnIngresar = findViewById(R.id.button);

        Button btnRegistro = findViewById(R.id.button2);

        Superbase.Respuesta respuesta = new Superbase.Respuesta() {
            @Override
            public void ok(String rol) {
                Class<?> destino = rol.equals("panadero") ? PanelActivity.class : ProductosActivity.class;
                startActivity(new Intent(LoginActivity.this, destino));
            }

            @Override
            public void error(String mensaje) {
                Toast.makeText(LoginActivity.this, mensaje, Toast.LENGTH_LONG).show();
            }
        };



        btnIngresar.setOnClickListener(v->{
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString().trim();
            if(email.isEmpty() || pass.isEmpty()){
                Toast.makeText(this,"Completá email y contraseña",Toast.LENGTH_SHORT).show();
                return;
            }
            Superbase.ingresar(email,pass,respuesta);
        });

        btnRegistro.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString().trim();
            if(email.isEmpty() || pass.length() < 6){
                Toast.makeText(this,"Email y contraseña de al menos 6 caracteres",Toast.LENGTH_SHORT).show();
                return;
            }
            Superbase.registrar(email,pass,respuesta);

        });
    }
}
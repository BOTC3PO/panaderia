package com.net.quaso;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class CarritoActivity extends AppCompatActivity {

    private TextView tvTotal, tvVacio;
    private Spinner spRetiro;
    private EditText etCliente;
    private Button btnConfirmar;
    private boolean esMostrador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_carrito);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        esMostrador = Superbase.rol.equals("panadero");

        tvTotal = findViewById(R.id.tvTotal);
        tvVacio = findViewById(R.id.tvVacio);
        spRetiro = findViewById(R.id.spRetiro);
        etCliente = findViewById(R.id.etCliente);
        btnConfirmar = findViewById(R.id.btnConfirmar);
        RecyclerView rv = findViewById(R.id.rvCarrito);

        if (esMostrador) {
            findViewById(R.id.tvRetiroLabel).setVisibility(View.GONE);
            spRetiro.setVisibility(View.GONE);
            etCliente.setVisibility(View.VISIBLE);
        }

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(new CarritoAdapter(this::actualizar));

        btnConfirmar.setOnClickListener(v -> confirmar());
        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());
        actualizar();
    }

    private void actualizar() {
        tvTotal.setText(getString(R.string.total, (int) Carrito.total()));
        boolean vacio = Carrito.items.isEmpty();
        tvVacio.setVisibility(vacio ? View.VISIBLE : View.GONE);
        btnConfirmar.setEnabled(!vacio);
    }

    private void confirmar() {
        String retiro;
        String cliente = null;
        if (esMostrador) {
            retiro = getString(R.string.mostrador);
            cliente = etCliente.getText().toString().trim();
            if (cliente.isEmpty()) {
                Toast.makeText(this, R.string.falta_cliente, Toast.LENGTH_SHORT).show();
                return;
            }
        } else {
            retiro = spRetiro.getSelectedItem().toString();
        }

        String cuerpo;
        try {
            cuerpo = Carrito.itemsJson(retiro, cliente);
        } catch (Exception e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        btnConfirmar.setEnabled(false);
        Superbase.pedir("POST", "/rest/v1/rpc/crear_pedido", cuerpo, new Superbase.Resultado() {
            @Override
            public void ok(String json) {
                Carrito.vaciar();
                Toast.makeText(CarritoActivity.this, R.string.pedido_enviado, Toast.LENGTH_SHORT).show();
                Class<?> destino = esMostrador ? PanelActivity.class : PedidosActivity.class;
                Intent i = new Intent(CarritoActivity.this, destino);
                if (esMostrador) {
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                }
                startActivity(i);
                finish();
            }

            @Override
            public void error(String mensaje) {
                btnConfirmar.setEnabled(true);
                Toast.makeText(CarritoActivity.this, mensaje, Toast.LENGTH_LONG).show();
            }
        });
    }
}
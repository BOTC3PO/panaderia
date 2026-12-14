package com.net.quaso;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class PanelActivity extends AppCompatActivity {

    private final ArrayList<Pedido> lista = new ArrayList<>();
    private PedidoAdapter adapter;
    private TextView tvSinPedidos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_panel);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.btnTarjeta).setOnClickListener(v ->
                startActivity(new Intent(this, NfcActivity.class)));

        findViewById(R.id.btnMostrador).setOnClickListener(v -> {
            Carrito.vaciar();
            Intent i = new Intent(this, ProductosActivity.class);
            i.putExtra("mostrador", true);
            startActivity(i);
        });

        tvSinPedidos = findViewById(R.id.tvSinPedidos);
        RecyclerView rv = findViewById(R.id.rvPanel);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PedidoAdapter(lista, true, this::cambiarEstado);
        rv.setAdapter(adapter);

        findViewById(R.id.btnActualizar).setOnClickListener(v -> cargarPedidos());
        findViewById(R.id.btnProductos).setOnClickListener(v ->
                startActivity(new Intent(this, ProductosActivity.class)));
        findViewById(R.id.btnCerrar).setOnClickListener(v -> {
            Superbase.cerrarSesion();
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarPedidos();
    }

    private void cargarPedidos() {
        String ruta = "/rest/v1/pedidos?select=id,estado,retiro,total,creado_en,"
                + "cliente_nombre,perfiles(email),detalle_pedido(cantidad,productos(nombre))&order=creado_en.desc";;
        Superbase.pedir("GET", ruta, null, new Superbase.Resultado() {
            @Override
            public void ok(String json) {
                try {
                    lista.clear();
                    lista.addAll(Pedido.desdeJson(json));
                    adapter.notifyDataSetChanged();
                    tvSinPedidos.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
                } catch (Exception e) {
                    Toast.makeText(PanelActivity.this, "Datos inválidos", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void error(String mensaje) {
                Toast.makeText(PanelActivity.this, mensaje, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cambiarEstado(Pedido p, String nuevoEstado) {
        String cuerpo = "{\"estado\":\"" + nuevoEstado + "\"}";
        Superbase.pedir("PATCH", "/rest/v1/pedidos?id=eq." + p.id, cuerpo, new Superbase.Resultado() {
            @Override
            public void ok(String json) {
                Toast.makeText(PanelActivity.this, R.string.estado_actualizado, Toast.LENGTH_SHORT).show();
                cargarPedidos();
            }

            @Override
            public void error(String mensaje) {
                Toast.makeText(PanelActivity.this, mensaje, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
package com.net.quaso;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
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

public class PedidosActivity extends AppCompatActivity {

    private final ArrayList<Pedido> lista = new ArrayList<>();
    private PedidoAdapter adapter;
    private TextView tvSinPedidos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_pedidos);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvSinPedidos = findViewById(R.id.tvSinPedidos);
        RecyclerView rv = findViewById(R.id.rvPedidos);
        Button btnVolver = findViewById(R.id.btnVolver);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PedidoAdapter(lista, false, null);
        rv.setAdapter(adapter);

        btnVolver.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarPedidos();
    }

    private void cargarPedidos() {
        String ruta = "/rest/v1/pedidos?select=id,estado,retiro,total,creado_en,"
                + "detalle_pedido(cantidad,productos(nombre))&order=creado_en.desc";
        Superbase.pedir("GET", ruta, null, new Superbase.Resultado() {
            @Override
            public void ok(String json) {
                try {
                    lista.clear();
                    lista.addAll(Pedido.desdeJson(json));
                    adapter.notifyDataSetChanged();
                    tvSinPedidos.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
                } catch (Exception e) {
                    Toast.makeText(PedidosActivity.this, "Datos inválidos", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void error(String mensaje) {
                Toast.makeText(PedidosActivity.this, mensaje, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
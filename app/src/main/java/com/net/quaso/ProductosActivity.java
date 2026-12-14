package com.net.quaso;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class ProductosActivity extends AppCompatActivity {

    private final ArrayList<Producto> lista = new ArrayList<>();
    private ProductoAdapter adapter;
    private Button btnCarrito;
    private boolean esPanadero;

    private boolean esGestion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_productos);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });



        esPanadero = Superbase.rol.equals("panadero");
        boolean mostrador = getIntent().getBooleanExtra("mostrador", false);
        esGestion = esPanadero && !mostrador;

        TextView tvTitulo = findViewById(R.id.tvTitulo);
        RecyclerView rv = findViewById(R.id.rvProductos);
        btnCarrito = findViewById(R.id.btnCarrito);
        Button btnPedidos = findViewById(R.id.btnPedidos);
        Button btnNuevo = findViewById(R.id.btnNuevo);
        Button btnVolver = findViewById(R.id.btnVolver);
        Button btnCerrar = findViewById(R.id.btnCerrar);

        rv.setLayoutManager(new LinearLayoutManager(this));

        if (esGestion) {
            tvTitulo.setText(R.string.gestionar_productos);
            btnCarrito.setVisibility(View.GONE);
            btnPedidos.setVisibility(View.GONE);
            btnNuevo.setVisibility(View.VISIBLE);
            btnVolver.setVisibility(View.VISIBLE);

            adapter = new ProductoAdapter(lista, getString(R.string.editar), this::mostrarFormulario);
            btnNuevo.setOnClickListener(v -> mostrarFormulario(null));
            btnVolver.setOnClickListener(v -> finish());
        } else {
            if (esPanadero) {
                tvTitulo.setText(R.string.pedido_mostrador);
                btnPedidos.setVisibility(View.GONE);
                btnVolver.setVisibility(View.VISIBLE);
                btnVolver.setOnClickListener(v -> finish());
            } else {
                btnCerrar.setVisibility(View.VISIBLE);
                btnPedidos.setOnClickListener(v -> startActivity(new Intent(this, PedidosActivity.class)));
                btnCerrar.setOnClickListener(v -> {
                    Superbase.cerrarSesion();
                    Carrito.vaciar();
                    Intent i = new Intent(this, LoginActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                });
            }

            adapter = new ProductoAdapter(lista, getString(R.string.agregar), p -> {
                Carrito.agregar(p);
                actualizarBotonCarrito();
                Toast.makeText(this, p.nombre + " agregado", Toast.LENGTH_SHORT).show();
            });
            btnCarrito.setOnClickListener(v -> startActivity(new Intent(this, CarritoActivity.class)));
        }
        rv.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!esPanadero) actualizarBotonCarrito();
        cargarProductos();
    }

    private void actualizarBotonCarrito() {
        btnCarrito.setText(getString(R.string.ver_carrito) + " (" + Carrito.cantidadTotal() + ")");
    }

    private void cargarProductos() {
        Superbase.pedir("GET", "/rest/v1/productos?select=*&activo=eq.true&order=nombre", null,
                new Superbase.Resultado() {
                    @Override
                    public void ok(String json) {
                        try {
                            JSONArray arr = new JSONArray(json);
                            lista.clear();
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject o = arr.getJSONObject(i);
                                lista.add(new Producto(
                                        o.getLong("id"),
                                        o.getString("nombre"),
                                        o.optString("descripcion", ""),
                                        o.getDouble("precio"),
                                        o.getString("unidad"),
                                        o.getInt("stock"),
                                        o.optString("imagen", "")));
                            }
                            adapter.notifyDataSetChanged();
                        } catch (Exception e) {
                            Toast.makeText(ProductosActivity.this, "Datos inválidos", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void error(String mensaje) {
                        Toast.makeText(ProductosActivity.this, mensaje, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Formulario para crear (p == null) o editar un producto
    private void mostrarFormulario(Producto p) {
        View vista = getLayoutInflater().inflate(R.layout.dialog_producto, null);
        EditText etNombre = vista.findViewById(R.id.etNombre);
        EditText etDescripcion = vista.findViewById(R.id.etDescripcion);
        EditText etPrecio = vista.findViewById(R.id.etPrecio);
        EditText etStock = vista.findViewById(R.id.etStock);
        EditText etImagen = vista.findViewById(R.id.etImagen);

        if (p != null) {
            etNombre.setText(p.nombre);
            etDescripcion.setText(p.descripcion);
            etPrecio.setText(String.valueOf((int) p.precio));
            etStock.setText(String.valueOf(p.stock));
            etImagen.setText(p.imagen);
        }

        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle(p == null ? R.string.nuevo_producto : R.string.editar_producto)
                .setView(vista)
                .setPositiveButton(R.string.guardar, (d, w) -> guardar(p,
                        etNombre.getText().toString().trim(),
                        etDescripcion.getText().toString().trim(),
                        etPrecio.getText().toString().trim(),
                        etStock.getText().toString().trim(),
                        etImagen.getText().toString().trim()))
                .setNegativeButton(R.string.cancelar, null);
        if (p != null) {
            b.setNeutralButton(R.string.quitar, (d, w) -> quitar(p));
        }
        b.show();
    }

    private void guardar(Producto p, String nombre, String desc, String precio, String stock, String imagen) {
        try {
            if (nombre.isEmpty()) throw new NumberFormatException();
            JSONObject o = new JSONObject();
            o.put("nombre", nombre);
            o.put("descripcion", desc);
            o.put("precio", Double.parseDouble(precio));
            o.put("stock", Integer.parseInt(stock));
            o.put("imagen", imagen);

            String metodo = (p == null) ? "POST" : "PATCH";
            String ruta = (p == null) ? "/rest/v1/productos" : "/rest/v1/productos?id=eq." + p.id;

            Superbase.pedir(metodo, ruta, o.toString(), new Superbase.Resultado() {
                @Override
                public void ok(String json) {
                    Toast.makeText(ProductosActivity.this, R.string.producto_guardado, Toast.LENGTH_SHORT).show();
                    cargarProductos();
                }

                @Override
                public void error(String mensaje) {
                    Toast.makeText(ProductosActivity.this, mensaje, Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            Toast.makeText(this, R.string.revisar_datos, Toast.LENGTH_SHORT).show();
        }
    }

    // No se borra: se marca como inactivo para no romper pedidos viejos
    private void quitar(Producto p) {
        Superbase.pedir("PATCH", "/rest/v1/productos?id=eq." + p.id, "{\"activo\":false}",
                new Superbase.Resultado() {
                    @Override
                    public void ok(String json) {
                        cargarProductos();
                    }

                    @Override
                    public void error(String mensaje) {
                        Toast.makeText(ProductosActivity.this, mensaje, Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
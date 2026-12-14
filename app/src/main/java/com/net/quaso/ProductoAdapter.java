package com.net.quaso;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.Fila> {

    public interface Accion {
        void alTocar(Producto p);
    }

    private final ArrayList<Producto> lista;
    private final String textoBoton;
    private final Accion accion;

    public ProductoAdapter(ArrayList<Producto> lista, String textoBoton, Accion accion) {
        this.lista = lista;
        this.textoBoton = textoBoton;
        this.accion = accion;
    }

    static class Fila extends RecyclerView.ViewHolder {
        ImageView foto;
        TextView nombre, descripcion, precio, stock;
        Button boton;

        Fila(View v) {
            super(v);
            foto = v.findViewById(R.id.ivFoto);
            nombre = v.findViewById(R.id.tvNombre);
            descripcion = v.findViewById(R.id.tvDescripcion);
            precio = v.findViewById(R.id.tvPrecio);
            stock = v.findViewById(R.id.tvStock);
            boton = v.findViewById(R.id.btnAccion);
        }
    }

    @NonNull
    @Override
    public Fila onCreateViewHolder(@NonNull ViewGroup parent, int tipo) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto, parent, false);
        return new Fila(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Fila f, int pos) {
        Producto p = lista.get(pos);

        int idFoto = f.itemView.getResources().getIdentifier(
                p.imagen, "drawable", f.itemView.getContext().getPackageName());
        if (idFoto != 0) f.foto.setImageResource(idFoto);

        f.nombre.setText(p.nombre);
        f.descripcion.setText(p.descripcion);
        f.precio.setText("$" + (int) p.precio + " / " + p.unidad);
        f.stock.setText("Stock: " + p.stock);
        f.boton.setText(textoBoton);
        f.boton.setEnabled(p.stock > 0 || !textoBoton.equals(f.itemView.getContext().getString(R.string.agregar)));
        f.boton.setOnClickListener(v -> accion.alTocar(p));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }
}
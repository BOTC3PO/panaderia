package com.net.quaso;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.Fila> {

    public interface Cambio {
        void alCambiar();
    }

    private final Cambio cambio;

    public CarritoAdapter(Cambio cambio) {
        this.cambio = cambio;
    }

    static class Fila extends RecyclerView.ViewHolder {
        TextView nombre, subtotal, cantidad;
        Button menos, mas;

        Fila(View v) {
            super(v);
            nombre = v.findViewById(R.id.tvNombre);
            subtotal = v.findViewById(R.id.tvSubtotal);
            cantidad = v.findViewById(R.id.tvCantidad);
            menos = v.findViewById(R.id.btnMenos);
            mas = v.findViewById(R.id.btnMas);
        }
    }

    @NonNull
    @Override
    public Fila onCreateViewHolder(@NonNull ViewGroup parent, int tipo) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_carrito, parent, false);
        return new Fila(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Fila f, int pos) {
        ItemCarrito item = Carrito.items.get(pos);
        f.nombre.setText(item.producto.nombre);
        f.cantidad.setText(String.valueOf(item.cantidad));
        f.subtotal.setText("$" + (int) (item.producto.precio * item.cantidad));

        f.mas.setOnClickListener(v -> {
            if (item.cantidad < item.producto.stock) {
                item.cantidad++;
                notifyDataSetChanged();
                cambio.alCambiar();
            }
        });

        f.menos.setOnClickListener(v -> {
            item.cantidad--;
            if (item.cantidad <= 0) Carrito.items.remove(item);
            notifyDataSetChanged();
            cambio.alCambiar();
        });
    }

    @Override
    public int getItemCount() {
        return Carrito.items.size();
    }
}
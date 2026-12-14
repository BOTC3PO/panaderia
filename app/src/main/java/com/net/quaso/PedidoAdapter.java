package com.net.quaso;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class PedidoAdapter extends RecyclerView.Adapter<PedidoAdapter.Fila> {

    public interface Accion {
        void pasarA(Pedido p, String nuevoEstado);
    }

    private final ArrayList<Pedido> lista;
    private final boolean modoPanel;
    private final Accion accion;

    public PedidoAdapter(ArrayList<Pedido> lista, boolean modoPanel, Accion accion) {
        this.lista = lista;
        this.modoPanel = modoPanel;
        this.accion = accion;
    }

    static class Fila extends RecyclerView.ViewHolder {
        TextView numero, estado, cliente, detalle, retiro, total;
        Button boton;

        Fila(View v) {
            super(v);
            numero = v.findViewById(R.id.tvNumero);
            estado = v.findViewById(R.id.tvEstado);
            cliente = v.findViewById(R.id.tvCliente);
            detalle = v.findViewById(R.id.tvDetalle);
            retiro = v.findViewById(R.id.tvRetiro);
            total = v.findViewById(R.id.tvTotal);
            boton = v.findViewById(R.id.btnEstado);
        }
    }

    @NonNull
    @Override
    public Fila onCreateViewHolder(@NonNull ViewGroup parent, int tipo) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pedido, parent, false);
        return new Fila(v);
    }

    private int textoEstado(String estado) {
        switch (estado) {
            case "en_preparacion": return R.string.estado_preparacion;
            case "listo": return R.string.estado_listo;
            case "entregado": return R.string.estado_entregado;
            case "cancelado": return R.string.estado_cancelado;
            default: return R.string.estado_pendiente;
        }
    }

    private int colorEstado(String estado) {
        switch (estado) {
            case "en_preparacion": return R.color.estado_preparacion;
            case "listo": return R.color.estado_listo;
            case "entregado": return R.color.estado_entregado;
            case "cancelado": return R.color.estado_cancelado;
            default: return R.color.estado_pendiente;
        }
    }

    @Override
    public void onBindViewHolder(@NonNull Fila f, int pos) {
        Pedido p = lista.get(pos);
        Context c = f.itemView.getContext();

        f.numero.setText(c.getString(R.string.pedido_numero, (int) p.id));
        f.estado.setText(textoEstado(p.estado));
        f.estado.setTextColor(ContextCompat.getColor(c, colorEstado(p.estado)));
        f.detalle.setText(p.detalle);
        f.retiro.setText(c.getString(R.string.retiro_fmt, p.retiro));
        f.total.setText(c.getString(R.string.total, (int) p.total));

        if (modoPanel) {
            f.cliente.setVisibility(View.VISIBLE);
            f.cliente.setText(p.cliente);

            String siguiente = p.siguienteEstado();
            if (siguiente == null) {
                f.boton.setVisibility(View.GONE);
            } else {
                f.boton.setVisibility(View.VISIBLE);
                f.boton.setText(c.getString(R.string.pasar_a, c.getString(textoEstado(siguiente))));
                f.boton.setOnClickListener(v -> accion.pasarA(p, siguiente));
            }
        }
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }
}
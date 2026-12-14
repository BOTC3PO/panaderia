package com.net.quaso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;

public class Pedido {
    public long id;
    public String estado;
    public String retiro;
    public double total;
    public String cliente;
    public String detalle;

    public Pedido(long id, String estado, String retiro, double total, String cliente, String detalle) {
        this.id = id;
        this.estado = estado;
        this.retiro = retiro;
        this.total = total;
        this.cliente = cliente;
        this.detalle = detalle;
    }

    public String siguienteEstado() {
        switch (estado) {
            case "pendiente": return "en_preparacion";
            case "en_preparacion": return "listo";
            case "listo": return "entregado";
            default: return null;
        }
    }

    public static ArrayList<Pedido> desdeJson(String json) throws JSONException {
        ArrayList<Pedido> lista = new ArrayList<>();
        JSONArray arr = new JSONArray(json);
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.getJSONObject(i);

            StringBuilder det = new StringBuilder();
            JSONArray items = o.optJSONArray("detalle_pedido");
            if (items != null) {
                for (int j = 0; j < items.length(); j++) {
                    JSONObject it = items.getJSONObject(j);
                    JSONObject prod = it.optJSONObject("productos");
                    String nombre = prod != null ? prod.optString("nombre", "") : "";
                    if (j > 0) det.append(", ");
                    det.append(it.getInt("cantidad")).append(" x ").append(nombre);
                }
            }

            JSONObject perfil = o.optJSONObject("perfiles");
            String cliente = perfil != null ? perfil.optString("email", "") : "";
            if (!o.isNull("cliente_nombre")) {
                cliente = o.getString("cliente_nombre");
            }

            lista.add(new Pedido(
                    o.getLong("id"),
                    o.getString("estado"),
                    o.optString("retiro", ""),
                    o.getDouble("total"),
                    cliente,
                    det.toString()));
        }
        return lista;
    }
}
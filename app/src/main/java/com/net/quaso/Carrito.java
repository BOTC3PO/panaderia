package com.net.quaso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
public class Carrito {
    public static final ArrayList<ItemCarrito> items = new ArrayList<>();

    public static void agregar(Producto p) {
        for (ItemCarrito i : items) {
            if (i.producto.id == p.id) {
                if (i.cantidad < p.stock) i.cantidad++;
                return;
            }
        }
        items.add(new ItemCarrito(p, 1));
    }

    public static double total() {
        double t = 0;
        for (ItemCarrito i : items) t += i.producto.precio * i.cantidad;
        return t;
    }

    public static int cantidadTotal() {
        int c = 0;
        for (ItemCarrito i : items) c += i.cantidad;
        return c;
    }

    public static void vaciar() {
        items.clear();
    }

    public static String itemsJson(String retiro, String cliente) throws JSONException {
        JSONArray arr = new JSONArray();
        for (ItemCarrito i : items) {
            JSONObject o = new JSONObject();
            o.put("producto_id", i.producto.id);
            o.put("cantidad", i.cantidad);
            arr.put(o);
        }
        JSONObject cuerpo = new JSONObject();
        cuerpo.put("p_retiro", retiro);
        cuerpo.put("p_items", arr);
        if (cliente != null && !cliente.isEmpty()) cuerpo.put("p_cliente", cliente);
        return cuerpo.toString();
    }
}

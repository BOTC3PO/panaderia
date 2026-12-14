package com.net.quaso;

public class Producto {
    public long id;
    public String nombre;
    public String descripcion;
    public double precio;
    public String unidad;
    public int stock;
    public String imagen;

    public Producto(long id, String nombre, String descripcion, double precio,
                    String unidad, int stock, String imagen) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.unidad = unidad;
        this.stock = stock;
        this.imagen = imagen;
    }
}

package com.mycompany.finanzas;

public class EntidadMovimiento {

    int    id;
    String descripcion;
    double monto;
    String tipo;        // "ingreso" o "gasto"
    String categoria;
    String fecha;

    public int    getId()                    { return id; }
    public void   setId(int id)              { this.id = id; }

    public String getDescripcion()           { return descripcion; }
    public void   setDescripcion(String d)   { this.descripcion = d; }

    public double getMonto()                 { return monto; }
    public void   setMonto(double m)         { this.monto = m; }

    public String getTipo()                  { return tipo; }
    public void   setTipo(String t)          { this.tipo = t; }

    public String getCategoria()             { return categoria; }
    public void   setCategoria(String c)     { this.categoria = c; }

    public String getFecha()                 { return fecha; }
    public void   setFecha(String f)         { this.fecha = f; }
}

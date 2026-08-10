package com.tareas;

import com.estado_tareas.estados;
import com.prioridades.prioridad;
import com.usuario.usuario;

public class tareas {

    private final int id;
    private String titulo;
    private String descripcion;
    private prioridad prioridad;
    private estados estado;
    private usuario asignado; // ← corregido: guarda el objeto usuario, no un String

    public tareas(int id, String titulo, String descripcion, prioridad prioridad) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.prioridad = prioridad;
        this.estado = estados.POR_REALIZAR;
        this.asignado = null;
    }

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public prioridad getPrioridad() {
        return prioridad;
    }

    public estados getEstado() {
        return estado;
    }

    public void setEstado(estados estado) {
        this.estado = estado;
    }

    public usuario getAsignado() {
        return asignado;
    }

    public void setAsignado(usuario asignado) {
        this.asignado = asignado;
    }

    @Override
    public String toString() {
        String asignadoStr = (asignado != null) ? asignado.getNombre() : "Sin asignar";
        return String.format("#%d | %-25s | Prioridad: %-6s | Estado: %-13s | Asignado a: %s",
                id, titulo, prioridad, estado, asignadoStr);
    }
}
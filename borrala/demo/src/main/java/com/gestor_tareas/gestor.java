package com.gestor_tareas;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.estado_tareas.estados;
import com.prioridades.prioridad;
import com.tareas.tareas;
import com.usuario.usuario;

public class gestor {

    private final List<tareas> tareas = new ArrayList<>();
    private final List<usuario> usuarios = new ArrayList<>();
    private int contadorTareaId = 1;
    private int contadorUsuarioId = 1;

    // ---------- Usuarios ----------

    public usuario crearUsuario(String nombre) {
        usuario usuario = new usuario(contadorUsuarioId++, nombre);
        usuarios.add(usuario);
        return usuario;
    }

    public List<usuario> getUsuarios() {
        return usuarios;
    }

    public usuario buscarUsuarioPorId(int id) {
        return usuarios.stream()
                .filter(u -> u.getId() == id)
                .findFirst()
                .orElse(null);
    }

    // ---------- Tareas ----------

    public tareas crearTarea(String titulo, String descripcion, prioridad prioridad) {
        tareas tarea = new tareas(contadorTareaId++, titulo, descripcion, prioridad);
        tareas.add(tarea);
        return tarea;
    }

    public List<tareas> getTareas() {
        return tareas;
    }

    public tareas buscarTareaPorId(int id) {
        return tareas.stream()
                .filter(t -> t.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public boolean asignarTarea(int idTarea, int idUsuario) {
        tareas tarea = buscarTareaPorId(idTarea);
        usuario usuario = buscarUsuarioPorId(idUsuario);
        if (tarea == null || usuario == null) {
            return false;
        }
        tarea.setAsignado(usuario); // ← corregido: se guarda el objeto completo
        return true;
    }

    public boolean cambiarEstado(int idTarea, estados nuevoEstado) {
        tareas tarea = buscarTareaPorId(idTarea);
        if (tarea == null) {
            return false;
        }
        tarea.setEstado(nuevoEstado);
        return true;
    }

    // ---------- Consultas / filtros ----------

    public List<tareas> tareasPorUsuario(int idUsuario) {
        return tareas.stream()
                .filter(t -> t.getAsignado() != null && t.getAsignado().getId() == idUsuario)
                .collect(Collectors.toList());
    }

    public List<tareas> tareasPorUsuarioOrdenadasPorPrioridad(int idUsuario) {
        return tareas.stream()
                .filter(t -> t.getAsignado() != null && t.getAsignado().getId() == idUsuario)
                .sorted((t1, t2) -> t1.getPrioridad().compareTo(t2.getPrioridad()))
                .collect(Collectors.toList());
    }

    public List<tareas> tareasPorEstado(estados estado) {
        return tareas.stream()
                .filter(t -> t.getEstado() == estado)
                .collect(Collectors.toList());
    }

    public List<tareas> tareasPorPrioridad(prioridad prioridad) {
        return tareas.stream()
                .filter(t -> t.getPrioridad() == prioridad)
                .collect(Collectors.toList());
    }
}
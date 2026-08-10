package com.main;

import java.awt.Dimension;
import java.awt.Font;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.UIManager;

import com.estado_tareas.estados;
import com.gestor_tareas.gestor;
import com.prioridades.prioridad;
import com.tareas.tareas;
import com.usuario.usuario;

public class main {

    private static final gestor gestor = new gestor();

    public static void main(String[] args) {
        // Para que los diálogos usen el look and feel del sistema operativo
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Si falla, seguimos con el look and feel por defecto
        }

        datosDePrueba(); // opcional: precarga algo de info para probar rápido

        int opcion;
        do {
            opcion = mostrarMenu();
            switch (opcion) {
                case 1 -> crearUsuario();
                case 2 -> crearTarea();
                case 3 -> asignarTarea();
                case 4 -> cambiarEstadoTarea();
                case 5 -> verTareasDeUsuario();
                case 6 -> verTablero();
                case 7 -> JOptionPane.showMessageDialog(null, "¡Hasta luego!");
                default -> JOptionPane.showMessageDialog(null, "Opción no válida.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } while (opcion != 7);
    }

    // ---------- menú principal ----------

    private static int mostrarMenu() {
        String[] opciones = {
                "1. Crear usuario",
                "2. Crear tarea",
                "3. Asignar tarea a un usuario",
                "4. Cambiar estado de una tarea",
                "5. Ver tareas de un usuario (por prioridad)",
                "6. Ver tablero (tareas por estado)",
                "7. Salir"
        };
        String seleccion = (String) JOptionPane.showInputDialog(
                null,
                "Selecciona una opción:",
                "GESTOR DE TAREAS - MENÚ",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );
        // Si el usuario cierra el diálogo (Cancelar / X), salimos del programa
        if (seleccion == null) {
            return 7;
        }
        return Integer.parseInt(seleccion.substring(0, 1));
    }

    // ---------- acciones ----------

    private static void crearUsuario() {
        String nombre = JOptionPane.showInputDialog(null, "Nombre del usuario:", "Crear usuario", JOptionPane.PLAIN_MESSAGE);
        if (nombre == null || nombre.isBlank()) {
            return;
        }
        usuario u = gestor.crearUsuario(nombre);
        JOptionPane.showMessageDialog(null, "Usuario creado: " + u);
    }

    private static void crearTarea() {
        String titulo = JOptionPane.showInputDialog(null, "Título de la tarea:", "Crear tarea", JOptionPane.PLAIN_MESSAGE);
        if (titulo == null || titulo.isBlank()) {
            return;
        }
        String descripcion = JOptionPane.showInputDialog(null, "Descripción:", "Crear tarea", JOptionPane.PLAIN_MESSAGE);
        if (descripcion == null) {
            descripcion = "";
        }
        prioridad prioridad = leerprioridad();
        if (prioridad == null) {
            return;
        }
        tareas t = gestor.crearTarea(titulo, descripcion, prioridad);
        JOptionPane.showMessageDialog(null, "Tarea creada:\n" + t);
    }

    private static void asignarTarea() {
        if (gestor.getTareas().isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay tareas registradas.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        tareas tarea = elegirTarea("Selecciona la tarea a asignar:");
        if (tarea == null) {
            return;
        }

        if (gestor.getUsuarios().isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay usuarios registrados.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        usuario usuario = elegirUsuario("Selecciona el usuario:");
        if (usuario == null) {
            return;
        }

        boolean ok = gestor.asignarTarea(tarea.getId(), usuario.getId());
        mostrarResultado(ok, "Tarea asignada correctamente.", "No se encontró la tarea o el usuario.");
    }

    private static void cambiarEstadoTarea() {
        if (gestor.getTareas().isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay tareas registradas.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        tareas tarea = elegirTarea("Selecciona la tarea:");
        if (tarea == null) {
            return;
        }

        String[] opciones = {"Por realizar", "En proceso", "Finalizada"};
        String seleccion = (String) JOptionPane.showInputDialog(
                null,
                "Nuevo estado:",
                "Cambiar estado",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );
        if (seleccion == null) {
            return;
        }

        estados estado = switch (seleccion) {
            case "Por realizar" -> estados.POR_REALIZAR;
            case "En proceso" -> estados.EN_PROCESO;
            case "Finalizada" -> estados.FINALIZADA;
            default -> null;
        };

        boolean ok = gestor.cambiarEstado(tarea.getId(), estado);
        mostrarResultado(ok, "Estado actualizado.", "No se encontró la tarea.");
    }

    private static void verTareasDeUsuario() {
        if (gestor.getUsuarios().isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay usuarios registrados.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        usuario usuario = elegirUsuario("Selecciona el usuario:");
        if (usuario == null) {
            return;
        }

        List<tareas> tareas = gestor.tareasPorUsuarioOrdenadasPorPrioridad(usuario.getId());
        if (tareas.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Este usuario no tiene tareas asignadas.");
            return;
        }
        StringBuilder sb = new StringBuilder("--- Tareas de " + usuario.getNombre() + " (ordenadas por prioridad) ---\n\n");
        tareas.forEach(t -> sb.append(t).append("\n"));
        mostrarTexto(sb.toString(), "Tareas asignadas");
    }

    private static void verTablero() {
        StringBuilder sb = new StringBuilder();
        for (estados estado : estados.values()) {
            sb.append("=== ").append(estado).append(" ===\n");
            List<tareas> tareas = gestor.tareasPorEstado(estado);
            if (tareas.isEmpty()) {
                sb.append("(sin tareas)\n");
            } else {
                tareas.forEach(t -> sb.append(t).append("\n"));
            }
            sb.append("\n");
        }
        mostrarTexto(sb.toString(), "Tablero de tareas");
    }

    // ---------- utilidades de entrada ----------

    private static prioridad leerprioridad() {
        String[] opciones = {"Alta", "Media", "Baja"};
        String seleccion = (String) JOptionPane.showInputDialog(
                null,
                "Prioridad:",
                "Crear tarea",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );
        if (seleccion == null) {
            return null;
        }
        return switch (seleccion) {
            case "Alta" -> prioridad.ALTA;
            case "Media" -> prioridad.MEDIA;
            default -> prioridad.BAJA;
        };
    }

    private static tareas elegirTarea(String mensaje) {
        List<tareas> lista = gestor.getTareas();
        String[] opciones = lista.stream()
                .map(t -> "#" + t.getId() + " - " + t.getTitulo())
                .toArray(String[]::new);
        String seleccion = (String) JOptionPane.showInputDialog(
                null, mensaje, "Seleccionar tarea",
                JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]
        );
        if (seleccion == null) {
            return null;
        }
        int id = Integer.parseInt(seleccion.substring(1, seleccion.indexOf(" -")));
        return gestor.buscarTareaPorId(id);
    }

    private static usuario elegirUsuario(String mensaje) {
        List<usuario> lista = gestor.getUsuarios();
        String[] opciones = lista.stream()
                .map(u -> "[" + u.getId() + "] " + u.getNombre())
                .toArray(String[]::new);
        String seleccion = (String) JOptionPane.showInputDialog(
                null, mensaje, "Seleccionar usuario",
                JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]
        );
        if (seleccion == null) {
            return null;
        }
        int id = Integer.parseInt(seleccion.substring(1, seleccion.indexOf("]")));
        return gestor.buscarUsuarioPorId(id);
    }

    private static void mostrarResultado(boolean ok, String mensajeOk, String mensajeError) {
        if (ok) {
            JOptionPane.showMessageDialog(null, mensajeOk);
        } else {
            JOptionPane.showMessageDialog(null, mensajeError, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void mostrarTexto(String texto, String titulo) {
        JTextArea area = new JTextArea(texto);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(650, 400));
        JOptionPane.showMessageDialog(null, scroll, titulo, JOptionPane.PLAIN_MESSAGE);
    }

    // ---------- datos iniciales de prueba ----------

    private static void datosDePrueba() {
        usuario ana = gestor.crearUsuario("Ana");
        usuario luis = gestor.crearUsuario("Luis");
        tareas t1 = gestor.crearTarea("Diseñar base de datos", "Modelo entidad-relación", prioridad.ALTA);
        tareas t2 = gestor.crearTarea("Maquetar login", "HTML/CSS de la vista de login", prioridad.MEDIA);
        gestor.asignarTarea(t1.getId(), ana.getId());
        gestor.asignarTarea(t2.getId(), luis.getId());
        gestor.cambiarEstado(t1.getId(), estados.EN_PROCESO);
    }
}
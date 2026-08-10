package com.main;

import java.util.List;
import java.util.Scanner;

import com.estado_tareas.estados;
import com.gestor_tareas.gestor;
import com.prioridades.prioridad;
import com.tareas.tareas;
import com.usuario.usuario;

public class main {

    private static final Scanner sc = new Scanner(System.in);
    private static final gestor gestor = new gestor();

    public static void main(String[] args) {
        datosDePrueba(); // opcional: precarga algo de info para probar rápido
        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Elige una opción: ");
            switch (opcion) {
                case 1 -> crearUsuario();
                case 2 -> crearTarea();
                case 3 -> asignarTarea();
                case 4 -> cambiarEstadoTarea();
                case 5 -> verTareasDeUsuario();
                case 6 -> verTablero();
                case 7 -> System.out.println("¡Hasta luego!");
                default -> System.out.println("Opción no válida.\n");
            }
        } while (opcion != 7);
    }

    private static void mostrarMenu() {
        System.out.println("=========================================");
        System.out.println("        GESTOR DE TAREAS - MENÚ");
        System.out.println("=========================================");
        System.out.println("1. Crear usuario");
        System.out.println("2. Crear tarea");
        System.out.println("3. Asignar tarea a un usuario");
        System.out.println("4. Cambiar estado de una tarea");
        System.out.println("5. Ver tareas de un usuario (por prioridad)");
        System.out.println("6. Ver tablero (tareas por estado)");
        System.out.println("7. Salir");
    }

    private static void crearUsuario() {
        System.out.print("Nombre del usuario: ");
        String nombre = sc.nextLine();
        usuario u = gestor.crearUsuario(nombre);
        System.out.println("Usuario creado: " + u + "\n");
    }

    private static void crearTarea() {
        System.out.print("Título de la tarea: ");
        String titulo = sc.nextLine();
        System.out.print("Descripción: ");
        String descripcion = sc.nextLine();
        prioridad prioridad = leerprioridad();
        tareas t = gestor.crearTarea(titulo, descripcion, prioridad);
        System.out.println("Tarea creada: " + t + "\n");
    }

    private static void asignarTarea() {
        listarTareasResumen();
        int idTarea = leerEntero("ID de la tarea a asignar: ");
        listarUsuarios();
        int idUsuario = leerEntero("ID del usuario: ");
        boolean ok = gestor.asignarTarea(idTarea, idUsuario);
        System.out.println(ok ? "Tarea asignada correctamente.\n" : "No se encontró la tarea o el usuario.\n");
    }

    private static void cambiarEstadoTarea() {
        listarTareasResumen();
        int idTarea = leerEntero("ID de la tarea: ");
        System.out.println("Nuevo estado: 1. Por realizar  2. En proceso  3. Finalizada");
        int op = leerEntero("Opción: ");
        estados estado = switch (op) {
            case 1 -> estados.POR_REALIZAR;
            case 2 -> estados.EN_PROCESO;
            case 3 -> estados.FINALIZADA;
            default -> null;
        };
        if (estado == null) {
            System.out.println("Opción inválida.\n");
            return;
        }
        boolean ok = gestor.cambiarEstado(idTarea, estado);
        System.out.println(ok ? "Estado actualizado.\n" : "No se encontró la tarea.\n");
    }

    private static void verTareasDeUsuario() {
        listarUsuarios();
        int idUsuario = leerEntero("ID del usuario: ");
        List<tareas> tareas = gestor.tareasPorUsuarioOrdenadasPorPrioridad(idUsuario);
        if (tareas.isEmpty()) {
            System.out.println("Este usuario no tiene tareas asignadas.\n");
            return;
        }
        System.out.println("--- Tareas asignadas (ordenadas por prioridad) ---");
        tareas.forEach(System.out::println);
        System.out.println();
    }

    private static void verTablero() {
        for (estados estado : estados.values()) {
            System.out.println("=== " + estado + " ===");
            List<tareas> tareas = gestor.tareasPorEstado(estado);
            if (tareas.isEmpty()) {
                System.out.println("(sin tareas)");
            } else {
                tareas.forEach(System.out::println);
            }
            System.out.println();
        }
    }

    // ---------- utilidades de entrada ----------

    private static prioridad leerprioridad() {
        System.out.println("Prioridad: 1. Alta  2. Media  3. Baja");
        int op = leerEntero("Opción: ");
        return switch (op) {
            case 1 -> prioridad.ALTA;
            case 2 -> prioridad.MEDIA;
            default -> prioridad.BAJA;
        };
    }

    private static int leerEntero(String mensaje) {
        System.out.print(mensaje);
        while (!sc.hasNextInt()) {
            System.out.print("Ingresa un número válido: ");
            sc.next();
        }
        int valor = sc.nextInt();
        sc.nextLine(); // limpiar salto de línea pendiente
        return valor;
    }

    private static void listarUsuarios() {
        System.out.println("--- Usuarios ---");
        gestor.getUsuarios().forEach(System.out::println);
    }

    private static void listarTareasResumen() {
        System.out.println("--- Tareas ---");
        gestor.getTareas().forEach(System.out::println);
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
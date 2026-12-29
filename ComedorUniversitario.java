package Ejercicio;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

public class ComedorUniversitario {

    private static final String FACULTAD = "Facultad de Ingenieria Electronica - Sistemas";
    private static final String ESCUELA = "Escuela Profesional de Sistemas";
    private static final String[] SERVICIOS = {"Desayuno", "Almuerzo", "Cena"};
    private static final LocalTime[] INICIO = {LocalTime.of(6, 30), LocalTime.of(12, 0), LocalTime.of(18, 0)};
    private static final LocalTime[] FIN = {LocalTime.of(8, 0), LocalTime.of(14, 30), LocalTime.of(19, 30)};
    private static final String[] HORARIOS = {"6:30 am - 8:00 am", "12:00 pm - 2:30 pm", "6:00 pm - 7:30 pm"};

    private static final Path F_ESTUDIANTES = Paths.get("estudiantes.txt");
    private static final Path F_CONSUMOS = Paths.get("consumos.txt");

    private static final Scanner sc = new Scanner(System.in);
  
    private static final Map<String, String> estudiantes = new LinkedHashMap<>();
   
    private static final List<String> raciones = new ArrayList<>();

    public static void main(String[] args) {
        try {
            cargar();
            String opcion;
            do {
                System.out.println("\n===== CONTROL DE COMEDOR UNIVERSITARIO =====");
                System.out.println(FACULTAD);
                System.out.println(ESCUELA);
                mostrarHorarios();
                System.out.println("1. Registrar estudiante");
                System.out.println("2. Entregar racion");
                System.out.println("3. Listar estudiantes");
                System.out.println("4. Eliminar estudiante");
                System.out.println("5. Reporte del dia");
                System.out.println("6. Simulacion automatica");
                System.out.println("0. Salir");
                opcion = pedirTexto("Opcion: ");

                switch (opcion) {
                    case "1": registrar(); break;
                    case "2": entregarRacion(); break;
                    case "3": listar(); break;
                    case "4": eliminar(); break;
                    case "5": reporte(); break;
                    case "6": simular(); break;
                    case "0": System.out.println("Hasta luego."); break;
                    default: System.out.println("Opcion no valida.");
                }
            } while (!opcion.equals("0"));
        } catch (IOException e) {
            System.out.println("Error con los ficheros: " + e.getMessage());
        }
    }

 
    private static void cargar() throws IOException {
        if (Files.exists(F_ESTUDIANTES)) {
            for (String linea : Files.readAllLines(F_ESTUDIANTES, StandardCharsets.UTF_8)) {
                String[] p = linea.split(";");
                estudiantes.put(p[0], p[1]);
            }
        }
        if (Files.exists(F_CONSUMOS)) {
            for (String linea : Files.readAllLines(F_CONSUMOS, StandardCharsets.UTF_8)) {
                String[] p = linea.split(";");
                raciones.add(p[0] + ";" + p[1] + ";" + p[2]);
            }
        }
    }

  
    private static void guardar() throws IOException {
        List<String> lineas = new ArrayList<>();
        for (Map.Entry<String, String> e : estudiantes.entrySet()) {
            lineas.add(e.getKey() + ";" + e.getValue());
        }
        Files.write(F_ESTUDIANTES, lineas, StandardCharsets.UTF_8);
        Files.write(F_CONSUMOS, raciones, StandardCharsets.UTF_8);
    }


    private static String pedirTexto(String mensaje) {
        String texto;
        do {
            System.out.print(mensaje);
            texto = sc.nextLine().replace(";", "").trim();
        } while (texto.isEmpty());
        return texto;
    }

    private static String pedirCodigo() {
        return pedirTexto("Escanee el codigo de barras: ").toUpperCase();
    }

    private static void registrar() throws IOException {
        String codigo = pedirCodigo();
        if (estudiantes.containsKey(codigo)) {
            System.out.println("Ese codigo ya esta registrado.");
            return;
        }
        estudiantes.put(codigo, pedirTexto("Nombre completo: "));
        guardar();
        System.out.println("Estudiante registrado.");
    }


    private static void entregarRacion() throws IOException {
        int turno = servicioActual(LocalTime.now());
        if (turno < 0) {
            System.out.println("COMEDOR CERRADO. Vuelva en el horario de atencion.");
            return;
        }
        String servicio = SERVICIOS[turno];
        System.out.println("Atendiendo: " + servicio);

        String codigo = pedirCodigo();
        if (!estudiantes.containsKey(codigo)) {
            System.out.println("ACCESO DENEGADO: estudiante no registrado.");
            return;
        }
        String racion = LocalDate.now() + ";" + codigo + ";" + servicio;
        if (raciones.contains(racion)) {
            System.out.println("ACCESO DENEGADO: ya recibio su " + servicio.toLowerCase() + " hoy.");
            return;
        }
        raciones.add(racion);
        guardar();
        System.out.println("RACION ENTREGADA: " + servicio + " para " + estudiantes.get(codigo));
    }


    private static int servicioActual(LocalTime hora) {
        LocalTime minuto = hora.withSecond(0).withNano(0);
        for (int i = 0; i < SERVICIOS.length; i++) {
            if (!minuto.isBefore(INICIO[i]) && !minuto.isAfter(FIN[i])) {
                return i;
            }
        }
        return -1;
    }

    private static void mostrarHorarios() {
        for (int i = 0; i < SERVICIOS.length; i++) {
            System.out.println("  " + SERVICIOS[i] + ": " + HORARIOS[i]);
        }
    }

    private static void listar() {
        if (estudiantes.isEmpty()) {
            System.out.println("No hay estudiantes.");
        }
        for (Map.Entry<String, String> e : estudiantes.entrySet()) {
            System.out.println(e.getKey() + "  " + e.getValue());
        }
    }

    private static void eliminar() throws IOException {
        String codigo = pedirCodigo();
        if (!estudiantes.containsKey(codigo)) {
            System.out.println("No existe ese estudiante.");
            return;
        }
        if (pedirTexto("Eliminar a " + estudiantes.get(codigo) + "? (s/n): ").equalsIgnoreCase("s")) {
            estudiantes.remove(codigo);
            guardar();
            System.out.println("Estudiante eliminado.");
        }
    }


    private static void reporte() {
        String hoy = LocalDate.now().toString();
        System.out.println("\n--- REPORTE " + hoy + " ---");
        for (String servicio : SERVICIOS) {
            int cantidad = 0;
            for (String racion : raciones) {
                if (racion.startsWith(hoy) && racion.endsWith(";" + servicio)) {
                    cantidad++;
                }
            }
            System.out.println(servicio + ": " + cantidad);
        }
    }

   
    private static void simular() {
        String[] codigos = {"750001", "750002", "750003", "750004", "750005"};
        String[] nombres = {"Estudiante A", "Estudiante B", "Estudiante C", "Estudiante D", "Estudiante E"};
        Random azar = new Random();

        for (String servicio : SERVICIOS) {
            String horario = HORARIOS[Arrays.asList(SERVICIOS).indexOf(servicio)];
            System.out.println("\n********** SIMULACION: " + servicio.toUpperCase() + " (" + horario + ") **********");
            Set<String> atendidos = new HashSet<>();
            int entregadas = 0;
            int denegadas = 0;

            for (int turno = 1; turno <= 8; turno++) {
                int i = azar.nextInt(codigos.length + 1); // el ultimo es un desconocido
                String codigo = i < codigos.length ? codigos[i] : "999999";
                pausa(700);
                System.out.println("\nTurno " + turno + " - Escaneando ||||| " + codigo);
                pausa(500);

                if (i == codigos.length) {
                    System.out.println("   ACCESO DENEGADO: estudiante no registrado.");
                    denegadas++;
                } else if (!atendidos.add(codigo)) {
                    System.out.println("   ACCESO DENEGADO: " + nombres[i] + " ya recibio su racion.");
                    denegadas++;
                } else {
                    System.out.println("   RACION ENTREGADA a " + nombres[i]);
                    entregadas++;
                }
            }
            System.out.println("\nResumen " + servicio + ": " + entregadas + " entregadas, " + denegadas + " denegadas.");
        }
        System.out.println("\nFin de la simulacion.");
    }

 
    private static void pausa(int milisegundos) {
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

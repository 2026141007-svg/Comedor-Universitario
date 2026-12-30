package Semana16;

import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ComedorUniversitario {

    private static final String FACULTAD = "Facultad de Ingenieria Electronica - Sistemas";
    private static final String ESCUELA = "Escuela Profesional de Sistemas";
    private static final String[] SERVICIOS = {"Desayuno", "Almuerzo", "Cena"};
    private static final LocalTime[] INICIO = {LocalTime.of(6, 30), LocalTime.of(12, 0), LocalTime.of(18, 0)};
    private static final LocalTime[] FIN = {LocalTime.of(8, 0), LocalTime.of(14, 30), LocalTime.of(19, 30)};
    private static final String[] HORARIOS = {"6:30 am - 8:00 am", "12:00 pm - 2:30 pm", "6:00 pm - 7:30 pm"};
    private static final ZoneId ZONA = ZoneId.of("America/Lima");

    private static final Path F_ESTUDIANTES = Paths.get("estudiantes.txt");
    private static final Path F_CONSUMOS = Paths.get("consumos.txt");

    private static final Map<String, String> estudiantes = new LinkedHashMap<>();
    private static final List<String> raciones = new ArrayList<>();

    private static JFrame ventana;
    private static final DefaultTableModel tabla = new DefaultTableModel(new String[]{"Codigo", "Nombre"}, 0) {
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                cargar();
                crearVentana();
            } catch (IOException e) {
                error(e);
            }
        });
    }

    private static void crearVentana() {
        ventana = new JFrame("Control de Comedor Universitario");
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        StringBuilder horarios = new StringBuilder();
        for (int i = 0; i < SERVICIOS.length; i++) {
            horarios.append(SERVICIOS[i]).append(": ").append(HORARIOS[i]).append("&nbsp;&nbsp;&nbsp;");
        }
        JLabel titulo = new JLabel("<html><center><b>" + FACULTAD + "</b><br>" + ESCUELA + "<br>"
                + horarios + "</center></html>", SwingConstants.CENTER);
        titulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Entregar racion", panelEntrega());
        pestanas.addTab("Estudiantes", panelEstudiantes());
        pestanas.addTab("Reporte del dia", panelReporte());
        pestanas.addTab("Simulacion", panelSimulacion());

        ventana.add(titulo, BorderLayout.NORTH);
        ventana.add(pestanas, BorderLayout.CENTER);
        ventana.setSize(700, 500);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    }

    private static JPanel panelEntrega() {
        JTextField campo = new JTextField(20);
        JButton boton = new JButton("Entregar");
        JLabel resultado = new JLabel("Escanee el codigo de barras", SwingConstants.CENTER);
        resultado.setFont(resultado.getFont().deriveFont(Font.BOLD, 16f));

        Runnable accion = () -> {
            String codigo = limpiar(campo.getText()).toUpperCase();
            if (codigo.isEmpty()) {
                return;
            }
            resultado.setText(entregarRacion(codigo));
            resultado.setForeground(resultado.getText().startsWith("RACION")
                    ? new Color(0, 128, 0) : Color.RED);
            campo.setText("");
            campo.requestFocusInWindow();
        };
        boton.addActionListener(e -> accion.run());
        campo.addActionListener(e -> accion.run()); // el lector de barras envia Enter

        JPanel arriba = new JPanel();
        arriba.add(new JLabel("Codigo:"));
        arriba.add(campo);
        arriba.add(boton);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(arriba, BorderLayout.NORTH);
        panel.add(resultado, BorderLayout.CENTER);
        return panel;
    }

    private static JPanel panelEstudiantes() {
        JTextField codigo = new JTextField(10);
        JTextField nombre = new JTextField(18);
        JButton registrar = new JButton("Registrar");
        JButton eliminar = new JButton("Eliminar seleccionado");
        JTable lista = new JTable(tabla);
        actualizarTabla();

        registrar.addActionListener(e -> {
            String c = limpiar(codigo.getText()).toUpperCase();
            String n = limpiar(nombre.getText());
            if (c.isEmpty() || n.isEmpty()) {
                aviso("Complete el codigo y el nombre.");
            } else if (estudiantes.containsKey(c)) {
                aviso("Ese codigo ya esta registrado.");
            } else {
                estudiantes.put(c, n);
                guardar();
                actualizarTabla();
                codigo.setText("");
                nombre.setText("");
                codigo.requestFocusInWindow();
            }
        });

        eliminar.addActionListener(e -> {
            int fila = lista.getSelectedRow();
            if (fila < 0) {
                aviso("Seleccione un estudiante de la tabla.");
                return;
            }
            String c = (String) tabla.getValueAt(fila, 0);
            int r = JOptionPane.showConfirmDialog(ventana, "Eliminar a " + estudiantes.get(c) + "?",
                    "Confirmar", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) {
                estudiantes.remove(c);
                guardar();
                actualizarTabla();
            }
        });

        JPanel arriba = new JPanel();
        arriba.add(new JLabel("Codigo:"));
        arriba.add(codigo);
        arriba.add(new JLabel("Nombre:"));
        arriba.add(nombre);
        arriba.add(registrar);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(arriba, BorderLayout.NORTH);
        panel.add(new JScrollPane(lista), BorderLayout.CENTER);
        panel.add(eliminar, BorderLayout.SOUTH);
        return panel;
    }

    private static JPanel panelReporte() {
        JTextArea area = areaTexto();
        JButton boton = new JButton("Generar reporte");
        boton.addActionListener(e -> area.setText(reporte()));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(boton, BorderLayout.NORTH);
        panel.add(new JScrollPane(area), BorderLayout.CENTER);
        return panel;
    }

    private static JPanel panelSimulacion() {
        JTextArea area = areaTexto();
        JButton boton = new JButton("Iniciar simulacion");
        boton.addActionListener(e -> simular(area, boton));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(boton, BorderLayout.NORTH);
        panel.add(new JScrollPane(area), BorderLayout.CENTER);
        return panel;
    }

    private static JTextArea areaTexto() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        return area;
    }

    private static void cargar() throws IOException {
        if (Files.exists(F_ESTUDIANTES)) {
            for (String linea : Files.readAllLines(F_ESTUDIANTES, StandardCharsets.UTF_8)) {
                String[] p = linea.split(";");
                if (p.length >= 2) {
                    estudiantes.put(p[0], p[1]);
                }
            }
        }
        if (Files.exists(F_CONSUMOS)) {
            raciones.addAll(Files.readAllLines(F_CONSUMOS, StandardCharsets.UTF_8));
        }
    }

    private static void guardar() {
        List<String> lineas = new ArrayList<>();
        for (Map.Entry<String, String> e : estudiantes.entrySet()) {
            lineas.add(e.getKey() + ";" + e.getValue());
        }
        try {
            Files.write(F_ESTUDIANTES, lineas, StandardCharsets.UTF_8);
            Files.write(F_CONSUMOS, raciones, StandardCharsets.UTF_8);
        } catch (IOException e) {
            error(e);
        }
    }

    private static String limpiar(String texto) {
        return texto.replace(";", "").trim();
    }

    private static void actualizarTabla() {
        tabla.setRowCount(0);
        for (Map.Entry<String, String> e : estudiantes.entrySet()) {
            tabla.addRow(new Object[]{e.getKey(), e.getValue()});
        }
    }

    private static void aviso(String mensaje) {
        JOptionPane.showMessageDialog(ventana, mensaje);
    }

    private static void error(IOException e) {
        aviso("Error con los ficheros: " + e.getMessage());
    }

    private static String entregarRacion(String codigo) {
        int turno = servicioActual(LocalTime.now(ZONA));
        if (turno < 0) {
            return "COMEDOR CERRADO. Vuelva en el horario de atencion.";
        }
        String servicio = SERVICIOS[turno];
        if (!estudiantes.containsKey(codigo)) {
            return "ACCESO DENEGADO: estudiante no registrado.";
        }
        String racion = LocalDate.now(ZONA) + ";" + codigo + ";" + servicio;
        if (raciones.contains(racion)) {
            return "ACCESO DENEGADO: ya recibio su " + servicio.toLowerCase() + " hoy.";
        }
        raciones.add(racion);
        guardar();
        return "RACION ENTREGADA: " + servicio + " para " + estudiantes.get(codigo);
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

    private static String reporte() {
        String hoy = LocalDate.now(ZONA).toString();
        StringBuilder texto = new StringBuilder("--- REPORTE " + hoy + " ---\n");
        for (String servicio : SERVICIOS) {
            int cantidad = 0;
            for (String racion : raciones) {
                if (racion.startsWith(hoy) && racion.endsWith(";" + servicio)) {
                    cantidad++;
                }
            }
            texto.append(servicio).append(": ").append(cantidad).append("\n");
        }
        return texto.toString();
    }

    // Usa un hilo aparte para que la ventana no se congele durante las pausas
    private static void simular(JTextArea area, JButton boton) {
        boton.setEnabled(false);
        area.setText("");

        new SwingWorker<Void, String>() {
            protected Void doInBackground() throws InterruptedException {
                String[] codigos = {"750001", "750002", "750003", "750004", "750005"};
                String[] nombres = {"Estudiante A", "Estudiante B", "Estudiante C", "Estudiante D", "Estudiante E"};
                Random azar = new Random();

                for (int s = 0; s < SERVICIOS.length; s++) {
                    publish("\n***** SIMULACION: " + SERVICIOS[s].toUpperCase() + " (" + HORARIOS[s] + ") *****\n");
                    Set<String> atendidos = new HashSet<>();
                    int entregadas = 0;
                    int denegadas = 0;

                    for (int turno = 1; turno <= 8; turno++) {
                        int i = azar.nextInt(codigos.length + 1); // el ultimo es un desconocido
                        String codigo = i < codigos.length ? codigos[i] : "999999";
                        Thread.sleep(700);
                        publish("\nTurno " + turno + " - Escaneando ||||| " + codigo + "\n");
                        Thread.sleep(500);

                        if (i == codigos.length) {
                            publish("   ACCESO DENEGADO: estudiante no registrado.\n");
                            denegadas++;
                        } else if (!atendidos.add(codigo)) {
                            publish("   ACCESO DENEGADO: " + nombres[i] + " ya recibio su racion.\n");
                            denegadas++;
                        } else {
                            publish("   RACION ENTREGADA a " + nombres[i] + "\n");
                            entregadas++;
                        }
                    }
                    publish("\nResumen " + SERVICIOS[s] + ": " + entregadas + " entregadas, "
                            + denegadas + " denegadas.\n");
                }
                publish("\nFin de la simulacion.\n");
                return null;
            }

            protected void process(List<String> mensajes) {
                for (String m : mensajes) {
                    area.append(m);
                }
                area.setCaretPosition(area.getDocument().getLength());
            }

            protected void done() {
                boton.setEnabled(true);
            }
        }.execute();
    }
}

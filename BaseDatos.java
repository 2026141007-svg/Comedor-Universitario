package Semana16;

import java.util.*;
import org.neodatis.odb.ODB;
import org.neodatis.odb.ODBFactory;

/** Guarda y carga los datos del comedor con NeoDatis. */
public class BaseDatos {
    private static final String ARCHIVO = "comedor.neodatis";

    static class Estudiante {
        String codigo;
        String nombre;

        Estudiante(String codigo, String nombre) {
            this.codigo = codigo;
            this.nombre = nombre;
        }
    }

    static class Racion {
        String registro; // fecha;codigo;servicio

        Racion(String registro) {
            this.registro = registro;
        }
    }

    static void cargar(Map<String, String> estudiantes, List<String> raciones) {
        ODB odb = ODBFactory.open(ARCHIVO);
        try {
            for (Object o : odb.getObjects(Estudiante.class)) {
                Estudiante e = (Estudiante) o;
                estudiantes.put(e.codigo, e.nombre);
            }
            for (Object o : odb.getObjects(Racion.class)) {
                raciones.add(((Racion) o).registro);
            }
        } finally {
            odb.close();
        }
    }

    /** Borra lo anterior y guarda el estado actual. */
    static void guardar(Map<String, String> estudiantes, List<String> raciones) {
        ODB odb = ODBFactory.open(ARCHIVO);
        try {
            List<Object> viejos = new ArrayList<>();
            for (Object o : odb.getObjects(Estudiante.class)) {
                viejos.add(o);
            }
            for (Object o : odb.getObjects(Racion.class)) {
                viejos.add(o);
            }
            for (Object o : viejos) {
                odb.delete(o);
            }
            for (Map.Entry<String, String> e : estudiantes.entrySet()) {
                odb.store(new Estudiante(e.getKey(), e.getValue()));
            }
            for (String r : raciones) {
                odb.store(new Racion(r));
            }
        } finally {
            odb.close();
        }
    }
}
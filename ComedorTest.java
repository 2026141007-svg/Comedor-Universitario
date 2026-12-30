package Semana16;

import static org.junit.jupiter.api.Assertions.*;

import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class ComedorTest {
    private final LocalDate dia = LocalDate.of(2026, 12, 30);
    private final LocalTime mediodia = LocalTime.of(12, 0);
    private final Map<String, String> alumnos = Map.of("750001", "Ana");
    private final List<String> entregas = new ArrayList<>();

    private String entregar(String codigo, LocalTime hora) {
        return ComedorUniversitario.validar(codigo, dia, hora, alumnos, entregas);
    }

    @Test
    void entregaRacion() {
        assertTrue(entregar("750001", mediodia).startsWith("RACION ENTREGADA"));
    }

    @Test
    void rechazaDuplicado() {
        entregar("750001", mediodia);
        assertTrue(entregar("750001", mediodia).contains("ya recibio"));
        assertEquals(1, entregas.size());
    }

    @Test
    void rechazaNoRegistrado() {
        assertTrue(entregar("999999", mediodia).contains("no registrado"));
    }

    @Test
    void comedorCerrado() {
        assertTrue(entregar("750001", LocalTime.of(10, 0)).startsWith("COMEDOR CERRADO"));
    }
}
package es.udit.chat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class MemoriaRepositorioMensajesTest {

    @Test
    void devuelveLosUltimosMensajesDeUnaConversacionEnOrden() {
        RepositorioMensajes repositorio = new MemoriaRepositorioMensajes();
        repositorio.guardar(new Mensaje("1", "con-a", "ana", "Primero", "2026-01-01T10:00:00Z"));
        repositorio.guardar(new Mensaje("2", "con-b", "luis", "Otro", "2026-01-01T10:01:00Z"));
        repositorio.guardar(new Mensaje("3", "con-a", "ana", "Segundo", "2026-01-01T10:02:00Z"));

        List<Mensaje> mensajes = repositorio.ultimos("con-a", 50);

        assertEquals(List.of(
                new Mensaje("1", "con-a", "ana", "Primero", "2026-01-01T10:00:00Z"),
                new Mensaje("3", "con-a", "ana", "Segundo", "2026-01-01T10:02:00Z")),
                mensajes);
    }
}

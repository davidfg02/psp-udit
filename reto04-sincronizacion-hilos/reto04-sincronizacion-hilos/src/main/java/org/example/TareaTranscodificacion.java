package org.example;

import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class TareaTranscodificacion implements Callable<String> {

    private final Trailer trailer;
    private final GestorTranscodificacion gestor;
    private final ConcurrentHashMap<String, Estado> estados;
    private final AtomicInteger completadas;

    public TareaTranscodificacion(Trailer trailer,
                                  GestorTranscodificacion gestor,
                                  ConcurrentHashMap<String, Estado> estados,
                                  AtomicInteger completadas) {
        this.trailer = trailer;
        this.gestor = gestor;
        this.estados = estados;
        this.completadas = completadas;
    }

    private void cambiarEstado(Estado estado) {
        estados.put(trailer.nombre(), estado);
        System.out.println(trailer.nombre() + ": " + estado);
    }

    @Override
    public String call() throws InterruptedException {

        boolean plazaReservada = false;

        try {
            gestor.reservar(() -> cambiarEstado(Estado.EN_ESPERA));
            plazaReservada = true;

            cambiarEstado(Estado.TRANSCODIFICANDO);

            Thread.sleep(trailer.duracionMs());

            cambiarEstado(Estado.COMPLETADO);
            completadas.incrementAndGet();

            return trailer.nombre() + " | COMPLETADO";

        } catch (InterruptedException e) {
            cambiarEstado(Estado.INTERRUMPIDO);
            throw e;

        } finally {
            if (plazaReservada) {
                gestor.liberar(trailer.nombre());
            }
        }
    }
}
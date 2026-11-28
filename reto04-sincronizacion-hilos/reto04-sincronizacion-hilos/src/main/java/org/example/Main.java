package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        List<Trailer> trailers = List.of(
                new Trailer("intro.mp4", 1400),
                new Trailer("teaser.mp4", 2100),
                new Trailer("episodio-1.mp4", 1800),
                new Trailer("creditos.mp4", 900),
                new Trailer("avance.mp4", 1200),
                new Trailer("final.mp4", 1600)
        );

        GestorTranscodificacion gestor = new GestorTranscodificacion();
        ConcurrentHashMap<String, Estado> estados = new ConcurrentHashMap<>();
        AtomicInteger completadas = new AtomicInteger(0);
        List<Future<String>> resultados = new ArrayList<>();
        // Seis hilos permiten observar la espera por el recurso de dos plazas.
        ExecutorService pool = Executors.newFixedThreadPool(trailers.size());

        System.out.println("=== UDITflix | Lote de transcodificación ===");
        try {
            for (Trailer trailer : trailers) {
                estados.put(trailer.nombre(), Estado.PENDIENTE);
                System.out.printf("[PENDIENTE / ENVIO] %s | %d ms%n",
                        trailer.nombre(), trailer.duracionMs());
                resultados.add(pool.submit(new TareaTranscodificacion(
                        trailer, gestor, estados, completadas)));
            }
            // No se aceptan más tareas, pero las enviadas siguen ejecutándose.
            pool.shutdown();

            for (Future<String> resultado : resultados) {
                try {
                    System.out.println("[FUTURE] " + resultado.get());
                } catch (ExecutionException e) {
                    System.err.println("[FUTURE ERROR] " + e.getCause());
                }
            }
        } catch (InterruptedException e) {
            for (Future<String> resultado : resultados) {
                resultado.cancel(true);
            }
            pool.shutdownNow();
            throw e;
        } finally {
            pool.shutdown();
            try {
                if (!pool.awaitTermination(30, TimeUnit.SECONDS)) {
                    pool.shutdownNow();
                    if (!pool.awaitTermination(30, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("El pool no ha terminado");
                    }
                }
            } catch (InterruptedException e) {
                pool.shutdownNow();
                throw e;
            }
        }

        System.out.println("\n=== RESUMEN FINAL ===");
        System.out.println("Tareas enviadas: " + resultados.size());
        System.out.println("Tareas completadas: " + completadas.get());
        System.out.println("Máximo simultáneo observado: " + gestor.getMaximoObservado());
        System.out.println("Operaciones activas al finalizar: " + gestor.getActivas());
        for (Trailer trailer : trailers) {
            System.out.printf("%s: %s%n", trailer.nombre(), estados.get(trailer.nombre()));
        }

        boolean correcto = resultados.size() == trailers.size()
                && completadas.get() == trailers.size()
                && gestor.getMaximoObservado() <= gestor.getLimite()
                && gestor.getActivas() == 0
                && estados.size() == trailers.size()
                && estados.values().stream().allMatch(e -> e == Estado.COMPLETADO);
        System.out.println("Comprobación final: " + (correcto ? "OK" : "ERROR"));
        if (!correcto) {
            throw new IllegalStateException("El lote no cumple las comprobaciones");
        }
    }
}
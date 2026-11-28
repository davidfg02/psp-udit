package org.example;

public class GestorTranscodificacion {
    private static final int LIMITE = 2;
    private int activas = 0;
    private int maximoObservado = 0;

    public synchronized void reservar(Runnable alEsperar) throws InterruptedException {
        // La condición se comprueba de nuevo después de cada despertar.
        while (activas >= LIMITE) {
            alEsperar.run();
            wait();
        }
        activas++;
        maximoObservado = Math.max(maximoObservado, activas);
    }

    public synchronized void liberar(String nombre) {
        if (activas <= 0) {
            throw new IllegalStateException("No hay ninguna plaza reservada");
        }
        activas--;
        System.out.printf("[LIBERADA] %s | activas: %d/%d%n", nombre, activas, LIMITE);
        notifyAll();
    }

    public synchronized int getActivas() {
        return activas;
    }

    public synchronized int getMaximoObservado() {
        return maximoObservado;
    }

    public int getLimite() {
        return LIMITE;
    }
}

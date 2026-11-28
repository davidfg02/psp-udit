package org.example;

public class Trailer {

    private final String nombre;
    private final long duracionMs;

    public Trailer(String nombre, long duracionMs) {
        this.nombre = nombre;
        this.duracionMs = duracionMs;
    }

    public String nombre() {
        return nombre;
    }

    public long duracionMs() {
        return duracionMs;
    }
}
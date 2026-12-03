package com.codurance.training.tasks.domain;

import java.util.function.Consumer;

public final class Deadline implements Comparable<Deadline> {
    private static final Deadline NONE = new Deadline(null);

    // Es null cuando la tarea no tiene fecha limite
    private final Day day;

    private Deadline(Day day) {
        this.day = day;
    }

    // Crea una fecha limite vacia
    public static Deadline none() {
        return NONE;
    }

    // Crea una fecha limite para un dia
    public static Deadline on(Day day) {
        return new Deadline(day);
    }

    // Ejecuta la accion solo si la fecha limite es ese dia
    public void ifDueOn(Day other, Runnable action) {
        if (day != null && day.equals(other)) {
            action.run();
        }
    }

    // Entrega la fecha (no entrega nada si no hay fecha limite)
    public void exportTo(Consumer<String> destination) {
        if (day != null) {
            day.exportTo(destination);
        }
    }

    // Entrega la fecha o el texto "No deadline" para usarlo como titulo de grupo
    public void exportTitleTo(Consumer<String> destination) {
        if (day == null) {
            destination.accept("No deadline");
        } else {
            day.exportTo(destination);
        }
    }

    // Las tareas sin fecha limite van al final
    @Override
    public int compareTo(Deadline other) {
        if (day == null && other.day == null) {
            return 0;
        }
        if (day == null) {
            return 1;
        }
        if (other.day == null) {
            return -1;
        }
        return day.compareTo(other.day);
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Deadline)) {
            return false;
        }
        return compareTo((Deadline) other) == 0;
    }

    @Override
    public int hashCode() {
        return day == null ? 0 : day.hashCode();
    }
}

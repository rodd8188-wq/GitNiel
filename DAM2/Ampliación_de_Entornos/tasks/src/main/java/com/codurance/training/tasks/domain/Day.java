package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.util.function.Consumer;

public final class Day implements Comparable<Day> {
    private final LocalDate date;

    public Day(LocalDate date) {
        this.date = date;
    }

    // Entrega la fecha como texto (aaaa-mm-dd)
    public void exportTo(Consumer<String> destination) {
        destination.accept(date.toString());
    }

    // Sirve para ordenar los dias de menor a mayor
    @Override
    public int compareTo(Day other) {
        return date.compareTo(other.date);
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Day)) {
            return false;
        }
        return date.equals(((Day) other).date);
    }

    @Override
    public int hashCode() {
        return date.hashCode();
    }
}

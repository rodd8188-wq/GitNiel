package com.codurance.training.tasks.domain;

import java.util.function.Consumer;

public final class TaskId {
    private final String value;

    public TaskId(String value) {
        // Solo se aceptan letras y numeros, sin espacios ni simbolos
        if (value == null || !value.matches("[A-Za-z0-9]+")) {
            throw new InvalidTaskIdException();
        }
        this.value = value;
    }

    // Entrega el valor al exterior sin usar un getter
    public void exportTo(Consumer<String> destination) {
        destination.accept(value);
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof TaskId)) {
            return false;
        }
        return value.equals(((TaskId) other).value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }
}

package com.codurance.training.tasks.domain;

import java.util.function.Consumer;

public final class ProjectName {
    private final String value;

    public ProjectName(String value) {
        this.value = value;
    }

    // Entrega el nombre al exterior
    public void exportTo(Consumer<String> destination) {
        destination.accept(value);
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof ProjectName)) {
            return false;
        }
        return value.equals(((ProjectName) other).value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }
}

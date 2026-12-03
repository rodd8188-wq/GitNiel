package com.codurance.training.tasks.domain;

import java.util.function.Consumer;

public final class Description {
    private final String value;

    public Description(String value) {
        this.value = value;
    }

    // Entrega el texto al exterior
    public void exportTo(Consumer<String> destination) {
        destination.accept(value);
    }
}

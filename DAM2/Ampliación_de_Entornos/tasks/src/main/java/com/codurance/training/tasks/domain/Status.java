package com.codurance.training.tasks.domain;

import java.util.function.Consumer;

public enum Status {
    PENDING {
        @Override
        public void ifPending(Runnable action) {
            action.run();
        }
    },
    DONE {
        @Override
        public void ifPending(Runnable action) {
            // Una tarea hecha no esta pendiente, no se hace nada
        }
    };

    // Ejecuta la accion solo si la tarea esta pendiente
    public abstract void ifPending(Runnable action);

    // Entrega el nombre del estado
    public void exportTo(Consumer<String> destination) {
        destination.accept(name());
    }
}

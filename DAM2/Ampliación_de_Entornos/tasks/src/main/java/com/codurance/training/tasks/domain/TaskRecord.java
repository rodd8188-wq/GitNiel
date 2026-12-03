package com.codurance.training.tasks.domain;

// Registro solo con datos para enviar una tarea a la consola (sin logica)
public final class TaskRecord {
    private final String project;
    private final String id;
    private final String description;
    private final String status;
    private final String createdOn;
    private final String deadline;

    private TaskRecord(Builder builder) {
        this.project = builder.project;
        this.id = builder.id;
        this.description = builder.description;
        this.status = builder.status;
        this.createdOn = builder.createdOn;
        this.deadline = builder.deadline;
    }

    public String getProject() {
        return project;
    }

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedOn() {
        return createdOn;
    }

    // Esta vacio si la tarea no tiene fecha limite
    public String getDeadline() {
        return deadline;
    }

    // Ayuda a ir rellenando los campos del registro
    public static final class Builder {
        private String project = "";
        private String id = "";
        private String description = "";
        private String status = "";
        private String createdOn = "";
        private String deadline = "";

        public Builder project(String value) {
            this.project = value;
            return this;
        }

        public Builder id(String value) {
            this.id = value;
            return this;
        }

        public Builder description(String value) {
            this.description = value;
            return this;
        }

        public Builder status(String value) {
            this.status = value;
            return this;
        }

        public Builder createdOn(String value) {
            this.createdOn = value;
            return this;
        }

        public Builder deadline(String value) {
            this.deadline = value;
            return this;
        }

        public TaskRecord build() {
            return new TaskRecord(this);
        }
    }
}

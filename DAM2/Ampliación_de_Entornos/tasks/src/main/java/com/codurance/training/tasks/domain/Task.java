package com.codurance.training.tasks.domain;

import java.util.function.Consumer;

public final class Task {
    private final TaskId id;
    private final ProjectName project;
    private final Description description;
    private final Day createdOn;
    private Status status = Status.PENDING;
    private Deadline deadline = Deadline.none();

    public Task(TaskId id, ProjectName project, Description description, Day createdOn) {
        this.id = id;
        this.project = project;
        this.description = description;
        this.createdOn = createdOn;
    }

    // Marca la tarea como hecha
    public void check() {
        status = Status.DONE;
    }

    // Marca la tarea como pendiente
    public void uncheck() {
        status = Status.PENDING;
    }

    // Cambia la fecha limite
    public void changeDeadline(Deadline newDeadline) {
        this.deadline = newDeadline;
    }

    // Ejecuta la accion solo si esta pendiente y vence ese dia
    public void ifPendingAndDueOn(Day day, Consumer<Task> action) {
        status.ifPending(() -> deadline.ifDueOn(day, () -> action.accept(this)));
    }

    public Day getCreationDay() {
        return createdOn;
    }

    public Deadline getDeadline() {
        return deadline;
    }

    // Convierte la tarea en un registro para mostrarla
    public TaskRecord toRecord() {
        TaskRecord.Builder builder = new TaskRecord.Builder();
        project.exportTo(builder::project);
        id.exportTo(builder::id);
        description.exportTo(builder::description);
        status.exportTo(builder::status);
        createdOn.exportTo(builder::createdOn);
        deadline.exportTo(builder::deadline);
        return builder.build();
    }
}

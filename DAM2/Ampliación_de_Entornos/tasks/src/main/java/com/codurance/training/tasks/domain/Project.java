package com.codurance.training.tasks.domain;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

public final class Project {
    private final ProjectName name;
    private final Map<TaskId, Task> tasks = new LinkedHashMap<>();

    public Project(ProjectName name) {
        this.name = name;
    }

    // Guarda una tarea en el proyecto
    public void addTask(TaskId id, Task task) {
        tasks.put(id, task);
    }

    // Busca una tarea por su id
    public Optional<Task> find(TaskId id) {
        return Optional.ofNullable(tasks.get(id));
    }

    // Borra la tarea si esta en este proyecto
    public void remove(TaskId id) {
        tasks.remove(id);
    }

    public void forEachTask(Consumer<Task> action) {
        tasks.values().forEach(action);
    }

    // Envia el proyecto y sus tareas al presenter
    public void presentTo(TaskPresenter presenter) {
        name.exportTo(title -> presenter.startGroup(new GroupRecord(title)));
        forEachTask(task -> presenter.task(task.toRecord()));
        presenter.endGroup();
    }
}

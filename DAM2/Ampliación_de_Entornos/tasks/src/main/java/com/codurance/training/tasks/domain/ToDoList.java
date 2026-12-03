package com.codurance.training.tasks.domain;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

public final class ToDoList {
    private final Map<ProjectName, Project> projects = new LinkedHashMap<>();
    private final Calendar calendar;
    private long lastId = 0;

    public ToDoList(Calendar calendar) {
        this.calendar = calendar;
    }

    // Crea un proyecto nuevo
    public void addProject(ProjectName name) {
        projects.put(name, new Project(name));
    }

    // Crea una tarea con un id automatico
    public void addTask(ProjectName projectName, Description description) {
        Project project = findProject(projectName);
        addTo(project, projectName, nextFreeId(), description);
    }

    // Crea una tarea con el id que elige el usuario
    public void addTask(ProjectName projectName, TaskId id, Description description) {
        Project project = findProject(projectName);
        addTo(project, projectName, id, description);
    }

    public void check(TaskId id) {
        findTask(id).check();
    }

    public void uncheck(TaskId id) {
        findTask(id).uncheck();
    }

    public void changeDeadline(TaskId id, Deadline deadline) {
        findTask(id).changeDeadline(deadline);
    }

    // Borra la tarea de su proyecto
    public void delete(TaskId id) {
        findTask(id);
        for (Project project : projects.values()) {
            project.remove(id);
        }
    }

    public void forEachProject(Consumer<Project> action) {
        projects.values().forEach(action);
    }

    public void forEachTask(Consumer<Task> action) {
        forEachProject(project -> project.forEachTask(action));
    }

    // Muestra las tareas con la vista que se pida
    public void show(View view, TaskPresenter presenter) {
        view.display(this, presenter);
    }

    private void addTo(Project project, ProjectName projectName, TaskId id, Description description) {
        if (findOptionalTask(id).isPresent()) {
            throw new DuplicateTaskIdException();
        }
        project.addTask(id, new Task(id, projectName, description, calendar.today()));
    }

    private Project findProject(ProjectName name) {
        Project project = projects.get(name);
        if (project == null) {
            throw new ProjectNotFoundException();
        }
        return project;
    }

    private Task findTask(TaskId id) {
        return findOptionalTask(id).orElseThrow(() -> new TaskNotFoundException());
    }

    private Optional<Task> findOptionalTask(TaskId id) {
        for (Project project : projects.values()) {
            Optional<Task> task = project.find(id);
            if (task.isPresent()) {
                return task;
            }
        }
        return Optional.empty();
    }

    // Busca un numero que no este cogido por ningun id personalizado
    private TaskId nextFreeId() {
        TaskId id;
        do {
            lastId++;
            id = new TaskId(String.valueOf(lastId));
        } while (findOptionalTask(id).isPresent());
        return id;
    }
}

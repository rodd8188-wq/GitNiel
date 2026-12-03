package com.codurance.training.tasks.domain;

public final class ProjectView implements View {
    // Muestra las tareas agrupadas por proyecto
    @Override
    public void display(ToDoList list, TaskPresenter presenter) {
        list.forEachProject(project -> project.presentTo(presenter));
    }
}

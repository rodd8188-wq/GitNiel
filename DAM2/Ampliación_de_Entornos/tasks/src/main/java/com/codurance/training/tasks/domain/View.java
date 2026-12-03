package com.codurance.training.tasks.domain;

// Una forma de mostrar las tareas (se pueden anadir mas sin tocar ToDoList)
public interface View {
    void display(ToDoList list, TaskPresenter presenter);
}

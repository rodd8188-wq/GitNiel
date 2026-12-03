package com.codurance.training.tasks.domain;

// Puerto de salida del dominio: la consola lo implementa
public interface TaskPresenter {
    void startGroup(GroupRecord group);

    void task(TaskRecord task);

    void endGroup();
}

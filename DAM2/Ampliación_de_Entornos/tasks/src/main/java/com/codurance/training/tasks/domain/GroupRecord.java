package com.codurance.training.tasks.domain;

// Registro con el titulo de un grupo de tareas
public final class GroupRecord {
    private final String title;

    public GroupRecord(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}

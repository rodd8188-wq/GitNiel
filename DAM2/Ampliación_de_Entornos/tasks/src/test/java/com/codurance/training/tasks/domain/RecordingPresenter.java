package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;

// Presenter falso para los tests: apunta todo lo que recibe en una lista
public final class RecordingPresenter implements TaskPresenter {
    public final List<String> events = new ArrayList<>();

    @Override
    public void startGroup(GroupRecord group) {
        events.add("group " + group.getTitle());
    }

    @Override
    public void task(TaskRecord task) {
        events.add(task.getId() + " " + task.getStatus());
    }

    @Override
    public void endGroup() {
        events.add("end");
    }
}

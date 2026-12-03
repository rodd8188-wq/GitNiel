package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class CreationDateView implements View {
    // Muestra las tareas agrupadas por el dia en que se crearon
    @Override
    public void display(ToDoList list, TaskPresenter presenter) {
        Map<Day, List<Task>> groups = new TreeMap<>();
        list.forEachTask(task -> {
            Day day = task.getCreationDay();
            if (!groups.containsKey(day)) {
                groups.put(day, new ArrayList<Task>());
            }
            groups.get(day).add(task);
        });
        for (Map.Entry<Day, List<Task>> group : groups.entrySet()) {
            group.getKey().exportTo(title -> presenter.startGroup(new GroupRecord(title)));
            for (Task task : group.getValue()) {
                presenter.task(task.toRecord());
            }
            presenter.endGroup();
        }
    }
}

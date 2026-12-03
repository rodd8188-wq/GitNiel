package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class DeadlineView implements View {
    // Muestra las tareas agrupadas por fecha limite (las que no tienen van al final)
    @Override
    public void display(ToDoList list, TaskPresenter presenter) {
        Map<Deadline, List<Task>> groups = new TreeMap<>();
        list.forEachTask(task -> {
            Deadline deadline = task.getDeadline();
            if (!groups.containsKey(deadline)) {
                groups.put(deadline, new ArrayList<Task>());
            }
            groups.get(deadline).add(task);
        });
        for (Map.Entry<Deadline, List<Task>> group : groups.entrySet()) {
            group.getKey().exportTitleTo(title -> presenter.startGroup(new GroupRecord(title)));
            for (Task task : group.getValue()) {
                presenter.task(task.toRecord());
            }
            presenter.endGroup();
        }
    }
}

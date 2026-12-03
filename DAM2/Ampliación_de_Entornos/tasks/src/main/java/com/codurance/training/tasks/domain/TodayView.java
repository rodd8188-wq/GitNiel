package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;

public final class TodayView implements View {
    private final Calendar calendar;

    public TodayView(Calendar calendar) {
        this.calendar = calendar;
    }

    // Muestra las tareas pendientes que vencen hoy
    @Override
    public void display(ToDoList list, TaskPresenter presenter) {
        List<Task> dueToday = new ArrayList<>();
        list.forEachTask(task -> task.ifPendingAndDueOn(calendar.today(), dueToday::add));
        if (dueToday.isEmpty()) {
            return;
        }
        presenter.startGroup(new GroupRecord("Today"));
        for (Task task : dueToday) {
            presenter.task(task.toRecord());
        }
        presenter.endGroup();
    }
}

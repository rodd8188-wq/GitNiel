package com.codurance.training.tasks.infrastructure;

import java.io.PrintWriter;

import com.codurance.training.tasks.domain.GroupRecord;
import com.codurance.training.tasks.domain.TaskPresenter;
import com.codurance.training.tasks.domain.TaskRecord;

public final class ConsolePresenter implements TaskPresenter {
    private final PrintWriter out;
    private final boolean showProject;

    public ConsolePresenter(PrintWriter out, boolean showProject) {
        this.out = out;
        this.showProject = showProject;
    }

    // Escribe el titulo del grupo
    @Override
    public void startGroup(GroupRecord group) {
        out.println(group.getTitle());
    }

    // Escribe una linea con los datos de la tarea
    @Override
    public void task(TaskRecord task) {
        char mark = task.getStatus().equals("DONE") ? 'x' : ' ';
        String extras = "";
        if (showProject) {
            extras = "project: " + task.getProject();
        }
        if (!task.getDeadline().isEmpty()) {
            String deadline = "deadline: " + task.getDeadline();
            extras = extras.isEmpty() ? deadline : extras + ", " + deadline;
        }
        String line = String.format("    [%c] %s: %s", mark, task.getId(), task.getDescription());
        if (!extras.isEmpty()) {
            line = line + " (" + extras + ")";
        }
        out.println(line);
    }

    // Deja una linea en blanco al acabar el grupo
    @Override
    public void endGroup() {
        out.println();
    }
}

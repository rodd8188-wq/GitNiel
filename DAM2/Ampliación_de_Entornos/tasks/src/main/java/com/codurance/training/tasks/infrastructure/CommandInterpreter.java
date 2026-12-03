package com.codurance.training.tasks.infrastructure;

import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

import com.codurance.training.tasks.domain.Calendar;
import com.codurance.training.tasks.domain.CreationDateView;
import com.codurance.training.tasks.domain.Day;
import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.DeadlineView;
import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.DuplicateTaskIdException;
import com.codurance.training.tasks.domain.InvalidTaskIdException;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.ProjectNotFoundException;
import com.codurance.training.tasks.domain.ProjectView;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.TaskNotFoundException;
import com.codurance.training.tasks.domain.TodayView;
import com.codurance.training.tasks.domain.ToDoList;
import com.codurance.training.tasks.domain.View;

public final class CommandInterpreter {
    private final ToDoList list;
    private final Calendar calendar;
    private final PrintWriter out;
    // Vistas que se pueden pedir con "view by ..."
    private final Map<String, ViewOption> viewOptions = new LinkedHashMap<>();

    public CommandInterpreter(ToDoList list, Calendar calendar, PrintWriter out) {
        this.list = list;
        this.calendar = calendar;
        this.out = out;
        viewOptions.put("by project", new ViewOption(new ProjectView(), false));
        viewOptions.put("by date", new ViewOption(new CreationDateView(), true));
        viewOptions.put("by deadline", new ViewOption(new DeadlineView(), true));
    }

    // Lee una linea escrita por el usuario y ejecuta el comando
    public void execute(String commandLine) {
        String[] commandRest = commandLine.split(" ", 2);
        String command = commandRest[0];
        String rest = commandRest.length > 1 ? commandRest[1] : "";
        try {
            switch (command) {
                case "view":
                    view(rest);
                    break;
                case "today":
                    show(new TodayView(calendar), true);
                    break;
                case "add":
                    add(rest);
                    break;
                case "check":
                    withTask(rest, id -> list.check(id));
                    break;
                case "uncheck":
                    withTask(rest, id -> list.uncheck(id));
                    break;
                case "delete":
                    withTask(rest, id -> list.delete(id));
                    break;
                case "deadline":
                    deadline(rest);
                    break;
                case "help":
                    help();
                    break;
                default:
                    error(command);
                    break;
            }
        } catch (MissingArgumentException e) {
            out.printf("Missing arguments for the command \"%s\".%n", command);
        }
    }

    private void view(String name) {
        ViewOption option = viewOptions.get(name);
        if (option == null) {
            out.printf("I don't know how to view \"%s\".%n", name);
            return;
        }
        show(option.view, option.showProject);
    }

    private void show(View view, boolean showProject) {
        list.show(view, new ConsolePresenter(out, showProject));
    }

    private void add(String commandLine) {
        String[] subcommandRest = parts(commandLine, 2);
        String subcommand = subcommandRest[0];
        if (subcommand.equals("project")) {
            list.addProject(new ProjectName(subcommandRest[1]));
        } else if (subcommand.equals("task")) {
            addTask(subcommandRest[1]);
        }
    }

    private void addTask(String text) {
        String[] projectRest = parts(text, 2);
        String projectText = projectRest[0];
        String rest = projectRest[1];
        try {
            ProjectName project = new ProjectName(projectText);
            if (rest.startsWith("id=")) {
                // El usuario ha escrito su propio id
                String[] idDescription = parts(rest, 2);
                String idText = idDescription[0].substring(3);
                try {
                    list.addTask(project, new TaskId(idText), new Description(idDescription[1]));
                } catch (InvalidTaskIdException e) {
                    out.printf("Invalid ID \"%s\". Only letters and digits are allowed.%n", idText);
                } catch (DuplicateTaskIdException e) {
                    out.printf("There is already a task with the ID \"%s\".%n", idText);
                }
            } else {
                list.addTask(project, new Description(rest));
            }
        } catch (ProjectNotFoundException e) {
            out.printf("Could not find a project with the name \"%s\".%n", projectText);
        }
    }

    private void deadline(String text) {
        String[] idDate = parts(text, 2);
        Day day;
        try {
            day = new Day(LocalDate.parse(idDate[1]));
        } catch (DateTimeParseException e) {
            out.printf("Invalid date \"%s\". Use the format yyyy-MM-dd.%n", idDate[1]);
            return;
        }
        withTask(idDate[0], id -> list.changeDeadline(id, Deadline.on(day)));
    }

    // Convierte el texto en un id y ejecuta la accion, mostrando los errores
    private void withTask(String idText, TaskAction action) {
        if (idText.isEmpty()) {
            throw new MissingArgumentException();
        }
        try {
            action.apply(new TaskId(idText));
        } catch (InvalidTaskIdException e) {
            out.printf("Invalid ID \"%s\". Only letters and digits are allowed.%n", idText);
        } catch (TaskNotFoundException e) {
            out.printf("Could not find a task with an ID of %s.%n", idText);
        }
    }

    private void help() {
        out.println("Commands:");
        out.println("  view by project");
        out.println("  view by date");
        out.println("  view by deadline");
        out.println("  today");
        out.println("  add project <project name>");
        out.println("  add task <project name> [id=<custom ID>] <task description>");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println("  deadline <task ID> <yyyy-MM-dd>");
        out.println("  delete <task ID>");
        out.println();
    }

    private void error(String command) {
        out.printf("I don't know what the command \"%s\" is.%n", command);
    }

    // Divide el texto en el numero de partes pedido o falla si faltan
    private String[] parts(String text, int count) {
        String[] parts = text.split(" ", count);
        if (text.isEmpty() || parts.length < count) {
            throw new MissingArgumentException();
        }
        return parts;
    }

    // Accion que se aplica a una tarea concreta
    private interface TaskAction {
        void apply(TaskId id);
    }

    // Una vista y si debe mostrar el proyecto en cada tarea
    private static final class ViewOption {
        private final View view;
        private final boolean showProject;

        private ViewOption(View view, boolean showProject) {
            this.view = view;
            this.showProject = showProject;
        }
    }

    // Se lanza cuando el comando no trae todos sus datos
    private static final class MissingArgumentException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}

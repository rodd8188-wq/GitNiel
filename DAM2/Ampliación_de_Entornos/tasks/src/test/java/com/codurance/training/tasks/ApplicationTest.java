package com.codurance.training.tasks;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.io.StringReader;

import org.junit.Test;

import static java.lang.System.lineSeparator;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class ApplicationTest {
    private final FixedCalendar calendar = new FixedCalendar("2026-12-05");

    // Ejecuta los comandos y devuelve lo que sale por pantalla sin los "> "
    private String run(String... commands) {
        StringBuilder input = new StringBuilder();
        for (String command : commands) {
            input.append(command).append('\n');
        }
        input.append("quit\n");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintWriter out = new PrintWriter(bytes);
        new TaskList(new BufferedReader(new StringReader(input.toString())), out, calendar).run();
        out.flush();
        return bytes.toString().replace("> ", "");
    }

    // Une las lineas esperadas con el salto de linea del sistema
    private String lines(String... lines) {
        StringBuilder text = new StringBuilder();
        for (String line : lines) {
            text.append(line).append(lineSeparator());
        }
        return text.toString();
    }

    @Test
    public void viewByProjectKeepsTheOriginalBehaviour() {
        String output = run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "add project training",
                "add task training Four Elements of Simple Design",
                "add task training SOLID",
                "add task training Coupling and Cohesion",
                "add task training Primitive Obsession",
                "add task training Outside-In TDD",
                "add task training Interaction-Driven Design",
                "check 1",
                "check 3",
                "check 5",
                "check 6",
                "view by project");
        assertThat(output, is(lines(
                "secrets",
                "    [x] 1: Eat more donuts.",
                "    [ ] 2: Destroy all humans.",
                "",
                "training",
                "    [x] 3: Four Elements of Simple Design",
                "    [ ] 4: SOLID",
                "    [x] 5: Coupling and Cohesion",
                "    [x] 6: Primitive Obsession",
                "    [ ] 7: Outside-In TDD",
                "    [ ] 8: Interaction-Driven Design",
                "")));
    }

    @Test
    public void uncheckMarksTheTaskAsPendingAgain() {
        String output = run("add project p", "add task p one", "check 1", "uncheck 1", "view by project");
        assertThat(output, is(lines("p", "    [ ] 1: one", "")));
    }

    @Test
    public void showsErrorsForUnknownThings() {
        String output = run("add task nope x", "check 9", "uncheck 9", "dance");
        assertThat(output, is(lines(
                "Could not find a project with the name \"nope\".",
                "Could not find a task with an ID of 9.",
                "Could not find a task with an ID of 9.",
                "I don't know what the command \"dance\" is.")));
    }

    @Test
    public void helpListsTheCommands() {
        String output = run("help");
        assertThat(output.contains("deadline <task ID"), is(true));
        assertThat(output.contains("view by project"), is(true));
    }

    @Test
    public void deadlineIsShownInTheProjectView() {
        String output = run("add project p", "add task p one", "deadline 1 2026-12-10", "view by project");
        assertThat(output, is(lines("p", "    [ ] 1: one (deadline: 2026-12-10)", "")));
    }

    @Test
    public void deadlineShowsErrors() {
        String output = run("add project p", "add task p one", "deadline 1 tomorrow", "deadline 7 2026-12-10", "deadline 1");
        assertThat(output, is(lines(
                "Invalid date \"tomorrow\". Use the format yyyy-MM-dd.",
                "Could not find a task with an ID of 7.",
                "Missing arguments for the command \"deadline\".")));
    }

    @Test
    public void todayShowsOnlyPendingTasksDueToday() {
        String output = run(
                "add project p",
                "add task p due today",
                "add task p due tomorrow",
                "add task p already done",
                "add task p no deadline",
                "deadline 1 2026-12-05",
                "deadline 2 2026-12-06",
                "deadline 3 2026-12-05",
                "check 3",
                "today");
        assertThat(output, is(lines(
                "Today",
                "    [ ] 1: due today (project: p, deadline: 2026-12-05)",
                "")));
    }

    @Test
    public void todayShowsNothingWhenNoTaskIsDue() {
        assertThat(run("add project p", "add task p one", "today"), is(""));
    }

    @Test
    public void customIdsCanBeUsedInAllCommands() {
        String output = run(
                "add project p",
                "add task p id=write2 Write the report",
                "add task p Plain task",
                "check write2",
                "deadline write2 2026-12-05",
                "view by project");
        assertThat(output, is(lines(
                "p",
                "    [x] write2: Write the report (deadline: 2026-12-05)",
                "    [ ] 1: Plain task",
                "")));
    }

    @Test
    public void invalidOrRepeatedCustomIdsAreRejected() {
        String output = run(
                "add project p",
                "add task p id=bad-id x",
                "add task p id=a b",
                "add task p id=ok one",
                "add task p id=ok two",
                "check bad id");
        assertThat(output, is(lines(
                "Invalid ID \"bad-id\". Only letters and digits are allowed.",
                "There is already a task with the ID \"ok\".",
                "Invalid ID \"bad id\". Only letters and digits are allowed.")));
    }

    @Test
    public void generatedIdsSkipCustomIdsThatLookLikeNumbers() {
        String output = run("add project p", "add task p id=1 custom", "add task p generated", "view by project");
        assertThat(output, is(lines("p", "    [ ] 1: custom", "    [ ] 2: generated", "")));
    }

    @Test
    public void deleteRemovesTheTask() {
        String output = run("add project p", "add task p one", "add task p two", "delete 1", "delete 1", "view by project");
        assertThat(output, is(lines(
                "Could not find a task with an ID of 1.",
                "p",
                "    [ ] 2: two",
                "")));
    }

    @Test
    public void viewByDateGroupsTasksByTheirCreationDay() {
        String output = run("add project a", "add project b", "add task b first", "add task a second", "view by date");
        assertThat(output, is(lines(
                "2026-12-05",
                "    [ ] 2: second (project: a)",
                "    [ ] 1: first (project: b)",
                "")));
    }

    @Test
    public void viewByDeadlineOrdersByDateAndPutsTasksWithoutDeadlineLast() {
        String output = run(
                "add project p",
                "add task p later",
                "add task p none",
                "add task p sooner",
                "deadline 1 2026-12-20",
                "deadline 3 2026-12-07",
                "view by deadline");
        assertThat(output, is(lines(
                "2026-12-07",
                "    [ ] 3: sooner (project: p, deadline: 2026-12-07)",
                "",
                "2026-12-20",
                "    [ ] 1: later (project: p, deadline: 2026-12-20)",
                "",
                "No deadline",
                "    [ ] 2: none (project: p)",
                "")));
    }

    @Test
    public void unknownViewShowsAnError() {
        assertThat(run("view by color"), is(lines("I don't know how to view \"by color\".")));
    }

    @Test
    public void oldShowCommandIsGone() {
        assertThat(run("show"), is(lines("I don't know what the command \"show\" is.")));
    }
}

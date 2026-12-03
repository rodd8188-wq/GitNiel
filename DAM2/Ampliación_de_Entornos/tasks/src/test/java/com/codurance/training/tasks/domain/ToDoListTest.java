package com.codurance.training.tasks.domain;

import java.util.Arrays;

import org.junit.Test;

import com.codurance.training.tasks.FixedCalendar;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class ToDoListTest {
    private final FixedCalendar calendar = new FixedCalendar("2026-12-05");
    private final ToDoList list = new ToDoList(calendar);
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final ProjectName project = new ProjectName("p");

    @Test(expected = ProjectNotFoundException.class)
    public void cannotAddATaskToAMissingProject() {
        list.addTask(project, new Description("x"));
    }

    @Test(expected = TaskNotFoundException.class)
    public void cannotCheckAMissingTask() {
        list.check(new TaskId("1"));
    }

    @Test(expected = DuplicateTaskIdException.class)
    public void cannotRepeatAnId() {
        list.addProject(project);
        list.addTask(project, new TaskId("a"), new Description("one"));
        list.addTask(project, new TaskId("a"), new Description("two"));
    }

    @Test
    public void generatedIdsSkipIdsAlreadyTaken() {
        list.addProject(project);
        list.addTask(project, new TaskId("1"), new Description("custom"));
        list.addTask(project, new Description("generated"));
        list.show(new ProjectView(), presenter);
        assertThat(presenter.events, is(Arrays.asList("group p", "1 PENDING", "2 PENDING", "end")));
    }

    @Test
    public void checkAndUncheckChangeTheStatus() {
        list.addProject(project);
        list.addTask(project, new Description("one"));
        list.check(new TaskId("1"));
        list.show(new ProjectView(), presenter);
        list.uncheck(new TaskId("1"));
        list.show(new ProjectView(), presenter);
        assertThat(presenter.events, is(Arrays.asList(
                "group p", "1 DONE", "end", "group p", "1 PENDING", "end")));
    }

    @Test
    public void deleteRemovesTheTask() {
        list.addProject(project);
        list.addTask(project, new Description("one"));
        list.addTask(project, new Description("two"));
        list.delete(new TaskId("1"));
        list.show(new ProjectView(), presenter);
        assertThat(presenter.events, is(Arrays.asList("group p", "2 PENDING", "end")));
    }

    @Test(expected = TaskNotFoundException.class)
    public void cannotDeleteAMissingTask() {
        list.delete(new TaskId("1"));
    }

    @Test
    public void todayViewIgnoresDoneTasksAndOtherDays() {
        list.addProject(project);
        list.addTask(project, new Description("due"));
        list.addTask(project, new Description("done"));
        list.addTask(project, new Description("later"));
        list.changeDeadline(new TaskId("1"), Deadline.on(calendar.today()));
        list.changeDeadline(new TaskId("2"), Deadline.on(calendar.today()));
        list.changeDeadline(new TaskId("3"), Deadline.on(new Day(java.time.LocalDate.parse("2026-12-06"))));
        list.check(new TaskId("2"));
        list.show(new TodayView(calendar), presenter);
        assertThat(presenter.events, is(Arrays.asList("group Today", "1 PENDING", "end")));
    }

    @Test
    public void creationDateViewOrdersTheDays() {
        list.addProject(new ProjectName("a"));
        list.addProject(new ProjectName("b"));
        calendar.moveTo("2026-12-02");
        list.addTask(new ProjectName("a"), new Description("newer"));
        calendar.moveTo("2026-12-01");
        list.addTask(new ProjectName("b"), new Description("older"));
        list.show(new CreationDateView(), presenter);
        assertThat(presenter.events, is(Arrays.asList(
                "group 2026-12-01", "2 PENDING", "end", "group 2026-12-02", "1 PENDING", "end")));
    }
}

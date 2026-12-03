package com.codurance.training.tasks.domain;

import java.time.LocalDate;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.greaterThan;

public final class DeadlineTest {
    private final Day today = new Day(LocalDate.parse("2026-12-05"));
    private final Day tomorrow = new Day(LocalDate.parse("2026-12-06"));

    // Cuenta cuantas veces se ejecuta la accion
    private int timesDueOn(Deadline deadline, Day day) {
        int[] counter = {0};
        deadline.ifDueOn(day, () -> counter[0]++);
        return counter[0];
    }

    @Test
    public void runsTheActionWhenItIsDueOnThatDay() {
        assertThat(timesDueOn(Deadline.on(today), today), is(1));
    }

    @Test
    public void doesNotRunTheActionOnAnotherDay() {
        assertThat(timesDueOn(Deadline.on(tomorrow), today), is(0));
    }

    @Test
    public void noDeadlineIsNeverDue() {
        assertThat(timesDueOn(Deadline.none(), today), is(0));
    }

    @Test
    public void noDeadlineGoesAfterAnyDate() {
        assertThat(Deadline.on(tomorrow).compareTo(Deadline.none()), is(lessThan(0)));
        assertThat(Deadline.none().compareTo(Deadline.on(tomorrow)), is(greaterThan(0)));
    }

    @Test
    public void earlierDatesGoFirst() {
        assertThat(Deadline.on(today).compareTo(Deadline.on(tomorrow)), is(lessThan(0)));
    }

    @Test
    public void exportsNothingWhenThereIsNoDeadline() {
        StringBuilder exported = new StringBuilder();
        Deadline.none().exportTo(exported::append);
        assertThat(exported.toString(), is(""));
    }
}

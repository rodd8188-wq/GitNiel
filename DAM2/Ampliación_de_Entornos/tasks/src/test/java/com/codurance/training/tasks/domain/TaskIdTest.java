package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class TaskIdTest {
    @Test
    public void acceptsLettersAndDigits() {
        new TaskId("abc123");
        new TaskId("7");
    }

    @Test(expected = InvalidTaskIdException.class)
    public void rejectsSpaces() {
        new TaskId("a b");
    }

    @Test(expected = InvalidTaskIdException.class)
    public void rejectsSpecialCharacters() {
        new TaskId("a-b");
    }

    @Test(expected = InvalidTaskIdException.class)
    public void rejectsEmptyIds() {
        new TaskId("");
    }

    @Test
    public void idsWithTheSameValueAreEqual() {
        assertThat(new TaskId("x1").equals(new TaskId("x1")), is(true));
        assertThat(new TaskId("x1").equals(new TaskId("x2")), is(false));
    }
}

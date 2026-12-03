package com.codurance.training.tasks;

import java.time.LocalDate;

import com.codurance.training.tasks.domain.Calendar;
import com.codurance.training.tasks.domain.Day;

// Calendario falso para los tests: el dia lo elegimos nosotros
public final class FixedCalendar implements Calendar {
    private LocalDate date;

    public FixedCalendar(String date) {
        this.date = LocalDate.parse(date);
    }

    // Cambia el dia de "hoy"
    public void moveTo(String newDate) {
        this.date = LocalDate.parse(newDate);
    }

    @Override
    public Day today() {
        return new Day(date);
    }
}

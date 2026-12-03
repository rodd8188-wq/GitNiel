package com.codurance.training.tasks.infrastructure;

import java.time.LocalDate;

import com.codurance.training.tasks.domain.Calendar;
import com.codurance.training.tasks.domain.Day;

public final class SystemCalendar implements Calendar {
    // Devuelve el dia de hoy segun el reloj del ordenador
    @Override
    public Day today() {
        return new Day(LocalDate.now());
    }
}

package com.codurance.training.tasks.domain;

// Abstraccion para saber que dia es hoy (asi se puede cambiar en los tests)
public interface Calendar {
    Day today();
}

package com.codurance.training.tasks;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;

import com.codurance.training.tasks.domain.Calendar;
import com.codurance.training.tasks.domain.ToDoList;
import com.codurance.training.tasks.infrastructure.CommandInterpreter;
import com.codurance.training.tasks.infrastructure.SystemCalendar;

public final class TaskList {
    private static final String QUIT = "quit";

    private final BufferedReader in;
    private final PrintWriter out;
    private final CommandInterpreter interpreter;

    public static void main(String[] args) throws Exception {
        new TaskList().run();
    }

    public TaskList() {
        this(new BufferedReader(new InputStreamReader(System.in)), new PrintWriter(System.out));
    }

    public TaskList(BufferedReader in, PrintWriter out) {
        this(in, out, new SystemCalendar());
    }

    public TaskList(BufferedReader in, PrintWriter out, Calendar calendar) {
        this.in = in;
        this.out = out;
        this.interpreter = new CommandInterpreter(new ToDoList(calendar), calendar, out);
    }

    // Bucle principal: lee comandos hasta que se escribe quit
    public void run() {
        while (true) {
            out.print("> ");
            out.flush();
            String command;
            try {
                command = in.readLine();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            // Si ya no hay mas entrada tambien se termina
            if (command == null || command.equals(QUIT)) {
                break;
            }
            interpreter.execute(command);
        }
        out.flush();
    }
}

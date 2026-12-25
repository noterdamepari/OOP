package ru.nsu;

import java.util.Objects;

/**
 * Элемент списка задач (чекбокс [ ] или [x]).
 */
public class Task extends Element {
    private final boolean done;
    private final Element description;

    /**
     * Создаёт задачу с флагом выполнения и строковым описанием.
     */
    public Task(boolean done, String description) {
        this(done, new Text(description));
    }

    /**
     * Создаёт задачу с флагом выполнения и описанием в виде элемента.
     */
    public Task(boolean done, Element description) {
        this.done = done;
        this.description = description;
    }

    @Override
    public String toString() {
        return (done ? "- [x] " : "- [ ] ") + description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Task task = (Task) o;
        return done == task.done && Objects.equals(description, task.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(done, description);
    }
}

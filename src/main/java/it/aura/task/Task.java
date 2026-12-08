package it.aura.task;

public interface Task<T> {
    String getName();

    T execute();
}

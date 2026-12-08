package it.aura.task;

public interface ITask<T> {
    String getName();

    T execute();
}

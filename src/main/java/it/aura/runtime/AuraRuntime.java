package it.aura.runtime;

import it.aura.task.ITask;

public class AuraRuntime {
    private RuntimeState state;

    public AuraRuntime(){
        state = RuntimeState.STOPPED;
    }

    public void start(){
        if(state != RuntimeState.STOPPED)
            throw new IllegalStateException("Aura has already been started");
        state = RuntimeState.IDLE;
    }

    public <T> T executeTask(ITask<T> task){
        //Validation
        if(task == null)
            throw new IllegalArgumentException("Task cannot be null");

        startTask();
        try {
            return task.execute();
        }finally {
            completeTask();
        }
    }

    public void startTask(){
        switch (state){
            case STOPPED -> throw new IllegalStateException("Aura is stopped and cannot perform any task");
            case IDLE -> state = RuntimeState.RUNNING;
            case RUNNING -> throw new IllegalStateException("Aura is already performing a task");
        }
    }

    public void completeTask(){
        switch (state){
            case STOPPED -> throw new IllegalStateException("Aura is stopped and cannot complete any task");
            case IDLE -> throw new IllegalStateException("Aura is not performing any task");
            case RUNNING -> state = RuntimeState.IDLE;
        }
    }

    public void shutdown(){
        switch (state){
            case STOPPED -> throw new IllegalStateException("Aura is already stopped");
            case IDLE -> state = RuntimeState.STOPPED;
            case RUNNING -> throw new IllegalStateException("Aura is performing a task");
        }
    }

    public RuntimeState getState(){
        return state;
    }
}

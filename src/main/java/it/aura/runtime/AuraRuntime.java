package it.aura.runtime;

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

    public RuntimeState getState(){
        return state;
    }
}

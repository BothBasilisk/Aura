package it.aura.task;

public class PrintTask implements Task{
    private final String name;
    private final String message;

    public PrintTask(String name, String message){
        if(name == null || name.isBlank())
            throw new IllegalArgumentException("Task name cannot be null or blank");
        if(message == null)
            throw new IllegalArgumentException("Task message cannot be null");

        this.name = name;
        this.message = message;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void execute() {
        System.out.println(message);
    }
}

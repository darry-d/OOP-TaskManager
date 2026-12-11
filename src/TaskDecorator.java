import java.util.List;

public abstract class TaskDecorator extends Task {
    protected final Task wrappedTask;

    public TaskDecorator(Task wrappedTask) {
        super(wrappedTask.title, wrappedTask.description, wrappedTask.deadline, wrappedTask.status);
        this.id = wrappedTask.id;
        this.wrappedTask = wrappedTask;
    }

    @Override
    public String getTaskType() {
        return wrappedTask.getTaskType();
    }

    @Override
    public int getPriorityLevel() {
        return wrappedTask.getPriorityLevel();
    }

    @Override
    public String getStateName() {
        return wrappedTask.getStateName();
    }

    @Override
    public TaskCategory getCategory() {
        return wrappedTask.getCategory();
    }

    @Override
    public List<TaskTag> getTags() {
        return wrappedTask.getTags();
    }

    @Override
    public String toString() {
        return wrappedTask.toString();
    }
}
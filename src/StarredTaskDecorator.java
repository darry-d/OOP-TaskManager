public class StarredTaskDecorator extends TaskDecorator {
    public StarredTaskDecorator(Task wrappedTask) {
        super(wrappedTask);
    }

    @Override
    public int getPriorityLevel() {
        return wrappedTask.getPriorityLevel() + 5;
    }

    @Override
    public Task cloneTask() {
        return new StarredTaskDecorator(wrappedTask.cloneTask());
    }

    @Override
    public String toString() {
        return "[* ВАЖЛИВЕ] " + wrappedTask.toString();
    }
}
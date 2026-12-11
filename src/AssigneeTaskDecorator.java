public class AssigneeTaskDecorator extends TaskDecorator {
    private final String assignee;

    public AssigneeTaskDecorator(Task wrappedTask, String assignee) {
        super(wrappedTask);
        this.assignee = assignee;
    }

    public String getAssignee() {
        return assignee;
    }

    @Override
    public Task cloneTask() {
        return new AssigneeTaskDecorator(wrappedTask.cloneTask(), assignee);
    }

    @Override
    public String toString() {
        return wrappedTask.toString() + " (Виконавець: " + assignee + ")";
    }
}
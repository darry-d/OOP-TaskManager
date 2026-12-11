public class InProgressState implements TaskState {
    @Override
    public void next(Task task) {
        task.setState(new DoneState());
        task.status = TaskStatus.DONE;
        System.out.println("Завдання переведено у стан: Виконано");
    }

    @Override
    public void prev(Task task) {
        task.setState(new TodoState());
        task.status = TaskStatus.TODO;
        System.out.println("Завдання повернуто у стан: До виконання");
    }

    @Override
    public String getName() {
        return "В роботі";
    }
}

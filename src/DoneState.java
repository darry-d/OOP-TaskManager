public class DoneState implements TaskState {
    @Override
    public void next(Task task) {
        System.out.println("Завдання вже виконано.");
    }

    @Override
    public void prev(Task task) {
        task.setState(new InProgressState());
        task.status = TaskStatus.TODO;
        System.out.println("Завдання повернуто у роботу.");
    }

    @Override
    public String getName() {
        return "Виконано";
    }
}

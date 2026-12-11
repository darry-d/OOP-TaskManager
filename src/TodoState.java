public class TodoState implements TaskState {
    @Override
    public void next(Task task) {
        task.setState(new InProgressState());
        System.out.println("Завдання переведено у стан: В роботі");
    }

    @Override
    public void prev(Task task) {
        System.out.println("Завдання вже на початковому етапі.");
    }

    @Override
    public String getName() {
        return "До виконання";
    }
}

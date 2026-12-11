public class ConsoleObserver implements ProjectObserver {
    @Override
    public void onTaskEvent(String event, Task task) {
        System.out.println("[Сповіщення] " + event + ": " + task.title);
    }
}
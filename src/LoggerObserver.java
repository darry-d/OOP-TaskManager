public class LoggerObserver implements ProjectObserver {
    @Override
    public void onTaskEvent(String event, Task task) {
        ActionLogger.getInstance().log("Подія (" + event + "): " + task.title);
    }
}
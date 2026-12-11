import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class DeadlineWarningDecorator extends TaskDecorator {
    public DeadlineWarningDecorator(Task wrappedTask) {
        super(wrappedTask);
    }

    @Override
    public Task cloneTask() {
        return new DeadlineWarningDecorator(wrappedTask.cloneTask());
    }

    @Override
    public String toString() {
        LocalDate today = LocalDate.now();
        LocalDate deadlineDate = wrappedTask.getDeadlineDate();
        String badge;

        if (deadlineDate.equals(LocalDate.MAX)) {
            badge = "[БЕЗ ДАТИ]";
        } else if (deadlineDate.isBefore(today)) {
            badge = "[ПРОСТРОЧЕНО!]";
        } else if (ChronoUnit.DAYS.between(today, deadlineDate) <= 3) {
            badge = "[СКОРО ДЕДЛАЙН]";
        } else {
            badge = "[В ЧАСІ]";
        }

        return badge + " " + wrappedTask.toString();
    }
}
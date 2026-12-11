import java.util.List;
import java.util.stream.Collectors;

public class UrgentFilterStrategy implements FilterStrategy {
    @Override
    public List<Task> filter(List<Task> tasks) {
        return tasks.stream()
                .filter(t -> t instanceof UrgentTask)
                .collect(Collectors.toList());
    }
}
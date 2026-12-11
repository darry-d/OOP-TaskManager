import java.util.List;
import java.util.stream.Collectors;

public class IncompleteFilterStrategy implements FilterStrategy {
    @Override
    public List<Task> filter(List<Task> tasks) {
        return tasks.stream()
                .filter(t -> t.status != TaskStatus.DONE)
                .collect(Collectors.toList());
    }
}
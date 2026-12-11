import java.util.List;

public interface FilterStrategy {
    List<Task> filter(List<Task> tasks);
}
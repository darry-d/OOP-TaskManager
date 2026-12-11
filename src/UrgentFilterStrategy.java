import java.util.ArrayList;
import java.util.List;

public class UrgentFilterStrategy implements FilterStrategy {
    @Override
    public List<Task> filter(List<Task> tasks) {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (t instanceof UrgentTask) {
                result.add(t);
            }
        }
        return result;
    }
}

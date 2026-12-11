import java.util.ArrayList;
import java.util.List;

public class KeywordFilterStrategy implements FilterStrategy {
    private final String keyword;

    public KeywordFilterStrategy(String keyword) {
        this.keyword = keyword.toLowerCase();
    }

    @Override
    public List<Task> filter(List<Task> tasks) {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (t.title.toLowerCase().contains(keyword) || t.description.toLowerCase().contains(keyword)) {
                result.add(t);
            }
        }
        return result;
    }
}
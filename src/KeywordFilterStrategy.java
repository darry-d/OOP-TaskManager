import java.util.List;
import java.util.stream.Collectors;

public class KeywordFilterStrategy implements FilterStrategy {
    private final String keyword;

    public KeywordFilterStrategy(String keyword) {
        this.keyword = keyword.toLowerCase();
    }

    @Override
    public List<Task> filter(List<Task> tasks) {
        return tasks.stream()
                .filter(t -> t.title.toLowerCase().contains(keyword) || t.description.toLowerCase().contains(keyword))
                .collect(Collectors.toList());
    }
}
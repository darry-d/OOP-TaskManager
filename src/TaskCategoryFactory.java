import java.util.HashMap;
import java.util.Map;

public class TaskCategoryFactory {
    private static final Map<String, TaskCategory> cache = new HashMap<>();

    public static TaskCategory getCategory(String name) {
        String key = name.trim().toLowerCase();
        if (!cache.containsKey(key)) {
            String label = switch (key) {
                case "навчання" -> "[УНІВЕР]";
                case "робота" -> "[ПРОЄКТ]";
                case "особисте" -> "[ДІМ]";
                default -> "[ІНШЕ]";
            };
            cache.put(key, new TaskCategory(name.trim(), label));
        }
        return cache.get(key);
    }

    public static int getCacheSize() {
        return cache.size();
    }
}
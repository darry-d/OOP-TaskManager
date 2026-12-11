import java.util.HashMap;
import java.util.Map;

public class TaskTagFactory {
    private static final Map<String, TaskTag> cache = new HashMap<>();

    public static TaskTag getTag(String name) {
        String clean = name.trim().replace("#", "").toLowerCase();
        if (!cache.containsKey(clean)) {
            cache.put(clean, new TaskTag(clean));
        }
        return cache.get(clean);
    }

    public static int getCacheSize() {
        return cache.size();
    }
}
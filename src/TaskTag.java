import java.io.Serializable;

public class TaskTag implements Serializable {
    private final String name;

    public TaskTag(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "#" + name;
    }
}
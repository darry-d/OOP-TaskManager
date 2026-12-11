import java.io.Serializable;

public class TaskCategory implements Serializable {
    private final String name;
    private final String label;

    public TaskCategory(String name, String label) {
        this.name = name;
        this.label = label;
    }

    public String getName() {
        return name;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label + " " + name;
    }
}
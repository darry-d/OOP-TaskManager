import java.io.Serializable;

public interface TaskState extends Serializable {
    void next(Task task);
    void prev(Task task);
    String getName();
}
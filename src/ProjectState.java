import java.io.Serializable;

public interface ProjectState extends Serializable {
    boolean canModify();
    void next(Project project);
    void prev(Project project);
    String getName();
}
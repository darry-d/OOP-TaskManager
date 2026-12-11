public class ArchivedProjectState implements ProjectState {
    @Override
    public boolean canModify() {
        return false;
    }

    @Override
    public void next(Project project) {
        System.out.println("Проєкт вже в архіві.");
    }

    @Override
    public void prev(Project project) {
        project.setState(new PausedProjectState());
        System.out.println("Проєкт повернуто з архіву у стан: На паузі");
    }

    @Override
    public String getName() {
        return "Архівний";
    }
}
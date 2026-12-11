public class PausedProjectState implements ProjectState {
    @Override
    public boolean canModify() {
        return false;
    }

    @Override
    public void next(Project project) {
        project.setState(new ArchivedProjectState());
        System.out.println("Проєкт переведено у стан: Архівний");
    }

    @Override
    public void prev(Project project) {
        project.setState(new ActiveProjectState());
        System.out.println("Проєкт повернуто у стан: Активний");
    }

    @Override
    public String getName() {
        return "На паузі";
    }
}
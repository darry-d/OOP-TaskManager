public class ActiveProjectState implements ProjectState {
    @Override
    public boolean canModify() {
        return true;
    }

    @Override
    public void next(Project project) {
        project.setState(new PausedProjectState());
        System.out.println("Проєкт переведено у стан: На паузі");
    }

    @Override
    public void prev(Project project) {
        System.out.println("Проєкт вже активний.");
    }

    @Override
    public String getName() {
        return "Активний";
    }
}
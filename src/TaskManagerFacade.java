public class TaskManagerFacade {
    private Project project;
    private final Storage storage;
    private final TextStorage textStorage;
    private final BackupManager backupManager;
    private final String binFile;
    private final String txtFile;

    public TaskManagerFacade(Project project, Storage storage, TextStorage textStorage,
                             BackupManager backupManager, String binFile, String txtFile) {
        this.project = project;
        this.storage = storage;
        this.textStorage = textStorage;
        this.backupManager = backupManager;
        this.binFile = binFile;
        this.txtFile = txtFile;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public Task quickCreateTask(String title, String description, String deadline,
                                boolean urgent, String category, String tag) {
        if (!project.getState().canModify()) {
            System.out.println("Операцію відхилено: проєкт у стані '" + project.getStateName() + "'.");
            return null;
        }
        TaskFactory factory = urgent ? new UrgentTaskFactory() : new RegularTaskFactory();
        Task task = factory.createAndAdd(project, title, description, deadline);
        if (category != null && !category.trim().isEmpty()) {
            task.setCategory(category);
        }
        if (tag != null && !tag.trim().isEmpty()) {
            task.addTag(tag);
        }
        return task;
    }

    public void printCustomReport(TaskFormatter formatter) {
        project.taskRepository.getAll().stream()
                .sorted()
                .map(formatter::format)
                .forEach(System.out::println);
    }

    public void saveAllAndBackup() {
        storage.saveProject(project, binFile);
        textStorage.saveProjectToText(project, txtFile);
        backupManager.createZipBackup(binFile, txtFile);
        ActionLogger.getInstance().log("Повне збереження та бекап через TaskManagerFacade");
    }

    public String getProjectSummary() {
        int total = project.taskRepository.getAll().size();
        int urgentCount = project.filterTasks(new UrgentFilterStrategy()).size();
        int incompleteCount = project.filterTasks(new IncompleteFilterStrategy()).size();
        int totalPriority = project.getTotalPriorityScore();
        return "Проєкт: " + project.name +
                "\nСтан проєкту: " + project.getStateName() +
                "\nУсього завдань: " + total +
                "\nТермінових: " + urgentCount +
                "\nНевиконаних: " + incompleteCount +
                "\nСумарний бал пріоритету (reduce): " + totalPriority +
                "\nУ кеші категорій (Flyweight): " + TaskCategoryFactory.getCacheSize() +
                "\nУ кеші тегів (Flyweight): " + TaskTagFactory.getCacheSize();
    }
}
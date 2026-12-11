import java.io.Serializable;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class Project implements Serializable, Iterable<Task> {
    public String name;
    public Repository<Task> taskRepository;
    public Map<String, Task> tasksById;
    public Set<String> uniqueDeadlines;
    public Queue<Task> urgentQueue;

    private ProjectState state;
    private transient List<ProjectObserver> observers;

    public Project(String name) {
        this.name = name;
        this.taskRepository = new Repository<>();
        this.tasksById = new HashMap<>();
        this.uniqueDeadlines = new HashSet<>();
        this.urgentQueue = new ArrayDeque<>();
        this.state = new ActiveProjectState();
        this.observers = new ArrayList<>();
    }

    public Project(Project original, boolean isShallow) {
        this.name = original.name + " (Поверхнева копія)";
        this.taskRepository = original.taskRepository;
        this.tasksById = original.tasksById;
        this.uniqueDeadlines = original.uniqueDeadlines;
        this.urgentQueue = original.urgentQueue;
        this.state = original.getState();
        this.observers = new ArrayList<>();
    }

    public Project(Project original) {
        this.name = original.name + " (Глибока копія)";
        this.taskRepository = new Repository<>();
        this.tasksById = new HashMap<>();
        this.uniqueDeadlines = new HashSet<>();
        this.urgentQueue = new ArrayDeque<>();
        this.state = new ActiveProjectState();
        this.observers = new ArrayList<>();

        original.taskRepository.getAll().forEach(t -> this.addTask(t.cloneTask()));
    }

    public ProjectState getState() {
        if (state == null) {
            state = new ActiveProjectState();
        }
        return state;
    }

    public void setState(ProjectState state) {
        this.state = state;
    }

    public void nextState() {
        getState().next(this);
    }

    public void prevState() {
        getState().prev(this);
    }

    public String getStateName() {
        return getState().getName();
    }

    private List<ProjectObserver> getObservers() {
        if (observers == null) {
            observers = new ArrayList<>();
        }
        return observers;
    }

    public void addObserver(ProjectObserver observer) {
        if (!getObservers().contains(observer)) {
            getObservers().add(observer);
        }
    }

    public void removeObserver(ProjectObserver observer) {
        getObservers().remove(observer);
    }

    public void notifyObservers(String event, Task task) {
        getObservers().forEach(observer -> observer.onTaskEvent(event, task));
    }

    public void addTask(Task task) {
        if (!getState().canModify()) {
            System.out.println("Неможливо додати завдання: проєкт у стані '" + getStateName() + "'.");
            return;
        }
        this.taskRepository.add(task);
        this.tasksById.put(task.getId(), task);
        this.uniqueDeadlines.add(task.deadline);
        if (task instanceof UrgentTask) {
            this.urgentQueue.offer(task);
        }
        notifyObservers("Додано завдання", task);
    }

    public void removeTask(int index) throws TaskNotFoundException {
        if (!getState().canModify()) {
            System.out.println("Неможливо видалити завдання: проєкт у стані '" + getStateName() + "'.");
            return;
        }
        if (index < 0 || index >= taskRepository.getAll().size()) {
            throw new TaskNotFoundException("Помилка: Завдання з номером " + (index + 1) + " не знайдено в базі!", index + 1);
        }

        Task taskToRemove = taskRepository.getAll().get(index);
        taskRepository.remove(taskToRemove);
        tasksById.remove(taskToRemove.getId());
        urgentQueue.remove(taskToRemove);

        uniqueDeadlines.clear();
        taskRepository.getAll().stream()
                .map(t -> t.deadline)
                .forEach(uniqueDeadlines::add);

        notifyObservers("Видалено завдання", taskToRemove);
    }

    public void changeTaskState(Task task, boolean forward) {
        if (!getState().canModify()) {
            System.out.println("Неможливо змінити статус: проєкт у стані '" + getStateName() + "'.");
            return;
        }
        if (forward) {
            task.nextState();
        } else {
            task.prevState();
        }
        notifyObservers("Змінено стан (" + task.getStateName() + ")", task);
    }

    public List<Task> filterTasks(FilterStrategy strategy) {
        return strategy.filter(taskRepository.getAll());
    }

    public List<String> formatTasks(TaskFormatter formatter) {
        return taskRepository.getAll().stream()
                .map(formatter::format)
                .collect(Collectors.toList());
    }

    public List<Task> findByCondition(Predicate<Task> condition) {
        return taskRepository.getAll().stream()
                .filter(condition)
                .sorted(Task.BY_TITLE)
                .collect(Collectors.toList());
    }

    public List<String> extractTaskData(Function<Task, String> mapper) {
        return taskRepository.getAll().stream()
                .map(mapper)
                .collect(Collectors.toList());
    }

    public void applyToAllTasks(Consumer<Task> action) {
        taskRepository.getAll().forEach(action);
    }

    public Task findOrCreateTask(String title, Supplier<Task> defaultSupplier) {
        return findTaskByTitle(title).orElseGet(() -> {
            Task created = defaultSupplier.get();
            addTask(created);
            return created;
        });
    }

    public int getTotalPriorityScore() {
        return taskRepository.getAll().stream()
                .map(Task::getPriorityLevel)
                .reduce(0, Integer::sum);
    }

    public Optional<Task> findTaskByTitle(String title) {
        return taskRepository.getAll().stream()
                .filter(t -> t.title.equalsIgnoreCase(title))
                .findFirst();
    }

    public Optional<Task> findTaskById(String id) {
        return Optional.ofNullable(tasksById.get(id));
    }

    public Optional<Task> findFirstUrgentTask() {
        return Optional.ofNullable(urgentQueue.peek());
    }

    @Override
    public Iterator<Task> iterator() {
        return new TaskIterator();
    }

    private class TaskIterator implements Iterator<Task> {
        private int currentIndex = 0;

        @Override
        public boolean hasNext() {
            return currentIndex < taskRepository.getAll().size();
        }

        @Override
        public Task next() {
            if (!hasNext()) {
                throw new NoSuchElementException("Більше завдань у проєкті немає.");
            }
            return taskRepository.getAll().get(currentIndex++);
        }
    }
}
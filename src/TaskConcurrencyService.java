import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class TaskConcurrencyService {
    private int unsafeCounter = 0;
    private int safeCounter = 0;

    private synchronized void incrementSafe() {
        safeCounter++;
    }

    public void runParallelAnalysis(List<Task> tasks) {
        List<Task> snapshot = new ArrayList<>(tasks);
        String[] results = new String[3];

        Thread urgentThread = new Thread(() -> {
            long urgentCount = snapshot.stream().filter(t -> t instanceof UrgentTask).count();
            int urgentPriority = snapshot.stream()
                    .filter(t -> t instanceof UrgentTask)
                    .map(Task::getPriorityLevel)
                    .reduce(0, Integer::sum);
            results[0] = "[Потік 1] Термінових завдань: " + urgentCount + ", сумарний пріоритет: " + urgentPriority;
        });

        Thread deadlineThread = new Thread(() -> {
            long activeCount = snapshot.stream().filter(t -> t.status != TaskStatus.DONE).count();
            Optional<LocalDate> nearest = snapshot.stream()
                    .map(Task::getDeadlineDate)
                    .filter(d -> !d.equals(LocalDate.MAX))
                    .min(LocalDate::compareTo);
            String dateStr = nearest
                    .map(d -> d.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")))
                    .orElse("немає");
            results[1] = "[Потік 2] Невиконаних завдань: " + activeCount + ", найближчий дедлайн: " + dateStr;
        });

        Thread metaThread = new Thread(() -> {
            long uniqueCategories = snapshot.stream()
                    .map(t -> t.getCategory().getName())
                    .distinct()
                    .count();
            int totalTags = snapshot.stream()
                    .map(t -> t.getTags().size())
                    .reduce(0, Integer::sum);
            results[2] = "[Потік 3] Унікальних категорій: " + uniqueCategories + ", усього призначено тегів: " + totalTags;
        });

        urgentThread.start();
        deadlineThread.start();
        metaThread.start();

        try {
            urgentThread.join();
            deadlineThread.join();
            metaThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\n--- Результати паралельного аналізу (3 потоки + join) ---");
        for (String line : results) {
            System.out.println(line);
        }
    }

    public void demonstrateSynchronization() {
        int threadsCount = 4;
        int incrementsPerThread = 50_000;
        int expected = threadsCount * incrementsPerThread;

        unsafeCounter = 0;
        Thread[] unsafeThreads = new Thread[threadsCount];
        for (int i = 0; i < threadsCount; i++) {
            unsafeThreads[i] = new Thread(() -> {
                for (int j = 0; j < incrementsPerThread; j++) {
                    unsafeCounter++;
                }
            });
            unsafeThreads[i].start();
        }
        for (Thread t : unsafeThreads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        safeCounter = 0;
        Thread[] safeThreads = new Thread[threadsCount];
        for (int i = 0; i < threadsCount; i++) {
            safeThreads[i] = new Thread(() -> {
                for (int j = 0; j < incrementsPerThread; j++) {
                    incrementSafe();
                }
            });
            safeThreads[i].start();
        }
        for (Thread t : safeThreads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        System.out.println("\n--- Порівняння доступу до спільного лічильника ---");
        System.out.println("Очікуваний результат:            " + expected);
        System.out.println("БЕЗ synchronized (race condition): " + unsafeCounter);
        System.out.println("ІЗ synchronized:                   " + safeCounter);
    }

    public void runProducerConsumerDemo(List<Task> tasks) {
        List<Task> source = new ArrayList<>(tasks);
        if (source.isEmpty()) {
            source.add(new RegularTask("Демо 1", "Перевірка черги", "20.12.2026", TaskStatus.TODO));
            source.add(new UrgentTask("Демо 2", "Термінова обробка", "21.12.2026", TaskStatus.TODO));
            source.add(new RegularTask("Демо 3", "Фінальний крок", "22.12.2026", TaskStatus.TODO));
        }

        BlockingQueue<Task> queue = new ArrayBlockingQueue<>(2);
        Task poisonPill = new RegularTask("__STOP__", "", "", TaskStatus.DONE);

        Thread producer = new Thread(() -> {
            try {
                for (Task t : source) {
                    queue.put(t);
                    System.out.println("[Виробник] Передав у чергу: " + t.title);
                    Thread.sleep(100);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                try {
                    queue.put(poisonPill);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });

        Thread consumer = new Thread(() -> {
            try {
                while (true) {
                    Task t = queue.take();
                    if (t == poisonPill) {
                        break;
                    }
                    Thread.sleep(200);
                    System.out.println("[Споживач] Обробив завдання: " + t.title + " (" + t.getTaskType() + ")");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        System.out.println("\n--- Сценарій Виробник-Споживач (BlockingQueue) ---");
        producer.start();
        consumer.start();

        try {
            producer.join();
            consumer.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("Обробку черги завершено, потоки коректно зупинено.");
    }
}
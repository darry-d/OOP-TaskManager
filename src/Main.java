import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.function.*;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String correctPin = "1234";
        java.io.Console console = System.console();
        String enteredPin;

        if (console != null) {
            char[] pinChars = console.readPassword("Введіть PIN-код для входу (прихований ввід через Console): ");
            enteredPin = new String(pinChars);
        } else {
            System.out.print("Введіть PIN-код для входу (стандартний 1234): ");
            enteredPin = scanner.nextLine();
        }

        if (!enteredPin.equals(correctPin)) {
            System.out.println("Невірний PIN-код. Доступ заборонено.");
            return;
        }
        Storage storage = new Storage();
        ActionLogger logger = ActionLogger.getInstance();
        logger.log("Запуск застосунку");
        BackupManager backupManager = new BackupManager();
        TextStorage textStorage = new TextStorage();
        String filename = "my_tasks.dat";

        System.out.println("=== Менеджер завдань ===");

        Project myProject = storage.loadProject(filename);
        if (myProject == null) {
            myProject = new Project("Головний проєкт");
        }
        ConsoleObserver consoleObserver = new ConsoleObserver();
        LoggerObserver loggerObserver = new LoggerObserver();
        myProject.addObserver(consoleObserver);
        myProject.addObserver(loggerObserver);
        boolean consoleNotifyOn = true;
        TaskManagerFacade apiFacade = new TaskManagerFacade(myProject, storage, textStorage, backupManager, filename, "tasks_db.txt");
        TaskConcurrencyService concurrencyService = new TaskConcurrencyService();

        boolean isRunning = true;

        while (isRunning) {
            System.out.println("\n[1] Показати завдання (сторінками)");
            System.out.println("[2] Додати нове завдання");
            System.out.println("[3] Позначити як ВИКОНАНО");
            System.out.println("[4] Видалити завдання");
            System.out.println("[5] Зберегти та вийти");
            System.out.println("[6] Демонстрація копіювання (Shallow vs Deep)");
            System.out.println("[7] Згенерувати звіт (instanceof & Record)");
            System.out.println("[8] Безпечний пошук (Optional)");
            System.out.println("[9] Експорт завдань у TXT (Wildcard)");
            System.out.println("[10] Швидке додавання рядком (Методи String)");
            System.out.println("[11] Згенерувати красивий звіт (StringBuilder + PrintWriter)");
            System.out.println("[12] Провести бенчмарк (String vs StringBuilder)");
            System.out.println("[13] Очистити застарілі логи (NIO.2)");
            System.out.println("[14] Створити ZIP-бекап даних");
            System.out.println("[15] Відновити дані з останнього ZIP-бекапу");
            System.out.println("[16] Зберегти дані у TXT-базу (BufferedWriter)");
            System.out.println("[17] Завантажити дані з TXT-бази (BufferedReader)");
            System.out.println("[18] Колекції та власний ітератор (for-each)");
            System.out.println("[19] Сортування списку (Comparable + 2 Comparator)");
            System.out.println("[20] Пошук дедлайнів у TreeMap (найближчий та діапазон)");
            System.out.println("[21] Власне бінарне дерево пошуку (BST)");
            System.out.println("[22] Бенчмарк: ArrayList vs LinkedList");
            System.out.println("[23] Продублювати завдання (Прототип)");
            System.out.println("[24] Перевірити потокостійкого Одинака (Singleton)");
            System.out.println("[25] Змінити стан завдання (Стан)");
            System.out.println("[26] Змінити стан проєкту (Стан)");
            System.out.println("[27] Фільтрація завдань (Стратегія)");
            System.out.println("[28] Увімкнути/вимкнути сповіщення (Спостерігач)");
            System.out.println("[29] Категорії та теги завдання (Легковаговик)");
            System.out.println("[30] Оформити завдання через Декоратори");
            System.out.println("[31] Робота через API-Фасад");
            System.out.println("[32] Лямбди, Stream API та функціональні інтерфейси");
            System.out.println("[33] Паралельний аналіз завдань (3 потоки + join)");
            System.out.println("[34] Синхронізація: до і після synchronized");
            System.out.println("[35] Виробник-Споживач (BlockingQueue)");
            System.out.print("Оберіть дію: ");

            String choice = scanner.nextLine().trim();
            try {
            switch (choice) {
                case "1":
                    showTasksPaginated(myProject, scanner);
                    logger.log("Перегляд списку завдань");

                    break;
                case "2":
                    if (!myProject.getState().canModify()) {
                        System.out.println("Неможливо додати завдання: проєкт у стані '" + myProject.getStateName() + "'.");
                        break;
                    }
                    try {
                        String title = "";
                        boolean isTitleValid = false;

                        String titleRegex = "^[^;]+$";

                        while (!isTitleValid) {
                            System.out.print("Назва: ");
                            title = scanner.nextLine();

                            if (title.trim().isEmpty()) {
                                System.out.println("Помилка: Назва не може бути порожньою!");
                            } else if (title.matches(titleRegex)) {
                                isTitleValid = true;
                            } else {
                                System.out.println("Помилка: Назва не може містити символ ';' (він використовується системою).");
                            }
                        }

                        String desc = "";
                        while (desc.trim().isEmpty()) {
                            System.out.print("Опис: ");
                            desc = scanner.nextLine();
                        }

                        String deadline = "";
                        boolean isDeadlineValid = false;

                        String deadlineRegex = "^\\d{2}\\.\\d{2}\\.\\d{4}$";

                        while (!isDeadlineValid) {
                            System.out.print("Дедлайн (ДД.ММ.РРРР): ");
                            deadline = scanner.nextLine();


                            if (deadline.matches(deadlineRegex)) {
                                isDeadlineValid = true;
                            } else {
                                System.out.println("Помилка: Неправильний формат! Використовуйте суворо ДД.ММ.РРРР (наприклад, 14.10.2026).");
                            }
                        }

                        String typeChoice = "";
                        boolean isTypeValid = false;

                        while (!isTypeValid) {
                            System.out.print("Яке це завдання? [1] Звичайне, [2] Термінове: ");
                            typeChoice = scanner.nextLine();

                            try {

                                String typeRegex = "^[12]$";

                                if (!typeChoice.matches(typeRegex)) {
                                    throw new InvalidTaskDataException("Помилка: Невідомий тип завдання. Вводьте лише 1 або 2.");
                                }
                                isTypeValid = true;
                            } catch (InvalidTaskDataException e) {
                                System.out.println(e.getMessage());
                            }
                        }

                        TaskFactory factory = typeChoice.equals("1")
                                ? new RegularTaskFactory()
                                : new UrgentTaskFactory();
                        factory.createAndAdd(myProject, title, desc, deadline);
                        System.out.println("Завдання додано!");

                    } catch (java.time.format.DateTimeParseException e) {
                        System.out.println("Помилка: Неправильний формат дати! Використовуйте ДД.ММ.РРРР");
                    }
                    break;
                case "3":
                    System.out.print("Введіть номер завдання: ");
                    try {
                        int updateIndex = Integer.parseInt(scanner.nextLine()) - 1;
                        if (updateIndex >= 0 && updateIndex < myProject.taskRepository.getAll().size()) {
                            myProject.taskRepository.getAll().get(updateIndex).status = TaskStatus.DONE;
                            System.out.println("Статус оновлено на ВИКОНАНО!");
                        } else {
                            System.out.println("Невірний номер.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Будь ласка, введіть число.");
                    }
                    break;
                case "4":
                    if (!myProject.getState().canModify()) {
                        System.out.println("Неможливо додати завдання: проєкт у стані '" + myProject.getStateName() + "'.");
                        break;
                    }
                    System.out.print("Введіть номер завдання для видалення: ");
                    try {
                        int deleteIndex = Integer.parseInt(scanner.nextLine()) - 1;
                        myProject.removeTask(deleteIndex);
                        System.out.println("Завдання видалено!");
                        logger.log("Видалено завдання за індексом " + (deleteIndex + 1));
                    } catch (NumberFormatException e) {
                        System.out.println("Будь ласка, введіть коректне число.");
                    } catch (TaskNotFoundException e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case "5":
                    storage.saveProject(myProject, filename);
                    logger.log("Збереження та вихід із застосунку");
                    isRunning = false;
                    break;

                case "6":
                    System.out.println("\n--- Демонстрація копіювання ---");

                    Project shallowCopy = new Project(myProject, true);
                    Project deepCopy = new Project(myProject);

                    myProject.addTask(new RegularTask("Тест копіювання", "Опис", "01.01.2027", TaskStatus.TODO));
                    System.out.println("Ми додали тестове завдання в ОРИГІНАЛЬНИЙ проєкт.");

                    System.out.println("Кількість завдань у Поверхневій копії: " + shallowCopy.taskRepository.getAll().size());
                    System.out.println("Кількість завдань у Глибокій копії: " + deepCopy.taskRepository.getAll().size());

                    System.out.println("\nВисновок: Поверхнева копія змінилася разом з оригіналом (бо вони ділять один список).");
                    System.out.println("Глибока копія залишилася недоторканою (бо вона має власний список).");

                    try {
                        myProject.removeTask(myProject.taskRepository.getAll().size() - 1);
                    } catch (TaskNotFoundException e) {

                    }
                    break;

                case "7":
                    int total = myProject.taskRepository.getAll().size();
                    int urgentCount = 0;

                    for (Task t : myProject.taskRepository.getAll()) {
                        if (t instanceof UrgentTask) {
                            urgentCount++;
                        }
                    }

                    TaskReport report = new TaskReport(myProject.name, total, urgentCount);

                    System.out.println("\n--- ЗВІТ ПРОЄКТУ ---");
                    System.out.println("Проєкт: " + report.projectName());
                    System.out.println("Всього завдань: " + report.totalTasks());
                    System.out.println("З них ТЕРМІНОВИХ: " + report.urgentTasksCount());
                    break;
                case "8":
                    System.out.println("\n--- БЕЗПЕЧНИЙ ПОШУК ---");
                    System.out.print("Введіть назву завдання: ");
                    String searchTitle = scanner.nextLine();


                    java.util.Optional<Task> found = myProject.findTaskByTitle(searchTitle);


                    if (found.isPresent()) {
                        System.out.println("Знайдено: " + found.get().title + " (Дедлайн: " + found.get().deadline + ")");
                    } else {
                        System.out.println("Завдання з такою назвою не знайдено.");
                    }
                    break;
                case "9":
                    if (myProject.taskRepository.getAll().isEmpty()) {
                        System.out.println("Список порожній, експортувати нічого.");
                    } else {

                        exportTasksToTxt(myProject.taskRepository.getAll(), "tasks_export.txt");
                    }
                    break;
                case "10":
                    System.out.println("\n--- Швидке додавання (CSV-рядок) ---");
                    System.out.println("Введіть завдання у форматі: Тип; Назва; Опис; Дедлайн");
                    System.out.println("Приклад: термінове; Зробити лабу; Дуже довгий опис; 20/10/2026");
                    System.out.print("Ввід: ");
                    String csvInput = scanner.nextLine();


                    String[] parts = csvInput.split(";");

                    if (parts.length != 4) {
                        System.out.println("Помилка: Неправильний формат. Має бути рівно 4 частини, розділені ';'.");
                        break;
                    }


                    String rawType = parts[0].trim();
                    String rawTitle = parts[1].trim();
                    String rawDesc = parts[2].trim();
                    String rawDate = parts[3].trim();


                    String normalizedType = rawType.toLowerCase();


                    if (rawDesc.length() > 20) {
                        rawDesc = rawDesc.substring(0, 17) + "...";
                    }


                    String safeDate = rawDate.replace("/", ".").replace("-", ".");

                    if (!safeDate.matches("^\\d{2}\\.\\d{2}\\.\\d{4}$")) {
                        System.out.println("Помилка: Дата має бути у форматі ДД.ММ.РРРР (навіть після автовиправлення).");
                        break;
                    }


                    TaskFactory csvFactory;
                    if (normalizedType.equals("термінове")) {
                        csvFactory = new UrgentTaskFactory();
                    } else if (normalizedType.equals("звичайне")) {
                        csvFactory = new RegularTaskFactory();
                    } else {
                        System.out.println("Помилка: Тип завдання має бути словом 'звичайне' або 'термінове'.");
                        break;
                    }
                    csvFactory.createAndAdd(myProject, rawTitle, rawDesc, safeDate);
                    System.out.println("Завдання успішно додано з рядка");
                    break;
                case "11":
                    if (myProject.taskRepository.getAll().isEmpty()) {
                        System.out.println("Список порожній, звітувати нічого.");
                        break;
                    }

                    System.out.println("\nГенеруємо звіт...");

                    StringBuilder sb = new StringBuilder();


                    sb.append("==============================================================\n");
                    sb.append(String.format("| %-3s | %-12s | %-12s | %-22s |\n", "ID", "Тип", "Дедлайн", "Назва завдання"));
                    sb.append("--------------------------------------------------------------\n");

                    int counter = 1;
                    for (Task t : myProject.taskRepository.getAll()) {
                        sb.append("| ");
                        sb.append(String.format("%-3d", counter++));
                        sb.append(" | ");
                        sb.append(String.format("%-12s", t.getTaskType()));
                        sb.append(" | ");
                        sb.append(String.format("%-12s", t.deadline));
                        sb.append(" | ");

                        String shortTitle = t.title.length() > 20 ? t.title.substring(0, 19) + "…" : t.title;
                        sb.append(String.format("%-22s", shortTitle));
                        sb.append(" |\n");
                    }

                    sb.append("==============================================================\n");
                    sb.append("Загальна кількість завдань: ").append(myProject.taskRepository.getAll().size()).append("\n");
                    sb.append("Звіт згенеровано автоматично.\n");

                    String finalReport = sb.toString();

                    System.out.println(finalReport);


                    try (java.io.PrintWriter pw = new java.io.PrintWriter("beautiful_report.txt", "UTF-8")) {
                        pw.print(finalReport);
                        System.out.println("Звіт успішно збережено у файл 'beautiful_report.txt'.");
                    } catch (Exception e) {
                        System.out.println("Помилка запису файлу звіту: " + e.getMessage());
                    }
                    break;
                case "12":
                    System.out.println("\n--- Бенчмарк: String (+) vs StringBuilder ---");
                    int iterations = 100_000;
                    System.out.println("Кількість ітерацій: " + iterations);

                    // Тест 1: Звичайний String (+)
                    System.out.println("Тестуємо звичайний String (зачекайте, це може зайняти кілька секунд)...");
                    long startTimeString = System.currentTimeMillis();
                    String testStr = "";
                    for (int i = 0; i < iterations; i++) {
                        testStr += "a";
                    }
                    long endTimeString = System.currentTimeMillis();
                    long durationString = endTimeString - startTimeString;

                    // Тест 2: StringBuilder
                    System.out.println("Тестуємо StringBuilder...");
                    long startTimeBuilder = System.currentTimeMillis();
                    StringBuilder testBuilder = new StringBuilder();
                    for (int i = 0; i < iterations; i++) {
                        testBuilder.append("a"); // Склеюємо через append
                    }
                    long endTimeBuilder = System.currentTimeMillis();
                    long durationBuilder = endTimeBuilder - startTimeBuilder;

                    // Виводимо результати
                    System.out.println("=========================================");
                    System.out.println("Час роботи String (+):    " + durationString + " мс");
                    System.out.println("Час роботи StringBuilder: " + durationBuilder + " мс");
                    System.out.println("=========================================");

                    // Висновок
                    System.out.println("ВИСНОВОК: Оскільки об'єкти String є незмінними, кожна операція '+' створює новий");
                    System.out.println("об'єкт у пам'яті, що призводить до додаткових витрат часу. Клас StringBuilder");
                    System.out.println("модифікує текст всередині існуючого об'єкта, що робить його значно ефективнішим.");
                    break;
                case "13":
                    logger.cleanOldLogs();
                    break;
                case "14":
                    storage.saveProject(myProject, filename);
                    backupManager.createZipBackup(filename, "tasks_db.txt");
                    logger.log("Створено ZIP-бекап даних");
                    break;
                case "15":
                    if (backupManager.restoreFromLatestBackup()) {
                        Project restored = storage.loadProject(filename);
                        if (restored != null) {
                            myProject = restored;
                        }
                        logger.log("Відновлено дані з ZIP-бекапу");
                    }
                    break;
                case "16":
                    textStorage.saveProjectToText(myProject, "tasks_db.txt");
                    logger.log("Збережено проєкт у текстовий файл tasks_db.txt");
                    break;
                case "17":
                    Project textLoaded = textStorage.loadProjectFromText("tasks_db.txt");
                    if (textLoaded != null) {
                        myProject = textLoaded;
                        logger.log("Завантажено проєкт із текстового файлу tasks_db.txt");
                    }
                    break;
                case "18":
                    if (myProject.taskRepository.getAll().isEmpty()) {
                        System.out.println("Список порожній, додайте хоча б кілька завдань.");
                        break;
                    }
                    System.out.println("\n--- Обхід через власний Iterator (for-each) ---");
                    for (Task t : myProject) {
                        System.out.println("- " + t.title + " [" + t.getTaskType() + ", " + t.deadline + "]");
                    }
                    System.out.println("\nSet (унікальні дедлайни): " + myProject.uniqueDeadlines);
                    String firstId = myProject.taskRepository.getAll().get(0).getId();
                    System.out.println("Map (пошук за ID " + firstId + "): " + myProject.findTaskById(firstId).orElse(null));
                    Optional<Task> firstUrgent = myProject.findFirstUrgentTask();
                    if (firstUrgent.isPresent()) {
                        System.out.println("Queue (перше термінове в черзі): " + firstUrgent.get().title);
                    } else {
                        System.out.println("Queue (черга термінових): порожня");
                    }
                    break;

                case "19":
                    if (myProject.taskRepository.getAll().isEmpty()) {
                        System.out.println("Список порожній, сортувати нічого.");
                        break;
                    }
                    List<Task> sortable = new ArrayList<>(myProject.taskRepository.getAll());

                    Collections.sort(sortable);
                    System.out.println("\n--- 1. Comparable (за дедлайном) ---");
                    for (Task t : sortable) {
                        System.out.println(t.deadline + " | " + t.title + " | пріоритет: " + t.getPriorityLevel());
                    }

                    sortable.sort(Task.BY_TITLE);
                    System.out.println("\n--- 2. Comparator (за назвою) ---");
                    for (Task t : sortable) {
                        System.out.println(t.title + " | " + t.deadline + " | пріоритет: " + t.getPriorityLevel());
                    }

                    sortable.sort(Task.BY_PRIORITY);
                    System.out.println("\n--- 3. Comparator (за пріоритетом) ---");
                    for (Task t : sortable) {
                        System.out.println("пріоритет: " + t.getPriorityLevel() + " | " + t.title + " | " + t.deadline);
                    }
                    break;

                case "20":
                    if (myProject.taskRepository.getAll().isEmpty()) {
                        System.out.println("Список порожній.");
                        break;
                    }
                    NavigableMap<LocalDate, List<Task>> byDate = new TreeMap<>();
                    for (Task t : myProject) {
                        LocalDate date = t.getDeadlineDate();
                        if (!date.equals(LocalDate.MAX)) {
                            if (!byDate.containsKey(date)) {
                                byDate.put(date, new ArrayList<>());
                            }
                            byDate.get(date).add(t);
                        }
                    }

                    if (byDate.isEmpty()) {
                        System.out.println("Немає завдань із коректною датою дедлайну.");
                        break;
                    }

                    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy");
                    try {
                        System.out.print("Введіть дату для пошуку найближчого дедлайну (ДД.ММ.РРРР): ");
                        LocalDate target = LocalDate.parse(scanner.nextLine(), fmt);
                        Map.Entry<LocalDate, List<Task>> nearest = byDate.ceilingEntry(target);
                        if (nearest != null) {
                            System.out.println("Найближчий дедлайн: " + nearest.getKey().format(fmt) + " -> " + nearest.getValue());
                        } else {
                            System.out.println("Після цієї дати завдань немає.");
                        }

                        System.out.print("Початок діапазону (ДД.ММ.РРРР): ");
                        LocalDate from = LocalDate.parse(scanner.nextLine(), fmt);
                        System.out.print("Кінець діапазону (ДД.ММ.РРРР): ");
                        LocalDate to = LocalDate.parse(scanner.nextLine(), fmt);

                        if (from.isAfter(to)) {
                            System.out.println("Початкова дата не може бути пізнішою за кінцеву.");
                            break;
                        }

                        NavigableMap<LocalDate, List<Task>> range = byDate.subMap(from, true, to, true);
                        System.out.println("Завдання у діапазоні:");
                        if (range.isEmpty()) {
                            System.out.println("Нічого не знайдено.");
                        } else {
                            for (Map.Entry<LocalDate, List<Task>> entry : range.entrySet()) {
                                System.out.println(entry.getKey().format(fmt) + ": " + entry.getValue());
                            }
                        }
                    } catch (DateTimeParseException e) {
                        System.out.println("Неправильний формат дати. Потрібно ДД.ММ.РРРР.");
                    }
                    break;

                case "21":
                    if (myProject.taskRepository.getAll().isEmpty()) {
                        System.out.println("Список порожній, дерево не з чого будувати.");
                        break;
                    }
                    TaskBST bst = new TaskBST();
                    for (Task t : myProject) {
                        bst.insert(t);
                    }
                    System.out.println("\n--- BST: in-order (за алфавітом назв) ---");
                    bst.printInOrder();
                    System.out.println("\n--- BST: pre-order (від кореня) ---");
                    bst.printPreOrder();
                    break;

                case "22":
                    int count = 30_000;
                    System.out.println("\n--- Бенчмарк: ArrayList vs LinkedList (" + count + " елементів у середину) ---");

                    List<Integer> arrayList = new ArrayList<>();
                    long start = System.currentTimeMillis();
                    for (int i = 0; i < count; i++) {
                        arrayList.add(arrayList.size() / 2, i);
                    }
                    long arrayInsert = System.currentTimeMillis() - start;

                    start = System.currentTimeMillis();
                    for (int i = 0; i < count; i++) {
                        arrayList.remove(arrayList.size() / 2);
                    }
                    long arrayRemove = System.currentTimeMillis() - start;

                    List<Integer> linkedList = new LinkedList<>();
                    start = System.currentTimeMillis();
                    for (int i = 0; i < count; i++) {
                        linkedList.add(linkedList.size() / 2, i);
                    }
                    long linkedInsert = System.currentTimeMillis() - start;

                    start = System.currentTimeMillis();
                    for (int i = 0; i < count; i++) {
                        linkedList.remove(linkedList.size() / 2);
                    }
                    long linkedRemove = System.currentTimeMillis() - start;

                    System.out.println("ArrayList  | вставка: " + arrayInsert + " мс | видалення: " + arrayRemove + " мс");
                    System.out.println("LinkedList | вставка: " + linkedInsert + " мс | видалення: " + linkedRemove + " мс");
                    System.out.println("Висновок: при роботі з серединою списку за індексом ArrayList працює швидше,");
                    System.out.println("оскільки має прямий доступ до індексу та швидке зсування масиву, тоді як");
                    System.out.println("LinkedList щоразу проходить половину вузлів від початку або кінця.");
                    break;
                case "23":
                    if (myProject.taskRepository.getAll().isEmpty()) {
                        System.out.println("Список порожній, немає чого дублювати.");
                        break;
                    }
                    System.out.print("Введіть номер завдання для копіювання: ");
                    try {
                        int cloneIndex = Integer.parseInt(scanner.nextLine()) - 1;
                        if (cloneIndex >= 0 && cloneIndex < myProject.taskRepository.getAll().size()) {
                            Task original = myProject.taskRepository.getAll().get(cloneIndex);
                            Task copy = original.cloneTask();
                            copy.title = original.title + " (копія)";
                            myProject.addTask(copy);
                            logger.log("Склоновано завдання: " + original.title);
                            System.out.println("Завдання склоновано: " + copy.title + " (новий ID: " + copy.getId() + ")");
                        } else {
                            System.out.println("Невірний номер.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Будь ласка, введіть число.");
                    }
                    break;

                case "24":
                    ActionLogger[] refs = new ActionLogger[2];
                    Thread t1 = new Thread(() -> refs[0] = ActionLogger.getInstance());
                    Thread t2 = new Thread(() -> refs[1] = ActionLogger.getInstance());
                    t1.start();
                    t2.start();
                    try {
                        t1.join();
                        t2.join();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    System.out.println("Потік 1 отримав об'єкт: " + System.identityHashCode(refs[0]));
                    System.out.println("Потік 2 отримав об'єкт: " + System.identityHashCode(refs[1]));
                    System.out.println("Це один і той самий екземпляр: " + (refs[0] == refs[1] && refs[0] == logger));
                    break;
                case "25":
                    if (myProject.taskRepository.getAll().isEmpty()) {
                        System.out.println("Список порожній.");
                        break;
                    }
                    List<Task> allTasks = myProject.taskRepository.getAll();
                    for (int i = 0; i < allTasks.size(); i++) {
                        Task t = allTasks.get(i);
                        System.out.println((i + 1) + ". " + t.title + " [" + t.getStateName() + "]");
                    }
                    System.out.print("Введіть номер завдання: ");
                    try {
                        int stIndex = Integer.parseInt(scanner.nextLine()) - 1;
                        if (stIndex < 0 || stIndex >= allTasks.size()) {
                            System.out.println("Невірний номер.");
                            break;
                        }
                        System.out.print("[1] Наступний етап, [2] Попередній етап: ");
                        String dir = scanner.nextLine();
                        if (dir.equals("1")) {
                            myProject.changeTaskState(allTasks.get(stIndex), true);
                        } else if (dir.equals("2")) {
                            myProject.changeTaskState(allTasks.get(stIndex), false);
                        } else {
                            System.out.println("Невірний вибір.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Будь ласка, введіть число.");
                    }
                    break;

                case "26":
                    System.out.println("Поточний стан проєкту: " + myProject.getStateName());
                    System.out.print("[1] Наступний стан, [2] Попередній стан: ");
                    String projDir = scanner.nextLine();
                    if (projDir.equals("1")) {
                        myProject.nextState();
                    } else if (projDir.equals("2")) {
                        myProject.prevState();
                    } else {
                        System.out.println("Невірний вибір.");
                    }
                    break;

                case "27":
                    if (myProject.taskRepository.getAll().isEmpty()) {
                        System.out.println("Список порожній.");
                        break;
                    }
                    System.out.println("Оберіть стратегію фільтрації:");
                    System.out.println("[1] Тільки термінові");
                    System.out.println("[2] Тільки невиконані");
                    System.out.println("[3] Пошук за ключовим словом");
                    System.out.print("Вибір: ");
                    String stratChoice = scanner.nextLine();

                    FilterStrategy strategy;
                    if (stratChoice.equals("1")) {
                        strategy = new UrgentFilterStrategy();
                    } else if (stratChoice.equals("2")) {
                        strategy = new IncompleteFilterStrategy();
                    } else if (stratChoice.equals("3")) {
                        System.out.print("Введіть слово для пошуку: ");
                        strategy = new KeywordFilterStrategy(scanner.nextLine());
                    } else {
                        System.out.println("Невірний вибір.");
                        break;
                    }

                    List<Task> filtered = myProject.filterTasks(strategy);
                    if (filtered.isEmpty()) {
                        System.out.println("За цим фільтром нічого не знайдено.");
                    } else {
                        System.out.println("--- Результат фільтрації ---");
                        for (Task t : filtered) {
                            System.out.println("- [" + t.getStateName() + "] " + t.getTaskType() + ": " + t.title + " (" + t.deadline + ")");
                        }
                    }
                    break;

                case "28":
                    if (consoleNotifyOn) {
                        myProject.removeObserver(consoleObserver);
                        consoleNotifyOn = false;
                        System.out.println("Консольні сповіщення вимкнено.");
                    } else {
                        myProject.addObserver(consoleObserver);
                        consoleNotifyOn = true;
                        System.out.println("Консольні сповіщення увімкнено.");
                    }
                    break;
                case "29":
                    List<Task> fwTasks = myProject.taskRepository.getAll();
                    if (fwTasks.isEmpty()) {
                        System.out.println("Список порожній.");
                        break;
                    }
                    for (int i = 0; i < fwTasks.size(); i++) {
                        Task t = fwTasks.get(i);
                        System.out.println((i + 1) + ". " + t.title + " | " + t.getCategory() + " | Теги: " + t.getTags());
                    }
                    System.out.print("Введіть номер завдання: ");
                    try {
                        int fwIndex = Integer.parseInt(scanner.nextLine()) - 1;
                        if (fwIndex < 0 || fwIndex >= fwTasks.size()) {
                            System.out.println("Невірний номер.");
                            break;
                        }
                        Task fwTask = fwTasks.get(fwIndex);
                        System.out.print("Категорія (Навчання / Робота / Особисте або своя): ");
                        String catName = scanner.nextLine();
                        if (!catName.trim().isEmpty()) {
                            fwTask.setCategory(catName);
                        }
                        System.out.print("Додати тег (наприклад: ооп): ");
                        String tagName = scanner.nextLine();
                        if (!tagName.trim().isEmpty()) {
                            fwTask.addTag(tagName);
                        }
                        System.out.println("Оновлено: " + fwTask.title + " | " + fwTask.getCategory() + " | Теги: " + fwTask.getTags());
                        System.out.println("ID об'єкта категорії в пам'яті: " + System.identityHashCode(fwTask.getCategory()));
                        if (!fwTask.getTags().isEmpty()) {
                            TaskTag lastTag = fwTask.getTags().get(fwTask.getTags().size() - 1);
                            System.out.println("ID об'єкта тега в пам'яті: " + System.identityHashCode(lastTag));
                        }
                        System.out.println("Усього в кеші -> категорій: " + TaskCategoryFactory.getCacheSize()
                                + ", тегів: " + TaskTagFactory.getCacheSize());
                    } catch (NumberFormatException e) {
                        System.out.println("Будь ласка, введіть число.");
                    }
                    break;

                case "30":
                    List<Task> decTasks = myProject.taskRepository.getAll();
                    if (decTasks.isEmpty()) {
                        System.out.println("Список порожній.");
                        break;
                    }
                    for (int i = 0; i < decTasks.size(); i++) {
                        System.out.println((i + 1) + ". " + decTasks.get(i));
                    }
                    System.out.print("Оберіть номер завдання: ");
                    try {
                        int decIndex = Integer.parseInt(scanner.nextLine()) - 1;
                        if (decIndex < 0 || decIndex >= decTasks.size()) {
                            System.out.println("Невірний номер.");
                            break;
                        }
                        Task baseTask = decTasks.get(decIndex);
                        System.out.println("Оберіть декоратор:");
                        System.out.println("[1] Позначка важливості (+5 до пріоритету)");
                        System.out.println("[2] Індикатор дедлайну");
                        System.out.println("[3] Призначити виконавця");
                        System.out.println("[4] Усі три декоратори разом");
                        System.out.print("Вибір: ");
                        String decChoice = scanner.nextLine();

                        Task decorated;
                        if (decChoice.equals("1")) {
                            decorated = new StarredTaskDecorator(baseTask);
                        } else if (decChoice.equals("2")) {
                            decorated = new DeadlineWarningDecorator(baseTask);
                        } else if (decChoice.equals("3")) {
                            System.out.print("Ім'я виконавця: ");
                            decorated = new AssigneeTaskDecorator(baseTask, scanner.nextLine());
                        } else if (decChoice.equals("4")) {
                            System.out.print("Ім'я виконавця: ");
                            String assignee = scanner.nextLine();
                            decorated = new AssigneeTaskDecorator(
                                    new DeadlineWarningDecorator(
                                            new StarredTaskDecorator(baseTask)
                                    ),
                                    assignee
                            );
                        } else {
                            System.out.println("Невірний вибір.");
                            break;
                        }

                        System.out.println("До:    " + baseTask + " | пріоритет: " + baseTask.getPriorityLevel());
                        System.out.println("Після: " + decorated + " | пріоритет: " + decorated.getPriorityLevel());
                        logger.log("Застосовано декоратор до завдання: " + baseTask.title);
                    } catch (NumberFormatException e) {
                        System.out.println("Будь ласка, введіть число.");
                    }
                    break;

                case "31":
                    apiFacade.setProject(myProject);
                    System.out.println("\n--- API-Фасад (TaskManagerFacade) ---");
                    System.out.println("[1] Швидке створення завдання з категорією і тегом");
                    System.out.println("[2] Зведена статистика проєкту");
                    System.out.println("[3] Повне збереження (бінарне + TXT + ZIP-бекап)");
                    System.out.print("Вибір: ");
                    String facChoice = scanner.nextLine();

                    if (facChoice.equals("1")) {
                        System.out.print("Назва: ");
                        String fTitle = scanner.nextLine();
                        System.out.print("Опис: ");
                        String fDesc = scanner.nextLine();
                        System.out.print("Дедлайн (ДД.ММ.РРРР): ");
                        String fDeadline = scanner.nextLine();
                        System.out.print("Термінове? (1 - так, 2 - ні): ");
                        boolean fUrgent = scanner.nextLine().equals("1");
                        System.out.print("Категорія: ");
                        String fCat = scanner.nextLine();
                        System.out.print("Тег: ");
                        String fTag = scanner.nextLine();

                        Task created = apiFacade.quickCreateTask(fTitle, fDesc, fDeadline, fUrgent, fCat, fTag);
                        if (created != null) {
                            System.out.println("Створено через фасад: " + created.title + " | " + created.getCategory() + " | " + created.getTags());
                        }
                    } else if (facChoice.equals("2")) {
                        System.out.println("\n" + apiFacade.getProjectSummary());
                    } else if (facChoice.equals("3")) {
                        apiFacade.saveAllAndBackup();
                    } else {
                        System.out.println("Невірний вибір.");
                    }
                    break;
                case "32":
                    apiFacade.setProject(myProject);

                    Supplier<Task> defaultTaskSupplier = () ->
                            new RegularTask("Автозавдання", "Створено через Supplier", "30.12.2026", TaskStatus.TODO);
                    Task ensured = myProject.findOrCreateTask("Автозавдання", defaultTaskSupplier);
                    System.out.println("\nSupplier (знайдено або створено): " + ensured.title);

                    Predicate<Task> activeUrgent = t -> t instanceof UrgentTask && t.status != TaskStatus.DONE;
                    List<Task> urgentActive = myProject.findByCondition(activeUrgent);
                    System.out.println("Predicate (активні термінові, відсортовані): " + urgentActive.size() + " шт.");

                    Function<Task, String> toShortInfo = t -> t.title.toUpperCase() + " (" + t.deadline + ")";
                    System.out.println("Function (короткий список): " + myProject.extractTaskData(toShortInfo));

                    System.out.println("Consumer (обхід усіх завдань):");
                    Consumer<Task> printTask = t -> System.out.println(" - " + t.title + " | пріоритет: " + t.getPriorityLevel());
                    myProject.applyToAllTasks(printTask);

                    System.out.println("Сумарний пріоритет (reduce): " + myProject.getTotalPriorityScore());

                    System.out.println("\n--- Власний @FunctionalInterface (місце 1: Project) ---");
                    myProject.formatTasks(t -> "[Коротко] " + t.title + " -> " + t.getStateName())
                            .forEach(System.out::println);

                    System.out.println("\n--- Власний @FunctionalInterface (місце 2: TaskManagerFacade) ---");
                    apiFacade.printCustomReport(t -> "[Звіт] " + t.deadline + " | " + t.getTaskType() + " | " + t.title);
                    break;

                case "33":
                    concurrencyService.runParallelAnalysis(myProject.taskRepository.getAll());
                    break;

                case "34":
                    concurrencyService.demonstrateSynchronization();
                    break;

                case "35":
                    concurrencyService.runProducerConsumerDemo(myProject.taskRepository.getAll());
                    break;
                default:
                    System.out.println("Невідома команда. Спробуйте ще раз.");
                    break;

            }
            } catch (Exception e) {
                System.out.println("Некоректний ввід або помилка виконання. Спробуйте ще раз.");
            }

        }
        scanner.close();
    }

    public static void showTasksPaginated(Project project, Scanner scanner) {
        if(project.taskRepository.getAll().isEmpty()) {
            System.out.println(" Список завдань порожній.");
            return;
        }

        int pageSize = 2;
        int totalTasks = project.taskRepository.getAll().size();
        int totalPages = (int) Math.ceil((double) totalTasks / pageSize);

        for (int page = 1; page <= totalPages; page++) {
            System.out.println("\n--- Сторінка " + page + " з " + totalPages + " ---");
            int start = (page - 1) * pageSize;
            int end = Math.min(start + pageSize, totalTasks);

            for (int i = start; i < end; i++) {
                Task t = project.taskRepository.getAll().get(i);
                System.out.println((i + 1) + ". [" + t.status + "] " + t.getTaskType() + ": " + t.title + " (Дедлайн: " + t.deadline + ")");
                System.out.println("   Опис: " + t.description);
            }

            if (page < totalPages) {
                System.out.print("Натисніть Enter, щоб перегорнути на наступну сторінку...");
                scanner.nextLine();
            }
        }
    }
    public static void exportTasksToTxt(java.util.List<? extends Task> tasks, String filename) {

        try (java.io.PrintWriter writer = new java.io.PrintWriter(filename)) {
            writer.println("=== ВАШІ ЗАВДАННЯ ===");
            for (Task t : tasks) {
                writer.println("- [" + t.status + "] " + t.title + " (Дедлайн: " + t.deadline + ")");
            }
            System.out.println("Завдання успішно експортовано у файл: " + filename);
        } catch (java.io.IOException e) {
            System.out.println("Помилка при створенні файлу експорту.");
        }
    }
}
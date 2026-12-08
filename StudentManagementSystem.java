import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

/**
 * Student Management System
 *
 * Objectives covered:
 *  1. Methods: parameters, pass-by-value, overloading, scope
 *  2. Collections: ArrayList, HashMap, HashSet
 *  3. Exceptions: try-catch-finally, throw, throws, custom exceptions, file I/O
 *  4. Complete app: store, search, edit, delete, save and load student records
 */
public class StudentManagementSystem {

    // ---------- Custom (checked) exceptions: used with throw / throws ----------
    static class StudentNotFoundException extends Exception {
        public StudentNotFoundException(int id) {
            super("No student found with ID " + id);
        }
    }

    static class DuplicateStudentException extends Exception {
        public DuplicateStudentException(int id) {
            super("A student with ID " + id + " already exists");
        }
    }

    // ---------- Model ----------
    static class Student {
        private final int id;
        private String name;
        private String department;
        private double marks;

        public Student(int id, String name, String department, double marks) {
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Name cannot be empty");
            }
            if (department == null || department.trim().isEmpty()) {
                throw new IllegalArgumentException("Department cannot be empty");
            }
            if (marks < 0 || marks > 100) {
                throw new IllegalArgumentException("Marks must be between 0 and 100");
            }
            this.id = id;
            this.name = clean(name);
            this.department = clean(department);
            this.marks = marks;
        }

        // Removes the file delimiter so saved records never get corrupted
        private static String clean(String s) {
            return s.replace("|", " ").trim();
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getDepartment() { return department; }
        public double getMarks() { return marks; }

        public void setName(String name) {
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Name cannot be empty");
            }
            this.name = clean(name);
        }

        public void setDepartment(String department) {
            if (department == null || department.trim().isEmpty()) {
                throw new IllegalArgumentException("Department cannot be empty");
            }
            this.department = clean(department);
        }

        public void setMarks(double marks) {
            if (marks < 0 || marks > 100) {
                throw new IllegalArgumentException("Marks must be between 0 and 100");
            }
            this.marks = marks;
        }

        public String toFileLine() {
            return id + "|" + name + "|" + department + "|" + marks;
        }

        @Override
        public String toString() {
            return String.format("ID: %-5d Name: %-18s Dept: %-12s Marks: %.2f",
                    id, name, department, marks);
        }
    }

    // ---------- Collections ----------
    // HashMap: fast lookup by ID (key = ID, value = Student)
    private static final Map<Integer, Student> students = new HashMap<>();
    // HashSet: unique department names, no duplicates allowed
    private static final Set<String> departments = new HashSet<>();

    private static final String DEFAULT_FILE = "students.txt";
    private static final Scanner scanner = new Scanner(System.in);

    // ---------- Methods (overloading) ----------

    // Version 1: all details
    static void addStudent(int id, String name, String department, double marks)
            throws DuplicateStudentException {
        addStudent(new Student(id, name, department, marks));
    }

    // Version 2 (overload): only ID and name, defaults for the rest
    static void addStudent(int id, String name) throws DuplicateStudentException {
        addStudent(id, name, "General", 0.0);
    }

    // Version 3 (overload): accepts a ready-made Student object
    static void addStudent(Student s) throws DuplicateStudentException {
        if (students.containsKey(s.getId())) {
            throw new DuplicateStudentException(s.getId());
        }
        students.put(s.getId(), s);
        departments.add(s.getDepartment());
    }

    static Student findStudent(int id) throws StudentNotFoundException {
        Student s = students.get(id);
        if (s == null) {
            throw new StudentNotFoundException(id);
        }
        return s;
    }

    static void updateStudent(int id, String newName, String newDept, Double newMarks)
            throws StudentNotFoundException {
        Student s = findStudent(id);
        if (newName != null && !newName.trim().isEmpty()) {
            s.setName(newName);
        }
        if (newDept != null && !newDept.trim().isEmpty()) {
            s.setDepartment(newDept);
        }
        if (newMarks != null) {
            s.setMarks(newMarks);
        }
        rebuildDepartments();
    }

    static void deleteStudent(int id) throws StudentNotFoundException {
        findStudent(id); // throws if missing
        students.remove(id);
        rebuildDepartments();
    }

    // Keeps the HashSet consistent after edits or deletions
    static void rebuildDepartments() {
        departments.clear();
        for (Student s : students.values()) {
            departments.add(s.getDepartment());
        }
    }

    // ArrayList: sorted copy of the records for display
    static List<Student> getSortedStudents() {
        List<Student> list = new ArrayList<>(students.values());
        list.sort(Comparator.comparingInt(Student::getId));
        return list;
    }

    static List<Student> searchByName(String keyword) {
        List<Student> result = new ArrayList<>();
        String key = keyword.toLowerCase();
        for (Student s : students.values()) {
            if (s.getName().toLowerCase().contains(key)) {
                result.add(s);
            }
        }
        result.sort(Comparator.comparingInt(Student::getId));
        return result;
    }

    static double averageMarks() {
        if (students.isEmpty()) {
            return 0.0;
        }
        double total = 0;
        for (Student s : students.values()) {
            total += s.getMarks();
        }
        return total / students.size();
    }

    // ---------- File handling ----------

    // throws: the caller decides how to handle the IOException
    static void saveToFile(String path) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            for (Student s : getSortedStudents()) {
                writer.write(s.toFileLine());
                writer.newLine();
            }
        }
    }

    static int loadFromFile(String path) throws IOException {
        int loaded = 0;
        int skipped = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    String[] parts = line.split("\\|");
                    if (parts.length != 4) {
                        throw new IllegalArgumentException("Wrong number of fields");
                    }
                    int id = Integer.parseInt(parts[0].trim());
                    double marks = Double.parseDouble(parts[3].trim());
                    addStudent(id, parts[1], parts[2], marks);
                    loaded++;
                } catch (NumberFormatException | IllegalArgumentException | DuplicateStudentException e) {
                    skipped++;
                    System.out.println("Skipped line \"" + line + "\": " + e.getMessage());
                }
            }
        }
        if (skipped > 0) {
            System.out.println(skipped + " line(s) were skipped.");
        }
        return loaded;
    }

    // ---------- Concept demos: parameter passing and scope ----------

    static void tryToChangePrimitive(int number) {
        number = 999; // changes only the local copy
    }

    static void changeObjectContents(Student s) {
        s.setName("Changed By Method"); // modifies the shared object
    }

    static void reassignReference(Student s) {
        s = new Student(0, "New Object", "None", 0); // only local reference changes
    }

    static void conceptDemo() {
        System.out.println("\n--- Parameter passing (Java is always pass-by-value) ---");

        int x = 10;
        tryToChangePrimitive(x);
        System.out.println("Primitive after method call: " + x + " (unchanged)");

        Student demo = new Student(-1, "Original", "Demo", 50);
        changeObjectContents(demo);
        System.out.println("Object contents after method: " + demo.getName() + " (changed)");

        reassignReference(demo);
        System.out.println("Reference after reassign:     " + demo.getName() + " (not replaced)");

        System.out.println("\n--- Scope rules ---");
        int outer = 1; // visible inside this whole method
        for (int i = 0; i < 2; i++) {
            int inner = i * 10; // visible only inside this loop body
            System.out.println("Loop i=" + i + ", inner=" + inner + ", outer=" + outer);
        }
        // System.out.println(inner); // would NOT compile: 'inner' is out of scope
        System.out.println("After loop only 'outer' (" + outer + ") is still in scope.");
        System.out.println("Class-level collections like 'students' are visible to every method.");

        System.out.println("\n--- Exception flow: try / catch / finally ---");
        try {
            int[] arr = new int[2];
            arr[5] = 1;
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("Caught: " + e.getMessage());
        } finally {
            System.out.println("finally always runs.");
        }
    }

    // ---------- Input helpers (validated with try-catch) ----------

    static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    static double readMarks(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value < 0 || value > 100) {
                    System.out.println("Marks must be between 0 and 100.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    // ---------- Menu actions ----------

    static void printMenu() {
        System.out.println("\n===== STUDENT MANAGEMENT SYSTEM =====");
        System.out.println("1. Add student");
        System.out.println("2. View all students");
        System.out.println("3. Search by ID");
        System.out.println("4. Search by name");
        System.out.println("5. Update student");
        System.out.println("6. Delete student");
        System.out.println("7. List departments");
        System.out.println("8. Show class average");
        System.out.println("9. Save to file");
        System.out.println("10. Load from file");
        System.out.println("11. Concept demo (pass-by-value, scope, exceptions)");
        System.out.println("0. Exit");
    }

    static void handleAdd() {
        try {
            int id = readInt("Enter ID: ");
            String name = readLine("Enter name: ");
            String dept = readLine("Enter department: ");
            double marks = readMarks("Enter marks (0-100): ");
            addStudent(id, name, dept, marks);
            System.out.println("Student added.");
        } catch (DuplicateStudentException | IllegalArgumentException e) {
            System.out.println("Could not add student: " + e.getMessage());
        }
    }

    static void handleViewAll() {
        if (students.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        for (Student s : getSortedStudents()) {
            System.out.println(s);
        }
        System.out.println("Total students: " + students.size());
    }

    static void handleSearchById() {
        try {
            int id = readInt("Enter ID to search: ");
            System.out.println(findStudent(id));
        } catch (StudentNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    static void handleSearchByName() {
        String keyword = readLine("Enter name or part of name: ");
        if (keyword.isEmpty()) {
            System.out.println("Search text cannot be empty.");
            return;
        }
        List<Student> matches = searchByName(keyword);
        if (matches.isEmpty()) {
            System.out.println("No matching students.");
        } else {
            for (Student s : matches) {
                System.out.println(s);
            }
        }
    }

    static void handleUpdate() {
        try {
            int id = readInt("Enter ID to update: ");
            Student current = findStudent(id);
            System.out.println("Current: " + current);
            System.out.println("Press Enter to keep the existing value.");

            String name = readLine("New name: ");
            String dept = readLine("New department: ");

            Double marks = null;
            while (true) {
                String m = readLine("New marks (0-100): ");
                if (m.isEmpty()) {
                    break;
                }
                try {
                    double value = Double.parseDouble(m);
                    if (value < 0 || value > 100) {
                        System.out.println("Marks must be between 0 and 100.");
                        continue;
                    }
                    marks = value;
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid number.");
                }
            }

            updateStudent(id, name, dept, marks);
            System.out.println("Updated: " + findStudent(id));
        } catch (StudentNotFoundException | IllegalArgumentException e) {
            System.out.println("Could not update: " + e.getMessage());
        }
    }

    static void handleDelete() {
        try {
            int id = readInt("Enter ID to delete: ");
            deleteStudent(id);
            System.out.println("Student deleted.");
        } catch (StudentNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    static void handleDepartments() {
        if (departments.isEmpty()) {
            System.out.println("No departments yet.");
            return;
        }
        List<String> sorted = new ArrayList<>(departments);
        sorted.sort(String.CASE_INSENSITIVE_ORDER);
        System.out.println("Departments (" + sorted.size() + "): " + sorted);
    }

    static void handleSave() {
        String path = readLine("File name (Enter for " + DEFAULT_FILE + "): ");
        if (path.isEmpty()) {
            path = DEFAULT_FILE;
        }
        try {
            saveToFile(path);
            System.out.println("Saved " + students.size() + " record(s) to " + path);
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    static void handleLoad() {
        String path = readLine("File name (Enter for " + DEFAULT_FILE + "): ");
        if (path.isEmpty()) {
            path = DEFAULT_FILE;
        }
        try {
            int count = loadFromFile(path);
            System.out.println("Loaded " + count + " record(s) from " + path);
        } catch (IOException e) {
            System.out.println("Load failed: " + e.getMessage());
        }
    }

    // ---------- Entry point ----------

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1: handleAdd(); break;
                case 2: handleViewAll(); break;
                case 3: handleSearchById(); break;
                case 4: handleSearchByName(); break;
                case 5: handleUpdate(); break;
                case 6: handleDelete(); break;
                case 7: handleDepartments(); break;
                case 8: System.out.printf("Class average: %.2f%n", averageMarks()); break;
                case 9: handleSave(); break;
                case 10: handleLoad(); break;
                case 11: conceptDemo(); break;
                case 0:
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Choose 0-11.");
            }
        }
        scanner.close();
    }
}

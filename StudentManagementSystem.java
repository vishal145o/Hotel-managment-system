import java.io.*;
import java.util.*;

class Student {
    int id;
    String name;
    int age;
    String course;

    Student(int id, String name, int age, String course) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.course = course;
    }
}

public class StudentManagementSystem {

    static String FILE = "students.txt";
    static HashMap<Integer, Student> map = new HashMap<>();

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        loadFromFile();   // load saved data at start

        while (true) {
            System.out.println("\n1 Add Student");
            System.out.println("2 View Students");
            System.out.println("3 Search Student");
            System.out.println("4 Delete Student");
            System.out.println("5 Exit");
            System.out.print("Choice: ");

            int ch = sc.nextInt();

            if (ch == 1) addStudent(sc);
            else if (ch == 2) viewStudents();
            else if (ch == 3) searchStudent(sc);
            else if (ch == 4) deleteStudent(sc);
            else if (ch == 5) {
                saveToFile();   // final save
                System.out.println("Bye");
                break;
            } else {
                System.out.println("Wrong choice");
            }
        }
        sc.close();
    }

    
    static void loadFromFile() {
        try {
            File file = new File(FILE);
            if (!file.exists()) return;

            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;

            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");

                int id = Integer.parseInt(d[0]);
                String name = d[1];
                int age = Integer.parseInt(d[2]);
                String course = d[3];

                map.put(id, new Student(id, name, age, course));
            }
            br.close();
        } catch (Exception e) {
            System.out.println("Load error");
        }
    }

    // SAVE DATA TO FILE
    static void saveToFile() {
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(FILE));

            for (Student s : map.values()) {
                bw.write(s.id + "," + s.name + "," + s.age + "," + s.course);
                bw.newLine();
            }
            bw.close();
        } catch (Exception e) {
            System.out.println("Save error");
        }
    }

    // ADD STUDENT
    static void addStudent(Scanner sc) {
        System.out.print("ID: ");
        int id = sc.nextInt();

        if (map.containsKey(id)) {
            System.out.println("ID already exists");
            return;
        }

        sc.nextLine();
        System.out.print("Name: ");
        String name = sc.nextLine();

        System.out.print("Age: ");
        int age = sc.nextInt();
        sc.nextLine();

        System.out.print("Course: ");
        String course = sc.nextLine();

        map.put(id, new Student(id, name, age, course));
        saveToFile();   // save immediately
        System.out.println("Student Added");
    }

    // VIEW STUDENTS
    static void viewStudents() {
        if (map.isEmpty()) {
            System.out.println("No Data");
            return;
        }

        for (Student s : map.values()) {
            System.out.println("ID: " + s.id );
            System.out.println("--------");
            System.out.println("Name: " + s.name);
            System.out.println("Age: " + s.age);
            System.out.println("Course: " + s.course);
            System.out.println("--------");
        }
    }

    // SEARCH STUDENT
    static void searchStudent(Scanner sc) {
        System.out.print("Enter ID: ");
        int id = sc.nextInt();

        Student s = map.get(id);

        if (s == null) {
            System.out.println("Not Found");
        } else {
            System.out.println("ID: " + s.id);
            System.out.println("Name: " + s.name);
            System.out.println("Age: " + s.age);
            System.out.println("Course: " + s.course);
        }
    }

    // DELETE STUDENT
    static void deleteStudent(Scanner sc) {
        System.out.print("Enter ID: ");
        int id = sc.nextInt();

        if (map.remove(id) != null) {
            saveToFile();   // save immediately
            System.out.println("Deleted");
        } else {
            System.out.println("ID Not Found");
        }
    }
}

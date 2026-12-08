import analysis.PerformanceTester;
import data.AttendanceRecord;
import data.Lecture;
import data.Student;
import datastructures.Node;
import datastructures.SinglyLL;
import service.AttendanceService;
import service.CourseService;
import service.ReportService;
import service.StudentService;

import java.util.Scanner;

public class Main {
    static StudentService ss = new StudentService();
    static CourseService cs = new CourseService();
    static AttendanceService as = new AttendanceService();
    static ReportService rs = new ReportService(as, ss);
    static SinglyLL<String> recentOps = new SinglyLL<>();   // newest first (insertFirst, O(1))
    static Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        loadSampleData();
        int choice;
        do {
            System.out.println("\n=== Smart Attendance System ===");
            System.out.println("1. Students");
            System.out.println("2. Courses & sections");
            System.out.println("3. Take attendance");
            System.out.println("4. Reports");
            System.out.println("5. Dashboard");
            System.out.println("6. Performance analysis");
            System.out.println("0. Exit");
            choice = readInt("Choice: ");
            switch (choice) {
                case 1: studentsMenu(); break;
                case 2: cs.displayAllCourses(); cs.displayAllSections(); break;
                case 3: attendanceSession(); break;
                case 4: reportsMenu(); break;
                case 5: dashboard(); break;
                case 6: runAnalysis(); break;
                case 0: System.out.println("Bye."); break;
                default: System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }

    // ---------- Sample data ----------

    static void loadSampleData() {
        String[][] st = {
                {"S001", "Hager Elsaied", "CS", "2"}, {"S002", "Mariam Tarek Elgaly", "CS", "2"},
                {"S003", "Omar Khaled", "CS", "2"}, {"S004", "Mona Samir", "IT", "2"},
                {"S005", "Youssef Adel", "IT", "3"}, {"S006", "Nour Tarek", "CS", "3"},
                {"S007", "Hana Ibrahim", "IT", "1"}, {"S008", "Mostafa Salah", "CS", "1"}
        };
        for (String[] s : st) {
            ss.addStudent(s[0], s[1], s[0].toLowerCase() + "@uni.edu", s[2], Integer.parseInt(s[3]));
        }
        cs.addCourse("CS201", "Data Structures", 3);
        cs.addCourse("CS202", "Databases", 3);
        cs.addSection("SEC-A", "CS201", 6);
        cs.addSection("SEC-B", "CS202", 5);
        for (int i = 1; i <= 6; i++) cs.assignStudentToSection("S00" + i, "SEC-A", ss);
        for (int i = 4; i <= 8; i++) cs.assignStudentToSection("S00" + i, "SEC-B", ss);

        // two finished lectures so the reports have data
        preloadLecture(1, "2026-11-24", "PRESENT", "PRESENT", "ABSENT", "PRESENT", "LATE", "ABSENT");
        preloadLecture(2, "2026-12-01", "PRESENT", "ABSENT", "ABSENT", "PRESENT", "PRESENT", "ABSENT");
    }

    static void preloadLecture(int num, String date, String... statuses) {
        as.openSession(num, date, "CS201", "SEC-A", cs);
        for (int i = 0; i < statuses.length; i++) {
            as.markStatus("S00" + (i + 1), statuses[i], "TA");
        }
        as.closeSession();
    }

    // ---------- Students ----------

    static void studentsMenu() {
        int c;
        do {
            System.out.println("\n--- Students ---");
            System.out.println("1. List  2. Add  3. Edit  4. Delete  5. Search by code  6. Search by name  0. Back");
            c = readInt("Choice: ");
            switch (c) {
                case 1: ss.displayAllStudents(); break;
                case 2: addStudent(); break;
                case 3: editStudent(); break;
                case 4: deleteStudent(); break;
                case 5: searchByCode(); break;
                case 6: searchByName(); break;
                case 0: break;
                default: System.out.println("Invalid choice.");
            }
        } while (c != 0);
    }

    static void addStudent() {
        String code = readLine("Code: ");
        String name = readLine("Name: ");
        String email = readLine("Email: ");
        String program = readLine("Program (CS/IT): ");
        int level = readInt("Level (1-4): ");
        if (ss.addStudent(code, name, email, program, level)) {
            System.out.println("Added.");
            log("Added student " + code.trim());
        }
    }

    // Leave a field empty to keep its old value
    static void editStudent() {
        String code = readLine("Student code: ");
        if (ss.searchByCode(code) == null) {
            System.out.println("Student not found.");
            return;
        }
        String name = readLine("New name (empty = keep): ");
        String email = readLine("New email (empty = keep): ");
        String lvl = readLine("New level 1-4 (empty = keep): ").trim();
        int level = 0;
        try {
            if (!lvl.isEmpty()) level = Integer.parseInt(lvl);
        } catch (NumberFormatException e) {
            System.out.println("Invalid level, kept the old one.");
        }
        if (ss.updateStudent(code, name, email, level)) {
            System.out.println("Updated: " + ss.searchByCode(code));
            log("Edited student " + code.trim());
        }
    }

    static void deleteStudent() {
        String code = readLine("Student code: ");
        Student s = ss.searchByCode(code);
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        String realCode = s.getStudentCode();
        if (ss.deleteStudent(realCode)) {
            cs.removeStudentFromAllSections(realCode);
            System.out.println("Deleted.");
            log("Deleted student " + realCode);
        }
    }

    static void searchByCode() {
        Student s = ss.searchByCode(readLine("Student code: "));
        if (s == null) System.out.println("Not found.");
        else rs.printStudentReport(s.getStudentCode());
    }

    static void searchByName() {
        Student s = ss.searchByName(readLine("Name (part of it): "));
        if (s == null) System.out.println("Not found.");
        else System.out.println(s);
    }

    // ---------- Attendance ----------

    static void attendanceSession() {
        cs.displayAllCourses();
        cs.displayAllSections();
        String course = readLine("Course code: ");
        String section = readLine("Section code: ");
        int num = readInt("Lecture number: ");
        String date = readLine("Date (YYYY-MM-DD): ");
        Lecture lec = as.openSession(num, date, course, section, cs);
        if (lec == null) return;
        System.out.println("Opened: " + lec);
        log("Opened " + lec);

        boolean done = false;
        while (!done) {
            AttendanceRecord rec = as.getCurrentRecord();
            Student s = ss.searchByCode(rec.getStudentCode());
            String name = (s == null) ? rec.getStudentCode() : s.getName();
            System.out.println("\nStudent: " + name + " (" + rec.getStudentCode() + ") | Status: " + rec.getStatus());
            if (!as.getRequestQueue().isEmpty()) {
                System.out.println("Incoming requests (" + as.getRequestQueue().size() + "):");
                as.getRequestQueue().visualize();
            }
            String cmd = readLine("[1]Present [2]Absent [3]Late [N]Next [P]Prev [U]Undo [R]Add request [Q]Process request [X]Close: ")
                    .trim().toUpperCase();
            switch (cmd) {
                case "1": as.markCurrent("PRESENT", "TA"); break;
                case "2": as.markCurrent("ABSENT", "TA"); break;
                case "3": as.markCurrent("LATE", "TA"); break;
                case "N": as.moveNext(); break;
                case "P": as.movePrev(); break;
                case "U": as.undo(); break;
                case "R": addRequest(lec); break;
                case "Q": as.processNextRequest(); break;
                case "X":
                    as.closeSession();
                    rs.printSessionSummary(lec);
                    log("Closed " + lec);
                    done = true;
                    break;
                default: System.out.println("Invalid option.");
            }
        }
    }

    // A request from another TA waits in the queue (FIFO) until processed
    static void addRequest(Lecture lec) {
        Student s = ss.searchByCode(readLine("Student code: "));
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        int c = readInt("Status (1=Present 2=Absent 3=Late): ");
        String status;
        if (c == 1) status = "PRESENT";
        else if (c == 2) status = "ABSENT";
        else if (c == 3) status = "LATE";
        else {
            System.out.println("Invalid status.");
            return;
        }
        as.enqueueRequest(new AttendanceRecord(0, s.getStudentCode(), lec.getLectureId(), status, "-", "TA2"));
        System.out.println("Request added.");
    }

    // ---------- Reports ----------

    static void reportsMenu() {
        System.out.println("1. High absence  2. Sorted by attendance  3. Student report");
        int c = readInt("Choice: ");
        switch (c) {
            case 1: rs.printHighAbsenceStudents(readInt("Threshold %: ")); break;
            case 2: rs.printSortedByAttendance(); break;
            case 3: rs.printStudentReport(readLine("Student code: ")); break;
            default: System.out.println("Invalid choice.");
        }
    }

    // ---------- Dashboard ----------

    static void dashboard() {
        System.out.println("\n=== Dashboard ===");
        System.out.println("Students: " + ss.getTotalStudents());
        System.out.println("Courses: " + cs.getTotalCourses() + " | Sections: " + cs.getTotalSections());
        System.out.println("Closed lectures: " + as.getClosedLecturesCount());
        System.out.println(String.format("Overall attendance: %.1f%%", rs.getOverallAttendanceRate()));
        System.out.println("Pending requests: " + as.getRequestQueue().size());
        System.out.println("Recent operations:");
        Node<String> p = recentOps.getHead();
        int shown = 0;
        if (p == null) System.out.println("  (none)");
        while (p != null && shown < 5) {
            System.out.println("  - " + p.data);
            p = p.next;
            shown++;
        }
    }

    static void log(String msg) {
        recentOps.insertFirst(msg);
    }

    // ---------- Analysis ----------

    static void runAnalysis() {
        PerformanceTester pt = new PerformanceTester();
        pt.runAll();
        System.out.println();
        pt.printComplexityTable();
    }

    // ---------- Input helpers ----------

    static String readLine(String msg) {
        System.out.print(msg);
        return in.nextLine();
    }

    static int readInt(String msg) {
        while (true) {
            try {
                return Integer.parseInt(readLine(msg).trim());
            } catch (NumberFormatException e) {
                System.out.println("Enter a number.");
            }
        }
    }
}
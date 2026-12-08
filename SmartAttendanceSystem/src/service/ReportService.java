package service;

import data.AttendanceRecord;
import data.Lecture;
import data.Student;
import datastructures.DNode;
import datastructures.Node;
import datastructures.SinglyLLWithTail;

public class ReportService {
    private AttendanceService as;
    private StudentService ss;

    public ReportService(AttendanceService as, StudentService ss) {
        this.as = as;
        this.ss = ss;
    }

    // Holder for one student's computed stats
    private static class StudentStat {
        Student student;
        double attendance;
        double absence;

        StudentStat(Student student, double attendance, double absence) {
            this.student = student;
            this.attendance = attendance;
            this.absence = absence;
        }
    }

    // Builds a list sorted with sortedInsert. true -> by absence high to low, false -> by attendance low to high
    private SinglyLLWithTail<StudentStat> buildSortedStats(boolean byAbsenceDesc) {
        int total = as.getClosedLecturesCount();
        SinglyLLWithTail<StudentStat> sorted = new SinglyLLWithTail<>();
        Node<Student> p = ss.getStudentList().getHead();
        while (p != null) {
            String code = p.data.getStudentCode();
            if (as.getStudentHistory(code).isEmpty()) { // not in any session yet
                p = p.next;
                continue;
            }
            StudentStat st = new StudentStat(p.data,
                    as.getAttendancePercentage(code, total),
                    as.getAbsencePercentage(code, total));
            if (byAbsenceDesc) {
                sorted.sortedInsert(st, (a, b) -> Double.compare(b.absence, a.absence));
            } else {
                sorted.sortedInsert(st, (a, b) -> Double.compare(a.attendance, b.attendance));
            }
            p = p.next;
        }
        return sorted;
    }

    // Report: students with absence >= threshold, highest first
    public void printHighAbsenceStudents(double threshold) {
        int total = as.getClosedLecturesCount();
        if (total == 0) {
            System.out.println("No closed lectures yet.");
            return;
        }
        SinglyLLWithTail<StudentStat> sorted = buildSortedStats(true);
        System.out.println("=== High Absence (>= " + threshold + "%) | Lectures: " + total + " ===");
        int found = 0;
        Node<StudentStat> p = sorted.getHead();
        while (p != null) {
            if (p.data.absence >= threshold) {
                System.out.println(String.format("%-12s %-22s Absence: %5.1f%%",
                        p.data.student.getStudentCode(), p.data.student.getName(), p.data.absence));
                found++;
            }
            p = p.next;
        }
        if (found == 0) System.out.println("No students above the threshold.");
    }

    // Report: all students sorted by attendance %, lowest first
    public void printSortedByAttendance() {
        int total = as.getClosedLecturesCount();
        if (total == 0) {
            System.out.println("No closed lectures yet.");
            return;
        }
        SinglyLLWithTail<StudentStat> sorted = buildSortedStats(false);
        System.out.println("=== Students by Attendance % (lowest first) | Lectures: " + total + " ===");
        int rank = 1;
        Node<StudentStat> p = sorted.getHead();
        while (p != null) {
            System.out.println(String.format("%2d. %-12s %-22s Attendance: %5.1f%%",
                    rank++, p.data.student.getStudentCode(), p.data.student.getName(), p.data.attendance));
            p = p.next;
        }
    }

    // Full history + percentages for one student
    public void printStudentReport(String studentCode) {
        Student s = ss.searchByCode(studentCode);
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        int total = as.getClosedLecturesCount();
        System.out.println("=== Student Report ===");
        System.out.println(s);
        SinglyLLWithTail<AttendanceRecord> history = as.getStudentHistory(s.getStudentCode());
        if (history.isEmpty()) {
            System.out.println("No attendance records yet.");
        } else {
            Node<AttendanceRecord> p = history.getHead();
            while (p != null) {
                System.out.println("  " + p.data);
                p = p.next;
            }
        }
        System.out.println(String.format("Attendance: %.1f%% | Absence: %.1f%% | Lectures: %d",
                as.getAttendancePercentage(s.getStudentCode(), total),
                as.getAbsencePercentage(s.getStudentCode(), total), total));
    }

    // Counts for one lecture: present, late, absent, not marked
    public void printSessionSummary(Lecture lec) {
        if (lec == null) {
            System.out.println("No lecture.");
            return;
        }
        int present = 0, late = 0, absent = 0, notMarked = 0;
        if (as.isSessionOpen() && lec == as.getCurrentLecture()) {
            DNode<AttendanceRecord> p = as.getActiveSheet().getHead();
            while (p != null) {
                String st = p.data.getStatus();
                if (st.equals("PRESENT")) present++;
                else if (st.equals("LATE")) late++;
                else if (st.equals("ABSENT")) absent++;
                else notMarked++;
                p = p.next;
            }
        } else {
            Node<AttendanceRecord> p = as.getHistoryAll().getHead();
            while (p != null) {
                if (p.data.getLectureId() == lec.getLectureId()) {
                    String st = p.data.getStatus();
                    if (st.equals("PRESENT")) present++;
                    else if (st.equals("LATE")) late++;
                    else absent++;
                }
                p = p.next;
            }
        }
        System.out.println("=== Session Summary: " + lec + " ===");
        System.out.println("Present: " + present + " | Late: " + late
                + " | Absent: " + absent + " | Not marked: " + notMarked);
    }

    // For the dashboard: overall attendance rate across all committed records
    public double getOverallAttendanceRate() {
        int total = 0, attended = 0;
        Node<AttendanceRecord> p = as.getHistoryAll().getHead();
        while (p != null) {
            total++;
            String st = p.data.getStatus();
            if (st.equals("PRESENT") || st.equals("LATE")) attended++;
            p = p.next;
        }
        return total == 0 ? 0 : attended * 100.0 / total;
    }
}
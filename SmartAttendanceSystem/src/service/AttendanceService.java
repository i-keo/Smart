package service;

import data.AttendanceRecord;
import data.Course;
import data.Lecture;
import data.Section;
import data.Student;
import data.UndoAction;
import datastructures.DNode;
import datastructures.DoublyLL;
import datastructures.Node;
import datastructures.QueueLL;
import datastructures.SinglyLLWithTail;
import datastructures.StackArray;
import datastructures.StackLL;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AttendanceService {
    public static final String NOT_MARKED = "NOT_MARKED";
    private static final int UNDO_CAPACITY = 10;

    private SinglyLLWithTail<Lecture> lectureLog;                 // all lectures
    private DoublyLL<AttendanceRecord> activeSheet;               // current session
    private StackArray<UndoAction> undoStack;                     // undo (capacity 10)
    private QueueLL<AttendanceRecord> requestQueue;       // incoming requests
    private SinglyLLWithTail<AttendanceRecord> historyAll;        // global log (chronological)
    private Lecture currentLecture;
    private boolean sessionOpen;
    private int nextLectureId;
    private int nextRecordId;

    public AttendanceService() {
        lectureLog = new SinglyLLWithTail<>();
        activeSheet = new DoublyLL<>();
        undoStack = new StackArray<>(UNDO_CAPACITY);
        requestQueue = new QueueLL<>();
        historyAll = new SinglyLLWithTail<>();
        sessionOpen = false;
        nextLectureId = 1;
        nextRecordId = 1;
    }

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    // ---------- Session ----------

    public Lecture openSession(int lectureNum, String date, String courseCode,
                               String sectionCode, CourseService cs) {
        if (sessionOpen) {
            System.out.println("Close the current session first.");
            return null;
        }
        Course course = cs.getCourseByCode(courseCode);
        Section section = cs.getSectionByCode(sectionCode);
        if (course == null || section == null) {
            System.out.println("Course or section not found.");
            return null;
        }
        if (!section.getCourseCode().equalsIgnoreCase(course.getCourseCode())) {
            System.out.println("Section does not belong to this course.");
            return null;
        }
        if (section.getEnrolledCount() == 0) {
            System.out.println("Section has no students.");
            return null;
        }
        if (findLecture(course.getCourseCode(), section.getSectionCode(), lectureNum) != null) {
            System.out.println("This lecture already exists.");
            return null;
        }

        currentLecture = new Lecture(nextLectureId++, lectureNum, date,
                course.getCourseCode(), section.getSectionCode());
        currentLecture.openSession();
        lectureLog.insertLast(currentLecture);

        // build sheet: one record per enrolled student
        activeSheet = new DoublyLL<>();
        Student[] students = section.getEnrolledStudents();
        for (int i = 0; i < section.getEnrolledCount(); i++) {
            activeSheet.insertLast(new AttendanceRecord(nextRecordId++, students[i].getStudentCode(),
                    currentLecture.getLectureId(), NOT_MARKED, now(), "system"));
        }
        activeSheet.resetToHead();

        undoStack = new StackArray<>(UNDO_CAPACITY);
        sessionOpen = true;
        return currentLecture;
    }

    // Unmarked students become ABSENT, then all records go to the global history
    public void closeSession() {
        if (!sessionOpen) {
            System.out.println("No open session.");
            return;
        }
        DNode<AttendanceRecord> p = activeSheet.getHead();
        while (p != null) {
            if (p.data.getStatus().equals(NOT_MARKED)) {
                p.data.setStatus("ABSENT", "system", now());
            }
            historyAll.insertLast(p.data);
            p = p.next;
        }
        currentLecture.closeSession();
        sessionOpen = false;
    }

    public boolean isSessionOpen() {
        return sessionOpen;
    }

    private Lecture findLecture(String courseCode, String sectionCode, int number) {
        Node<Lecture> p = lectureLog.getHead();
        while (p != null) {
            Lecture l = p.data;
            if (l.getCourseCode().equalsIgnoreCase(courseCode)
                    && l.getSectionCode().equalsIgnoreCase(sectionCode)
                    && l.getLectureNumber() == number) return l;
            p = p.next;
        }
        return null;
    }

    // ---------- Navigation ----------

    public AttendanceRecord getCurrentRecord() {
        DNode<AttendanceRecord> c = activeSheet.getCurrent();
        return c == null ? null : c.data;
    }

    public AttendanceRecord moveNext() {
        DNode<AttendanceRecord> c = activeSheet.moveNext();
        return c == null ? null : c.data;
    }

    public AttendanceRecord movePrev() {
        DNode<AttendanceRecord> c = activeSheet.movePrev();
        return c == null ? null : c.data;
    }

    // ---------- Marking ----------

    private AttendanceRecord findRecord(String studentCode) {
        DNode<AttendanceRecord> p = activeSheet.getHead();
        while (p != null) {
            if (p.data.getStudentCode().equalsIgnoreCase(studentCode)) return p.data;
            p = p.next;
        }
        return null;
    }

    // Returns false on duplicate (already marked in this session)
    public boolean markStatus(String studentCode, String status, String markedBy) {
        if (!sessionOpen) {
            System.out.println("No open session.");
            return false;
        }
        status = status.toUpperCase();
        if (!status.equals("PRESENT") && !status.equals("ABSENT") && !status.equals("LATE")) {
            System.out.println("Invalid status.");
            return false;
        }
        AttendanceRecord rec = findRecord(studentCode);
        if (rec == null) {
            System.out.println("Student is not in this session.");
            return false;
        }
        if (!rec.getStatus().equals(NOT_MARKED)) {
            System.out.println("Duplicate: " + studentCode + " already marked " + rec.getStatus()
                    + ". Undo first to change.");
            return false;
        }
        pushUndo(new UndoAction(studentCode, currentLecture.getLectureId(),
                rec.getStatus(), rec.getEditedBy()));
        rec.setStatus(status, markedBy, now());
        return true;
    }

    public boolean markCurrent(String status, String markedBy) {
        AttendanceRecord rec = getCurrentRecord();
        if (rec == null) {
            System.out.println("No current student.");
            return false;
        }
        return markStatus(rec.getStudentCode(), status, markedBy);
    }

    // ---------- Requests (Queue) ----------

    public void enqueueRequest(AttendanceRecord rec) {
        requestQueue.enqueue(rec);
    }

    public boolean processNextRequest() {
        if (requestQueue.isEmpty()) {
            System.out.println("No pending requests.");
            return false;
        }
        AttendanceRecord req = requestQueue.dequeue();
        return markStatus(req.getStudentCode(), req.getStatus(), req.getEditedBy());
    }

    // ---------- Undo (Stack) ----------

    // When the stack is full, the oldest action is dropped
    public void pushUndo(UndoAction action) {
        if (undoStack.isFull()) {
            StackLL<UndoAction> tmp = new StackLL<>();
            while (!undoStack.isEmpty()) tmp.push(undoStack.pop());
            tmp.pop(); // oldest is on top now
            while (!tmp.isEmpty()) undoStack.push(tmp.pop());
        }
        undoStack.push(action);
    }

    public boolean undo() {
        if (!sessionOpen) {
            System.out.println("No open session.");
            return false;
        }
        if (undoStack.isEmpty()) {
            System.out.println("Nothing to undo.");
            return false;
        }
        UndoAction a = undoStack.pop();
        AttendanceRecord rec = findRecord(a.getStudentCode());
        if (rec == null) return false;
        rec.setStatus(a.getPreviousStatus(), a.getPreviousEditedBy(), now());
        return true;
    }

    // ---------- History & stats ----------

    public SinglyLLWithTail<AttendanceRecord> getStudentHistory(String studentCode) {
        SinglyLLWithTail<AttendanceRecord> result = new SinglyLLWithTail<>();
        Node<AttendanceRecord> p = historyAll.getHead();
        while (p != null) {
            if (p.data.getStudentCode().equalsIgnoreCase(studentCode)) result.insertLast(p.data);
            p = p.next;
        }
        return result;
    }

    // PRESENT and LATE count as attended
    public double getAttendancePercentage(String studentCode, int totalLectures) {
        if (totalLectures <= 0) return 0;
        int count = 0;
        Node<AttendanceRecord> p = historyAll.getHead();
        while (p != null) {
            if (p.data.getStudentCode().equalsIgnoreCase(studentCode)) {
                String st = p.data.getStatus();
                if (st.equals("PRESENT") || st.equals("LATE")) count++;
            }
            p = p.next;
        }
        return count * 100.0 / totalLectures;
    }

    public double getAbsencePercentage(String studentCode, int totalLectures) {
        if (totalLectures <= 0) return 0;
        int count = 0;
        Node<AttendanceRecord> p = historyAll.getHead();
        while (p != null) {
            if (p.data.getStudentCode().equalsIgnoreCase(studentCode)
                    && p.data.getStatus().equals("ABSENT")) count++;
            p = p.next;
        }
        return count * 100.0 / totalLectures;
    }

    public int getClosedLecturesCount() {
        int c = 0;
        Node<Lecture> p = lectureLog.getHead();
        while (p != null) {
            if (!p.data.isOpen()) c++;
            p = p.next;
        }
        return c;
    }

    // ---------- Getters (for UI / reports) ----------

    public Lecture getCurrentLecture() { return currentLecture; }
    public DoublyLL<AttendanceRecord> getActiveSheet() { return activeSheet; }
    public StackArray<UndoAction> getUndoStack() { return undoStack; }
    public QueueLL<AttendanceRecord> getRequestQueue() { return requestQueue; }
    public SinglyLLWithTail<AttendanceRecord> getHistoryAll() { return historyAll; }
    public SinglyLLWithTail<Lecture> getLectureLog() { return lectureLog; }
}
package data;

public class Section {
    int sectionId;
    String sectionCode;
    String courseCode;
    Student[] enrolledStudents;
    int capacity;
    int enrolledCount;

    public Section(int sectionId, String sectionCode, String courseCode, int capacity) {
        this.sectionId = sectionId;
        this.sectionCode = sectionCode;
        this.courseCode = courseCode;
        this.capacity = capacity;
        this.enrolledStudents = new Student[capacity];
        this.enrolledCount = 0;
    }

    public boolean isFull() {
        return enrolledCount == capacity;
    }

    public boolean isEnrolled(String studentCode) {
        for (int i = 0; i < enrolledCount; i++) {
            if (enrolledStudents[i].getStudentCode().equals(studentCode))
                return true;
        }
        return false;
    }

    public boolean enrollStudent(Student s) {
        if (isFull()) {
            System.out.println("Section is full.");
            return false;
        }
        if (isEnrolled(s.getStudentCode())) {
            System.out.println("Student already enrolled.");
            return false;
        }
        enrolledStudents[enrolledCount++] = s;
        return true;
    }

    public boolean removeStudent(String studentCode) {
        for (int i = 0; i < enrolledCount; i++) {
            if (enrolledStudents[i].getStudentCode().equals(studentCode)) {
                // shift left
                for (int j = i; j < enrolledCount - 1; j++) {
                    enrolledStudents[j] = enrolledStudents[j + 1];
                }
                enrolledStudents[--enrolledCount] = null;
                return true;
            }
        }
        System.out.println("Student not found in section.");
        return false;
    }

    public Student[] getEnrolledStudents() { return enrolledStudents; }
    public int getEnrolledCount() { return enrolledCount; }
    public String getSectionCode() { return sectionCode; }
    public String getCourseCode() { return courseCode; }

    public String toString() {
        return "[" + sectionCode + "] Course: " + courseCode + " (" + enrolledCount + "/" + capacity + ")";
    }
}
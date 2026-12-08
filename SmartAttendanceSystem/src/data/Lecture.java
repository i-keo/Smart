package data;

public class Lecture {
    int lectureId;
    int lectureNumber;
    String date;
    String courseCode;
    String sectionCode;
    boolean sessionOpen;

    public Lecture(int lectureId, int lectureNumber, String date, String courseCode, String sectionCode) {
        this.lectureId = lectureId;
        this.lectureNumber = lectureNumber;
        this.date = date;
        this.courseCode = courseCode;
        this.sectionCode = sectionCode;
        this.sessionOpen = false;
    }

    public void openSession() { this.sessionOpen = true; }
    public void closeSession() { this.sessionOpen = false; }
    public boolean isOpen() { return sessionOpen; }

    public int getLectureId() { return lectureId; }
    public int getLectureNumber() { return lectureNumber; }
    public String getDate() { return date; }
    public String getCourseCode() { return courseCode; }
    public String getSectionCode() { return sectionCode; }

    public String toString() {
        return "Lecture " + lectureNumber + " | " + courseCode + " | " + sectionCode + " | " + date;
    }
}
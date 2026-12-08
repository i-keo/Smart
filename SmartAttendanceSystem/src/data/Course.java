package data;

public class Course {
    int courseId;
    String courseCode;
    String courseName;
    int creditHours;

    public Course(int courseId, String courseCode, String courseName, int creditHours) {
        this.courseId = courseId;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.creditHours = creditHours;
    }

    public int getCourseId() { return courseId; }
    public String getCourseCode() { return courseCode; }
    public String getCourseName() { return courseName; }
    public int getCreditHours() { return creditHours; }

    public String toString() {
        return "[" + courseCode + "] " + courseName + " (" + creditHours + " hrs)";
    }
}
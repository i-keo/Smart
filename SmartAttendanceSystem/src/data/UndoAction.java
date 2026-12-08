package data;

public class UndoAction {
    String studentCode;
    int lectureId;
    String previousStatus;
    String previousEditedBy;

    public UndoAction(String studentCode, int lectureId,
                      String previousStatus, String previousEditedBy) {
        this.studentCode = studentCode;
        this.lectureId = lectureId;
        this.previousStatus = previousStatus;
        this.previousEditedBy = previousEditedBy;
    }

    public String getStudentCode() { return studentCode; }
    public int getLectureId() { return lectureId; }
    public String getPreviousStatus() { return previousStatus; }
    public String getPreviousEditedBy() { return previousEditedBy; }

    public String toString() {
        return "Undo: " + studentCode + " -> " + previousStatus;
    }
}
package data;

public class AttendanceRecord {
    int recordId;
    String studentCode;
    int lectureId;
    String status;       // "PRESENT", "ABSENT", "LATE"
    String timestamp;
    String editedBy;

    public AttendanceRecord(int recordId, String studentCode, int lectureId,
                            String status, String timestamp, String editedBy) {
        this.recordId = recordId;
        this.studentCode = studentCode;
        this.lectureId = lectureId;
        this.status = status;
        this.timestamp = timestamp;
        this.editedBy = editedBy;
    }

    public void setStatus(String status, String editedBy, String timestamp) {
        this.status = status;
        this.editedBy = editedBy;
        this.timestamp = timestamp;
    }

    public int getRecordId() { return recordId; }
    public String getStudentCode() { return studentCode; }
    public int getLectureId() { return lectureId; }
    public String getStatus() { return status; }
    public String getTimestamp() { return timestamp; }
    public String getEditedBy() { return editedBy; }

    public String toString() {
        return studentCode + " | " + status + " | Lecture " + lectureId + " | " + timestamp;
    }
}
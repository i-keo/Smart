package data;

public class Student {
    int id;
    String studentCode;
    String name;
    String email;
    String program;
    int level;

    public Student(int id, String studentCode, String name, String email, String program, int level) {
        this.id = id;
        this.studentCode = studentCode;
        this.name = name;
        this.email = email;
        this.program = program;
        this.level = level;
    }

    public int getId() { return id; }
    public String getStudentCode() { return studentCode; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getProgram() { return program; }
    public int getLevel() { return level; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setLevel(int level) { this.level = level; }

    public String toString() {
        return "[" + studentCode + "] " + name + " | " + program + " Level " + level;
    }
}
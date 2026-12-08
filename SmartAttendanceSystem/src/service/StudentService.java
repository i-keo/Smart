package service;

import data.Student;
import datastructures.Node;
import datastructures.SinglyLLWithTail;

public class StudentService {
    private SinglyLLWithTail<Student> studentList;
    private int nextId;

    public StudentService() {
        studentList = new SinglyLLWithTail<>();
        nextId = 1;
    }

    public boolean addStudent(String code, String name, String email, String program, int level) {
        if (code == null || code.trim().isEmpty() || name == null || name.trim().isEmpty()) {
            System.out.println("Code and name are required.");
            return false;
        }
        if (level < 1 || level > 4) {
            System.out.println("Level must be between 1 and 4.");
            return false;
        }
        if (searchByCode(code) != null) {
            System.out.println("Student code already exists.");
            return false;
        }
        studentList.insertLast(new Student(nextId++, code.trim(), name.trim(), email, program, level));
        return true;
    }

    public boolean deleteStudent(String studentCode) {
        Student s = searchByCode(studentCode);
        if (s == null) {
            System.out.println("Student not found.");
            return false;
        }
        return studentList.delete(s);
    }

    public boolean updateStudent(String studentCode, String newName, String newEmail, int newLevel) {
        Student s = searchByCode(studentCode);
        if (s == null) {
            System.out.println("Student not found.");
            return false;
        }
        if (newName != null && !newName.trim().isEmpty()) s.setName(newName.trim());
        if (newEmail != null && !newEmail.trim().isEmpty()) s.setEmail(newEmail.trim());
        if (newLevel >= 1 && newLevel <= 4) s.setLevel(newLevel);
        return true;
    }

    // Linear search by ID - O(n)
    public Student searchByCode(String studentCode) {
        if (studentCode == null) return null;
        Node<Student> p = studentList.getHead();
        while (p != null) {
            if (p.data.getStudentCode().equalsIgnoreCase(studentCode.trim())) return p.data;
            p = p.next;
        }
        return null;
    }

    // Linear search by name (partial, case-insensitive) - O(n)
    public Student searchByName(String name) {
        if (name == null) return null;
        String key = name.trim().toLowerCase();
        Node<Student> p = studentList.getHead();
        while (p != null) {
            if (p.data.getName().toLowerCase().contains(key)) return p.data;
            p = p.next;
        }
        return null;
    }

    public void displayAllStudents() {
        if (studentList.isEmpty()) {
            System.out.println("No students.");
            return;
        }
        Node<Student> p = studentList.getHead();
        while (p != null) {
            System.out.println(p.data);
            p = p.next;
        }
    }

    public int getTotalStudents() {
        return studentList.size();
    }

    public SinglyLLWithTail<Student> getStudentList() {
        return studentList;
    }
}
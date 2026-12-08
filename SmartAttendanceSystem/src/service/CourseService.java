package service;

import data.Course;
import data.Section;
import data.Student;
import datastructures.Node;
import datastructures.SinglyLLWithTail;

public class CourseService {
    private SinglyLLWithTail<Course> courseList;
    private SinglyLLWithTail<Section> sectionList;
    private int nextCourseId;
    private int nextSectionId;

    public CourseService() {
        courseList = new SinglyLLWithTail<>();
        sectionList = new SinglyLLWithTail<>();
        nextCourseId = 1;
        nextSectionId = 1;
    }

    public boolean addCourse(String code, String name, int creditHours) {
        if (code == null || code.trim().isEmpty() || name == null || name.trim().isEmpty()) {
            System.out.println("Code and name are required.");
            return false;
        }
        if (creditHours <= 0) {
            System.out.println("Credit hours must be positive.");
            return false;
        }
        if (getCourseByCode(code) != null) {
            System.out.println("Course code already exists.");
            return false;
        }
        courseList.insertLast(new Course(nextCourseId++, code.trim(), name.trim(), creditHours));
        return true;
    }

    public boolean addSection(String sectionCode, String courseCode, int capacity) {
        if (sectionCode == null || sectionCode.trim().isEmpty()) {
            System.out.println("Section code is required.");
            return false;
        }
        if (capacity <= 0) {
            System.out.println("Capacity must be positive.");
            return false;
        }
        if (getCourseByCode(courseCode) == null) {
            System.out.println("Course not found.");
            return false;
        }
        if (getSectionByCode(sectionCode) != null) {
            System.out.println("Section code already exists.");
            return false;
        }
        sectionList.insertLast(new Section(nextSectionId++, sectionCode.trim(), courseCode.trim(), capacity));
        return true;
    }

    public boolean assignStudentToSection(String studentCode, String sectionCode, StudentService ss) {
        Student s = ss.searchByCode(studentCode);
        if (s == null) {
            System.out.println("Student not found.");
            return false;
        }
        Section sec = getSectionByCode(sectionCode);
        if (sec == null) {
            System.out.println("Section not found.");
            return false;
        }
        return sec.enrollStudent(s);
    }
    // Used when a student is deleted, so sections never keep a deleted student
    public void removeStudentFromAllSections(String studentCode) {
        Node<Section> p = sectionList.getHead();
        while (p != null) {
            if (p.data.isEnrolled(studentCode)) p.data.removeStudent(studentCode);
            p = p.next;
        }
    }
    public Section getSectionByCode(String sectionCode) {
        if (sectionCode == null) return null;
        Node<Section> p = sectionList.getHead();
        while (p != null) {
            if (p.data.getSectionCode().equalsIgnoreCase(sectionCode.trim())) return p.data;
            p = p.next;
        }
        return null;
    }

    public Course getCourseByCode(String courseCode) {
        if (courseCode == null) return null;
        Node<Course> p = courseList.getHead();
        while (p != null) {
            if (p.data.getCourseCode().equalsIgnoreCase(courseCode.trim())) return p.data;
            p = p.next;
        }
        return null;
    }

    public void displayAllCourses() {
        if (courseList.isEmpty()) {
            System.out.println("No courses.");
            return;
        }
        Node<Course> p = courseList.getHead();
        while (p != null) {
            System.out.println(p.data);
            p = p.next;
        }
    }

    public void displayAllSections() {
        if (sectionList.isEmpty()) {
            System.out.println("No sections.");
            return;
        }
        Node<Section> p = sectionList.getHead();
        while (p != null) {
            System.out.println(p.data);
            p = p.next;
        }
    }

    public void displaySectionStudents(String sectionCode) {
        Section sec = getSectionByCode(sectionCode);
        if (sec == null) {
            System.out.println("Section not found.");
            return;
        }
        System.out.println(sec);
        Student[] arr = sec.getEnrolledStudents();
        for (int i = 0; i < sec.getEnrolledCount(); i++) {
            System.out.println("  " + (i + 1) + ". " + arr[i]);
        }
    }

    public int getTotalCourses() {
        return courseList.size();
    }

    public int getTotalSections() {
        return sectionList.size();
    }

    public SinglyLLWithTail<Course> getCourseList() {
        return courseList;
    }

    public SinglyLLWithTail<Section> getSectionList() {
        return sectionList;
    }
}
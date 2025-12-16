package com.wipro.candidate.service;

import com.wipro.candidate.bean.CandidateBean;
import com.wipro.candidate.dao.CandidateDAO;
import com.wipro.candidate.util.WrongDataException;
import java.util.ArrayList;
import java.util.Scanner;

public class CandidateMain {
    private Scanner scanner = new Scanner(System.in);
    
    public String addCandidate(CandidateBean candBean) {
        try {
            // Validate input
            if (candBean == null) {
                throw new WrongDataException();
            }
            
            String name = candBean.getName();
            if (name == null || name.trim().isEmpty() || name.trim().length() < 2) {
                throw new WrongDataException();
            }
            
            // Validate marks
            if (candBean.getM1() < 0 || candBean.getM1() > 100 ||
                candBean.getM2() < 0 || candBean.getM2() > 100 ||
                candBean.getM3() < 0 || candBean.getM3() > 100) {
                throw new WrongDataException();
            }
            
            // Generate candidate ID
            CandidateDAO dao = new CandidateDAO();
            String candidateId = dao.generateCandidateId(candBean.getName());
            if (candidateId == null) {
                return "Error";
            }
            candBean.setId(candidateId);
            
            // Compute total marks
            int total = candBean.getM1() + candBean.getM2() + candBean.getM3();
            
            // Compute result and grade
            if (total >= 240) {
                candBean.setResult("PASS");
                candBean.setGrade("Distinction");
            } else if (total >= 180) {
                candBean.setResult("PASS");
                candBean.setGrade("First Class");
            } else if (total >= 150) {
                candBean.setResult("PASS");
                candBean.setGrade("Second Class");
            } else if (total >= 105) {
                candBean.setResult("PASS");
                candBean.setGrade("Third Class");
            } else {
                candBean.setResult("FAIL");
                candBean.setGrade("No Grade");
            }
            
            // Add to database
            String result = dao.addCandidate(candBean);
            if (result.equals("SUCCESS")) {
                return candBean.getId() + ":" + candBean.getResult();
            } else {
                return "Error";
            }
            
        } catch (WrongDataException e) {
            return e.toString(); // Returns "Data Incorrect"
        }
    }
    
    public ArrayList<CandidateBean> displayAll(String criteria) {
        try {
            // Validate criteria
            if (!criteria.equalsIgnoreCase("PASS") && 
                !criteria.equalsIgnoreCase("FAIL") && 
                !criteria.equalsIgnoreCase("ALL")) {
                throw new WrongDataException();
            }
            
            CandidateDAO dao = new CandidateDAO();
            return dao.getByResult(criteria);
            
        } catch (WrongDataException e) {
            return null;
        }
    }
    
    // Interactive method to add new students
    public void addNewStudent() {
        System.out.println("\n=== ADD NEW STUDENT ===");
        
        System.out.print("Enter Student Name: ");
        String name = scanner.nextLine().trim();
        
        System.out.print("Enter Marks for Subject 1 (0-100): ");
        int m1 = scanner.nextInt();
        
        System.out.print("Enter Marks for Subject 2 (0-100): ");
        int m2 = scanner.nextInt();
        
        System.out.print("Enter Marks for Subject 3 (0-100): ");
        int m3 = scanner.nextInt();
        
        scanner.nextLine(); // Consume newline
        
        // Create CandidateBean
        CandidateBean candidate = new CandidateBean(name, m1, m2, m3);
        
        // Add candidate
        String result = addCandidate(candidate);
        
        System.out.println("\nResult: " + result);
        if (result.contains(":")) {
            System.out.println("Student added successfully!");
            System.out.println("Student ID: " + result.split(":")[0]);
            System.out.println("Result: " + result.split(":")[1]);
        }
    }
    
    // Display all students
    public void viewAllStudents() {
        System.out.println("\n=== ALL STUDENTS ===");
        ArrayList<CandidateBean> students = displayAll("ALL");
        
        if (students == null || students.isEmpty()) {
            System.out.println("No students found in database.");
            return;
        }
        
        System.out.println("\nID\tName\t\tM1\tM2\tM3\tTotal\tResult\tGrade");
        System.out.println("----------------------------------------------------------------");
        for (CandidateBean student : students) {
            int total = student.getM1() + student.getM2() + student.getM3();
            System.out.printf("%s\t%-10s\t%d\t%d\t%d\t%d\t%s\t%s\n",
                student.getId(), student.getName(), 
                student.getM1(), student.getM2(), student.getM3(),
                total, student.getResult(), student.getGrade());
        }
    }
    
    // Display PASS students
    public void viewPassStudents() {
        System.out.println("\n=== PASS STUDENTS ===");
        ArrayList<CandidateBean> students = displayAll("PASS");
        
        if (students == null || students.isEmpty()) {
            System.out.println("No PASS students found.");
            return;
        }
        
        System.out.println("\nID\tName\t\tTotal\tGrade");
        System.out.println("--------------------------------------");
        for (CandidateBean student : students) {
            int total = student.getM1() + student.getM2() + student.getM3();
            System.out.printf("%s\t%-10s\t%d\t%s\n",
                student.getId(), student.getName(), total, student.getGrade());
        }
    }
    
    // Display FAIL students
    public void viewFailStudents() {
        System.out.println("\n=== FAIL STUDENTS ===");
        ArrayList<CandidateBean> students = displayAll("FAIL");
        
        if (students == null || students.isEmpty()) {
            System.out.println("No FAIL students found.");
            return;
        }
        
        System.out.println("\nID\tName\t\tTotal");
        System.out.println("-----------------------------");
        for (CandidateBean student : students) {
            int total = student.getM1() + student.getM2() + student.getM3();
            System.out.printf("%s\t%-10s\t%d\n",
                student.getId(), student.getName(), total);
        }
    }
    
    // Interactive menu
    public void showMenu() {
        while (true) {
            System.out.println("\n=== CANDIDATE MANAGEMENT SYSTEM ===");
            System.out.println("1. Add New Student");
            System.out.println("2. View All Students");
            System.out.println("3. View PASS Students");
            System.out.println("4. View FAIL Students");
            System.out.println("5. Run Test Cases");
            System.out.println("6. Exit");
            System.out.print("Enter your choice (1-6): ");
            
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline
            
            switch (choice) {
                case 1:
                    addNewStudent();
                    break;
                case 2:
                    viewAllStudents();
                    break;
                case 3:
                    viewPassStudents();
                    break;
                case 4:
                    viewFailStudents();
                    break;
                case 5:
                    runTestCases();
                    break;
                case 6:
                    System.out.println("Thank you for using Candidate Management System!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice! Please enter 1-6.");
            }
        }
    }
    
    // Run test cases
    public void runTestCases() {
        System.out.println("\n=== RUNNING TEST CASES ===");
        
        // Test 1: Null CandidateBean
        System.out.println("\nTest 1: Null CandidateBean");
        String result1 = addCandidate(null);
        System.out.println("Result: " + result1);
        
        // Test 2: Empty Name
        System.out.println("\nTest 2: Empty Name");
        CandidateBean cb2 = new CandidateBean();
        cb2.setName("");
        cb2.setM1(80);
        cb2.setM2(85);
        cb2.setM3(90);
        String result2 = addCandidate(cb2);
        System.out.println("Result: " + result2);
        
        // Test 3: Name less than 2 characters
        System.out.println("\nTest 3: Name less than 2 characters");
        CandidateBean cb3 = new CandidateBean();
        cb3.setName("A");
        cb3.setM1(80);
        cb3.setM2(85);
        cb3.setM3(90);
        String result3 = addCandidate(cb3);
        System.out.println("Result: " + result3);
        
        // Test 4: Invalid Marks Range
        System.out.println("\nTest 4: Invalid Marks Range");
        CandidateBean cb4 = new CandidateBean();
        cb4.setName("John");
        cb4.setM1(110);
        cb4.setM2(85);
        cb4.setM3(90);
        String result4 = addCandidate(cb4);
        System.out.println("Result: " + result4);
        
        // Test 5: Valid Candidate - Distinction
        System.out.println("\nTest 5: Valid Candidate - Distinction");
        CandidateBean cb5 = new CandidateBean();
        cb5.setName("Alice");
        cb5.setM1(85);
        cb5.setM2(90);
        cb5.setM3(88);
        String result5 = addCandidate(cb5);
        System.out.println("Result: " + result5);
        
        // Test 6: Valid Candidate - Fail
        System.out.println("\nTest 6: Valid Candidate - Fail");
        CandidateBean cb6 = new CandidateBean();
        cb6.setName("Bob");
        cb6.setM1(35);
        cb6.setM2(40);
        cb6.setM3(25);
        String result6 = addCandidate(cb6);
        System.out.println("Result: " + result6);
        
        // Test 7: Display PASS candidates
        System.out.println("\nTest 7: Display PASS candidates");
        ArrayList<CandidateBean> passList = displayAll("PASS");
        if (passList == null) {
            System.out.println("No candidates found or error occurred");
        } else {
            System.out.println("Found " + passList.size() + " PASS candidates");
        }
        
        // Test 8: Display ALL candidates
        System.out.println("\nTest 8: Display ALL candidates");
        ArrayList<CandidateBean> allList = displayAll("ALL");
        if (allList == null) {
            System.out.println("No candidates found or error occurred");
        } else {
            System.out.println("Found " + allList.size() + " total candidates");
        }
        
        // Test 9: Invalid Criteria
        System.out.println("\nTest 9: Invalid Criteria");
        ArrayList<CandidateBean> invalidList = displayAll("INVALID");
        if (invalidList == null) {
            System.out.println("Result: null");
        }
        
        System.out.println("\n=== TEST CASES COMPLETED ===");
    }
    
    public static void main(String[] args) {
        CandidateMain app = new CandidateMain();
        
        // Run the interactive menu
        app.showMenu();
        
        // Or run test cases directly
        // app.runTestCases();
    }
}
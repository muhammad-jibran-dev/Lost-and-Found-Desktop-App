package com.example.finialprojectcode;

// Run this class to test UserDao. You can run it many times.
// You can delete it after the test passes.
public class UserDaoTest {

    public static void main(String[] args) {
        try {
            DatabaseManager.initialize();
            UserDao dao = new UserDao();

            // 1. save a test student (only if he is not saved already)
            String regNo = "SP26-BCS-999";
            if (!dao.exists(regNo)) {
                dao.insert(new Student(regNo, "Test Student", "secret1", "03001234567"));
                System.out.println("Test student saved.");
            }

            // 2. read him back
            User student = dao.findByRegNo(regNo);
            System.out.println("Found: " + student + ", role = " + student.getRole());
            System.out.println("Right password accepted: " + student.checkPassword("secret1"));
            System.out.println("Wrong password rejected: " + !student.checkPassword("wrong"));

            // 3. the default admin must come back as an Admin object
            User admin = dao.findByRegNo("ADMIN");
            System.out.println("Admin found: " + admin + ", isAdmin = " + admin.isAdmin());

            // 4. a user that does not exist
            System.out.println("Unknown user gives null: " + (dao.findByRegNo("SP26-BCS-000") == null));
            System.out.println("exists() for unknown user: " + dao.exists("SP26-BCS-000"));

        } catch (Exception e) {
            System.out.println("TEST FAILED: " + e.getMessage());
        }
    }
}
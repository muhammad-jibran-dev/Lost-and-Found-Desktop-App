package com.example.finialprojectcode;

// Handles registration, login and logout.
public class AuthService {

    private UserDao userDao;

    public AuthService() {
        userDao = new UserDao();
    }

    // Registers a new student account.
    public void register(String name, String regNo, String phone, String password)
            throws LostFoundException {

        Validator.validateRequired("Name", name);
        Validator.validateRegNo(regNo);
        Validator.validateRequired("Phone", phone);
        Validator.validatePassword(password);

        String cleanRegNo = regNo.trim().toUpperCase();
        if (userDao.exists(cleanRegNo)) {
            throw new DuplicateUserException(cleanRegNo);
        }

        Student student = new Student(cleanRegNo, name.trim(), password, phone.trim());
        userDao.insert(student);
    }

    // Checks login details and remembers the logged-in user.
    public User login(String regNo, String password) throws LostFoundException {

        if (regNo == null || password == null) {
            throw new AuthenticationException();
        }

        User user = userDao.findByRegNo(regNo.trim().toUpperCase());
        if (user == null || !user.checkPassword(password)) {
            throw new AuthenticationException();
        }

        Session.setCurrentUser(user);
        return user;
    }

    // Logs out the current user.
    public void logout() {
        Session.clear();
    }
}

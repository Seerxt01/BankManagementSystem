package service;

import dao.AdminDAO;
import exception.AuthenticationException;
import model.Admin;
import util.PasswordUtil;

import java.sql.SQLException;

public class AuthService {

    private AdminDAO adminDAO = new AdminDAO();

    public Admin login(String username, String plainPassword) throws AuthenticationException, SQLException {
        Admin admin = adminDAO.findByUsername(username);

        if (admin == null) {
            throw new AuthenticationException("No user found with username: " + username);
        }

        String hashedInput = PasswordUtil.hash(plainPassword);
        if (!hashedInput.equals(admin.getPassword())) {
            throw new AuthenticationException("Incorrect password.");
        }

        return admin;
    }
}

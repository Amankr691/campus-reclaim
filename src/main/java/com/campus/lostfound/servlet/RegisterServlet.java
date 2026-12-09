package com.campus.lostfound.servlet;

import com.campus.lostfound.dao.UserDAO;
import com.campus.lostfound.model.User;
import com.campus.lostfound.util.CsrfUtil;
import com.campus.lostfound.util.PasswordUtil;
import com.campus.lostfound.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles student registration.
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!CsrfUtil.isValid(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }

        String name = Validator.trimOrEmpty(req.getParameter("name"));
        String email = Validator.trimOrEmpty(req.getParameter("email")).toLowerCase();
        String rollNo = Validator.trimOrEmpty(req.getParameter("rollNo")).toUpperCase();
        String phone = Validator.trimOrEmpty(req.getParameter("phone"));
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        List<String> errors = new ArrayList<>();
        if (Validator.isBlank(name) || name.length() < 2 || name.length() > 100) {
            errors.add("Full name must be between 2 and 100 characters.");
        }
        if (!Validator.isValidEmail(email)) {
            errors.add("Please enter a valid college email address.");
        }
        if (!Validator.isValidRollNo(rollNo)) {
            errors.add("Roll number must be 3-30 alphanumeric characters (hyphens allowed).");
        }
        if (!Validator.isValidPhone(phone)) {
            errors.add("Please enter a valid phone number (7-15 digits).");
        }
        if (!Validator.isValidPassword(password)) {
            errors.add("Password must be 6 to 64 characters.");
        } else if (!password.equals(confirmPassword)) {
            errors.add("Passwords do not match.");
        }

        try {
            if (errors.isEmpty()) {
                if (userDAO.existsByEmail(email)) {
                    errors.add("An account with this email already exists.");
                }
                if (userDAO.existsByRollNo(rollNo)) {
                    errors.add("An account with this roll number already exists.");
                }
            }

            if (!errors.isEmpty()) {
                req.setAttribute("errors", errors);
                req.setAttribute("name", name);
                req.setAttribute("email", email);
                req.setAttribute("rollNo", rollNo);
                req.setAttribute("phone", phone);
                req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
                return;
            }

            User user = new User();
            user.setName(name);
            user.setEmail(email);
            user.setRollNo(rollNo);
            user.setPhone(phone);
            user.setPasswordHash(PasswordUtil.hashPassword(password));
            user.setRole(User.ROLE_STUDENT);
            userDAO.create(user);

            resp.sendRedirect(req.getContextPath() + "/login?registered=1");
        } catch (SQLException e) {
            throw new ServletException("Registration failed due to a database error.", e);
        }
    }
}

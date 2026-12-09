package com.campus.lostfound.servlet;

import com.campus.lostfound.dao.ClaimDAO;
import com.campus.lostfound.model.Claim;
import com.campus.lostfound.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Displays the student's submitted ownership claims and pickup details if approved.
 */
@WebServlet("/my-claims")
public class MyClaimsServlet extends HttpServlet {

    private final ClaimDAO claimDAO = new ClaimDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("currentUser");
        try {
            List<Claim> claims = claimDAO.findByClaimantId(user.getId());
            req.setAttribute("claims", claims);
            req.getRequestDispatcher("/WEB-INF/views/my-claims.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Unable to load your claims.", e);
        }
    }
}

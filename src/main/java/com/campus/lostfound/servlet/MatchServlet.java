package com.campus.lostfound.servlet;

import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.MatchResult;
import com.campus.lostfound.model.User;
import com.campus.lostfound.service.MatchingService;
import com.campus.lostfound.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Displays explainable match suggestions (score >= 40) for a student's LOST item.
 */
@WebServlet("/matches")
public class MatchServlet extends HttpServlet {

    private final ItemDAO itemDAO = new ItemDAO();
    private final MatchingService matchingService = new MatchingService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("currentUser");
        Integer lostId = Validator.parsePositiveInt(req.getParameter("lostId"));

        try {
            if (lostId == null) {
                // Default to user's latest LOST report if none specified
                List<Item> myItems = itemDAO.findByUserId(user.getId());
                for (Item i : myItems) {
                    if (i.isLost()) {
                        lostId = i.getId();
                        break;
                    }
                }
                if (lostId == null) {
                    req.setAttribute("noLostItems", true);
                    req.getRequestDispatcher("/WEB-INF/views/matches.jsp").forward(req, resp);
                    return;
                }
            }

            Item lostItem = itemDAO.findById(lostId);
            if (lostItem == null || !lostItem.isLost()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Lost report not found.");
                return;
            }
            if (lostItem.getUserId() != user.getId() && !user.isAdmin()) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "You can only view matches for your own lost reports.");
                return;
            }

            List<MatchResult> matches = matchingService.matchAndCacheForLostItem(lostItem);
            req.setAttribute("lostItem", lostItem);
            req.setAttribute("matches", matches);
            req.getRequestDispatcher("/WEB-INF/views/matches.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Unable to compute suggested matches.", e);
        }
    }
}

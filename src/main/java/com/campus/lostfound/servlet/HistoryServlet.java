package com.campus.lostfound.servlet;

import com.campus.lostfound.dao.HistoryDAO;
import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.ItemHistory;
import com.campus.lostfound.model.User;
import com.campus.lostfound.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

/**
 * Displays RETURNED and UNCLAIMED items plus the claim/item audit log.
 * Students see their own history; Admin sees everything.
 */
@WebServlet("/history")
public class HistoryServlet extends HttpServlet {

    private final ItemDAO itemDAO = new ItemDAO();
    private final HistoryDAO historyDAO = new HistoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("currentUser");
        Integer scopeUserId = user.isAdmin() ? null : user.getId();

        String status = Validator.trimOrEmpty(req.getParameter("status"));
        String category = Validator.trimOrEmpty(req.getParameter("category"));
        String fromStr = Validator.trimOrEmpty(req.getParameter("fromDate"));
        String toStr = Validator.trimOrEmpty(req.getParameter("toDate"));
        String search = Validator.trimOrEmpty(req.getParameter("search"));

        Date fromDate = Validator.parseDate(fromStr);
        Date toDate = Validator.parseDate(toStr);

        try {
            List<Item> historyItems = itemDAO.findHistoryItems(
                    status, category, fromDate, toDate, search, scopeUserId);
            List<ItemHistory> auditLogs = historyDAO.findAuditLogs(
                    scopeUserId, search, fromDate, toDate);

            req.setAttribute("historyItems", historyItems);
            req.setAttribute("auditLogs", auditLogs);
            req.setAttribute("categories", Validator.CATEGORIES);
            req.setAttribute("status", status);
            req.setAttribute("category", category);
            req.setAttribute("fromDate", fromStr);
            req.setAttribute("toDate", toStr);
            req.setAttribute("search", search);
            req.getRequestDispatcher("/WEB-INF/views/history.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Unable to load history.", e);
        }
    }
}

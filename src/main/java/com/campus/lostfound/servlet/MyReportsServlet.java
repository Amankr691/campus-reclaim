package com.campus.lostfound.servlet;

import com.campus.lostfound.dao.HistoryDAO;
import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.model.Item;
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
 * Lists the logged-in user's LOST and FOUND reports and supports delete/close for own items.
 */
@WebServlet("/my-reports")
public class MyReportsServlet extends HttpServlet {

    private final ItemDAO itemDAO = new ItemDAO();
    private final HistoryDAO historyDAO = new HistoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("currentUser");
        try {
            List<Item> items = itemDAO.findByUserId(user.getId());
            req.setAttribute("items", items);
            req.getRequestDispatcher("/WEB-INF/views/my-reports.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Unable to load your reports.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("currentUser");
        String action = req.getParameter("action");
        Integer itemId = com.campus.lostfound.util.Validator.parsePositiveInt(req.getParameter("itemId"));

        if (itemId == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid item ID.");
            return;
        }

        try {
            Item item = itemDAO.findById(itemId);
            if (item == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Item not found.");
                return;
            }
            if (item.getUserId() != user.getId() && !user.isAdmin()) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "You can only modify your own reports.");
                return;
            }

            if ("delete".equals(action)) {
                historyDAO.logAction(null, null, user.getId(), "ITEM_DELETED",
                        "Deleted " + item.getType() + " report #" + item.getId() + " (" + item.getTitle() + ").");
                itemDAO.deleteById(itemId);
                resp.sendRedirect(req.getContextPath() + "/my-reports?deleted=1");
            } else if ("close".equals(action) && item.isLost()) {
                itemDAO.updateStatus(itemId, Item.STATUS_CLOSED);
                historyDAO.logAction(itemId, null, user.getId(), "LOST_REPORT_CLOSED",
                        "Closed lost report '" + item.getTitle() + "'.");
                resp.sendRedirect(req.getContextPath() + "/my-reports?closed=1");
            } else {
                resp.sendRedirect(req.getContextPath() + "/my-reports");
            }
        } catch (SQLException e) {
            throw new ServletException("Unable to process report action.", e);
        }
    }
}

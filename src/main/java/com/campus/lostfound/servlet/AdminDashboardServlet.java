package com.campus.lostfound.servlet;

import com.campus.lostfound.dao.ClaimDAO;
import com.campus.lostfound.dao.HistoryDAO;
import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.User;
import com.campus.lostfound.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Admin dashboard: summary counts, item management, mark returned, and archive stale items.
 */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private static final int STALE_DAYS = 30;
    private final ItemDAO itemDAO = new ItemDAO();
    private final ClaimDAO claimDAO = new ClaimDAO();
    private final HistoryDAO historyDAO = new HistoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String typeFilter = Validator.trimOrEmpty(req.getParameter("type"));
        String statusFilter = Validator.trimOrEmpty(req.getParameter("status"));

        try {
            Map<String, Integer> counts = itemDAO.getDashboardCounts();
            List<Item> items = itemDAO.findAllForAdmin(typeFilter, statusFilter);
            req.setAttribute("counts", counts);
            req.setAttribute("items", items);
            req.setAttribute("typeFilter", typeFilter);
            req.setAttribute("statusFilter", statusFilter);
            req.getRequestDispatcher("/WEB-INF/views/admin-dashboard.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Unable to load admin dashboard.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User admin = (User) req.getSession().getAttribute("currentUser");
        String action = req.getParameter("action");

        try {
            if ("markReturned".equals(action)) {
                Integer itemId = Validator.parsePositiveInt(req.getParameter("itemId"));
                String handedOverTo = Validator.trimOrEmpty(req.getParameter("handedOverTo"));
                if (itemId == null || Validator.isBlank(handedOverTo)) {
                    resp.sendRedirect(req.getContextPath() + "/admin/dashboard?error=handover");
                    return;
                }
                itemDAO.markReturned(itemId, handedOverTo);
                claimDAO.markCompletedForFoundItem(itemId);
                historyDAO.logAction(itemId, null, admin.getId(), "ITEM_MARKED_RETURNED",
                        "Item #" + itemId + " physically handed over to " + handedOverTo + ".");
                resp.sendRedirect(req.getContextPath() + "/admin/dashboard?returned=1");

            } else if ("archiveStale".equals(action)) {
                List<Integer> staleIds = itemDAO.findStaleAvailableFoundItemIds(STALE_DAYS);
                int updated = itemDAO.archiveStaleFoundItems(STALE_DAYS);
                for (Integer staleId : staleIds) {
                    historyDAO.logAction(staleId, null, admin.getId(), "ITEM_MARKED_UNCLAIMED",
                            "Archived as UNCLAIMED after " + STALE_DAYS + " days.");
                }
                resp.sendRedirect(req.getContextPath() + "/admin/dashboard?archived=" + updated);

            } else if ("deleteItem".equals(action)) {
                Integer itemId = Validator.parsePositiveInt(req.getParameter("itemId"));
                if (itemId != null) {
                    Item existing = itemDAO.findById(itemId);
                    String title = existing != null ? existing.getTitle() : ("#" + itemId);
                    historyDAO.logAction(null, null, admin.getId(), "ITEM_DELETED",
                            "Admin deleted report #" + itemId + " (" + title + ").");
                    itemDAO.deleteById(itemId);
                }
                resp.sendRedirect(req.getContextPath() + "/admin/dashboard?deleted=1");
            } else {
                resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            }
        } catch (SQLException e) {
            throw new ServletException("Unable to execute admin action.", e);
        }
    }
}

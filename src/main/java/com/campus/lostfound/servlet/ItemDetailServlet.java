package com.campus.lostfound.servlet;

import com.campus.lostfound.dao.HistoryDAO;
import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.dao.QuestionDAO;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.User;
import com.campus.lostfound.service.MatchingService;
import com.campus.lostfound.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Displays item details and allows owner/admin editing.
 * Never exposes verification answers in HTML/JS.
 */
@WebServlet("/item-details")
public class ItemDetailServlet extends HttpServlet {

    private final ItemDAO itemDAO = new ItemDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();
    private final HistoryDAO historyDAO = new HistoryDAO();
    private final MatchingService matchingService = new MatchingService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("currentUser");
        Integer itemId = Validator.parsePositiveInt(req.getParameter("id"));
        if (itemId == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing item ID.");
            return;
        }

        try {
            Item item = itemDAO.findById(itemId);
            if (item == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Item not found.");
                return;
            }

            boolean canManage = (item.getUserId() == user.getId()) || user.isAdmin();
            req.setAttribute("item", item);
            req.setAttribute("canManage", canManage);
            req.setAttribute("editMode", canManage && "1".equals(req.getParameter("edit")));
            req.setAttribute("categories", Validator.CATEGORIES);
            req.setAttribute("locations", Validator.LOCATIONS);

            if (item.isFound()) {
                // Only question texts (never answers!) are loaded here
                req.setAttribute("questions", questionDAO.findByItemIdForClaimant(itemId));
            }
            req.getRequestDispatcher("/WEB-INF/views/item-details.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Unable to load item details.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("currentUser");
        Integer itemId = Validator.parsePositiveInt(req.getParameter("id"));
        if (itemId == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid item ID.");
            return;
        }

        try {
            Item existing = itemDAO.findById(itemId);
            if (existing == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Item not found.");
                return;
            }
            if (existing.getUserId() != user.getId() && !user.isAdmin()) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "You can only edit your own reports.");
                return;
            }

            String title = Validator.trimOrEmpty(req.getParameter("title"));
            String category = Validator.trimOrEmpty(req.getParameter("category"));
            String description = Validator.trimOrEmpty(req.getParameter("description"));
            String location = Validator.trimOrEmpty(req.getParameter("location"));
            String dateStr = Validator.trimOrEmpty(req.getParameter("itemDate"));
            String keptAt = Validator.trimOrEmpty(req.getParameter("keptAt"));

            List<String> errors = new ArrayList<>();
            if (Validator.isBlank(title) || title.length() < 3 || title.length() > 150) {
                errors.add("Title must be 3-150 characters.");
            }
            if (!Validator.isValidCategory(category)) {
                errors.add("Please select a valid category.");
            }
            if (Validator.isBlank(description) || description.length() < 10) {
                errors.add("Description must be at least 10 characters.");
            }
            if (!Validator.isValidLocation(location)) {
                errors.add("Please select a valid location.");
            }
            Date itemDate = Validator.parseDate(dateStr);
            if (itemDate == null) {
                errors.add("Please enter a valid date (not in the future).");
            }
            if (existing.isFound() && Validator.isBlank(keptAt)) {
                errors.add("Please specify where the found item is kept.");
            }

            if (!errors.isEmpty()) {
                req.setAttribute("errors", errors);
                req.setAttribute("item", existing);
                req.setAttribute("canManage", true);
                req.setAttribute("editMode", true);
                req.setAttribute("categories", Validator.CATEGORIES);
                req.setAttribute("locations", Validator.LOCATIONS);
                req.getRequestDispatcher("/WEB-INF/views/item-details.jsp").forward(req, resp);
                return;
            }

            existing.setTitle(title);
            existing.setCategory(category);
            existing.setDescription(description);
            existing.setLocation(location);
            existing.setItemDate(itemDate);
            if (existing.isFound()) {
                existing.setKeptAt(keptAt);
            }
            itemDAO.update(existing);

            // Recompute matches after update
            if (existing.isLost()) {
                matchingService.matchAndCacheForLostItem(existing);
            } else {
                matchingService.matchAndCacheForFoundItem(existing);
            }

            historyDAO.logAction(itemId, null, user.getId(), "ITEM_UPDATED",
                    "Updated report '" + title + "'.");
            resp.sendRedirect(req.getContextPath() + "/item-details?id=" + itemId + "&updated=1");
        } catch (SQLException e) {
            throw new ServletException("Unable to update item.", e);
        }
    }
}

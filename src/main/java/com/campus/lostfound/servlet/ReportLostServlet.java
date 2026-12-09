package com.campus.lostfound.servlet;

import com.campus.lostfound.dao.HistoryDAO;
import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.MatchResult;
import com.campus.lostfound.model.User;
import com.campus.lostfound.service.MatchingService;
import com.campus.lostfound.util.CsrfUtil;
import com.campus.lostfound.util.FileUploadUtil;
import com.campus.lostfound.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles reporting of LOST campus items and triggers automatic smart matching.
 */
@WebServlet("/report-lost")
@MultipartConfig(maxFileSize = 2 * 1024 * 1024, maxRequestSize = 5 * 1024 * 1024)
public class ReportLostServlet extends HttpServlet {

    private final ItemDAO itemDAO = new ItemDAO();
    private final HistoryDAO historyDAO = new HistoryDAO();
    private final MatchingService matchingService = new MatchingService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("categories", Validator.CATEGORIES);
        req.setAttribute("locations", Validator.LOCATIONS);
        req.getRequestDispatcher("/WEB-INF/views/report-lost.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!CsrfUtil.isValid(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }

        User user = (User) req.getSession().getAttribute("currentUser");
        String title = Validator.trimOrEmpty(req.getParameter("title"));
        String category = Validator.trimOrEmpty(req.getParameter("category"));
        String description = Validator.trimOrEmpty(req.getParameter("description"));
        String location = Validator.trimOrEmpty(req.getParameter("location"));
        String dateStr = Validator.trimOrEmpty(req.getParameter("itemDate"));

        List<String> errors = new ArrayList<>();
        if (Validator.isBlank(title) || title.length() < 3 || title.length() > 150) {
            errors.add("Item title must be between 3 and 150 characters.");
        }
        if (!Validator.isValidCategory(category)) {
            errors.add("Please select a valid item category.");
        }
        if (Validator.isBlank(description) || description.length() < 10) {
            errors.add("Please provide a descriptive summary (at least 10 characters).");
        }
        if (!Validator.isValidLocation(location)) {
            errors.add("Please select a valid campus location.");
        }
        Date itemDate = Validator.parseDate(dateStr);
        if (itemDate == null) {
            errors.add("Please enter a valid date lost (not in the future).");
        }

        String imagePath = null;
        if (errors.isEmpty()) {
            try {
                Part imagePart = req.getPart("image");
                imagePath = FileUploadUtil.saveImage(imagePart, getServletContext());
            } catch (IllegalArgumentException e) {
                errors.add(e.getMessage());
            }
        }

        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            req.setAttribute("title", title);
            req.setAttribute("category", category);
            req.setAttribute("description", description);
            req.setAttribute("location", location);
            req.setAttribute("itemDate", dateStr);
            req.setAttribute("categories", Validator.CATEGORIES);
            req.setAttribute("locations", Validator.LOCATIONS);
            req.getRequestDispatcher("/WEB-INF/views/report-lost.jsp").forward(req, resp);
            return;
        }

        try {
            Item item = new Item();
            item.setUserId(user.getId());
            item.setType(Item.TYPE_LOST);
            item.setTitle(title);
            item.setCategory(category);
            item.setDescription(description);
            item.setLocation(location);
            item.setItemDate(itemDate);
            item.setImagePath(imagePath);
            item.setStatus(Item.STATUS_OPEN);

            int itemId = itemDAO.create(item);
            List<MatchResult> matches = matchingService.matchAndCacheForLostItem(item);
            historyDAO.logAction(itemId, null, user.getId(), "REPORT_LOST",
                    "Reported lost item '" + title + "' at " + location + " (" + matches.size() + " matches found).");

            resp.sendRedirect(req.getContextPath() + "/matches?lostId=" + itemId + "&submitted=1");
        } catch (SQLException e) {
            throw new ServletException("Unable to save lost report.", e);
        }
    }
}

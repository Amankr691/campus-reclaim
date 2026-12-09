package com.campus.lostfound.servlet;

import com.campus.lostfound.dao.HistoryDAO;
import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.dao.QuestionDAO;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.MatchResult;
import com.campus.lostfound.model.User;
import com.campus.lostfound.model.VerificationQuestion;
import com.campus.lostfound.service.MatchingService;
import com.campus.lostfound.util.CsrfUtil;
import com.campus.lostfound.util.FileUploadUtil;
import com.campus.lostfound.util.TextUtil;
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
 * Handles reporting of FOUND campus items along with 2-3 hidden verification questions.
 */
@WebServlet("/report-found")
@MultipartConfig(maxFileSize = 2 * 1024 * 1024, maxRequestSize = 5 * 1024 * 1024)
public class ReportFoundServlet extends HttpServlet {

    private final ItemDAO itemDAO = new ItemDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();
    private final HistoryDAO historyDAO = new HistoryDAO();
    private final MatchingService matchingService = new MatchingService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("categories", Validator.CATEGORIES);
        req.setAttribute("locations", Validator.LOCATIONS);
        req.getRequestDispatcher("/WEB-INF/views/report-found.jsp").forward(req, resp);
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
        String keptAt = Validator.trimOrEmpty(req.getParameter("keptAt"));

        String q1 = Validator.trimOrEmpty(req.getParameter("question1"));
        String a1 = Validator.trimOrEmpty(req.getParameter("answer1"));
        String q2 = Validator.trimOrEmpty(req.getParameter("question2"));
        String a2 = Validator.trimOrEmpty(req.getParameter("answer2"));
        String q3 = Validator.trimOrEmpty(req.getParameter("question3"));
        String a3 = Validator.trimOrEmpty(req.getParameter("answer3"));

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
            errors.add("Please enter a valid date found (not in the future).");
        }
        if (Validator.isBlank(keptAt) || keptAt.length() > 150) {
            errors.add("Please specify where the found item is currently kept.");
        }

        // Validate 2 required verification questions + optional 3rd
        if (Validator.isBlank(q1) || Validator.isBlank(TextUtil.normalizeAnswer(a1))) {
            errors.add("Verification Question 1 and its answer are required.");
        }
        if (Validator.isBlank(q2) || Validator.isBlank(TextUtil.normalizeAnswer(a2))) {
            errors.add("Verification Question 2 and its answer are required.");
        }
        boolean hasQ3 = !Validator.isBlank(q3) || !Validator.isBlank(a3);
        if (hasQ3 && (Validator.isBlank(q3) || Validator.isBlank(TextUtil.normalizeAnswer(a3)))) {
            errors.add("If adding Verification Question 3, both question and answer are required.");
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
            req.setAttribute("keptAt", keptAt);
            req.setAttribute("question1", q1);
            req.setAttribute("question2", q2);
            req.setAttribute("question3", q3);
            req.setAttribute("categories", Validator.CATEGORIES);
            req.setAttribute("locations", Validator.LOCATIONS);
            req.getRequestDispatcher("/WEB-INF/views/report-found.jsp").forward(req, resp);
            return;
        }

        try {
            Item item = new Item();
            item.setUserId(user.getId());
            item.setType(Item.TYPE_FOUND);
            item.setTitle(title);
            item.setCategory(category);
            item.setDescription(description);
            item.setLocation(location);
            item.setItemDate(itemDate);
            item.setKeptAt(keptAt);
            item.setImagePath(imagePath);
            item.setStatus(Item.STATUS_AVAILABLE);

            int itemId = itemDAO.create(item);

            List<VerificationQuestion> questions = new ArrayList<>();
            questions.add(new VerificationQuestion(0, itemId, 1, q1, TextUtil.normalizeAnswer(a1)));
            questions.add(new VerificationQuestion(0, itemId, 2, q2, TextUtil.normalizeAnswer(a2)));
            if (hasQ3) {
                questions.add(new VerificationQuestion(0, itemId, 3, q3, TextUtil.normalizeAnswer(a3)));
            }
            questionDAO.insertQuestions(itemId, questions);

            List<MatchResult> matches = matchingService.matchAndCacheForFoundItem(item);
            historyDAO.logAction(itemId, null, user.getId(), "REPORT_FOUND",
                    "Reported found item '" + title + "' kept at " + keptAt + " (" + matches.size() + " lost matches).");

            resp.sendRedirect(req.getContextPath() + "/my-reports?foundCreated=1");
        } catch (SQLException e) {
            throw new ServletException("Unable to save found report.", e);
        }
    }
}

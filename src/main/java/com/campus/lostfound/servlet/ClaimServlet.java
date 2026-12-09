package com.campus.lostfound.servlet;

import com.campus.lostfound.dao.ClaimDAO;
import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.dao.QuestionDAO;
import com.campus.lostfound.model.Claim;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.User;
import com.campus.lostfound.model.VerificationQuestion;
import com.campus.lostfound.service.VerificationService;
import com.campus.lostfound.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Displays verification questions (without answers) and processes ownership claims.
 */
@WebServlet("/claim")
public class ClaimServlet extends HttpServlet {

    private final ItemDAO itemDAO = new ItemDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();
    private final ClaimDAO claimDAO = new ClaimDAO();
    private final VerificationService verificationService = new VerificationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("currentUser");
        Integer foundItemId = Validator.parsePositiveInt(req.getParameter("itemId"));
        Integer lostId = Validator.parsePositiveInt(req.getParameter("lostId"));

        if (foundItemId == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing found item ID.");
            return;
        }

        try {
            Item foundItem = itemDAO.findById(foundItemId);
            if (foundItem == null || !foundItem.isFound()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Found item not found.");
                return;
            }
            if (foundItem.getUserId() == user.getId()) {
                req.setAttribute("blockedReason", "You cannot claim an item that you reported as found.");
            } else if (Item.STATUS_RETURNED.equals(foundItem.getStatus())
                    || Item.STATUS_UNCLAIMED.equals(foundItem.getStatus())) {
                req.setAttribute("blockedReason", "This item is already closed (" + foundItem.getStatus() + ").");
            }

            int priorAttempts = claimDAO.countAttemptsByUserAndItem(foundItemId, user.getId());
            int attemptsRemaining = Math.max(0, VerificationService.MAX_ATTEMPTS_PER_ITEM - priorAttempts);
            if (attemptsRemaining == 0) {
                req.setAttribute("blockedReason", "You have reached the maximum of 2 claim attempts for this item.");
            }

            // Strictly load question texts ONLY (answers remain null and never leave server)
            List<VerificationQuestion> questions = questionDAO.findByItemIdForClaimant(foundItemId);
            List<Item> myLostItems = itemDAO.findByUserId(user.getId()).stream()
                    .filter(Item::isLost)
                    .toList();

            req.setAttribute("foundItem", foundItem);
            req.setAttribute("lostId", lostId);
            req.setAttribute("myLostItems", myLostItems);
            req.setAttribute("questions", questions);
            req.setAttribute("attemptsUsed", priorAttempts);
            req.setAttribute("attemptsRemaining", attemptsRemaining);
            req.getRequestDispatcher("/WEB-INF/views/claim-form.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Unable to load claim form.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("currentUser");
        Integer foundItemId = Validator.parsePositiveInt(req.getParameter("foundItemId"));
        Integer lostItemId = Validator.parsePositiveInt(req.getParameter("lostItemId"));

        if (foundItemId == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid found item ID.");
            return;
        }

        try {
            List<VerificationQuestion> questions = questionDAO.findByItemIdForClaimant(foundItemId);
            Map<Integer, String> submittedAnswers = new HashMap<>();
            boolean missingAnswer = false;
            for (VerificationQuestion q : questions) {
                String ans = Validator.trimOrEmpty(req.getParameter("answer_" + q.getId()));
                if (Validator.isBlank(ans)) {
                    missingAnswer = true;
                }
                submittedAnswers.put(q.getId(), ans);
            }

            if (missingAnswer) {
                req.setAttribute("error", "Please answer all verification questions before submitting.");
                doGetFormReload(req, resp, foundItemId, lostItemId, user.getId(), questions);
                return;
            }

            Claim claim = verificationService.submitClaim(foundItemId, lostItemId, user.getId(), submittedAnswers);
            resp.sendRedirect(req.getContextPath() + "/my-claims?submitted=" + claim.getStatus());
        } catch (IllegalStateException | IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            try {
                List<VerificationQuestion> questions = questionDAO.findByItemIdForClaimant(foundItemId);
                doGetFormReload(req, resp, foundItemId, lostItemId, user.getId(), questions);
            } catch (SQLException sqle) {
                throw new ServletException(sqle);
            }
        } catch (SQLException e) {
            throw new ServletException("Unable to submit claim.", e);
        }
    }

    private void doGetFormReload(HttpServletRequest req, HttpServletResponse resp, int foundItemId,
                                 Integer lostId, int userId, List<VerificationQuestion> questions)
            throws SQLException, ServletException, IOException {
        Item foundItem = itemDAO.findById(foundItemId);
        int priorAttempts = claimDAO.countAttemptsByUserAndItem(foundItemId, userId);
        req.setAttribute("foundItem", foundItem);
        req.setAttribute("lostId", lostId);
        req.setAttribute("questions", questions);
        req.setAttribute("attemptsUsed", priorAttempts);
        req.setAttribute("attemptsRemaining", Math.max(0, VerificationService.MAX_ATTEMPTS_PER_ITEM - priorAttempts));
        req.setAttribute("myLostItems", itemDAO.findByUserId(userId).stream().filter(Item::isLost).toList());
        req.getRequestDispatcher("/WEB-INF/views/claim-form.jsp").forward(req, resp);
    }
}

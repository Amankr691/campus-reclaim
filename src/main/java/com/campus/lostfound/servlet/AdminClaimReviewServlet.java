package com.campus.lostfound.servlet;

import com.campus.lostfound.dao.ClaimDAO;
import com.campus.lostfound.dao.HistoryDAO;
import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.model.Claim;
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

/**
 * Admin queue for disputed/conflicting claims and side-by-side answer review.
 */
@WebServlet(urlPatterns = {"/admin/disputed-claims", "/admin/claim-review"})
public class AdminClaimReviewServlet extends HttpServlet {

    private final ClaimDAO claimDAO = new ClaimDAO();
    private final ItemDAO itemDAO = new ItemDAO();
    private final HistoryDAO historyDAO = new HistoryDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        try {
            if ("/admin/disputed-claims".equals(path)) {
                List<Claim> claims = claimDAO.findDisputedAndReviewClaims();
                req.setAttribute("claims", claims);
                req.getRequestDispatcher("/WEB-INF/views/disputed-claims.jsp").forward(req, resp);
                return;
            }

            Integer claimId = Validator.parsePositiveInt(req.getParameter("id"));
            if (claimId == null) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing claim ID.");
                return;
            }

            Claim claim = claimDAO.findByIdWithAnswers(claimId);
            if (claim == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Claim not found.");
                return;
            }
            Item foundItem = itemDAO.findById(claim.getFoundItemId());
            List<Claim> competingClaims = claimDAO.findByFoundItemId(claim.getFoundItemId());

            req.setAttribute("claim", claim);
            req.setAttribute("foundItem", foundItem);
            req.setAttribute("competingClaims", competingClaims);
            req.getRequestDispatcher("/WEB-INF/views/claim-review.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Unable to load disputed claim review.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User admin = (User) req.getSession().getAttribute("currentUser");
        Integer claimId = Validator.parsePositiveInt(req.getParameter("claimId"));
        String decision = Validator.trimOrEmpty(req.getParameter("decision"));
        String remark = Validator.trimOrEmpty(req.getParameter("remark"));

        if (claimId == null || (!"APPROVE".equals(decision) && !"REJECT".equals(decision))) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid claim review decision.");
            return;
        }
        if (Validator.isBlank(remark)) {
            remark = "APPROVE".equals(decision) ? "Approved after admin verification." : "Rejected after admin review.";
        }

        try {
            Claim claim = claimDAO.findByIdWithAnswers(claimId);
            if (claim == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Claim not found.");
                return;
            }

            if ("APPROVE".equals(decision)) {
                claimDAO.updateAdminReview(claimId, Claim.STATUS_APPROVED, remark, admin.getId());
                itemDAO.updateStatus(claim.getFoundItemId(), Item.STATUS_CLAIM_PENDING);
                historyDAO.logAction(claim.getFoundItemId(), claimId, admin.getId(),
                        "CLAIM_ADMIN_APPROVED", "Admin approved claim #" + claimId + ": " + remark);
            } else {
                claimDAO.updateAdminReview(claimId, Claim.STATUS_REJECTED, remark, admin.getId());
                int remaining = claimDAO.countActiveClaimsForFoundItem(claim.getFoundItemId());
                if (remaining == 0) {
                    itemDAO.updateStatus(claim.getFoundItemId(), Item.STATUS_AVAILABLE);
                }
                historyDAO.logAction(claim.getFoundItemId(), claimId, admin.getId(),
                        "CLAIM_ADMIN_REJECTED", "Admin rejected claim #" + claimId + ": " + remark);
            }

            resp.sendRedirect(req.getContextPath() + "/admin/disputed-claims?reviewed=1");
        } catch (SQLException e) {
            throw new ServletException("Unable to submit claim decision.", e);
        }
    }
}

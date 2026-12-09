package com.campus.lostfound.servlet;

import com.campus.lostfound.dao.ClaimDAO;
import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.model.Claim;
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
 * Student dashboard displaying personal reports and claim statuses.
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final ItemDAO itemDAO = new ItemDAO();
    private final ClaimDAO claimDAO = new ClaimDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("currentUser");
        try {
            List<Item> myItems = itemDAO.findByUserId(user.getId());
            List<Claim> myClaims = claimDAO.findByClaimantId(user.getId());

            long lostCount = myItems.stream().filter(Item::isLost).count();
            long foundCount = myItems.stream().filter(Item::isFound).count();
            long matchedCount = myItems.stream()
                    .filter(i -> i.isLost() && Item.STATUS_MATCHED.equals(i.getStatus()))
                    .count();

            req.setAttribute("myItems", myItems);
            req.setAttribute("myClaims", myClaims);
            req.setAttribute("lostCount", lostCount);
            req.setAttribute("foundCount", foundCount);
            req.setAttribute("matchedCount", matchedCount);
            req.setAttribute("claimsCount", myClaims.size());
            req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Unable to load dashboard.", e);
        }
    }
}

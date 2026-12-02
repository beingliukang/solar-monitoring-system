package com.solar.servlet;

import com.solar.enums.RecommendationPriority;
import com.solar.enums.RecommendationStatus;
import com.solar.model.Recommendation;
import com.solar.model.TariffPeriod;
import com.solar.model.User;
import com.solar.service.RecommendationService;
import com.solar.service.TariffService;
import com.solar.util.Constants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

/**
 * Controller for the Smart Energy Planner recommendations interface.
 */
@WebServlet(name = "RecommendationServlet", urlPatterns = "/homeowner/recommendations")
public class RecommendationServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(RecommendationServlet.class);

    private RecommendationService recommendationService;
    private TariffService tariffService;

    @Override
    public void init() {
        this.recommendationService = new RecommendationService();
        this.tariffService = new TariffService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        User currentUser = (User) session.getAttribute(Constants.SESSION_USER);

        Long userId = currentUser.getId();

        // 1. Trigger rule engine to ensure up-to-date recommendations
        recommendationService.evaluateRecommendations(userId);

        // 2. Filter parameter
        String statusFilter = req.getParameter("status");
        List<Recommendation> recommendations;

        if (statusFilter != null && !statusFilter.isEmpty() && !statusFilter.equalsIgnoreCase("ALL")) {
            RecommendationStatus status = RecommendationStatus.fromString(statusFilter);
            recommendations = recommendationService.getRecommendationsByStatus(userId, status);
            req.setAttribute("selectedStatus", status.name());
        } else {
            recommendations = recommendationService.getAllRecommendations(userId, 50);
            req.setAttribute("selectedStatus", "ALL");
        }

        // 3. Current Tariff and Upcoming Schedule
        TariffPeriod activeTariff = tariffService.getCurrentActiveTariff();
        List<TariffPeriod> allActiveTariffs = tariffService.getActiveTariffs();

        // Calculate potential daily savings sum from active recommendations
        double potentialSavings = 0.0;
        int activeCount = 0;
        for (Recommendation r : recommendations) {
            if (r.getStatus() != RecommendationStatus.DISMISSED) {
                potentialSavings += (r.getEstimatedSavings() != null ? r.getEstimatedSavings() : 0.0);
                activeCount++;
            }
        }

        req.setAttribute("recommendations", recommendations);
        req.setAttribute("activeTariff", activeTariff);
        req.setAttribute("allActiveTariffs", allActiveTariffs);
        req.setAttribute("potentialSavings", Math.round(potentialSavings * 100.0) / 100.0);
        req.setAttribute("activeCount", activeCount);
        req.setAttribute("activeNav", "recommendations");

        req.getRequestDispatcher("/WEB-INF/views/homeowner/recommendations.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
        Long userId = currentUser.getId();

        String action = req.getParameter("action");
        String idStr = req.getParameter("id");

        try {
            Long recId = Long.parseLong(idStr);
            if ("dismiss".equalsIgnoreCase(action)) {
                recommendationService.dismissRecommendation(recId, userId);
                session.setAttribute(Constants.FLASH_SUCCESS, "Recommendation dismissed.");
            } else if ("view".equalsIgnoreCase(action)) {
                recommendationService.markViewed(recId, userId);
            }
        } catch (Exception e) {
            logger.warn("Invalid recommendation action request: action={}, id={}", action, idStr);
            session.setAttribute(Constants.FLASH_ERROR, "Unable to update recommendation status.");
        }

        String referer = req.getHeader("Referer");
        if (referer != null && !referer.isEmpty()) {
            resp.sendRedirect(referer);
        } else {
            resp.sendRedirect(req.getContextPath() + Constants.URL_RECOMMENDATIONS);
        }
    }
}

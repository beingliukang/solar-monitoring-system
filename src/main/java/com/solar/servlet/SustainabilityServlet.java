package com.solar.servlet;

import com.solar.model.EnergySummary;
import com.solar.model.User;
import com.solar.service.SustainabilityService;
import com.solar.util.Constants;
import com.solar.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Controller for the Cost, Savings, and Sustainability Dashboard.
 */
@WebServlet(name = "SustainabilityServlet", urlPatterns = "/homeowner/sustainability")
public class SustainabilityServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(SustainabilityServlet.class);

    private SustainabilityService sustainabilityService;

    @Override
    public void init() {
        this.sustainabilityService = new SustainabilityService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
        Long ownerId = currentUser.getId();

        String rangeParam = req.getParameter("range");
        String fromParam = req.getParameter("from");
        String toParam = req.getParameter("to");

        LocalDate startDate;
        LocalDate endDate = LocalDate.now();
        String activeRange = "7";

        if ("30".equals(rangeParam)) {
            startDate = endDate.minusDays(29);
            activeRange = "30";
        } else if ("custom".equals(rangeParam) && fromParam != null && toParam != null) {
            try {
                startDate = LocalDate.parse(fromParam.trim());
                endDate = LocalDate.parse(toParam.trim());
                activeRange = "custom";
            } catch (Exception e) {
                startDate = endDate.minusDays(6);
                activeRange = "7";
            }
        } else {
            // Default 7 days
            startDate = endDate.minusDays(6);
            activeRange = "7";
        }

        // Retrieve daily summaries for the selected range
        List<EnergySummary> summaries = sustainabilityService.getSummariesByRange(ownerId, startDate, endDate);

        // Calculate cumulative totals and environmental equivalencies
        Map<String, Object> totals = sustainabilityService.getSustainabilityTotals(ownerId, startDate, endDate);

        // Chart.js JSON dataset
        Map<String, Object> chartDatasets = sustainabilityService.prepareChartDatasets(summaries);

        req.setAttribute("summaries", summaries);
        req.setAttribute("totals", totals);
        req.setAttribute("chartDataJson", JsonUtil.toJson(chartDatasets));
        req.setAttribute("activeRange", activeRange);
        req.setAttribute("startDate", startDate.toString());
        req.setAttribute("endDate", endDate.toString());
        req.setAttribute("activeNav", "sustainability");

        req.getRequestDispatcher("/WEB-INF/views/homeowner/sustainability.jsp").forward(req, resp);
    }
}

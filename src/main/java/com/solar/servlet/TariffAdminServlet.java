package com.solar.servlet;

import com.solar.enums.TariffCategory;
import com.solar.exception.ValidationException;
import com.solar.model.TariffPeriod;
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
import java.time.LocalTime;
import java.util.List;

/**
 * Controller for Administrative Electricity Tariff Periods Management.
 */
@WebServlet(name = "TariffAdminServlet", urlPatterns = "/admin/tariffs")
public class TariffAdminServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(TariffAdminServlet.class);

    private TariffService tariffService;

    @Override
    public void init() {
        this.tariffService = new TariffService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<TariffPeriod> tariffs = tariffService.getAllTariffs();
        TariffPeriod activeTariff = tariffService.getCurrentActiveTariff();

        req.setAttribute("tariffs", tariffs);
        req.setAttribute("activeTariff", activeTariff);
        req.setAttribute("activeNav", "tariffs");

        req.getRequestDispatcher("/WEB-INF/views/admin/tariffs.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        String action = req.getParameter("action");

        try {
            if ("create".equalsIgnoreCase(action)) {
                handleCreate(req, session);
            } else if ("update".equalsIgnoreCase(action)) {
                handleUpdate(req, session);
            } else if ("toggle".equalsIgnoreCase(action)) {
                handleToggle(req, session);
            } else if ("delete".equalsIgnoreCase(action)) {
                handleDelete(req, session);
            } else {
                session.setAttribute(Constants.FLASH_ERROR, "Unknown tariff action requested.");
            }
        } catch (ValidationException ve) {
            session.setAttribute(Constants.FLASH_ERROR, ve.getMessage());
        } catch (Exception ex) {
            logger.error("Error processing tariff request: action={}", action, ex);
            session.setAttribute(Constants.FLASH_ERROR, "An unexpected error occurred while processing tariff.");
        }

        resp.sendRedirect(req.getContextPath() + Constants.URL_ADMIN_TARIFFS);
    }

    private void handleCreate(HttpServletRequest req, HttpSession session) {
        String name = req.getParameter("name");
        String startStr = req.getParameter("startTime");
        String endStr = req.getParameter("endTime");
        String rateStr = req.getParameter("ratePerKwh");
        String catStr = req.getParameter("category");
        boolean active = "true".equalsIgnoreCase(req.getParameter("active")) || req.getParameter("active") == null;

        LocalTime start = LocalTime.parse(startStr.trim());
        LocalTime end = LocalTime.parse(endStr.trim());
        Double rate = Double.parseDouble(rateStr.trim());
        TariffCategory category = TariffCategory.fromString(catStr);

        tariffService.createTariff(name, start, end, rate, category, active);
        session.setAttribute(Constants.FLASH_SUCCESS, "Tariff period '" + name + "' created successfully.");
    }

    private void handleUpdate(HttpServletRequest req, HttpSession session) {
        Long id = Long.parseLong(req.getParameter("id"));
        String name = req.getParameter("name");
        String startStr = req.getParameter("startTime");
        String endStr = req.getParameter("endTime");
        String rateStr = req.getParameter("ratePerKwh");
        String catStr = req.getParameter("category");
        boolean active = "true".equalsIgnoreCase(req.getParameter("active"));

        LocalTime start = LocalTime.parse(startStr.trim());
        LocalTime end = LocalTime.parse(endStr.trim());
        Double rate = Double.parseDouble(rateStr.trim());
        TariffCategory category = TariffCategory.fromString(catStr);

        tariffService.updateTariff(id, name, start, end, rate, category, active);
        session.setAttribute(Constants.FLASH_SUCCESS, "Tariff period updated successfully.");
    }

    private void handleToggle(HttpServletRequest req, HttpSession session) {
        Long id = Long.parseLong(req.getParameter("id"));
        boolean active = Boolean.parseBoolean(req.getParameter("active"));
        tariffService.toggleActive(id, active);
        session.setAttribute(Constants.FLASH_SUCCESS, "Tariff period status toggled to " + (active ? "Active" : "Inactive") + ".");
    }

    private void handleDelete(HttpServletRequest req, HttpSession session) {
        Long id = Long.parseLong(req.getParameter("id"));
        tariffService.deleteTariff(id);
        session.setAttribute(Constants.FLASH_SUCCESS, "Tariff period removed successfully.");
    }
}

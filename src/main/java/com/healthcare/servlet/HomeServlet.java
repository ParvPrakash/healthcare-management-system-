package com.healthcare.servlet;

import com.healthcare.dao.AnalyticsDaoImpl;
import com.healthcare.dao.DoctorDaoImpl;
import com.healthcare.model.Doctor;
import com.healthcare.model.User;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebInitParam;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller for the public home/landing page.
 * Demonstrates ServletConfig init-params (§4.7).
 */
@WebServlet(
        name = "HomeServlet",
        urlPatterns = {"", "/home"},
        initParams = {
                @WebInitParam(name = "defaultTagline", value = "Browse specialists, see real availability, and confirm your appointment in under a minute."),
                @WebInitParam(name = "featuredBanner", value = "CareFirst Healthcare")
        }
)
public class HomeServlet extends BaseServlet {
    private String defaultTagline;
    private String featuredBanner;
    private final DoctorDaoImpl doctorDao = new DoctorDaoImpl();
    private final AnalyticsDaoImpl analyticsDao = new AnalyticsDaoImpl();

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        // Demonstrating ServletConfig init-param retrieval
        this.defaultTagline = config.getInitParameter("defaultTagline");
        this.featuredBanner = config.getInitParameter("featuredBanner");
        logger.info("HomeServlet initialized with banner: '{}'", featuredBanner);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = getAuthenticatedUser(req);
        if (user != null) {
            req.setAttribute("currentUser", user);
        }

        try {
            List<Doctor> featuredDoctors = doctorDao.searchDoctors(null, null, 4.0);
            List<String> specializations = doctorDao.findAllSpecializations();
            List<Doctor> allDoctors = doctorDao.findAll();

            Map<String, Long> deptCounts = allDoctors.stream()
                    .filter(d -> d.getSpecialization() != null)
                    .collect(Collectors.groupingBy(d -> d.getSpecialization().toLowerCase(), Collectors.counting()));

            Map<String, Object> stats = analyticsDao.getSystemOverviewStats();
            if (stats == null) stats = new HashMap<>();
            stats.put("departmentsCount", specializations.size());

            req.setAttribute("featuredDoctors", featuredDoctors);
            req.setAttribute("specializations", specializations);
            req.setAttribute("deptCounts", deptCounts);
            req.setAttribute("overviewStats", stats);
            req.setAttribute("tagline", defaultTagline);
            req.setAttribute("banner", featuredBanner);
            req.setAttribute("nextAvailableTime", "11:00 AM");
        } catch (Exception e) {
            logger.error("Error loading doctors for landing page", e);
        }

        forwardToView(req, resp, "landing");
    }
}

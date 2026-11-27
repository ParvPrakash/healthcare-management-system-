package com.healthcare.service;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.healthcare.dao.AnalyticsDao;
import com.healthcare.dao.DoctorDao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests the JSON feed that drives the Chart.js analytics dashboard.
 */
class AnalyticsServiceTest {

    @Test
    @DisplayName("Chart feed contains every dataset the dashboard draws, including revenue")
    void chartJsonHasAllDatasets() throws Exception {
        AnalyticsDao dao = mock(AnalyticsDao.class);
        Map<String, Double> revenue = new LinkedHashMap<>();
        revenue.put("2026-11-20", 150.0);
        revenue.put("2026-11-21", 75.5);
        when(dao.getRevenuePerDay(14)).thenReturn(revenue);
        when(dao.getAppointmentsPerDay(14)).thenReturn(Map.of("2026-11-20", 3));
        when(dao.getAppointmentsByStatus()).thenReturn(Map.of("CONFIRMED", 4));
        when(dao.getTopDoctors(5)).thenReturn(Map.of("Dr. Mehta", 9));

        String json = new AnalyticsService(dao, mock(DoctorDao.class)).getChartDataJson(14);
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();

        for (String key : new String[]{"appointmentsPerDay", "appointmentsByStatus", "topDoctors",
                "userTrend", "busiestHours", "revenuePerDay"}) {
            assertTrue(root.has(key), "missing dataset " + key);
        }
        assertEquals(75.5, root.getAsJsonObject("revenuePerDay").get("2026-11-21").getAsDouble());
        verify(dao).getRevenuePerDay(14);
    }
}

package controller;

import data.DataStore;
import model.Event;
import model.TicketType;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/admin/events")
public class AdminEventServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!isAdmin(request)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String action = request.getParameter("action");
        DataStore ds = DataStore.getInstance();

        if ("new".equals(action)) {
            request.getRequestDispatcher("/admin-event-form.jsp").forward(request, response);
            return;
        }

        if ("edit".equals(action)) {
            int id = parseIntParam(request.getParameter("id"), -1);
            if (id < 1) {
                response.sendRedirect(request.getContextPath() + "/admin/events");
                return;
            }
            Event event = ds.getEventById(id);
            if (event == null) {
                response.sendRedirect(request.getContextPath() + "/admin/events");
                return;
            }
            request.setAttribute("event", event);
            request.setAttribute("ticketTypes", ds.getTicketTypesByEventId(id));
            request.getRequestDispatcher("/admin-event-form.jsp").forward(request, response);
            return;
        }

        List<Event> events = ds.getAllEvents();
        request.setAttribute("events", events);
        request.getRequestDispatcher("/admin-dashboard.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!isAdmin(request)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String action = request.getParameter("action");
        DataStore ds = DataStore.getInstance();

        if ("delete".equals(action)) {
            int id = parseIntParam(request.getParameter("id"), -1);
            if (id > 0) {
                ds.deleteEvent(id);
            }
            response.sendRedirect(request.getContextPath() + "/admin/events?deleted=1");
            return;
        }

        // ── Field umum event ──────────────────────────────────────────
        String title       = sanitize(request.getParameter("title"));
        String description = sanitize(request.getParameter("description"));
        String date        = sanitize(request.getParameter("date"));
        String time        = sanitize(request.getParameter("time"));
        String location    = sanitize(request.getParameter("location"));
        String imageUrl    = sanitize(request.getParameter("imageUrl"));
        String category    = sanitize(request.getParameter("category"));

        // Validasi field wajib
        if (title.isEmpty() || date.isEmpty() || time.isEmpty() || location.isEmpty()) {
            request.setAttribute("error", "Field title, tanggal, waktu, dan lokasi wajib diisi.");
            String idParam = request.getParameter("id");
            if (idParam != null && !idParam.isEmpty()) {
                int id = parseIntParam(idParam, -1);
                if (id > 0) {
                    request.setAttribute("event", ds.getEventById(id));
                    request.setAttribute("ticketTypes", ds.getTicketTypesByEventId(id));
                }
            }
            request.getRequestDispatcher("/admin-event-form.jsp").forward(request, response);
            return;
        }

        int capacity = parseIntParam(request.getParameter("capacity"), 0);
        if (capacity < 0) capacity = 0;

        HttpSession session = request.getSession(false);
        int adminId = (int) session.getAttribute("userId");

        // ── CREATE ────────────────────────────────────────────────────
        if ("create".equals(action)) {
            int newId = ds.createEvent(title, description, date, time,
                                       location, capacity, category, imageUrl, adminId);
            if (newId > 0) {
                addTicketTypesFromRequest(request, newId, ds);
            }
            response.sendRedirect(request.getContextPath() + "/admin/events?created=1");
            return;
        }

        // ── UPDATE ────────────────────────────────────────────────────
        if ("update".equals(action)) {
            int id = parseIntParam(request.getParameter("id"), -1);
            if (id < 1) {
                response.sendRedirect(request.getContextPath() + "/admin/events");
                return;
            }

            // 1. Update field event
            ds.updateEvent(id, title, description, date, time,
                           location, capacity, category, imageUrl);

            // 2. Update ticket types yang sudah ada
            updateExistingTicketTypes(request, ds);

            // 3. Hapus ticket types lama yang tidak punya booking, lalu insert baru
            ds.deleteUnbookedTicketTypes(id);
            addTicketTypesFromRequest(request, id, ds);

            response.sendRedirect(request.getContextPath() + "/admin/events?updated=1");
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────
    private boolean isAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && "admin".equals(session.getAttribute("userRole"));
    }

    private String sanitize(String input) {
        if (input == null) return "";
        return input.trim()
                    .replace("&",  "&amp;")
                    .replace("<",  "&lt;")
                    .replace(">",  "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'",  "&#x27;");
    }

    private int parseIntParam(String value, int defaultValue) {
        if (value == null || value.trim().isEmpty()) return defaultValue;
        try { return Integer.parseInt(value.trim()); }
        catch (NumberFormatException e) { return defaultValue; }
    }

    private void addTicketTypesFromRequest(HttpServletRequest request, int eventId, DataStore ds) {
        String[] ids    = request.getParameterValues("ticketTypeId");
        String[] names  = request.getParameterValues("ticketTypeName");
        String[] prices = request.getParameterValues("ticketTypePrice");
        String[] quotas = request.getParameterValues("ticketTypeQuota");

        if (names == null) return;

        for (int i = 0; i < names.length; i++) {
            if (names[i] == null || names[i].trim().isEmpty()) continue;

            boolean isNew = (ids == null || i >= ids.length
                             || ids[i] == null || ids[i].isEmpty() || "new".equals(ids[i]));
            if (!isNew) continue;

            try {
                double price = Double.parseDouble(prices[i]);
                int    quota = Integer.parseInt(quotas[i]);
                if (price < 0 || quota < 0) continue;
                ds.addTicketType(eventId, sanitize(names[i]), price, quota);
            } catch (NumberFormatException ignored) { }
        }
    }

    private void updateExistingTicketTypes(HttpServletRequest request, DataStore ds) {
        String[] ids    = request.getParameterValues("ticketTypeId");
        String[] names  = request.getParameterValues("ticketTypeName");
        String[] prices = request.getParameterValues("ticketTypePrice");
        String[] quotas = request.getParameterValues("ticketTypeQuota");

        if (ids == null || names == null) return;

        for (int i = 0; i < ids.length; i++) {
            if (ids[i] == null || ids[i].isEmpty() || "new".equals(ids[i])) continue;
            try {
                int    ttId  = Integer.parseInt(ids[i]);
                double price = Double.parseDouble(prices[i]);
                int    quota = Integer.parseInt(quotas[i]);
                if (price < 0 || quota < 0) continue;
                ds.updateTicketType(ttId, sanitize(names[i]), price, quota);
            } catch (NumberFormatException ignored) {}
        }
    }
}
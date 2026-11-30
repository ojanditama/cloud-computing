package controller;

import data.DataStore;
import model.Event;
import model.TicketType;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/**
 * Servlet untuk menampilkan detail event dan tiket yang tersedia.
 * URL: /event-detail?id=X
 */
@WebServlet("/event-detail")
public class EventDetailServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Cek session – jika belum login, redirect ke login
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String idParam = request.getParameter("id");
        if (idParam == null || idParam.trim().isEmpty()) {
            response.sendRedirect("events");
            return;
        }

        try {
            int eventId = Integer.parseInt(idParam.trim());
            DataStore ds = DataStore.getInstance();
            Event event = ds.getEventById(eventId);

            if (event == null) {
                response.sendRedirect("events");
                return;
            }

            List<TicketType> ticketTypes = ds.getTicketTypesByEventId(eventId);

            request.setAttribute("event", event);
            request.setAttribute("ticketTypes", ticketTypes);
            request.getRequestDispatcher("event-detail.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            response.sendRedirect("events");
        }
    }
}

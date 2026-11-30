package controller;

import data.DataStore;
import model.Event;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/**
 * Servlet yang mengambil daftar event dari DataStore in-memory lalu forward ke dashboard.jsp.
 * Mendukung pencarian (keyword) dan filter kategori.
 * URL: /events
 */
@WebServlet("/events")
public class EventListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String keyword  = request.getParameter("keyword");
        String category = request.getParameter("category");

        DataStore ds = DataStore.getInstance();
        List<String> categories = ds.getCategories();
        List<Event> events = ds.searchEvents(keyword, category);

        request.setAttribute("events",     events);
        request.setAttribute("categories", categories);
        request.setAttribute("keyword",    keyword  != null ? keyword  : "");
        request.setAttribute("category",   category != null ? category : "");

        request.getRequestDispatcher("dashboard.jsp").forward(request, response);
    }
}

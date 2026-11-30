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
 * Menangani dua hal:
 *   GET  /booking?eventId=1  → tampilkan form booking
 *   POST /booking            → proses booking & payment secara in-memory, redirect ke /booking-success
 */
@WebServlet("/booking")
public class BookingServlet extends HttpServlet {

    // ── GET: tampilkan form booking ───────────────────────────────────
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String idParam = request.getParameter("eventId");
        if (idParam == null) {
            response.sendRedirect("events");
            return;
        }

        try {
            int eventId = Integer.parseInt(idParam);
            DataStore ds = DataStore.getInstance();
            Event event = ds.getEventById(eventId);
            List<TicketType> ticketTypes = ds.getTicketTypesByEventId(eventId);

            if (event == null) {
                response.sendRedirect("events");
                return;
            }

            request.setAttribute("event",       event);
            request.setAttribute("ticketTypes", ticketTypes);
            request.getRequestDispatcher("booking.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            response.sendRedirect("events");
        }
    }

    // ── POST: simpan booking ke DataStore in-memory ────────────────────
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int userId = (int) session.getAttribute("userId");
        DataStore ds = DataStore.getInstance();

        try {
            int    eventId       = Integer.parseInt(request.getParameter("eventId"));
            int    ticketTypeId  = Integer.parseInt(request.getParameter("ticketTypeId"));
            int    quantity      = Integer.parseInt(request.getParameter("quantity"));
            double totalPrice    = Double.parseDouble(request.getParameter("totalPrice"));
            String paymentMethod = request.getParameter("paymentMethod");

            // Validasi kuota tiket
            TicketType chosen = ds.getTicketTypeById(ticketTypeId);
            if (chosen == null || chosen.getAvailable() < quantity) {
                request.setAttribute("error", "Maaf, tiket tidak tersedia atau kuota tidak cukup.");
                request.setAttribute("event",       ds.getEventById(eventId));
                request.setAttribute("ticketTypes", ds.getTicketTypesByEventId(eventId));
                request.getRequestDispatcher("booking.jsp").forward(request, response);
                return;
            }

            // Buat booking in-memory
            int bookingId = ds.createBooking(userId, eventId, ticketTypeId, quantity, totalPrice, paymentMethod);

            if (bookingId < 0) {
                request.setAttribute("error", "Terjadi kesalahan saat memproses booking. Coba lagi.");
                request.setAttribute("event",       ds.getEventById(eventId));
                request.setAttribute("ticketTypes", ds.getTicketTypesByEventId(eventId));
                request.getRequestDispatcher("booking.jsp").forward(request, response);
                return;
            }

            // Redirect ke halaman sukses
            response.sendRedirect(request.getContextPath() + "/booking-success?bookingId=" + bookingId);

        } catch (NumberFormatException e) {
            response.sendRedirect("events");
        }
    }
}

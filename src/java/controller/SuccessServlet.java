package controller;

import data.DataStore;
import model.Booking;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/**
 * Menangani halaman konfirmasi booking berhasil.
 * URL: /booking-success?bookingId=X
 */
@WebServlet("/booking-success")
public class SuccessServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String bidParam = request.getParameter("bookingId");
        if (bidParam == null) {
            response.sendRedirect(request.getContextPath() + "/events");
            return;
        }

        try {
            int bookingId = Integer.parseInt(bidParam);
            int userId    = (int) session.getAttribute("userId");

            Booking booking = DataStore.getInstance().getBookingById(bookingId);

            // Pastikan booking ini milik user yang sedang login (keamanan)
            if (booking == null || booking.userId != userId) {
                response.sendRedirect(request.getContextPath() + "/events");
                return;
            }

            request.setAttribute("booking", booking);
            request.getRequestDispatcher("/success.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/events");
        }
    }
}

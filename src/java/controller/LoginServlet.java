package controller;

import data.DataStore;
import model.User;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email    = request.getParameter("email");
        String password = request.getParameter("password");

        if (email == null || email.trim().isEmpty()
         || password == null || password.trim().isEmpty()) {
            request.setAttribute("error", "Email dan password wajib diisi.");
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        // Autentikasi menggunakan DataStore in-memory
        User user = DataStore.getInstance().authenticate(email, password);

        if (user == null) {
            request.setAttribute("error", "Email atau password salah.");
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        // Simpan sesi login
        HttpSession session = request.getSession(true);
        session.setAttribute("userId",    user.getId());
        session.setAttribute("userName",  user.getName());
        session.setAttribute("userEmail", user.getEmail());
        session.setAttribute("userRole",  user.getRole());
        session.setMaxInactiveInterval(60 * 60);

        // Arahkan ke dashboard sesuai role
        if ("admin".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/admin/events");
        } else {
            response.sendRedirect(request.getContextPath() + "/events");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("login.jsp");
    }
}

package controller;

import data.DataStore;
import model.User;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import util.InputValidator;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String name            = request.getParameter("name");
        String email           = request.getParameter("email");
        String phone           = request.getParameter("phone");
        String password        = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        // ---- 1. Validasi sisi server (Regular Expression) ----
        String error = null;
        if (name == null || name.trim().isEmpty()
         || email == null || email.trim().isEmpty()
         || (phone != null && phone.trim().isEmpty())
         || password == null || password.isEmpty()) {
            error = "Semua field wajib diisi.";
        } else if (!InputValidator.isValidName(name)) {
            error = "Nama 3-100 karakter, hanya huruf (boleh spasi, titik, apostrof, strip).";
        } else if (!InputValidator.isValidEmail(email)) {
            error = "Format email tidak valid.";
        } else if (phone != null && !phone.trim().isEmpty() && !InputValidator.isValidPhone(phone)) {
            error = "Format nomor telepon tidak valid. Contoh: 081234567890 (10-14 digit angka).";
        } else if (!InputValidator.isValidPassword(password)) {
            error = "Password 8-64 karakter, tanpa spasi, wajib ada huruf kecil, huruf besar, dan angka.";
        } else if (!password.equals(confirmPassword)) {
            error = "Konfirmasi password tidak sama dengan password.";
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("oldName", name);
            request.setAttribute("oldEmail", email);
            request.setAttribute("oldPhone", phone);
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        name  = InputValidator.normalizeName(name);
        email = email.trim();
        phone = phone != null ? InputValidator.normalizePhone(phone) : "";

        // ---- 2. Pengecekan dan Penyimpanan ke DataStore ----
        DataStore ds = DataStore.getInstance();
        if (ds.emailExists(email)) {
            request.setAttribute("error", "Email sudah terdaftar. Silakan login.");
            request.setAttribute("oldName", name);
            request.setAttribute("oldPhone", phone);
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        User newUser = ds.registerUser(name, email, phone, password, "participant");
        if (newUser == null) {
            request.setAttribute("error", "Terjadi kesalahan saat pendaftaran. Silakan coba lagi.");
            request.setAttribute("oldName", name);
            request.setAttribute("oldEmail", email);
            request.setAttribute("oldPhone", phone);
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        // ---- 3. Sukses: Balik ke halaman login dengan pesan sukses ----
        response.sendRedirect("login.jsp?registered=1");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("register.jsp");
    }
}

<div align="center">
  <img src="assets/logo.png" alt="Eventify Logo" width="250">

# Eventify

### Event Management & Ticketing System (Cloud Computing Edition)

Platform berbasis web untuk mengelola event, pemesanan tiket, pembayaran, dan pembuatan tiket digital secara terintegrasi dan mandiri.

*Proyek Tugas Cloud Computing*  
*Fakultas Informatika, Universitas Telkom*

</div>

---

## 📖 Latar Belakang

Eventify merupakan aplikasi manajemen event dan pemesanan tiket berbasis web yang diadaptasi untuk arsitektur **Cloud Computing**. Aplikasi ini dirancang bersifat *self-contained* dan *zero-external-database* menggunakan arsitektur **In-Memory Hardcoded JSON DataStore**. Seluruh operasi CRUD Event dan alur pemesanan tiket (*booking*) berjalan secara mandiri dan *thread-safe* di memori Java (`DataStore.java`), serta siap langsung di-deploy ke server cloud atau Apache Tomcat menggunakan file `.war`.

---

## ✨ Fitur Utama

### 👤 Authentication & Role-Based Access
- Login pengguna dengan verifikasi kata sandi (MD5 hash)
- Registrasi akun participant baru langsung tersimpan di in-memory store
- Role-based access control (Admin & Participant)
- Logout sistem

### 🎫 Event Management (Admin CRUD)
- **Create**: Tambah event baru beserta jenis tiket, harga, dan kuotanya
- **Read**: Tampilkan daftar event dengan pencarian & filter kategori
- **Update**: Edit informasi event, jadwal, lokasi, kapasitas, dan harga tiket
- **Delete**: Hapus event dan seluruh tiket terkait secara otomatis

### 📅 Event Discovery & Catalog
- Eksplorasi katalog event lengkap
- Detail informasi event, kuota real-time, dan status tiket
- Filter pencarian berbasis keyword dan kategori

### 🛒 Ticket Booking Flow
- Pemesanan tiket secara real-time dengan kalkulasi sisa kuota
- Pemilihan jenis tiket (VIP, Regular, Early Bird, dll.)
- Validasi instan ketersediaan kuota
- Konfirmasi sukses pemesanan tiket

### 💳 Payment Simulation
- Simulasi metode pembayaran instan (Credit Card, E-Wallet, Bank Transfer)
- Auto-generate kode booking dan nomor referensi unik

### 🎟 Digital Ticket & QR Code
- Generate e-ticket unik otomatis
- Modal tiket digital dilengkapi preview QR Code
- Riwayat pemesanan di menu **My Tickets**

---

## 💻 Arsitektur & Teknologi

| Komponen | Teknologi | Keterangan |
| :--- | :--- | :--- |
| **Bahasa Pemrograman** | Java (JDK 11+) | Core application logic |
| **Web Presentation** | JavaServer Pages (JSP) | Frontend UI, JSTL |
| **Controller** | Java Servlet 4.0 | HTTP Request/Response handling |
| **Data Layer** | In-Memory JSON DataStore | Thread-safe Singleton (`ConcurrentHashMap`, Atomic IDs) |
| **Web Server** | Apache Tomcat 9 / 10 | Servlet container & WAR hosting |
| **Styling & Assets** | HTML5, CSS3, JavaScript | Responsive user interface |

---

## 📂 Struktur Project

```text
PROJECT1/
├── dist/
│   └── PROJECT1.war         # File WAR siap deploy ke Apache Tomcat
├── nbproject/               # Konfigurasi NetBeans IDE
├── src/
│   └── java/
│       ├── data/
│       │   └── DataStore.java     # Repository in-memory (Zero DB, JSON/Map)
│       ├── model/                 # Model entitas (User, Event, Ticket, Booking)
│       └── servlet/               # Controller servlet (Auth, Event, Booking, Admin)
├── web/
│   ├── css/                       # Stylesheet
│   ├── js/                        # Script interaktif
│   ├── WEB-INF/
│   │   └── web.xml                # Konfigurasi servlet mapping & session
│   ├── index.jsp                  # Landing page
│   └── *.jsp                      # Halaman JSP aplikasi
├── build.xml                      # Ant build script
└── README.md                      # Dokumentasi project
```

---

## 🚀 Panduan Menjalankan Aplikasi

### 1. Menggunakan File `.war` (Apache Tomcat / XAMPP)
1. Salin file `dist/PROJECT1.war` ke folder `webapps` di Apache Tomcat (misal: `C:\xampp\tomcat\webapps\`).
2. Nyalakan service **Apache Tomcat** (MySQL **TIDAK PERLU** dinyalakan).
3. Buka browser dan akses:
   ```
   http://localhost:8080/PROJECT1/
   ```

### 2. Menggunakan NetBeans IDE
1. Buka NetBeans IDE.
2. Pilih **File** > **Open Project** > pilih folder `PROJECT1`.
3. Klik kanan project > **Clean and Build**.
4. Klik tombol **Run** (F6).

---

## 👤 Akun Bawaan untuk Demo & Pengujian

| Role | Email | Password | Hak Akses |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin@eventify.com` | `admin123` | Akses penuh CRUD Event & Manajemen Tiket |
| **Participant** | `john@example.com` | `Password123` | Eksplorasi katalog, booking tiket, dan My Tickets |
| **Participant** | `jane@example.com` | `Password123` | Booking tiket dan simulasi pembayaran |
| **User Baru** | *Daftar via Register* | *Bebas* | Akun tersimpan di memori selama server aktif |

---

<div align="center">

**© 2025 Eventify - Cloud Computing Project**

</div>

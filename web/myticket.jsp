<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="model.Booking" %>
<%
    if (session == null || session.getAttribute("userId") == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
    List<Booking> tickets = (List<Booking>) request.getAttribute("tickets");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Tickets - Eventify</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css" rel="stylesheet">
    <link rel="stylesheet" href="css/myticket.css">
    <style>
        .qr-inner {
            background: white;
            width: 210px;
            height: 210px;
            margin: auto;
            display: flex;
            justify-content: center;
            align-items: center;
            border-radius: 16px;
            padding: 10px;
            box-shadow: 0 4px 15px rgba(0,0,0,0.06);
        }
        #qrCodeContainer canvas,
        #qrCodeContainer img {
            display: block;
            margin: auto;
            border-radius: 8px;
        }
    </style>
</head>
<body>

<!-- QR Modal -->
<div class="modal-overlay" id="qrModal" onclick="closeModal(event)">
    <div class="modal-card" onclick="event.stopPropagation()">
        <h3 class="fw-semibold text-dark mb-1 fs-4">Your E-Ticket</h3>
        <p class="text-muted mb-3" id="modalEventTitle">-</p>
        <div class="qr-box">
            <div class="qr-inner">
                <div id="qrCodeContainer" class="d-flex justify-content-center align-items-center"></div>
            </div>
        </div>
        <div class="mb-3">
            <p class="text-muted small mb-1">Kode Tiket (Scan di Gate Masuk)</p>
            <p class="fw-bold text-dark font-monospace fs-5 mb-0" id="modalTicketNumber">-</p>
        </div>
        <div class="d-flex gap-2">
            <button class="btn btn-outline-secondary w-50 py-2 d-flex align-items-center justify-content-center gap-2"
                    onclick="downloadQRCode()" style="border-radius:25px; font-weight:600; font-size:13px;">
                <i class="bi bi-download"></i> Simpan QR
            </button>
            <button class="btn-close-modal w-50" style="border-radius:25px; font-weight:600; font-size:13px;"
                    onclick="document.getElementById('qrModal').classList.remove('show')">
                Tutup
            </button>
        </div>
    </div>
</div>

<!-- Header -->
<header class="top-header">
    <div class="container d-flex align-items-center gap-3 py-3" style="max-width:860px;">
        <button class="btn-back" onclick="window.location.href='<%= request.getContextPath() %>/events'">
            <i class="bi bi-arrow-left fs-5"></i>
        </button>
            
        <h1 class="mb-0 fs-5 fw-semibold text-dark">My Tickets</h1>
    </div>
</header>

<main class="container py-4" style="max-width:860px;">

    <% if (tickets == null || tickets.isEmpty()) { %>
    <div class="text-center py-5">
        <i class="bi bi-ticket fs-1 text-muted"></i>
        <p class="text-muted mt-3">Kamu belum punya tiket.</p>
        <a href="<%= request.getContextPath() %>/events" class="btn btn-primary">Jelajahi Event</a>
    </div>
    <% } else {
        for (Booking t : tickets) { %>

    <div class="ticket-card">
        <div class="ticket-inner">
            <div class="ticket-image-wrap">
                <img src="<%= t.eventImageUrl != null ? t.eventImageUrl : "images/event1.jpg" %>"
                     alt="<%= t.eventTitle %>" class="ticket-image"
                     onerror="this.src='images/event1.jpg'">
            </div>
            <div class="p-4 flex-grow-1">
                <div class="d-flex align-items-start justify-content-between mb-3 flex-wrap gap-2">
                    <div>
                        <h3 class="fs-5 fw-semibold text-dark mb-2"><%= t.eventTitle %></h3>
                        <span class="badge-type"><%= t.typeName %></span>
                    </div>
                    <span class="badge-status"><%= t.ticketStatus %></span>
                </div>

                <div class="mb-3">
                    <div class="d-flex align-items-center gap-2 text-muted mb-1">
                        <i class="bi bi-calendar3 detail-icon"></i>
                        <span class="small"><%= t.eventDate %> &bull; <%= t.eventTime %> WIB</span>
                    </div>
                    <div class="d-flex align-items-center gap-2 text-muted mb-1">
                        <i class="bi bi-geo-alt detail-icon"></i>
                        <span class="small"><%= t.eventLocation %></span>
                    </div>
                    <div class="d-flex align-items-center gap-2 text-muted">
                        <i class="bi bi-ticket detail-icon"></i>
                        <span class="small font-monospace"><%= t.ticketCode %></span>
                    </div>
                </div>

                <div class="d-flex gap-2 flex-wrap">
                    <button class="btn-outline-action"
                            onclick="showQR('<%= t.eventTitle %>', '<%= t.ticketCode %>')">
                        <i class="bi bi-qr-code"></i> Show QR
                    </button>
                </div>
            </div>
        </div>
    </div>

    <%  }
    } %>

</main>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
<script src="https://cdnjs.cloudflare.com/ajax/libs/qrcodejs/1.0.0/qrcode.min.js"></script>
<script>
var currentTicketCode = "";

function showQR(eventTitle, ticketNumber) {
    currentTicketCode = ticketNumber || "EVENTIFY-TICKET";
    document.getElementById('modalEventTitle').textContent = eventTitle;
    document.getElementById('modalTicketNumber').textContent = ticketNumber;

    var container = document.getElementById('qrCodeContainer');
    container.innerHTML = "";

    // Generate real, dynamic scannable QR Code
    if (typeof QRCode !== "undefined") {
        new QRCode(container, {
            text: ticketNumber,
            width: 170,
            height: 170,
            colorDark: "#1e293b",
            colorLight: "#ffffff",
            correctLevel: QRCode.CorrectLevel.H
        });
    } else {
        // Fallback generator menggunakan api jika CDN belum termuat
        var img = document.createElement("img");
        img.src = "https://api.qrserver.com/v1/create-qr-code/?size=170x170&data=" + encodeURIComponent(ticketNumber);
        img.alt = "QR Code " + ticketNumber;
        img.style.width = "170px";
        img.style.height = "170px";
        img.style.borderRadius = "8px";
        container.appendChild(img);
    }

    document.getElementById('qrModal').classList.add('show');
}

function downloadQRCode() {
    var container = document.getElementById('qrCodeContainer');
    var canvas = container.querySelector('canvas');
    var img = container.querySelector('img');

    var dataUrl = "";
    if (canvas) {
        dataUrl = canvas.toDataURL("image/png");
    } else if (img && img.src) {
        dataUrl = img.src;
    }

    if (dataUrl) {
        var a = document.createElement('a');
        a.href = dataUrl;
        a.download = 'Tiket-' + (currentTicketCode || 'QR') + '.png';
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
    }
}

function closeModal(e) {
    if (e.target === document.getElementById('qrModal')) {
        document.getElementById('qrModal').classList.remove('show');
    }
}
</script>
</body>
</html>

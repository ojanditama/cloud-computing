package model;

public class Ticket {

    private int ticketId;
    private int bookingId;
    private String ticketCode;
    private String status = "active";
    private String eventName;

    public Ticket() {
    }

    public Ticket(int ticketId, int bookingId, String ticketCode, String status, String eventName) {
        this.ticketId = ticketId;
        this.bookingId = bookingId;
        this.ticketCode = ticketCode;
        this.status = status;
        this.eventName = eventName;
    }

    public Ticket(int ticketId, String ticketCode, String eventName) {
        this.ticketId = ticketId;
        this.ticketCode = ticketCode;
        this.eventName = eventName;
        this.status = "active";
    }

    public int getTicketId() {
        return ticketId;
    }

    public void setTicketId(int ticketId) {
        this.ticketId = ticketId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public void setTicketCode(String ticketCode) {
        this.ticketCode = ticketCode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }
}
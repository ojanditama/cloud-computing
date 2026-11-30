package data;

import model.Admin;
import model.Booking;
import model.Event;
import model.Participant;
import model.Ticket;
import model.TicketType;
import model.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Thread-safe In-Memory DataStore untuk aplikasi Eventify.
 * Menggantikan seluruh peran database MySQL dengan struktur Map (Dictionary), List,
 * dan representasi data berbasis JSON.
 */
public class DataStore {

    private static final DataStore INSTANCE = new DataStore();

    public static DataStore getInstance() {
        return INSTANCE;
    }

    // ── In-Memory Maps (Dictionary Storage) ───────────────────────────
    private final Map<Integer, User> users = new ConcurrentHashMap<>();
    private final Map<Integer, Event> events = new ConcurrentHashMap<>();
    private final Map<Integer, TicketType> ticketTypes = new ConcurrentHashMap<>();
    private final Map<Integer, Booking> bookings = new ConcurrentHashMap<>();
    private final Map<Integer, Ticket> tickets = new ConcurrentHashMap<>();

    // ── ID Generators (Auto-Increment Emulators) ───────────────────────
    private final AtomicInteger userIdGen = new AtomicInteger(1);
    private final AtomicInteger eventIdGen = new AtomicInteger(1);
    private final AtomicInteger ticketTypeIdGen = new AtomicInteger(1);
    private final AtomicInteger bookingIdGen = new AtomicInteger(1);
    private final AtomicInteger ticketIdGen = new AtomicInteger(1);

    private DataStore() {
        initSeedData();
    }

    // ── Helper MD5 Hash ───────────────────────────────────────────────
    public static String md5(String input) {
        if (input == null) return "";
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return input;
        }
    }

    // ── Seed Data Initialization (Hardcoded Data) ─────────────────────
    private void initSeedData() {
        // 1. Users
        // Admin default: admin@eventify.com / admin123
        int aId = userIdGen.getAndIncrement();
        Admin admin = new Admin(aId, "System Admin", "admin@eventify.com", md5("admin123"));
        admin.setPhone("081234567890");
        users.put(aId, admin);

        // Participants
        int p1Id = userIdGen.getAndIncrement();
        Participant p1 = new Participant(p1Id, "John Doe", "john@example.com", "081234567891", md5("Password123"));
        users.put(p1Id, p1);

        int p2Id = userIdGen.getAndIncrement();
        Participant p2 = new Participant(p2Id, "Jane Smith", "jane@example.com", "081234567892", md5("Password123"));
        users.put(p2Id, p2);

        // 2. Events & Ticket Types
        // Event 1: Java Jazz Festival 2026
        int e1Id = eventIdGen.getAndIncrement();
        Event e1 = new Event(e1Id, "Java Jazz Festival 2026", "JIExpo Kemayoran, Jakarta", "2026-06-20", 250000.0);
        e1.setDescription("Festival musik jazz tahunan terbesar di Indonesia yang menampilkan deretan musisi jazz legendaris internasional dan lokal.");
        e1.setTime("16:00");
        e1.setCapacity(5000);
        e1.setCategory("Music");
        e1.setImageUrl("images/event1.jpg");
        events.put(e1Id, e1);

        addTicketTypeInternal(e1Id, "Early Bird", 250000.0, 200);
        int e1TtReg = addTicketTypeInternal(e1Id, "Regular", 450000.0, 500);
        addTicketTypeInternal(e1Id, "VIP Pass", 900000.0, 100);

        // Event 2: Cloud & AI Summit Jakarta
        int e2Id = eventIdGen.getAndIncrement();
        Event e2 = new Event(e2Id, "Cloud & AI Summit Jakarta", "Ritz-Carlton Pacific Place, Jakarta", "2026-07-15", 150000.0);
        e2.setDescription("Konferensi teknologi komputasi awan dan kecerdasan buatan terdepan dengan topik Cloud Architecture, DevOps, and Generative AI.");
        e2.setTime("09:00");
        e2.setCapacity(1200);
        e2.setCategory("Technology");
        e2.setImageUrl("images/event1.jpg");
        events.put(e2Id, e2);

        addTicketTypeInternal(e2Id, "General Pass", 150000.0, 300);
        addTicketTypeInternal(e2Id, "VIP Networking Pass", 500000.0, 50);

        // Event 3: Nusantara Culinary Carnival
        int e3Id = eventIdGen.getAndIncrement();
        Event e3 = new Event(e3Id, "Nusantara Culinary Carnival", "Parkir Timur Senayan, Jakarta", "2026-08-10", 50000.0);
        e3.setDescription("Pesta kuliner nusantara yang menyajikan lebih dari 100 hidangan autentik khas berbagai daerah di Indonesia beserta live cooking show.");
        e3.setTime("10:00");
        e3.setCapacity(3000);
        e3.setCategory("Food");
        e3.setImageUrl("images/event1.jpg");
        events.put(e3Id, e3);

        addTicketTypeInternal(e3Id, "Entrance Pass", 50000.0, 1000);
        addTicketTypeInternal(e3Id, "All-You-Can-Eat Pass", 175000.0, 250);

        // Event 4: Bandung Half Marathon 2026
        int e4Id = eventIdGen.getAndIncrement();
        Event e4 = new Event(e4Id, "Bandung Half Marathon 2026", "Gedung Sate, Bandung", "2026-09-05", 200000.0);
        e4.setDescription("Lomba lari tahunan melintasi rute bersejarah dan pemandangan kota Bandung yang sejuk dengan kategori 10K dan 21K.");
        e4.setTime("05:30");
        e4.setCapacity(2500);
        e4.setCategory("Sport");
        e4.setImageUrl("images/event1.jpg");
        events.put(e4Id, e4);

        addTicketTypeInternal(e4Id, "10K Run", 200000.0, 600);
        addTicketTypeInternal(e4Id, "Half Marathon 21K", 350000.0, 400);

        // Event 5: Digital Art & Creative Expo
        int e5Id = eventIdGen.getAndIncrement();
        Event e5 = new Event(e5Id, "Digital Art & Creative Expo", "Museum MACAN, Jakarta", "2026-10-12", 40000.0);
        e5.setDescription("Pameran seni instalasi visual modern, karya seniman kontemporer digital, multimedia interaktif, dan galeri NFT terkurasi.");
        e5.setTime("11:00");
        e5.setCapacity(800);
        e5.setCategory("Art");
        e5.setImageUrl("images/event1.jpg");
        events.put(e5Id, e5);

        addTicketTypeInternal(e5Id, "Student Pass", 40000.0, 200);
        addTicketTypeInternal(e5Id, "Regular Ticket", 80000.0, 400);

        // 3. Initial Demo Booking for John Doe (p1Id) on Event 1 Regular
        createBookingInternal(p1Id, e1Id, e1TtReg, 2, 900000.0, "e_wallet", "2026-05-15 14:30:00");
    }

    private int addTicketTypeInternal(int eventId, String name, double price, int quota) {
        int id = ticketTypeIdGen.getAndIncrement();
        TicketType tt = new TicketType();
        tt.setId(id);
        tt.setEventId(eventId);
        tt.setTypeName(name);
        tt.setPrice(price);
        tt.setQuota(quota);
        tt.setSold(0);
        tt.setAvailable(quota);
        ticketTypes.put(id, tt);
        return id;
    }

    private int createBookingInternal(int userId, int eventId, int ticketTypeId,
                                     int quantity, double totalPrice, String paymentMethod, String bookedAt) {
        int bId = bookingIdGen.getAndIncrement();
        Booking b = new Booking(bId, userId, eventId, ticketTypeId, quantity, totalPrice, paymentMethod, "paid");
        b.bookedAt = bookedAt;

        Event ev = events.get(eventId);
        TicketType tt = ticketTypes.get(ticketTypeId);
        String eventTitle = ev != null ? ev.getTitle() : "Event";

        String firstTicketCode = null;
        for (int i = 0; i < quantity; i++) {
            int tId = ticketIdGen.getAndIncrement();
            String code = generateTicketCode();
            if (firstTicketCode == null) firstTicketCode = code;
            Ticket t = new Ticket(tId, bId, code, "active", eventTitle);
            tickets.put(tId, t);
        }

        if (ev != null) {
            b.eventTitle = ev.title;
            b.eventDate = ev.date;
            b.eventTime = ev.time;
            b.eventLocation = ev.location;
            b.eventImageUrl = ev.imageUrl;
        }
        if (tt != null) {
            b.typeName = tt.typeName;
        }
        b.ticketCode = firstTicketCode != null ? firstTicketCode : generateTicketCode();
        b.ticketStatus = "active";

        bookings.put(bId, b);
        return bId;
    }

    // ── Authentication & User Operations ──────────────────────────────
    public User authenticate(String email, String password) {
        if (email == null || password == null) return null;
        String trimmedEmail = email.trim().toLowerCase();
        String hash = md5(password.trim());

        for (User u : users.values()) {
            if (u.getEmail() != null && u.getEmail().trim().equalsIgnoreCase(trimmedEmail)) {
                String storedPw = u.getPassword();
                if (storedPw != null && (storedPw.equalsIgnoreCase(hash) || storedPw.equals(password.trim()))) {
                    return u;
                }
            }
        }
        return null;
    }

    public boolean emailExists(String email) {
        if (email == null) return false;
        String trimmed = email.trim().toLowerCase();
        return users.values().stream()
                .anyMatch(u -> u.getEmail() != null && u.getEmail().trim().equalsIgnoreCase(trimmed));
    }

    public User registerUser(String name, String email, String phone, String password, String role) {
        if (emailExists(email)) {
            return null;
        }
        int id = userIdGen.getAndIncrement();
        String hashedPassword = md5(password);
        User newUser;
        if ("admin".equalsIgnoreCase(role)) {
            newUser = new Admin(id, name, email, hashedPassword);
        } else {
            newUser = new Participant(id, name, email, phone, hashedPassword);
        }
        newUser.setPhone(phone);
        users.put(id, newUser);
        return newUser;
    }

    public User getUserById(int id) {
        return users.get(id);
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    // ── Event CRUD Operations ─────────────────────────────────────────
    public List<Event> getAllEvents() {
        return events.values().stream()
                .map(this::cloneAndEnrichEvent)
                .sorted(Comparator.comparing(e -> e.date != null ? e.date : ""))
                .collect(Collectors.toList());
    }

    public List<Event> searchEvents(String keyword, String category) {
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasCategory = category != null && !category.trim().isEmpty();
        String kw = hasKeyword ? keyword.trim().toLowerCase() : "";
        String cat = hasCategory ? category.trim().toLowerCase() : "";

        return events.values().stream()
                .filter(e -> {
                    if (hasKeyword) {
                        boolean titleMatches = e.title != null && e.title.toLowerCase().contains(kw);
                        boolean descMatches = e.description != null && e.description.toLowerCase().contains(kw);
                        if (!titleMatches && !descMatches) return false;
                    }
                    if (hasCategory) {
                        if (e.category == null || !e.category.toLowerCase().equals(cat)) {
                            return false;
                        }
                    }
                    return true;
                })
                .map(this::cloneAndEnrichEvent)
                .sorted(Comparator.comparing(e -> e.date != null ? e.date : ""))
                .collect(Collectors.toList());
    }

    public List<String> getCategories() {
        return events.values().stream()
                .map(e -> e.category)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public Event getEventById(int id) {
        Event ev = events.get(id);
        if (ev == null) return null;
        return cloneAndEnrichEvent(ev);
    }

    private Event cloneAndEnrichEvent(Event src) {
        Event copy = new Event();
        copy.id = src.id;
        copy.title = src.title;
        copy.setDescription(src.description);
        copy.date = src.date;
        copy.setTime(src.time);
        copy.location = src.location;
        copy.setCapacity(src.capacity);
        copy.setCategory(src.category);
        copy.setImageUrl(src.imageUrl);

        // Compute lowest ticket price
        List<TicketType> types = getTicketTypesByEventId(src.id);
        if (!types.isEmpty()) {
            double min = types.stream().mapToDouble(TicketType::getPrice).min().orElse(0.0);
            copy.setMinPrice(min);
        } else {
            copy.setMinPrice(src.minPrice);
        }
        return copy;
    }

    public int createEvent(String title, String description, String date, String time,
                           String location, int capacity, String category, String imageUrl, int createdBy) {
        int newId = eventIdGen.getAndIncrement();
        Event ev = new Event(newId, title, location, date, 0.0);
        ev.setDescription(description);
        ev.setTime(time);
        ev.setCapacity(capacity);
        ev.setCategory(category);
        ev.setImageUrl(imageUrl);
        events.put(newId, ev);
        return newId;
    }

    public boolean updateEvent(int id, String title, String description, String date, String time,
                               String location, int capacity, String category, String imageUrl) {
        Event ev = events.get(id);
        if (ev == null) return false;
        ev.title = title;
        ev.setDescription(description);
        ev.date = date;
        ev.setTime(time);
        ev.location = location;
        ev.setCapacity(capacity);
        ev.setCategory(category);
        ev.setImageUrl(imageUrl);
        return true;
    }

    public boolean deleteEvent(int id) {
        Event removed = events.remove(id);
        if (removed != null) {
            // Cascade delete ticket types
            List<Integer> ttIds = ticketTypes.values().stream()
                    .filter(t -> t.getEventId() == id)
                    .map(TicketType::getId)
                    .collect(Collectors.toList());
            for (Integer ttId : ttIds) {
                ticketTypes.remove(ttId);
            }
            // Cascade delete bookings & tickets
            List<Integer> bIds = bookings.values().stream()
                    .filter(b -> b.eventId == id)
                    .map(Booking::getBookingId)
                    .collect(Collectors.toList());
            for (Integer bId : bIds) {
                bookings.remove(bId);
                tickets.entrySet().removeIf(entry -> entry.getValue().getBookingId() == bId);
            }
            return true;
        }
        return false;
    }

    // ── TicketType Operations ─────────────────────────────────────────
    public List<TicketType> getTicketTypesByEventId(int eventId) {
        List<TicketType> list = new ArrayList<>();
        for (TicketType tt : ticketTypes.values()) {
            if (tt.getEventId() == eventId) {
                TicketType copy = new TicketType();
                copy.setId(tt.getId());
                copy.setEventId(tt.getEventId());
                copy.setTypeName(tt.getTypeName());
                copy.setPrice(tt.getPrice());
                copy.setQuota(tt.getQuota());

                // Calculate sold from bookings
                int sold = bookings.values().stream()
                        .filter(b -> b.ticketTypeId == tt.getId() && !"cancelled".equalsIgnoreCase(b.paymentStatus))
                        .mapToInt(b -> b.quantity)
                        .sum();
                copy.setSold(sold);
                copy.setAvailable(Math.max(0, tt.getQuota() - sold));
                list.add(copy);
            }
        }
        list.sort(Comparator.comparingInt(TicketType::getId));
        return list;
    }

    public TicketType getTicketTypeById(int id) {
        TicketType tt = ticketTypes.get(id);
        if (tt == null) return null;
        TicketType copy = new TicketType();
        copy.setId(tt.getId());
        copy.setEventId(tt.getEventId());
        copy.setTypeName(tt.getTypeName());
        copy.setPrice(tt.getPrice());
        copy.setQuota(tt.getQuota());

        int sold = bookings.values().stream()
                .filter(b -> b.ticketTypeId == tt.getId() && !"cancelled".equalsIgnoreCase(b.paymentStatus))
                .mapToInt(b -> b.quantity)
                .sum();
        copy.setSold(sold);
        copy.setAvailable(Math.max(0, tt.getQuota() - sold));
        return copy;
    }

    public boolean addTicketType(int eventId, String typeName, double price, int quota) {
        int id = ticketTypeIdGen.getAndIncrement();
        TicketType tt = new TicketType();
        tt.setId(id);
        tt.setEventId(eventId);
        tt.setTypeName(typeName);
        tt.setPrice(price);
        tt.setQuota(quota);
        tt.setSold(0);
        tt.setAvailable(quota);
        ticketTypes.put(id, tt);
        return true;
    }

    public boolean updateTicketType(int ticketTypeId, String typeName, double price, int quota) {
        TicketType tt = ticketTypes.get(ticketTypeId);
        if (tt == null) return false;
        tt.setTypeName(typeName);
        tt.setPrice(price);
        tt.setQuota(quota);
        return true;
    }

    public void deleteUnbookedTicketTypes(int eventId) {
        List<Integer> toRemove = new ArrayList<>();
        for (TicketType tt : ticketTypes.values()) {
            if (tt.getEventId() == eventId) {
                boolean hasBooking = bookings.values().stream()
                        .anyMatch(b -> b.ticketTypeId == tt.getId());
                if (!hasBooking) {
                    toRemove.add(tt.getId());
                }
            }
        }
        for (Integer id : toRemove) {
            ticketTypes.remove(id);
        }
    }

    // ── Booking & Ticket Operations ───────────────────────────────────
    public synchronized int createBooking(int userId, int eventId, int ticketTypeId,
                                          int quantity, double totalPrice, String paymentMethod) {
        TicketType tt = getTicketTypeById(ticketTypeId);
        if (tt == null || tt.getAvailable() < quantity) {
            return -1; // Quota not sufficient or ticket type not found
        }

        Event ev = events.get(eventId);
        if (ev == null) return -1;

        int bId = bookingIdGen.getAndIncrement();
        Booking booking = new Booking(bId, userId, eventId, ticketTypeId, quantity, totalPrice, paymentMethod, "paid");
        booking.bookedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        // Generate tickets
        String firstTicketCode = null;
        for (int i = 0; i < quantity; i++) {
            int tId = ticketIdGen.getAndIncrement();
            String code = generateTicketCode();
            if (firstTicketCode == null) firstTicketCode = code;
            Ticket ticket = new Ticket(tId, bId, code, "active", ev.title);
            tickets.put(tId, ticket);
        }

        // Populate join fields for display
        booking.eventTitle = ev.title;
        booking.eventDate = ev.date;
        booking.eventTime = ev.time;
        booking.eventLocation = ev.location;
        booking.eventImageUrl = ev.imageUrl;
        booking.typeName = tt.typeName;
        booking.ticketCode = firstTicketCode != null ? firstTicketCode : generateTicketCode();
        booking.ticketStatus = "active";

        bookings.put(bId, booking);
        return bId;
    }

    public Booking getBookingById(int bookingId) {
        Booking b = bookings.get(bookingId);
        if (b == null) return null;
        enrichBookingJoinFields(b);
        return b;
    }

    public List<Booking> getBookingsByUserId(int userId) {
        return bookings.values().stream()
                .filter(b -> b.userId == userId)
                .peek(this::enrichBookingJoinFields)
                .sorted((b1, b2) -> Integer.compare(b2.id, b1.id))
                .collect(Collectors.toList());
    }

    private void enrichBookingJoinFields(Booking b) {
        if (b.eventTitle == null || b.typeName == null || b.ticketCode == null) {
            Event ev = events.get(b.eventId);
            if (ev != null) {
                b.eventTitle = ev.title;
                b.eventDate = ev.date;
                b.eventTime = ev.time;
                b.eventLocation = ev.location;
                b.eventImageUrl = ev.imageUrl;
            }
            TicketType tt = ticketTypes.get(b.ticketTypeId);
            if (tt != null) {
                b.typeName = tt.typeName;
            }
            // Find ticket code from tickets table
            Ticket first = tickets.values().stream()
                    .filter(t -> t.getBookingId() == b.id)
                    .findFirst().orElse(null);
            if (first != null) {
                b.ticketCode = first.getTicketCode();
                b.ticketStatus = first.getStatus();
            } else if (b.ticketCode == null) {
                b.ticketCode = generateTicketCode();
                b.ticketStatus = "active";
            }
        }
    }

    public String generateTicketCode() {
        String uuid = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        return "EVT-" + uuid.substring(0, 4) + "-" + uuid.substring(4, 8);
    }

    // ── JSON Representation / Export ──────────────────────────────────
    /**
     * Menghasilkan representasi string JSON dari seluruh data in-memory saat ini.
     * Berguna untuk debugging, backup, dan ekspor data ke format JSON.
     */
    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");

        // Users JSON
        sb.append("  \"users\": [\n");
        int uIdx = 0;
        for (User u : users.values()) {
            sb.append(String.format(Locale.US,
                "    {\"id\": %d, \"name\": \"%s\", \"email\": \"%s\", \"phone\": \"%s\", \"role\": \"%s\"}%s\n",
                u.getId(), escapeJson(u.getName()), escapeJson(u.getEmail()),
                escapeJson(u.getPhone() != null ? u.getPhone() : ""),
                escapeJson(u.getRole()),
                (++uIdx < users.size() ? "," : "")));
        }
        sb.append("  ],\n");

        // Events JSON
        sb.append("  \"events\": [\n");
        int eIdx = 0;
        for (Event e : events.values()) {
            Event enriched = cloneAndEnrichEvent(e);
            sb.append(String.format(Locale.US,
                "    {\"id\": %d, \"title\": \"%s\", \"category\": \"%s\", \"date\": \"%s\", \"time\": \"%s\", \"location\": \"%s\", \"capacity\": %d, \"minPrice\": %.2f}%s\n",
                enriched.id, escapeJson(enriched.title), escapeJson(enriched.category),
                escapeJson(enriched.date), escapeJson(enriched.time), escapeJson(enriched.location),
                enriched.capacity, enriched.minPrice,
                (++eIdx < events.size() ? "," : "")));
        }
        sb.append("  ],\n");

        // Ticket Types JSON
        sb.append("  \"ticketTypes\": [\n");
        int ttIdx = 0;
        for (TicketType tt : ticketTypes.values()) {
            TicketType enriched = getTicketTypeById(tt.getId());
            sb.append(String.format(Locale.US,
                "    {\"id\": %d, \"eventId\": %d, \"typeName\": \"%s\", \"price\": %.2f, \"quota\": %d, \"sold\": %d, \"available\": %d}%s\n",
                enriched.getId(), enriched.getEventId(), escapeJson(enriched.getTypeName()),
                enriched.getPrice(), enriched.getQuota(), enriched.getSold(), enriched.getAvailable(),
                (++ttIdx < ticketTypes.size() ? "," : "")));
        }
        sb.append("  ],\n");

        // Bookings JSON
        sb.append("  \"bookings\": [\n");
        int bIdx = 0;
        for (Booking b : bookings.values()) {
            enrichBookingJoinFields(b);
            sb.append(String.format(Locale.US,
                "    {\"id\": %d, \"userId\": %d, \"eventId\": %d, \"ticketTypeId\": %d, \"quantity\": %d, \"totalPrice\": %.2f, \"paymentMethod\": \"%s\", \"ticketCode\": \"%s\"}%s\n",
                b.id, b.userId, b.eventId, b.ticketTypeId, b.quantity, b.totalPrice,
                escapeJson(b.paymentMethod), escapeJson(b.ticketCode),
                (++bIdx < bookings.size() ? "," : "")));
        }
        sb.append("  ]\n");

        sb.append("}");
        return sb.toString();
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}

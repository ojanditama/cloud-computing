/**
 * Eventify Client-Side DataStore (Vercel & Browser Compatible)
 * Mirrors DataStore.java logic & seed data with localStorage persistence.
 */
const DataStore = (() => {
    const STORAGE_KEY = 'eventify_client_datastore_v1';

    const INITIAL_SEED = {
        users: [
            { id: 1, name: 'Admin Eventify', email: 'admin@eventify.com', password: 'admin123', phone: '081234567899', role: 'admin' },
            { id: 2, name: 'John Doe', email: 'john@example.com', password: 'Password123', phone: '081234567890', role: 'participant' },
            { id: 3, name: 'Jane Smith', email: 'jane@example.com', password: 'Password123', phone: '081298765432', role: 'participant' }
        ],
        events: [
            {
                id: 1,
                title: 'Soundrenaline Fest 2026',
                category: 'Music',
                date: '2026-12-25',
                time: '19:00',
                location: 'Gelora Bung Karno, Jakarta',
                description: 'Festival musik terbesar di Indonesia menghadirkan musisi nasional dan internasional lintas genre.',
                capacity: 50000,
                imageUrl: 'images/event1.jpg',
                status: 'published'
            },
            {
                id: 2,
                title: 'Tech In Asia Conference 2026',
                category: 'Technology',
                date: '2026-11-15',
                time: '09:00',
                location: 'ICE BSD City, Tangerang',
                description: 'Konferensi teknologi dan startup terbesar se-Asia Tenggara yang mempertemukan founders, investors, dan inovator teknologi.',
                capacity: 5000,
                imageUrl: 'images/event1.jpg',
                status: 'published'
            },
            {
                id: 3,
                title: 'Java Jazz Festival 2026',
                category: 'Music',
                date: '2026-10-05',
                time: '16:00',
                location: 'JIExpo Kemayoran, Jakarta',
                description: 'Festival jazz tahunan legendaris di Indonesia dengan puluhan panggung spektakuler dan kolaborasi artis dunia.',
                capacity: 30000,
                imageUrl: 'images/event1.jpg',
                status: 'published'
            },
            {
                id: 4,
                title: 'Jakarta Culinary Feastival',
                category: 'Food & Drinks',
                date: '2026-09-20',
                time: '11:00',
                location: 'Senayan Park (SPARK), Jakarta',
                description: 'Pesta kuliner terbesar mempertemukan chef ternama, food truck, dan ratusan tenant makanan hits nusantara.',
                capacity: 15000,
                imageUrl: 'images/event1.jpg',
                status: 'published'
            },
            {
                id: 5,
                title: 'Indonesia Comic Con 2026',
                category: 'Pop Culture',
                date: '2026-11-28',
                time: '10:00',
                location: 'Jakarta Convention Center (JCC)',
                description: 'Perayaan budaya pop terbaik: komik, mainan, anime, cosplay, game, dan kehadiran bintang tamu pop-culture internasional.',
                capacity: 20000,
                imageUrl: 'images/event1.jpg',
                status: 'published'
            }
        ],
        ticketTypes: [
            { id: 1, eventId: 1, typeName: 'Early Bird', price: 150000, quota: 5000, sold: 5000 },
            { id: 2, eventId: 1, typeName: 'Presale', price: 250000, quota: 15000, sold: 4200 },
            { id: 3, eventId: 1, typeName: 'Regular', price: 350000, quota: 25000, sold: 1200 },
            { id: 4, eventId: 1, typeName: 'VIP Festival', price: 750000, quota: 5000, sold: 850 },
            { id: 5, eventId: 2, typeName: 'General Pass', price: 750000, quota: 3500, sold: 1200 },
            { id: 6, eventId: 2, typeName: 'VIP All Access', price: 2500000, quota: 1500, sold: 450 },
            { id: 7, eventId: 3, typeName: 'Daily Pass', price: 400000, quota: 20000, sold: 8500 },
            { id: 8, eventId: 3, typeName: '3-Day Pass', price: 1000000, quota: 10000, sold: 3200 },
            { id: 9, eventId: 4, typeName: 'One Day Entry', price: 50000, quota: 10000, sold: 4100 },
            { id: 10, eventId: 4, typeName: 'VIP Tasting Pass', price: 200000, quota: 5000, sold: 1800 },
            { id: 11, eventId: 5, typeName: 'Reguler Day 1', price: 125000, quota: 12000, sold: 6000 },
            { id: 12, eventId: 5, typeName: 'Super VIP', price: 600000, quota: 3000, sold: 1500 }
        ],
        bookings: [
            {
                id: 1,
                bookingCode: 'BK-DEMO-001',
                userId: 2,
                eventId: 1,
                ticketTypeId: 4,
                quantity: 1,
                totalPrice: 750000,
                status: 'confirmed',
                paymentMethod: 'Credit Card',
                createdAt: '2026-11-20 14:30:00'
            }
        ],
        tickets: [
            {
                id: 1,
                bookingId: 1,
                ticketNumber: 'EVT-VIP-9823147',
                status: 'active'
            }
        ],
        nextUserId: 4,
        nextEventId: 6,
        nextTicketTypeId: 13,
        nextBookingId: 2,
        nextTicketId: 2
    };

    function loadData() {
        try {
            const raw = localStorage.getItem(STORAGE_KEY);
            if (raw) {
                return JSON.parse(raw);
            }
        } catch (e) {
            console.error('Error loading data from localStorage', e);
        }
        saveData(INITIAL_SEED);
        return JSON.parse(JSON.stringify(INITIAL_SEED));
    }

    function saveData(data) {
        try {
            localStorage.setItem(STORAGE_KEY, JSON.stringify(data));
        } catch (e) {
            console.error('Error saving data to localStorage', e);
        }
    }

    return {
        init() {
            return loadData();
        },

        getCurrentUser() {
            try {
                const u = localStorage.getItem('eventify_auth_user');
                return u ? JSON.parse(u) : null;
            } catch (e) {
                return null;
            }
        },

        setCurrentUser(user) {
            if (!user) {
                localStorage.removeItem('eventify_auth_user');
            } else {
                localStorage.setItem('eventify_auth_user', JSON.stringify(user));
            }
        },

        login(email, password) {
            const data = loadData();
            const user = data.users.find(u => u.email.toLowerCase() === email.trim().toLowerCase() && u.password === password);
            if (user) {
                this.setCurrentUser(user);
                return { success: true, user };
            }
            return { success: false, message: 'Email atau password salah.' };
        },

        register(name, email, password, phone) {
            const data = loadData();
            const exists = data.users.some(u => u.email.toLowerCase() === email.trim().toLowerCase());
            if (exists) {
                return { success: false, message: 'Email sudah terdaftar. Gunakan email lain.' };
            }
            const newUser = {
                id: data.nextUserId++,
                name: name.trim(),
                email: email.trim().toLowerCase(),
                password: password,
                phone: phone ? phone.trim() : '',
                role: 'participant'
            };
            data.users.push(newUser);
            saveData(data);
            return { success: true, user: newUser };
        },

        logout() {
            this.setCurrentUser(null);
        },

        getCategories() {
            const data = loadData();
            const set = new Set();
            data.events.forEach(e => {
                if (e.category) set.add(e.category);
            });
            return Array.from(set);
        },

        getEvents(keyword = '', category = '') {
            const data = loadData();
            return data.events.filter(e => {
                const matchKeyword = !keyword || 
                    e.title.toLowerCase().includes(keyword.toLowerCase()) || 
                    (e.description && e.description.toLowerCase().includes(keyword.toLowerCase())) ||
                    e.location.toLowerCase().includes(keyword.toLowerCase());
                const matchCat = !category || e.category.toLowerCase() === category.toLowerCase();
                return matchKeyword && matchCat;
            }).map(e => {
                const tts = data.ticketTypes.filter(tt => tt.eventId === e.id);
                const minPrice = tts.length > 0 ? Math.min(...tts.map(t => t.price)) : 0;
                const totalQuota = tts.reduce((acc, t) => acc + t.quota, 0);
                const totalSold = tts.reduce((acc, t) => acc + t.sold, 0);
                return {
                    ...e,
                    minPrice,
                    available: Math.max(0, totalQuota - totalSold)
                };
            });
        },

        getEventById(id) {
            const data = loadData();
            const event = data.events.find(e => e.id === Number(id));
            if (!event) return null;
            const tts = data.ticketTypes.filter(tt => tt.eventId === event.id).map(tt => ({
                ...tt,
                available: Math.max(0, tt.quota - tt.sold)
            }));
            const minPrice = tts.length > 0 ? Math.min(...tts.map(t => t.price)) : 0;
            return { ...event, ticketTypes: tts, minPrice };
        },

        getTicketTypesByEventId(eventId) {
            const data = loadData();
            return data.ticketTypes.filter(tt => tt.eventId === Number(eventId)).map(tt => ({
                ...tt,
                available: Math.max(0, tt.quota - tt.sold)
            }));
        },

        createBooking(userId, eventId, ticketTypeId, quantity, paymentMethod) {
            const data = loadData();
            const event = data.events.find(e => e.id === Number(eventId));
            const ttIndex = data.ticketTypes.findIndex(t => t.id === Number(ticketTypeId));
            if (!event || ttIndex === -1) {
                return { success: false, message: 'Event atau jenis tiket tidak ditemukan.' };
            }
            const tt = data.ticketTypes[ttIndex];
            const available = tt.quota - tt.sold;
            if (quantity > available) {
                return { success: false, message: 'Maaf, kuota tiket tidak mencukupi.' };
            }

            // Deduct quota
            data.ticketTypes[ttIndex].sold += quantity;

            const bookingId = data.nextBookingId++;
            const bookingCode = 'BK-' + Date.now().toString().slice(-6) + '-' + Math.floor(100 + Math.random() * 900);
            const totalPrice = tt.price * quantity;

            const newBooking = {
                id: bookingId,
                bookingCode,
                userId: Number(userId),
                eventId: Number(eventId),
                ticketTypeId: Number(ticketTypeId),
                quantity,
                totalPrice,
                status: 'confirmed',
                paymentMethod: paymentMethod || 'Online Payment',
                createdAt: new Date().toISOString().replace('T', ' ').slice(0, 19)
            };
            data.bookings.push(newBooking);

            // Generate tickets
            const tickets = [];
            for (let i = 0; i < quantity; i++) {
                const ticketId = data.nextTicketId++;
                const prefix = tt.typeName.replace(/[^A-Za-z]/g, '').toUpperCase().slice(0, 3) || 'REG';
                const ticketNumber = `EVT-${prefix}-${Math.floor(1000000 + Math.random() * 9000000)}`;
                const t = { id: ticketId, bookingId, ticketNumber, status: 'active' };
                data.tickets.push(t);
                tickets.push(t);
            }

            saveData(data);
            return { success: true, booking: newBooking, tickets };
        },

        getMyTickets(userId) {
            const data = loadData();
            const userBookings = data.bookings.filter(b => b.userId === Number(userId));
            return userBookings.map(b => {
                const event = data.events.find(e => e.id === b.eventId) || {};
                const ticketType = data.ticketTypes.find(t => t.id === b.ticketTypeId) || {};
                const tickets = data.tickets.filter(t => t.bookingId === b.id);
                return {
                    ...b,
                    eventTitle: event.title || 'Event',
                    eventDate: event.date || '-',
                    eventTime: event.time || '-',
                    eventLocation: event.location || '-',
                    eventImage: event.imageUrl || 'images/event1.jpg',
                    ticketTypeName: ticketType.typeName || 'Ticket',
                    ticketNumber: tickets.length > 0 ? tickets[0].ticketNumber : 'EVT-GEN-' + b.id,
                    tickets
                };
            }).reverse();
        },

        // Admin Event CRUD
        createEvent(eventData, ticketTypesList) {
            const data = loadData();
            const newId = data.nextEventId++;
            const newEvent = {
                id: newId,
                title: eventData.title,
                category: eventData.category,
                date: eventData.date,
                time: eventData.time,
                location: eventData.location,
                description: eventData.description,
                capacity: Number(eventData.capacity) || 1000,
                imageUrl: eventData.imageUrl || 'images/event1.jpg',
                status: 'published'
            };
            data.events.push(newEvent);

            if (ticketTypesList && ticketTypesList.length > 0) {
                ticketTypesList.forEach(tt => {
                    data.ticketTypes.push({
                        id: data.nextTicketTypeId++,
                        eventId: newId,
                        typeName: tt.typeName,
                        price: Number(tt.price) || 0,
                        quota: Number(tt.quota) || 100,
                        sold: 0
                    });
                });
            } else {
                // Default ticket type
                data.ticketTypes.push({
                    id: data.nextTicketTypeId++,
                    eventId: newId,
                    typeName: 'Regular Pass',
                    price: 100000,
                    quota: Number(eventData.capacity) || 1000,
                    sold: 0
                });
            }

            saveData(data);
            return newEvent;
        },

        updateEvent(eventId, eventData, ticketTypesList) {
            const data = loadData();
            const idx = data.events.findIndex(e => e.id === Number(eventId));
            if (idx === -1) return null;

            data.events[idx] = {
                ...data.events[idx],
                title: eventData.title,
                category: eventData.category,
                date: eventData.date,
                time: eventData.time,
                location: eventData.location,
                description: eventData.description,
                capacity: Number(eventData.capacity) || data.events[idx].capacity,
                imageUrl: eventData.imageUrl || data.events[idx].imageUrl
            };

            if (ticketTypesList && ticketTypesList.length > 0) {
                // Remove old ones
                data.ticketTypes = data.ticketTypes.filter(tt => tt.eventId !== Number(eventId));
                ticketTypesList.forEach(tt => {
                    data.ticketTypes.push({
                        id: data.nextTicketTypeId++,
                        eventId: Number(eventId),
                        typeName: tt.typeName,
                        price: Number(tt.price) || 0,
                        quota: Number(tt.quota) || 100,
                        sold: Number(tt.sold) || 0
                    });
                });
            }

            saveData(data);
            return data.events[idx];
        },

        deleteEvent(eventId) {
            const data = loadData();
            data.events = data.events.filter(e => e.id !== Number(eventId));
            data.ticketTypes = data.ticketTypes.filter(t => t.eventId !== Number(eventId));
            saveData(data);
            return true;
        }
    };
})();

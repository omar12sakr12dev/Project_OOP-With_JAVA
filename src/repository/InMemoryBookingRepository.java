package src.repository;

import java.util.ArrayList;
import src.model.Booking;
import src.exception.BookingNotFoundException;

public class InMemoryBookingRepository implements BookingRepository {
    private final ArrayList<Booking> bookings = new ArrayList<>();

    @Override
    public void save(Booking booking) {
        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).getId().equals(booking.getId())) {
                bookings.set(i, booking);
                return;
            }
        }
        bookings.add(booking);
    }

    @Override
    public Booking findById(String id) {
        for (Booking booking : bookings)
            if (booking.getId().equals(id)) return booking;
        throw new BookingNotFoundException(id);
    }

    @Override
    public ArrayList<Booking> findAll() {
        return new ArrayList<>(bookings);
    }
}

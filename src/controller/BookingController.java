
package controller;

import model.Booking;
import repository.BookingRepository;

import java.util.List;

public class BookingController {

    private final BookingRepository bookingRepository;

    public BookingController(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    // Mengambil seluruh data booking
    public List<Booking> getAllBooking() throws Exception {
        return bookingRepository.findAll();
    }

    // Mengambil detail booking
    public Booking getBookingById(int id) throws Exception {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "ID booking tidak valid"
            );
        }

        return bookingRepository.findById(id);
    }

    // Menyimpan booking baru
    public Booking saveBooking(Booking booking) throws Exception {
        if (booking == null) {
            throw new IllegalArgumentException(
                    "Data booking tidak boleh kosong"
            );
        }

        return bookingRepository.save(booking);
    }

    // Mengubah seluruh data booking
    public boolean updateBooking(Booking booking) throws Exception {
        if (booking == null) {
            throw new IllegalArgumentException(
                    "Data booking tidak boleh kosong"
            );
        }

        if (booking.getId() <= 0) {
            throw new IllegalArgumentException(
                    "ID booking tidak valid"
            );
        }

        if (booking.getIdPelanggan() <= 0
                || booking.getIdLapangan() <= 0
                || booking.getIdAdmin() <= 0
                || booking.getDurasi() <= 0
                || booking.getHargaPerJam() == null
                || booking.getHargaPerJam().signum() <= 0) {
            throw new IllegalArgumentException(
                    "Data booking belum valid"
            );
        }

        return bookingRepository.update(booking);
    }

    // Mengubah status booking
    public boolean updateBookingStatus(
            int id,
            int idStatus
    ) throws Exception {

        if (id <= 0 || idStatus <= 0) {
            throw new IllegalArgumentException(
                    "ID booking atau status tidak valid"
            );
        }

        return bookingRepository.updateStatus(id, idStatus);
    }
}

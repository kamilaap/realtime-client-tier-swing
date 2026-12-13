package view.tablemodel;

import model.Booking;

import javax.swing.table.AbstractTableModel;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BookingTableModel extends AbstractTableModel {

    private final String[] columns = {
            "Kode Booking",
            "Pelanggan",
            "Lapangan",
            "Tanggal Main",
            "Jam",
            "Total Harga",
            "Status"
    };

    private List<Booking> bookings = new ArrayList<>();

    @Override
    public int getRowCount() {
        return bookings.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Booking booking = bookings.get(rowIndex);

        switch (columnIndex) {
            case 0:
                return booking.getKodeBooking();

            case 1:
                return booking.getNamaPelanggan();

            case 2:
                return booking.getNamaLapangan();

            case 3:
                return booking.getTanggalMain();

            case 4:
                return booking.getJamMulai()
                        + " - "
                        + booking.getJamSelesai();

            case 5:
                NumberFormat currency = NumberFormat
                        .getCurrencyInstance(
                                Locale.of("id", "ID"));

                return currency.format(
                        booking.getTotalHarga());

            case 6:
                return booking.getNamaStatus();

            default:
                return null;
        }
    }

    public void setBookings(List<Booking> bookings) {
        this.bookings = bookings != null
                ? new ArrayList<>(bookings)
                : new ArrayList<>();

        fireTableDataChanged();
    }

    public Booking getBookingAt(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= bookings.size()) {
            return null;
        }

        return bookings.get(rowIndex);
    }

    public void addBooking(Booking booking) {
        int row = bookings.size();
        bookings.add(booking);
        fireTableRowsInserted(row, row);
    }

    public void clear() {
        bookings.clear();
        fireTableDataChanged();
    }
}

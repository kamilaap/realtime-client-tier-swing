// package view;

// import controller.BookingController;
// import model.Booking;

// import javax.swing.*;
// import javax.swing.border.EmptyBorder;
// import java.awt.*;
// import java.util.List;

// public class DashboardPanel extends JPanel {

//     private final Color DARK_GREEN = new Color(25, 65, 48);
//     private final Color LIGHT_BACKGROUND = new Color(245, 247, 245);

//     private final BookingController bookingController;

//     private JLabel totalBookingValue;
//     private JLabel menungguValue;
//     private JLabel selesaiValue;
//     private JLabel loadingLabel;

//     public DashboardPanel(BookingController bookingController) {
//         this.bookingController = bookingController;
//         initComponents();
//         loadStatistics();
//     }

//     private void initComponents() {
//         setLayout(new BorderLayout(20, 20));
//         setBackground(LIGHT_BACKGROUND);
//         setBorder(new EmptyBorder(30, 30, 30, 30));

//         // Header
//         JLabel title = new JLabel("Dashboard");
//         title.setFont(new Font("SansSerif", Font.BOLD, 28));

//         JLabel subtitle = new JLabel(
//                 "Selamat datang di sistem BOOGOR."
//         );
//         subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
//         subtitle.setForeground(Color.GRAY);

//         JButton refreshButton = new JButton("Muat Ulang");
//         refreshButton.addActionListener(e -> loadStatistics());

//         JPanel header = new JPanel(new BorderLayout());
//         header.setOpaque(false);

//         JPanel headerText = new JPanel(new GridLayout(2, 1, 0, 5));
//         headerText.setOpaque(false);
//         headerText.add(title);
//         headerText.add(subtitle);

//         header.add(headerText, BorderLayout.CENTER);
//         header.add(refreshButton, BorderLayout.EAST);

//         // Statistics
//         JPanel statistics = new JPanel(new GridLayout(1, 3, 15, 15));
//         statistics.setOpaque(false);

//         statistics.add(createCard(
//                 "Total Booking",
//                 "Semua pemesanan",
//                 0
//         ));

//         statistics.add(createCard(
//                 "Menunggu",
//                 "Menunggu konfirmasi",
//                 1
//         ));

//         statistics.add(createCard(
//                 "Selesai",
//                 "Booking selesai",
//                 2
//         ));

//         // Loading information
//         loadingLabel = new JLabel("Memuat statistik booking...");
//         loadingLabel.setForeground(Color.GRAY);

//         // Welcome panel
//         JPanel welcome = new JPanel(new BorderLayout(10, 10));
//         welcome.setBackground(Color.WHITE);
//         welcome.setBorder(BorderFactory.createCompoundBorder(
//                 BorderFactory.createLineBorder(
//                         new Color(225, 230, 225)
//                 ),
//                 new EmptyBorder(25, 25, 25, 25)
//         ));

//         JLabel welcomeTitle = new JLabel(
//                 "Selamat Datang di BOOGOR!"
//         );
//         welcomeTitle.setFont(
//                 new Font("SansSerif", Font.BOLD, 22)
//         );
//         welcomeTitle.setForeground(DARK_GREEN);

//         JLabel welcomeDescription = new JLabel(
//                 "<html>Sistem Booking Gor untuk membantu "
//                 + "pengelolaan pemesanan lapangan olahraga "
//                 + "secara lebih mudah dan terorganisir.</html>"
//         );

//         welcome.add(welcomeTitle, BorderLayout.NORTH);
//         welcome.add(welcomeDescription, BorderLayout.CENTER);

//         JPanel welcomeContainer = new JPanel(new BorderLayout(10, 10));
//         welcomeContainer.setOpaque(false);
//         welcomeContainer.add(loadingLabel, BorderLayout.NORTH);
//         welcomeContainer.add(welcome, BorderLayout.CENTER);

//         // Main content
//         JPanel content = new JPanel(new BorderLayout(20, 25));
//         content.setOpaque(false);
//         content.add(statistics, BorderLayout.NORTH);
//         content.add(welcomeContainer, BorderLayout.CENTER);

//         add(header, BorderLayout.NORTH);
//         add(content, BorderLayout.CENTER);
//     }

//     private JPanel createCard(
//             String title,
//             String description,
//             int cardType
//     ) {
//         JPanel card = new JPanel(new GridLayout(3, 1, 5, 5));

//         card.setBackground(Color.WHITE);
//         card.setBorder(BorderFactory.createCompoundBorder(
//                 BorderFactory.createLineBorder(
//                         new Color(225, 230, 225)
//                 ),
//                 new EmptyBorder(20, 20, 20, 20)
//         ));

//         JLabel titleLabel = new JLabel(title);
//         titleLabel.setForeground(Color.GRAY);
//         titleLabel.setFont(
//                 new Font("SansSerif", Font.PLAIN, 13)
//         );

//         JLabel valueLabel = new JLabel("...");
//         valueLabel.setForeground(DARK_GREEN);
//         valueLabel.setFont(
//                 new Font("SansSerif", Font.BOLD, 28)
//         );

//         JLabel descriptionLabel = new JLabel(description);
//         descriptionLabel.setForeground(Color.GRAY);
//         descriptionLabel.setFont(
//                 new Font("SansSerif", Font.PLAIN, 11)
//         );

//         if (cardType == 0) {
//             totalBookingValue = valueLabel;
//         } else if (cardType == 1) {
//             menungguValue = valueLabel;
//         } else {
//             selesaiValue = valueLabel;
//         }

//         card.add(titleLabel);
//         card.add(valueLabel);
//         card.add(descriptionLabel);

//         return card;
//     }

//     // Mengambil data booking dari API
//     private void loadStatistics() {

//         loadingLabel.setText("Memuat statistik booking...");

//         new SwingWorker<List<Booking>, Void>() {

//             @Override
//             protected List<Booking> doInBackground() throws Exception {
//                 // return bookingController.getAllBooking();
//             }

//             @Override
//             protected void done() {
//                 try {
//                     List<Booking> bookings = get();

//                     int total = bookings.size();
//                     int menunggu = 0;
//                     int selesai = 0;

//                     for (Booking booking : bookings) {

//                         String status = booking.getNamaStatus();

//                         if (status == null) {
//                             continue;
//                         }

//                         if (status.equalsIgnoreCase("Menunggu")) {
//                             menunggu++;
//                         } else if (status.equalsIgnoreCase("Selesai")) {
//                             selesai++;
//                         }
//                     }

//                     totalBookingValue.setText(String.valueOf(total));
//                     menungguValue.setText(String.valueOf(menunggu));
//                     selesaiValue.setText(String.valueOf(selesai));

//                     loadingLabel.setText(
//                             "Statistik berhasil diperbarui."
//                     );

//                 } catch (Exception e) {

//                     loadingLabel.setText(
//                             "Gagal memuat statistik: " + e.getMessage()
//                     );

//                     totalBookingValue.setText("-");
//                     menungguValue.setText("-");
//                     selesaiValue.setText("-");

//                     e.printStackTrace();
//                 }
//             }

//         }.execute();
//     }
// }

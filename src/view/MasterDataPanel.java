
package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JTabbedPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

import api.BoogorApiClient;
import api.LapanganApiClient;
import controller.LapanganController;
import model.Lapangan;
import view.dialog.LapanganDialog;

public class MasterDataPanel extends JPanel {

    private static final Color PAGE_BACKGROUND =
            new Color(244, 247, 246);

    private static final Color TEXT_COLOR =
            new Color(43, 62, 59);

    private static final Color MUTED_COLOR =
            new Color(128, 145, 141);

    private static final Color TEAL_COLOR =
            new Color(0, 133, 111);

    private static final Color BORDER_COLOR =
            new Color(224, 232, 229);

    private static final Color GREEN_TINT =
            new Color(231, 245, 240);

    private static final Locale INDONESIAN =
            Locale.forLanguageTag("id-ID");

    private static final int ACTION_COLUMN = 5;

    // API
    private final BoogorApiClient api;

    // Lapangan
    private final LapanganTableModel tableModel =
            new LapanganTableModel();

    private final JTable lapanganTable =
            new JTable(tableModel);

    private final JTextField searchField =
            new JTextField();

    private final JComboBox<String> typeFilter =
            new JComboBox<>(new String[] {
                "Semua jenis",
                "Futsal",
                "Badminton",
                "Voli"
            });

    private final JButton addButton =
            new JButton("+ Tambah lapangan");

    private final JButton deleteButton =
            new JButton("Hapus");

    // Ringkasan
    private final JLabel totalValue =
            makeLabel("0", 22, TEXT_COLOR, Font.BOLD);

    private final JLabel activeValue =
            makeLabel("0", 22, TEXT_COLOR, Font.BOLD);

    private final JLabel maintenanceValue =
            makeLabel("0", 22, TEXT_COLOR, Font.BOLD);

    private final JLabel tableCount =
            makeLabel(
                "Menampilkan 0 lapangan",
                11,
                MUTED_COLOR,
                Font.PLAIN
            );

    private final JLabel requestStatus =
            makeLabel(" ", 11, MUTED_COLOR, Font.PLAIN);

    // Data
    private List<Lapangan> allLapangan =
            new ArrayList<>();

    private LapanganController controller;

    // Tab
    private JTabbedPane moduleTabs;

    // Constructor default
    public MasterDataPanel() {
        this(
            new LapanganController(new LapanganApiClient()),
            new BoogorApiClient()
        );
    }

    // Constructor dengan controller Lapangan
    public MasterDataPanel(LapanganController controller) {
        this(controller, new BoogorApiClient());
    }

    // Constructor utama
    public MasterDataPanel(
            LapanganController controller,
            BoogorApiClient api
    ) {
        this.controller = controller;
        this.api = api;

        initializeUI();
    }

    public void initialize() {
        if (controller != null) {
            refreshLapangan();
        }
    }

    // ==========================================
    // INITIALIZE UI
    // ==========================================

    private void initializeUI() {

        setLayout(new BorderLayout());

        setBackground(PAGE_BACKGROUND);

        add(createTopBar(), BorderLayout.NORTH);

        add(createContent(), BorderLayout.CENTER);

        configureTable();

        configureEvents();

        updateSummary();
    }

    // ==========================================
    // TOP BAR
    // ==========================================

    private JPanel createTopBar() {

        JPanel topBar =
                new JPanel(new BorderLayout());

        topBar.setBackground(Color.WHITE);

        topBar.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                    0, 0, 1, 0, BORDER_COLOR
                ),
                BorderFactory.createEmptyBorder(
                    15, 26, 15, 26
                )
            )
        );

        JLabel breadcrumb = makeLabel(
            "Operasional   /   Master data",
            12,
            MUTED_COLOR,
            Font.PLAIN
        );

        JLabel date = makeLabel(
            LocalDate.now().format(
                DateTimeFormatter.ofPattern(
                    "EEEE, d MMMM yyyy",
                    INDONESIAN
                )
            ),
            12,
            MUTED_COLOR,
            Font.PLAIN
        );

        JPanel account =
                new JPanel(new BorderLayout(0, 1));

        account.setOpaque(false);

        account.add(
            makeLabel(
                "Administrator",
                11,
                TEXT_COLOR,
                Font.BOLD
            ),
            BorderLayout.NORTH
        );

        account.add(
            makeLabel(
                "Admin GOR",
                10,
                MUTED_COLOR,
                Font.PLAIN
            ),
            BorderLayout.SOUTH
        );

        JPanel right =
                new JPanel(new BorderLayout(18, 0));

        right.setOpaque(false);

        right.add(date, BorderLayout.CENTER);

        right.add(account, BorderLayout.EAST);

        topBar.add(breadcrumb, BorderLayout.WEST);

        topBar.add(right, BorderLayout.EAST);

        return topBar;
    }

    // ==========================================
    // MAIN CONTENT
    // ==========================================

    private JPanel createContent() {

        JPanel content =
                new JPanel(new BorderLayout(0, 16));

        content.setBackground(PAGE_BACKGROUND);

        content.setBorder(
            BorderFactory.createEmptyBorder(
                24, 26, 24, 26
            )
        );

        content.add(
            createHeading(),
            BorderLayout.NORTH
        );

        content.add(
            createModuleTabs(),
            BorderLayout.CENTER
        );

        return content;
    }

    // ==========================================
    // HEADING
    // ==========================================

    private JPanel createHeading() {

        JPanel heading =
                new JPanel(new BorderLayout(0, 4));

        heading.setOpaque(false);

        heading.add(
            makeLabel(
                "Master data",
                24,
                TEXT_COLOR,
                Font.BOLD
            ),
            BorderLayout.NORTH
        );

        heading.add(
            makeLabel(
                "Kelola data lapangan, pelanggan, dan pembayaran.",
                13,
                MUTED_COLOR,
                Font.PLAIN
            ),
            BorderLayout.CENTER
        );

        return heading;
    }

    // ==========================================
    // MODULE TABS
    // ==========================================

    private JTabbedPane createModuleTabs() {

        moduleTabs = new JTabbedPane();

        moduleTabs.setFont(
            moduleTabs.getFont().deriveFont(
                Font.PLAIN,
                12f
            )
        );

        moduleTabs.setBackground(Color.WHITE);

        moduleTabs.setForeground(TEXT_COLOR);

        // Tab Lapangan
        moduleTabs.addTab(
            "Lapangan",
            createLapanganTab()
        );

        // Tab Pelanggan
        moduleTabs.addTab(
            "Pelanggan",
            new PelangganPanel(api)
        );

        // Tab Pembayaran
        moduleTabs.addTab(
            "Pembayaran",
            new PembayaranPanel(api)
        );

        return moduleTabs;
    }

    // ==========================================
    // TAB LAPANGAN
    // ==========================================

    private JPanel createLapanganTab() {

        JPanel panel =
                new JPanel(new BorderLayout(0, 14));

        panel.setBackground(PAGE_BACKGROUND);

        panel.setBorder(
            BorderFactory.createEmptyBorder(
                16, 0, 0, 0
            )
        );

        JPanel summary =
                new JPanel(new GridBagLayout());

        summary.setOpaque(false);

        summary.setPreferredSize(
            new Dimension(0, 92)
        );

        addSummaryCard(
            summary,
            0,
            "Total lapangan",
            totalValue,
            "Data terdaftar"
        );

        addSummaryCard(
            summary,
            1,
            "Lapangan aktif",
            activeValue,
            "Siap untuk disewakan"
        );

        addSummaryCard(
            summary,
            2,
            "Dalam maintenance",
            maintenanceValue,
            "Perlu perbaikan"
        );

        JLabel note = makeLabel(
            "Tarif sewa dihitung per jam. Durasi minimum booking adalah 1 jam.",
            11,
            new Color(91, 137, 124),
            Font.PLAIN
        );

        note.setOpaque(true);

        note.setBackground(GREEN_TINT);

        note.setBorder(
            BorderFactory.createEmptyBorder(
                11, 14, 11, 14
            )
        );

        JPanel center =
                new JPanel(new BorderLayout());

        center.setOpaque(false);

        center.add(
            createLapanganCard(),
            BorderLayout.CENTER
        );

        JPanel content =
                new JPanel(new BorderLayout(0, 14));

        content.setOpaque(false);

        content.add(
            summary,
            BorderLayout.NORTH
        );

        content.add(
            center,
            BorderLayout.CENTER
        );

        content.add(
            note,
            BorderLayout.SOUTH
        );

        panel.add(
            content,
            BorderLayout.CENTER
        );

        return panel;
    }

    // ==========================================
    // SUMMARY CARD
    // ==========================================

    private void addSummaryCard(
            JPanel parent,
            int column,
            String heading,
            JLabel value,
            String detail
    ) {

        JPanel card =
                new JPanel(new BorderLayout(0, 8));

        card.setBackground(Color.WHITE);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    BORDER_COLOR
                ),
                BorderFactory.createEmptyBorder(
                    13, 16, 11, 16
                )
            )
        );

        card.add(
            makeLabel(
                heading,
                11,
                MUTED_COLOR,
                Font.PLAIN
            ),
            BorderLayout.NORTH
        );

        JPanel values =
                new JPanel(new BorderLayout(0, 3));

        values.setOpaque(false);

        values.add(
            value,
            BorderLayout.NORTH
        );

        values.add(
            makeLabel(
                detail,
                10,
                TEAL_COLOR,
                Font.PLAIN
            ),
            BorderLayout.CENTER
        );

        card.add(
            values,
            BorderLayout.CENTER
        );

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridx = column;

        constraints.gridy = 0;

        constraints.weightx = 1;

        constraints.fill =
                GridBagConstraints.BOTH;

        constraints.insets = new Insets(
            0,
            column == 0 ? 0 : 7,
            0,
            column == 2 ? 0 : 7
        );

        parent.add(card, constraints);
    }

    // ==========================================
    // LAPANGAN CARD
    // ==========================================

    private JPanel createLapanganCard() {

        JPanel card =
                new JPanel(new BorderLayout(0, 10));

        card.setBackground(Color.WHITE);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    BORDER_COLOR
                ),
                BorderFactory.createEmptyBorder(
                    16, 17, 13, 17
                )
            )
        );

        JPanel title =
                new JPanel(new BorderLayout(0, 4));

        title.setOpaque(false);

        title.add(
            makeLabel(
                "Data lapangan",
                15,
                TEXT_COLOR,
                Font.BOLD
            ),
            BorderLayout.NORTH
        );

        title.add(
            makeLabel(
                "Kelola informasi, tarif, dan status lapangan.",
                11,
                MUTED_COLOR,
                Font.PLAIN
            ),
            BorderLayout.CENTER
        );

        card.add(
            title,
            BorderLayout.NORTH
        );

        JPanel center =
                new JPanel(new BorderLayout(0, 10));

        center.setOpaque(false);

        center.add(
            createToolbar(),
            BorderLayout.NORTH
        );

        center.add(
            new JScrollPane(lapanganTable),
            BorderLayout.CENTER
        );

        card.add(
            center,
            BorderLayout.CENTER
        );

        JPanel footer =
                new JPanel(new BorderLayout(8, 0));

        footer.setOpaque(false);

        footer.add(
            tableCount,
            BorderLayout.WEST
        );

        footer.add(
            requestStatus,
            BorderLayout.CENTER
        );

        card.add(
            footer,
            BorderLayout.SOUTH
        );

        return card;
    }

    // ==========================================
    // TOOLBAR
    // ==========================================

    private JPanel createToolbar() {

        JPanel toolbar =
                new JPanel(new GridBagLayout());

        toolbar.setOpaque(false);

        searchField.setToolTipText(
            "Cari berdasarkan kode atau nama lapangan"
        );

        searchField.setPreferredSize(
            new Dimension(170, 34)
        );

        searchField.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    BORDER_COLOR
                ),
                BorderFactory.createEmptyBorder(
                    7, 10, 7, 10
                )
            )
        );

        typeFilter.setPreferredSize(
            new Dimension(112, 34)
        );

        typeFilter.setBackground(Color.WHITE);

        typeFilter.setForeground(TEXT_COLOR);

        stylePrimaryButton(addButton);

        styleSecondaryButton(deleteButton);

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridy = 0;

        constraints.fill =
                GridBagConstraints.HORIZONTAL;

        constraints.insets =
                new Insets(0, 0, 0, 8);

        constraints.gridx = 0;

        constraints.weightx = 1;

        toolbar.add(searchField, constraints);

        constraints.gridx = 1;

        constraints.weightx = 0;

        toolbar.add(typeFilter, constraints);

        constraints.gridx = 2;

        constraints.insets =
                new Insets(0, 0, 0, 0);

        toolbar.add(addButton, constraints);

        constraints.gridx = 3;

        constraints.insets =
                new Insets(0, 7, 0, 0);

        toolbar.add(deleteButton, constraints);

        return toolbar;
    }

    // ==========================================
    // TABLE CONFIGURATION
    // ==========================================

    private void configureTable() {

        lapanganTable.setRowHeight(42);

        lapanganTable.setShowGrid(false);

        lapanganTable.setIntercellSpacing(
            new Dimension(0, 1)
        );

        lapanganTable.setFillsViewportHeight(true);

        lapanganTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        lapanganTable.setFont(
            lapanganTable.getFont().deriveFont(11f)
        );

        lapanganTable.setForeground(TEXT_COLOR);

        lapanganTable.setSelectionBackground(
            new Color(230, 243, 239)
        );

        lapanganTable.setSelectionForeground(
            TEXT_COLOR
        );

        lapanganTable.setRowMargin(1);

        JTableHeader header =
                lapanganTable.getTableHeader();

        header.setReorderingAllowed(false);

        header.setPreferredSize(
            new Dimension(0, 32)
        );

        header.setFont(
            header.getFont().deriveFont(
                Font.BOLD,
                9f
            )
        );

        header.setForeground(MUTED_COLOR);

        header.setBackground(PAGE_BACKGROUND);

        header.setBorder(
            BorderFactory.createEmptyBorder()
        );

        DefaultTableCellRenderer renderer =
                new DefaultTableCellRenderer();

        renderer.setBorder(
            BorderFactory.createEmptyBorder(
                0, 9, 0, 9
            )
        );

        for (
            int column = 0;
            column < lapanganTable.getColumnCount();
            column++
        ) {
            lapanganTable.getColumnModel()
                    .getColumn(column)
                    .setCellRenderer(renderer);
        }

        lapanganTable.getColumnModel()
                .getColumn(ACTION_COLUMN)
                .setCellRenderer(new ActionRenderer());

        lapanganTable.getColumnModel()
                .getColumn(0)
                .setPreferredWidth(85);

        lapanganTable.getColumnModel()
                .getColumn(1)
                .setPreferredWidth(170);

        lapanganTable.getColumnModel()
                .getColumn(2)
                .setPreferredWidth(125);

        lapanganTable.getColumnModel()
                .getColumn(3)
                .setPreferredWidth(130);

        lapanganTable.getColumnModel()
                .getColumn(4)
                .setPreferredWidth(115);

        lapanganTable.getColumnModel()
                .getColumn(ACTION_COLUMN)
                .setPreferredWidth(80);

        lapanganTable.getColumnModel()
                .getColumn(ACTION_COLUMN)
                .setMaxWidth(90);
    }

    // ==========================================
    // EVENTS
    // ==========================================

    private void configureEvents() {

        addButton.addActionListener(
            event -> openLapanganDialog(null)
        );

        deleteButton.addActionListener(
            event -> deleteSelectedLapangan()
        );

        typeFilter.addActionListener(
            event -> applyFilters()
        );

        searchField.getDocument().addDocumentListener(
            new DocumentListener() {

                @Override
                public void insertUpdate(DocumentEvent event) {
                    applyFilters();
                }

                @Override
                public void removeUpdate(DocumentEvent event) {
                    applyFilters();
                }

                @Override
                public void changedUpdate(DocumentEvent event) {
                    applyFilters();
                }
            }
        );

        lapanganTable.addMouseListener(
            new java.awt.event.MouseAdapter() {

                @Override
                public void mouseClicked(
                        java.awt.event.MouseEvent event
                ) {

                    int viewRow =
                            lapanganTable.rowAtPoint(
                                event.getPoint()
                            );

                    int viewColumn =
                            lapanganTable.columnAtPoint(
                                event.getPoint()
                            );

                    if (
                        viewRow >= 0
                        && (
                            viewColumn == ACTION_COLUMN
                            || event.getClickCount() == 2
                        )
                    ) {

                        int modelRow =
                                lapanganTable.convertRowIndexToModel(
                                    viewRow
                                );

                        openLapanganDialog(
                            tableModel.getLapanganAt(modelRow)
                        );
                    }
                }
            }
        );
    }

    // ==========================================
    // CONTROLLER
    // ==========================================

    public void setController(
            LapanganController controller
    ) {

        this.controller = controller;

        if (controller != null) {
            refreshLapangan();
        }
    }

    public void refreshLapangan() {

        if (controller == null) {

            requestStatus.setText(
                "Layanan lapangan belum terhubung"
            );

            return;
        }

        setBusy(true);

        requestStatus.setText("Memuat data...");

        controller.loadAll(

            lapanganList -> {

                setLapanganList(lapanganList);

                requestStatus.setText(
                    "Data diperbarui"
                );

                setBusy(false);
            },

            exception -> {

                requestStatus.setText(
                    "Gagal memuat data"
                );

                setBusy(false);

                showError(
                    "Gagal memuat data lapangan",
                    exception
                );
            }
        );
    }

    public void setLapanganList(
            List<Lapangan> lapanganList
    ) {

        allLapangan =
                lapanganList == null
                ? new ArrayList<>()
                : new ArrayList<>(lapanganList);

        applyFilters();

        updateSummary();
    }

    // ==========================================
    // FILTER
    // ==========================================

    private void applyFilters() {

        String keyword =
                searchField.getText()
                        .trim()
                        .toLowerCase(INDONESIAN);

        String selectedType =
                (String) typeFilter.getSelectedItem();

        List<Lapangan> filtered =
                new ArrayList<>();

        for (Lapangan lapangan : allLapangan) {

            String code = String.format(
                INDONESIAN,
                "LP-%03d",
                lapangan.getId()
            ).toLowerCase(INDONESIAN);

            String name =
                    safe(lapangan.getNamaLapangan())
                            .toLowerCase(INDONESIAN);

            boolean matchesText =
                    keyword.isEmpty()
                    || code.contains(keyword)
                    || name.contains(keyword);

            boolean matchesType =
                    selectedType == null
                    || selectedType.equals("Semua jenis")
                    || selectedType.equalsIgnoreCase(
                        getTypeName(lapangan)
                    );

            if (matchesText && matchesType) {
                filtered.add(lapangan);
            }
        }

        tableModel.setLapanganList(filtered);

        tableCount.setText(
            "Menampilkan "
            + filtered.size()
            + " dari "
            + allLapangan.size()
            + " lapangan"
        );
    }

    // ==========================================
    // SUMMARY UPDATE
    // ==========================================

    private void updateSummary() {

        long active = allLapangan.stream()
                .filter(lapangan ->
                    "Tersedia".equalsIgnoreCase(
                        lapangan.getStatus()
                    )
                )
                .count();

        long maintenance = allLapangan.stream()
                .filter(lapangan ->
                    "Maintenance".equalsIgnoreCase(
                        lapangan.getStatus()
                    )
                )
                .count();

        totalValue.setText(
            Integer.toString(allLapangan.size())
        );

        activeValue.setText(
            Long.toString(active)
        );

        maintenanceValue.setText(
            Long.toString(maintenance)
        );
    }

    // ==========================================
    // ADD / EDIT LAPANGAN
    // ==========================================

    private void openLapanganDialog(
            Lapangan existingLapangan
    ) {

        if (controller == null) {

            showError(
                "Layanan lapangan belum terhubung",
                null
            );

            return;
        }

        LapanganDialog dialog =
                new LapanganDialog(
                    getOwnerFrame(),
                    existingLapangan == null
                    ? new Lapangan()
                    : existingLapangan
                );

        dialog.getSaveButton().addActionListener(
            event -> {

                Lapangan lapangan;

                try {

                    lapangan = dialog.getLapangan();

                } catch (NumberFormatException exception) {

                    showError(
                        "Harga per jam harus berupa angka yang valid",
                        exception
                    );

                    return;
                }

                setBusy(true);

                requestStatus.setText(
                    "Menyimpan data..."
                );

                Runnable onSuccess = () -> {

                    dialog.dispose();

                    requestStatus.setText(
                        "Data berhasil disimpan"
                    );

                    refreshLapangan();
                };

                if (existingLapangan == null) {

                    controller.create(
                        lapangan,
                        onSuccess,
                        exception -> handleSaveError(exception)
                    );

                } else {

                    controller.update(
                        lapangan,
                        onSuccess,
                        exception -> handleSaveError(exception)
                    );
                }
            }
        );

        dialog.setVisible(true);
    }

    // ==========================================
    // DELETE LAPANGAN
    // ==========================================

    private void deleteSelectedLapangan() {

        int selectedRow =
                lapanganTable.getSelectedRow();

        if (selectedRow < 0) {

            JOptionPane.showMessageDialog(
                this,
                "Pilih lapangan yang akan dihapus.",
                "Lapangan belum dipilih",
                JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        Lapangan selected =
                tableModel.getLapanganAt(
                    lapanganTable.convertRowIndexToModel(
                        selectedRow
                    )
                );

        int answer = JOptionPane.showConfirmDialog(
            this,
            "Hapus "
            + safe(selected.getNamaLapangan())
            + "?",
            "Konfirmasi hapus",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        if (controller == null) {

            showError(
                "Layanan lapangan belum terhubung",
                null
            );

            return;
        }

        setBusy(true);

        requestStatus.setText(
            "Menghapus data..."
        );

        controller.delete(
            selected.getId(),

            () -> {

                requestStatus.setText(
                    "Data berhasil dihapus"
                );

                refreshLapangan();
            },

            exception -> {

                setBusy(false);

                requestStatus.setText(
                    "Gagal menghapus data"
                );

                showError(
                    "Gagal menghapus lapangan",
                    exception
                );
            }
        );
    }

    // ==========================================
    // SAVE ERROR
    // ==========================================

    private void handleSaveError(
            Exception exception
    ) {

        setBusy(false);

        requestStatus.setText(
            "Gagal menyimpan data"
        );

        showError(
            "Gagal menyimpan lapangan",
            exception
        );
    }

    // ==========================================
    // LOADING STATE
    // ==========================================

    private void setBusy(boolean busy) {

        addButton.setEnabled(!busy);

        deleteButton.setEnabled(!busy);

        searchField.setEnabled(!busy);

        typeFilter.setEnabled(!busy);

        lapanganTable.setEnabled(!busy);
    }

    // ==========================================
    // ERROR MESSAGE
    // ==========================================

    private void showError(
            String title,
            Exception exception
    ) {

        String message =
                exception == null
                || exception.getMessage() == null
                ? title
                : title + ":\n" + exception.getMessage();

        JOptionPane.showMessageDialog(
            this,
            message,
            "Master data",
            JOptionPane.ERROR_MESSAGE
        );
    }

    // ==========================================
    // OWNER FRAME
    // ==========================================

    private JFrame getOwnerFrame() {

        Window owner =
                SwingUtilities.getWindowAncestor(this);

        return owner instanceof JFrame
                ? (JFrame) owner
                : null;
    }

    // ==========================================
    // HELPER
    // ==========================================

    private static String getTypeName(
            Lapangan lapangan
    ) {

        if (
            lapangan.getNamaJenis() != null
            && !lapangan.getNamaJenis().isBlank()
        ) {

            return lapangan.getNamaJenis();
        }

        return switch (lapangan.getIdJenis()) {

            case 1 -> "Futsal";

            case 2 -> "Badminton";

            case 3 -> "Voli";

            default -> "Lainnya";
        };
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static JLabel makeLabel(
            String text,
            int size,
            Color color,
            int style
    ) {

        JLabel label = new JLabel(text);

        label.setFont(
            label.getFont().deriveFont(
                style,
                (float) size
            )
        );

        label.setForeground(color);

        return label;
    }

    // ==========================================
    // BUTTON STYLE
    // ==========================================

    private static void stylePrimaryButton(
            JButton button
    ) {

        button.setBackground(TEAL_COLOR);

        button.setForeground(Color.WHITE);

        button.setFont(
            button.getFont().deriveFont(
                Font.BOLD,
                11f
            )
        );

        button.setFocusPainted(false);

        button.setBorder(
            BorderFactory.createEmptyBorder(
                9, 12, 9, 12
            )
        );
    }

    private static void styleSecondaryButton(
            JButton button
    ) {

        button.setBackground(Color.WHITE);

        button.setForeground(TEXT_COLOR);

        button.setFont(
            button.getFont().deriveFont(
                Font.PLAIN,
                11f
            )
        );

        button.setFocusPainted(false);

        button.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    BORDER_COLOR
                ),
                BorderFactory.createEmptyBorder(
                    8, 11, 8, 11
                )
            )
        );
    }

    // ==========================================
    // ACTION RENDERER
    // ==========================================

    private static final class ActionRenderer
            extends DefaultTableCellRenderer {

        private ActionRenderer() {

            setHorizontalAlignment(CENTER);

            setForeground(TEAL_COLOR);

            setBorder(
                BorderFactory.createEmptyBorder(
                    0, 8, 0, 8
                )
            );
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean selected,
                boolean focused,
                int row,
                int column
        ) {

            super.getTableCellRendererComponent(
                table,
                value,
                selected,
                focused,
                row,
                column
            );

            setText("Edit");

            setForeground(TEAL_COLOR);

            setBackground(
                selected
                ? table.getSelectionBackground()
                : Color.WHITE
            );

            return this;
        }
    }

    // ==========================================
    // LAPANGAN TABLE MODEL
    // ==========================================

    private static final class LapanganTableModel
            extends AbstractTableModel {

        private static final String[] COLUMNS = {
            "KODE",
            "NAMA LAPANGAN",
            "JENIS",
            "TARIF / JAM",
            "STATUS",
            "AKSI"
        };

        private final NumberFormat currencyFormat =
                NumberFormat.getCurrencyInstance(INDONESIAN);

        private List<Lapangan> lapanganList =
                new ArrayList<>();

        private LapanganTableModel() {

            currencyFormat.setMaximumFractionDigits(0);

            currencyFormat.setMinimumFractionDigits(0);
        }

        private void setLapanganList(
                List<Lapangan> lapanganList
        ) {

            this.lapanganList =
                    new ArrayList<>(lapanganList);

            fireTableDataChanged();
        }

        private Lapangan getLapanganAt(int rowIndex) {
            return lapanganList.get(rowIndex);
        }

        @Override
        public int getRowCount() {
            return lapanganList.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Object getValueAt(
                int rowIndex,
                int columnIndex
        ) {

            Lapangan lapangan =
                    lapanganList.get(rowIndex);

            return switch (columnIndex) {

                case 0 -> String.format(
                    INDONESIAN,
                    "LP-%03d",
                    lapangan.getId()
                );

                case 1 -> lapangan.getNamaLapangan();

                case 2 -> getTypeName(lapangan);

                case 3 -> lapangan.getHargaPerJam() == null
                        ? "-"
                        : currencyFormat.format(
                            lapangan.getHargaPerJam()
                        );

                case 4 -> lapangan.getStatus();

                case 5 -> "Edit";

                default -> "";
            };
        }
    }
}
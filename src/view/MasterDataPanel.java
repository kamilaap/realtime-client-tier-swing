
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
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import javax.swing.SwingConstants;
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
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import api.BoogorApiClient;
import api.LapanganApiClient;
import controller.LapanganController;
import model.Lapangan;
import view.dialog.LapanganDialog;

public class MasterDataPanel extends JPanel {

    // Tema BOOGOR: navy gelap dengan aksen biru.
    private static final Color PAGE_BACKGROUND =
            new Color(7, 18, 43);

    private static final Color PANEL_COLOR =
            new Color(13, 29, 59);

    private static final Color TABLE_COLOR =
            new Color(10, 25, 52);

    private static final Color INPUT_COLOR =
            new Color(9, 27, 61);

    private static final Color BLUE_COLOR =
            new Color(48, 119, 255);

    private static final Color TEXT_COLOR =
            new Color(235, 243, 255);

    private static final Color MUTED_COLOR =
            new Color(167, 190, 222);

    private static final Color TEAL_COLOR =
            new Color(75, 151, 255);

    private static final Color BORDER_COLOR =
            new Color(56, 88, 139, 100);

    private static final Color GREEN_TINT =
            new Color(16, 45, 85);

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

        topBar.setBackground(PANEL_COLOR);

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
        moduleTabs.setUI(new DarkTabbedPaneUI());
        moduleTabs.setFont(moduleTabs.getFont().deriveFont(Font.BOLD, 12f));
        moduleTabs.setBackground(PAGE_BACKGROUND);
        moduleTabs.setForeground(TEXT_COLOR);
        moduleTabs.setOpaque(true);
        moduleTabs.setBorder(BorderFactory.createEmptyBorder());
        moduleTabs.putClientProperty("JTabbedPane.focus", new Color(0, 0, 0, 0));

        moduleTabs.addTab("Lapangan", createLapanganTab());
        moduleTabs.addTab("Pelanggan", new PelangganPanel(api));
        moduleTabs.addTab("Pembayaran", new PembayaranPanel(api));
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

        card.setBackground(PANEL_COLOR);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                new RoundedLineBorder(BORDER_COLOR, 16, 1),
                BorderFactory.createEmptyBorder(
                    14, 18, 13, 18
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
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(PANEL_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedLineBorder(BORDER_COLOR, 18, 1),
                BorderFactory.createEmptyBorder(20, 22, 16, 22)));

        JPanel title = new JPanel(new BorderLayout(0, 5));
        title.setOpaque(false);
        title.add(makeLabel("Data lapangan", 16, TEXT_COLOR, Font.BOLD), BorderLayout.NORTH);
        title.add(makeLabel("Kelola informasi, tarif, dan status lapangan.",
                12, MUTED_COLOR, Font.PLAIN), BorderLayout.CENTER);
        card.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(createToolbar(), BorderLayout.NORTH);

        JScrollPane tableScroll = new JScrollPane(lapanganTable);
        tableScroll.setBorder(new RoundedLineBorder(BORDER_COLOR, 12, 1));
        tableScroll.setBackground(TABLE_COLOR);
        tableScroll.getViewport().setBackground(TABLE_COLOR);
        tableScroll.getViewport().setOpaque(true);
        tableScroll.setViewportBorder(null);
        tableScroll.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        tableScroll.getVerticalScrollBar().setPreferredSize(new Dimension(9, 0));
        tableScroll.getVerticalScrollBar().setBackground(TABLE_COLOR);
        tableScroll.getVerticalScrollBar().setBorder(BorderFactory.createEmptyBorder());
        tableScroll.getHorizontalScrollBar().setUI(new DarkScrollBarUI());
        tableScroll.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 9));
        tableScroll.getHorizontalScrollBar().setBackground(TABLE_COLOR);
        tableScroll.getHorizontalScrollBar().setBorder(BorderFactory.createEmptyBorder());
        tableScroll.setCorner(JScrollPane.LOWER_RIGHT_CORNER, new JPanel() {{
            setBackground(TABLE_COLOR);
            setOpaque(true);
        }});
        center.add(tableScroll, BorderLayout.CENTER);
        card.add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(5, 2, 0, 2));
        footer.add(tableCount, BorderLayout.WEST);
        footer.add(requestStatus, BorderLayout.EAST);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    // ==========================================
    // TOOLBAR
    // ==========================================

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new GridBagLayout());
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(4, 0, 8, 0));

        searchField.setToolTipText("Cari kode atau nama lapangan");
        searchField.setPreferredSize(new Dimension(260, 42));
        searchField.setMinimumSize(new Dimension(150, 42));
        searchField.setBackground(INPUT_COLOR);
        searchField.setForeground(TEXT_COLOR);
        searchField.setCaretColor(Color.WHITE);
        searchField.setFont(searchField.getFont().deriveFont(13f));
        searchField.setBorder(new RoundedLineBorder(BORDER_COLOR, 12, 1,
                BorderFactory.createEmptyBorder(0, 14, 0, 14)));

        typeFilter.setUI(new DarkComboBoxUI());
        typeFilter.setPreferredSize(new Dimension(150, 42));
        typeFilter.setBackground(INPUT_COLOR);
        typeFilter.setForeground(TEXT_COLOR);
        typeFilter.setFont(typeFilter.getFont().deriveFont(12f));
        typeFilter.setOpaque(true);
        typeFilter.setFocusable(false);
        typeFilter.setBorder(new RoundedLineBorder(BORDER_COLOR, 10, 1,
                BorderFactory.createEmptyBorder(0, 4, 0, 4)));
        typeFilter.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setOpaque(true);
                setBackground(selected ? BLUE_COLOR : INPUT_COLOR);
                setForeground(TEXT_COLOR);
                setFont(typeFilter.getFont());
                setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
                return this;
            }
        });

        stylePrimaryButton(addButton);
        styleSecondaryButton(deleteButton);
        addButton.setPreferredSize(new Dimension(164, 42));
        deleteButton.setPreferredSize(new Dimension(100, 42));

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 0, 10);
        c.gridx = 0;
        c.weightx = 1;
        toolbar.add(searchField, c);
        c.gridx = 1;
        c.weightx = 0;
        toolbar.add(typeFilter, c);
        c.gridx = 2;
        toolbar.add(addButton, c);
        c.gridx = 3;
        c.insets = new Insets(0, 0, 0, 0);
        toolbar.add(deleteButton, c);
        return toolbar;
    }

    // ==========================================
    // TABLE CONFIGURATION
    // ==========================================

    private void configureTable() {
        lapanganTable.setRowHeight(50);
        lapanganTable.setBackground(TABLE_COLOR);
        lapanganTable.setShowGrid(false);
        lapanganTable.setIntercellSpacing(new Dimension(0, 0));
        lapanganTable.setFillsViewportHeight(true);
        lapanganTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lapanganTable.setFont(lapanganTable.getFont().deriveFont(12f));
        lapanganTable.setForeground(TEXT_COLOR);
        lapanganTable.setSelectionBackground(new Color(31, 70, 126));
        lapanganTable.setSelectionForeground(Color.WHITE);
        lapanganTable.setRowMargin(0);
        lapanganTable.setOpaque(true);

        JTableHeader header = lapanganTable.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 42));
        header.setFont(header.getFont().deriveFont(Font.BOLD, 10f));
        header.setForeground(MUTED_COLOR);
        header.setBackground(new Color(17, 42, 83));
        header.setOpaque(true);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, selected, focus, row, column);
                label.setOpaque(true);
                label.setBackground(new Color(17, 42, 83));
                label.setForeground(MUTED_COLOR);
                label.setFont(label.getFont().deriveFont(Font.BOLD, 10f));
                // Pusatkan teks header saja; renderer isi tabel dan lebar kolom
                // tetap seperti semula sehingga posisi data dan tombol Edit tidak bergeser.
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setVerticalAlignment(SwingConstants.CENTER);
                label.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return label;
            }
        });

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(table, value, selected, focus, row, column);
                setOpaque(true);
                setBackground(selected ? table.getSelectionBackground()
                        : (row % 2 == 0 ? TABLE_COLOR : new Color(11, 30, 63)));
                setForeground(TEXT_COLOR);
                setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 10));
                return this;
            }
        };
        for (int column = 0; column < lapanganTable.getColumnCount(); column++) {
            lapanganTable.getColumnModel().getColumn(column).setCellRenderer(renderer);
        }
        lapanganTable.getColumnModel().getColumn(ACTION_COLUMN)
                .setCellRenderer(new ActionRenderer());
        lapanganTable.getColumnModel().getColumn(0).setPreferredWidth(95);
        lapanganTable.getColumnModel().getColumn(1).setPreferredWidth(210);
        lapanganTable.getColumnModel().getColumn(2).setPreferredWidth(135);
        lapanganTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        lapanganTable.getColumnModel().getColumn(4).setPreferredWidth(130);
        lapanganTable.getColumnModel().getColumn(ACTION_COLUMN).setPreferredWidth(90);
        lapanganTable.getColumnModel().getColumn(ACTION_COLUMN).setMaxWidth(100);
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

    private static void stylePrimaryButton(JButton button) {
        button.setUI(new BasicButtonUI());
        button.setBackground(BLUE_COLOR);
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 12f));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(new RoundedLineBorder(BLUE_COLOR, 12, 1,
                BorderFactory.createEmptyBorder(0, 14, 0, 14)));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }

    private static void styleSecondaryButton(JButton button) {
        button.setUI(new BasicButtonUI());
        button.setBackground(new Color(21, 45, 82));
        button.setForeground(TEXT_COLOR);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 12f));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(new RoundedLineBorder(BORDER_COLOR, 12, 1,
                BorderFactory.createEmptyBorder(0, 14, 0, 14)));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }

    // UI tab khusus agar Swing Look & Feel tidak menggambar bidang putih.
    private static final class DarkTabbedPaneUI extends BasicTabbedPaneUI {
        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabAreaInsets = new Insets(0, 0, 0, 0);
            contentBorderInsets = new Insets(0, 0, 0, 0);
            tabInsets = new Insets(0, 18, 0, 18);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
        }

        @Override
        protected void paintTabBackground(Graphics g, int placement, int index,
                int x, int y, int w, int h, boolean selected) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(selected ? BLUE_COLOR : PAGE_BACKGROUND);
            g2.fillRoundRect(x, y + 2, w, h - 2, 10, 10);
            g2.dispose();
        }

        @Override
        protected void paintTabBorder(Graphics g, int placement, int index,
                int x, int y, int w, int h, boolean selected) {
            // Sengaja tanpa border bawaan yang berwarna putih.
        }

        @Override
        protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
            // Hilangkan garis kotak putih di sekeliling area tab.
        }
    }

    // Combo box gelap, termasuk tombol panah di sisi kanan.
    private static final class DarkComboBoxUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton arrow = new JButton("▾");
            arrow.setForeground(MUTED_COLOR);
            arrow.setBackground(INPUT_COLOR);
            arrow.setOpaque(true);
            arrow.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 10));
            arrow.setFocusPainted(false);
            arrow.setContentAreaFilled(true);
            arrow.setUI(new BasicButtonUI());
            arrow.setBorder(BorderFactory.createEmptyBorder());
            arrow.setFocusPainted(false);
            arrow.setFocusable(false);
            return arrow;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, java.awt.Rectangle bounds,
                boolean hasFocus) {
            g.setColor(INPUT_COLOR);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            comboBox.setBackground(INPUT_COLOR);
            comboBox.setForeground(TEXT_COLOR);
        }
    }

    // Scrollbar custom agar track dan thumb tidak memakai warna putih bawaan LAF.
    private static final class DarkScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(55, 91, 145);
            thumbDarkShadowColor = thumbColor;
            thumbHighlightColor = thumbColor;
            thumbLightShadowColor = thumbColor;
            trackColor = TABLE_COLOR;
            trackHighlightColor = TABLE_COLOR;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return emptyButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return emptyButton();
        }

        private JButton emptyButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            button.setBorder(BorderFactory.createEmptyBorder());
            button.setFocusable(false);
            button.setOpaque(false);
            button.setContentAreaFilled(false);
            return button;
        }

        @Override
        protected void paintTrack(Graphics g, javax.swing.JComponent c,
                java.awt.Rectangle trackBounds) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(TABLE_COLOR);
            g2.fillRect(trackBounds.x, trackBounds.y,
                    trackBounds.width, trackBounds.height);
            g2.dispose();
        }

        @Override
        protected void paintThumb(Graphics g, javax.swing.JComponent c,
                java.awt.Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(55, 91, 145));
            int arc = Math.min(8, Math.min(thumbBounds.width, thumbBounds.height));
            g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2,
                    Math.max(1, thumbBounds.width - 4),
                    Math.max(1, thumbBounds.height - 4), arc, arc);
            g2.dispose();
        }
    }

    private static final class RoundedLineBorder extends AbstractBorder {
        private final Color color;
        private final int radius;
        private final int thickness;
        private final javax.swing.border.Border inner;

        RoundedLineBorder(Color color, int radius, int thickness,
                javax.swing.border.Border inner) {
            this.color = color;
            this.radius = radius;
            this.thickness = thickness;
            this.inner = inner;
        }

        RoundedLineBorder(Color color, int radius, int thickness) {
            this(color, radius, thickness, null);
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
            if (inner != null) inner.paintBorder(c, g, x + 1, y + 1, width - 2, height - 2);
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return inner == null ? new Insets(thickness, thickness, thickness, thickness)
                    : inner.getBorderInsets(c);
        }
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

            setForeground(new Color(111, 168, 255));

            setBackground(
                selected
                ? table.getSelectionBackground()
                : TABLE_COLOR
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
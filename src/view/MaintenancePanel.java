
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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

import api.MaintenanceApiClient;
import controller.MaintenanceController;
import model.Lapangan;
import model.Maintenance;
import view.dialog.MaintenanceDialog;

public class MaintenancePanel extends JPanel {

    private static final Color PAGE_BACKGROUND = new Color(8, 20, 45);
    private static final Color CARD_BACKGROUND = new Color(15, 35, 72);
    private static final Color FIELD_BACKGROUND = new Color(10, 27, 58);
    private static final Color TEXT_COLOR = new Color(232, 240, 252);
    private static final Color MUTED_COLOR = new Color(153, 174, 205);
    private static final Color TEAL_COLOR = new Color(37, 145, 255);
    private static final Color BORDER_COLOR = new Color(42, 68, 112);

    private final MaintenanceScheduleModel scheduleModel =
            new MaintenanceScheduleModel();

    private final JTable scheduleTable = new JTable(scheduleModel);
    private final JComboBox<Lapangan> courtField = new JComboBox<>();

    private final JComboBox<PriorityOption> priorityField =
            new JComboBox<>(new PriorityOption[]{
                new PriorityOption(1, "Rendah"),
                new PriorityOption(2, "Sedang"),
                new PriorityOption(3, "Tinggi")
            });

    private final JComboBox<String> statusField =
            new JComboBox<>(new String[]{
                "Dijadwalkan", "Proses", "Selesai"
            });

    private final JTextField activityField = new JTextField();
    private final JTextField startDateField = new JTextField();
    private final JTextField adminIdField = new JTextField();
    private final JTextField costField = new JTextField("0");
    private final JTextField notesField = new JTextField();

    private final JLabel formMessage = new JLabel(" ");
    private final JLabel activeValue = new JLabel("0");
    private final JLabel completedValue = new JLabel("0");
    private final JLabel operationalValue = new JLabel("3 / 4");
    private final JLabel activeDetail =
            new JLabel("Tidak ada maintenance aktif");
    private final JLabel completedDetail =
            new JLabel("Lapangan kembali siap");
    private final JLabel blockNotice = new JLabel(" ");
    private final JLabel scheduleCount =
            new JLabel("Menampilkan 0 kegiatan pada jadwal maintenance.");

    private final JButton saveButton = new JButton("Simpan jadwal");
    private final JButton refreshButton = new JButton("Muat ulang");
    private final JButton editButton = new JButton("Edit");
    private final JButton deleteButton = new JButton("Hapus");

    private int operationalCourts = 3;
    private int totalCourts = 4;

    private Consumer<Maintenance> saveHandler;
    private final MaintenanceController controller;

    public MaintenancePanel() {
        this(new MaintenanceController(new MaintenanceApiClient()));
    }

    public MaintenancePanel(MaintenanceController controller) {

        this.controller = controller;

        setLayout(new BorderLayout());
        setBackground(PAGE_BACKGROUND);

        add(createTopBar(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);

        updateSummary();
        styleScheduleTable();

        courtField.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean selected,
                    boolean focused) {

                String label = value instanceof Lapangan lapangan
                        ? lapangan.getNamaLapangan()
                        : "Pilih lapangan";

                return super.getListCellRendererComponent(
                        list, label, index, selected, focused
                );
            }
        });

        if (controller != null) {
            saveHandler = this::saveMaintenance;

            refreshButton.addActionListener(
                    event -> refreshData()
            );

            editButton.addActionListener(
                    event -> editSelectedMaintenance()
            );

            deleteButton.addActionListener(
                    event -> deleteSelectedMaintenance()
            );

        }

        editButton.setEnabled(false);
        deleteButton.setEnabled(false);

        initialize();
    }
    private JPanel createTopBar() {

        JPanel topBar = new JPanel(new BorderLayout());

        topBar.setBackground(new Color(10, 25, 54));

        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                        0, 0, 1, 0, BORDER_COLOR
                ),
                BorderFactory.createEmptyBorder(
                        16, 26, 16, 26
                )
        ));

        JLabel breadcrumb = makeLabel(
                "Operasional   /   Maintenance",
                12, MUTED_COLOR, Font.PLAIN
        );

        JLabel date = makeLabel(
                LocalDate.now().format(
                        DateTimeFormatter.ofPattern(
                                "EEEE, d MMMM yyyy",
                                Locale.forLanguageTag("id-ID")
                        )
                ),
                12, MUTED_COLOR, Font.PLAIN
        );

        topBar.add(breadcrumb, BorderLayout.WEST);
        topBar.add(date, BorderLayout.EAST);

        return topBar;
    }

    private JPanel createContent() {

        JPanel content = new JPanel(
                new BorderLayout(0, 16)
        );

        content.setBackground(PAGE_BACKGROUND);

        content.setBorder(
                BorderFactory.createEmptyBorder(
                        24, 26, 24, 26
                )
        );

        content.add(
                createTitleAndSummary(),
                BorderLayout.NORTH
        );

        content.add(
                createWorkArea(),
                BorderLayout.CENTER
        );

        return content;
    }

    private JPanel createTitleAndSummary() {

        JPanel section = new JPanel(
                new BorderLayout(0, 18)
        );

        section.setOpaque(false);

        JPanel title = new JPanel(
                new BorderLayout(0, 4)
        );

        title.setOpaque(false);

        title.add(
                makeLabel(
                        "Maintenance",
                        24,
                        TEXT_COLOR,
                        Font.BOLD
                ),
                BorderLayout.NORTH
        );

        title.add(
                makeLabel(
                        "Jaga kondisi lapangan agar selalu siap digunakan.",
                        13,
                        MUTED_COLOR,
                        Font.PLAIN
                ),
                BorderLayout.CENTER
        );

        section.add(title, BorderLayout.NORTH);

        JPanel summary = new JPanel(
                new GridBagLayout()
        );

        summary.setOpaque(false);
        summary.setPreferredSize(new Dimension(0, 108));

        addSummaryCard(
                summary, 0,
                "Sedang dikerjakan",
                activeValue,
                activeDetail
        );

        addSummaryCard(
                summary, 1,
                "Selesai bulan ini",
                completedValue,
                completedDetail
        );

        addSummaryCard(
                summary, 2,
                "Lapangan operasional",
                operationalValue,
                makeLabel(
                        "Booking tetap berjalan",
                        11,
                        TEAL_COLOR,
                        Font.PLAIN
                )
        );

        section.add(summary, BorderLayout.CENTER);

        return section;
    }

    private void addSummaryCard(
            JPanel parent,
            int column,
            String heading,
            JLabel value,
            JLabel detail) {

        JPanel card = createCard();

        card.setLayout(new BorderLayout(0, 8));

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(
                        14, 16, 12, 16
                )
        ));

        card.add(
                makeLabel(
                        heading,
                        11,
                        MUTED_COLOR,
                        Font.PLAIN
                ),
                BorderLayout.NORTH
        );

        JPanel values = new JPanel(
                new BorderLayout(0, 5)
        );

        values.setOpaque(false);

        value.setFont(
                value.getFont().deriveFont(
                        Font.BOLD, 21f
                )
        );

        value.setForeground(TEXT_COLOR);

        values.add(value, BorderLayout.NORTH);

        detail.setFont(
                detail.getFont().deriveFont(11f)
        );

        detail.setForeground(MUTED_COLOR);

        values.add(detail, BorderLayout.CENTER);

        card.add(values, BorderLayout.CENTER);

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridx = column;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.BOTH;

        constraints.insets = new Insets(
                0,
                column == 0 ? 0 : 7,
                0,
                column == 2 ? 0 : 7
        );

        parent.add(card, constraints);
    }

    private JPanel createWorkArea() {

        JPanel workArea = new JPanel(
                new GridBagLayout()
        );

        workArea.setOpaque(false);

        JPanel scheduleCard = createScheduleCard();

        GridBagConstraints scheduleConstraints =
                new GridBagConstraints();

        scheduleConstraints.gridx = 0;
        scheduleConstraints.gridy = 0;
        scheduleConstraints.weightx = 1;
        scheduleConstraints.weighty = 1;
        scheduleConstraints.fill = GridBagConstraints.BOTH;
        scheduleConstraints.insets = new Insets(0, 0, 0, 7);

        workArea.add(
                scheduleCard,
                scheduleConstraints
        );

        JPanel formCard = createFormCard();

        JScrollPane formScroll = new JScrollPane(formCard);

        formScroll.setBorder(
                BorderFactory.createEmptyBorder()
        );

        formScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        formScroll.getViewport().setBackground(CARD_BACKGROUND);
        formScroll.setBackground(CARD_BACKGROUND);

        formScroll.getVerticalScrollBar().setUnitIncrement(14);

        formScroll.getVerticalScrollBar().setPreferredSize(
                new Dimension(6, 0)
        );

        GridBagConstraints formConstraints =
                new GridBagConstraints();

        formConstraints.gridx = 1;
        formConstraints.gridy = 0;
        formConstraints.weightx = 0.42;
        formConstraints.weighty = 1;
        formConstraints.fill = GridBagConstraints.BOTH;
        formConstraints.insets = new Insets(0, 7, 0, 0);

        workArea.add(
                formScroll,
                formConstraints
        );

        return workArea;
    }

    private JPanel createScheduleCard() {

        JPanel card = createCard();

        card.setLayout(
                new BorderLayout(0, 12)
        );

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(
                        16, 16, 14, 16
                )
        ));

        JPanel heading = new JPanel(
                new BorderLayout(0, 5)
        );

        heading.setOpaque(false);

        JPanel headingText = new JPanel(
                new BorderLayout(0, 5)
        );

        headingText.setOpaque(false);

        headingText.add(
                makeLabel(
                        "Jadwal maintenance",
                        15,
                        TEXT_COLOR,
                        Font.BOLD
                ),
                BorderLayout.NORTH
        );

        headingText.add(
                makeLabel(
                        "Pantau perawatan dan perbaikan lapangan.",
                        11,
                        MUTED_COLOR,
                        Font.PLAIN
                ),
                BorderLayout.CENTER
        );

        refreshButton.setFocusPainted(false);

        heading.add(
                headingText,
                BorderLayout.CENTER
        );

        JPanel actions = new JPanel();

        actions.setOpaque(false);

        styleActionButton(editButton);
        styleActionButton(deleteButton);
        styleActionButton(refreshButton);

        actions.add(editButton);
        actions.add(deleteButton);
        actions.add(refreshButton);

        heading.add(actions, BorderLayout.EAST);

        card.add(heading, BorderLayout.NORTH);

        JScrollPane tableScroll = new JScrollPane(scheduleTable);

        tableScroll.setBorder(
                BorderFactory.createEmptyBorder()
        );

        tableScroll.getViewport().setBackground(CARD_BACKGROUND);

        card.add(
                tableScroll,
                BorderLayout.CENTER
        );

        JPanel footer = new JPanel(
                new BorderLayout(0, 10)
        );

        footer.setOpaque(false);

        blockNotice.setOpaque(true);
        blockNotice.setBackground(new Color(31, 53, 88));
        blockNotice.setForeground(new Color(180, 205, 245));

        blockNotice.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 11, 10, 11
                )
        );

        blockNotice.setFont(
                blockNotice.getFont().deriveFont(11f)
        );

        footer.add(blockNotice, BorderLayout.NORTH);

        scheduleCount.setFont(
                scheduleCount.getFont().deriveFont(11f)
        );

        scheduleCount.setForeground(MUTED_COLOR);

        footer.add(
                scheduleCount,
                BorderLayout.SOUTH
        );

        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createFormCard() {

        JPanel card = createCard();

        card.setLayout(new GridBagLayout());

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(
                        16, 16, 14, 16
                )
        ));

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridx = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.NORTHWEST;
        constraints.insets = new Insets(0, 0, 10, 0);

        int row = 0;

        addFormComponent(
                card, constraints, row++,
                makeLabel(
                        "Tambah maintenance",
                        15, TEXT_COLOR, Font.BOLD
                )
        );

        addFormComponent(
                card, constraints, row++,
                makeLabel(
                        "Jadwalkan perawatan lapangan.",
                        11, MUTED_COLOR, Font.PLAIN
                )
        );

        addFormComponent(
                card, constraints, row++,
                makeFieldGroup("Lapangan", courtField)
        );

        addFormComponent(
                card, constraints, row++,
                makeFieldGroup("Kegiatan", activityField)
        );

        addFormComponent(
                card, constraints, row++,
                makeFieldGroup("Prioritas", priorityField)
        );

        addFormComponent(
                card, constraints, row++,
                makeFieldGroup("Tanggal maintenance", startDateField)
        );

        addFormComponent(
                card, constraints, row++,
                makeFieldGroup("ID Admin", adminIdField)
        );

        addFormComponent(
                card, constraints, row++,
                makeFieldGroup("Biaya", costField)
        );

        addFormComponent(
                card, constraints, row++,
                makeFieldGroup("Status", statusField)
        );

        addFormComponent(
                card, constraints, row++,
                makeFieldGroup("Catatan", notesField)
        );

        saveButton.setBackground(TEAL_COLOR);
        saveButton.setForeground(Color.WHITE);

        saveButton.setFont(
                saveButton.getFont().deriveFont(
                        Font.BOLD, 12f
                )
        );

        saveButton.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 12, 10, 12
                )
        );

        saveButton.setFocusPainted(false);

        saveButton.addActionListener(
                event -> submitMaintenance()
        );

        addFormComponent(
                card, constraints, row++,
                saveButton
        );

        formMessage.setFont(
                formMessage.getFont().deriveFont(11f)
        );

        formMessage.setForeground(
                new Color(255, 170, 140)
        );

        constraints.gridy = row;
        constraints.weighty = 1;

        card.add(formMessage, constraints);

        return card;
    }

    private JPanel makeFieldGroup(
            String label,
            Component field) {

        JPanel group = new JPanel(
                new BorderLayout(0, 5)
        );

        group.setOpaque(false);

        group.add(
                makeLabel(
                        label,
                        11,
                        MUTED_COLOR,
                        Font.PLAIN
                ),
                BorderLayout.NORTH
        );

        styleField(field);

        group.add(
                field,
                BorderLayout.CENTER
        );

        return group;
    }

    private void addFormComponent(
            JPanel parent,
            GridBagConstraints constraints,
            int row,
            Component component) {

        constraints.gridy = row;

        parent.add(
                component,
                (GridBagConstraints) constraints.clone()
        );
    }

    private void styleField(Component field) {

        field.setFont(
                field.getFont().deriveFont(12f)
        );

        field.setForeground(TEXT_COLOR);
        field.setPreferredSize(new Dimension(0, 36));

        if (field instanceof javax.swing.JComponent swingComponent) {

            swingComponent.setBackground(FIELD_BACKGROUND);

            swingComponent.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(
                                    BORDER_COLOR
                            ),
                            BorderFactory.createEmptyBorder(
                                    5, 9, 5, 9
                            )
                    )
            );
        }

        if (field instanceof JTextField textField
                && textField == startDateField) {

            textField.setToolTipText(
                    "Format tanggal: dd/MM/yyyy"
            );
        }

        if (field instanceof JTextField textField
                && textField == adminIdField) {

            textField.setToolTipText(
                    "Masukkan ID admin yang terdaftar"
            );
        }

        if (field instanceof JTextField textField
                && textField == costField) {

            textField.setToolTipText(
                    "Isi angka biaya, gunakan 0 jika tidak ada biaya"
            );
        }
    }

    private void styleScheduleTable() {

        scheduleTable.setRowHeight(42);
        scheduleTable.setShowGrid(false);
        scheduleTable.setIntercellSpacing(new Dimension(0, 0));
        scheduleTable.setFillsViewportHeight(true);

        scheduleTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        scheduleTable.setFont(
                scheduleTable.getFont().deriveFont(12f)
        );

        scheduleTable.setForeground(TEXT_COLOR);
        scheduleTable.setBackground(CARD_BACKGROUND);

        scheduleTable.setSelectionBackground(
                new Color(35, 82, 145)
        );

        scheduleTable.setSelectionForeground(Color.WHITE);

        JTableHeader header = scheduleTable.getTableHeader();

        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 38));

        header.setFont(
                header.getFont().deriveFont(Font.BOLD, 10f)
        );

        header.setForeground(MUTED_COLOR);
        header.setBackground(new Color(24, 53, 99));
        header.setBorder(BorderFactory.createEmptyBorder());

        DefaultTableCellRenderer renderer =
                new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean selected,
                    boolean focused,
                    int row,
                    int column) {

                Component component =
                        super.getTableCellRendererComponent(
                                table, value, selected,
                                focused, row, column
                        );

                setBorder(
                        BorderFactory.createEmptyBorder(
                                0, 10, 0, 10
                        )
                );

                setForeground(
                        selected ? Color.WHITE : TEXT_COLOR
                );

                setBackground(
                        selected
                                ? new Color(35, 82, 145)
                                : CARD_BACKGROUND
                );

                setFont(
                        table.getFont().deriveFont(12f)
                );

                return component;
            }
        };

        for (int column = 0;
                column < scheduleTable.getColumnCount();
                column++) {

            scheduleTable.getColumnModel()
                    .getColumn(column)
                    .setCellRenderer(renderer);
        }

        scheduleTable.getSelectionModel()
                .addListSelectionListener(event -> {

            if (!event.getValueIsAdjusting()) {

                boolean selected =
                        controller != null
                        && scheduleTable.getSelectedRow() >= 0;

                editButton.setEnabled(selected);
                deleteButton.setEnabled(selected);
            }
        });
    }

    private void submitMaintenance() {

        Lapangan court =
                (Lapangan) courtField.getSelectedItem();

        PriorityOption priority =
                (PriorityOption) priorityField.getSelectedItem();

        String activity = activityField.getText().trim();
        String startDate = startDateField.getText().trim();
        String adminId = adminIdField.getText().trim();

        if (court == null || priority == null
                || activity.isEmpty()
                || startDate.isEmpty()
                || adminId.isEmpty()) {

            formMessage.setText(
                    "Isi lapangan, prioritas, kegiatan, tanggal, dan ID admin."
            );

            return;
        }

        LocalDate parsedStartDate;
        int parsedAdminId;
        BigDecimal parsedCost;

        try {

            DateTimeFormatter dateFormat =
                    DateTimeFormatter.ofPattern("dd/MM/uuuu");

            parsedStartDate = LocalDate.parse(
                    startDate,
                    dateFormat
            );

            parsedAdminId = Integer.parseInt(adminId);

            parsedCost = new BigDecimal(
                    costField.getText().trim()
            );

        } catch (java.time.DateTimeException exception) {

            formMessage.setText(
                    "Gunakan format tanggal dd/MM/yyyy."
            );

            return;

        } catch (NumberFormatException exception) {

            formMessage.setText(
                    "ID admin dan biaya harus berupa angka yang valid."
            );

            return;
        }

        if (saveHandler == null) {

            formMessage.setText(
                    "Panel belum terhubung ke layanan penyimpanan."
            );

            return;
        }

        Maintenance maintenance = new Maintenance();

        maintenance.setIdLapangan(court.getId());
        maintenance.setIdPrioritas(priority.id());
        maintenance.setIdAdmin(parsedAdminId);
        maintenance.setBiaya(parsedCost);

        maintenance.setNamaLapangan(
                court.getNamaLapangan()
        );

        maintenance.setNamaPrioritas(priority.name());
        maintenance.setNamaAdmin(adminId);

        maintenance.setDeskripsi(
                activity
                + (notesField.getText().isBlank()
                ? ""
                : " - " + notesField.getText().trim())
        );

        maintenance.setTanggalMaintenance(
                parsedStartDate.format(
                        DateTimeFormatter.ISO_LOCAL_DATE
                )
        );

        maintenance.setStatus(
                (String) statusField.getSelectedItem()
        );

        formMessage.setText(" ");

        saveHandler.accept(maintenance);
    }

    private void refreshData() {

        if (controller == null) {
            return;
        }

        refreshButton.setEnabled(false);

        scheduleCount.setText(
                "Memuat data maintenance..."
        );

        controller.loadAll(
                this::setMaintenanceList,
                exception -> {
                    scheduleCount.setText(
                            "Gagal memuat data maintenance"
                    );
                    showError(exception);
                }
        );

        controller.loadLapangan(
                this::setLapanganList,
                exception -> {
                    formMessage.setText(
                            "Gagal memuat daftar lapangan"
                    );
                    showError(exception);
                    refreshButton.setEnabled(true);
                }
        );
    }

        public void initialize() {
                refreshData();
        }

    private void saveMaintenance(Maintenance maintenance) {

        saveButton.setEnabled(false);

        formMessage.setText("Menyimpan jadwal...");

        controller.create(
                maintenance,
                () -> {

                    saveButton.setEnabled(true);

                    formMessage.setText(
                            "Jadwal maintenance berhasil disimpan."
                    );

                    activityField.setText("");
                    startDateField.setText("");
                    adminIdField.setText("");
                    costField.setText("0");
                    notesField.setText("");

                    refreshData();
                },
                exception -> {

                    saveButton.setEnabled(true);
                    formMessage.setText(
                            exception.getMessage()
                    );
                }
        );
    }

    private void editSelectedMaintenance() {

        int selectedRow = scheduleTable.getSelectedRow();

        if (selectedRow < 0 || controller == null) {
            return;
        }

        Maintenance existing =
                scheduleModel.getMaintenanceAt(
                        scheduleTable.convertRowIndexToModel(
                                selectedRow
                        )
                );

        MaintenanceDialog dialog =
                new MaintenanceDialog(
                        getOwnerFrame(),
                        existing
                );

        dialog.getSaveButton().addActionListener(event -> {

            Maintenance updated;

            try {

                updated = dialog.getMaintenance();

            } catch (NumberFormatException exception) {

                formMessage.setText(
                        "ID lapangan, admin, dan biaya harus berupa angka yang valid."
                );

                return;
            }

            controller.update(
                    updated,
                    () -> {

                        dialog.dispose();

                        formMessage.setText(
                                "Data maintenance berhasil diperbarui."
                        );

                        refreshData();
                    },
                    this::showError
            );
        });

        dialog.setVisible(true);
    }

    private void deleteSelectedMaintenance() {

        int selectedRow = scheduleTable.getSelectedRow();

        if (selectedRow < 0 || controller == null) {
            return;
        }

        Maintenance selected =
                scheduleModel.getMaintenanceAt(
                        scheduleTable.convertRowIndexToModel(
                                selectedRow
                        )
                );

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Hapus jadwal maintenance untuk "
                        + selected.getNamaLapangan() + "?",
                "Konfirmasi hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        controller.delete(
                selected.getId(),
                () -> {

                    formMessage.setText(
                            "Jadwal maintenance berhasil dihapus."
                    );

                    refreshData();
                },
                this::showError
        );
    }

    private JFrame getOwnerFrame() {

        Window owner =
                SwingUtilities.getWindowAncestor(this);

        return owner instanceof JFrame
                ? (JFrame) owner
                : null;
    }

    private static void styleActionButton(JButton button) {

        button.setFont(
                button.getFont().deriveFont(11f)
        );

        button.setFocusPainted(false);
        button.setBackground(new Color(24, 53, 99));
        button.setForeground(TEXT_COLOR);

        button.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                BORDER_COLOR
                        ),
                        BorderFactory.createEmptyBorder(
                                7, 10, 7, 10
                        )
                )
        );
    }

    private void setLapanganList(List<Lapangan> lapanganList) {

        Lapangan selected =
                (Lapangan) courtField.getSelectedItem();

        courtField.removeAllItems();

        if (lapanganList != null) {

            for (Lapangan lapangan : lapanganList) {
                courtField.addItem(lapangan);
            }
        }

        if (selected != null) {

            for (int index = 0;
                    index < courtField.getItemCount();
                    index++) {

                if (courtField.getItemAt(index).getId()
                        == selected.getId()) {

                    courtField.setSelectedIndex(index);
                    break;
                }
            }
        }

        totalCourts =
                lapanganList == null ? 0 : lapanganList.size();

        operationalCourts =
                lapanganList == null
                ? 0
                : (int) lapanganList.stream()
                        .filter(lapangan ->
                                "Tersedia".equalsIgnoreCase(
                                        lapangan.getStatus()
                                )
                        )
                        .count();

        updateSummary();
        refreshButton.setEnabled(true);
    }

    private void showError(Exception exception) {

        String message =
                exception == null
                || exception.getMessage() == null
                ? "Terjadi kesalahan saat menghubungi server."
                : exception.getMessage();

        formMessage.setText(message);
    }

    private void updateSummary() {

        List<Maintenance> rows =
                scheduleModel.getMaintenanceList();

        long active = rows.stream()
                .filter(row ->
                        "Proses".equalsIgnoreCase(
                                row.getStatus()
                        )
                )
                .count();

        long completed = rows.stream()
                .filter(row ->
                        "Selesai".equalsIgnoreCase(
                                row.getStatus()
                        )
                )
                .count();

        activeValue.setText(Long.toString(active));
        completedValue.setText(Long.toString(completed));

        operationalValue.setText(
                operationalCourts + " / " + totalCourts
        );

        activeDetail.setText(
                rows.stream()
                        .filter(row ->
                                "Proses".equalsIgnoreCase(
                                        row.getStatus()
                                )
                        )
                        .map(Maintenance::getNamaLapangan)
                        .filter(name ->
                                name != null && !name.isBlank()
                        )
                        .findFirst()
                        .orElse("Tidak ada maintenance aktif")
        );

        blockNotice.setText(
                "Booking lapangan dibatasi selama maintenance berlangsung."
        );
    }

    private JPanel createCard() {

        JPanel card = new JPanel();

        card.setBackground(CARD_BACKGROUND);

        return card;
    }

    private JLabel makeLabel(
            String text,
            int size,
            Color color,
            int style) {

        JLabel label = new JLabel(text);

        label.setFont(
                label.getFont().deriveFont(
                        style, (float) size
                )
        );

        label.setForeground(color);

        return label;
    }

    public void setMaintenanceList(
            List<Maintenance> maintenanceList) {

        scheduleModel.setMaintenanceList(
                maintenanceList
        );

        scheduleCount.setText(
                "Menampilkan "
                + scheduleModel.getRowCount()
                + " kegiatan pada jadwal maintenance."
        );

        updateSummary();
    }

    public void setOperationalCourts(
            int operational,
            int total) {

        operationalCourts = operational;
        totalCourts = total;

        updateSummary();
    }

    public void setSaveHandler(
            Consumer<Maintenance> saveHandler) {

        this.saveHandler = saveHandler;
    }

    public JTable getScheduleTable() {
        return scheduleTable;
    }

    public JComboBox<Lapangan> getCourtField() {
        return courtField;
    }

    public JTextField getActivityField() {
        return activityField;
    }

    public JTextField getStartDateField() {
        return startDateField;
    }

    public JTextField getStaffField() {
        return adminIdField;
    }

    public JTextField getNotesField() {
        return notesField;
    }

    private static final class PriorityOption {

        private final int id;
        private final String name;

        private PriorityOption(int id, String name) {
            this.id = id;
            this.name = name;
        }

        private int id() {
            return id;
        }

        private String name() {
            return name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private static final class MaintenanceScheduleModel
            extends AbstractTableModel {

        private final String[] columns = {
            "LAPANGAN",
            "KEGIATAN",
            "TANGGAL",
            "STATUS"
        };

        private List<Maintenance> maintenanceList =
                new ArrayList<>();

        public void setMaintenanceList(
                List<Maintenance> maintenanceList) {

            this.maintenanceList =
                    maintenanceList == null
                    ? new ArrayList<>()
                    : new ArrayList<>(maintenanceList);

            fireTableDataChanged();
        }

        public List<Maintenance> getMaintenanceList() {
            return maintenanceList;
        }

        public Maintenance getMaintenanceAt(int rowIndex) {
            return maintenanceList.get(rowIndex);
        }

        @Override
        public int getRowCount() {
            return maintenanceList.size();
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
        public Object getValueAt(
                int rowIndex,
                int columnIndex) {

            Maintenance maintenance =
                    maintenanceList.get(rowIndex);

            return switch (columnIndex) {
                case 0 -> maintenance.getNamaLapangan();
                case 1 -> maintenance.getDeskripsi();
                case 2 -> maintenance.getTanggalMaintenance();
                case 3 -> maintenance.getStatus();
                default -> "";
            };
        }
    }
}
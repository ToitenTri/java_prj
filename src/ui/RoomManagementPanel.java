package ui;

import Model.PHONG;
import Model.UserSession;
import ui.Theme.GradientButton;
import ui.Theme.RoundedCardPanel;
import ui.Theme.RoundedTextField;
import ui.Theme.StatCard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Giao diá»‡n Quáº£n lÃ½ phÃ²ng Ä‘á»“ng bá»™ Design System KTX UTT.
 * Khá»›p hoÃ n toÃ n vá»›i báº£ng PHONG (chá»‰ dÃ¹ng 2 tráº¡ng thÃ¡i chuáº©n SQL: 'CÃ²n chá»—' / 'Háº¿t chá»—').
 */
public class RoomManagementPanel extends JPanel {
    private final DormDataStore store = DormDataStore.getInstance();
    private final boolean canEdit;

    private RoundedTextField searchField;
    private JComboBox<String> areaFilter;
    private JComboBox<String> typeFilter;
    private JComboBox<String> statusFilter;
    private DefaultTableModel tableModel;
    private JTable roomTable;
    private JLabel pageLabel;
    private int currentPage = 1;
    private static final int PAGE_SIZE = 6;

    private StatCard totalCard;
    private StatCard availableCard;
    private StatCard fullCard;
    private StatCard capacityCard;

    public RoomManagementPanel(UserSession session) {
        String role = session == null ? "ADMIN" : session.getRole();
        this.canEdit = "ADMIN".equalsIgnoreCase(role) || "QUANLY".equalsIgnoreCase(role);

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BLUSH_BG);

        add(createFilterBar(), BorderLayout.NORTH);
        add(createBody(), BorderLayout.CENTER);

        store.addChangeListener(this::refreshData);
        refreshData();
    }

    private JPanel createFilterBar() {
        RoundedCardPanel bar = new RoundedCardPanel(16, Theme.CARD_WHITE, Theme.WARM_PEACH);
        bar.setLayout(new BorderLayout(10, 0));
        bar.setBorder(new EmptyBorder(10, 14, 12, 14));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);

        searchField = new RoundedTextField("TÃ¬m mÃ£ phÃ²ng, tÃªn phÃ²ng...");
        searchField.setPreferredSize(new Dimension(180, 36));

        areaFilter = Theme.createComboBox(new String[]{"Táº¥t cáº£ khu", "Nam", "Ná»¯"});
        areaFilter.setPreferredSize(new Dimension(105, 36));

        typeFilter = Theme.createComboBox(new String[]{
                "Táº¥t cáº£ loáº¡i", "Dá»‹ch vá»¥ 4 ngÆ°á»i", "TiÃªu chuáº©n 6 ngÆ°á»i", "TiÃªu chuáº©n 8 ngÆ°á»i"
        });
        typeFilter.setPreferredSize(new Dimension(145, 36));

        statusFilter = Theme.createComboBox(new String[]{"Táº¥t cáº£ tráº¡ng thÃ¡i", "CÃ²n chá»—", "Háº¿t chá»—"});
        statusFilter.setPreferredSize(new Dimension(132, 36));

        left.add(searchField);
        left.add(areaFilter);
        left.add(typeFilter);
        left.add(statusFilter);

        GradientButton addBtn = new GradientButton("+ ThÃªm phÃ²ng", 12, 36, Theme.FONT_BUTTON_SM);
        addBtn.setPreferredSize(new Dimension(135, 36));
        addBtn.setEnabled(canEdit);
        if (!canEdit) {
            addBtn.setToolTipText("Chá»‰ vai trÃ² ADMIN hoáº·c QUANLY má»›i Ä‘Æ°á»£c thÃªm phÃ²ng.");
        }
        addBtn.addActionListener(e -> showRoomDialog(null));

        bar.add(left, BorderLayout.WEST);
        bar.add(addBtn, BorderLayout.EAST);

        Runnable onFilter = () -> {
            currentPage = 1;
            reloadTableRows();
        };
        Theme.attachLiveSearch(searchField, onFilter);
        areaFilter.addActionListener(e -> onFilter.run());
        typeFilter.addActionListener(e -> onFilter.run());
        statusFilter.addActionListener(e -> onFilter.run());

        return bar;
    }

    private JPanel createBody() {
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        stats.setPreferredSize(new Dimension(0, 92));

        totalCard = new StatCard("Tá»•ng sá»‘ phÃ²ng", "00", "TÃ²a nhÃ  A1 & A2", Theme.CORAL_PINK);
        availableCard = new StatCard("PhÃ²ng cÃ²n chá»—", "00", "Sáºµn sÃ ng xáº¿p sinh viÃªn", Theme.SUCCESS_GREEN);
        fullCard = new StatCard("PhÃ²ng háº¿t chá»—", "00", "ÄÃ£ Ä‘áº§y hoáº·c khÃ³a xáº¿p", Theme.ERROR_RED);
        capacityCard = new StatCard("Äang á»Ÿ / Tá»•ng chá»—", "0/0", "Há»£p Ä‘á»“ng Ä‘Ã£ duyá»‡t", Theme.APRICOT);

        stats.add(totalCard);
        stats.add(availableCard);
        stats.add(fullCard);
        stats.add(capacityCard);

        body.add(stats, BorderLayout.NORTH);
        body.add(createTableCard(), BorderLayout.CENTER);
        return body;
    }

    private JPanel createTableCard() {
        RoundedCardPanel card = new RoundedCardPanel(16, Theme.CARD_WHITE, Theme.WARM_PEACH);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        String[] columns = {"MÃ£ phÃ²ng", "TÃªn khu", "Giá»›i tÃ­nh", "Loáº¡i phÃ²ng", "Äang á»Ÿ / Sá»©c chá»©a", "ÄÆ¡n giÃ¡/thÃ¡ng", "Tráº¡ng thÃ¡i"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        roomTable = Theme.createStyledTable(tableModel, 6);
        Theme.centerColumns(roomTable, 0, 2, 4, 5);

        int[] widths = {85, 145, 70, 140, 115, 110, 100};
        for (int i = 0; i < widths.length; i++) {
            roomTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        card.add(Theme.createTableScrollPane(roomTable), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        JPanel pagination = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        pagination.setOpaque(false);
        JButton prevBtn = Theme.createSoftButton("<", Theme.BLUSH_BG, Theme.TEXT_PRIMARY);
        pageLabel = new JLabel("1 / 1");
        pageLabel.setFont(Theme.FONT_BUTTON_SM);
        pageLabel.setForeground(Theme.TEXT_PRIMARY);
        pageLabel.setBorder(new EmptyBorder(0, 6, 0, 6));
        JButton nextBtn = Theme.createSoftButton(">", Theme.BLUSH_BG, Theme.TEXT_PRIMARY);

        prevBtn.addActionListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                reloadTableRows();
            }
        });
        nextBtn.addActionListener(e -> {
            int pages = Math.max(1, (int) Math.ceil(getFilteredRooms().size() / (double) PAGE_SIZE));
            if (currentPage < pages) {
                currentPage++;
                reloadTableRows();
            }
        });
        pagination.add(prevBtn);
        pagination.add(pageLabel);
        pagination.add(nextBtn);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        actions.setOpaque(false);
        JButton viewBtn = Theme.createSoftButton("Xem chi tiáº¿t", Theme.BLUSH_BG, Theme.TEXT_PRIMARY);
        JButton editBtn = Theme.createSoftButton("Chá»‰nh sá»­a", Theme.SOFT_ROSE, Theme.TEXT_PRIMARY);
        JButton deleteBtn = Theme.createSoftButton("XÃ³a", Theme.PILL_RED_BG, Theme.PILL_RED_FG);

        editBtn.setEnabled(canEdit);
        deleteBtn.setEnabled(canEdit);
        if (!canEdit) {
            editBtn.setToolTipText("Chá»‰ vai trÃ² ADMIN hoáº·c QUANLY má»›i Ä‘Æ°á»£c sá»­a phÃ²ng.");
            deleteBtn.setToolTipText("Chá»‰ vai trÃ² ADMIN hoáº·c QUANLY má»›i Ä‘Æ°á»£c xÃ³a phÃ²ng.");
        }

        viewBtn.addActionListener(e -> showSelectedRoom());
        editBtn.addActionListener(e -> editSelectedRoom());
        deleteBtn.addActionListener(e -> deleteSelectedRoom());

        actions.add(viewBtn);
        actions.add(editBtn);
        actions.add(deleteBtn);

        footer.add(pagination, BorderLayout.WEST);
        footer.add(actions, BorderLayout.EAST);
        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    public void refreshData() {
        List<PHONG> all = store.getAllRooms();
        int available = 0, full = 0, occSum = 0, capSum = 0;
        for (PHONG p : all) {
            if ("CÃ²n chá»—".equals(p.getTinhTrangPhong())) available++;
            else full++;
            occSum += store.countOccupants(p.getMaPhong());
            capSum += p.getSucChua();
        }
        totalCard.setValue(String.format("%02d", all.size()));
        availableCard.setValue(String.format("%02d", available));
        fullCard.setValue(String.format("%02d", full));
        capacityCard.setValue(occSum + " / " + capSum);
        reloadTableRows();
    }

    private List<PHONG> getFilteredRooms() {
        List<PHONG> result = new ArrayList<>();
        String kw = searchField.getText().trim().toLowerCase();
        String area = (String) areaFilter.getSelectedItem();
        String type = (String) typeFilter.getSelectedItem();
        String status = (String) statusFilter.getSelectedItem();

        for (PHONG p : store.getAllRooms()) {
            boolean matchKw = kw.isEmpty()
                    || p.getMaPhong().toLowerCase().contains(kw)
                    || p.getTenPhong().toLowerCase().contains(kw)
                    || p.getTenKhu().toLowerCase().contains(kw);
            boolean matchArea = area == null || "Táº¥t cáº£ khu".equals(area) || area.equals(p.getGioiTinhKhu());
            boolean matchType = type == null || "Táº¥t cáº£ loáº¡i".equals(type) || type.equals(p.getLoaiPhong());
            boolean matchStatus = status == null || "Táº¥t cáº£ tráº¡ng thÃ¡i".equals(status) || status.equals(p.getTinhTrangPhong());
            if (matchKw && matchArea && matchType && matchStatus) {
                result.add(p);
            }
        }
        return result;
    }

    private void reloadTableRows() {
        tableModel.setRowCount(0);
        List<PHONG> filtered = getFilteredRooms();
        int pages = Math.max(1, (int) Math.ceil(filtered.size() / (double) PAGE_SIZE));
        if (currentPage > pages) currentPage = pages;
        int start = (currentPage - 1) * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, filtered.size());

        for (int i = start; i < end; i++) {
            PHONG p = filtered.get(i);
            int occ = store.countOccupants(p.getMaPhong());
            tableModel.addRow(new Object[]{
                    p.getMaPhong(), p.getTenKhu(), p.getGioiTinhKhu(),
                    p.getLoaiPhong(), occ + " / " + p.getSucChua(),
                    Theme.formatVnd(p.getDonGiaThang()), p.getTinhTrangPhong()
            });
        }
        pageLabel.setText(currentPage + " / " + pages);
    }

    private PHONG getSelectedRoom() {
        int row = roomTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lÃ²ng chá»n má»™t phÃ²ng trong báº£ng.",
                    "ChÆ°a chá»n dÃ²ng", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String maPhong = String.valueOf(tableModel.getValueAt(row, 0));
        return store.getRoomById(maPhong);
    }

    private void showSelectedRoom() {
        PHONG p = getSelectedRoom();
        if (p == null) return;
        int occ = store.countOccupants(p.getMaPhong());
        String info = "MÃ£ phÃ²ng: " + p.getMaPhong()
                + "\nTÃªn phÃ²ng: " + p.getTenPhong()
                + "\nKhu nhÃ : " + p.getTenKhu()
                + "\nGiá»›i tÃ­nh khu: " + p.getGioiTinhKhu()
                + "\nLoáº¡i phÃ²ng: " + p.getLoaiPhong()
                + "\nÄang á»Ÿ / Sá»©c chá»©a: " + occ + " / " + p.getSucChua()
                + "\nÄÆ¡n giÃ¡/thÃ¡ng: " + Theme.formatVnd(p.getDonGiaThang())
                + "\nTÃ¬nh tráº¡ng: " + p.getTinhTrangPhong();
        JOptionPane.showMessageDialog(this, info, "ThÃ´ng tin phÃ²ng", JOptionPane.INFORMATION_MESSAGE);
    }

    private void editSelectedRoom() {
        PHONG p = getSelectedRoom();
        if (p != null) showRoomDialog(p);
    }

    private void deleteSelectedRoom() {
        PHONG p = getSelectedRoom();
        if (p == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
                "Báº¡n cÃ³ cháº¯c muá»‘n xÃ³a phÃ²ng " + p.getMaPhong() + "?",
                "XÃ¡c nháº­n xÃ³a", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            store.deleteRoom(p.getMaPhong());
            JOptionPane.showMessageDialog(this, "ÄÃ£ xÃ³a phÃ²ng " + p.getMaPhong() + ".");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "KhÃ´ng thá»ƒ xÃ³a", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showRoomDialog(PHONG editing) {
        boolean isEdit = editing != null;
        JTextField codeField = new JTextField(isEdit ? editing.getMaPhong() : "");
        codeField.setEditable(!isEdit);
        JTextField nameField = new JTextField(isEdit ? editing.getTenPhong() : "");
        JComboBox<String> areaBox = new JComboBox<>(new String[]{"TÃ²a nhÃ  A1 (Nam)", "TÃ²a nhÃ  A2 (Ná»¯)"});
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Dá»‹ch vá»¥ 4 ngÆ°á»i", "TiÃªu chuáº©n 6 ngÆ°á»i", "TiÃªu chuáº©n 8 ngÆ°á»i"});
        JTextField capField = new JTextField(isEdit ? String.valueOf(editing.getSucChua()) : "4");
        JTextField priceField = new JTextField(isEdit ? editing.getDonGiaThang().toBigInteger().toString() : "320000");
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"CÃ²n chá»—", "Háº¿t chá»—"});

        if (isEdit) {
            areaBox.setSelectedItem(editing.getTenKhu());
            typeBox.setSelectedItem(editing.getLoaiPhong());
            statusBox.setSelectedItem(editing.getTinhTrangPhong());
        }

        typeBox.addActionListener(e -> {
            if (!isEdit) {
                String t = (String) typeBox.getSelectedItem();
                if ("Dá»‹ch vá»¥ 4 ngÆ°á»i".equals(t)) { capField.setText("4"); priceField.setText("320000"); }
                else if ("TiÃªu chuáº©n 6 ngÆ°á»i".equals(t)) { capField.setText("6"); priceField.setText("175000"); }
                else { capField.setText("8"); priceField.setText("150000"); }
            }
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.add(new JLabel("MÃ£ phÃ²ng (*):")); form.add(codeField);
        form.add(new JLabel("TÃªn phÃ²ng:")); form.add(nameField);
        form.add(new JLabel("Khu nhÃ :")); form.add(areaBox);
        form.add(new JLabel("Loáº¡i phÃ²ng:")); form.add(typeBox);
        form.add(new JLabel("Sá»©c chá»©a:")); form.add(capField);
        form.add(new JLabel("ÄÆ¡n giÃ¡/thÃ¡ng (Ä‘):")); form.add(priceField);
        form.add(new JLabel("TÃ¬nh tráº¡ng (SQL):")); form.add(statusBox);

        int res = JOptionPane.showConfirmDialog(this, form,
                isEdit ? "Chá»‰nh sá»­a phÃ²ng" : "ThÃªm phÃ²ng má»›i",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String maPhong = codeField.getText().trim();
            String tenPhong = nameField.getText().trim().isEmpty() ? "PhÃ²ng " + maPhong : nameField.getText().trim();
            String tenKhu = (String) areaBox.getSelectedItem();
            String gioiTinhKhu = tenKhu != null && tenKhu.contains("Ná»¯") ? "Ná»¯" : "Nam";
            int cap = Integer.parseInt(capField.getText().trim());
            BigDecimal price = new BigDecimal(priceField.getText().trim());

            PHONG p = new PHONG(maPhong, tenPhong, tenKhu, gioiTinhKhu,
                    (String) typeBox.getSelectedItem(), cap, price, (String) statusBox.getSelectedItem());
            if (isEdit) {
                store.updateRoom(p);
                JOptionPane.showMessageDialog(this, "ÄÃ£ cáº­p nháº­t phÃ²ng " + maPhong + ".");
            } else {
                store.addRoom(p);
                JOptionPane.showMessageDialog(this, "ÄÃ£ thÃªm phÃ²ng " + maPhong + ".");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Sá»©c chá»©a vÃ  Ä‘Æ¡n giÃ¡ pháº£i lÃ  sá»‘ há»£p lá»‡.",
                    "Lá»—i nháº­p liá»‡u", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "KhÃ´ng thá»ƒ lÆ°u", JOptionPane.WARNING_MESSAGE);
        }
    }
}


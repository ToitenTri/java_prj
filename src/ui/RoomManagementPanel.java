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
 * Giao diện Quản lý phòng đồng bộ Design System KTX UTT.
 * Khớp hoàn toàn với bảng PHONG (chỉ dùng 2 trạng thái chuẩn SQL: 'Còn chỗ' / 'Hết chỗ').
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

        searchField = new RoundedTextField("Tìm mã phòng, tên phòng...");
        searchField.setPreferredSize(new Dimension(180, 36));

        areaFilter = Theme.createComboBox(new String[]{"Tất cả khu", "Nam", "Nữ"});
        areaFilter.setPreferredSize(new Dimension(105, 36));

        typeFilter = Theme.createComboBox(new String[]{
                "Tất cả loại", "Dịch vụ 4 người", "Tiêu chuẩn 6 người", "Tiêu chuẩn 8 người"
        });
        typeFilter.setPreferredSize(new Dimension(145, 36));

        statusFilter = Theme.createComboBox(new String[]{"Tất cả trạng thái", "Còn chỗ", "Hết chỗ"});
        statusFilter.setPreferredSize(new Dimension(132, 36));

        left.add(searchField);
        left.add(areaFilter);
        left.add(typeFilter);
        left.add(statusFilter);

        GradientButton addBtn = new GradientButton("+ Thêm phòng", 12, 36, Theme.FONT_BUTTON_SM);
        addBtn.setPreferredSize(new Dimension(135, 36));
        addBtn.setEnabled(canEdit);
        if (!canEdit) {
            addBtn.setToolTipText("Chỉ vai trò ADMIN hoặc QUANLY mới được thêm phòng.");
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

        totalCard = new StatCard("Tổng số phòng", "00", "Tòa nhà A1 & A2", Theme.CORAL_PINK);
        availableCard = new StatCard("Phòng còn chỗ", "00", "Sẵn sàng xếp sinh viên", Theme.SUCCESS_GREEN);
        fullCard = new StatCard("Phòng hết chỗ", "00", "Đã đầy hoặc khóa xếp", Theme.ERROR_RED);
        capacityCard = new StatCard("Đang ở / Tổng chỗ", "0/0", "Hợp đồng đã duyệt", Theme.APRICOT);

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

        String[] columns = {"Mã phòng", "Tên khu", "Giới tính", "Loại phòng", "Đang ở / Sức chứa", "Đơn giá/tháng", "Trạng thái"};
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
        JButton viewBtn = Theme.createSoftButton("Xem chi tiết", Theme.BLUSH_BG, Theme.TEXT_PRIMARY);
        JButton editBtn = Theme.createSoftButton("Chỉnh sửa", Theme.SOFT_ROSE, Theme.TEXT_PRIMARY);
        JButton deleteBtn = Theme.createSoftButton("Xóa", Theme.PILL_RED_BG, Theme.PILL_RED_FG);

        editBtn.setEnabled(canEdit);
        deleteBtn.setEnabled(canEdit);
        if (!canEdit) {
            editBtn.setToolTipText("Chỉ vai trò ADMIN hoặc QUANLY mới được sửa phòng.");
            deleteBtn.setToolTipText("Chỉ vai trò ADMIN hoặc QUANLY mới được xóa phòng.");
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
            if ("Còn chỗ".equals(p.getTinhTrangPhong())) available++;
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
            boolean matchArea = area == null || "Tất cả khu".equals(area) || area.equals(p.getGioiTinhKhu());
            boolean matchType = type == null || "Tất cả loại".equals(type) || type.equals(p.getLoaiPhong());
            boolean matchStatus = status == null || "Tất cả trạng thái".equals(status) || status.equals(p.getTinhTrangPhong());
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
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một phòng trong bảng.",
                    "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String maPhong = String.valueOf(tableModel.getValueAt(row, 0));
        return store.getRoomById(maPhong);
    }

    private void showSelectedRoom() {
        PHONG p = getSelectedRoom();
        if (p == null) return;
        int occ = store.countOccupants(p.getMaPhong());
        String info = "Mã phòng: " + p.getMaPhong()
                + "\nTên phòng: " + p.getTenPhong()
                + "\nKhu nhà: " + p.getTenKhu()
                + "\nGiới tính khu: " + p.getGioiTinhKhu()
                + "\nLoại phòng: " + p.getLoaiPhong()
                + "\nĐang ở / Sức chứa: " + occ + " / " + p.getSucChua()
                + "\nĐơn giá/tháng: " + Theme.formatVnd(p.getDonGiaThang())
                + "\nTình trạng: " + p.getTinhTrangPhong();
        JOptionPane.showMessageDialog(this, info, "Thông tin phòng", JOptionPane.INFORMATION_MESSAGE);
    }

    private void editSelectedRoom() {
        PHONG p = getSelectedRoom();
        if (p != null) showRoomDialog(p);
    }

    private void deleteSelectedRoom() {
        PHONG p = getSelectedRoom();
        if (p == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn xóa phòng " + p.getMaPhong() + "?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            store.deleteRoom(p.getMaPhong());
            JOptionPane.showMessageDialog(this, "Đã xóa phòng " + p.getMaPhong() + ".");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể xóa", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showRoomDialog(PHONG editing) {
        boolean isEdit = editing != null;
        JTextField codeField = new JTextField(isEdit ? editing.getMaPhong() : "");
        codeField.setEditable(!isEdit);
        JTextField nameField = new JTextField(isEdit ? editing.getTenPhong() : "");
        JComboBox<String> areaBox = new JComboBox<>(new String[]{"Tòa nhà A1 (Nam)", "Tòa nhà A2 (Nữ)"});
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Dịch vụ 4 người", "Tiêu chuẩn 6 người", "Tiêu chuẩn 8 người"});
        JTextField capField = new JTextField(isEdit ? String.valueOf(editing.getSucChua()) : "4");
        JTextField priceField = new JTextField(isEdit ? editing.getDonGiaThang().toBigInteger().toString() : "320000");
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Còn chỗ", "Hết chỗ"});

        if (isEdit) {
            areaBox.setSelectedItem(editing.getTenKhu());
            typeBox.setSelectedItem(editing.getLoaiPhong());
            statusBox.setSelectedItem(editing.getTinhTrangPhong());
        }

        typeBox.addActionListener(e -> {
            if (!isEdit) {
                String t = (String) typeBox.getSelectedItem();
                if ("Dịch vụ 4 người".equals(t)) { capField.setText("4"); priceField.setText("320000"); }
                else if ("Tiêu chuẩn 6 người".equals(t)) { capField.setText("6"); priceField.setText("175000"); }
                else { capField.setText("8"); priceField.setText("150000"); }
            }
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.add(new JLabel("Mã phòng (*):")); form.add(codeField);
        form.add(new JLabel("Tên phòng:")); form.add(nameField);
        form.add(new JLabel("Khu nhà:")); form.add(areaBox);
        form.add(new JLabel("Loại phòng:")); form.add(typeBox);
        form.add(new JLabel("Sức chứa:")); form.add(capField);
        form.add(new JLabel("Đơn giá/tháng (đ):")); form.add(priceField);
        form.add(new JLabel("Tình trạng (SQL):")); form.add(statusBox);

        int res = JOptionPane.showConfirmDialog(this, form,
                isEdit ? "Chỉnh sửa phòng" : "Thêm phòng mới",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String maPhong = codeField.getText().trim();
            String tenPhong = nameField.getText().trim().isEmpty() ? "Phòng " + maPhong : nameField.getText().trim();
            String tenKhu = (String) areaBox.getSelectedItem();
            String gioiTinhKhu = tenKhu != null && tenKhu.contains("Nữ") ? "Nữ" : "Nam";
            int cap = Integer.parseInt(capField.getText().trim());
            BigDecimal price = new BigDecimal(priceField.getText().trim());

            PHONG p = new PHONG(maPhong, tenPhong, tenKhu, gioiTinhKhu,
                    (String) typeBox.getSelectedItem(), cap, price, (String) statusBox.getSelectedItem());
            if (isEdit) {
                store.updateRoom(p);
                JOptionPane.showMessageDialog(this, "Đã cập nhật phòng " + maPhong + ".");
            } else {
                store.addRoom(p);
                JOptionPane.showMessageDialog(this, "Đã thêm phòng " + maPhong + ".");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Sức chứa và đơn giá phải là số hợp lệ.",
                    "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Không thể lưu", JOptionPane.WARNING_MESSAGE);
        }
    }
}


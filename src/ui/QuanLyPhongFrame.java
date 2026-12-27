package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Cửa sổ Swing thực hành quản lý phòng bằng dữ liệu mẫu trong bộ nhớ. */
public class QuanLyPhongFrame extends JFrame {
    private static final Color BG = new Color(250, 239, 235);
    private static final Color SIDEBAR = new Color(255, 202, 174);
    private static final Color WHITE = new Color(255, 253, 252);
    private static final Color TEXT = new Color(69, 48, 45);
    private static final Color CORAL = new Color(207, 105, 86);
    private static final Color PALE = new Color(255, 224, 215);
    private static final Color GREEN = new Color(91, 133, 65);

    private final List<Room> rooms = new ArrayList<>();
    private final String[] columns = {"Mã phòng", "Khu nhà", "Loại phòng", "Giới tính",
            "Sức chứa", "Đơn giá/tháng", "Trạng thái", "Thao tác"};
    private DefaultTableModel model;
    private JTable table;
    private JTextField searchField;
    private JComboBox<String> typeFilter, buildingFilter;
    private JLabel pageLabel;
    private int currentPage = 1;
    private final int pageSize = 5;

    public QuanLyPhongFrame() {
        setTitle("Quản lý phòng - Ký túc xá UTT");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 650);
        setMinimumSize(new Dimension(950, 600));
        setLocationRelativeTo(null);

        loadSampleRooms();
        setLayout(new BorderLayout());
        add(createSidebar(), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);
        refreshTable();
    }

    private void loadSampleRooms() {
        rooms.add(new Room("A1-101", "A1", "Dịch vụ 4", "Nam", 4, 320000, "Còn chỗ"));
        rooms.add(new Room("A1-102", "A1", "Thường 6", "Nam", 6, 175000, "Còn chỗ"));
        rooms.add(new Room("A1-201", "A1", "Thường 8", "Nam", 8, 150000, "Còn chỗ"));
        rooms.add(new Room("A1-202", "A1", "Dịch vụ 4", "Nam", 4, 320000, "Còn chỗ"));
        rooms.add(new Room("A2-101", "A2", "Dịch vụ 4", "Nữ", 4, 320000, "Còn chỗ"));
        rooms.add(new Room("A2-102", "A2", "Thường 6", "Nữ", 6, 175000, "Còn chỗ"));
        rooms.add(new Room("A2-201", "A2", "Thường 8", "Nữ", 8, 150000, "Đã đầy"));
    }

    private JPanel createSidebar() {
        JPanel side = new JPanel();
        side.setPreferredSize(new Dimension(230, 0));
        side.setBackground(SIDEBAR);
        side.setLayout(new BorderLayout());
        side.setBorder(new EmptyBorder(18, 14, 16, 14));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("  UTT  ", SwingConstants.CENTER);
        logo.setFont(new Font("SansSerif", Font.BOLD, 25));
        logo.setForeground(CORAL);
        logo.setBorder(BorderFactory.createLineBorder(CORAL, 2));
        logo.setPreferredSize(new Dimension(78, 58));
        logo.setMaximumSize(new Dimension(78, 58));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel school = new JLabel("Ký Túc Xá UTT");
        school.setFont(new Font("SansSerif", Font.BOLD, 18));
        school.setForeground(TEXT);
        school.setBorder(new EmptyBorder(8, 0, 0, 0));
        JLabel role = new JLabel("Cổng thông tin Nhân viên");
        role.setFont(new Font("SansSerif", Font.PLAIN, 12));
        role.setForeground(new Color(110, 82, 75));

        top.add(logo);
        top.add(school);
        top.add(role);
        top.add(Box.createVerticalStrut(22));

        String[] menus = {"Tổng quan", "Quản lý sinh viên", "Quản lý phòng",
                "Quản lý hóa đơn", "Quản lý hợp đồng", "Hồ sơ cá nhân"};
        for (String item : menus) {
            JButton button = new JButton(item);
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setFont(new Font("SansSerif", Font.BOLD, 13));
            button.setForeground(TEXT);
            button.setFocusPainted(false);
            button.setBorder(new EmptyBorder(12, 15, 12, 8));
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
            if (item.equals("Quản lý phòng")) {
                button.setBackground(WHITE);
                button.setOpaque(true);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(255, 245, 241)),
                        new EmptyBorder(11, 12, 11, 8)));
            } else {
                button.setContentAreaFilled(false);
            }
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            top.add(button);
            top.add(Box.createVerticalStrut(5));
        }

        JButton logout = new JButton("Đăng xuất");
        logout.setFont(new Font("SansSerif", Font.BOLD, 13));
        logout.setForeground(new Color(185, 70, 76));
        logout.setBackground(new Color(255, 235, 228));
        logout.setFocusPainted(false);
        logout.setBorder(new EmptyBorder(12, 10, 12, 10));
        logout.addActionListener(e -> {
            int answer = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn đăng xuất?",
                    "Đăng xuất", JOptionPane.YES_NO_OPTION);
            if (answer == JOptionPane.YES_OPTION) dispose();
        });
        side.add(top, BorderLayout.NORTH);
        side.add(logout, BorderLayout.SOUTH);
        return side;
    }

    private JPanel createMainContent() {
        JPanel main = new JPanel(new BorderLayout(0, 12));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(0, 10, 14, 10));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(WHITE);
        header.setBorder(new EmptyBorder(16, 20, 16, 20));
        JLabel title = new JLabel("Quản lý phòng");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(TEXT);
        JLabel avatar = new JLabel("●");
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setFont(new Font("SansSerif", Font.BOLD, 23));
        avatar.setForeground(TEXT);
        avatar.setOpaque(true);
        avatar.setBackground(new Color(250, 185, 166));
        avatar.setPreferredSize(new Dimension(40, 40));
        header.add(title, BorderLayout.WEST);
        header.add(avatar, BorderLayout.EAST);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        body.add(createFilterBar());
        body.add(Box.createVerticalStrut(14));
        body.add(createStatistics());
        body.add(Box.createVerticalStrut(14));
        body.add(createTablePanel());

        main.add(header, BorderLayout.NORTH);
        main.add(body, BorderLayout.CENTER);
        return main;
    }

    private JPanel createFilterBar() {
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 10));
        filter.setBackground(WHITE);
        filter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(245, 222, 214)),
                new EmptyBorder(0, 4, 0, 4)));
        filter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        searchField = new JTextField(17);
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 12));
        searchField.setToolTipText("Tìm mã phòng, tên phòng...");
        searchField.setPreferredSize(new Dimension(185, 36));
        searchField.addActionListener(e -> { currentPage = 1; refreshTable(); });

        typeFilter = new JComboBox<>(new String[]{"Tất cả loại phòng", "Dịch vụ 4", "Thường 6", "Thường 8"});
        buildingFilter = new JComboBox<>(new String[]{"Tất cả khu nhà", "A1", "A2"});
        styleCombo(typeFilter);
        styleCombo(buildingFilter);
        typeFilter.addActionListener(e -> { currentPage = 1; refreshTable(); });
        buildingFilter.addActionListener(e -> { currentPage = 1; refreshTable(); });

        JButton search = makeButton("Tìm kiếm", PALE, TEXT);
        search.addActionListener(e -> { currentPage = 1; refreshTable(); });
        JButton add = makeButton("+ Thêm phòng", new Color(255, 218, 215), new Color(190, 75, 82));
        add.addActionListener(e -> showRoomDialog(null));

        filter.add(searchField);
        filter.add(typeFilter);
        filter.add(buildingFilter);
        filter.add(add);
        return filter;
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        combo.setBackground(WHITE);
        combo.setPreferredSize(new Dimension(145, 36));
    }

    private JPanel createStatistics() {
        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 106));
        stats.add(statCard("Tổng số phòng", "07"));
        stats.add(statCard("Phòng còn chỗ", "06"));
        stats.add(statCard("Phòng đã đầy", "01"));
        stats.add(statCard("Phòng bảo trì", "0"));
        return stats;
    }

    private JPanel statCard(String name, String value) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(WHITE);
        card.setBorder(new EmptyBorder(12, 5, 12, 5));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 0;
        JLabel label = new JLabel(name);
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        label.setForeground(TEXT);
        card.add(label, c);
        c.gridy = 1; c.insets = new Insets(9, 0, 0, 0);
        JLabel number = new JLabel(value);
        number.setFont(new Font("SansSerif", Font.BOLD, 25));
        number.setForeground(CORAL);
        card.add(number, c);
        return card;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(WHITE);
        panel.setBorder(new EmptyBorder(12, 12, 8, 12));

        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setForeground(TEXT);
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(255, 239, 232));
        table.setSelectionForeground(TEXT);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setBackground(WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 35));
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++)
            table.getColumnModel().getColumn(i).setCellRenderer(center);
        table.getColumnModel().getColumn(7).setPreferredWidth(145);
        table.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row < 0 || col != 7) return;
                List<Room> visible = getFilteredRooms();
                int index = (currentPage - 1) * pageSize + row;
                if (index >= visible.size()) return;
                Room selected = visible.get(index);
                Object[] choices = {"Xem", "Chỉnh sửa", "Hủy"};
                int choice = JOptionPane.showOptionDialog(QuanLyPhongFrame.this,
                        "Chọn thao tác cho phòng " + selected.code,
                        "Thao tác phòng", JOptionPane.DEFAULT_OPTION,
                        JOptionPane.PLAIN_MESSAGE, null, choices, choices[0]);
                if (choice == 0) {
                    JOptionPane.showMessageDialog(QuanLyPhongFrame.this,
                            "Mã phòng: " + selected.code +
                            "\\nKhu nhà: " + selected.building +
                            "\\nLoại phòng: " + selected.type +
                            "\\nGiới tính: " + selected.gender +
                            "\\nSức chứa: " + selected.capacity +
                            "\\nĐơn giá/tháng: " + String.format("%,dđ", selected.price) +
                            "\\nTrạng thái: " + selected.status,
                            "Thông tin phòng", JOptionPane.INFORMATION_MESSAGE);
                } else if (choice == 1) {
                    showRoomDialog(selected);
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(WHITE);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        bottom.setOpaque(false);
        JButton prev = makeButton("<", PALE, TEXT);
        JButton next = makeButton(">", PALE, TEXT);
        pageLabel = new JLabel("1");
        pageLabel.setOpaque(true);
        pageLabel.setBackground(PALE);
        pageLabel.setForeground(TEXT);
        pageLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        pageLabel.setBorder(new EmptyBorder(8, 13, 8, 13));
        prev.addActionListener(e -> { if (currentPage > 1) { currentPage--; refreshTable(); } });
        next.addActionListener(e -> {
            if (currentPage < totalPages()) { currentPage++; refreshTable(); }
        });
        bottom.add(prev);
        bottom.add(pageLabel);
        bottom.add(next);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private List<Room> getFilteredRooms() {
        List<Room> filtered = new ArrayList<>();
        String keyword = searchField == null ? "" : searchField.getText().trim().toLowerCase();
        String type = typeFilter == null ? "Tất cả loại phòng" : (String) typeFilter.getSelectedItem();
        String building = buildingFilter == null ? "Tất cả khu nhà" : (String) buildingFilter.getSelectedItem();
        for (Room r : rooms) {
            boolean matchesKeyword = r.code.toLowerCase().contains(keyword)
                    || r.building.toLowerCase().contains(keyword);
            boolean matchesType = type.equals("Tất cả loại phòng") || r.type.equals(type);
            boolean matchesBuilding = building.equals("Tất cả khu nhà") || r.building.equals(building);
            if (matchesKeyword && matchesType && matchesBuilding) filtered.add(r);
        }
        return filtered;
    }

    /** Hiển thị các dòng thuộc trang hiện tại sau khi áp dụng bộ lọc. */
    private void refreshTable() {
        if (model == null) return;
        model.setRowCount(0);
        List<Room> filtered = getFilteredRooms();

        int pages = Math.max(1, (int) Math.ceil(filtered.size() / (double) pageSize));
        if (currentPage > pages) currentPage = pages;
        int start = (currentPage - 1) * pageSize;
        int end = Math.min(start + pageSize, filtered.size());

        for (int i = start; i < end; i++) {
            Room r = filtered.get(i);
            model.addRow(new Object[]{r.code, r.building, r.type, r.gender, r.capacity,
                    String.format("%,dđ", r.price), r.status, "Xem  |  Chỉnh sửa"});
        }
        if (pageLabel != null) pageLabel.setText(currentPage + " / " + pages);
    }

    private int totalPages() {
        int count = 0;
        String keyword = searchField.getText().trim().toLowerCase();
        String type = (String) typeFilter.getSelectedItem();
        String building = (String) buildingFilter.getSelectedItem();
        for (Room r : rooms) {
            if ((r.code.toLowerCase().contains(keyword) || r.building.toLowerCase().contains(keyword))
                    && (type.equals("Tất cả loại phòng") || r.type.equals(type))
                    && (building.equals("Tất cả khu nhà") || r.building.equals(building))) count++;
        }
        return Math.max(1, (int) Math.ceil(count / (double) pageSize));
    }

    private JButton makeButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setForeground(fg);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(9, 13, 9, 13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void showRoomDialog(Room room) {
        boolean editing = room != null;
        JTextField code = new JTextField(editing ? room.code : "");
        JTextField capacity = new JTextField(editing ? String.valueOf(room.capacity) : "");
        JTextField price = new JTextField(editing ? String.valueOf(room.price) : "");
        JComboBox<String> building = new JComboBox<>(new String[]{"A1", "A2"});
        JComboBox<String> type = new JComboBox<>(new String[]{"Dịch vụ 4", "Thường 6", "Thường 8"});
        JComboBox<String> gender = new JComboBox<>(new String[]{"Nam", "Nữ"});
        JComboBox<String> status = new JComboBox<>(new String[]{"Còn chỗ", "Đã đầy", "Bảo trì"});

        if (editing) {
            building.setSelectedItem(room.building);
            type.setSelectedItem(room.type);
            gender.setSelectedItem(room.gender);
            status.setSelectedItem(room.status);
        }
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 9));
        form.add(new JLabel("Mã phòng:")); form.add(code);
        form.add(new JLabel("Khu nhà:")); form.add(building);
        form.add(new JLabel("Loại phòng:")); form.add(type);
        form.add(new JLabel("Giới tính:")); form.add(gender);
        form.add(new JLabel("Sức chứa:")); form.add(capacity);
        form.add(new JLabel("Đơn giá/tháng:")); form.add(price);
        form.add(new JLabel("Trạng thái:")); form.add(status);

        int result = JOptionPane.showConfirmDialog(this, form,
                editing ? "Chỉnh sửa phòng" : "Thêm phòng", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            String roomCode = code.getText().trim();
            int cap = Integer.parseInt(capacity.getText().trim());
            long cost = Long.parseLong(price.getText().trim());
            if (roomCode.isEmpty() || cap <= 0 || cost < 0)
                throw new IllegalArgumentException();

            if (!editing) {
                for (Room r : rooms) {
                    if (r.code.equalsIgnoreCase(roomCode)) {
                        JOptionPane.showMessageDialog(this, "Mã phòng đã tồn tại!");
                        return;
                    }
                }
                rooms.add(new Room(roomCode, (String) building.getSelectedItem(),
                        (String) type.getSelectedItem(), (String) gender.getSelectedItem(),
                        cap, cost, (String) status.getSelectedItem()));
            } else {
                room.code = roomCode;
                room.building = (String) building.getSelectedItem();
                room.type = (String) type.getSelectedItem();
                room.gender = (String) gender.getSelectedItem();
                room.capacity = cap;
                room.price = cost;
                room.status = (String) status.getSelectedItem();
            }
            currentPage = 1;
            refreshTable();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Sức chứa và đơn giá phải là số hợp lệ.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập dữ liệu hợp lệ.");
        }
    }

    /** Bản ghi phòng dùng trong màn hình thực hành. */
    private static class Room {
        String code, building, type, gender, status;
        int capacity;
        long price;
        Room(String code, String building, String type, String gender,
             int capacity, long price, String status) {
            this.code = code; this.building = building; this.type = type;
            this.gender = gender; this.capacity = capacity; this.price = price;
            this.status = status;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new QuanLyPhongFrame().setVisible(true));
    }
}

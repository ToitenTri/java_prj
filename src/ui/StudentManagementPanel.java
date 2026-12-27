package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Giao diện Quản lý sinh viên theo frame Figma 1080 x 650.
 * Dữ liệu hiện tại là dữ liệu mẫu trên giao diện, chưa kết nối MySQL.
 */
public class StudentManagementPanel extends JPanel {

    private static final Color BG = new Color(248, 237, 235);       // #F8EDEB
    private static final Color WHITE = new Color(255, 250, 249);
    private static final Color TEXT = new Color(74, 52, 54);
    private static final Color MUTED = new Color(138, 110, 112);
    private static final Color PINK = new Color(254, 180, 167);
    private static final Color PEACH = new Color(255, 198, 158);

    private JTextField searchField;
    private JComboBox<String> roomFilter;
    private JComboBox<String> statusFilter;
    private JTable studentTable;
    private DefaultTableModel tableModel;

    public StudentManagementPanel() {
        setLayout(new BorderLayout());
        setBackground(BG);
        setBorder(new EmptyBorder(12, 14, 14, 14));

        add(createFilterBar(), BorderLayout.NORTH);
        add(createBody(), BorderLayout.CENTER);
    }

    private JPanel createFilterBar() {
        JPanel bar = new RoundedPanel(15, WHITE);
        bar.setLayout(new GridBagLayout());
        bar.setBorder(new EmptyBorder(9, 12, 9, 12));
        bar.setPreferredSize(new Dimension(0, 48));

        searchField = new JTextField();
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 10));
        searchField.setForeground(TEXT);
        searchField.setToolTipText("Nhập mã sinh viên hoặc họ tên");
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(239, 224, 220)),
                new EmptyBorder(7, 9, 7, 9)));

        roomFilter = new JComboBox<>(new String[]{
                "Tất cả phòng", "A1-101", "A1-102", "A2-101"
        });
        statusFilter = new JComboBox<>(new String[]{
                "Tất cả trạng thái", "Đang ở", "Chờ duyệt", "Đã hết hạn"
        });

        styleCombo(roomFilter);
        styleCombo(statusFilter);

        JButton addButton = new JButton("+ Thêm sinh viên");
        addButton.setFont(new Font("SansSerif", Font.BOLD, 10));
        addButton.setForeground(new Color(181, 82, 91));
        addButton.setBackground(new Color(255, 225, 224));
        addButton.setFocusPainted(false);
        addButton.setBorder(new EmptyBorder(8, 12, 8, 12));
        addButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addButton.addActionListener(e -> addStudent());

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.insets = new Insets(0, 4, 0, 4);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.weightx = 1.0;
        bar.add(searchField, c);
        c.gridx = 1; c.weightx = 0.45;
        bar.add(roomFilter, c);
        c.gridx = 2; c.weightx = 0.55;
        bar.add(statusFilter, c);
        c.gridx = 3; c.weightx = 0;
        bar.add(addButton, c);

        searchField.getDocument().addDocumentListener((SimpleDocumentListener) e -> applyFilters());
        roomFilter.addActionListener(e -> applyFilters());
        statusFilter.addActionListener(e -> applyFilters());

        return bar;
    }

    private JPanel createBody() {
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(10, 0, 0, 0));

        JPanel stats = new JPanel(new GridLayout(1, 4, 10, 0));
        stats.setOpaque(false);
        stats.setPreferredSize(new Dimension(0, 70));
        stats.add(createStatCard("Tổng sinh viên", "08"));
        stats.add(createStatCard("Đang nội trú", "03"));
        stats.add(createStatCard("Đã rời KTX", "02"));
        stats.add(createStatCard("Chờ duyệt", "02"));

        body.add(stats, BorderLayout.NORTH);
        body.add(createTableCard(), BorderLayout.CENTER);
        return body;
    }

    private JPanel createStatCard(String title, String value) {
        JPanel card = new RoundedPanel(14, WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(11, 5, 8, 5));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));
        titleLabel.setForeground(MUTED);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        valueLabel.setForeground(new Color(174, 111, 97));
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(valueLabel);
        return card;
    }

    private JPanel createTableCard() {
        JPanel card = new RoundedPanel(15, WHITE);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(10, 12, 10, 12));

        String[] columns = {"MSV", "Họ và tên", "Lớp", "Phòng", "Trạng thái", "Thao tác"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableModel.addRow(new Object[]{"74DCTT20001", "Nguyễn Minh Anh", "74DCTT21", "A1-101", "Đang ở", ""});
        tableModel.addRow(new Object[]{"74DCTT20002", "Trần Quốc Bảo", "74DCTT21", "A1-101", "Đã hết hạn", ""});
        tableModel.addRow(new Object[]{"74DCTT20003", "Lê Hoàng Cường", "73DCTH22", "A1-102", "Đang ở", ""});
        tableModel.addRow(new Object[]{"74DCTT20004", "Phạm Thị Dung", "74DCTT21", "A2-101", "Đang ở", ""});
        tableModel.addRow(new Object[]{"74DCTT20005", "Vũ Thu Hà", "73DCTT22", "A2-101", "Đã hết hạn", ""});
        tableModel.addRow(new Object[]{"74DCTT20007", "Đỗ Thị Lan", "74DCTT22", "-", "Chờ duyệt", ""});
        tableModel.addRow(new Object[]{"74DCTT20008", "Bùi Đức Mạnh", "73DCC021", "-", "Từ chối", ""});

        studentTable = new JTable(tableModel);
        studentTable.setRowSorter(new javax.swing.table.TableRowSorter<>(tableModel));
        studentTable.setFont(new Font("SansSerif", Font.PLAIN, 9));
        studentTable.setForeground(TEXT);
        studentTable.setRowHeight(29);
        studentTable.setShowGrid(false);
        studentTable.setIntercellSpacing(new Dimension(0, 0));
        studentTable.setSelectionBackground(new Color(255, 231, 226));
        studentTable.setSelectionForeground(TEXT);
        studentTable.setFillsViewportHeight(true);
        studentTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 9));
        studentTable.getTableHeader().setForeground(TEXT);
        studentTable.getTableHeader().setBackground(WHITE);
        studentTable.getTableHeader().setBorder(BorderFactory.createMatteBorder(
                0, 0, 1, 0, new Color(244, 228, 223)));
        studentTable.getTableHeader().setReorderingAllowed(false);

        int[] widths = {105, 145, 85, 65, 95, 105};
        for (int i = 0; i < widths.length; i++) {
            studentTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane scroll = new JScrollPane(studentTable);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(WHITE);
        card.add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 7));
        actions.setOpaque(false);
        JButton view = createActionButton("Xem");
        JButton edit = createActionButton("Chỉnh sửa");
        JButton delete = createActionButton("Xóa");

        view.addActionListener(e -> showSelectedStudent());
        edit.addActionListener(e -> editSelectedStudent());
        delete.addActionListener(e -> deleteSelectedStudent());

        actions.add(view);
        actions.add(edit);
        actions.add(delete);
        card.add(actions, BorderLayout.SOUTH);

        return card;
    }

    private JButton createActionButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 9));
        button.setForeground(new Color(151, 86, 79));
        button.setBackground(new Color(255, 224, 216));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(5, 10, 5, 10));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(new Font("SansSerif", Font.PLAIN, 10));
        combo.setForeground(TEXT);
        combo.setBackground(WHITE);
        combo.setBorder(BorderFactory.createLineBorder(new Color(239, 224, 220)));
    }

    private void applyFilters() {
        if (tableModel == null) return;
        String keyword = searchField.getText().trim().toLowerCase();
        String room = (String) roomFilter.getSelectedItem();
        String status = (String) statusFilter.getSelectedItem();

        // Lọc trực tiếp các dòng trong model mẫu.
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String id = String.valueOf(tableModel.getValueAt(i, 0)).toLowerCase();
            String name = String.valueOf(tableModel.getValueAt(i, 1)).toLowerCase();
            String rowRoom = String.valueOf(tableModel.getValueAt(i, 3));
            String rowStatus = String.valueOf(tableModel.getValueAt(i, 4));

            boolean matchKeyword = keyword.isEmpty() || id.contains(keyword) || name.contains(keyword);
            boolean matchRoom = "Tất cả phòng".equals(room) || room.equals(rowRoom);
            boolean matchStatus = "Tất cả trạng thái".equals(status) || status.equals(rowStatus);

            // JTable dùng RowFilter để ẩn/hiện dòng.
            // Bộ lọc được cài bên dưới qua TableRowSorter.
        }
        if (studentTable != null && studentTable.getRowSorter() instanceof javax.swing.table.TableRowSorter) {
            @SuppressWarnings("unchecked")
            javax.swing.table.TableRowSorter<DefaultTableModel> sorter =
                    (javax.swing.table.TableRowSorter<DefaultTableModel>) studentTable.getRowSorter();
            sorter.setRowFilter(new javax.swing.RowFilter<DefaultTableModel, Integer>() {
                @Override
                public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                    String id = String.valueOf(entry.getValue(0)).toLowerCase();
                    String name = String.valueOf(entry.getValue(1)).toLowerCase();
                    String rowRoom = String.valueOf(entry.getValue(3));
                    String rowStatus = String.valueOf(entry.getValue(4));
                    boolean matchKeyword = keyword.isEmpty() || id.contains(keyword) || name.toLowerCase().contains(keyword);
                    boolean matchRoom = "Tất cả phòng".equals(room) || room.equals(rowRoom);
                    boolean matchStatus = "Tất cả trạng thái".equals(status) || status.equals(rowStatus);
                    return matchKeyword && matchRoom && matchStatus;
                }
            });
        }
    }

    private void addStudent() {
        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField className = new JTextField();
        JTextField room = new JTextField();
        String[] labels = {"Mã sinh viên:", "Họ và tên:", "Lớp:", "Phòng:"};
        JComponent[] fields = {id, name, className, room};

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        for (int i = 0; i < labels.length; i++) {
            form.add(new JLabel(labels[i]));
            form.add(fields[i]);
        }

        int result = JOptionPane.showConfirmDialog(this, form,
                "Thêm sinh viên", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            if (id.getText().trim().isEmpty() || name.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập mã sinh viên và họ tên.");
                return;
            }
            tableModel.addRow(new Object[]{
                    id.getText().trim(), name.getText().trim(), className.getText().trim(),
                    room.getText().trim().isEmpty() ? "-" : room.getText().trim(), "Chờ duyệt", ""
            });
        }
    }

    /** Đổi dòng đang chọn trên bảng mẫu sang dòng dữ liệu gốc sau khi lọc hoặc sắp xếp. */
    private int getSelectedModelRow() {
        int selected = studentTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Bạn hãy chọn một sinh viên trong bảng.");
            return -1;
        }
        return studentTable.convertRowIndexToModel(selected);
    }

    private void showSelectedStudent() {
        int row = getSelectedModelRow();
        if (row < 0) return;
        JOptionPane.showMessageDialog(this,
                "Mã sinh viên: " + tableModel.getValueAt(row, 0)
                        + "\nHọ và tên: " + tableModel.getValueAt(row, 1)
                        + "\nLớp: " + tableModel.getValueAt(row, 2)
                        + "\nPhòng: " + tableModel.getValueAt(row, 3)
                        + "\nTrạng thái: " + tableModel.getValueAt(row, 4),
                "Thông tin sinh viên", JOptionPane.INFORMATION_MESSAGE);
    }

    private void editSelectedStudent() {
        int row = getSelectedModelRow();
        if (row < 0) return;

        JTextField name = new JTextField(String.valueOf(tableModel.getValueAt(row, 1)));
        JTextField className = new JTextField(String.valueOf(tableModel.getValueAt(row, 2)));
        JTextField room = new JTextField(String.valueOf(tableModel.getValueAt(row, 3)));
        String[] statuses = {"Đang ở", "Chờ duyệt", "Đã hết hạn", "Từ chối"};
        JComboBox<String> status = new JComboBox<>(statuses);
        status.setSelectedItem(tableModel.getValueAt(row, 4));

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Họ và tên:")); form.add(name);
        form.add(new JLabel("Lớp:")); form.add(className);
        form.add(new JLabel("Phòng:")); form.add(room);
        form.add(new JLabel("Trạng thái:")); form.add(status);

        int result = JOptionPane.showConfirmDialog(this, form,
                "Chỉnh sửa sinh viên", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            tableModel.setValueAt(name.getText().trim(), row, 1);
            tableModel.setValueAt(className.getText().trim(), row, 2);
            tableModel.setValueAt(room.getText().trim(), row, 3);
            tableModel.setValueAt(status.getSelectedItem(), row, 4);
            applyFilters();
        }
    }

    private void deleteSelectedStudent() {
        int row = getSelectedModelRow();
        if (row < 0) return;
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn xóa sinh viên này?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            tableModel.removeRow(row);
        }
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color fill;

        RoundedPanel(int radius, Color fill) {
            this.radius = radius;
            this.fill = fill;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1,
                    getHeight() - 1, radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    @FunctionalInterface
    private interface SimpleDocumentListener extends javax.swing.event.DocumentListener {
        void update(javax.swing.event.DocumentEvent event);
        @Override default void insertUpdate(javax.swing.event.DocumentEvent e) { update(e); }
        @Override default void removeUpdate(javax.swing.event.DocumentEvent e) { update(e); }
        @Override default void changedUpdate(javax.swing.event.DocumentEvent e) { update(e); }
    }
}

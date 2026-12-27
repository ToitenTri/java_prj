package ui;

import Dao.PHONGDAO;
import Dao.SINHVIENDAO;
import Model.PHONG;
import Model.SINHVIEN;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.regex.Pattern;

/** Bảng quản lý sinh viên hoặc phòng. Chức năng CSV dành cho danh mục sinh viên. */
final class DirectoryPanel extends JPanel {
    // Chọn chế độ quản lý phòng. Giá trị false dùng cho danh mục sinh viên.
    private final boolean rooms;
    private final PHONGDAO roomDao = new PHONGDAO();
    private final SINHVIENDAO studentDao = new SINHVIENDAO();
    // Dữ liệu gốc của bảng. JTable có thể hiển thị một phần dữ liệu sau khi lọc.
    private final DefaultTableModel rows;
    private final JTable table;

    DirectoryPanel(boolean rooms) {
        super(new BorderLayout(8, 8));
        this.rooms = rooms;
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        String[] columns = rooms ? new String[]{"Mã phòng","Tên phòng","Khu","Giới tính","Loại","Sức chứa","Đơn giá","Trạng thái"}
                : new String[]{"Mã SV","Họ tên","Giới tính","Điện thoại","Email","Lớp","Khoa","Ưu tiên","Giảm (%)"};
        rows = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(rows);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        var sorter = new TableRowSorter<>(rows);
        table.setRowSorter(sorter);
        JTextField search = new JTextField(12);
        Runnable filter = () -> sorter.setRowFilter(RowFilter.regexFilter("(?iu)" + Pattern.quote(search.getText().trim())));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.add(search);
        search.addActionListener(e -> filter.run());
        button(bar, "Tìm", filter::run);
        button(bar, "Tải lại", this::refresh);
        button(bar, "Thêm", () -> edit(true));
        button(bar, "Sửa", () -> edit(false));
        button(bar, "Xóa", this::removeSelected);
        if (!rooms) {
            button(bar, "Xuất CSV", () -> csv(false));
            button(bar, "Đọc CSV", () -> csv(true));
        }
        add(bar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    /** Chọn tệp trong thư mục data và xử lý đọc hoặc xuất danh sách sinh viên. */
    private void csv(boolean reading) {
        java.nio.file.Path dataDirectory = java.nio.file.Path.of("data").toAbsolutePath().normalize();
        try {
            java.nio.file.Files.createDirectories(dataDirectory);
        } catch (java.io.IOException ex) {
            JOptionPane.showMessageDialog(this, "Không thể tạo thư mục data: " + ex.getMessage(),
                    "Lỗi CSV", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser(dataDirectory.toFile());
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV UTF-8", "csv"));
        if (!reading) chooser.setSelectedFile(dataDirectory.resolve("sinhvien.csv").toFile());
        int choice = reading ? chooser.showOpenDialog(this) : chooser.showSaveDialog(this);
        if (choice != JFileChooser.APPROVE_OPTION) return;
        java.nio.file.Path selectedPath = chooser.getSelectedFile().toPath();
        if (!reading && !selectedPath.toString().toLowerCase(java.util.Locale.ROOT).endsWith(".csv"))
            selectedPath = java.nio.file.Path.of(selectedPath + ".csv");
        final java.nio.file.Path path = selectedPath;
        if (!reading && java.nio.file.Files.exists(path)
                && JOptionPane.showConfirmDialog(this, "Ghi đè tệp đã tồn tại?", "Xuất CSV",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        // Chụp các dòng đang hiển thị theo đúng thứ tự của bảng sau khi lọc và sắp xếp.
        java.util.List<String[]> snapshot = new java.util.ArrayList<>();
        if (!reading) {
            for (int r = 0; r < table.getRowCount(); r++) {
                String[] values = new String[rows.getColumnCount()];
                int modelRow = table.convertRowIndexToModel(r);
                for (int c = 0; c < values.length; c++)
                    values[c] = java.util.Objects.toString(rows.getValueAt(modelRow, c), "");
                snapshot.add(values);
            }
        }
        // Đọc hoặc ghi tệp ở luồng nền để giao diện vẫn phản hồi.
        new SwingWorker<java.util.List<String[]>, Void>() {
            protected java.util.List<String[]> doInBackground() throws Exception {
                if (reading) return StudentCsv.read(path);
                StudentCsv.write(path, snapshot);
                return snapshot;
            }
            protected void done() {
                try {
                    var result = get();
                    // Dữ liệu đọc từ tệp được đưa vào bảng xem riêng.
                    if (reading) {
                        DefaultTableModel preview = new DefaultTableModel(StudentCsv.HEADER, 0) {
                            public boolean isCellEditable(int row, int column) { return false; }
                        };
                        for (String[] record : result) preview.addRow(record);
                        JTable previewTable = new JTable(preview);
                        previewTable.setAutoCreateRowSorter(true);
                        JScrollPane scroll = new JScrollPane(previewTable);
                        scroll.setPreferredSize(new Dimension(950, 400));
                        JOptionPane.showMessageDialog(DirectoryPanel.this, scroll,
                                "CSV — " + result.size() + " sinh viên (xem dữ liệu từ tệp)",
                                JOptionPane.PLAIN_MESSAGE);
                    } else JOptionPane.showMessageDialog(DirectoryPanel.this,
                            "Đã xuất " + result.size() + " sinh viên đang hiển thị.\n" + path);
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                    JOptionPane.showMessageDialog(DirectoryPanel.this, cause.getMessage(),
                            "Lỗi CSV", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private interface Action { void run() throws SQLException; }
    private void button(JPanel bar, String title, Action action) {
        JButton b = new JButton(title);
        b.addActionListener(e -> {
            try { action.run(); }
            catch (SQLException | IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), title, JOptionPane.ERROR_MESSAGE);
            }
        });
        bar.add(b);
    }

    /** Nạp lại dữ liệu của danh mục hiện tại từ MySQL. */
    void refresh() throws SQLException {
        rows.setRowCount(0);
        if (rooms) {
            for (var p : roomDao.getAll()) rows.addRow(new Object[]{p.getMaPhong(),p.getTenPhong(),p.getTenKhu(),
                    p.getGioiTinhKhu(),p.getLoaiPhong(),p.getSucChua(),p.getDonGiaThang(),p.getTinhTrangPhong()});
        } else {
            for (var s : studentDao.getAll()) rows.addRow(new Object[]{s.getMaSV(),s.getHoTen(),s.getGioiTinh(),
                    s.getSoDienThoai(),s.getEmail(),s.getLop(),s.getKhoa(),s.getDoiTuongUuTien(),s.getTyLeMienGiam()});
        }
    }

    /** Đổi chỉ số dòng hiển thị sang dòng dữ liệu gốc để thao tác đúng bản ghi sau khi lọc hoặc sắp xếp. */
    private int selected() {
        if (table.getSelectedRow() < 0) throw new IllegalArgumentException("Hãy chọn một dòng.");
        return table.convertRowIndexToModel(table.getSelectedRow());
    }

    private void removeSelected() throws SQLException {
        String id = rows.getValueAt(selected(), 0).toString();
        if (JOptionPane.showConfirmDialog(this, "Xóa " + id + "?", "Xóa", JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) return;
        boolean removed = rooms ? roomDao.delete(id) : studentDao.delete(id);
        if (!removed) throw new IllegalArgumentException("Bản ghi đã bị xóa.");
        refresh();
    }

    /** Dùng chung biểu mẫu thêm và sửa. Kiểm tra dữ liệu theo loại danh mục trước khi lưu. */
    private void edit(boolean creating) throws SQLException {
        int row = creating ? -1 : selected();
        int count = rooms ? 7 : 9;
        JTextField[] fields = new JTextField[count];
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
        for (int i = 0; i < count; i++) {
            Object value = creating ? null : rows.getValueAt(row, i);
            fields[i] = new JTextField(value == null ? "" : value.toString(), 18);
            form.add(new JLabel(rows.getColumnName(i)));
            form.add(fields[i]);
        }
        fields[0].setEditable(creating);
        int genderIndex = rooms ? 3 : 2;
        JComboBox<String> gender = new JComboBox<>(new String[]{"Nam","Nữ"});
        if (!creating) gender.setSelectedItem(fields[genderIndex].getText());
        form.remove(2 * genderIndex + 1);
        form.add(gender, 2 * genderIndex + 1);
        JPasswordField password = new JPasswordField();
        if (creating && !rooms) {
            fields[8].setText("0");
            form.add(new JLabel("Mật khẩu ban đầu"));
            form.add(password);
        }
        if (JOptionPane.showConfirmDialog(this, form, creating ? "Thêm mới" : "Cập nhật",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        String[] v = java.util.Arrays.stream(fields).map(f -> f.getText().trim()).toArray(String[]::new);
        v[genderIndex] = (String)gender.getSelectedItem();
        if (v[0].isEmpty() || v[1].isEmpty()) throw new IllegalArgumentException("Cần nhập mã và tên.");
        boolean saved;
        if (rooms) {
            int capacity = Integer.parseInt(v[5]);
            BigDecimal price = new BigDecimal(v[6]);
            int occupied = creating ? 0 : roomDao.demDangO(v[0]);
            if (capacity <= 0 || capacity < occupied || price.signum() < 0 || v[2].isBlank() || v[4].isBlank())
                throw new IllegalArgumentException("Kiểm tra khu, loại phòng, sức chứa và đơn giá.");
            if (occupied > 0 && !v[3].equals(rows.getValueAt(row,3)))
                throw new IllegalArgumentException("Phòng đang có người ở, chưa thể đổi giới tính khu.");
            PHONG p = new PHONG(v[0],v[1],v[2],v[3],v[4],capacity,price,occupied == capacity ? "Hết chỗ" : "Còn chỗ");
            saved = creating ? roomDao.insert(p) : roomDao.update(p);
        } else {
            BigDecimal discount = new BigDecimal(v[8]);
            if (discount.signum() < 0 || discount.compareTo(BigDecimal.valueOf(100)) > 0)
                throw new IllegalArgumentException("Mức giảm phải từ 0 đến 100%.");
            SINHVIEN old = creating ? null : studentDao.getById(v[0]);
            if (!creating && old == null) throw new IllegalArgumentException("Sinh viên đã bị xóa.");
            String secret = creating ? new String(password.getPassword()) : old.getMatKhau();
            if (secret.isBlank()) throw new IllegalArgumentException("Cần nhập mật khẩu ban đầu.");
            SINHVIEN s = new SINHVIEN(v[0],v[1],v[2],v[3],v[4],v[5],v[6],v[7],discount,secret);
            saved = creating ? studentDao.insert(s) : studentDao.update(s);
        }
        if (!saved) throw new IllegalArgumentException("Không tìm thấy bản ghi cần lưu.");
        refresh();
    }
}

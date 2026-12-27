
package ui;

import Model.PHONG;
import Model.SINHVIEN;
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
import java.util.List;

/**
 * Giao diện Quản lý sinh viên đồng bộ Design System KTX UTT.
 * Kết nối trực tiếp DormDataStore (MySQL hau hoặc dữ liệu mẫu chuẩn SQL).
 */
public class StudentManagementPanel extends JPanel {
    private final DormDataStore store = DormDataStore.getInstance();
    private final boolean canEdit;

    private RoundedTextField searchField;
    private JComboBox<String> roomFilter;
    private JComboBox<String> statusFilter;
    private DefaultTableModel tableModel;
    private JTable studentTable;

    private StatCard totalCard;
    private StatCard stayingCard;
    private StatCard pendingCard;
    private StatCard inactiveCard;

    public StudentManagementPanel(UserSession session) {
        String role = session == null ? "ADMIN" : session.getRole();
        this.canEdit = "ADMIN".equalsIgnoreCase(role)
                || "HOSO".equalsIgnoreCase(role);

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BLUSH_BG);

        add(createFilterBar(), BorderLayout.NORTH);
        add(createBody(), BorderLayout.CENTER);

        store.addChangeListener(this::refreshData);
        refreshRoomFilterItems();
        refreshData();
    }

    public StudentManagementPanel() {
        this(null);
    }

    private JPanel createFilterBar() {
        RoundedCardPanel bar = new RoundedCardPanel(
                16, Theme.CARD_WHITE, Theme.WARM_PEACH
        );
        bar.setLayout(new BorderLayout(12, 0));
        bar.setBorder(new EmptyBorder(10, 14, 12, 14));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);

        searchField = new RoundedTextField(
                "Tìm mã SV, họ tên, lớp, khoa..."
        );
        searchField.setPreferredSize(new Dimension(235, 36));

        roomFilter = Theme.createComboBox(
                new String[]{"Tất cả phòng"}
        );
        roomFilter.setPreferredSize(new Dimension(135, 36));

        statusFilter = Theme.createComboBox(new String[]{
                "Tất cả trạng thái",
                "Đang ở",
                "Chờ duyệt",
                "Hết hạn",
                "Từ chối",
                "Chưa đăng ký"
        });
        statusFilter.setPreferredSize(new Dimension(150, 36));

        left.add(searchField);
        left.add(roomFilter);
        left.add(statusFilter);

        GradientButton addBtn = new GradientButton(
                "+ Thêm sinh viên",
                12,
                36,
                Theme.FONT_BUTTON_SM
        );
        addBtn.setPreferredSize(new Dimension(155, 36));
        addBtn.setEnabled(canEdit);

        if (!canEdit) {
            addBtn.setToolTipText(
                    "Chỉ vai trò ADMIN hoặc HOSO mới được thêm sinh viên."
            );
        }

        addBtn.addActionListener(e -> showStudentDialog(null));

        bar.add(left, BorderLayout.WEST);
        bar.add(addBtn, BorderLayout.EAST);

        Theme.attachLiveSearch(searchField, this::reloadTableRows);
        roomFilter.addActionListener(e -> reloadTableRows());
        statusFilter.addActionListener(e -> reloadTableRows());

        return bar;
    }

    private JPanel createBody() {
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        stats.setPreferredSize(new Dimension(0, 92));

        totalCard = new StatCard(
                "Tổng sinh viên", "00",
                "Hồ sơ toàn KTX", Theme.CORAL_PINK
        );

        stayingCard = new StatCard(
                "Đang nội trú", "00",
                "Có hợp đồng đã duyệt", Theme.SUCCESS_GREEN
        );

        pendingCard = new StatCard(
                "Chờ duyệt", "00",
                "Đang chờ xếp phòng", Theme.APRICOT
        );

        inactiveCard = new StatCard(
                "Hết hạn / Khác", "00",
                "Chưa ở hoặc từ chối", Theme.TEXT_MUTED
        );

        stats.add(totalCard);
        stats.add(stayingCard);
        stats.add(pendingCard);
        stats.add(inactiveCard);

        body.add(stats, BorderLayout.NORTH);
        body.add(createTableCard(), BorderLayout.CENTER);

        return body;
    }

    private JPanel createTableCard() {
        RoundedCardPanel card = new RoundedCardPanel(
                16, Theme.CARD_WHITE, Theme.WARM_PEACH
        );
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        String[] columns = {
                "Mã SV", "Họ và tên", "Giới tính", "Lớp",
                "Khoa", "Phòng", "Miễn giảm", "Trạng thái"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = Theme.createStyledTable(tableModel, 7);
        Theme.centerColumns(studentTable, 0, 2, 3, 5, 6);

        int[] widths = {105, 155, 68, 82, 130, 72, 76, 105};

        for (int i = 0; i < widths.length; i++) {
            studentTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        card.add(
                Theme.createTableScrollPane(studentTable),
                BorderLayout.CENTER
        );

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 2)
        );
        actions.setOpaque(false);

        JButton viewBtn = Theme.createSoftButton(
                "Xem chi tiết",
                Theme.BLUSH_BG,
                Theme.TEXT_PRIMARY
        );

        JButton editBtn = Theme.createSoftButton(
                "Chỉnh sửa",
                Theme.SOFT_ROSE,
                Theme.TEXT_PRIMARY
        );

        JButton deleteBtn = Theme.createSoftButton(
                "Xóa",
                Theme.PILL_RED_BG,
                Theme.PILL_RED_FG
        );

        editBtn.setEnabled(canEdit);
        deleteBtn.setEnabled(canEdit);

        if (!canEdit) {
            editBtn.setToolTipText(
                    "Chỉ vai trò ADMIN hoặc HOSO mới được sửa."
            );
            deleteBtn.setToolTipText(
                    "Chỉ vai trò ADMIN hoặc HOSO mới được xóa."
            );
        }

        viewBtn.addActionListener(e -> showSelectedStudent());
        editBtn.addActionListener(e -> editSelectedStudent());
        deleteBtn.addActionListener(e -> deleteSelectedStudent());

        actions.add(viewBtn);
        actions.add(editBtn);
        actions.add(deleteBtn);

        card.add(actions, BorderLayout.SOUTH);

        return card;
    }

    private void refreshRoomFilterItems() {
        Object prev = roomFilter.getSelectedItem();

        roomFilter.removeAllItems();
        roomFilter.addItem("Tất cả phòng");
        roomFilter.addItem("—");

        for (PHONG p : store.getAllRooms()) {
            roomFilter.addItem(p.getMaPhong());
        }

        if (prev != null) {
            roomFilter.setSelectedItem(prev);
        }
    }

    public void refreshData() {
        refreshRoomFilterItems();

        List<SINHVIEN> all = store.getAllStudents();

        int staying = 0;
        int pending = 0;
        int other = 0;

        for (SINHVIEN sv : all) {
            String st = store.getStudentDisplayStatus(sv.getMaSV());

            if ("Đang ở".equals(st)) {
                staying++;
            } else if ("Chờ duyệt".equals(st)) {
                pending++;
            } else {
                other++;
            }
        }

        totalCard.setValue(String.format("%02d", all.size()));
        stayingCard.setValue(String.format("%02d", staying));
        pendingCard.setValue(String.format("%02d", pending));
        inactiveCard.setValue(String.format("%02d", other));

        reloadTableRows();
    }

    private void reloadTableRows() {
        tableModel.setRowCount(0);

        String kw = searchField.getText().trim().toLowerCase();
        String room = (String) roomFilter.getSelectedItem();
        String status = (String) statusFilter.getSelectedItem();

        for (SINHVIEN sv : store.getAllStudents()) {
            String curRoom = store.getStudentCurrentRoom(sv.getMaSV());
            String curStatus = store.getStudentDisplayStatus(sv.getMaSV());

            boolean matchKw = kw.isEmpty()
                    || sv.getMaSV().toLowerCase().contains(kw)
                    || sv.getHoTen().toLowerCase().contains(kw)
                    || (sv.getLop() != null
                    && sv.getLop().toLowerCase().contains(kw))
                    || (sv.getKhoa() != null
                    && sv.getKhoa().toLowerCase().contains(kw));

            boolean matchRoom = room == null
                    || "Tất cả phòng".equals(room)
                    || room.equals(curRoom);

            boolean matchStatus = status == null
                    || "Tất cả trạng thái".equals(status)
                    || status.equals(curStatus);

            if (matchKw && matchRoom && matchStatus) {
                BigDecimal discount = sv.getTyLeMienGiam();

                String mg = (discount == null
                        ? "0"
                        : discount.stripTrailingZeros().toPlainString()) + "%";

                tableModel.addRow(new Object[]{
                        sv.getMaSV(),
                        sv.getHoTen(),
                        sv.getGioiTinh(),
                        sv.getLop(),
                        sv.getKhoa(),
                        curRoom,
                        mg,
                        curStatus
                });
            }
        }
    }

    /**
     * Lấy sinh viên đang được chọn trên bảng.
     * Chuyển chỉ số dòng hiển thị về chỉ số dòng model
     * để tránh chọn nhầm khi bảng được sắp xếp.
     */
    private SINHVIEN getSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn một sinh viên trong bảng.",
                    "Chưa chọn dòng",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        int row = studentTable.convertRowIndexToModel(selectedRow);

        String maSV = String.valueOf(
                tableModel.getValueAt(row, 0)
        );

        return store.getStudentById(maSV);
    }

    private void showSelectedStudent() {
        SINHVIEN sv = getSelectedStudent();

        if (sv == null) return;

        BigDecimal discount = sv.getTyLeMienGiam();

        String discountText = discount == null
                ? "0"
                : discount.stripTrailingZeros().toPlainString();

        String detail = "Mã sinh viên: " + sv.getMaSV()
                + "\nHọ và tên: " + sv.getHoTen()
                + "\nGiới tính: " + valueOrDash(sv.getGioiTinh())
                + "\nSố điện thoại: " + valueOrDash(sv.getSoDienThoai())
                + "\nEmail: " + valueOrDash(sv.getEmail())
                + "\nLớp: " + valueOrDash(sv.getLop())
                + "\nKhoa: " + valueOrDash(sv.getKhoa())
                + "\nĐối tượng ưu tiên: "
                + (sv.getDoiTuongUuTien() == null
                || sv.getDoiTuongUuTien().isEmpty()
                ? "Không" : sv.getDoiTuongUuTien())
                + "\nTỷ lệ miễn giảm: " + discountText + "%"
                + "\nPhòng hiện tại: "
                + store.getStudentCurrentRoom(sv.getMaSV())
                + "\nTrạng thái nội trú: "
                + store.getStudentDisplayStatus(sv.getMaSV());

        JOptionPane.showMessageDialog(
                this,
                detail,
                "Chi tiết sinh viên",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void editSelectedStudent() {
        SINHVIEN sv = getSelectedStudent();

        if (sv != null) {
            showStudentDialog(sv);
        }
    }

    private void deleteSelectedStudent() {
        SINHVIEN sv = getSelectedStudent();

        if (sv == null) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa sinh viên "
                        + sv.getMaSV() + " - " + sv.getHoTen() + "?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            store.deleteStudent(sv.getMaSV());

            JOptionPane.showMessageDialog(
                    this,
                    "Đã xóa sinh viên " + sv.getMaSV() + "."
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Không thể xóa",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void showStudentDialog(SINHVIEN editing) {
        boolean isEdit = editing != null;

        JTextField idField = new JTextField(
                isEdit ? editing.getMaSV() : ""
        );
        idField.setEditable(!isEdit);

        JTextField nameField = new JTextField(
                isEdit ? editing.getHoTen() : ""
        );

        JComboBox<String> genderBox = new JComboBox<>(
                new String[]{"Nam", "Nữ"}
        );

        JTextField phoneField = new JTextField(
                isEdit && editing.getSoDienThoai() != null
                        ? editing.getSoDienThoai() : ""
        );

        JTextField emailField = new JTextField(
                isEdit && editing.getEmail() != null
                        ? editing.getEmail() : ""
        );

        JTextField classField = new JTextField(
                isEdit && editing.getLop() != null
                        ? editing.getLop() : ""
        );

        JTextField facultyField = new JTextField(
                isEdit && editing.getKhoa() != null
                        ? editing.getKhoa() : ""
        );

        JTextField priorityField = new JTextField(
                isEdit && editing.getDoiTuongUuTien() != null
                        ? editing.getDoiTuongUuTien() : ""
        );

        JTextField discountField = new JTextField(
                isEdit && editing.getTyLeMienGiam() != null
                        ? editing.getTyLeMienGiam()
                        .stripTrailingZeros().toPlainString()
                        : "0"
        );

        if (isEdit && editing.getGioiTinh() != null) {
            genderBox.setSelectedItem(editing.getGioiTinh());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));

        form.add(new JLabel("Mã sinh viên (*):"));
        form.add(idField);

        form.add(new JLabel("Họ và tên (*):"));
        form.add(nameField);

        form.add(new JLabel("Giới tính:"));
        form.add(genderBox);

        form.add(new JLabel("Số điện thoại:"));
        form.add(phoneField);

        form.add(new JLabel("Email:"));
        form.add(emailField);

        form.add(new JLabel("Lớp:"));
        form.add(classField);

        form.add(new JLabel("Khoa:"));
        form.add(facultyField);

        form.add(new JLabel("Đối tượng ưu tiên:"));
        form.add(priorityField);

        form.add(new JLabel("Tỷ lệ miễn giảm (%):"));
        form.add(discountField);

        int res = JOptionPane.showConfirmDialog(
                this,
                form,
                isEdit ? "Chỉnh sửa sinh viên" : "Thêm sinh viên mới",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (res != JOptionPane.OK_OPTION) return;

        try {
            String maSV = idField.getText().trim();
            String hoTen = nameField.getText().trim();
            String sdt = phoneField.getText().trim();
            String email = emailField.getText().trim();

            if (maSV.isEmpty() || hoTen.isEmpty()) {
                throw new IllegalArgumentException(
                        "Vui lòng nhập mã sinh viên và họ tên."
                );
            }

            if (!sdt.isEmpty() && !sdt.matches("\\d{9,11}")) {
                throw new IllegalArgumentException(
                        "Số điện thoại phải gồm 9-11 chữ số."
                );
            }

            BigDecimal discount = new BigDecimal(
                    discountField.getText().trim()
            );

            if (discount.compareTo(BigDecimal.ZERO) < 0
                    || discount.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException(
                        "Tỷ lệ miễn giảm phải từ 0 đến 100."
                );
            }

            String priority = priorityField.getText().trim();
            String matKhau = isEdit
                    ? editing.getMatKhau()
                    : "123456";

            SINHVIEN sv = new SINHVIEN(
                    maSV,
                    hoTen,
                    (String) genderBox.getSelectedItem(),
                    sdt,
                    email,
                    classField.getText().trim(),
                    facultyField.getText().trim(),
                    priority.isEmpty() ? null : priority,
                    discount,
                    matKhau
            );

            if (isEdit) {
                store.updateStudent(sv);

                JOptionPane.showMessageDialog(
                        this,
                        "Đã cập nhật hồ sơ sinh viên " + maSV + "."
                );
            } else {
                store.addStudent(sv);

                JOptionPane.showMessageDialog(
                        this,
                        "Đã thêm sinh viên " + maSV
                                + " (mật khẩu mặc định: 123456)."
                );
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tỷ lệ miễn giảm phải là số hợp lệ.",
                    "Lỗi nhập liệu",
                    JOptionPane.WARNING_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Không thể lưu",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private String valueOrDash(String value) {
        return (value == null || value.trim().isEmpty())
                ? "—" : value;
    }
}

package ui;

import Dao.NHANVIENDAO;
import Dao.SINHVIENDAO;
import Model.UserSession;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

/** Trang hồ sơ cá nhân dùng chung cho sinh viên và nhân viên. */
final class ContactPanel extends JPanel {
    private final UserSession session;
    private final boolean student;
    private final JTextField phone = new JTextField(24);
    private final JTextField email = new JTextField(24);
    // Hiển thị diện ưu tiên và miễn giảm của sinh viên hoặc vai trò của nhân viên.
    private final JLabel details = new JLabel();
    private final JButton save = new JButton("Lưu thay đổi");

    ContactPanel(UserSession session) {
        super(new BorderLayout());
        this.session = session;
        student = session.getAccountType() == UserSession.AccountType.SINH_VIEN;
        JPanel form = new JPanel(new GridLayout(0, 2, 12, 10));
        form.setBorder(new EmptyBorder(24, 24, 24, 24));
        form.add(new JLabel("Họ tên")); form.add(new JLabel(session.getFullName()));
        form.add(new JLabel(student ? "Mã sinh viên" : "Mã nhân viên")); form.add(new JLabel(session.getId()));
        form.add(new JLabel(student ? "Lớp / Khoa" : "Chức vụ")); form.add(new JLabel(session.getExtraInfo()));
        form.add(new JLabel(student ? "Ưu tiên / Miễn giảm" : "Vai trò")); form.add(details);
        form.add(new JLabel("Số điện thoại")); form.add(phone);
        if (student) { form.add(new JLabel("Email")); form.add(email); }
        form.add(new JLabel()); form.add(save);
        add(form, BorderLayout.NORTH);
        save.addActionListener(e -> save());
    }

    /** Đọc hồ sơ từ MySQL và chỉ bật nút lưu khi tải được hồ sơ của tài khoản hiện tại. */
    void refresh() throws SQLException {
        save.setEnabled(false);
        phone.setText(""); email.setText(""); details.setText("");
        if (student) {
            var s = new SINHVIENDAO().getById(session.getId());
            if (s == null) throw new SQLException("Không tìm thấy hồ sơ.");
            phone.setText(s.getSoDienThoai()); email.setText(s.getEmail());
            details.setText((s.getDoiTuongUuTien() == null ? "Không" : s.getDoiTuongUuTien()) + " / " + s.getTyLeMienGiam() + "%");
        } else {
            var n = new NHANVIENDAO().getById(session.getId());
            if (n == null) throw new SQLException("Không tìm thấy hồ sơ.");
            phone.setText(n.getSoDienThoai()); details.setText(n.getVaiTro());
        }
        save.setEnabled(true);
    }

    /** Kiểm tra định dạng thông tin liên hệ và cập nhật hồ sơ theo mã của phiên hiện tại. */
    private void save() {
        String number = phone.getText().trim(), address = email.getText().trim();
        if ((!number.isEmpty() && !number.matches("[+]?[0-9]{8,14}"))
                || (student && !address.isEmpty() && !address.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))) {
            JOptionPane.showMessageDialog(this, "Kiểm tra lại số điện thoại và email.");
            return;
        }
        try {
            boolean saved = student ? new SINHVIENDAO().updateContact(session.getId(), number, address)
                    : new NHANVIENDAO().updateContact(session.getId(), number);
            JOptionPane.showMessageDialog(this, saved ? "Đã lưu thông tin liên hệ." : "Không tìm thấy hồ sơ.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cập nhật hồ sơ", JOptionPane.ERROR_MESSAGE);
        }
    }
}

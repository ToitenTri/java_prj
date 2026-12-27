package ui;

import Model.NHANVIEN;
import Model.UserSession;
import ui.Theme.GradientButton;
import ui.Theme.RoundedCardPanel;
import ui.Theme.RoundedPasswordField;
import ui.Theme.RoundedTextField;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Hồ sơ cá nhân Nhân viên — đồng bộ Design System KTX UTT.
 * Không hiển thị mật khẩu dạng plain-text; hỗ trợ cập nhật SĐT và đổi mật khẩu.
 */
public class StaffProfilePanel extends JPanel {
    private final DormDataStore store = DormDataStore.getInstance();
    private final UserSession session;
    private RoundedTextField phoneField;

    public StaffProfilePanel(UserSession session) {
        this.session = session;
        setLayout(new BorderLayout());
        setBackground(Theme.BLUSH_BG);
        add(buildCard(), BorderLayout.CENTER);
    }

    private JPanel buildCard() {
        String maNV = session == null ? "NV01" : session.getId();
        NHANVIEN nv = store.getStaffById(maNV);

        String fullName = nv != null ? nv.getHoTen() : (session == null ? "Nhân viên" : session.getFullName());
        String chucVu = nv != null ? nv.getChucVu() : (session == null ? "Ban quản lý KTX" : session.getExtraInfo());
        String tenTK = nv != null ? nv.getTenTK() : (session == null ? "admin" : session.getUsername());
        String vaiTro = nv != null ? nv.getVaiTro() : (session == null ? "ADMIN" : session.getRole());
        String sdt = nv != null && nv.getSoDienThoai() != null ? nv.getSoDienThoai() : "";

        RoundedCardPanel card = new RoundedCardPanel(18, Theme.CARD_WHITE, Theme.WARM_PEACH);
        card.setLayout(new BorderLayout(0, 16));
        card.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JLabel title = new JLabel("Thông tin Nhân viên (" + maNV + ")");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Theme.TEXT_PRIMARY);
        head.add(title, BorderLayout.WEST);
        head.add(Theme.createBadge(vaiTro, Theme.SOFT_ROSE, Theme.TEXT_PRIMARY), BorderLayout.EAST);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        addRow(form, "Mã nhân viên:", maNV, true);
        addRow(form, "Họ và tên:", fullName, true);
        addRow(form, "Tên tài khoản:", tenTK, true);
        addRow(form, "Chức vụ:", chucVu, true);
        addRow(form, "Vai trò hệ thống:", vaiTro, true);

        phoneField = new RoundedTextField("Nhập số điện thoại");
        phoneField.setText(sdt);
        phoneField.setPreferredSize(new Dimension(0, 38));
        addInputRow(form, "Số điện thoại:", phoneField, true);

        JPanel passRow = new JPanel(new GridLayout(1, 2, 16, 0));
        passRow.setOpaque(false);
        passRow.setBorder(new EmptyBorder(10, 0, 10, 0));
        JLabel passLbl = new JLabel("Mật khẩu:");
        passLbl.setFont(Theme.FONT_SMALL);
        passLbl.setForeground(Theme.TEXT_MUTED);
        JPanel passRight = new JPanel(new BorderLayout(10, 0));
        passRight.setOpaque(false);
        JLabel masked = new JLabel("••••••••");
        masked.setFont(Theme.FONT_LABEL);
        masked.setForeground(Theme.TEXT_PRIMARY);
        JButton changePassBtn = Theme.createSoftButton("Đổi mật khẩu", Theme.BLUSH_BG, Theme.ACCENT_DARK);
        changePassBtn.addActionListener(e -> openChangePasswordDialog(maNV));
        passRight.add(masked, BorderLayout.WEST);
        passRight.add(changePassBtn, BorderLayout.EAST);
        passRow.add(passLbl);
        passRow.add(passRight);
        form.add(passRow);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);
        GradientButton saveBtn = new GradientButton("Lưu thay đổi", 12, 42, Theme.FONT_BUTTON_SM);
        saveBtn.setPreferredSize(new Dimension(165, 42));
        saveBtn.addActionListener(e -> {
            try {
                store.updateStaffPhone(maNV, phoneField.getText().trim());
                JOptionPane.showMessageDialog(this,
                        "Đã cập nhật số điện thoại của " + fullName + "!",
                        "Cập nhật thành công", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
            }
        });
        footer.add(saveBtn);

        card.add(head, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void openChangePasswordDialog(String maNV) {
        RoundedPasswordField oldField = new RoundedPasswordField("Mật khẩu hiện tại");
        RoundedPasswordField newField = new RoundedPasswordField("Mật khẩu mới (>= 4 ký tự)");
        RoundedPasswordField confirmField = new RoundedPasswordField("Xác nhận mật khẩu mới");
        oldField.setPreferredSize(new Dimension(240, 38));
        newField.setPreferredSize(new Dimension(240, 38));
        confirmField.setPreferredSize(new Dimension(240, 38));

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.add(new JLabel("Mật khẩu hiện tại:")); form.add(oldField);
        form.add(new JLabel("Mật khẩu mới:")); form.add(newField);
        form.add(new JLabel("Nhập lại mật khẩu mới:")); form.add(confirmField);

        int res = JOptionPane.showConfirmDialog(this, form,
                "Đổi mật khẩu nhân viên", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        String oldP = new String(oldField.getPassword());
        String newP = new String(newField.getPassword());
        String confirmP = new String(confirmField.getPassword());
        if (!newP.equals(confirmP)) {
            JOptionPane.showMessageDialog(this, "Mật khẩu xác nhận không khớp.",
                    "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            store.changeStaffPassword(maNV, oldP, newP);
            JOptionPane.showMessageDialog(this, "Đổi mật khẩu thành công!",
                    "Hoàn tất", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Không thể đổi mật khẩu", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void addRow(JPanel form, String k, String v, boolean withDivider) {
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                withDivider ? BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BLUSH_BG) : BorderFactory.createEmptyBorder(),
                new EmptyBorder(10, 0, 10, 0)
        ));
        JLabel kl = new JLabel(k);
        kl.setFont(Theme.FONT_SMALL);
        kl.setForeground(Theme.TEXT_MUTED);
        JLabel vl = new JLabel(v);
        vl.setFont(Theme.FONT_LABEL);
        vl.setForeground(Theme.TEXT_PRIMARY);
        row.add(kl);
        row.add(vl);
        form.add(row);
    }

    private void addInputRow(JPanel form, String k, JComponent input, boolean withDivider) {
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                withDivider ? BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BLUSH_BG) : BorderFactory.createEmptyBorder(),
                new EmptyBorder(8, 0, 8, 0)
        ));
        JLabel kl = new JLabel(k);
        kl.setFont(Theme.FONT_SMALL);
        kl.setForeground(Theme.TEXT_MUTED);
        row.add(kl);
        row.add(input);
        form.add(row);
    }
}


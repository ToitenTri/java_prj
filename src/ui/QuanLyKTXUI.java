package ui;

import Model.UserSession;

import javax.swing.*;

/**
 * Wrapper tương thích cho run configuration "QuanLyKTXUI".
 * Mở trực tiếp EmployeeDashboardFrame đồng bộ Design System và dữ liệu chuẩn SQL.
 */
public class QuanLyKTXUI extends EmployeeDashboardFrame {
    public QuanLyKTXUI() {
        super(new UserSession(
                UserSession.AccountType.NHAN_VIEN,
                "NV01", "admin", "Nguyễn Văn Hùng", "ADMIN", "Lãnh đạo BQL KTX"
        ), EmployeeDashboardFrame.PAGE_CONTRACTS);
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new QuanLyKTXUI().setVisible(true);
        });
    }
}

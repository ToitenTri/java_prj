package ui;

import Model.UserSession;

import javax.swing.*;

/**
 * Wrapper tương thích cho run configuration "QuanLyPhongFrame".
 * Mở trực tiếp tab Quản lý phòng trong EmployeeDashboardFrame đồng bộ Design System.
 */
public class QuanLyPhongFrame extends EmployeeDashboardFrame {
    public QuanLyPhongFrame() {
        super(new UserSession(
                UserSession.AccountType.NHAN_VIEN,
                "NV03", "quanly", "Trần Minh Quân", "QUANLY", "Tổ Quản lý tòa nhà"
        ), EmployeeDashboardFrame.PAGE_ROOMS);
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new QuanLyPhongFrame().setVisible(true);
        });
    }
}

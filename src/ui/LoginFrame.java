package ui;

import dao.AuthService;
import model.UserSession;
import model.UserSession.AccountType;
import ui.Theme.GradientButton;
import ui.Theme.RoundedCardPanel;
import ui.Theme.RoundedPasswordField;
import ui.Theme.RoundedTextField;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Màn hình Đăng nhập Desktop cho Hệ thống Quản lý Ký túc xá UTT.
 * Sử dụng bảng màu: #FEB4A7, #FED5CD, #F8EDEB, #FADBC6, #FFC69E.
 */
public class LoginFrame extends JFrame {
    private final AuthService authService = new AuthService();
    private AccountType selectedType = AccountType.SINH_VIEN;

    private JButton studentTabBtn;
    private JButton staffTabBtn;
    private JLabel usernameLabel;
    private RoundedTextField usernameField;
    private RoundedPasswordField passwordField;
    private JButton togglePasswordBtn;
    private JCheckBox rememberCheckBox;
    private JLabel statusLabel;
    private GradientButton loginButton;
    private boolean passwordVisible = false;

    public LoginFrame() {
        setTitle("Ký Túc Xá UTT — Đăng nhập hệ thống");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 650);
        setMinimumSize(new Dimension(960, 580));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BLUSH_BG);

        root.add(createLeftBrandingPanel(), BorderLayout.WEST);
        root.add(createRightFormPanel(), BorderLayout.CENTER);

        setContentPane(root);
        getRootPane().setDefaultButton(loginButton);
        updateRoleUI();
    }

    private JPanel createLeftBrandingPanel() {
        JPanel left = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                LinearGradientPaint lgp = new LinearGradientPaint(
                        0, 0, w, h,
                        new float[]{0.0f, 0.35f, 0.7f, 1.0f},
                        new Color[]{Theme.SOFT_ROSE, Theme.WARM_PEACH, Theme.APRICOT, Theme.CORAL_PINK}
                );
                g2.setPaint(lgp);
                g2.fillRect(0, 0, w, h);

                Theme.drawWaterWave(g2, w, h, h * 0.16, h * 0.08, 0.25,
                        new Color(248, 237, 235, 55), new Color(255, 255, 255, 65), true);
                Theme.drawWaterWave(g2, w, h, h * 0.52, h * 0.10, 0.65,
                        new Color(254, 180, 167, 50), new Color(255, 255, 255, 50), false);
                Theme.drawWaterWave(g2, w, h, h * 0.68, h * 0.11, 0.35,
                        new Color(248, 237, 235, 75), new Color(255, 255, 255, 80), false);
                Theme.drawWaterWave(g2, w, h, h * 0.82, h * 0.09, 0.78,
                        new Color(248, 237, 235, 115), new Color(255, 255, 255, 95), false);

                GradientPaint edgeBlend = new GradientPaint(
                        w - 55, 0, new Color(248, 237, 235, 0),
                        w, 0, new Color(248, 237, 235, 155)
                );
                g2.setPaint(edgeBlend);
                g2.fillRect(w - 55, 0, 55, h);

                g2.dispose();
            }
        };

        left.setPreferredSize(new Dimension(450, 0));
        left.setLayout(new GridBagLayout());
        left.setBorder(new EmptyBorder(26, 40, 24, 40));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel iconBadge = Theme.createLogoPanel(126, 84);

        JLabel heroTitle = new JLabel("<html>Hệ Thống Quản Lý<br>Ký Túc Xá UTT</html>");
        heroTitle.setFont(new Font("SansSerif", Font.BOLD, 30));
        heroTitle.setForeground(Theme.TEXT_PRIMARY);
        heroTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heroDesc = new JLabel("<html>Nền tảng quản lý nội trú tập trung dành cho<br>Sinh viên và Ban Quản lý Ký túc xá.</html>");
        heroDesc.setFont(new Font("SansSerif", Font.PLAIN, 14));
        heroDesc.setForeground(new Color(78, 56, 58));
        heroDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(iconBadge);
        content.add(Box.createVerticalStrut(18));
        content.add(heroTitle);
        content.add(Box.createVerticalStrut(10));
        content.add(heroDesc);
        content.add(Box.createVerticalStrut(22));

        content.add(createFeaturePill("Quản lý Phòng & Tòa nhà", "Theo dõi sức chứa, đơn giá và tình trạng phòng A1, A2"));
        content.add(Box.createVerticalStrut(8));
        content.add(createFeaturePill("Hợp đồng & Xếp phòng", "Đăng ký nội trú, xét duyệt hồ sơ và miễn giảm ưu tiên"));
        content.add(Box.createVerticalStrut(8));
        content.add(createFeaturePill("Hóa đơn Điện - Nước", "Cập nhật chỉ số hàng tháng và theo dõi thanh toán"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        left.add(content, gbc);

        return left;
    }

    private JPanel createFeaturePill(String title, String subtitle) {
        JPanel pill = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(248, 237, 235, 175));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 14, 14));
                g2.setColor(new Color(255, 255, 255, 140));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 14, 14));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pill.setOpaque(false);
        pill.setLayout(new BoxLayout(pill, BoxLayout.Y_AXIS));
        pill.setBorder(new EmptyBorder(10, 14, 10, 14));
        pill.setAlignmentX(Component.LEFT_ALIGNMENT);
        pill.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JLabel titleLbl = new JLabel("• " + title);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        titleLbl.setForeground(Theme.TEXT_PRIMARY);

        JLabel subLbl = new JLabel("  " + subtitle);
        subLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        subLbl.setForeground(Theme.TEXT_MUTED);

        pill.add(titleLbl);
        pill.add(Box.createVerticalStrut(2));
        pill.add(subLbl);
        return pill;
    }

    private JPanel createRightFormPanel() {
        JPanel rightWrapper = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                Theme.drawWaterWave(g2, w, h, h * 0.76, h * 0.08, 0.3,
                        new Color(254, 213, 205, 55), null, false);
                Theme.drawWaterWave(g2, w, h, h * 0.87, h * 0.06, 0.7,
                        new Color(250, 219, 198, 65), null, false);
                g2.dispose();
            }
        };
        rightWrapper.setBackground(Theme.BLUSH_BG);
        rightWrapper.setBorder(new EmptyBorder(24, 32, 24, 32));

        RoundedCardPanel card = new RoundedCardPanel(24, Theme.CARD_WHITE, Theme.WARM_PEACH);
        card.setPreferredSize(new Dimension(455, 555));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(30, 36, 26, 36));

        JLabel title = new JLabel("Đăng nhập");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Chọn vai trò và nhập thông tin tài khoản của bạn");
        subtitle.setFont(Theme.FONT_SUBTITLE);
        subtitle.setForeground(Theme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(18));

        card.add(createRoleSwitcher());
        card.add(Box.createVerticalStrut(16));

        usernameLabel = new JLabel("Mã sinh viên");
        usernameLabel.setFont(Theme.FONT_LABEL);
        usernameLabel.setForeground(Theme.TEXT_PRIMARY);
        usernameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField = new RoundedTextField("VD: 74DCTT20001");
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        usernameField.setPreferredSize(new Dimension(0, 44));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(usernameLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(14));

        JLabel passLabel = new JLabel("Mật khẩu");
        passLabel.setFont(Theme.FONT_LABEL);
        passLabel.setForeground(Theme.TEXT_PRIMARY);
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel passwordWrapper = createPasswordFieldWithToggle();
        passwordWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(passLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(passwordWrapper);
        card.add(Box.createVerticalStrut(12));

        JPanel optionsRow = new JPanel(new BorderLayout());
        optionsRow.setOpaque(false);
        optionsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        optionsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        rememberCheckBox = new JCheckBox("Ghi nhớ đăng nhập");
        rememberCheckBox.setFont(Theme.FONT_SMALL);
        rememberCheckBox.setForeground(Theme.TEXT_MUTED);
        rememberCheckBox.setOpaque(false);
        rememberCheckBox.setFocusPainted(false);
        rememberCheckBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel forgotLink = new JLabel("Quên mật khẩu?");
        forgotLink.setFont(new Font("SansSerif", Font.BOLD, 12));
        forgotLink.setForeground(new Color(214, 114, 98));
        forgotLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        forgotLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                JOptionPane.showMessageDialog(
                        LoginFrame.this,
                        "Vui lòng liên hệ Tổ Hồ sơ - Ban Quản lý KTX UTT để được cấp lại mật khẩu.",
                        "Hỗ trợ mật khẩu",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });

        optionsRow.add(rememberCheckBox, BorderLayout.WEST);
        optionsRow.add(forgotLink, BorderLayout.EAST);
        card.add(optionsRow);
        card.add(Box.createVerticalStrut(8));

        statusLabel = new JLabel(" ");
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.ERROR_RED);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(statusLabel);
        card.add(Box.createVerticalStrut(8));

        loginButton = new GradientButton("Đăng nhập");
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.addActionListener(e -> handleLogin());
        card.add(loginButton);

        card.add(Box.createVerticalStrut(16));
        card.add(createQuickDemoPanel());

        rightWrapper.add(card);
        return rightWrapper;
    }

    private JPanel createRoleSwitcher() {
        JPanel container = new JPanel(new GridLayout(1, 2, 6, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BLUSH_BG);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 14, 14));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        container.setOpaque(false);
        container.setBorder(new EmptyBorder(4, 4, 4, 4));
        container.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        container.setPreferredSize(new Dimension(0, 44));
        container.setAlignmentX(Component.LEFT_ALIGNMENT);

        studentTabBtn = createTabButton("Sinh viên");
        staffTabBtn = createTabButton("Nhân viên KTX");

        studentTabBtn.addActionListener(e -> {
            selectedType = AccountType.SINH_VIEN;
            updateRoleUI();
        });
        staffTabBtn.addActionListener(e -> {
            selectedType = AccountType.NHAN_VIEN;
            updateRoleUI();
        });

        container.add(studentTabBtn);
        container.add(staffTabBtn);
        return container;
    }

    private JButton createTabButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                boolean active = Boolean.TRUE.equals(getClientProperty("active"));
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (active) {
                    g2.setColor(Theme.SOFT_ROSE);
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setForeground(Theme.TEXT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel createPasswordFieldWithToggle() {
        JPanel wrapper = new JPanel(null) {
            @Override
            public void doLayout() {
                int w = getWidth();
                int h = getHeight();
                passwordField.setBounds(0, 0, w, h);
                togglePasswordBtn.setBounds(w - 62, 4, 58, h - 8);
            }
        };
        wrapper.setOpaque(false);
        wrapper.setPreferredSize(new Dimension(0, 44));
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        passwordField = new RoundedPasswordField("Nhập mật khẩu");
        togglePasswordBtn = new JButton("Hiện");
        togglePasswordBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        togglePasswordBtn.setForeground(Theme.TEXT_MUTED);
        togglePasswordBtn.setHorizontalAlignment(SwingConstants.RIGHT);
        togglePasswordBtn.setMargin(new Insets(0, 0, 0, 0));
        togglePasswordBtn.setBorder(new EmptyBorder(0, 4, 0, 12));
        togglePasswordBtn.setFocusPainted(false);
        togglePasswordBtn.setBorderPainted(false);
        togglePasswordBtn.setContentAreaFilled(false);
        togglePasswordBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        togglePasswordBtn.addActionListener(e -> {
            passwordVisible = !passwordVisible;
            passwordField.setEchoChar(passwordVisible ? (char) 0 : '•');
            togglePasswordBtn.setText(passwordVisible ? "Ẩn" : "Hiện");
        });

        wrapper.add(togglePasswordBtn);
        wrapper.add(passwordField);
        return wrapper;
    }

    private JPanel createQuickDemoPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hint = new JLabel("Điền nhanh tài khoản mẫu (mật khẩu: 123456):");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hint.setForeground(Theme.TEXT_MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        chips.setOpaque(false);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);

        chips.add(createDemoChip("SV: 74DCTT20001", AccountType.SINH_VIEN, "74DCTT20001"));
        chips.add(createDemoChip("admin", AccountType.NHAN_VIEN, "admin"));
        chips.add(createDemoChip("hoso", AccountType.NHAN_VIEN, "hoso"));
        chips.add(createDemoChip("quanly", AccountType.NHAN_VIEN, "quanly"));
        chips.add(createDemoChip("thungan", AccountType.NHAN_VIEN, "thungan"));

        panel.add(hint);
        panel.add(Box.createVerticalStrut(4));
        panel.add(chips);
        return panel;
    }

    private JButton createDemoChip(String label, AccountType type, String user) {
        JButton chip = new JButton(label) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BLUSH_BG);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
                g2.setColor(Theme.SOFT_ROSE);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        chip.setFont(new Font("SansSerif", Font.BOLD, 11));
        chip.setForeground(Theme.TEXT_PRIMARY);
        chip.setBorder(new EmptyBorder(4, 10, 4, 10));
        chip.setFocusPainted(false);
        chip.setBorderPainted(false);
        chip.setContentAreaFilled(false);
        chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chip.addActionListener(e -> {
            selectedType = type;
            updateRoleUI();
            usernameField.setText(user);
            passwordField.setText("123456");
            statusLabel.setText(" ");
        });
        return chip;
    }

    private void updateRoleUI() {
        boolean isStudent = (selectedType == AccountType.SINH_VIEN);
        studentTabBtn.putClientProperty("active", isStudent);
        staffTabBtn.putClientProperty("active", !isStudent);
        studentTabBtn.repaint();
        staffTabBtn.repaint();

        if (isStudent) {
            usernameLabel.setText("Mã sinh viên");
            usernameField.setPlaceholder("VD: 74DCTT20001");
        } else {
            usernameLabel.setText("Tên tài khoản nhân viên");
            usernameField.setPlaceholder("VD: admin, hoso, quanly, thungan");
        }
        statusLabel.setText(" ");
    }

    private void handleLogin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            statusLabel.setForeground(Theme.ERROR_RED);
            statusLabel.setText("Vui lòng nhập đầy đủ tài khoản và mật khẩu.");
            return;
        }

        UserSession session = authService.authenticate(selectedType, user, pass);
        if (session == null) {
            statusLabel.setForeground(Theme.ERROR_RED);
            statusLabel.setText("Sai thông tin đăng nhập hoặc vai trò không khớp.");
            return;
        }

        statusLabel.setForeground(Theme.SUCCESS_GREEN);
        statusLabel.setText("Đăng nhập thành công! Xin chào " + session.getFullName());

        dispose();
        if (session.getAccountType() == AccountType.SINH_VIEN) {
            new StudentDashboardFrame(session).setVisible(true);
        } else {
            new EmployeeDashboardFrame(session).setVisible(true);
        }
    }
}

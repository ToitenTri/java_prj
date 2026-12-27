package ui;

import Dao.AuthService;
import Model.UserSession;
import Model.UserSession.AccountType;
import ui.Theme.GradientButton;
import ui.Theme.RoundedCardPanel;
import ui.Theme.RoundedPasswordField;
import ui.Theme.RoundedTextField;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;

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
        var prefs = java.util.prefs.Preferences.userNodeForPackage(LoginFrame.class);
        String remembered = prefs.get("lastUsername", "");
        if (!remembered.isEmpty()) {
            selectedType = prefs.getBoolean("lastStaff", false) ? AccountType.NHAN_VIEN : AccountType.SINH_VIEN;
            rememberCheckBox.setSelected(true);
            usernameField.setText(remembered);
        }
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

                // Gradient hòa sắc mượt giữa 5 tone: #FED5CD -> #FADBC6 -> #FFC69E -> #FEB4A7
                LinearGradientPaint lgp = new LinearGradientPaint(
                        0, 0, w, h,
                        new float[]{0.0f, 0.35f, 0.7f, 1.0f},
                        new Color[]{Theme.SOFT_ROSE, Theme.WARM_PEACH, Theme.APRICOT, Theme.CORAL_PINK}
                );
                g2.setPaint(lgp);
                g2.fillRect(0, 0, w, h);

                // Hiệu ứng lan nước (nhiều lớp sóng màu nước mềm mại)
                drawWaterWave(g2, w, h, h * 0.16, h * 0.08, 0.25,
                        new Color(248, 237, 235, 55), new Color(255, 255, 255, 65), true);
                drawWaterWave(g2, w, h, h * 0.52, h * 0.10, 0.65,
                        new Color(254, 180, 167, 50), new Color(255, 255, 255, 50), false);
                drawWaterWave(g2, w, h, h * 0.68, h * 0.11, 0.35,
                        new Color(248, 237, 235, 75), new Color(255, 255, 255, 80), false);
                drawWaterWave(g2, w, h, h * 0.82, h * 0.09, 0.78,
                        new Color(248, 237, 235, 115), new Color(255, 255, 255, 95), false);

                // Lớp chuyển mượt ở mép phải để hòa vào nền #F8EDEB của form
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

        // Logo UTT từ file "utt logo.png"
        BufferedImage uttLogo = loadTrimmedUttLogo();
        JPanel iconBadge = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                int w = getWidth();
                int h = getHeight();

                if (uttLogo != null) {
                    double scale = Math.min((double) w / uttLogo.getWidth(),
                                            (double) h / uttLogo.getHeight());
                    int drawW = (int) Math.round(uttLogo.getWidth() * scale);
                    int drawH = (int) Math.round(uttLogo.getHeight() * scale);
                    int x = (w - drawW) / 2;
                    int y = (h - drawH) / 2;

                    g2.drawImage(uttLogo, x, y, drawW, drawH, null);
                }

                g2.dispose();
            }
        };
        iconBadge.setOpaque(false);
        iconBadge.setMinimumSize(new Dimension(126, 84));
        iconBadge.setPreferredSize(new Dimension(126, 84));
        iconBadge.setMaximumSize(new Dimension(126, 84));
        iconBadge.setAlignmentX(Component.LEFT_ALIGNMENT);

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
                // Dải sóng lan nước nhẹ nhàng ở nền phải để đồng bộ với cột trái
                drawWaterWave(g2, w, h, h * 0.76, h * 0.08, 0.3,
                        new Color(254, 213, 205, 55), null, false);
                drawWaterWave(g2, w, h, h * 0.87, h * 0.06, 0.7,
                        new Color(250, 219, 198, 65), null, false);
                g2.dispose();
            }
        };
        rightWrapper.setBackground(Theme.BLUSH_BG);
        rightWrapper.setBorder(new EmptyBorder(24, 32, 24, 32));

        RoundedCardPanel card = new RoundedCardPanel(24, Theme.CARD_WHITE, Theme.WARM_PEACH);
        card.setPreferredSize(new Dimension(450, 540));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(32, 36, 28, 36));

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
        card.add(Box.createVerticalStrut(20));

        // Nút chọn loại tài khoản
        card.add(createRoleSwitcher());
        card.add(Box.createVerticalStrut(18));

        // Ô nhập mã sinh viên hoặc tên tài khoản nhân viên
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

        // Ô nhập mật khẩu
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

        // Hàng chứa tùy chọn ghi nhớ và liên kết quên mật khẩu
        JPanel optionsRow = new JPanel(new BorderLayout());
        optionsRow.setOpaque(false);
        optionsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        optionsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        rememberCheckBox = new JCheckBox("Ghi nhớ tài khoản");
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
        card.add(Box.createVerticalStrut(10));

        // Thông báo trạng thái đăng nhập
        statusLabel = new JLabel(" ");
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.ERROR_RED);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(statusLabel);
        card.add(Box.createVerticalStrut(8));

        // Nút đăng nhập
        loginButton = new GradientButton("Đăng nhập");
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.addActionListener(e -> handleLogin());
        card.add(loginButton);

        card.add(Box.createVerticalStrut(18));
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

    /** Kiểm tra dữ liệu nhập, xác thực qua MySQL và mở màn hình theo loại tài khoản. */
    private void handleLogin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            statusLabel.setForeground(Theme.ERROR_RED);
            statusLabel.setText("Vui lòng nhập đầy đủ tài khoản và mật khẩu.");
            return;
        }

        UserSession session;
        try {
            session = authService.authenticate(selectedType, user, pass);
        } catch (IllegalStateException ex) {
            statusLabel.setForeground(Theme.ERROR_RED);
            statusLabel.setText(ex.getMessage());
            return;
        }
        if (session == null) {
            statusLabel.setForeground(Theme.ERROR_RED);
            statusLabel.setText("Sai thông tin đăng nhập hoặc vai trò không khớp.");
            return;
        }

        // Tùy chọn ghi nhớ chỉ lưu tên đăng nhập và loại tài khoản.
        var prefs = java.util.prefs.Preferences.userNodeForPackage(LoginFrame.class);
        if (rememberCheckBox.isSelected()) {
            prefs.put("lastUsername", user);
            prefs.putBoolean("lastStaff", selectedType == AccountType.NHAN_VIEN);
        } else {
            prefs.remove("lastUsername");
            prefs.remove("lastStaff");
        }
        statusLabel.setForeground(Theme.SUCCESS_GREEN);
        statusLabel.setText("Đăng nhập thành công! Xin chào " + session.getFullName());

        if (session.getAccountType() == AccountType.SINH_VIEN) {
            dispose();
            new StudentDashboardFrame(session).setVisible(true);
            return;
        }

        dispose();
        new EmployeeDashboardFrame(session).setVisible(true);
    }

    /**
     * Đọc file "utt logo.png" và tự động cắt phần viền trắng thừa xung quanh để logo hiển thị sắc nét.
     */
    private BufferedImage loadTrimmedUttLogo() {
        try {
            BufferedImage src = null;
            try (InputStream is = LoginFrame.class.getResourceAsStream("/assets/utt_logo.png")) {
                if (is != null) {
                    src = ImageIO.read(is);
                }
            }
            if (src == null) {
                File logoFile = new File("utt logo.png");
                if (logoFile.exists()) {
                    src = ImageIO.read(logoFile);
                }
            }
            if (src == null) {
                return null;
            }
            int w = src.getWidth();
            int h = src.getHeight();
            int minX = w, minY = h, maxX = -1, maxY = -1;

            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int argb = src.getRGB(x, y);
                    int alpha = (argb >>> 24) & 0xFF;
                    int r = (argb >>> 16) & 0xFF;
                    int g = (argb >>> 8) & 0xFF;
                    int b = argb & 0xFF;
                    boolean isWhiteOrTransparent = alpha < 20 || (r > 235 && g > 235 && b > 235);
                    if (!isWhiteOrTransparent) {
                        if (x < minX) minX = x;
                        if (y < minY) minY = y;
                        if (x > maxX) maxX = x;
                        if (y > maxY) maxY = y;
                    }
                }
            }

            if (maxX < minX || maxY < minY) {
                return src;
            }
            BufferedImage cropped = src.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
            int cw = cropped.getWidth();
            int ch = cropped.getHeight();
            BufferedImage transparent = new BufferedImage(cw, ch, BufferedImage.TYPE_INT_ARGB);

            for (int y = 0; y < ch; y++) {
                for (int x = 0; x < cw; x++) {
                    int argb = cropped.getRGB(x, y);
                    int srcAlpha = (argb >>> 24) & 0xFF;
                    int r = (argb >>> 16) & 0xFF;
                    int g = (argb >>> 8) & 0xFF;
                    int b = argb & 0xFF;

                    int minRgb = Math.min(r, Math.min(g, b));
                    int outAlpha;
                    if (srcAlpha < 20 || minRgb >= 242) {
                        outAlpha = 0;
                    } else if (minRgb <= 170) {
                        outAlpha = srcAlpha;
                    } else {
                        outAlpha = (int) Math.round(srcAlpha * (242.0 - minRgb) / (242.0 - 170.0));
                    }

                    if (outAlpha == 0) {
                        transparent.setRGB(x, y, 0x00000000);
                    } else {
                        double a = outAlpha / 255.0;
                        int nr = Math.max(0, Math.min(255, (int) Math.round((r - 255.0 * (1.0 - a)) / a)));
                        int ng = Math.max(0, Math.min(255, (int) Math.round((g - 255.0 * (1.0 - a)) / a)));
                        int nb = Math.max(0, Math.min(255, (int) Math.round((b - 255.0 * (1.0 - a)) / a)));
                        transparent.setRGB(x, y, (outAlpha << 24) | (nr << 16) | (ng << 8) | nb);
                    }
                }
            }
            return transparent;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Vẽ một lớp sóng lan nước mượt mà bằng đường cong Bezier.
     */
    private void drawWaterWave(Graphics2D g2, int w, int h, double baseY, double amp,
                               double phase, Color fillColor, Color crestColor, boolean fillTop) {
        Path2D.Double wave = new Path2D.Double();
        double cp1x = w * 0.32;
        double cp2x = w * 0.68;
        double yStart = baseY + Math.sin(phase * Math.PI * 2) * amp * 0.45;
        double y1 = baseY - amp * Math.cos(phase * Math.PI * 2);
        double y2 = baseY + amp * Math.cos(phase * Math.PI * 2);
        double yEnd = baseY - Math.sin(phase * Math.PI * 2) * amp * 0.45;

        if (fillTop) {
            wave.moveTo(0, 0);
            wave.lineTo(w, 0);
            wave.lineTo(w, yEnd);
            wave.curveTo(cp2x, y2, cp1x, y1, 0, yStart);
            wave.closePath();
        } else {
            wave.moveTo(0, yStart);
            wave.curveTo(cp1x, y1, cp2x, y2, w, yEnd);
            wave.lineTo(w, h);
            wave.lineTo(0, h);
            wave.closePath();
        }

        g2.setColor(fillColor);
        g2.fill(wave);

        if (crestColor != null) {
            Path2D.Double crest = new Path2D.Double();
            crest.moveTo(0, yStart);
            crest.curveTo(cp1x, y1, cp2x, y2, w, yEnd);
            g2.setColor(crestColor);
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(crest);
        }
    }
}

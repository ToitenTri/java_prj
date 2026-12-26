package ui;

import model.UserSession;
import ui.Theme.GradientButton;
import ui.Theme.RoundedCardPanel;
import ui.Theme.RoundedTextField;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Giao diện Dashboard dành cho Sinh viên Ký túc xá UTT.
 * Đồng bộ bảng màu: #FEB4A7, #FED5CD, #F8EDEB, #FADBC6, #FFC69E.
 */
public class StudentDashboardFrame extends JFrame {
    private static final String CARD_OVERVIEW  = "OVERVIEW";
    private static final String CARD_ROOMS     = "ROOMS";
    private static final String CARD_CONTRACTS = "CONTRACTS";
    private static final String CARD_BILLS     = "BILLS";
    private static final String CARD_PROFILE   = "PROFILE";

    private final UserSession session;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainContentPanel = new JPanel(cardLayout);
    private final List<JButton> menuButtons = new ArrayList<>();

    private JLabel headerTitleLabel;
    private String activeCard = CARD_OVERVIEW;

    // Bảng dữ liệu tương tác
    private DefaultTableModel contractTableModel;

    public StudentDashboardFrame(UserSession session) {
        this.session = session;

        setTitle("Ký Túc Xá UTT — Cổng Sinh Viên");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 650);
        setMinimumSize(new Dimension(980, 580));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BLUSH_BG);

        root.add(createSidebar(), BorderLayout.WEST);
        root.add(createRightContainer(), BorderLayout.CENTER);

        setContentPane(root);
        switchTab(CARD_OVERVIEW, "Tổng quan", "Thông tin phòng ở, hợp đồng và hóa đơn của bạn");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel() {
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

                // Sóng lan nước nhẹ ở chân sidebar
                drawWave(g2, w, h, h * 0.78, 22, 0.35, new Color(248, 237, 235, 65));
                drawWave(g2, w, h, h * 0.88, 18, 0.75, new Color(248, 237, 235, 105));

                g2.dispose();
            }
        };

        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setLayout(new BorderLayout());
        sidebar.setBorder(new EmptyBorder(18, 14, 18, 14));

        // Top: Logo + Tên hệ thống
        JPanel topBrand = new JPanel();
        topBrand.setOpaque(false);
        topBrand.setLayout(new BoxLayout(topBrand, BoxLayout.Y_AXIS));

        BufferedImage logo = loadLogo();
        JPanel logoBox = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (logo != null) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    double scale = Math.min((double) getWidth() / logo.getWidth(),
                                            (double) getHeight() / logo.getHeight());
                    int dw = (int) Math.round(logo.getWidth() * scale);
                    int dh = (int) Math.round(logo.getHeight() * scale);
                    g2.drawImage(logo, (getWidth() - dw) / 2, (getHeight() - dh) / 2, dw, dh, null);
                    g2.dispose();
                }
            }
        };
        logoBox.setOpaque(false);
        logoBox.setMinimumSize(new Dimension(96, 58));
        logoBox.setPreferredSize(new Dimension(96, 58));
        logoBox.setMaximumSize(new Dimension(96, 58));
        logoBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel appTitle = new JLabel("Ký Túc Xá UTT");
        appTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        appTitle.setForeground(Theme.TEXT_PRIMARY);
        appTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel appSub = new JLabel("Cổng thông tin Sinh viên");
        appSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        appSub.setForeground(new Color(92, 68, 70));
        appSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        topBrand.add(logoBox);
        topBrand.add(Box.createVerticalStrut(8));
        topBrand.add(appTitle);
        topBrand.add(Box.createVerticalStrut(2));
        topBrand.add(appSub);
        topBrand.add(Box.createVerticalStrut(20));

        // Center: 5 Menu Items
        JPanel menuPanel = new JPanel();
        menuPanel.setOpaque(false);
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));

        menuPanel.add(createMenuButton("Tổng quan", CARD_OVERVIEW,
                "Tổng quan", "Thông tin phòng ở, hợp đồng và hóa đơn của bạn"));
        menuPanel.add(Box.createVerticalStrut(6));
        menuPanel.add(createMenuButton("Phòng KTX", CARD_ROOMS,
                "Danh sách Phòng KTX", "Tra cứu phòng còn chỗ, đơn giá và tòa nhà (bảng PHONG)"));
        menuPanel.add(Box.createVerticalStrut(6));
        menuPanel.add(createMenuButton("Hợp đồng & Đăng ký", CARD_CONTRACTS,
                "Hợp đồng & Đăng ký phòng", "Theo dõi hợp đồng nội trú và gửi đơn mới (bảng HOPDONG)"));
        menuPanel.add(Box.createVerticalStrut(6));
        menuPanel.add(createMenuButton("Hóa đơn Điện - Nước", CARD_BILLS,
                "Hóa đơn Điện - Nước", "Chi tiết chỉ số hàng tháng và trạng thái thanh toán (bảng HOADON)"));
        menuPanel.add(Box.createVerticalStrut(6));
        menuPanel.add(createMenuButton("Hồ sơ cá nhân", CARD_PROFILE,
                "Hồ sơ Sinh viên", "Thông tin cá nhân, đối tượng ưu tiên và đổi mật khẩu (bảng SINHVIEN)"));

        JPanel topAndMenu = new JPanel(new BorderLayout());
        topAndMenu.setOpaque(false);
        topAndMenu.add(topBrand, BorderLayout.NORTH);
        topAndMenu.add(menuPanel, BorderLayout.CENTER);

        // Bottom: Đăng xuất
        JButton logoutBtn = new JButton("Đăng xuất") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(248, 237, 235, 195));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logoutBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        logoutBtn.setForeground(Theme.ERROR_RED);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.setPreferredSize(new Dimension(0, 42));
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        sidebar.add(topAndMenu, BorderLayout.CENTER);
        sidebar.add(logoutBtn, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton createMenuButton(String label, String cardKey, String pageTitle, String pageSub) {
        JButton btn = new JButton(label) {
            private boolean hovered = false;
            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                boolean active = cardKey.equals(activeCard);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (active) {
                    g2.setColor(Theme.CARD_WHITE);
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                    // Thanh nhấn màu #FEB4A7 bên trái
                    g2.setColor(Theme.CORAL_PINK);
                    g2.fill(new RoundRectangle2D.Double(4, 9, 4, getHeight() - 18, 4, 4));
                } else if (hovered) {
                    g2.setColor(new Color(248, 237, 235, 115));
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setForeground(Theme.TEXT_PRIMARY);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(0, 16, 0, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setPreferredSize(new Dimension(0, 42));
        btn.addActionListener(e -> switchTab(cardKey, pageTitle, pageSub));

        menuButtons.add(btn);
        return btn;
    }

    private JPanel createRightContainer() {
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.BLUSH_BG);

        // Header bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.CARD_WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.WARM_PEACH),
                new EmptyBorder(14, 26, 14, 26)
        ));

        JPanel titleBox = new JPanel(new GridBagLayout());
        titleBox.setOpaque(false);

        headerTitleLabel = new JLabel("Tổng quan");
        headerTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        headerTitleLabel.setForeground(Theme.TEXT_PRIMARY);

        titleBox.add(headerTitleLabel);

        // User badge bên phải header
        JPanel userBadge = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BLUSH_BG);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
                g2.setColor(Theme.SOFT_ROSE);
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, 14, 14));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        userBadge.setOpaque(false);
        userBadge.setBorder(new EmptyBorder(6, 14, 6, 14));
        userBadge.setLayout(new BoxLayout(userBadge, BoxLayout.Y_AXIS));

        JLabel nameLbl = new JLabel(session.getFullName());
        nameLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        nameLbl.setForeground(Theme.TEXT_PRIMARY);

        JLabel idLbl = new JLabel(session.getId());
        idLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        idLbl.setForeground(Theme.TEXT_MUTED);

        userBadge.add(nameLbl);
        userBadge.add(idLbl);

        header.add(titleBox, BorderLayout.WEST);
        header.add(userBadge, BorderLayout.EAST);

        // Main CardLayout content
        mainContentPanel.setBackground(Theme.BLUSH_BG);
        mainContentPanel.setBorder(new EmptyBorder(16, 20, 16, 20));

        mainContentPanel.add(createOverviewPanel(), CARD_OVERVIEW);
        mainContentPanel.add(createRoomsPanel(), CARD_ROOMS);
        mainContentPanel.add(createContractsPanel(), CARD_CONTRACTS);
        mainContentPanel.add(createBillsPanel(), CARD_BILLS);
        mainContentPanel.add(createProfilePanel(), CARD_PROFILE);

        right.add(header, BorderLayout.NORTH);
        right.add(mainContentPanel, BorderLayout.CENTER);
        return right;
    }

    private void switchTab(String cardKey, String title, String subtitle) {
        activeCard = cardKey;
        headerTitleLabel.setText(title);
        cardLayout.show(mainContentPanel, cardKey);
        for (JButton b : menuButtons) {
            b.repaint();
        }
    }

    // ==================== 1. TỔNG QUAN ====================
    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setOpaque(false);

        // 4 KPI cards
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.setPreferredSize(new Dimension(0, 102));

        kpiRow.add(createKpiCard("Phòng đang ở", "Phòng A1-101", "Tòa nhà A1 (Nam) • 4 người", Theme.CORAL_PINK));
        kpiRow.add(createKpiCard("Hợp đồng hiện tại", "HD001", "Đã duyệt • HK1 (2026-2027)", Theme.APRICOT));
        kpiRow.add(createKpiCard("Hóa đơn kỳ 10/2026", "445.000 đ", "Chưa thanh toán • Hạn 10/11", Theme.SOFT_ROSE));
        kpiRow.add(createKpiCard("Mức miễn giảm", "0%", "Không thuộc diện ưu tiên", Theme.WARM_PEACH));

        // 2 cột chi tiết bên dưới
        JPanel detailGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        detailGrid.setOpaque(false);

        // Card trái: Thông tin phòng & hợp đồng
        RoundedCardPanel leftCard = new RoundedCardPanel(18, Theme.CARD_WHITE, Theme.WARM_PEACH);
        leftCard.setLayout(new BorderLayout(0, 12));
        leftCard.setBorder(new EmptyBorder(20, 22, 20, 22));

        JLabel leftTitle = new JLabel("Thông tin phòng & Hợp đồng hiện tại");
        leftTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        leftTitle.setForeground(Theme.TEXT_PRIMARY);

        JPanel infoRows = new JPanel(new GridLayout(6, 2, 8, 10));
        infoRows.setOpaque(false);
        addKeyValue(infoRows, "Mã hợp đồng:", "HD001");
        addKeyValue(infoRows, "Phòng / Khu:", "Phòng A1-101 • Tòa nhà A1 (Nam)");
        addKeyValue(infoRows, "Loại phòng:", "Dịch vụ 4 người (320.000 đ/tháng)");
        addKeyValue(infoRows, "Thời hạn:", "01/09/2026 — 01/02/2027");
        addKeyValue(infoRows, "Tiền cọc:", "320.000 đ");
        addKeyValue(infoRows, "Trạng thái:", "Đã duyệt");

        GradientButton goContractBtn = new GradientButton("Xem chi tiết Hợp đồng");
        goContractBtn.addActionListener(e -> switchTab(CARD_CONTRACTS,
                "Hợp đồng & Đăng ký phòng", "Theo dõi hợp đồng nội trú và gửi đơn mới (bảng HOPDONG)"));

        leftCard.add(leftTitle, BorderLayout.NORTH);
        leftCard.add(infoRows, BorderLayout.CENTER);
        leftCard.add(goContractBtn, BorderLayout.SOUTH);

        // Card phải: Hóa đơn gần nhất
        RoundedCardPanel rightCard = new RoundedCardPanel(18, Theme.CARD_WHITE, Theme.WARM_PEACH);
        rightCard.setLayout(new BorderLayout(0, 12));
        rightCard.setBorder(new EmptyBorder(20, 22, 20, 22));

        JLabel rightTitle = new JLabel("Hóa đơn Điện - Nước gần nhất (10/2026)");
        rightTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        rightTitle.setForeground(Theme.TEXT_PRIMARY);

        JPanel billRows = new JPanel(new GridLayout(6, 2, 8, 10));
        billRows.setOpaque(false);
        addKeyValue(billRows, "Mã hóa đơn:", "HDN001");
        addKeyValue(billRows, "Chỉ số điện:", "120 → 165 (45 kWh)");
        addKeyValue(billRows, "Chỉ số nước:", "30 → 38 (8 m³)");
        addKeyValue(billRows, "Tiền cần nộp:", "445.000 đ");
        addKeyValue(billRows, "Hạn nộp:", "10/11/2026");
        addKeyValue(billRows, "Trạng thái:", "Chưa thanh toán");

        GradientButton goBillBtn = new GradientButton("Xem tất cả Hóa đơn");
        goBillBtn.addActionListener(e -> switchTab(CARD_BILLS,
                "Hóa đơn Điện - Nước", "Chi tiết chỉ số hàng tháng và trạng thái thanh toán (bảng HOADON)"));

        rightCard.add(rightTitle, BorderLayout.NORTH);
        rightCard.add(billRows, BorderLayout.CENTER);
        rightCard.add(goBillBtn, BorderLayout.SOUTH);

        detailGrid.add(leftCard);
        detailGrid.add(rightCard);

        panel.add(kpiRow, BorderLayout.NORTH);
        panel.add(detailGrid, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createKpiCard(String label, String value, String sub, Color accent) {
        RoundedCardPanel card = new RoundedCardPanel(16, Theme.CARD_WHITE, Theme.WARM_PEACH);
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(Theme.TEXT_MUTED);

        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accent);
                g2.fillOval(0, 2, 10, 10);
                g2.dispose();
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(12, 14));

        topRow.add(lbl, BorderLayout.WEST);
        topRow.add(dot, BorderLayout.EAST);

        JLabel val = new JLabel(value);
        val.setFont(new Font("SansSerif", Font.BOLD, 20));
        val.setForeground(Theme.TEXT_PRIMARY);

        JLabel subLbl = new JLabel(sub);
        subLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        subLbl.setForeground(Theme.TEXT_MUTED);

        card.add(topRow, BorderLayout.NORTH);
        card.add(val, BorderLayout.CENTER);
        card.add(subLbl, BorderLayout.SOUTH);
        return card;
    }

    private void addKeyValue(JPanel container, String k, String v) {
        JLabel kLbl = new JLabel(k);
        kLbl.setFont(Theme.FONT_SMALL);
        kLbl.setForeground(Theme.TEXT_MUTED);

        JLabel vLbl = new JLabel(v);
        vLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        vLbl.setForeground(Theme.TEXT_PRIMARY);

        container.add(kLbl);
        container.add(vLbl);
    }

    // ==================== 2. PHÒNG KTX (DẠNG THẺ MÀU TRỰC QUAN) ====================
    private JPanel createRoomsPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 14));
        wrapper.setOpaque(false);

        // Thanh bộ lọc + chú thích màu
        RoundedCardPanel filterCard = new RoundedCardPanel(16, Theme.CARD_WHITE, Theme.WARM_PEACH);
        filterCard.setLayout(new BorderLayout(12, 0));
        filterCard.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setOpaque(false);

        RoundedTextField searchField = new RoundedTextField("Tìm mã phòng, tên phòng...");
        searchField.setPreferredSize(new Dimension(185, 36));

        JComboBox<String> areaFilter = createStyledComboBox(new String[]{"Tất cả khu", "Nam", "Nữ"});
        areaFilter.setPreferredSize(new Dimension(112, 36));

        JComboBox<String> statusFilter = createStyledComboBox(new String[]{"Tất cả trạng thái", "Còn chỗ", "Hết chỗ"});
        statusFilter.setPreferredSize(new Dimension(136, 36));

        filterBar.add(searchField);
        filterBar.add(areaFilter);
        filterBar.add(statusFilter);

        // Chú thích màu trạng thái
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        legend.setOpaque(false);
        legend.add(createStatusLegend("Còn chỗ", new Color(46, 139, 87), new Color(216, 243, 220)));
        legend.add(createStatusLegend("Hết chỗ", new Color(198, 56, 67), new Color(255, 224, 224)));

        filterCard.add(filterBar, BorderLayout.WEST);
        filterCard.add(legend, BorderLayout.EAST);

        // Lưới thẻ phòng (3 cột)
        JPanel gridPanel = new JPanel(new GridLayout(0, 3, 14, 14));
        gridPanel.setOpaque(false);
        gridPanel.setBorder(new EmptyBorder(2, 2, 10, 2));

        JPanel gridHolder = new JPanel(new BorderLayout());
        gridHolder.setOpaque(false);
        gridHolder.add(gridPanel, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(gridHolder);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        Object[][] sampleRooms = {
                {"A1-101", "Phòng A1-101", "Tòa nhà A1 (Nam)", "Nam", "Dịch vụ 4 người", 4, "320.000 đ", "Còn chỗ"},
                {"A1-102", "Phòng A1-102", "Tòa nhà A1 (Nam)", "Nam", "Tiêu chuẩn 6 người", 6, "175.000 đ", "Còn chỗ"},
                {"A1-201", "Phòng A1-201", "Tòa nhà A1 (Nam)", "Nam", "Tiêu chuẩn 8 người", 8, "150.000 đ", "Còn chỗ"},
                {"A1-202", "Phòng A1-202", "Tòa nhà A1 (Nam)", "Nam", "Dịch vụ 4 người", 4, "320.000 đ", "Hết chỗ"},
                {"A2-101", "Phòng A2-101", "Tòa nhà A2 (Nữ)", "Nữ", "Dịch vụ 4 người", 4, "320.000 đ", "Còn chỗ"},
                {"A2-102", "Phòng A2-102", "Tòa nhà A2 (Nữ)", "Nữ", "Tiêu chuẩn 6 người", 6, "175.000 đ", "Còn chỗ"},
                {"A2-201", "Phòng A2-201", "Tòa nhà A2 (Nữ)", "Nữ", "Tiêu chuẩn 8 người", 8, "150.000 đ", "Còn chỗ"}
        };

        Runnable reloadRooms = () -> {
            gridPanel.removeAll();
            String q = searchField.getText().trim().toLowerCase();
            String area = (String) areaFilter.getSelectedItem();
            String st = (String) statusFilter.getSelectedItem();
            for (Object[] row : sampleRooms) {
                boolean matchQ = q.isEmpty()
                        || row[0].toString().toLowerCase().contains(q)
                        || row[1].toString().toLowerCase().contains(q)
                        || row[4].toString().toLowerCase().contains(q);
                boolean matchArea = "Tất cả khu".equals(area) || row[3].equals(area);
                boolean matchSt = "Tất cả trạng thái".equals(st) || row[7].equals(st);
                if (matchQ && matchArea && matchSt) {
                    gridPanel.add(createRoomCard(row));
                }
            }
            gridPanel.revalidate();
            gridPanel.repaint();
        };
        reloadRooms.run();

        searchField.addActionListener(e -> reloadRooms.run());
        areaFilter.addActionListener(e -> reloadRooms.run());
        statusFilter.addActionListener(e -> reloadRooms.run());

        wrapper.add(filterCard, BorderLayout.NORTH);
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createStatusLegend(String text, Color dotColor, Color bgColor) {
        JPanel badge = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgColor);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);

        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(dotColor);
                g2.fillOval(0, 2, 8, 8);
                g2.dispose();
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(10, 12));

        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        lbl.setForeground(dotColor);

        badge.add(dot);
        badge.add(lbl);
        return badge;
    }

    private JPanel createRoomCard(Object[] room) {
        String maPhong = room[0].toString();
        String tenPhong = room[1].toString();
        String tenKhu = room[2].toString();
        String khuGioiTinh = room[3].toString();
        String loaiPhong = room[4].toString();
        int sucChua = (int) room[5];
        String donGia = room[6].toString();
        String tinhTrang = room[7].toString();
        boolean available = "Còn chỗ".equals(tinhTrang);
        boolean sameGender = session.getGender().isEmpty()
                || session.getGender().equalsIgnoreCase(khuGioiTinh);

        Color cardBg = available ? Theme.CARD_WHITE : new Color(253, 240, 238);
        Color cardBorder = available ? new Color(183, 228, 199) : Theme.CORAL_PINK;
        Color accentBar = available ? new Color(46, 139, 87) : new Color(198, 56, 67);
        Color pillBg = available ? new Color(216, 243, 220) : new Color(255, 224, 224);
        Color pillFg = available ? new Color(27, 94, 32) : new Color(166, 27, 41);

        JPanel card = new JPanel(new BorderLayout(0, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                RoundRectangle2D.Double cardShape = new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 16, 16);
                g2.setColor(cardBg);
                g2.fill(cardShape);

                // Thanh màu thể hiện hiện trạng phòng được cắt khít theo bo góc của thẻ
                Shape oldClip = g2.getClip();
                g2.setClip(cardShape);
                g2.setColor(accentBar);
                g2.fillRect(0, 0, 6, h);
                g2.setClip(oldClip);

                g2.setStroke(new BasicStroke(1.3f));
                g2.setColor(cardBorder);
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 2, h - 2, 16, 16));

                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(14, 18, 14, 16));
        card.setPreferredSize(new Dimension(0, 190));

        // Header: Tên phòng + Badge trạng thái màu
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);

        JLabel title = new JLabel(tenPhong);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(Theme.TEXT_PRIMARY);

        JLabel statusBadge = new JLabel(tinhTrang) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(pillBg);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        statusBadge.setFont(new Font("SansSerif", Font.BOLD, 11));
        statusBadge.setForeground(pillFg);
        statusBadge.setBorder(new EmptyBorder(4, 10, 4, 10));

        top.add(title, BorderLayout.WEST);
        top.add(statusBadge, BorderLayout.EAST);

        // Chi tiết phòng
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JLabel khuLbl = new JLabel(tenKhu);
        khuLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        khuLbl.setForeground(Theme.TEXT_MUTED);

        JLabel typeLbl = new JLabel(loaiPhong + " • Sức chứa: " + sucChua);
        typeLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        typeLbl.setForeground(Theme.TEXT_PRIMARY);

        JLabel priceLbl = new JLabel(donGia + " / tháng");
        priceLbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        priceLbl.setForeground(available ? new Color(214, 102, 82) : new Color(198, 56, 67));

        body.add(khuLbl);
        body.add(Box.createVerticalStrut(4));
        body.add(typeLbl);
        body.add(Box.createVerticalStrut(8));
        body.add(priceLbl);

        // Nút đăng ký (kiểm tra cả tình trạng phòng lẫn giới tính khu)
        JButton actionBtn;
        if (!available) {
            actionBtn = createDisabledPillButton("Đã đủ người", null);
        } else if (!sameGender) {
            actionBtn = createDisabledPillButton("Khác khu (" + khuGioiTinh + ")",
                    "Sinh viên " + session.getGender() + " không thể đăng ký khu " + khuGioiTinh);
        } else {
            actionBtn = new GradientButton("Đăng ký " + maPhong);
            actionBtn.setPreferredSize(new Dimension(0, 36));
            actionBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
            actionBtn.addActionListener(e -> openRegisterDialog(maPhong));
        }

        card.add(top, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(actionBtn, BorderLayout.SOUTH);
        return card;
    }

    // ==================== 3. HỢP ĐỒNG & ĐĂNG KÝ ====================
    private JPanel createContractsPanel() {
        RoundedCardPanel card = new RoundedCardPanel(18, Theme.CARD_WHITE, Theme.WARM_PEACH);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel note = new JLabel("Danh sách hợp đồng và đơn đăng ký nội trú của bạn:");
        note.setFont(Theme.FONT_LABEL);
        note.setForeground(Theme.TEXT_PRIMARY);

        GradientButton registerBtn = new GradientButton("+ Gửi đơn đăng ký phòng");
        registerBtn.setPreferredSize(new Dimension(210, 40));
        registerBtn.addActionListener(e -> openRegisterDialog(null));

        topBar.add(note, BorderLayout.WEST);
        topBar.add(registerBtn, BorderLayout.EAST);

        String[] cols = {"Mã HĐ", "Phòng", "Học kỳ", "Năm học", "Ngày bắt đầu", "Ngày kết thúc", "Tiền cọc", "Miễn giảm", "Trạng thái"};
        contractTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        contractTableModel.addRow(new Object[]{
                "HD001", "A1-101", "HK1", "2026-2027", "2026-09-01", "2027-02-01", "320.000 đ", "0%", "Đã duyệt"
        });
        contractTableModel.addRow(new Object[]{
                "HD010", "Chưa xếp", "HK2", "2026-2027", "—", "—", "0 đ", "0%", "Chờ duyệt"
        });

        JTable table = createStyledTable(contractTableModel, 8);
        card.add(topBar, BorderLayout.NORTH);
        card.add(createStyledTableScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private void openRegisterDialog(String preselectedRoom) {
        JComboBox<String> hkBox = new JComboBox<>(new String[]{"HK1", "HK2", "Hè"});
        JComboBox<String> yearBox = new JComboBox<>(new String[]{"2026-2027", "2027-2028"});
        JComboBox<String> roomPrefBox = new JComboBox<>();
        String[][] roomOptions = {
                {"A1-101 (Dịch vụ 4 người - 320.000 đ)", "Nam"},
                {"A1-102 (Tiêu chuẩn 6 người - 175.000 đ)", "Nam"},
                {"A1-201 (Tiêu chuẩn 8 người - 150.000 đ)", "Nam"},
                {"A2-101 (Dịch vụ 4 người - 320.000 đ)", "Nữ"},
                {"A2-102 (Tiêu chuẩn 6 người - 175.000 đ)", "Nữ"},
                {"A2-201 (Tiêu chuẩn 8 người - 150.000 đ)", "Nữ"}
        };
        for (String[] opt : roomOptions) {
            if (session.getGender().isEmpty() || session.getGender().equalsIgnoreCase(opt[1])) {
                roomPrefBox.addItem(opt[0]);
            }
        }
        if (preselectedRoom != null) {
            for (int i = 0; i < roomPrefBox.getItemCount(); i++) {
                if (roomPrefBox.getItemAt(i).startsWith(preselectedRoom)) {
                    roomPrefBox.setSelectedIndex(i);
                    break;
                }
            }
        }

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.add(new JLabel("Học kỳ:"));
        form.add(hkBox);
        form.add(new JLabel("Năm học:"));
        form.add(yearBox);
        form.add(new JLabel("Nguyện vọng phòng:"));
        form.add(roomPrefBox);

        int res = JOptionPane.showConfirmDialog(this, form,
                "Đăng ký nội trú KTX", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            String hk = (String) hkBox.getSelectedItem();
            String year = (String) yearBox.getSelectedItem();
            String conflict = findConflictContract(hk, year);
            if (conflict != null) {
                JOptionPane.showMessageDialog(this,
                        "Bạn đã có hợp đồng/đơn đăng ký (" + conflict + ") trong " + hk + " (" + year + ").\n"
                                + "Sinh viên đã có phòng không thể tạo hợp đồng đăng ký trùng thời gian!",
                        "Không thể đăng ký", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String newId = String.format("HD%03d", contractTableModel.getRowCount() + 9);
            contractTableModel.addRow(new Object[]{
                    newId, "Chưa xếp", hk, year,
                    "—", "—", "0 đ", "0%", "Chờ duyệt"
            });
            JOptionPane.showMessageDialog(this,
                    "Đã gửi đơn đăng ký " + newId + " cho " + hk + " (" + year + ") — Trạng thái: Chờ duyệt!",
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * Kiểm tra xem sinh viên đã có hợp đồng 'Đã duyệt' hoặc 'Chờ duyệt' trong cùng Học kỳ + Năm học chưa.
     */
    private String findConflictContract(String hocKy, String namHoc) {
        for (int i = 0; i < contractTableModel.getRowCount(); i++) {
            String rowHk = String.valueOf(contractTableModel.getValueAt(i, 2));
            String rowYear = String.valueOf(contractTableModel.getValueAt(i, 3));
            String rowStatus = String.valueOf(contractTableModel.getValueAt(i, 8));
            boolean activeOrPending = "Đã duyệt".equals(rowStatus) || "Chờ duyệt".equals(rowStatus);
            if (activeOrPending && rowHk.equals(hocKy) && rowYear.equals(namHoc)) {
                String maHd = String.valueOf(contractTableModel.getValueAt(i, 0));
                String maPhong = String.valueOf(contractTableModel.getValueAt(i, 1));
                return maHd + " - Phòng " + maPhong + " - " + rowStatus;
            }
        }
        return null;
    }

    // ==================== 4. HÓA ĐƠN ĐIỆN - NƯỚC ====================
    private JPanel createBillsPanel() {
        RoundedCardPanel card = new RoundedCardPanel(18, Theme.CARD_WHITE, Theme.WARM_PEACH);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel topSection = new JPanel(new BorderLayout(0, 10));
        topSection.setOpaque(false);

        JLabel title = new JLabel("Lịch sử hóa đơn Điện - Nước theo hợp đồng của bạn:");
        title.setFont(Theme.FONT_LABEL);
        title.setForeground(Theme.TEXT_PRIMARY);

        JPanel cashNotice = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BLUSH_BG);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));
                g2.setColor(Theme.CORAL_PINK);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        cashNotice.setOpaque(false);
        JLabel noticeLbl = new JLabel("Lưu ý: Chỉ nhận thanh toán tiền mặt trực tiếp tại Văn phòng BQL KTX.");
        noticeLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        noticeLbl.setForeground(new Color(176, 62, 54));
        cashNotice.add(noticeLbl);

        topSection.add(title, BorderLayout.NORTH);
        topSection.add(cashNotice, BorderLayout.SOUTH);

        String[] cols = {"Mã HĐơn", "Mã HĐ", "Kỳ", "Điện (Cũ → Mới)", "Nước (Cũ → Mới)",
                "Tiền phòng", "Tiền điện", "Tiền nước", "Hạn nộp", "Trạng thái"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        model.addRow(new Object[]{"HDN001", "HD001", "10/2026", "120 → 165", "30 → 38",
                "320.000 đ", "90.000 đ", "35.000 đ", "2026-11-10", "Chưa thanh toán"});
        model.addRow(new Object[]{"HDN000", "HD001", "09/2026", "85 → 120", "22 → 30",
                "320.000 đ", "70.000 đ", "32.000 đ", "2026-10-10", "Đã thanh toán"});

        JTable table = createStyledTable(model, 9);
        card.add(topSection, BorderLayout.NORTH);
        card.add(createStyledTableScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    // ==================== 5. HỒ SƠ CÁ NHÂN ====================
    private JPanel createProfilePanel() {
        RoundedCardPanel card = new RoundedCardPanel(18, Theme.CARD_WHITE, Theme.WARM_PEACH);
        card.setLayout(new BorderLayout(0, 16));
        card.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("Thông tin Sinh viên (" + session.getId() + ")");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Theme.TEXT_PRIMARY);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        addProfileRow(form, "Mã sinh viên:", session.getId(), true);
        addProfileRow(form, "Họ và tên:", session.getFullName(), true);
        addProfileRow(form, "Giới tính:", session.getGender().isEmpty() ? "—" : session.getGender(), true);
        addProfileRow(form, "Lớp / Khoa:", session.getExtraInfo(), true);
        addProfileRow(form, "Đối tượng ưu tiên:", "Không (Miễn giảm 0%)", true);

        RoundedTextField phoneField = new RoundedTextField("Nhập số điện thoại");
        phoneField.setText("0981112201");
        phoneField.setPreferredSize(new Dimension(0, 38));
        addProfileInputRow(form, "Số điện thoại:", phoneField, true);

        RoundedTextField emailField = new RoundedTextField("Nhập email");
        emailField.setText("an.nm@utt.edu.vn");
        emailField.setPreferredSize(new Dimension(0, 38));
        addProfileInputRow(form, "Email:", emailField, false);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        GradientButton saveBtn = new GradientButton("Lưu thay đổi");
        saveBtn.setPreferredSize(new Dimension(170, 42));
        saveBtn.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Đã cập nhật thông tin liên hệ của sinh viên " + session.getFullName() + "!",
                "Cập nhật thành công",
                JOptionPane.INFORMATION_MESSAGE
        ));
        footer.add(saveBtn);

        card.add(title, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setFont(new Font("SansSerif", Font.PLAIN, 12));
        box.setForeground(Theme.TEXT_PRIMARY);
        box.setBackground(Theme.CARD_WHITE);
        box.setFocusable(false);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.WARM_PEACH, 1, true),
                new EmptyBorder(2, 6, 2, 4)
        ));
        return box;
    }

    private JButton createDisabledPillButton(String text, String tooltip) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(237, 230, 229)); // #EDE6E5
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setEnabled(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setForeground(new Color(154, 138, 140)); // #9A8A8C
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            protected void paintText(Graphics g, AbstractButton b, Rectangle textRect, String t) {
                FontMetrics fm = g.getFontMetrics();
                g.setColor(new Color(154, 138, 140));
                g.drawString(t, textRect.x, textRect.y + fm.getAscent());
            }
        });
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setPreferredSize(new Dimension(0, 36));
        if (tooltip != null) btn.setToolTipText(tooltip);
        return btn;
    }

    private void addProfileRow(JPanel form, String k, String v, boolean withDivider) {
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                withDivider ? BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BLUSH_BG) : BorderFactory.createEmptyBorder(),
                new EmptyBorder(10, 0, 10, 0)
        ));
        addKeyValue(row, k, v);
        form.add(row);
    }

    private void addProfileInputRow(JPanel form, String k, JComponent input, boolean withDivider) {
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                withDivider ? BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BLUSH_BG) : BorderFactory.createEmptyBorder(),
                new EmptyBorder(8, 0, 8, 0)
        ));
        JLabel kLbl = new JLabel(k);
        kLbl.setFont(Theme.FONT_SMALL);
        kLbl.setForeground(Theme.TEXT_MUTED);
        row.add(kLbl);
        row.add(input);
        form.add(row);
    }

    private JScrollPane createStyledTableScrollPane(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BLUSH_BG, 1, true));
        sp.getViewport().setBackground(Theme.CARD_WHITE);
        return sp;
    }

    private JTable createStyledTable(DefaultTableModel model, int statusCol) {
        JTable table = new JTable(model);
        table.setRowHeight(44);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(Theme.TEXT_PRIMARY);
        table.setGridColor(Theme.BLUSH_BG);
        table.setSelectionBackground(Theme.SOFT_ROSE);
        table.setSelectionForeground(Theme.TEXT_PRIMARY);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = table.getTableHeader();
        header.setBackground(Theme.SOFT_ROSE);
        header.setForeground(Theme.TEXT_PRIMARY);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(0, 40));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.WARM_PEACH));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Theme.CARD_WHITE : new Color(252, 245, 243));
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        });

        if (statusCol >= 0 && statusCol < model.getColumnCount()) {
            table.getColumnModel().getColumn(statusCol).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                               boolean isSelected, boolean hasFocus, int row, int col) {
                    String text = value == null ? "" : value.toString();
                    Color rowBg = isSelected ? Theme.SOFT_ROSE : (row % 2 == 0 ? Theme.CARD_WHITE : new Color(252, 245, 243));
                    Color pillBg;
                    Color pillFg;
                    if ("Đã duyệt".equals(text) || "Đã thanh toán".equals(text)) {
                        pillBg = new Color(216, 243, 220); // #D8F3DC
                        pillFg = new Color(27, 94, 32);    // #1B5E20
                    } else if ("Chờ duyệt".equals(text)) {
                        pillBg = new Color(255, 243, 205); // #FFF3CD
                        pillFg = new Color(133, 100, 4);   // #856404
                    } else if ("Chưa thanh toán".equals(text)) {
                        pillBg = new Color(255, 224, 224); // #FFE0E0
                        pillFg = new Color(166, 27, 41);   // #A61B29
                    } else {
                        pillBg = Theme.BLUSH_BG;
                        pillFg = Theme.TEXT_PRIMARY;
                    }

                    JPanel cell = new JPanel(new GridBagLayout());
                    cell.setBackground(rowBg);

                    JLabel pill = new JLabel(text) {
                        @Override
                        protected void paintComponent(Graphics g) {
                            Graphics2D g2 = (Graphics2D) g.create();
                            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                            g2.setColor(pillBg);
                            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                            g2.dispose();
                            super.paintComponent(g);
                        }
                    };
                    pill.setFont(new Font("SansSerif", Font.BOLD, 11));
                    pill.setForeground(pillFg);
                    pill.setBorder(new EmptyBorder(4, 10, 4, 10));
                    cell.add(pill);
                    return cell;
                }
            });
        }
        return table;
    }

    private void drawWave(Graphics2D g2, int w, int h, double baseY, double amp, double phase, Color color) {
        Path2D.Double wave = new Path2D.Double();
        double cp1x = w * 0.35;
        double cp2x = w * 0.68;
        double yStart = baseY + Math.sin(phase * Math.PI * 2) * amp * 0.4;
        double y1 = baseY - amp;
        double y2 = baseY + amp;
        double yEnd = baseY - Math.sin(phase * Math.PI * 2) * amp * 0.4;

        wave.moveTo(0, yStart);
        wave.curveTo(cp1x, y1, cp2x, y2, w, yEnd);
        wave.lineTo(w, h);
        wave.lineTo(0, h);
        wave.closePath();

        g2.setColor(color);
        g2.fill(wave);
    }

    private BufferedImage loadLogo() {
        try (InputStream is = StudentDashboardFrame.class.getResourceAsStream("/assets/utt_logo.png")) {
            if (is == null) return null;
            BufferedImage src = ImageIO.read(is);
            if (src == null) return null;
            int w = src.getWidth(), h = src.getHeight();
            int minX = w, minY = h, maxX = -1, maxY = -1;
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int argb = src.getRGB(x, y);
                    int alpha = (argb >>> 24) & 0xFF;
                    int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                    if (!(alpha < 20 || (r > 235 && g > 235 && b > 235))) {
                        if (x < minX) minX = x;
                        if (y < minY) minY = y;
                        if (x > maxX) maxX = x;
                        if (y > maxY) maxY = y;
                    }
                }
            }
            BufferedImage cropped = (maxX < minX || maxY < minY) ? src : src.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
            int cw = cropped.getWidth(), ch = cropped.getHeight();
            BufferedImage transparent = new BufferedImage(cw, ch, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < ch; y++) {
                for (int x = 0; x < cw; x++) {
                    int argb = cropped.getRGB(x, y);
                    int srcAlpha = (argb >>> 24) & 0xFF;
                    int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                    int minRgb = Math.min(r, Math.min(g, b));
                    int outAlpha = (srcAlpha < 20 || minRgb >= 242) ? 0
                            : (minRgb <= 170 ? srcAlpha : (int) Math.round(srcAlpha * (242.0 - minRgb) / 72.0));
                    if (outAlpha == 0) {
                        transparent.setRGB(x, y, 0);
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
}

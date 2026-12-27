package ui;

import Model.ThongKeTongQuan;
import config.Session;
import Model.UserSession;
import ui.Theme.GradientButton;
import ui.Theme.RoundedCardPanel;
import ui.Theme.StatCard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Dashboard Nhân viên / Ban Quản lý Ký túc xá UTT.
 * Đồng bộ hoàn toàn thiết kế với LoginFrame và StudentDashboardFrame:
 * sidebar gradient 230px có logo UTT, header đồng nhất, và nhúng đủ 5 phân hệ quản lý thực.
 */
public class EmployeeDashboardFrame extends JFrame {
    public static final String PAGE_OVERVIEW  = "Tổng quan";
    public static final String PAGE_STUDENTS  = "Quản lý sinh viên";
    public static final String PAGE_ROOMS     = "Quản lý phòng";
    public static final String PAGE_INVOICES  = "Quản lý hóa đơn";
    public static final String PAGE_CONTRACTS = "Quản lý hợp đồng";
    public static final String PAGE_PROFILE   = "Hồ sơ cá nhân";

    private final UserSession session;
    private final DormDataStore store = DormDataStore.getInstance();
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pageContainer = new JPanel(pageLayout);
    private final Map<String, JButton> menuButtons = new LinkedHashMap<>();

    private JLabel headerTitleLabel;
    private JLabel dbStatusBadge;
    private String activePage = PAGE_OVERVIEW;

    // Overview dynamic widgets
    private StatCard statStudents;
    private StatCard statRooms;
    private StatCard statContracts;
    private StatCard statInvoices;
    private JLabel rowAvailableRooms;
    private JLabel rowFullRooms;
    private JLabel rowPendingContracts;
    private JLabel rowUnpaidInvoices;
    private JLabel rowRevenue;

    public EmployeeDashboardFrame(UserSession session) {
        this(session, PAGE_OVERVIEW);
    }

    public EmployeeDashboardFrame(UserSession session, String initialPage) {
        this.session = session != null ? session
                : new UserSession(UserSession.AccountType.NHAN_VIEN, "NV01", "admin",
                "Nguyễn Văn Hùng", "ADMIN", "Lãnh đạo BQL KTX");

        setTitle("Ký Túc Xá UTT — Cổng Nhân viên (" + this.session.getRole() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 680);
        setMinimumSize(new Dimension(1020, 620));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BLUSH_BG);
        root.add(createSidebar(), BorderLayout.WEST);
        root.add(createMainArea(), BorderLayout.CENTER);

        setContentPane(root);
        store.addChangeListener(this::refreshOverview);
        refreshOverview();
        String targetPage = initialPage == null ? PAGE_OVERVIEW : initialPage;
        if (!canAccessPage(targetPage)) {
            targetPage = PAGE_OVERVIEW;
        }
        showPage(targetPage);
    }

    public static boolean canAccessPage(String role, String pageName) {
        if (pageName == null) {
            return false;
        }
        String normalizedRole = role == null ? "" : role.trim().toUpperCase();
        if ("ADMIN".equals(normalizedRole)) {
            return true;
        }
        if (PAGE_OVERVIEW.equals(pageName) || PAGE_PROFILE.equals(pageName)) {
            return true;
        }
        switch (normalizedRole) {
            case "HOSO":
                return PAGE_STUDENTS.equals(pageName)
                        || PAGE_ROOMS.equals(pageName)
                        || PAGE_CONTRACTS.equals(pageName);
            case "QUANLY":
                return PAGE_STUDENTS.equals(pageName)
                        || PAGE_ROOMS.equals(pageName);
            case "THUNGAN":
                return PAGE_CONTRACTS.equals(pageName)
                        || PAGE_INVOICES.equals(pageName);
            default:
                return false;
        }
    }

    public boolean canAccessPage(String pageName) {
        return canAccessPage(this.session.getRole(), pageName);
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

                Theme.drawWaterWave(g2, w, h, h * 0.78, 22, 0.35, new Color(248, 237, 235, 65), null, false);
                Theme.drawWaterWave(g2, w, h, h * 0.88, 18, 0.75, new Color(248, 237, 235, 105), null, false);

                g2.dispose();
            }
        };

        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setLayout(new BorderLayout());
        sidebar.setBorder(new EmptyBorder(18, 14, 18, 14));

        JPanel topBrand = new JPanel();
        topBrand.setOpaque(false);
        topBrand.setLayout(new BoxLayout(topBrand, BoxLayout.Y_AXIS));

        JPanel logoBox = Theme.createLogoPanel(96, 58);

        JLabel appTitle = new JLabel("Ký Túc Xá UTT");
        appTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        appTitle.setForeground(Theme.TEXT_PRIMARY);
        appTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel appSub = new JLabel("Cổng thông tin Nhân viên");
        appSub.setFont(Theme.FONT_SMALL);
        appSub.setForeground(new Color(92, 68, 70));
        appSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        topBrand.add(logoBox);
        topBrand.add(Box.createVerticalStrut(8));
        topBrand.add(appTitle);
        topBrand.add(Box.createVerticalStrut(2));
        topBrand.add(appSub);
        topBrand.add(Box.createVerticalStrut(20));

        JPanel menuPanel = new JPanel();
        menuPanel.setOpaque(false);
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));

        String[] items = {
                PAGE_OVERVIEW, PAGE_STUDENTS, PAGE_ROOMS,
                PAGE_INVOICES, PAGE_CONTRACTS, PAGE_PROFILE
        };
        for (String item : items) {
            JButton btn = createMenuButton(item);
            menuButtons.put(item, btn);
            menuPanel.add(btn);
            menuPanel.add(Box.createVerticalStrut(6));
        }

        JPanel topAndMenu = new JPanel(new BorderLayout());
        topAndMenu.setOpaque(false);
        topAndMenu.add(topBrand, BorderLayout.NORTH);
        topAndMenu.add(menuPanel, BorderLayout.CENTER);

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
        logoutBtn.setFont(Theme.FONT_MENU);
        logoutBtn.setForeground(Theme.ERROR_RED);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.setPreferredSize(new Dimension(0, 42));
        logoutBtn.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn đăng xuất?",
                    "Đăng xuất", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                Session.logout();
                dispose();
                new LoginFrame().setVisible(true);
            }
        });

        sidebar.add(topAndMenu, BorderLayout.CENTER);
        sidebar.add(logoutBtn, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton createMenuButton(String pageName) {
        boolean allowed = canAccessPage(pageName);
        JButton btn = new JButton(pageName) {
            private boolean hovered = false;
            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { if (isEnabled()) { hovered = true; repaint(); } }
                    @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                boolean active = isEnabled() && pageName.equals(activePage);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (active) {
                    g2.setColor(Theme.CARD_WHITE);
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                    g2.setColor(Theme.CORAL_PINK);
                    g2.fill(new RoundRectangle2D.Double(4, 9, 4, getHeight() - 18, 4, 4));
                } else if (!isEnabled()) {
                    g2.setColor(new Color(248, 237, 235, 65));
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                } else if (hovered) {
                    g2.setColor(new Color(248, 237, 235, 115));
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(Theme.FONT_MENU);
        btn.setForeground(allowed ? Theme.TEXT_PRIMARY : Theme.TEXT_MUTED);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(0, 16, 0, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setEnabled(allowed);
        if (allowed) {
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> showPage(pageName));
        } else {
            btn.setCursor(Cursor.getDefaultCursor());
            btn.setToolTipText("Tài khoản " + session.getRole() + " không có quyền truy cập " + pageName + ".");
        }
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setPreferredSize(new Dimension(0, 42));
        return btn;
    }

    private JPanel createMainArea() {
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.BLUSH_BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.CARD_WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.WARM_PEACH),
                new EmptyBorder(12, 24, 12, 24)
        ));

        headerTitleLabel = new JLabel(PAGE_OVERVIEW);
        headerTitleLabel.setFont(Theme.FONT_PAGE_TITLE);
        headerTitleLabel.setForeground(Theme.TEXT_PRIMARY);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightHeader.setOpaque(false);

        boolean dbOn = store.isUsingDatabase();
        dbStatusBadge = Theme.createBadge(
                store.getModeLabel(),
                dbOn ? Theme.PILL_GREEN_BG : Theme.PILL_YELLOW_BG,
                dbOn ? Theme.PILL_GREEN_FG : Theme.PILL_YELLOW_FG
        );
        dbStatusBadge.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        dbStatusBadge.setToolTipText("Nhấn để kiểm tra lại kết nối MySQL (localhost:3306/hau)");
        dbStatusBadge.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                boolean connected = store.checkConnection();
                dbStatusBadge.setText(store.getModeLabel());
                dbStatusBadge.setBackground(connected ? Theme.PILL_GREEN_BG : Theme.PILL_YELLOW_BG);
                dbStatusBadge.setForeground(connected ? Theme.PILL_GREEN_FG : Theme.PILL_YELLOW_FG);
                dbStatusBadge.repaint();
                refreshOverview();
                JOptionPane.showMessageDialog(EmployeeDashboardFrame.this,
                        connected ? "Đã kết nối thành công tới MySQL (CSDL hau)."
                                : "Không kết nối được MySQL. Hệ thống đang chạy dữ liệu mẫu chuẩn SQL.",
                        "Trạng thái cơ sở dữ liệu", JOptionPane.INFORMATION_MESSAGE);
            }
        });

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
        JLabel roleLbl = new JLabel(session.getId() + " • " + session.getRole());
        roleLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        roleLbl.setForeground(Theme.TEXT_MUTED);
        userBadge.add(nameLbl);
        userBadge.add(roleLbl);

        rightHeader.add(dbStatusBadge);
        rightHeader.add(userBadge);

        header.add(headerTitleLabel, BorderLayout.WEST);
        header.add(rightHeader, BorderLayout.EAST);

        pageContainer.setBackground(Theme.BLUSH_BG);
        pageContainer.setBorder(new EmptyBorder(16, 20, 16, 20));

        pageContainer.add(createOverviewPage(), PAGE_OVERVIEW);
        if (canAccessPage(PAGE_STUDENTS)) {
            pageContainer.add(new StudentManagementPanel(session), PAGE_STUDENTS);
        }
        if (canAccessPage(PAGE_ROOMS)) {
            pageContainer.add(new RoomManagementPanel(session), PAGE_ROOMS);
        }
        if (canAccessPage(PAGE_INVOICES)) {
            pageContainer.add(new InvoiceManagementPanel(session), PAGE_INVOICES);
        }
        if (canAccessPage(PAGE_CONTRACTS)) {
            pageContainer.add(new ContractManagementPanel(session), PAGE_CONTRACTS);
        }
        pageContainer.add(new StaffProfilePanel(session), PAGE_PROFILE);

        right.add(header, BorderLayout.NORTH);
        right.add(pageContainer, BorderLayout.CENTER);
        return right;
    }

    private JPanel createOverviewPage() {
        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setOpaque(false);

        JPanel topStats = new JPanel(new BorderLayout(0, 10));
        topStats.setOpaque(false);
        JLabel sectionTitle = new JLabel("Thống kê chung");
        sectionTitle.setFont(Theme.FONT_SECTION_TITLE);
        sectionTitle.setForeground(Theme.TEXT_PRIMARY);

        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.setPreferredSize(new Dimension(0, 102));

        statStudents = new StatCard("Tổng sinh viên", "00", "Hồ sơ toàn KTX", Theme.CORAL_PINK);
        statRooms = new StatCard("Tổng số phòng", "00", "Tòa nhà A1 & A2", Theme.APRICOT);
        statContracts = new StatCard("Hợp đồng hiệu lực", "00", "Trạng thái Đã duyệt", Theme.SUCCESS_GREEN);
        statInvoices = new StatCard("Hóa đơn chờ thu", "00", "Chưa thanh toán", Theme.ERROR_RED);

        stats.add(statStudents);
        stats.add(statRooms);
        stats.add(statContracts);
        stats.add(statInvoices);

        topStats.add(sectionTitle, BorderLayout.NORTH);
        topStats.add(stats, BorderLayout.CENTER);

        JPanel bottomGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        bottomGrid.setOpaque(false);

        // Card trái: Tình hình ký túc xá
        RoundedCardPanel statusCard = new RoundedCardPanel(18, Theme.CARD_WHITE, Theme.WARM_PEACH);
        statusCard.setLayout(new BorderLayout(0, 12));
        statusCard.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel statusTitle = new JLabel("Tình hình ký túc xá");
        statusTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        statusTitle.setForeground(Theme.TEXT_PRIMARY);

        JPanel rows = new JPanel(new GridLayout(5, 1, 0, 8));
        rows.setOpaque(false);

        rowAvailableRooms = new JLabel("00");
        rowFullRooms = new JLabel("00");
        rowPendingContracts = new JLabel("00");
        rowUnpaidInvoices = new JLabel("00");
        rowRevenue = new JLabel("0 đ");

        rows.add(createStatusRow("Phòng còn chỗ", rowAvailableRooms, Theme.SUCCESS_GREEN));
        rows.add(createStatusRow("Phòng hết chỗ", rowFullRooms, Theme.ERROR_RED));
        rows.add(createStatusRow("Hợp đồng chờ duyệt", rowPendingContracts, Theme.PILL_YELLOW_FG));
        rows.add(createStatusRow("Hóa đơn chưa thanh toán", rowUnpaidInvoices, Theme.ERROR_RED));
        rows.add(createStatusRow("Tổng doanh thu đã thu", rowRevenue, Theme.ACCENT_DARK));

        statusCard.add(statusTitle, BorderLayout.NORTH);
        statusCard.add(rows, BorderLayout.CENTER);

        // Card phải: Lối tắt nghiệp vụ
        RoundedCardPanel shortcutCard = new RoundedCardPanel(18, Theme.CARD_WHITE, Theme.WARM_PEACH);
        shortcutCard.setLayout(new BorderLayout(0, 12));
        shortcutCard.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel shortcutTitle = new JLabel("Thao tác nhanh");
        shortcutTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        shortcutTitle.setForeground(Theme.TEXT_PRIMARY);

        JPanel buttons = new JPanel(new GridLayout(4, 1, 0, 10));
        buttons.setOpaque(false);
        buttons.add(createShortcutButton("Quản lý hồ sơ sinh viên", PAGE_STUDENTS));
        buttons.add(createShortcutButton("Kiểm tra & cập nhật phòng KTX", PAGE_ROOMS));
        buttons.add(createShortcutButton("Duyệt hợp đồng & xếp phòng", PAGE_CONTRACTS));
        buttons.add(createShortcutButton("Lập hóa đơn & thu tiền mặt", PAGE_INVOICES));

        shortcutCard.add(shortcutTitle, BorderLayout.NORTH);
        shortcutCard.add(buttons, BorderLayout.CENTER);

        bottomGrid.add(statusCard);
        bottomGrid.add(shortcutCard);

        content.add(topStats, BorderLayout.NORTH);
        content.add(bottomGrid, BorderLayout.CENTER);
        return content;
    }

    private JPanel createStatusRow(String label, JLabel valueLabel, Color valueColor) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BLUSH_BG));

        JLabel name = new JLabel(label);
        name.setFont(Theme.FONT_SUBTITLE);
        name.setForeground(Theme.TEXT_MUTED);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        valueLabel.setForeground(valueColor);
        valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        row.add(name, BorderLayout.WEST);
        row.add(valueLabel, BorderLayout.EAST);
        return row;
    }

    private JButton createShortcutButton(String text, String targetPage) {
        boolean allowed = canAccessPage(targetPage);
        GradientButton btn = new GradientButton(text, 12, 42, Theme.FONT_BUTTON_SM);
        btn.setEnabled(allowed);
        if (allowed) {
            btn.addActionListener(e -> showPage(targetPage));
        } else {
            btn.setCursor(Cursor.getDefaultCursor());
            btn.setToolTipText("Tài khoản " + session.getRole() + " không có quyền truy cập " + targetPage + ".");
        }
        return btn;
    }

    public void refreshOverview() {
        ThongKeTongQuan tk = store.getOverviewStats();
        int fullRooms = Math.max(0, tk.getTongPhong() - tk.getPhongConCho());

        statStudents.setValue(String.format("%02d", tk.getTongSinhVien()));
        statRooms.setValue(String.format("%02d", tk.getTongPhong()));
        statContracts.setValue(String.format("%02d", tk.getHopDongDaDuyet()));
        statInvoices.setValue(String.format("%02d", tk.getHoaDonChuaThanhToan()));

        rowAvailableRooms.setText(String.format("%02d phòng", tk.getPhongConCho()));
        rowFullRooms.setText(String.format("%02d phòng", fullRooms));
        rowPendingContracts.setText(String.format("%02d đơn", tk.getHopDongChoDuyet()));
        rowUnpaidInvoices.setText(String.format("%02d hóa đơn", tk.getHoaDonChuaThanhToan()));
        rowRevenue.setText(Theme.formatVnd(tk.getTongDoanhThuDaThu()));
    }

    public void showPage(String pageName) {
        String target = pageName == null ? PAGE_OVERVIEW : pageName;
        if (!canAccessPage(target)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tài khoản vai trò " + session.getRole() + " không có quyền truy cập \"" + target + "\".",
                    "Không có quyền truy cập",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        activePage = target;
        pageLayout.show(pageContainer, target);
        headerTitleLabel.setText(target);
        if (PAGE_OVERVIEW.equals(target)) {
            refreshOverview();
        }
        for (JButton btn : menuButtons.values()) {
            btn.repaint();
        }
    }
}


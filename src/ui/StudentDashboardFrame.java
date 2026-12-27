package ui;

import Model.HOADON;
import Model.HOPDONG;
import Model.PHONG;
import Model.SINHVIEN;
import config.Session;
import Model.UserSession;
import ui.Theme.GradientButton;
import ui.Theme.RoundedCardPanel;
import ui.Theme.RoundedPasswordField;
import ui.Theme.RoundedTextField;
import ui.Theme.StatCard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Giao diện Dashboard dành cho Sinh viên Ký túc xá UTT.
 * Đồng bộ bảng màu & components từ Theme và lấy dữ liệu thật từ DormDataStore
 * (MySQL hau hoặc dữ liệu mẫu chuẩn SQL) theo đúng mã sinh viên đăng nhập.
 */
public class StudentDashboardFrame extends JFrame {
    private static final String CARD_OVERVIEW  = "OVERVIEW";
    private static final String CARD_ROOMS     = "ROOMS";
    private static final String CARD_CONTRACTS = "CONTRACTS";
    private static final String CARD_BILLS     = "BILLS";
    private static final String CARD_PROFILE   = "PROFILE";

    private final UserSession session;
    private final DormDataStore store = DormDataStore.getInstance();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainContentPanel = new JPanel(cardLayout);
    private final List<JButton> menuButtons = new ArrayList<>();

    private JLabel headerTitleLabel;
    private JLabel dbStatusBadge;
    private String activeCard = CARD_OVERVIEW;

    // Dynamic widgets
    private StatCard kpiRoom;
    private StatCard kpiContract;
    private StatCard kpiBill;
    private StatCard kpiDiscount;
    private JPanel overviewContractRows;
    private JPanel overviewBillRows;
    private DefaultTableModel contractTableModel;
    private DefaultTableModel billTableModel;
    private Runnable reloadRoomsAction;
    private JLabel profilePriorityLbl;
    private RoundedTextField profilePhoneField;
    private RoundedTextField profileEmailField;

    public StudentDashboardFrame(UserSession session) {
        this.session = session;

        setTitle("Ký Túc Xá UTT — Cổng Sinh Viên");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 680);
        setMinimumSize(new Dimension(1020, 620));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BLUSH_BG);

        root.add(createSidebar(), BorderLayout.WEST);
        root.add(createRightContainer(), BorderLayout.CENTER);

        setContentPane(root);
        store.addChangeListener(this::refreshAllStudentData);
        refreshAllStudentData();
        switchTab(CARD_OVERVIEW, "Tổng quan");
    }
    //Tạo sidebar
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

        JLabel appSub = new JLabel("Cổng thông tin Sinh viên");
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

        menuPanel.add(createMenuButton("Tổng quan", CARD_OVERVIEW, "Tổng quan"));
        menuPanel.add(Box.createVerticalStrut(6));
        menuPanel.add(createMenuButton("Phòng KTX", CARD_ROOMS, "Danh sách Phòng KTX"));
        menuPanel.add(Box.createVerticalStrut(6));
        menuPanel.add(createMenuButton("Hợp đồng & Đăng ký", CARD_CONTRACTS, "Hợp đồng & Đăng ký phòng"));
        menuPanel.add(Box.createVerticalStrut(6));
        menuPanel.add(createMenuButton("Hóa đơn Điện - Nước", CARD_BILLS, "Hóa đơn Điện - Nước"));
        menuPanel.add(Box.createVerticalStrut(6));
        menuPanel.add(createMenuButton("Hồ sơ cá nhân", CARD_PROFILE, "Hồ sơ Sinh viên"));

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

    private JButton createMenuButton(String label, String cardKey, String pageTitle) {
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

        btn.setFont(Theme.FONT_MENU);
        btn.setForeground(Theme.TEXT_PRIMARY);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(0, 16, 0, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setPreferredSize(new Dimension(0, 42));
        btn.addActionListener(e -> switchTab(cardKey, pageTitle));

        menuButtons.add(btn);
        return btn;
    }

    private JPanel createRightContainer() {
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.BLUSH_BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.CARD_WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.WARM_PEACH),
                new EmptyBorder(12, 24, 12, 24)
        ));

        headerTitleLabel = new JLabel("Tổng quan");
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
                refreshAllStudentData();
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

        JLabel idLbl = new JLabel(session.getId());
        idLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        idLbl.setForeground(Theme.TEXT_MUTED);

        userBadge.add(nameLbl);
        userBadge.add(idLbl);

        rightHeader.add(dbStatusBadge);
        rightHeader.add(userBadge);

        header.add(headerTitleLabel, BorderLayout.WEST);
        header.add(rightHeader, BorderLayout.EAST);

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

    private void switchTab(String cardKey, String title) {
        activeCard = cardKey;
        headerTitleLabel.setText(title);
        cardLayout.show(mainContentPanel, cardKey);
        if (CARD_OVERVIEW.equals(cardKey)) {
            refreshAllStudentData();
        }
        for (JButton b : menuButtons) {
            b.repaint();
        }
    }

    // ==================== 1. TỔNG QUAN ====================
    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setOpaque(false);

        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.setPreferredSize(new Dimension(0, 102));

        kpiRoom = new StatCard("Phòng đang ở", "—", "Chưa xếp phòng", Theme.CORAL_PINK);
        kpiContract = new StatCard("Hợp đồng hiện tại", "—", "Chưa có hợp đồng", Theme.APRICOT);
        kpiBill = new StatCard("Hóa đơn gần nhất", "0 đ", "Chưa phát sinh", Theme.SOFT_ROSE);
        kpiDiscount = new StatCard("Mức miễn giảm", "0%", "Không thuộc diện ưu tiên", Theme.WARM_PEACH);

        kpiRow.add(kpiRoom);
        kpiRow.add(kpiContract);
        kpiRow.add(kpiBill);
        kpiRow.add(kpiDiscount);

        JPanel detailGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        detailGrid.setOpaque(false);

        RoundedCardPanel leftCard = new RoundedCardPanel(18, Theme.CARD_WHITE, Theme.WARM_PEACH);
        leftCard.setLayout(new BorderLayout(0, 12));
        leftCard.setBorder(new EmptyBorder(20, 22, 20, 22));

        JLabel leftTitle = new JLabel("Thông tin phòng & Hợp đồng gần nhất");
        leftTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        leftTitle.setForeground(Theme.TEXT_PRIMARY);

        overviewContractRows = new JPanel(new GridLayout(0, 2, 8, 10));
        overviewContractRows.setOpaque(false);

        GradientButton goContractBtn = new GradientButton("Xem chi tiết Hợp đồng", 12, 42, Theme.FONT_BUTTON_SM);
        goContractBtn.addActionListener(e -> switchTab(CARD_CONTRACTS, "Hợp đồng & Đăng ký phòng"));

        leftCard.add(leftTitle, BorderLayout.NORTH);
        leftCard.add(overviewContractRows, BorderLayout.CENTER);
        leftCard.add(goContractBtn, BorderLayout.SOUTH);

        RoundedCardPanel rightCard = new RoundedCardPanel(18, Theme.CARD_WHITE, Theme.WARM_PEACH);
        rightCard.setLayout(new BorderLayout(0, 12));
        rightCard.setBorder(new EmptyBorder(20, 22, 20, 22));

        JLabel rightTitle = new JLabel("Hóa đơn Điện - Nước gần nhất");
        rightTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        rightTitle.setForeground(Theme.TEXT_PRIMARY);

        overviewBillRows = new JPanel(new GridLayout(0, 2, 8, 10));
        overviewBillRows.setOpaque(false);

        GradientButton goBillBtn = new GradientButton("Xem tất cả Hóa đơn", 12, 42, Theme.FONT_BUTTON_SM);
        goBillBtn.addActionListener(e -> switchTab(CARD_BILLS, "Hóa đơn Điện - Nước"));

        rightCard.add(rightTitle, BorderLayout.NORTH);
        rightCard.add(overviewBillRows, BorderLayout.CENTER);
        rightCard.add(goBillBtn, BorderLayout.SOUTH);

        detailGrid.add(leftCard);
        detailGrid.add(rightCard);

        panel.add(kpiRow, BorderLayout.NORTH);
        panel.add(detailGrid, BorderLayout.CENTER);
        return panel;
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

    // ==================== 2. PHÒNG KTX ====================
    private JPanel createRoomsPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 14));
        wrapper.setOpaque(false);

        RoundedCardPanel filterCard = new RoundedCardPanel(16, Theme.CARD_WHITE, Theme.WARM_PEACH);
        filterCard.setLayout(new BorderLayout(12, 0));
        filterCard.setBorder(new EmptyBorder(10, 16, 12, 16));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setOpaque(false);

        RoundedTextField searchField = new RoundedTextField("Tìm mã phòng, tên phòng, loại...");
        searchField.setPreferredSize(new Dimension(225, 36));

        JComboBox<String> areaFilter = Theme.createComboBox(new String[]{"Tất cả khu", "Nam", "Nữ"});
        areaFilter.setPreferredSize(new Dimension(112, 36));

        JComboBox<String> statusFilter = Theme.createComboBox(new String[]{"Tất cả trạng thái", "Còn chỗ", "Hết chỗ"});
        statusFilter.setPreferredSize(new Dimension(136, 36));

        filterBar.add(searchField);
        filterBar.add(areaFilter);
        filterBar.add(statusFilter);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        legend.setOpaque(false);
        legend.add(Theme.createBadge("● Còn chỗ", Theme.PILL_GREEN_BG, Theme.PILL_GREEN_FG));
        legend.add(Theme.createBadge("● Hết chỗ", Theme.PILL_RED_BG, Theme.PILL_RED_FG));

        filterCard.add(filterBar, BorderLayout.WEST);
        filterCard.add(legend, BorderLayout.EAST);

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

        reloadRoomsAction = () -> {
            gridPanel.removeAll();
            String q = searchField.getText().trim().toLowerCase();
            String area = (String) areaFilter.getSelectedItem();
            String st = (String) statusFilter.getSelectedItem();

            for (PHONG room : store.getAllRooms()) {
                boolean matchQ = q.isEmpty()
                        || room.getMaPhong().toLowerCase().contains(q)
                        || room.getTenPhong().toLowerCase().contains(q)
                        || room.getLoaiPhong().toLowerCase().contains(q);
                boolean matchArea = area == null || "Tất cả khu".equals(area) || area.equals(room.getGioiTinhKhu());
                boolean matchSt = statusFilter.getSelectedItem() == null
                        || "Tất cả trạng thái".equals(st) || st.equals(room.getTinhTrangPhong());
                if (matchQ && matchArea && matchSt) {
                    gridPanel.add(createRoomCard(room));
                }
            }
            gridPanel.revalidate();
            gridPanel.repaint();
        };

        Theme.attachLiveSearch(searchField, reloadRoomsAction);
        areaFilter.addActionListener(e -> reloadRoomsAction.run());
        statusFilter.addActionListener(e -> reloadRoomsAction.run());

        wrapper.add(filterCard, BorderLayout.NORTH);
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createRoomCard(PHONG room) {
        int occ = store.countOccupants(room.getMaPhong());
        boolean available = "Còn chỗ".equals(room.getTinhTrangPhong());
        String myGender = session.getGender();
        boolean sameGender = myGender.isEmpty() || myGender.equalsIgnoreCase(room.getGioiTinhKhu());

        Color cardBg = available ? Theme.CARD_WHITE : new Color(253, 240, 238);
        Color cardBorder = available ? new Color(183, 228, 199) : Theme.CORAL_PINK;
        Color accentBar = available ? Theme.SUCCESS_GREEN : Theme.ERROR_RED;
        Color[] pillColors = Theme.getStatusColors(room.getTinhTrangPhong());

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
        card.setPreferredSize(new Dimension(0, 194));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        JLabel title = new JLabel(room.getTenPhong());
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(Theme.TEXT_PRIMARY);
        JLabel badge = Theme.createBadge(room.getTinhTrangPhong(), pillColors[0], pillColors[1]);
        top.add(title, BorderLayout.WEST);
        top.add(badge, BorderLayout.EAST);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JLabel khuLbl = new JLabel(room.getTenKhu());
        khuLbl.setFont(Theme.FONT_SMALL);
        khuLbl.setForeground(Theme.TEXT_MUTED);

        JLabel typeLbl = new JLabel(room.getLoaiPhong() + " • " + occ + "/" + room.getSucChua() + " người");
        typeLbl.setFont(Theme.FONT_SMALL);
        typeLbl.setForeground(Theme.TEXT_PRIMARY);

        JLabel priceLbl = new JLabel(Theme.formatVnd(room.getDonGiaThang()) + " / tháng");
        priceLbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        priceLbl.setForeground(available ? Theme.ACCENT_DARK : Theme.ERROR_RED);

        body.add(khuLbl);
        body.add(Box.createVerticalStrut(4));
        body.add(typeLbl);
        body.add(Box.createVerticalStrut(8));
        body.add(priceLbl);

        JButton actionBtn;
        if (!available) {
            actionBtn = Theme.createDisabledPillButton("Đã hết chỗ", null);
        } else if (!sameGender) {
            actionBtn = Theme.createDisabledPillButton("Khác khu (" + room.getGioiTinhKhu() + ")",
                    "Sinh viên " + myGender + " không thể đăng ký khu " + room.getGioiTinhKhu());
        } else {
            actionBtn = new GradientButton("Đăng ký nội trú", 12, 36, Theme.FONT_BUTTON_SM);
            actionBtn.addActionListener(e -> openRegisterDialog());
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

        GradientButton registerBtn = new GradientButton("+ Gửi đơn đăng ký phòng", 12, 38, Theme.FONT_BUTTON_SM);
        registerBtn.setPreferredSize(new Dimension(210, 38));
        registerBtn.addActionListener(e -> openRegisterDialog());

        topBar.add(note, BorderLayout.WEST);
        topBar.add(registerBtn, BorderLayout.EAST);

        String[] cols = {"Mã HĐ", "Phòng", "Học kỳ", "Năm học", "Ngày bắt đầu", "Ngày kết thúc", "Tiền cọc", "Miễn giảm", "Trạng thái"};
        contractTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = Theme.createStyledTable(contractTableModel, 8);
        Theme.centerColumns(table, 0, 1, 2, 3, 4, 5, 6, 7);
        card.add(topBar, BorderLayout.NORTH);
        card.add(Theme.createTableScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private void openRegisterDialog() {
        JComboBox<String> hkBox = new JComboBox<>(new String[]{"HK1", "HK2", "HK hè"});
        JComboBox<String> yearBox = new JComboBox<>(new String[]{"2026-2027", "2027-2028"});

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.add(new JLabel("Học kỳ:")); form.add(hkBox);
        form.add(new JLabel("Năm học:")); form.add(yearBox);

        int res = JOptionPane.showConfirmDialog(this, form,
                "Gửi đơn đăng ký nội trú KTX", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String hk = (String) hkBox.getSelectedItem();
            String year = (String) yearBox.getSelectedItem();
            String newId = store.registerContract(session.getId(), hk, year);
            JOptionPane.showMessageDialog(this,
                    "Đã gửi đơn đăng ký " + newId + " cho " + hk + " (" + year + ") — Trạng thái: Chờ duyệt!\n"
                            + "Tổ Hồ sơ sẽ xét duyệt và xếp phòng phù hợp với giới tính của bạn.",
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Không thể đăng ký", JOptionPane.WARNING_MESSAGE);
        }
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

        String[] cols = {"Mã HĐơn", "Mã HĐ", "Kỳ", "Điện (Cũ→Mới)", "Nước (Cũ→Mới)",
                "Tiền phòng", "Tiền điện", "Tiền nước", "Tổng tiền", "Hạn nộp", "Trạng thái"};
        billTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = Theme.createStyledTable(billTableModel, 10);
        Theme.centerColumns(table, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9);
        card.add(topSection, BorderLayout.NORTH);
        card.add(Theme.createTableScrollPane(table), BorderLayout.CENTER);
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

        addProfileRow(form, "Mã sinh viên:", new JLabel(session.getId()), true);
        addProfileRow(form, "Họ và tên:", new JLabel(session.getFullName()), true);
        addProfileRow(form, "Giới tính:", new JLabel(session.getGender().isEmpty() ? "—" : session.getGender()), true);
        addProfileRow(form, "Lớp / Khoa:", new JLabel(session.getExtraInfo()), true);
        profilePriorityLbl = new JLabel("Không (Miễn giảm 0%)");
        addProfileRow(form, "Đối tượng ưu tiên:", profilePriorityLbl, true);

        profilePhoneField = new RoundedTextField("Nhập số điện thoại");
        profilePhoneField.setPreferredSize(new Dimension(0, 38));
        addProfileInputRow(form, "Số điện thoại:", profilePhoneField, true);

        profileEmailField = new RoundedTextField("Nhập email");
        profileEmailField.setPreferredSize(new Dimension(0, 38));
        addProfileInputRow(form, "Email:", profileEmailField, true);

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
        changePassBtn.addActionListener(e -> openChangePasswordDialog());
        passRight.add(masked, BorderLayout.WEST);
        passRight.add(changePassBtn, BorderLayout.EAST);
        passRow.add(passLbl);
        passRow.add(passRight);
        form.add(passRow);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        GradientButton saveBtn = new GradientButton("Lưu thay đổi", 12, 42, Theme.FONT_BUTTON_SM);
        saveBtn.setPreferredSize(new Dimension(170, 42));
        saveBtn.addActionListener(e -> {
            try {
                store.updateStudentContact(session.getId(),
                        profilePhoneField.getText().trim(),
                        profileEmailField.getText().trim());
                JOptionPane.showMessageDialog(this,
                        "Đã cập nhật thông tin liên hệ của sinh viên " + session.getFullName() + "!",
                        "Cập nhật thành công", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
            }
        });
        footer.add(saveBtn);

        card.add(title, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void openChangePasswordDialog() {
        RoundedPasswordField oldField = new RoundedPasswordField("Mật khẩu hiện tại");
        RoundedPasswordField newField = new RoundedPasswordField("Mật khẩu mới (>= 4 ký tự)");
        RoundedPasswordField confirmField = new RoundedPasswordField("Nhập lại mật khẩu mới");
        oldField.setPreferredSize(new Dimension(240, 38));
        newField.setPreferredSize(new Dimension(240, 38));
        confirmField.setPreferredSize(new Dimension(240, 38));

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.add(new JLabel("Mật khẩu hiện tại:")); form.add(oldField);
        form.add(new JLabel("Mật khẩu mới:")); form.add(newField);
        form.add(new JLabel("Nhập lại mật khẩu mới:")); form.add(confirmField);

        int res = JOptionPane.showConfirmDialog(this, form,
                "Đổi mật khẩu sinh viên", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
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
            store.changeStudentPassword(session.getId(), oldP, newP);
            JOptionPane.showMessageDialog(this, "Đổi mật khẩu thành công!",
                    "Hoàn tất", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Không thể đổi mật khẩu", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void addProfileRow(JPanel form, String k, JLabel valueLbl, boolean withDivider) {
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                withDivider ? BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BLUSH_BG) : BorderFactory.createEmptyBorder(),
                new EmptyBorder(10, 0, 10, 0)
        ));
        JLabel kLbl = new JLabel(k);
        kLbl.setFont(Theme.FONT_SMALL);
        kLbl.setForeground(Theme.TEXT_MUTED);
        valueLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        valueLbl.setForeground(Theme.TEXT_PRIMARY);
        row.add(kLbl);
        row.add(valueLbl);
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

    // ==================== NẠP DỮ LIỆU ĐỘNG THEO SINH VIÊN ====================
    private void refreshAllStudentData() {
        SINHVIEN sv = store.getStudentById(session.getId());
        List<HOPDONG> contracts = store.getContractsByStudent(session.getId());
        List<HOADON> bills = store.getInvoicesByStudent(session.getId());

        // Tìm hợp đồng ưu tiên hiển thị (Đã duyệt -> mới nhất)
        HOPDONG activeHd = null;
        for (HOPDONG hd : contracts) {
            if ("Đã duyệt".equals(hd.getTrangThai())) {
                activeHd = hd;
                break;
            }
        }
        if (activeHd == null && !contracts.isEmpty()) {
            activeHd = contracts.get(0);
        }

        // KPI 1: Phòng đang ở
        PHONG room = (activeHd != null && activeHd.getMaPhong() != null)
                ? store.getRoomById(activeHd.getMaPhong()) : null;
        if (room != null && "Đã duyệt".equals(activeHd.getTrangThai())) {
            kpiRoom.setValue(room.getTenPhong());
            kpiRoom.setSubtitle(room.getTenKhu() + " • " + room.getSucChua() + " người");
        } else {
            kpiRoom.setValue("Chưa xếp");
            kpiRoom.setSubtitle(activeHd == null ? "Chưa đăng ký KTX" : activeHd.getTrangThai());
        }

        // KPI 2: Hợp đồng hiện tại
        if (activeHd != null) {
            kpiContract.setValue(activeHd.getMaHD());
            kpiContract.setSubtitle(activeHd.getTrangThai() + " • " + activeHd.getHocKy() + " (" + activeHd.getNamHoc() + ")");
        } else {
            kpiContract.setValue("Chưa có");
            kpiContract.setSubtitle("Gửi đơn tại tab Hợp đồng");
        }

        // KPI 3: Hóa đơn gần nhất
        HOADON latestBill = bills.isEmpty() ? null : bills.get(0);
        if (latestBill != null) {
            kpiBill.setValue(Theme.formatVnd(latestBill.getTongTien()));
            kpiBill.setSubtitle("Kỳ " + latestBill.getKyHoaDon() + " • " + latestBill.getTrangThaiThanhToan());
        } else {
            kpiBill.setValue("0 đ");
            kpiBill.setSubtitle("Chưa phát sinh hóa đơn");
        }

        // KPI 4: Miễn giảm
        BigDecimal mg = sv != null && sv.getTyLeMienGiam() != null ? sv.getTyLeMienGiam() : BigDecimal.ZERO;
        String uuTien = sv != null && sv.getDoiTuongUuTien() != null && !sv.getDoiTuongUuTien().isEmpty()
                ? sv.getDoiTuongUuTien() : "Không thuộc diện ưu tiên";
        kpiDiscount.setValue(mg.stripTrailingZeros().toPlainString() + "%");
        kpiDiscount.setSubtitle(uuTien);

        // Overview: Card hợp đồng
        overviewContractRows.removeAll();
        if (activeHd != null) {
            addKeyValue(overviewContractRows, "Mã hợp đồng:", activeHd.getMaHD());
            addKeyValue(overviewContractRows, "Phòng / Khu:",
                    room != null ? room.getTenPhong() + " • " + room.getTenKhu() : "Chưa xếp phòng");
            addKeyValue(overviewContractRows, "Loại phòng:",
                    room != null ? room.getLoaiPhong() + " (" + Theme.formatVnd(room.getDonGiaThang()) + ")" : "—");
            addKeyValue(overviewContractRows, "Thời hạn:",
                    activeHd.getNgayBatDau() != null
                            ? activeHd.getNgayBatDau() + " → " + activeHd.getNgayKetThuc() : "Chưa xác định");
            addKeyValue(overviewContractRows, "Tiền cọc:", Theme.formatVnd(activeHd.getTienCoc()));
            addKeyValue(overviewContractRows, "Trạng thái:", activeHd.getTrangThai());
        } else {
            addKeyValue(overviewContractRows, "Trạng thái:", "Chưa có hợp đồng");
            addKeyValue(overviewContractRows, "Gợi ý:", "Chuyển sang tab Phòng KTX để đăng ký");
        }
        overviewContractRows.revalidate();
        overviewContractRows.repaint();

        // Overview: Card hóa đơn
        overviewBillRows.removeAll();
        if (latestBill != null) {
            addKeyValue(overviewBillRows, "Mã hóa đơn:", latestBill.getMaHoaDon() + " (Kỳ " + latestBill.getKyHoaDon() + ")");
            addKeyValue(overviewBillRows, "Chỉ số điện:",
                    latestBill.getChiSoDienCu().stripTrailingZeros().toPlainString() + " → "
                            + latestBill.getChiSoDienMoi().stripTrailingZeros().toPlainString() + " kWh");
            addKeyValue(overviewBillRows, "Chỉ số nước:",
                    latestBill.getChiSoNuocCu().stripTrailingZeros().toPlainString() + " → "
                            + latestBill.getChiSoNuocMoi().stripTrailingZeros().toPlainString() + " m³");
            addKeyValue(overviewBillRows, "Tổng tiền:", Theme.formatVnd(latestBill.getTongTien()));
            addKeyValue(overviewBillRows, "Hạn nộp:", latestBill.getHanNop() == null ? "—" : latestBill.getHanNop().toString());
            addKeyValue(overviewBillRows, "Trạng thái:", latestBill.getTrangThaiThanhToan());
        } else {
            addKeyValue(overviewBillRows, "Thông báo:", "Chưa có hóa đơn nào");
            addKeyValue(overviewBillRows, "Thanh toán:", "Thu tiền mặt tại BQL KTX");
        }
        overviewBillRows.revalidate();
        overviewBillRows.repaint();

        // Bảng Hợp đồng
        contractTableModel.setRowCount(0);
        for (HOPDONG hd : contracts) {
            String mgStr = (hd.getTyLeMienGiamApDung() == null ? "0" : hd.getTyLeMienGiamApDung().stripTrailingZeros().toPlainString()) + "%";
            contractTableModel.addRow(new Object[]{
                    hd.getMaHD(),
                    hd.getMaPhong() == null ? "Chưa xếp" : hd.getMaPhong(),
                    hd.getHocKy(),
                    hd.getNamHoc(),
                    hd.getNgayBatDau() == null ? "—" : hd.getNgayBatDau().toString(),
                    hd.getNgayKetThuc() == null ? "—" : hd.getNgayKetThuc().toString(),
                    Theme.formatVnd(hd.getTienCoc()),
                    mgStr,
                    hd.getTrangThai()
            });
        }

        // Bảng Hóa đơn
        billTableModel.setRowCount(0);
        for (HOADON b : bills) {
            billTableModel.addRow(new Object[]{
                    b.getMaHoaDon(),
                    b.getMaHD(),
                    b.getKyHoaDon(),
                    b.getChiSoDienCu().stripTrailingZeros().toPlainString() + " → " + b.getChiSoDienMoi().stripTrailingZeros().toPlainString(),
                    b.getChiSoNuocCu().stripTrailingZeros().toPlainString() + " → " + b.getChiSoNuocMoi().stripTrailingZeros().toPlainString(),
                    Theme.formatVnd(b.getTienPhong()),
                    Theme.formatVnd(b.getTienDien()),
                    Theme.formatVnd(b.getTienNuoc()),
                    Theme.formatVnd(b.getTongTien()),
                    b.getHanNop() == null ? "—" : b.getHanNop().toString(),
                    b.getTrangThaiThanhToan()
            });
        }

        // Hồ sơ cá nhân
        if (sv != null) {
            profilePriorityLbl.setText(uuTien + " (Miễn giảm " + mg.stripTrailingZeros().toPlainString() + "%)");
            profilePhoneField.setText(sv.getSoDienThoai() == null ? "" : sv.getSoDienThoai());
            profileEmailField.setText(sv.getEmail() == null ? "" : sv.getEmail());
        }

        if (reloadRoomsAction != null) {
            reloadRoomsAction.run();
        }
    }
}

package ui;

import model.UserSession;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Dashboard nhân viên KTX UTT.
 * Bố cục bám theo thiết kế Figma: sidebar gradient, header,
 * 4 thẻ thống kê và khung tình hình ký túc xá.
 *
 * Lưu ý: các số liệu hiện là dữ liệu mẫu để dựng giao diện.
 * Bước tiếp theo sẽ kết nối các số liệu này với MySQL/DAO.
 */
public class EmployeeDashboardFrame extends JFrame {

    private final UserSession session;
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pageContainer = new JPanel(pageLayout);
    private final Map<String, JButton> menuButtons = new LinkedHashMap<>();
    private JLabel headerTitleLabel;

    private static final Color BG = new Color(248, 237, 235);
    private static final Color WHITE = new Color(255, 250, 249);
    private static final Color TEXT = new Color(74, 52, 54);
    private static final Color MUTED = new Color(138, 110, 112);
    private static final Color ACTIVE = new Color(255, 250, 249);

    public EmployeeDashboardFrame(UserSession session) {
        this.session = session;

        setTitle("Ký Túc Xá UTT — Trang nhân viên");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 650);
        setMinimumSize(new Dimension(980, 600));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(createSidebar(), BorderLayout.WEST);
        root.add(createMainArea(), BorderLayout.CENTER);

        setContentPane(root);
        showPage("Tổng quan");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(254, 213, 205),
                        getWidth(), getHeight(), new Color(255, 198, 158));
                g2.setPaint(gradient);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(255, 255, 255, 55));
                g2.fillOval(-55, getHeight() - 150, getWidth() + 100, 190);
                g2.dispose();
            }
        };
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(184, 0));
        sidebar.setBorder(new EmptyBorder(15, 12, 14, 12));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JPanel logoBox = new JPanel(new GridBagLayout());
        logoBox.setOpaque(false);
        logoBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoBox.setPreferredSize(new Dimension(66, 48));
        logoBox.setMaximumSize(new Dimension(66, 48));
        logoBox.setBorder(BorderFactory.createLineBorder(
                new Color(232, 143, 119), 1));
        JLabel logoText = new JLabel("UTT");
        logoText.setFont(new Font("SansSerif", Font.BOLD, 21));
        logoText.setForeground(new Color(197, 112, 83));
        logoBox.add(logoText);

        JLabel schoolName = new JLabel("Ký Túc Xá UTT");
        schoolName.setFont(new Font("SansSerif", Font.BOLD, 15));
        schoolName.setForeground(TEXT);
        schoolName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = new JLabel("Cổng thông tin Nhân viên");
        description.setFont(new Font("SansSerif", Font.PLAIN, 10));
        description.setForeground(MUTED);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(logoBox);
        top.add(Box.createVerticalStrut(8));
        top.add(schoolName);
        top.add(Box.createVerticalStrut(3));
        top.add(description);
        top.add(Box.createVerticalStrut(18));

        String[] items = {
                "Tổng quan",
                "Quản lý sinh viên",
                "Quản lý phòng",
                "Quản lý hóa đơn",
                "Quản lý hợp đồng",
                "Hồ sơ cá nhân"
        };

        for (String item : items) {
            JButton button = createMenuButton(item);
            menuButtons.put(item, button);
            top.add(button);
            top.add(Box.createVerticalStrut(5));
        }

        sidebar.add(top, BorderLayout.NORTH);

        JButton logout = new JButton("Đăng xuất");
        logout.setFont(new Font("SansSerif", Font.BOLD, 12));
        logout.setForeground(new Color(190, 75, 83));
        logout.setBackground(new Color(255, 250, 249, 220));
        logout.setFocusPainted(false);
        logout.setBorder(new EmptyBorder(10, 8, 10, 8));
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(logout, BorderLayout.SOUTH);
        sidebar.add(bottom, BorderLayout.SOUTH);

        return sidebar;
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("SansSerif", Font.BOLD, 11));
        button.setForeground(TEXT);
        button.setBackground(new Color(255, 255, 255, 0));
        button.setBorder(new EmptyBorder(10, 12, 10, 8));
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.addActionListener(e -> showPage(text));
        return button;
    }

    private JPanel createMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(WHITE);
        header.setBorder(new EmptyBorder(13, 20, 13, 20));
        header.setPreferredSize(new Dimension(0, 56));

        headerTitleLabel = new JLabel("Tổng quan");
        headerTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        headerTitleLabel.setForeground(TEXT);

        String fullName = session == null ? "Nhân viên" : session.getFullName();
        JLabel account = new JLabel("●  " + fullName + "  ");
        account.setFont(new Font("SansSerif", Font.BOLD, 12));
        account.setForeground(new Color(190, 115, 103));

        header.add(headerTitleLabel, BorderLayout.WEST);
        header.add(account, BorderLayout.EAST);

        pageContainer.setBackground(BG);
        pageContainer.add(createOverviewPage(), "Tổng quan");

        String[] otherPages = {
                "Quản lý sinh viên", "Quản lý phòng", "Quản lý hóa đơn",
                "Quản lý hợp đồng", "Hồ sơ cá nhân"
        };
        for (String page : otherPages) {
            pageContainer.add(createComingSoonPage(page), page);
        }

        main.add(header, BorderLayout.NORTH);
        main.add(pageContainer, BorderLayout.CENTER);
        return main;
    }

    private JPanel createOverviewPage() {
        JPanel content = new JPanel();
        content.setBackground(BG);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(22, 18, 20, 18));

        JLabel sectionTitle = new JLabel("Thống kê chung");
        sectionTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        sectionTitle.setForeground(TEXT);
        sectionTitle.setBorder(new EmptyBorder(0, 22, 16, 0));
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 94));
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.add(createStatCard("Tổng sinh viên", "08"));
        stats.add(createStatCard("Tổng số phòng", "07"));
        stats.add(createStatCard("Hợp đồng hoạt động", "08"));
        stats.add(createStatCard("Hóa đơn cần thanh toán", "02"));

        JLabel statusTitle = new JLabel("Tình hình ký túc xá");
        statusTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        statusTitle.setForeground(TEXT);
        statusTitle.setBorder(new EmptyBorder(32, 22, 16, 0));
        statusTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel statusCard = createStatusCard();
        statusCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        content.add(sectionTitle);
        content.add(stats);
        content.add(statusTitle);
        content.add(statusCard);
        content.add(Box.createVerticalGlue());

        return content;
    }

    private JPanel createStatCard(String label, String value) {
        JPanel card = new RoundedPanel(18, WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(17, 8, 13, 8));

        JLabel name = new JLabel(label);
        name.setFont(new Font("SansSerif", Font.PLAIN, 11));
        name.setForeground(MUTED);
        name.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel number = new JLabel(value);
        number.setFont(new Font("SansSerif", Font.BOLD, 19));
        number.setForeground(TEXT);
        number.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(name);
        card.add(Box.createVerticalStrut(12));
        card.add(number);
        return card;
    }

    private JPanel createStatusCard() {
        JPanel card = new RoundedPanel(18, WHITE);
        card.setLayout(new GridLayout(4, 1, 0, 0));
        card.setBorder(new EmptyBorder(14, 40, 14, 40));

        addStatusRow(card, "Phòng còn chỗ", "06");
        addStatusRow(card, "Phòng hết chỗ", "01");
        addStatusRow(card, "Hóa đơn chờ thanh toán", "02");
        addStatusRow(card, "Hợp đồng chờ duyệt", "02");
        return card;
    }

    private void addStatusRow(JPanel parent, String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);

        JLabel name = new JLabel(label);
        name.setFont(new Font("SansSerif", Font.BOLD, 11));
        name.setForeground(MUTED);

        JLabel number = new JLabel(value);
        number.setFont(new Font("SansSerif", Font.PLAIN, 12));
        number.setForeground(TEXT);
        number.setHorizontalAlignment(SwingConstants.RIGHT);

        row.add(name, BorderLayout.WEST);
        row.add(number, BorderLayout.EAST);
        parent.add(row);
    }

    private JPanel createComingSoonPage(String pageName) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG);

        JLabel label = new JLabel(pageName + " — Đang xây dựng");
        label.setFont(new Font("SansSerif", Font.BOLD, 18));
        label.setForeground(TEXT);
        panel.add(label);

        return panel;
    }

    private void showPage(String pageName) {
        pageLayout.show(pageContainer, pageName);
        if (headerTitleLabel != null) {
            headerTitleLabel.setText(pageName);
        }

        for (Map.Entry<String, JButton> entry : menuButtons.entrySet()) {
            boolean selected = entry.getKey().equals(pageName);
            JButton button = entry.getValue();
            button.setOpaque(selected);
            button.setContentAreaFilled(selected);
            button.setBackground(selected ? ACTIVE : new Color(255, 255, 255, 0));
            button.setBorder(selected
                    ? BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 3, 0, 0,
                                new Color(237, 151, 143)),
                        new EmptyBorder(10, 9, 10, 8))
                    : new EmptyBorder(10, 12, 10, 8));
            button.repaint();
        }
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color color;

        RoundedPanel(int radius, Color color) {
            this.radius = radius;
            this.color = color;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fill(new RoundRectangle2D.Double(
                    0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }
}

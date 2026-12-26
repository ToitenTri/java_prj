package ui;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Bảng màu, typography và các component dùng chung cho toàn bộ giao diện KTX UTT.
 */
public final class Theme {
    // Bảng màu chính theo thiết kế
    public static final Color CORAL_PINK      = Color.decode("#FEB4A7");
    public static final Color SOFT_ROSE       = Color.decode("#FED5CD");
    public static final Color BLUSH_BG        = Color.decode("#F8EDEB");
    public static final Color WARM_PEACH      = Color.decode("#FADBC6");
    public static final Color APRICOT         = Color.decode("#FFC69E");

    // Màu bổ trợ đảm bảo độ tương phản và hòa sắc đồng nhất
    public static final Color CARD_WHITE      = new Color(255, 250, 249); // #FFFAF9
    public static final Color ROW_ALT         = new Color(252, 245, 243);
    public static final Color LINE_COLOR      = new Color(242, 226, 221);
    public static final Color TEXT_PRIMARY    = new Color(74, 52, 54);    // #4A3436
    public static final Color TEXT_MUTED      = new Color(138, 110, 112); // #8A6E70
    public static final Color ACCENT_DARK     = new Color(196, 102, 84);
    public static final Color ERROR_RED       = new Color(198, 56, 67);
    public static final Color SUCCESS_GREEN   = new Color(46, 139, 87);

    // Màu badge trạng thái
    public static final Color PILL_GREEN_BG   = new Color(216, 243, 220);
    public static final Color PILL_GREEN_FG   = new Color(27, 94, 32);
    public static final Color PILL_YELLOW_BG  = new Color(255, 243, 205);
    public static final Color PILL_YELLOW_FG  = new Color(133, 100, 4);
    public static final Color PILL_RED_BG     = new Color(255, 224, 224);
    public static final Color PILL_RED_FG     = new Color(166, 27, 41);
    public static final Color PILL_GRAY_BG    = new Color(237, 230, 229);
    public static final Color PILL_GRAY_FG    = new Color(110, 96, 98);
    public static final Color PILL_BLUE_BG    = new Color(224, 239, 255);
    public static final Color PILL_BLUE_FG    = new Color(30, 88, 150);

    // Hệ thống font thống nhất (SansSerif hỗ trợ đầy đủ dấu tiếng Việt)
    public static final Font FONT_TITLE         = new Font("SansSerif", Font.BOLD, 26);
    public static final Font FONT_PAGE_TITLE    = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_SECTION_TITLE = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONT_STAT_VALUE    = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE      = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_LABEL         = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_INPUT         = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BUTTON        = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_BUTTON_SM     = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONT_MENU          = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_TABLE         = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_TABLE_HEADER  = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONT_BADGE         = new Font("SansSerif", Font.BOLD, 11);
    public static final Font FONT_SMALL         = new Font("SansSerif", Font.PLAIN, 12);

    private static BufferedImage cachedLogo;
    private static boolean logoLoaded = false;

    private Theme() {}

    /**
     * Format tiền tệ VNĐ dạng "320.000 đ".
     */
    public static String formatVnd(BigDecimal amount) {
        if (amount == null) {
            return "0 đ";
        }
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.forLanguageTag("vi-VN"));
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("#,##0", symbols);
        return df.format(amount) + " đ";
    }

    public static String formatVnd(long amount) {
        return formatVnd(BigDecimal.valueOf(amount));
    }

    /**
     * Panel bo góc có viền mảnh và bóng đổ nhẹ.
     */
    public static class RoundedCardPanel extends JPanel {
        private final int radius;
        private final Color bgColor;
        private final Color borderColor;

        public RoundedCardPanel(int radius, Color bgColor, Color borderColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Bóng đổ nhẹ
            g2.setColor(new Color(254, 180, 167, 45));
            g2.fill(new RoundRectangle2D.Double(3, 5, w - 6, h - 6, radius, radius));

            // Nền card
            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 3, h - 5, radius, radius));

            // Viền
            if (borderColor != null) {
                g2.setStroke(new BasicStroke(1.2f));
                g2.setColor(borderColor);
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 4, h - 6, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Nút bấm chính có hiệu ứng gradient từ #FEB4A7 sang #FFC69E.
     */
    public static class GradientButton extends JButton {
        private boolean hovered = false;
        private boolean pressed = false;
        private final int radius;

        public GradientButton(String text) {
            this(text, 14, 44, FONT_BUTTON);
        }

        public GradientButton(String text, int radius, int height, Font font) {
            super(text);
            this.radius = radius;
            setFont(font);
            setForeground(TEXT_PRIMARY);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(getPreferredSize().width + 16, height));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        hovered = true;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    pressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    if (isEnabled()) {
                        pressed = true;
                        repaint();
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (!isEnabled()) {
                g2.setColor(PILL_GRAY_BG);
                g2.fill(new RoundRectangle2D.Double(0, 0, w, h - 2, radius, radius));
            } else {
                Color c1 = pressed ? CORAL_PINK.darker() : (hovered ? new Color(252, 166, 152) : CORAL_PINK);
                Color c2 = pressed ? APRICOT.darker() : (hovered ? new Color(255, 186, 140) : APRICOT);

                if (!pressed) {
                    g2.setColor(new Color(254, 180, 167, 85));
                    g2.fill(new RoundRectangle2D.Double(2, 3, w - 4, h - 3, radius, radius));
                }

                GradientPaint gp = new GradientPaint(0, 0, c1, w, h, c2);
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Double(0, pressed ? 2 : 0, w, h - 3, radius, radius));
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Nút bấm phụ bo góc dạng pill (Xem / Sửa / Xóa / Duyệt / Phân trang).
     */
    public static JButton createSoftButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;
            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { if (isEnabled()) { hovered = true; repaint(); } }
                    @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = !isEnabled() ? PILL_GRAY_BG : (hovered ? bg.darker() : bg);
                g2.setColor(fill);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BUTTON_SM);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /**
     * Nút disabled dạng pill giữ nguyên độ dễ đọc của chữ.
     */
    public static JButton createDisabledPillButton(String text, String tooltip) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PILL_GRAY_BG);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setEnabled(false);
        btn.setFont(FONT_BUTTON_SM);
        btn.setForeground(new Color(154, 138, 140));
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
        if (tooltip != null) {
            btn.setToolTipText(tooltip);
        }
        return btn;
    }

    /**
     * Khung nhập liệu bo góc hỗ trợ focus highlight & placeholder.
     */
    public static class RoundedTextField extends JTextField {
        private final int radius = 12;
        private String placeholder;
        private boolean focused = false;

        public RoundedTextField(String placeholder) {
            this.placeholder = placeholder;
            setFont(FONT_INPUT);
            setForeground(TEXT_PRIMARY);
            setCaretColor(TEXT_PRIMARY);
            setOpaque(false);
            setBorder(new EmptyBorder(8, 12, 8, 12));

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    focused = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    focused = false;
                    repaint();
                }
            });
        }

        public void setPlaceholder(String placeholder) {
            this.placeholder = placeholder;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(focused ? new Color(255, 252, 251) : new Color(251, 242, 240));
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));

            g2.setStroke(new BasicStroke(focused ? 1.8f : 1.1f));
            g2.setColor(focused ? CORAL_PINK : WARM_PEACH);
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, radius, radius));

            g2.dispose();
            super.paintComponent(g);

            if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty()) {
                Graphics2D gHint = (Graphics2D) g.create();
                gHint.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gHint.setFont(FONT_INPUT);
                gHint.setColor(new Color(170, 148, 150));
                Insets ins = getInsets();
                FontMetrics fm = gHint.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                gHint.drawString(placeholder, ins.left, y);
                gHint.dispose();
            }
        }
    }

    /**
     * Khung nhập mật khẩu bo góc hỗ trợ focus highlight & placeholder.
     */
    public static class RoundedPasswordField extends JPasswordField {
        private final int radius = 12;
        private final String placeholder;
        private boolean focused = false;

        public RoundedPasswordField(String placeholder) {
            this.placeholder = placeholder;
            setFont(FONT_INPUT);
            setForeground(TEXT_PRIMARY);
            setCaretColor(TEXT_PRIMARY);
            setOpaque(false);
            setBorder(new EmptyBorder(8, 12, 8, 42));

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    focused = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    focused = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(focused ? new Color(255, 252, 251) : new Color(251, 242, 240));
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));

            g2.setStroke(new BasicStroke(focused ? 1.8f : 1.1f));
            g2.setColor(focused ? CORAL_PINK : WARM_PEACH);
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, radius, radius));

            g2.dispose();
            super.paintComponent(g);

            if (getPassword().length == 0 && placeholder != null && !placeholder.isEmpty()) {
                Graphics2D gHint = (Graphics2D) g.create();
                gHint.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gHint.setFont(FONT_INPUT);
                gHint.setColor(new Color(170, 148, 150));
                Insets ins = getInsets();
                FontMetrics fm = gHint.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                gHint.drawString(placeholder, ins.left, y);
                gHint.dispose();
            }
        }
    }

    /**
     * ComboBox đồng bộ màu sắc viền đào nhẹ.
     */
    public static JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setFont(FONT_SMALL);
        box.setForeground(TEXT_PRIMARY);
        box.setBackground(CARD_WHITE);
        box.setFocusable(false);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(WARM_PEACH, 1, true),
                new EmptyBorder(2, 6, 2, 4)
        ));
        return box;
    }

    /**
     * Badge trạng thái dạng pill có thể tái sử dụng cho header/legend.
     */
    public static JLabel createBadge(String text, Color bg, Color fg) {
        JLabel badge = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);
        badge.setBackground(bg);
        badge.setForeground(fg);
        badge.setFont(FONT_BADGE);
        badge.setBorder(new EmptyBorder(4, 10, 4, 10));
        return badge;
    }

    /**
     * Chọn cặp màu [background, foreground] cho mọi trạng thái KTX.
     */
    public static Color[] getStatusColors(String status) {
        if (status == null) {
            return new Color[]{PILL_GRAY_BG, PILL_GRAY_FG};
        }
        return switch (status) {
            case "Đã duyệt", "Đã thanh toán", "Còn chỗ", "Đang ở" ->
                    new Color[]{PILL_GREEN_BG, PILL_GREEN_FG};
            case "Chờ duyệt" ->
                    new Color[]{PILL_YELLOW_BG, PILL_YELLOW_FG};
            case "Chưa thanh toán", "Hết chỗ", "Từ chối" ->
                    new Color[]{PILL_RED_BG, PILL_RED_FG};
            case "Hết hạn", "Đã hết hạn", "Chưa đăng ký" ->
                    new Color[]{PILL_GRAY_BG, PILL_GRAY_FG};
            default ->
                    new Color[]{BLUSH_BG, TEXT_PRIMARY};
        };
    }

    /**
     * Thẻ KPI thống kê cập nhật được giá trị động.
     */
    public static class StatCard extends RoundedCardPanel {
        private final JLabel valueLabel;
        private final JLabel subLabel;

        public StatCard(String title, String value, String subtitle, Color accent) {
            super(16, CARD_WHITE, WARM_PEACH);
            setLayout(new BorderLayout(0, 4));
            setBorder(new EmptyBorder(13, 16, 13, 16));

            JPanel topRow = new JPanel(new BorderLayout());
            topRow.setOpaque(false);

            JLabel titleLbl = new JLabel(title);
            titleLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
            titleLbl.setForeground(TEXT_MUTED);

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

            topRow.add(titleLbl, BorderLayout.WEST);
            topRow.add(dot, BorderLayout.EAST);

            valueLabel = new JLabel(value);
            valueLabel.setFont(FONT_STAT_VALUE);
            valueLabel.setForeground(TEXT_PRIMARY);

            subLabel = new JLabel(subtitle == null ? "" : subtitle);
            subLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
            subLabel.setForeground(TEXT_MUTED);

            add(topRow, BorderLayout.NORTH);
            add(valueLabel, BorderLayout.CENTER);
            if (subtitle != null) {
                add(subLabel, BorderLayout.SOUTH);
            }
        }

        public void setValue(String value) {
            valueLabel.setText(value);
        }

        public void setSubtitle(String subtitle) {
            subLabel.setText(subtitle == null ? "" : subtitle);
        }
    }

    /**
     * Bảng JTable dùng chung với style đồng bộ và status badge ở cột statusCol.
     */
    public static JTable createStyledTable(DefaultTableModel model, int statusCol) {
        JTable table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(FONT_TABLE);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BLUSH_BG);
        table.setSelectionBackground(SOFT_ROSE);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(SOFT_ROSE);
        header.setForeground(TEXT_PRIMARY);
        header.setFont(FONT_TABLE_HEADER);
        header.setPreferredSize(new Dimension(0, 40));
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, WARM_PEACH));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? CARD_WHITE : ROW_ALT);
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        });

        if (statusCol >= 0 && statusCol < model.getColumnCount()) {
            table.getColumnModel().getColumn(statusCol).setCellRenderer(createStatusCellRenderer());
        }
        return table;
    }

    public static DefaultTableCellRenderer createStatusCellRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int col) {
                String text = value == null ? "" : value.toString();
                Color rowBg = isSelected ? SOFT_ROSE : (row % 2 == 0 ? CARD_WHITE : ROW_ALT);
                Color[] colors = getStatusColors(text);

                JPanel cell = new JPanel(new GridBagLayout());
                cell.setBackground(rowBg);
                cell.add(createBadge(text, colors[0], colors[1]));
                return cell;
            }
        };
    }

    public static JScrollPane createTableScrollPane(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(LINE_COLOR, 1, true));
        sp.getViewport().setBackground(CARD_WHITE);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    /**
     * Gắn lắng nghe tìm kiếm trực tiếp (live search) cho JTextField.
     */
    public static void attachLiveSearch(JTextField field, Runnable onChange) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { onChange.run(); }
            @Override public void removeUpdate(DocumentEvent e) { onChange.run(); }
            @Override public void changedUpdate(DocumentEvent e) { onChange.run(); }
        });
    }

    /**
     * Vẽ một lớp sóng lan nước mượt mà bằng đường cong Bezier.
     */
    public static void drawWaterWave(Graphics2D g2, int w, int h, double baseY, double amp,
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

    /**
     * Nạp logo UTT từ classpath (/assets/utt_logo.png), tự cắt viền trắng và tách nền trong suốt.
     * Có cache để mọi màn hình dùng chung mà không giải mã lại ảnh.
     */
    public static synchronized BufferedImage loadTrimmedUttLogo() {
        if (logoLoaded) {
            return cachedLogo;
        }
        logoLoaded = true;
        try {
            BufferedImage src = null;
            try (InputStream is = Theme.class.getResourceAsStream("/assets/utt_logo.png")) {
                if (is != null) {
                    src = ImageIO.read(is);
                }
            }
            if (src == null) {
                File fallback = new File("src/assets/utt_logo.png");
                if (fallback.exists()) {
                    src = ImageIO.read(fallback);
                }
            }
            if (src == null) {
                File fallback2 = new File("utt logo.png");
                if (fallback2.exists()) {
                    src = ImageIO.read(fallback2);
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
                    if (!(alpha < 20 || (r > 235 && g > 235 && b > 235))) {
                        if (x < minX) minX = x;
                        if (y < minY) minY = y;
                        if (x > maxX) maxX = x;
                        if (y > maxY) maxY = y;
                    }
                }
            }

            BufferedImage cropped = (maxX < minX || maxY < minY)
                    ? src
                    : src.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);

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
                    int outAlpha = (srcAlpha < 20 || minRgb >= 242) ? 0
                            : (minRgb <= 170 ? srcAlpha : (int) Math.round(srcAlpha * (242.0 - minRgb) / 72.0));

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
            cachedLogo = transparent;
            return cachedLogo;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Component hiển thị logo UTT giữ đúng tỷ lệ (fallback chữ UTT nếu thiếu file ảnh).
     */
    public static JPanel createLogoPanel(int width, int height) {
        BufferedImage logo = loadTrimmedUttLogo();
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (logo != null) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                    double scale = Math.min((double) getWidth() / logo.getWidth(),
                            (double) getHeight() / logo.getHeight());
                    int dw = (int) Math.round(logo.getWidth() * scale);
                    int dh = (int) Math.round(logo.getHeight() * scale);
                    g2.drawImage(logo, (getWidth() - dw) / 2, (getHeight() - dh) / 2, dw, dh, null);
                    g2.dispose();
                }
            }
        };
        panel.setOpaque(false);
        panel.setMinimumSize(new Dimension(width, height));
        panel.setPreferredSize(new Dimension(width, height));
        panel.setMaximumSize(new Dimension(width, height));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (logo == null) {
            panel.setBorder(BorderFactory.createLineBorder(ACCENT_DARK, 1, true));
            JLabel fallback = new JLabel("UTT");
            fallback.setFont(new Font("SansSerif", Font.BOLD, 20));
            fallback.setForeground(ACCENT_DARK);
            panel.add(fallback);
        }
        return panel;
    }

    /**
     * Căn giữa text trong các cột được chỉ định.
     */
    public static void centerColumns(JTable table, int... cols) {
        DefaultTableCellRenderer center = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? CARD_WHITE : ROW_ALT);
                }
                setHorizontalAlignment(SwingConstants.CENTER);
                return c;
            }
        };
        for (int col : cols) {
            if (col >= 0 && col < table.getColumnCount()) {
                table.getColumnModel().getColumn(col).setCellRenderer(center);
            }
        }
    }
}

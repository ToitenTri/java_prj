package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Bảng màu và các component dùng chung cho giao diện KTX UTT.
 */
public final class Theme {
    // Bảng màu chính theo thiết kế
    public static final Color CORAL_PINK    = Color.decode("#FEB4A7");
    public static final Color SOFT_ROSE     = Color.decode("#FED5CD");
    public static final Color BLUSH_BG      = Color.decode("#F8EDEB");
    public static final Color WARM_PEACH    = Color.decode("#FADBC6");
    public static final Color APRICOT       = Color.decode("#FFC69E");

    // Màu bổ trợ để đảm bảo độ tương phản chữ và độ hòa sắc
    public static final Color CARD_WHITE    = new Color(255, 250, 249); // #FFFAF9 kem hồng dịu
    public static final Color TEXT_PRIMARY  = new Color(74, 52, 54);    // #4A3436 nâu hồng ấm
    public static final Color TEXT_MUTED    = new Color(138, 110, 112); // #8A6E70
    public static final Color ERROR_RED     = new Color(198, 56, 67);
    public static final Color SUCCESS_GREEN = new Color(46, 139, 87);

    public static final Font FONT_TITLE     = new Font("SansSerif", Font.BOLD, 26);
    public static final Font FONT_SUBTITLE  = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_LABEL     = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_INPUT     = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONT_BUTTON    = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONT_SMALL     = new Font("SansSerif", Font.PLAIN, 12);

    private Theme() {}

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
            g2.fill(new RoundRectangle2D.Double(4, 6, w - 8, h - 8, radius, radius));

            // Nền card
            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 4, h - 6, radius, radius));

            // Viền
            if (borderColor != null) {
                g2.setStroke(new BasicStroke(1.2f));
                g2.setColor(borderColor);
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 5, h - 7, radius, radius));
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
        private final int radius = 14;

        public GradientButton(String text) {
            super(text);
            setFont(FONT_BUTTON);
            setForeground(TEXT_PRIMARY);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(0, 46));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    pressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    pressed = true;
                    repaint();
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

            Color c1 = pressed ? CORAL_PINK.darker() : (hovered ? new Color(252, 166, 152) : CORAL_PINK);
            Color c2 = pressed ? APRICOT.darker() : (hovered ? new Color(255, 186, 140) : APRICOT);

            // Bóng đổ nút
            if (!pressed) {
                g2.setColor(new Color(254, 180, 167, 90));
                g2.fill(new RoundRectangle2D.Double(2, 4, w - 4, h - 4, radius, radius));
            }

            GradientPaint gp = new GradientPaint(0, 0, c1, w, h, c2);
            g2.setPaint(gp);
            g2.fill(new RoundRectangle2D.Double(0, pressed ? 2 : 0, w, h - 4, radius, radius));

            g2.dispose();
            super.paintComponent(g);
        }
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
            setBorder(new EmptyBorder(10, 14, 10, 14));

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
        private String placeholder;
        private boolean focused = false;

        public RoundedPasswordField(String placeholder) {
            this.placeholder = placeholder;
            setFont(FONT_INPUT);
            setForeground(TEXT_PRIMARY);
            setCaretColor(TEXT_PRIMARY);
            setOpaque(false);
            setBorder(new EmptyBorder(10, 14, 10, 42));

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
}

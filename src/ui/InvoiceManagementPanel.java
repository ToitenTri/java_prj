package ui;

import Model.HOADON;
import Model.HOPDONG;
import Model.UserSession;
import ui.Theme.GradientButton;
import ui.Theme.RoundedCardPanel;
import ui.Theme.RoundedTextField;
import ui.Theme.StatCard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Giao diá»‡n Quáº£n lÃ½ hÃ³a Ä‘Æ¡n Äiá»‡n - NÆ°á»›c Ä‘á»“ng bá»™ Design System KTX UTT.
 * TÃ­nh tiá»n trá»±c tiáº¿p báº±ng HOADONDAO.tinhTien (Ä‘iá»‡n 3.000Ä‘/kWh, nÆ°á»›c 10.000Ä‘/mÂ³ chia theo sá»©c chá»©a).
 */
public class InvoiceManagementPanel extends JPanel {
    private final DormDataStore store = DormDataStore.getInstance();
    private final UserSession session;
    private final boolean canManage;

    private RoundedTextField searchField;
    private JComboBox<String> periodFilter;
    private JComboBox<String> statusFilter;
    private DefaultTableModel tableModel;
    private JTable invoiceTable;

    private StatCard totalCard;
    private StatCard paidCard;
    private StatCard unpaidCard;
    private StatCard revenueCard;

    public InvoiceManagementPanel(UserSession session) {
        this.session = session;
        String role = session == null ? "ADMIN" : session.getRole();
        this.canManage = "ADMIN".equalsIgnoreCase(role) || "THUNGAN".equalsIgnoreCase(role);

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BLUSH_BG);

        add(createFilterBar(), BorderLayout.NORTH);
        add(createBody(), BorderLayout.CENTER);

        store.addChangeListener(this::refreshData);
        refreshData();
    }

    private JPanel createFilterBar() {
        RoundedCardPanel bar = new RoundedCardPanel(16, Theme.CARD_WHITE, Theme.WARM_PEACH);
        bar.setLayout(new BorderLayout(10, 0));
        bar.setBorder(new EmptyBorder(10, 14, 12, 14));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);

        searchField = new RoundedTextField("TÃ¬m mÃ£ hÃ³a Ä‘Æ¡n, mÃ£ há»£p Ä‘á»“ng...");
        searchField.setPreferredSize(new Dimension(235, 36));

        periodFilter = Theme.createComboBox(new String[]{"Táº¥t cáº£ ká»³"});
        periodFilter.setPreferredSize(new Dimension(125, 36));

        statusFilter = Theme.createComboBox(new String[]{
                "Táº¥t cáº£ tráº¡ng thÃ¡i", "ÄÃ£ thanh toÃ¡n", "ChÆ°a thanh toÃ¡n"
        });
        statusFilter.setPreferredSize(new Dimension(150, 36));

        left.add(searchField);
        left.add(periodFilter);
        left.add(statusFilter);

        GradientButton addBtn = new GradientButton("+ Láº­p hÃ³a Ä‘Æ¡n", 12, 36, Theme.FONT_BUTTON_SM);
        addBtn.setPreferredSize(new Dimension(145, 36));
        addBtn.setEnabled(canManage);
        if (!canManage) {
            addBtn.setToolTipText("Chá»‰ vai trÃ² ADMIN hoáº·c THUNGAN má»›i Ä‘Æ°á»£c láº­p/thu tiá»n hÃ³a Ä‘Æ¡n.");
        }
        addBtn.addActionListener(e -> showCreateInvoiceDialog());

        bar.add(left, BorderLayout.WEST);
        bar.add(addBtn, BorderLayout.EAST);

        Theme.attachLiveSearch(searchField, this::reloadTableRows);
        periodFilter.addActionListener(e -> reloadTableRows());
        statusFilter.addActionListener(e -> reloadTableRows());

        return bar;
    }

    private JPanel createBody() {
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        stats.setPreferredSize(new Dimension(0, 92));

        totalCard = new StatCard("Tá»•ng hÃ³a Ä‘Æ¡n", "00", "Theo dá»¯ liá»‡u KTX", Theme.CORAL_PINK);
        paidCard = new StatCard("ÄÃ£ thanh toÃ¡n", "00", "HoÃ n táº¥t ná»™p tiá»n", Theme.SUCCESS_GREEN);
        unpaidCard = new StatCard("ChÆ°a thanh toÃ¡n", "00", "Cáº§n thu tiá»n máº·t", Theme.ERROR_RED);
        revenueCard = new StatCard("Tá»•ng Ä‘Ã£ thu", "0 Ä‘", "Tiá»n phÃ²ng + Ä‘iá»‡n + nÆ°á»›c", Theme.APRICOT);

        stats.add(totalCard);
        stats.add(paidCard);
        stats.add(unpaidCard);
        stats.add(revenueCard);

        body.add(stats, BorderLayout.NORTH);
        body.add(createTableCard(), BorderLayout.CENTER);
        return body;
    }

    private JPanel createTableCard() {
        RoundedCardPanel card = new RoundedCardPanel(16, Theme.CARD_WHITE, Theme.WARM_PEACH);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        String[] cols = {"MÃ£ HÄÆ¡n", "MÃ£ HÄ", "Ká»³", "Tiá»n phÃ²ng", "Äiá»‡n", "NÆ°á»›c", "Tá»•ng tiá»n", "Háº¡n ná»™p", "Tráº¡ng thÃ¡i"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        invoiceTable = Theme.createStyledTable(tableModel, 8);
        Theme.centerColumns(invoiceTable, 0, 1, 2, 3, 4, 5, 6, 7);

        int[] widths = {80, 68, 65, 92, 78, 78, 96, 90, 118};
        for (int i = 0; i < widths.length; i++) {
            invoiceTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        card.add(Theme.createTableScrollPane(invoiceTable), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        JLabel formulaNote = new JLabel("ÄÆ¡n giÃ¡: Äiá»‡n 3.000 Ä‘/kWh â€¢ NÆ°á»›c 10.000 Ä‘/mÂ³ (chia Ä‘á»u theo sá»©c chá»©a phÃ²ng)");
        formulaNote.setFont(new Font("SansSerif", Font.PLAIN, 11));
        formulaNote.setForeground(Theme.TEXT_MUTED);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        actions.setOpaque(false);
        JButton viewBtn = Theme.createSoftButton("Xem chi tiáº¿t", Theme.BLUSH_BG, Theme.TEXT_PRIMARY);
        JButton payBtn = Theme.createSoftButton("XÃ¡c nháº­n Ä‘Ã£ thu", Theme.PILL_GREEN_BG, Theme.PILL_GREEN_FG);
        payBtn.setEnabled(canManage);
        if (!canManage) {
            payBtn.setToolTipText("Chá»‰ vai trÃ² ADMIN hoáº·c THUNGAN má»›i Ä‘Æ°á»£c xÃ¡c nháº­n thanh toÃ¡n.");
        }

        viewBtn.addActionListener(e -> showSelectedInvoice());
        payBtn.addActionListener(e -> markSelectedPaid());

        actions.add(viewBtn);
        actions.add(payBtn);

        footer.add(formulaNote, BorderLayout.WEST);
        footer.add(actions, BorderLayout.EAST);
        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    private void refreshPeriodFilterItems(List<HOADON> all) {
        Object prev = periodFilter.getSelectedItem();
        Set<String> periods = new LinkedHashSet<>();
        for (HOADON h : all) {
            if (h.getKyHoaDon() != null) periods.add(h.getKyHoaDon());
        }
        periodFilter.removeAllItems();
        periodFilter.addItem("Táº¥t cáº£ ká»³");
        for (String p : periods) periodFilter.addItem(p);
        if (prev != null) periodFilter.setSelectedItem(prev);
    }

    public void refreshData() {
        List<HOADON> all = store.getAllInvoices();
        refreshPeriodFilterItems(all);

        int paid = 0, unpaid = 0;
        BigDecimal revenue = BigDecimal.ZERO;
        for (HOADON h : all) {
            if ("ÄÃ£ thanh toÃ¡n".equals(h.getTrangThaiThanhToan())) {
                paid++;
                revenue = revenue.add(h.getTongTien());
            } else {
                unpaid++;
            }
        }
        totalCard.setValue(String.format("%02d", all.size()));
        paidCard.setValue(String.format("%02d", paid));
        unpaidCard.setValue(String.format("%02d", unpaid));
        revenueCard.setValue(Theme.formatVnd(revenue));
        reloadTableRows();
    }

    private void reloadTableRows() {
        tableModel.setRowCount(0);
        String kw = searchField.getText().trim().toLowerCase();
        String period = (String) periodFilter.getSelectedItem();
        String status = (String) statusFilter.getSelectedItem();

        for (HOADON h : store.getAllInvoices()) {
            boolean matchKw = kw.isEmpty()
                    || h.getMaHoaDon().toLowerCase().contains(kw)
                    || h.getMaHD().toLowerCase().contains(kw);
            boolean matchPeriod = period == null || "Táº¥t cáº£ ká»³".equals(period) || period.equals(h.getKyHoaDon());
            boolean matchSt = status == null || "Táº¥t cáº£ tráº¡ng thÃ¡i".equals(status) || status.equals(h.getTrangThaiThanhToan());
            if (matchKw && matchPeriod && matchSt) {
                tableModel.addRow(new Object[]{
                        h.getMaHoaDon(),
                        h.getMaHD(),
                        h.getKyHoaDon(),
                        Theme.formatVnd(h.getTienPhong()),
                        Theme.formatVnd(h.getTienDien()),
                        Theme.formatVnd(h.getTienNuoc()),
                        Theme.formatVnd(h.getTongTien()),
                        h.getHanNop() == null ? "â€”" : h.getHanNop().toString(),
                        h.getTrangThaiThanhToan()
                });
            }
        }
    }

    private HOADON getSelectedInvoice() {
        int row = invoiceTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lÃ²ng chá»n má»™t hÃ³a Ä‘Æ¡n trong báº£ng.",
                    "ChÆ°a chá»n dÃ²ng", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String id = String.valueOf(tableModel.getValueAt(row, 0));
        for (HOADON h : store.getAllInvoices()) {
            if (id.equals(h.getMaHoaDon())) return h;
        }
        return null;
    }

    private void showSelectedInvoice() {
        HOADON h = getSelectedInvoice();
        if (h == null) return;
        String detail = "MÃ£ hÃ³a Ä‘Æ¡n: " + h.getMaHoaDon()
                + "\nMÃ£ há»£p Ä‘á»“ng: " + h.getMaHD()
                + "\nNhÃ¢n viÃªn láº­p: " + h.getMaNV()
                + "\nKá»³ hÃ³a Ä‘Æ¡n: " + h.getKyHoaDon()
                + "\nChá»‰ sá»‘ Ä‘iá»‡n: " + h.getChiSoDienCu().stripTrailingZeros().toPlainString()
                + " â†’ " + h.getChiSoDienMoi().stripTrailingZeros().toPlainString() + " kWh"
                + "\nChá»‰ sá»‘ nÆ°á»›c: " + h.getChiSoNuocCu().stripTrailingZeros().toPlainString()
                + " â†’ " + h.getChiSoNuocMoi().stripTrailingZeros().toPlainString() + " mÂ³"
                + "\nTiá»n phÃ²ng: " + Theme.formatVnd(h.getTienPhong())
                + "\nTiá»n Ä‘iá»‡n: " + Theme.formatVnd(h.getTienDien())
                + "\nTiá»n nÆ°á»›c: " + Theme.formatVnd(h.getTienNuoc())
                + "\nTá»•ng tiá»n: " + Theme.formatVnd(h.getTongTien())
                + "\nHáº¡n ná»™p: " + (h.getHanNop() == null ? "â€”" : h.getHanNop().toString())
                + "\nTráº¡ng thÃ¡i: " + h.getTrangThaiThanhToan()
                + "\nNgÃ y thanh toÃ¡n: " + (h.getNgayThanhToan() == null ? "ChÆ°a thanh toÃ¡n" : h.getNgayThanhToan().toString());
        JOptionPane.showMessageDialog(this, detail, "Chi tiáº¿t hÃ³a Ä‘Æ¡n", JOptionPane.INFORMATION_MESSAGE);
    }

    private void markSelectedPaid() {
        HOADON h = getSelectedInvoice();
        if (h == null) return;
        if ("ÄÃ£ thanh toÃ¡n".equals(h.getTrangThaiThanhToan())) {
            JOptionPane.showMessageDialog(this, "HÃ³a Ä‘Æ¡n " + h.getMaHoaDon() + " Ä‘Ã£ Ä‘Æ°á»£c thanh toÃ¡n trÆ°á»›c Ä‘Ã³.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "XÃ¡c nháº­n sinh viÃªn Ä‘Ã£ ná»™p " + Theme.formatVnd(h.getTongTien())
                        + " tiá»n máº·t cho hÃ³a Ä‘Æ¡n " + h.getMaHoaDon() + "?",
                "XÃ¡c nháº­n thanh toÃ¡n", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            store.payInvoice(h.getMaHoaDon());
            JOptionPane.showMessageDialog(this, "ÄÃ£ ghi nháº­n thanh toÃ¡n cho " + h.getMaHoaDon() + ".");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lá»—i", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showCreateInvoiceDialog() {
        List<HOPDONG> activeContracts = new ArrayList<>();
        JComboBox<String> contractBox = new JComboBox<>();
        for (HOPDONG hd : store.getAllContracts()) {
            if ("ÄÃ£ duyá»‡t".equals(hd.getTrangThai()) && hd.getMaPhong() != null) {
                activeContracts.add(hd);
                contractBox.addItem(hd.getMaHD() + " â€” " + hd.getMaSV() + " (PhÃ²ng " + hd.getMaPhong() + ")");
            }
        }
        if (activeContracts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hiá»‡n chÆ°a cÃ³ há»£p Ä‘á»“ng 'ÄÃ£ duyá»‡t' nÃ o Ä‘á»ƒ láº­p hÃ³a Ä‘Æ¡n.");
            return;
        }

        JTextField periodField = new JTextField("11/2026");
        JTextField eOldField = new JTextField("160");
        JTextField eNewField = new JTextField("200");
        JTextField wOldField = new JTextField("52");
        JTextField wNewField = new JTextField("64");
        JTextField dueField = new JTextField(LocalDate.of(2026, 11, 24).toString());

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.add(new JLabel("Há»£p Ä‘á»“ng Ä‘Ã£ duyá»‡t:")); form.add(contractBox);
        form.add(new JLabel("Ká»³ hÃ³a Ä‘Æ¡n (MM/yyyy):")); form.add(periodField);
        form.add(new JLabel("Chá»‰ sá»‘ Ä‘iá»‡n cÅ© (kWh):")); form.add(eOldField);
        form.add(new JLabel("Chá»‰ sá»‘ Ä‘iá»‡n má»›i (kWh):")); form.add(eNewField);
        form.add(new JLabel("Chá»‰ sá»‘ nÆ°á»›c cÅ© (mÂ³):")); form.add(wOldField);
        form.add(new JLabel("Chá»‰ sá»‘ nÆ°á»›c má»›i (mÂ³):")); form.add(wNewField);
        form.add(new JLabel("Háº¡n ná»™p (yyyy-MM-dd):")); form.add(dueField);

        int res = JOptionPane.showConfirmDialog(this, form,
                "Láº­p hÃ³a Ä‘Æ¡n má»›i", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String maHD = activeContracts.get(contractBox.getSelectedIndex()).getMaHD();
            String maNV = session == null ? "NV04" : session.getId();
            String newId = store.createInvoice(
                    maHD, maNV, periodField.getText().trim(),
                    new BigDecimal(eOldField.getText().trim()),
                    new BigDecimal(eNewField.getText().trim()),
                    new BigDecimal(wOldField.getText().trim()),
                    new BigDecimal(wNewField.getText().trim()),
                    LocalDate.parse(dueField.getText().trim())
            );
            JOptionPane.showMessageDialog(this, "ÄÃ£ láº­p hÃ³a Ä‘Æ¡n " + newId + " cho há»£p Ä‘á»“ng " + maHD + ".");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Chá»‰ sá»‘ Ä‘iá»‡n/nÆ°á»›c pháº£i lÃ  sá»‘ há»£p lá»‡.",
                    "Lá»—i nháº­p liá»‡u", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "KhÃ´ng thá»ƒ láº­p hÃ³a Ä‘Æ¡n", JOptionPane.WARNING_MESSAGE);
        }
    }
}


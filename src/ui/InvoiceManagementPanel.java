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
 * Giao diện Quản lý hóa đơn Điện - Nước đồng bộ Design System KTX UTT.
 * Tính tiền trực tiếp bằng HOADONDAO.tinhTien (điện 3.000đ/kWh, nước 10.000đ/m³ chia theo sức chứa).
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

        searchField = new RoundedTextField("Tìm mã hóa đơn, mã hợp đồng...");
        searchField.setPreferredSize(new Dimension(235, 36));

        periodFilter = Theme.createComboBox(new String[]{"Tất cả kỳ"});
        periodFilter.setPreferredSize(new Dimension(125, 36));

        statusFilter = Theme.createComboBox(new String[]{
                "Tất cả trạng thái", "Đã thanh toán", "Chưa thanh toán"
        });
        statusFilter.setPreferredSize(new Dimension(150, 36));

        left.add(searchField);
        left.add(periodFilter);
        left.add(statusFilter);

        GradientButton addBtn = new GradientButton("+ Lập hóa đơn", 12, 36, Theme.FONT_BUTTON_SM);
        addBtn.setPreferredSize(new Dimension(145, 36));
        addBtn.setEnabled(canManage);
        if (!canManage) {
            addBtn.setToolTipText("Chỉ vai trò ADMIN hoặc THUNGAN mới được lập/thu tiền hóa đơn.");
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

        totalCard = new StatCard("Tổng hóa đơn", "00", "Theo dữ liệu KTX", Theme.CORAL_PINK);
        paidCard = new StatCard("Đã thanh toán", "00", "Hoàn tất nộp tiền", Theme.SUCCESS_GREEN);
        unpaidCard = new StatCard("Chưa thanh toán", "00", "Cần thu tiền mặt", Theme.ERROR_RED);
        revenueCard = new StatCard("Tổng đã thu", "0 đ", "Tiền phòng + điện + nước", Theme.APRICOT);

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

        String[] cols = {"Mã HĐơn", "Mã HĐ", "Kỳ", "Tiền phòng", "Điện", "Nước", "Tổng tiền", "Hạn nộp", "Trạng thái"};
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

        JLabel formulaNote = new JLabel("Đơn giá: Điện 3.000 đ/kWh • Nước 10.000 đ/m³ (chia đều theo sức chứa phòng)");
        formulaNote.setFont(new Font("SansSerif", Font.PLAIN, 11));
        formulaNote.setForeground(Theme.TEXT_MUTED);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        actions.setOpaque(false);
        JButton viewBtn = Theme.createSoftButton("Xem chi tiết", Theme.BLUSH_BG, Theme.TEXT_PRIMARY);
        JButton payBtn = Theme.createSoftButton("Xác nhận đã thu", Theme.PILL_GREEN_BG, Theme.PILL_GREEN_FG);
        payBtn.setEnabled(canManage);
        if (!canManage) {
            payBtn.setToolTipText("Chỉ vai trò ADMIN hoặc THUNGAN mới được xác nhận thanh toán.");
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
        periodFilter.addItem("Tất cả kỳ");
        for (String p : periods) periodFilter.addItem(p);
        if (prev != null) periodFilter.setSelectedItem(prev);
    }

    public void refreshData() {
        List<HOADON> all = store.getAllInvoices();
        refreshPeriodFilterItems(all);

        int paid = 0, unpaid = 0;
        BigDecimal revenue = BigDecimal.ZERO;
        for (HOADON h : all) {
            if ("Đã thanh toán".equals(h.getTrangThaiThanhToan())) {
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
            boolean matchPeriod = period == null || "Tất cả kỳ".equals(period) || period.equals(h.getKyHoaDon());
            boolean matchSt = status == null || "Tất cả trạng thái".equals(status) || status.equals(h.getTrangThaiThanhToan());
            if (matchKw && matchPeriod && matchSt) {
                tableModel.addRow(new Object[]{
                        h.getMaHoaDon(),
                        h.getMaHD(),
                        h.getKyHoaDon(),
                        Theme.formatVnd(h.getTienPhong()),
                        Theme.formatVnd(h.getTienDien()),
                        Theme.formatVnd(h.getTienNuoc()),
                        Theme.formatVnd(h.getTongTien()),
                        h.getHanNop() == null ? "—" : h.getHanNop().toString(),
                        h.getTrangThaiThanhToan()
                });
            }
        }
    }

    private HOADON getSelectedInvoice() {
        int row = invoiceTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hóa đơn trong bảng.",
                    "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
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
        String detail = "Mã hóa đơn: " + h.getMaHoaDon()
                + "\nMã hợp đồng: " + h.getMaHD()
                + "\nNhân viên lập: " + h.getMaNV()
                + "\nKỳ hóa đơn: " + h.getKyHoaDon()
                + "\nChỉ số điện: " + h.getChiSoDienCu().stripTrailingZeros().toPlainString()
                + " â†’ " + h.getChiSoDienMoi().stripTrailingZeros().toPlainString() + " kWh"
                + "\nChỉ số nước: " + h.getChiSoNuocCu().stripTrailingZeros().toPlainString()
                + " → " + h.getChiSoNuocMoi().stripTrailingZeros().toPlainString() + " m³"
                + "\nTiền phòng: " + Theme.formatVnd(h.getTienPhong())
                + "\nTiền điện: " + Theme.formatVnd(h.getTienDien())
                + "\nTiền nước: " + Theme.formatVnd(h.getTienNuoc())
                + "\nTổng tiền: " + Theme.formatVnd(h.getTongTien())
                + "\nHạn nộp: " + (h.getHanNop() == null ? "—" : h.getHanNop().toString())
                + "\nTrạng thái: " + h.getTrangThaiThanhToan()
                + "\nNgày thanh toán: " + (h.getNgayThanhToan() == null ? "Chưa thanh toán" : h.getNgayThanhToan().toString());
        JOptionPane.showMessageDialog(this, detail, "Chi tiết hóa đơn", JOptionPane.INFORMATION_MESSAGE);
    }

    private void markSelectedPaid() {
        HOADON h = getSelectedInvoice();
        if (h == null) return;
        if ("Đã thanh toán".equals(h.getTrangThaiThanhToan())) {
            JOptionPane.showMessageDialog(this, "Hóa đơn " + h.getMaHoaDon() + " đã được thanh toán trước đó.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Xác nhận sinh viên đã nộp " + Theme.formatVnd(h.getTongTien())
                        + " tiền mặt cho hóa đơn " + h.getMaHoaDon() + "?",
                "Xác nhận thanh toán", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            store.payInvoice(h.getMaHoaDon());
            JOptionPane.showMessageDialog(this, "Đã ghi nhận thanh toán cho " + h.getMaHoaDon() + ".");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showCreateInvoiceDialog() {
        List<HOPDONG> activeContracts = new ArrayList<>();
        JComboBox<String> contractBox = new JComboBox<>();
        for (HOPDONG hd : store.getAllContracts()) {
            if ("Đã duyệt".equals(hd.getTrangThai()) && hd.getMaPhong() != null) {
                activeContracts.add(hd);
                contractBox.addItem(hd.getMaHD() + " — " + hd.getMaSV() + " (Phòng " + hd.getMaPhong() + ")");
            }
        }
        if (activeContracts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hiện chưa có hợp đồng 'Đã duyệt' nào để lập hóa đơn.");
            return;
        }

        JTextField periodField = new JTextField("11/2026");
        JTextField eOldField = new JTextField("160");
        JTextField eNewField = new JTextField("200");
        JTextField wOldField = new JTextField("52");
        JTextField wNewField = new JTextField("64");
        JTextField dueField = new JTextField(LocalDate.of(2026, 11, 24).toString());

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.add(new JLabel("Hợp đồng đã duyệt:")); form.add(contractBox);
        form.add(new JLabel("Kỳ hóa đơn (MM/yyyy):")); form.add(periodField);
        form.add(new JLabel("Chỉ số điện cũ (kWh):")); form.add(eOldField);
        form.add(new JLabel("Chỉ số điện mới (kWh):")); form.add(eNewField);
        form.add(new JLabel("Chỉ số nước cũ (m³):")); form.add(wOldField);
        form.add(new JLabel("Chỉ số nước mới (m³):")); form.add(wNewField);
        form.add(new JLabel("Hạn nộp (yyyy-MM-dd):")); form.add(dueField);

        int res = JOptionPane.showConfirmDialog(this, form,
                "Lập hóa đơn mới", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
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
            JOptionPane.showMessageDialog(this, "Đã lập hóa đơn " + newId + " cho hợp đồng " + maHD + ".");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Chỉ số điện/nước phải là số hợp lệ.",
                    "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Không thể lập hóa đơn", JOptionPane.WARNING_MESSAGE);
        }
    }
}


package ui;

import Dao.HOADONDAO;
import Dao.HOPDONGDAO;
import Dao.PHONGDAO;
import Model.UserSession;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

/** Trang xử lý hợp đồng nội trú hoặc hóa đơn của nhân viên. */
final class StaffWorkflowPanel extends JPanel {
    // Lấy mã nhân viên của phiên hiện tại để ghi nhận người duyệt đơn hoặc lập hóa đơn.
    private final UserSession session;
    // Chọn nghiệp vụ hóa đơn. Giá trị false dùng cho hợp đồng.
    private final boolean billing;
    private final DefaultTableModel model;
    private final JTable table;
    private final HOPDONGDAO contracts = new HOPDONGDAO();
    private final HOADONDAO bills = new HOADONDAO();

    StaffWorkflowPanel(UserSession session, boolean billing) {
        super(new BorderLayout());
        this.session = session;
        this.billing = billing;
        String[] columns = billing
                ? new String[]{"Hóa đơn", "Hợp đồng", "Kỳ", "Tổng tiền", "Trạng thái"}
                : new String[]{"Hợp đồng", "Sinh viên", "Phòng", "Học kỳ", "Năm học", "Trạng thái"};
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel actions = new JPanel();
        button(actions, "Tải lại", this::refresh);
        if (billing) {
            button(actions, "Lập hóa đơn", this::issueBill);
            button(actions, "Xác nhận đã thu tiền", this::pay);
        } else {
            button(actions, "Duyệt và xếp phòng", this::approve);
            button(actions, "Từ chối đơn", () -> {
                String id = selectedId("Chờ duyệt");
                if (confirm("Từ chối đơn " + id + "?", "Xét đơn")) {
                    if (!contracts.tuChoi(id, session.getId())) throw new IllegalStateException("Đơn đã thay đổi.");
                    refresh();
                }
            });
            button(actions, "Kết thúc hợp đồng", () -> {
                String id = selectedId("Đã duyệt");
                if (confirm("Xác nhận sinh viên đã trả phòng cho hợp đồng " + id + "?", "Trả phòng")) {
                    if (!contracts.ketThuc(id)) throw new IllegalStateException("Hợp đồng đã thay đổi.");
                    refresh();
                }
            });
        }
        add(actions, BorderLayout.NORTH);
    }

    private interface Operation { void run() throws SQLException; }

    private void button(JPanel bar, String label, Operation op) {
        JButton button = new JButton(label);
        button.addActionListener(e -> {
            try {
                op.run();
            } catch (SQLException | IllegalStateException | IllegalArgumentException | java.time.DateTimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), label, JOptionPane.ERROR_MESSAGE);
            }
        });
        bar.add(button);
    }

    void refresh() {
        model.setRowCount(0);
        try {
            if (billing) {
                for (var b : bills.getAll())
                    model.addRow(new Object[]{b.getMaHoaDon(), b.getMaHD(), b.getKyHoaDon(), b.getTongTien(), b.getTrangThaiThanhToan()});
            } else {
                for (var h : contracts.getAll())
                    model.addRow(new Object[]{h.getMaHD(), h.getMaSV(), h.getMaPhong(), h.getHocKy(), h.getNamHoc(), h.getTrangThai()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Tải dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Lấy mã bản ghi đang chọn và kiểm tra trạng thái phù hợp với thao tác sắp thực hiện. */
    private String selectedId(String status) {
        int row = table.getSelectedRow();
        if (row < 0 || !status.equals(model.getValueAt(row, model.getColumnCount() - 1)))
            throw new IllegalStateException("Hãy chọn một dòng có trạng thái " + status);
        return model.getValueAt(row, 0).toString();
    }

    /** Nhận phòng, thời hạn và tiền cọc rồi chuyển yêu cầu duyệt và xếp phòng cho lớp truy cập dữ liệu. */
    private void approve() throws SQLException {
        String id = selectedId("Chờ duyệt");
        JComboBox<String> room = new JComboBox<>();
        for (var p : new PHONGDAO().getConCho()) room.addItem(p.getMaPhong());
        if (room.getItemCount() == 0) throw new IllegalStateException("Không có phòng còn chỗ.");
        JTextField start = new JTextField(LocalDate.now().toString());
        JTextField end = new JTextField(LocalDate.now().plusMonths(5).toString());
        JTextField deposit = new JTextField("0");
        Object[] fields = {"Phòng", room, "Ngày bắt đầu (yyyy-MM-dd)", start, "Ngày kết thúc", end, "Tiền cọc", deposit};
        if (!confirm(fields, "Duyệt " + id)) return;
        LocalDate from = LocalDate.parse(start.getText().trim());
        LocalDate to = LocalDate.parse(end.getText().trim());
        if (!to.isAfter(from)) throw new IllegalArgumentException("Ngày kết thúc phải sau ngày bắt đầu.");
        contracts.duyet(id, (String)room.getSelectedItem(), session.getId(), from, to, amount(deposit));
        refresh();
    }

    /** Thu thập kỳ, chỉ số điện nước và hạn nộp để lập hóa đơn cho hợp đồng đã duyệt. */
    private void issueBill() throws SQLException {
        JComboBox<String> contract = new JComboBox<>();
        for (var h : contracts.getDaDuyet()) contract.addItem(h.getMaHD());
        if (contract.getItemCount() == 0) throw new IllegalStateException("Chưa có hợp đồng đã duyệt.");
        JTextField period = new JTextField(java.time.YearMonth.now().toString());
        JTextField oldPower = new JTextField(), newPower = new JTextField();
        JTextField oldWater = new JTextField(), newWater = new JTextField();
        JTextField due = new JTextField(LocalDate.now().plusDays(10).toString());
        Object[] fields = {"Hợp đồng", contract, "Kỳ (yyyy-MM)", period, "Điện cũ", oldPower, "Điện mới", newPower,
                "Nước cũ", oldWater, "Nước mới", newWater, "Hạn nộp (yyyy-MM-dd)", due};
        if (!confirm(fields, "Lập hóa đơn")) return;
        bills.lapHoaDon((String)contract.getSelectedItem(), session.getId(), java.time.YearMonth.parse(period.getText().trim()).toString(),
                amount(oldPower), amount(newPower), amount(oldWater), amount(newWater), LocalDate.parse(due.getText().trim()));
        refresh();
    }

    private BigDecimal amount(JTextField field) {
        BigDecimal value = new BigDecimal(field.getText().trim());
        if (value.signum() < 0) throw new IllegalArgumentException("Giá trị phải lớn hơn hoặc bằng 0.");
        return value;
    }

    private boolean confirm(Object fields, String title) {
        return JOptionPane.showConfirmDialog(this, fields, title, JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION;
    }

    /** Xác nhận nhân viên đã nhận tiền trước khi đổi trạng thái hóa đơn. */
    private void pay() throws SQLException {
        String id = selectedId("Chưa thanh toán");
        if (!confirm("Đã nhận đủ tiền cho hóa đơn " + id + "?", "Thanh toán")) return;
        if (!bills.thanhToan(id)) throw new IllegalStateException("Trạng thái hóa đơn đã thay đổi.");
        refresh();
    }
}

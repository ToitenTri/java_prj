package ui;

import Model.HOPDONG;
import Model.PHONG;
import Model.SINHVIEN;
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
import java.util.List;

/**
 * Giao diện Quản lý hợp đồng đồng bộ Design System KTX UTT.
 * Hỗ trợ đủ 4 trạng thái chuẩn SQL: Chờ duyệt / Đã duyệt / Hết hạn / Từ chối,
 * cùng quy trình Duyệt & Xếp phòng kiểm tra giới tính khu + sức chứa.
 */
public class ContractManagementPanel extends JPanel {
    private final DormDataStore store = DormDataStore.getInstance();
    private final UserSession session;
    private final boolean canManage;

    private RoundedTextField searchField;
    private JComboBox<String> semesterFilter;
    private JComboBox<String> statusFilter;
    private DefaultTableModel tableModel;
    private JTable contractTable;
    private JLabel pageLabel;
    private int currentPage = 1;
    private static final int PAGE_SIZE = 6;

    private StatCard totalCard;
    private StatCard approvedCard;
    private StatCard pendingCard;
    private StatCard rejectedCard;

    public ContractManagementPanel(UserSession session) {
        this.session = session;
        String role = session == null ? "ADMIN" : session.getRole();
        this.canManage = "ADMIN".equalsIgnoreCase(role) || "HOSO".equalsIgnoreCase(role);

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

        searchField = new RoundedTextField("Tìm mã HĐ, mã SV, mã phòng...");
        searchField.setPreferredSize(new Dimension(225, 36));

        semesterFilter = Theme.createComboBox(new String[]{"Tất cả học kỳ", "HK1", "HK2", "HK hè"});
        semesterFilter.setPreferredSize(new Dimension(130, 36));

        statusFilter = Theme.createComboBox(new String[]{
                "Tất cả trạng thái", "Đã duyệt", "Chờ duyệt", "Hết hạn", "Từ chối"
        });
        statusFilter.setPreferredSize(new Dimension(145, 36));

        left.add(searchField);
        left.add(semesterFilter);
        left.add(statusFilter);

        GradientButton addBtn = new GradientButton("+ Tạo đơn đăng ký", 12, 36, Theme.FONT_BUTTON_SM);
        addBtn.setPreferredSize(new Dimension(160, 36));
        addBtn.setEnabled(canManage);
        if (!canManage) {
            addBtn.setToolTipText("Chỉ vai trò ADMIN hoặc HOSO mới được tạo/duyệt hợp đồng.");
        }
        addBtn.addActionListener(e -> showRegisterDialog());

        bar.add(left, BorderLayout.WEST);
        bar.add(addBtn, BorderLayout.EAST);

        Runnable onFilter = () -> {
            currentPage = 1;
            reloadTableRows();
        };
        Theme.attachLiveSearch(searchField, onFilter);
        semesterFilter.addActionListener(e -> onFilter.run());
        statusFilter.addActionListener(e -> onFilter.run());

        return bar;
    }

    private JPanel createBody() {
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        stats.setPreferredSize(new Dimension(0, 92));

        totalCard = new StatCard("Tổng hợp đồng", "00", "Toàn bộ hồ sơ", Theme.CORAL_PINK);
        approvedCard = new StatCard("Đã duyệt", "00", "Đang hiệu lực ở KTX", Theme.SUCCESS_GREEN);
        pendingCard = new StatCard("Chờ duyệt", "00", "Cần xếp phòng", Theme.APRICOT);
        rejectedCard = new StatCard("Từ chối / Hết hạn", "00", "Đã đóng hồ sơ", Theme.ERROR_RED);

        stats.add(totalCard);
        stats.add(approvedCard);
        stats.add(pendingCard);
        stats.add(rejectedCard);

        body.add(stats, BorderLayout.NORTH);
        body.add(createTableCard(), BorderLayout.CENTER);
        return body;
    }

    private JPanel createTableCard() {
        RoundedCardPanel card = new RoundedCardPanel(16, Theme.CARD_WHITE, Theme.WARM_PEACH);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        String[] cols = {"Mã HĐ", "Mã SV", "Phòng", "Học kỳ", "Năm học", "Bắt đầu", "Kết thúc", "Miễn giảm", "Trạng thái"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        contractTable = Theme.createStyledTable(tableModel, 8);
        Theme.centerColumns(contractTable, 0, 1, 2, 3, 4, 5, 6, 7);

        int[] widths = {72, 102, 72, 58, 86, 90, 90, 74, 102};
        for (int i = 0; i < widths.length; i++) {
            contractTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        card.add(Theme.createTableScrollPane(contractTable), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        JPanel pagination = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        pagination.setOpaque(false);
        JButton prevBtn = Theme.createSoftButton("<", Theme.BLUSH_BG, Theme.TEXT_PRIMARY);
        pageLabel = new JLabel("1 / 1");
        pageLabel.setFont(Theme.FONT_BUTTON_SM);
        pageLabel.setForeground(Theme.TEXT_PRIMARY);
        pageLabel.setBorder(new EmptyBorder(0, 6, 0, 6));
        JButton nextBtn = Theme.createSoftButton(">", Theme.BLUSH_BG, Theme.TEXT_PRIMARY);

        prevBtn.addActionListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                reloadTableRows();
            }
        });
        nextBtn.addActionListener(e -> {
            int pages = Math.max(1, (int) Math.ceil(getFilteredContracts().size() / (double) PAGE_SIZE));
            if (currentPage < pages) {
                currentPage++;
                reloadTableRows();
            }
        });
        pagination.add(prevBtn);
        pagination.add(pageLabel);
        pagination.add(nextBtn);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        actions.setOpaque(false);

        JButton viewBtn = Theme.createSoftButton("Xem chi tiết", Theme.BLUSH_BG, Theme.TEXT_PRIMARY);
        JButton approveBtn = Theme.createSoftButton("Duyệt & xếp phòng", Theme.PILL_GREEN_BG, Theme.PILL_GREEN_FG);
        JButton rejectBtn = Theme.createSoftButton("Từ chối", Theme.PILL_RED_BG, Theme.PILL_RED_FG);
        JButton endBtn = Theme.createSoftButton("Kết thúc HĐ", Theme.PILL_GRAY_BG, Theme.PILL_GRAY_FG);

        approveBtn.setEnabled(canManage);
        rejectBtn.setEnabled(canManage);
        endBtn.setEnabled(canManage);

        viewBtn.addActionListener(e -> showSelectedContract());
        approveBtn.addActionListener(e -> approveSelectedContract());
        rejectBtn.addActionListener(e -> rejectSelectedContract());
        endBtn.addActionListener(e -> endSelectedContract());

        actions.add(viewBtn);
        actions.add(approveBtn);
        actions.add(rejectBtn);
        actions.add(endBtn);

        footer.add(pagination, BorderLayout.WEST);
        footer.add(actions, BorderLayout.EAST);
        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    public void refreshData() {
        List<HOPDONG> all = store.getAllContracts();
        int approved = 0, pending = 0, closed = 0;
        for (HOPDONG hd : all) {
            if ("Đã duyệt".equals(hd.getTrangThai())) approved++;
            else if ("Chờ duyệt".equals(hd.getTrangThai())) pending++;
            else closed++;
        }
        totalCard.setValue(String.format("%02d", all.size()));
        approvedCard.setValue(String.format("%02d", approved));
        pendingCard.setValue(String.format("%02d", pending));
        rejectedCard.setValue(String.format("%02d", closed));
        reloadTableRows();
    }

    private List<HOPDONG> getFilteredContracts() {
        List<HOPDONG> result = new ArrayList<>();
        String kw = searchField.getText().trim().toLowerCase();
        String sem = (String) semesterFilter.getSelectedItem();
        String status = (String) statusFilter.getSelectedItem();

        for (HOPDONG hd : store.getAllContracts()) {
            boolean matchKw = kw.isEmpty()
                    || hd.getMaHD().toLowerCase().contains(kw)
                    || hd.getMaSV().toLowerCase().contains(kw)
                    || (hd.getMaPhong() != null && hd.getMaPhong().toLowerCase().contains(kw));
            boolean matchSem = sem == null || "Tất cả học kỳ".equals(sem) || sem.equals(hd.getHocKy());
            boolean matchSt = status == null || "Tất cả trạng thái".equals(status) || status.equals(hd.getTrangThai());
            if (matchKw && matchSem && matchSt) {
                result.add(hd);
            }
        }
        return result;
    }

    private void reloadTableRows() {
        tableModel.setRowCount(0);
        List<HOPDONG> filtered = getFilteredContracts();
        int pages = Math.max(1, (int) Math.ceil(filtered.size() / (double) PAGE_SIZE));
        if (currentPage > pages) currentPage = pages;
        int start = (currentPage - 1) * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, filtered.size());

        for (int i = start; i < end; i++) {
            HOPDONG hd = filtered.get(i);
            String mg = (hd.getTyLeMienGiamApDung() == null ? "0" : hd.getTyLeMienGiamApDung().stripTrailingZeros().toPlainString()) + "%";
            tableModel.addRow(new Object[]{
                    hd.getMaHD(),
                    hd.getMaSV(),
                    hd.getMaPhong() == null ? "—" : hd.getMaPhong(),
                    hd.getHocKy(),
                    hd.getNamHoc(),
                    hd.getNgayBatDau() == null ? "—" : hd.getNgayBatDau().toString(),
                    hd.getNgayKetThuc() == null ? "—" : hd.getNgayKetThuc().toString(),
                    mg,
                    hd.getTrangThai()
            });
        }
        pageLabel.setText(currentPage + " / " + pages);
    }

    private HOPDONG getSelectedContract() {
        int row = contractTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hợp đồng trong bảng.",
                    "Chưa chọn dòng", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String maHD = String.valueOf(tableModel.getValueAt(row, 0));
        for (HOPDONG hd : store.getAllContracts()) {
            if (maHD.equals(hd.getMaHD())) return hd;
        }
        return null;
    }

    private void showSelectedContract() {
        HOPDONG hd = getSelectedContract();
        if (hd == null) return;
        SINHVIEN sv = store.getStudentById(hd.getMaSV());
        String info = "Mã hợp đồng: " + hd.getMaHD()
                + "\nSinh viên: " + hd.getMaSV() + (sv != null ? " — " + sv.getHoTen() + " (" + sv.getGioiTinh() + ")" : "")
                + "\nMã phòng: " + (hd.getMaPhong() == null ? "Chưa xếp" : hd.getMaPhong())
                + "\nNhân viên duyệt: " + (hd.getMaNV() == null ? "—" : hd.getMaNV())
                + "\nHọc kỳ / Năm học: " + hd.getHocKy() + " / " + hd.getNamHoc()
                + "\nThời hạn: " + (hd.getNgayBatDau() == null ? "—" : hd.getNgayBatDau())
                + " → " + (hd.getNgayKetThuc() == null ? "—" : hd.getNgayKetThuc())
                + "\nTiền cọc: " + Theme.formatVnd(hd.getTienCoc())
                + "\nMiễn giảm áp dụng: " + hd.getTyLeMienGiamApDung().stripTrailingZeros().toPlainString() + "%"
                + "\nTrạng thái: " + hd.getTrangThai();
        JOptionPane.showMessageDialog(this, info, "Chi tiết hợp đồng", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showRegisterDialog() {
        List<SINHVIEN> students = store.getAllStudents();
        JComboBox<String> svBox = new JComboBox<>();
        for (SINHVIEN sv : students) {
            svBox.addItem(sv.getMaSV() + " — " + sv.getHoTen());
        }
        JComboBox<String> hkBox = new JComboBox<>(new String[]{"HK1", "HK2", "HK hè"});
        JComboBox<String> yearBox = new JComboBox<>(new String[]{"2026-2027", "2027-2028"});

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.add(new JLabel("Sinh viên:")); form.add(svBox);
        form.add(new JLabel("Học kỳ:")); form.add(hkBox);
        form.add(new JLabel("Năm học:")); form.add(yearBox);

        int res = JOptionPane.showConfirmDialog(this, form,
                "Tạo đơn đăng ký mới", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String selected = (String) svBox.getSelectedItem();
            if (selected == null) return;
            String maSV = selected.split(" — ")[0];
            String newId = store.registerContract(maSV, (String) hkBox.getSelectedItem(), (String) yearBox.getSelectedItem());
            JOptionPane.showMessageDialog(this, "Đã tạo đơn đăng ký " + newId + " (trạng thái: Chờ duyệt).");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể tạo đơn", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void approveSelectedContract() {
        HOPDONG hd = getSelectedContract();
        if (hd == null) return;
        if (!"Chờ duyệt".equals(hd.getTrangThai())) {
            JOptionPane.showMessageDialog(this, "Chỉ có thể duyệt hợp đồng đang ở trạng thái 'Chờ duyệt'.",
                    "Không hợp lệ", JOptionPane.WARNING_MESSAGE);
            return;
        }
        SINHVIEN sv = store.getStudentById(hd.getMaSV());
        String svGender = sv == null ? "" : sv.getGioiTinh();

        JComboBox<String> roomBox = new JComboBox<>();
        for (PHONG p : store.getAllRooms()) {
            int occ = store.countOccupants(p.getMaPhong());
            boolean sameGender = svGender.isEmpty() || svGender.equalsIgnoreCase(p.getGioiTinhKhu());
            if (sameGender && occ < p.getSucChua() && "Còn chỗ".equals(p.getTinhTrangPhong())) {
                roomBox.addItem(p.getMaPhong() + " (" + p.getLoaiPhong() + " - " + occ + "/" + p.getSucChua() + ")");
            }
        }
        if (roomBox.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "Hiện không còn phòng phù hợp giới tính " + svGender + " còn chỗ trống.",
                    "Hết phòng phù hợp", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField startField = new JTextField(LocalDate.now().toString());
        JTextField endField = new JTextField(LocalDate.now().plusMonths(5).toString());
        JTextField depositField = new JTextField("320000");

        roomBox.addActionListener(e -> {
            String sel = (String) roomBox.getSelectedItem();
            if (sel != null) {
                PHONG p = store.getRoomById(sel.split(" ")[0]);
                if (p != null) depositField.setText(p.getDonGiaThang().toBigInteger().toString());
            }
        });
        String first = (String) roomBox.getSelectedItem();
        if (first != null) {
            PHONG p = store.getRoomById(first.split(" ")[0]);
            if (p != null) depositField.setText(p.getDonGiaThang().toBigInteger().toString());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.add(new JLabel("Hợp đồng / SV:"));
        form.add(new JLabel(hd.getMaHD() + " — " + hd.getMaSV() + " (" + svGender + ")"));
        form.add(new JLabel("Chọn phòng:")); form.add(roomBox);
        form.add(new JLabel("Ngày bắt đầu (yyyy-MM-dd):")); form.add(startField);
        form.add(new JLabel("Ngày kết thúc (yyyy-MM-dd):")); form.add(endField);
        form.add(new JLabel("Tiền cọc (đ):")); form.add(depositField);

        int res = JOptionPane.showConfirmDialog(this, form,
                "Duyệt hợp đồng & xếp phòng", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String maPhong = ((String) roomBox.getSelectedItem()).split(" ")[0];
            String maNV = session == null ? "NV01" : session.getId();
            LocalDate start = LocalDate.parse(startField.getText().trim());
            LocalDate end = LocalDate.parse(endField.getText().trim());
            BigDecimal deposit = new BigDecimal(depositField.getText().trim());

            store.approveContract(hd.getMaHD(), maPhong, maNV, start, end, deposit);
            JOptionPane.showMessageDialog(this,
                    "Đã duyệt hợp đồng " + hd.getMaHD() + " và xếp vào phòng " + maPhong + ".");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể duyệt", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void rejectSelectedContract() {
        HOPDONG hd = getSelectedContract();
        if (hd == null) return;
        if (!"Chờ duyệt".equals(hd.getTrangThai())) {
            JOptionPane.showMessageDialog(this, "Chỉ có thể từ chối hợp đồng đang 'Chờ duyệt'.",
                    "Không hợp lệ", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Xác nhận từ chối hợp đồng " + hd.getMaHD() + "?",
                "Từ chối hợp đồng", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            String maNV = session == null ? "NV01" : session.getId();
            store.rejectContract(hd.getMaHD(), maNV);
            JOptionPane.showMessageDialog(this, "Đã từ chối hợp đồng " + hd.getMaHD() + ".");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void endSelectedContract() {
        HOPDONG hd = getSelectedContract();
        if (hd == null) return;
        if (!"Đã duyệt".equals(hd.getTrangThai())) {
            JOptionPane.showMessageDialog(this, "Chỉ có thể kết thúc hợp đồng đang 'Đã duyệt'.",
                    "Không hợp lệ", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Kết thúc hợp đồng " + hd.getMaHD() + " và trả lại chỗ trống phòng " + hd.getMaPhong() + "?",
                "Kết thúc hợp đồng", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            store.endContract(hd.getMaHD());
            JOptionPane.showMessageDialog(this, "Đã kết thúc hợp đồng " + hd.getMaHD() + " (trạng thái: Hết hạn).");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.WARNING_MESSAGE);
        }
    }
}


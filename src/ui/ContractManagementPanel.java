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
 * Giao diá»‡n Quáº£n lÃ½ há»£p Ä‘á»“ng Ä‘á»“ng bá»™ Design System KTX UTT.
 * Há»— trá»£ Ä‘á»§ 4 tráº¡ng thÃ¡i chuáº©n SQL: Chá» duyá»‡t / ÄÃ£ duyá»‡t / Háº¿t háº¡n / Tá»« chá»‘i,
 * cÃ¹ng quy trÃ¬nh Duyá»‡t & Xáº¿p phÃ²ng kiá»ƒm tra giá»›i tÃ­nh khu + sá»©c chá»©a.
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

        searchField = new RoundedTextField("TÃ¬m mÃ£ HÄ, mÃ£ SV, mÃ£ phÃ²ng...");
        searchField.setPreferredSize(new Dimension(225, 36));

        semesterFilter = Theme.createComboBox(new String[]{"Táº¥t cáº£ há»c ká»³", "HK1", "HK2", "HK hÃ¨"});
        semesterFilter.setPreferredSize(new Dimension(130, 36));

        statusFilter = Theme.createComboBox(new String[]{
                "Táº¥t cáº£ tráº¡ng thÃ¡i", "ÄÃ£ duyá»‡t", "Chá» duyá»‡t", "Háº¿t háº¡n", "Tá»« chá»‘i"
        });
        statusFilter.setPreferredSize(new Dimension(145, 36));

        left.add(searchField);
        left.add(semesterFilter);
        left.add(statusFilter);

        GradientButton addBtn = new GradientButton("+ Táº¡o Ä‘Æ¡n Ä‘Äƒng kÃ½", 12, 36, Theme.FONT_BUTTON_SM);
        addBtn.setPreferredSize(new Dimension(160, 36));
        addBtn.setEnabled(canManage);
        if (!canManage) {
            addBtn.setToolTipText("Chá»‰ vai trÃ² ADMIN hoáº·c HOSO má»›i Ä‘Æ°á»£c táº¡o/duyá»‡t há»£p Ä‘á»“ng.");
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

        totalCard = new StatCard("Tá»•ng há»£p Ä‘á»“ng", "00", "ToÃ n bá»™ há»“ sÆ¡", Theme.CORAL_PINK);
        approvedCard = new StatCard("ÄÃ£ duyá»‡t", "00", "Äang hiá»‡u lá»±c á»Ÿ KTX", Theme.SUCCESS_GREEN);
        pendingCard = new StatCard("Chá» duyá»‡t", "00", "Cáº§n xáº¿p phÃ²ng", Theme.APRICOT);
        rejectedCard = new StatCard("Tá»« chá»‘i / Háº¿t háº¡n", "00", "ÄÃ£ Ä‘Ã³ng há»“ sÆ¡", Theme.ERROR_RED);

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

        String[] cols = {"MÃ£ HÄ", "MÃ£ SV", "PhÃ²ng", "Há»c ká»³", "NÄƒm há»c", "Báº¯t Ä‘áº§u", "Káº¿t thÃºc", "Miá»…n giáº£m", "Tráº¡ng thÃ¡i"};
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

        JButton viewBtn = Theme.createSoftButton("Xem chi tiáº¿t", Theme.BLUSH_BG, Theme.TEXT_PRIMARY);
        JButton approveBtn = Theme.createSoftButton("Duyá»‡t & xáº¿p phÃ²ng", Theme.PILL_GREEN_BG, Theme.PILL_GREEN_FG);
        JButton rejectBtn = Theme.createSoftButton("Tá»« chá»‘i", Theme.PILL_RED_BG, Theme.PILL_RED_FG);
        JButton endBtn = Theme.createSoftButton("Káº¿t thÃºc HÄ", Theme.PILL_GRAY_BG, Theme.PILL_GRAY_FG);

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
            if ("ÄÃ£ duyá»‡t".equals(hd.getTrangThai())) approved++;
            else if ("Chá» duyá»‡t".equals(hd.getTrangThai())) pending++;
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
            boolean matchSem = sem == null || "Táº¥t cáº£ há»c ká»³".equals(sem) || sem.equals(hd.getHocKy());
            boolean matchSt = status == null || "Táº¥t cáº£ tráº¡ng thÃ¡i".equals(status) || status.equals(hd.getTrangThai());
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
                    hd.getMaPhong() == null ? "â€”" : hd.getMaPhong(),
                    hd.getHocKy(),
                    hd.getNamHoc(),
                    hd.getNgayBatDau() == null ? "â€”" : hd.getNgayBatDau().toString(),
                    hd.getNgayKetThuc() == null ? "â€”" : hd.getNgayKetThuc().toString(),
                    mg,
                    hd.getTrangThai()
            });
        }
        pageLabel.setText(currentPage + " / " + pages);
    }

    private HOPDONG getSelectedContract() {
        int row = contractTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lÃ²ng chá»n má»™t há»£p Ä‘á»“ng trong báº£ng.",
                    "ChÆ°a chá»n dÃ²ng", JOptionPane.WARNING_MESSAGE);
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
        String info = "MÃ£ há»£p Ä‘á»“ng: " + hd.getMaHD()
                + "\nSinh viÃªn: " + hd.getMaSV() + (sv != null ? " â€” " + sv.getHoTen() + " (" + sv.getGioiTinh() + ")" : "")
                + "\nMÃ£ phÃ²ng: " + (hd.getMaPhong() == null ? "ChÆ°a xáº¿p" : hd.getMaPhong())
                + "\nNhÃ¢n viÃªn duyá»‡t: " + (hd.getMaNV() == null ? "â€”" : hd.getMaNV())
                + "\nHá»c ká»³ / NÄƒm há»c: " + hd.getHocKy() + " / " + hd.getNamHoc()
                + "\nThá»i háº¡n: " + (hd.getNgayBatDau() == null ? "â€”" : hd.getNgayBatDau())
                + " â†’ " + (hd.getNgayKetThuc() == null ? "â€”" : hd.getNgayKetThuc())
                + "\nTiá»n cá»c: " + Theme.formatVnd(hd.getTienCoc())
                + "\nMiá»…n giáº£m Ã¡p dá»¥ng: " + hd.getTyLeMienGiamApDung().stripTrailingZeros().toPlainString() + "%"
                + "\nTráº¡ng thÃ¡i: " + hd.getTrangThai();
        JOptionPane.showMessageDialog(this, info, "Chi tiáº¿t há»£p Ä‘á»“ng", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showRegisterDialog() {
        List<SINHVIEN> students = store.getAllStudents();
        JComboBox<String> svBox = new JComboBox<>();
        for (SINHVIEN sv : students) {
            svBox.addItem(sv.getMaSV() + " â€” " + sv.getHoTen());
        }
        JComboBox<String> hkBox = new JComboBox<>(new String[]{"HK1", "HK2", "HK hÃ¨"});
        JComboBox<String> yearBox = new JComboBox<>(new String[]{"2026-2027", "2027-2028"});

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.add(new JLabel("Sinh viÃªn:")); form.add(svBox);
        form.add(new JLabel("Há»c ká»³:")); form.add(hkBox);
        form.add(new JLabel("NÄƒm há»c:")); form.add(yearBox);

        int res = JOptionPane.showConfirmDialog(this, form,
                "Táº¡o Ä‘Æ¡n Ä‘Äƒng kÃ½ má»›i", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String selected = (String) svBox.getSelectedItem();
            if (selected == null) return;
            String maSV = selected.split(" â€” ")[0];
            String newId = store.registerContract(maSV, (String) hkBox.getSelectedItem(), (String) yearBox.getSelectedItem());
            JOptionPane.showMessageDialog(this, "ÄÃ£ táº¡o Ä‘Æ¡n Ä‘Äƒng kÃ½ " + newId + " (tráº¡ng thÃ¡i: Chá» duyá»‡t).");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "KhÃ´ng thá»ƒ táº¡o Ä‘Æ¡n", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void approveSelectedContract() {
        HOPDONG hd = getSelectedContract();
        if (hd == null) return;
        if (!"Chá» duyá»‡t".equals(hd.getTrangThai())) {
            JOptionPane.showMessageDialog(this, "Chá»‰ cÃ³ thá»ƒ duyá»‡t há»£p Ä‘á»“ng Ä‘ang á»Ÿ tráº¡ng thÃ¡i 'Chá» duyá»‡t'.",
                    "KhÃ´ng há»£p lá»‡", JOptionPane.WARNING_MESSAGE);
            return;
        }
        SINHVIEN sv = store.getStudentById(hd.getMaSV());
        String svGender = sv == null ? "" : sv.getGioiTinh();

        JComboBox<String> roomBox = new JComboBox<>();
        for (PHONG p : store.getAllRooms()) {
            int occ = store.countOccupants(p.getMaPhong());
            boolean sameGender = svGender.isEmpty() || svGender.equalsIgnoreCase(p.getGioiTinhKhu());
            if (sameGender && occ < p.getSucChua() && "CÃ²n chá»—".equals(p.getTinhTrangPhong())) {
                roomBox.addItem(p.getMaPhong() + " (" + p.getLoaiPhong() + " - " + occ + "/" + p.getSucChua() + ")");
            }
        }
        if (roomBox.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "Hiá»‡n khÃ´ng cÃ²n phÃ²ng phÃ¹ há»£p giá»›i tÃ­nh " + svGender + " cÃ²n chá»— trá»‘ng.",
                    "Háº¿t phÃ²ng phÃ¹ há»£p", JOptionPane.WARNING_MESSAGE);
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
        form.add(new JLabel("Há»£p Ä‘á»“ng / SV:"));
        form.add(new JLabel(hd.getMaHD() + " â€” " + hd.getMaSV() + " (" + svGender + ")"));
        form.add(new JLabel("Chá»n phÃ²ng:")); form.add(roomBox);
        form.add(new JLabel("NgÃ y báº¯t Ä‘áº§u (yyyy-MM-dd):")); form.add(startField);
        form.add(new JLabel("NgÃ y káº¿t thÃºc (yyyy-MM-dd):")); form.add(endField);
        form.add(new JLabel("Tiá»n cá»c (Ä‘):")); form.add(depositField);

        int res = JOptionPane.showConfirmDialog(this, form,
                "Duyá»‡t há»£p Ä‘á»“ng & xáº¿p phÃ²ng", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String maPhong = ((String) roomBox.getSelectedItem()).split(" ")[0];
            String maNV = session == null ? "NV01" : session.getId();
            LocalDate start = LocalDate.parse(startField.getText().trim());
            LocalDate end = LocalDate.parse(endField.getText().trim());
            BigDecimal deposit = new BigDecimal(depositField.getText().trim());

            store.approveContract(hd.getMaHD(), maPhong, maNV, start, end, deposit);
            JOptionPane.showMessageDialog(this,
                    "ÄÃ£ duyá»‡t há»£p Ä‘á»“ng " + hd.getMaHD() + " vÃ  xáº¿p vÃ o phÃ²ng " + maPhong + ".");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "KhÃ´ng thá»ƒ duyá»‡t", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void rejectSelectedContract() {
        HOPDONG hd = getSelectedContract();
        if (hd == null) return;
        if (!"Chá» duyá»‡t".equals(hd.getTrangThai())) {
            JOptionPane.showMessageDialog(this, "Chá»‰ cÃ³ thá»ƒ tá»« chá»‘i há»£p Ä‘á»“ng Ä‘ang 'Chá» duyá»‡t'.",
                    "KhÃ´ng há»£p lá»‡", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "XÃ¡c nháº­n tá»« chá»‘i há»£p Ä‘á»“ng " + hd.getMaHD() + "?",
                "Tá»« chá»‘i há»£p Ä‘á»“ng", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            String maNV = session == null ? "NV01" : session.getId();
            store.rejectContract(hd.getMaHD(), maNV);
            JOptionPane.showMessageDialog(this, "ÄÃ£ tá»« chá»‘i há»£p Ä‘á»“ng " + hd.getMaHD() + ".");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lá»—i", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void endSelectedContract() {
        HOPDONG hd = getSelectedContract();
        if (hd == null) return;
        if (!"ÄÃ£ duyá»‡t".equals(hd.getTrangThai())) {
            JOptionPane.showMessageDialog(this, "Chá»‰ cÃ³ thá»ƒ káº¿t thÃºc há»£p Ä‘á»“ng Ä‘ang 'ÄÃ£ duyá»‡t'.",
                    "KhÃ´ng há»£p lá»‡", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Káº¿t thÃºc há»£p Ä‘á»“ng " + hd.getMaHD() + " vÃ  tráº£ láº¡i chá»— trá»‘ng phÃ²ng " + hd.getMaPhong() + "?",
                "Káº¿t thÃºc há»£p Ä‘á»“ng", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            store.endContract(hd.getMaHD());
            JOptionPane.showMessageDialog(this, "ÄÃ£ káº¿t thÃºc há»£p Ä‘á»“ng " + hd.getMaHD() + " (tráº¡ng thÃ¡i: Háº¿t háº¡n).");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lá»—i", JOptionPane.WARNING_MESSAGE);
        }
    }
}


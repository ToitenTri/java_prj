import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * Giao dien Quan ly KTX UTT - Java Swing
 * Chay doc lap: javac QuanLyKTXUI.java && java QuanLyKTXUI
 * Mau giao dien duoc xay dung theo cac anh mau nguoi dung cung cap.
 */
public class QuanLyKTXUI extends JFrame {
    private static final Color ORANGE = new Color(248, 166, 139);
    private static final Color ORANGE_DARK = new Color(199, 105, 85);
    private static final Color SIDEBAR_TOP = new Color(255, 211, 181);
    private static final Color SIDEBAR_BOTTOM = new Color(255, 184, 151);
    private static final Color BG = new Color(250, 239, 235);
    private static final Color CARD = new Color(255, 252, 251);
    private static final Color TEXT = new Color(75, 59, 57);
    private static final Color MUTED = new Color(145, 130, 127);
    private static final Color LINE = new Color(242, 231, 227);
    private static final Color GREEN = new Color(99, 139, 69);
    private static final Color RED = new Color(177, 72, 82);
    private static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font BOLD = new Font("Segoe UI", Font.BOLD, 13);

    private String currentPage = "Hồ sơ cá nhân";
    private String role = "ADMIN";
    private JPanel content;
    private JLabel pageTitle;
    private final List<Contract> contracts = new ArrayList<>();
    private final List<Invoice> invoices = new ArrayList<>();
    private int contractPage = 1;

    public QuanLyKTXUI() {
        super("Ký Túc Xá UTT - Quản lý");
        seedData();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 650));
        setSize(1080, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainArea(), BorderLayout.CENTER);
        showPage("Hồ sơ cá nhân");
    }

    private void seedData() {
        contracts.add(new Contract("HD001","74DCTT20001","A1-101","HK1","2026-09-01","2027-02-01","Đã duyệt"));
        contracts.add(new Contract("HD002","74DCTT20002","A1-101","HK1","2026-09-01","2026-12-20","Đã duyệt"));
        contracts.add(new Contract("HD003","74DCTT20003","A1-102","HK1","2026-09-01","2027-02-01","Đã duyệt"));
        contracts.add(new Contract("HD004","74DCTT20004","A2-101","HK1","2026-09-01","2027-02-01","Đã duyệt"));
        contracts.add(new Contract("HD005","74DCTT20005","A2-101","HK1","2026-09-01","2026-12-25","Đã duyệt"));
        contracts.add(new Contract("HD006","74DCTT20006","-","HK1","-","-","Chờ duyệt"));
        contracts.add(new Contract("HD007","74DCTT20007","-","HK1","-","-","Chờ duyệt"));
        contracts.add(new Contract("HD008","74DCTT20008","-","HK1","-","-","Từ chối"));
        invoices.add(new Invoice("HDon001","HD001","10/2026","380.000đ","2026-10-24","Đã thanh toán"));
        invoices.add(new Invoice("HDon002","HD002","10/2026","220.000đ","2026-10-24","Chưa thanh toán"));
        invoices.add(new Invoice("HDon003","HD004","10/2026","271.500đ","2026-10-24","Đã thanh toán"));
        invoices.add(new Invoice("HDon004","HD005","10/2026","367.500đ","2026-10-24","Chưa thanh toán"));
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setPreferredSize(new Dimension(230, 650));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(18, 14, 16, 14));
        side.setBackground(SIDEBAR_TOP);
        side.setOpaque(true);

        JPanel logo = new JPanel(new GridBagLayout());
        logo.setMaximumSize(new Dimension(78, 60));
        logo.setPreferredSize(new Dimension(78, 60));
        logo.setBackground(new Color(255, 224, 205));
        logo.setBorder(new LineBorder(ORANGE_DARK, 1, true));
        JLabel logoText = new JLabel("<html><center><b>UTT</b><br><small>KTX</small></center></html>");
        logoText.setForeground(ORANGE_DARK);
        logo.add(logoText);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(logo);
        side.add(Box.createVerticalStrut(8));

        JLabel brand = new JLabel("Ký Túc Xá UTT");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 18));
        brand.setForeground(TEXT);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(brand);
        JLabel sub = new JLabel("Cổng thông tin Nhân viên");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(sub);
        side.add(Box.createVerticalStrut(20));

        String[] menus = {"Tổng quan", "Quản lý sinh viên", "Quản lý phòng",
                "Quản lý hóa đơn", "Quản lý hợp đồng", "Hồ sơ cá nhân"};
        for (String menu : menus) {
            JButton b = new JButton(menu);
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setFont(BOLD);
            b.setForeground(TEXT);
            b.setFocusPainted(false);
            b.setBorder(new EmptyBorder(11, 14, 11, 8));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setBackground(menu.equals(currentPage) ? CARD : SIDEBAR_TOP);
            b.setOpaque(true);
            b.addActionListener(e -> showPage(menu));
            side.add(b);
            side.add(Box.createVerticalStrut(5));
        }
        side.add(Box.createVerticalGlue());

        JButton logout = new JButton("Đăng xuất");
        styleButton(logout, new Color(255, 235, 230), RED);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        logout.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn đăng xuất?",
                    "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) dispose();
        });
        side.add(logout);
        return side;
    }

    private JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CARD);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));
        pageTitle = new JLabel("Hồ sơ Nhân viên");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        pageTitle.setForeground(TEXT);
        header.add(pageTitle, BorderLayout.WEST);

        JButton user = new JButton("●");
        user.setFont(new Font("Segoe UI", Font.BOLD, 18));
        user.setForeground(TEXT);
        user.setBackground(ORANGE);
        user.setBorder(new EmptyBorder(8, 12, 8, 12));
        user.setFocusPainted(false);
        user.setToolTipText("Chọn vai trò xem giao diện");
        user.addActionListener(e -> chooseRole());
        header.add(user, BorderLayout.EAST);
        main.add(header, BorderLayout.NORTH);

        content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(16, 18, 18, 18));
        main.add(content, BorderLayout.CENTER);
        return main;
    }

    private void chooseRole() {
        String[] roles = {"ADMIN", "HOSO", "THUNGAN"};
        String selected = (String) JOptionPane.showInputDialog(this, "Chọn tài khoản mẫu:",
                "Đổi tài khoản", JOptionPane.PLAIN_MESSAGE, null, roles, role);
        if (selected != null) {
            role = selected;
            if (currentPage.equals("Hồ sơ cá nhân")) showPage(currentPage);
        }
    }

    private void showPage(String page) {
        currentPage = page;
        pageTitle.setText(page.equals("Hồ sơ cá nhân") ? "Hồ sơ Nhân viên" : page);
        content.removeAll();
        if ("Hồ sơ cá nhân".equals(page)) content.add(buildProfile(), BorderLayout.CENTER);
        else if ("Quản lý hợp đồng".equals(page)) content.add(buildContracts(), BorderLayout.CENTER);
        else if ("Quản lý hóa đơn".equals(page)) content.add(buildInvoices(), BorderLayout.CENTER);
        else content.add(buildPlaceholder(page), BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private JPanel buildProfile() {
        JPanel card = cardPanel();
        card.setLayout(new BorderLayout());
        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(new EmptyBorder(24, 26, 22, 26));

        JLabel heading = new JLabel("Thông tin Nhân viên:");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(TEXT);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        inner.add(heading);
        inner.add(Box.createVerticalStrut(16));

        String id, name, position, account, phone;
        if ("THUNGAN".equals(role)) {
            id="NV003"; name="Lê Thị Mai"; position="Tổ Kế toán - Thu ngân"; account="THUNGAN"; phone="0912345604";
        } else if ("HOSO".equals(role)) {
            id="NV002"; name="Nguyễn Văn Đạt"; position="Tổ Hồ sơ - Sinh viên"; account="HOSO"; phone="0912345602";
        } else {
            id="NV001"; name="Nguyễn Văn Hùng"; position="Lãnh đạo BQL KTX"; account="ADMIN"; phone="0912345601";
        }

        addProfileRow(inner, "Mã nhân viên:", id, false);
        addProfileRow(inner, "Họ và tên:", name, false);
        addProfileRow(inner, "Chức vụ:", position, false);
        addProfileRow(inner, "Vai trò:", account, false);
        addProfileRow(inner, "Mật khẩu:", "123456", false);

        JPanel phoneRow = new JPanel(new GridLayout(1, 2, 10, 0));
        phoneRow.setOpaque(false);
        phoneRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        phoneRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel phoneLabel = new JLabel("Số điện thoại:");
        phoneLabel.setFont(NORMAL); phoneLabel.setForeground(MUTED);
        JTextField phoneField = new JTextField(phone);
        styleTextField(phoneField);
        phoneRow.add(phoneLabel); phoneRow.add(phoneField);
        inner.add(phoneRow);

        card.add(inner, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(0, 20, 20, 26));
        JButton save = new JButton("Lưu thay đổi");
        styleButton(save, ORANGE, TEXT);
        save.setPreferredSize(new Dimension(170, 42));
        save.addActionListener(e -> {
            if (!phoneField.getText().trim().matches("\\d{9,11}")) {
                JOptionPane.showMessageDialog(this, "Số điện thoại phải gồm 9-11 chữ số.", "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "Đã lưu thông tin (bản giao diện mẫu).");
        });
        bottom.add(save);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private void addProfileRow(JPanel parent, String label, String value, boolean editable) {
        JPanel row = new JPanel(new GridLayout(1, 2, 10, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel l = new JLabel(label);
        l.setFont(NORMAL); l.setForeground(MUTED);
        JLabel v = new JLabel(value);
        v.setFont(BOLD); v.setForeground(TEXT);
        row.add(l); row.add(v);
        parent.add(row);
        JSeparator sep = new JSeparator();
        sep.setForeground(LINE);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        parent.add(sep);
    }

    private JPanel buildContracts() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 14));
        wrapper.setOpaque(false);
        wrapper.add(buildContractToolbar(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 18));
        center.setOpaque(false);
        center.add(buildStats(new String[]{"Tổng hợp đồng","Đã duyệt","Chờ duyệt","Từ chối"},
                new String[]{String.format("%02d",contracts.size()), countContract("Đã duyệt"), countContract("Chờ duyệt"), countContract("Từ chối")}), BorderLayout.NORTH);
        center.add(buildContractTable(), BorderLayout.CENTER);
        wrapper.add(center, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildContractToolbar() {
        JPanel bar = cardPanel();
        bar.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 9));
        JTextField search = new JTextField(20);
        search.setToolTipText("Tìm mã hợp đồng hoặc mã sinh viên");
        search.setText("Tìm mã hợp đồng, mã sinh viên...");
        styleTextField(search);
        JComboBox<String> semester = new JComboBox<>(new String[]{"Tất cả học kỳ","HK1","HK2","HK hè"});
        JComboBox<String> status = new JComboBox<>(new String[]{"Tất cả trạng thái","Đã duyệt","Chờ duyệt","Từ chối"});
        styleCombo(semester); styleCombo(status);
        JButton add = new JButton("+ Thêm hợp đồng");
        styleButton(add, new Color(255, 222, 218), RED);
        add.addActionListener(e -> contractDialog(null));
        bar.add(search); bar.add(semester); bar.add(status); bar.add(add);

        ActionListener filter = e -> {
            String q = search.getText().trim();
            String st = (String) status.getSelectedItem();
            String hk = (String) semester.getSelectedItem();
            refreshContractTable(q, st, hk);
        };
        search.addActionListener(filter); status.addActionListener(filter); semester.addActionListener(filter);
        // Keep filter controls accessible to the table refresh routine.
        bar.putClientProperty("search", search);
        bar.putClientProperty("status", status);
        bar.putClientProperty("semester", semester);
        return bar;
    }

    private String countContract(String status) {
        int n=0; for (Contract c:contracts) if(c.status.equals(status)) n++;
        return String.format("%02d", n);
    }

    private JPanel buildStats(String[] labels, String[] values) {
        JPanel grid = new JPanel(new GridLayout(1, 4, 14, 0));
        grid.setOpaque(false);
        for (int i=0;i<labels.length;i++) {
            JPanel p = cardPanel();
            p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
            p.setBorder(new EmptyBorder(14, 8, 14, 8));
            JLabel l = new JLabel(labels[i]); l.setFont(NORMAL); l.setForeground(TEXT); l.setAlignmentX(CENTER_ALIGNMENT);
            JLabel v = new JLabel(values[i]); v.setFont(new Font("Segoe UI",Font.BOLD,26)); v.setForeground(ORANGE_DARK); v.setAlignmentX(CENTER_ALIGNMENT);
            p.add(l); p.add(Box.createVerticalStrut(8)); p.add(v);
            grid.add(p);
        }
        return grid;
    }

    private JPanel buildContractTable() {
        JPanel panel = cardPanel();
        panel.setLayout(new BorderLayout());
        String[] cols = {"Mã HĐ","MSV","Mã phòng","Học kỳ","Ngày bắt đầu","Ngày kết thúc","Trạng thái","Thao tác"};
        DefaultTableModel model = new DefaultTableModel(cols,0) {
            public boolean isCellEditable(int r,int c){ return c==7; }
        };
        JTable table = new JTable(model);
        styleTable(table);
        table.getColumnModel().getColumn(7).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(7).setCellEditor(new ButtonEditor(new JCheckBox(), (row, action) -> {
            Contract c = (Contract)table.getClientProperty("row"+row);
            if(c==null && row>=0 && row<contracts.size()) c=contracts.get(row);
            if(c!=null) {
                if("Xem".equals(action)) showContract(c);
                else contractDialog(c);
            }
        }));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null); scroll.getViewport().setBackground(CARD);
        panel.add(scroll, BorderLayout.CENTER);
        JPanel pagination = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 10));
        pagination.setOpaque(false);
        JButton prev = new JButton("<"), number = new JButton("1"), next = new JButton(">");
        for(JButton b:new JButton[]{prev,number,next}) { styleButton(b,new Color(255,224,205),TEXT); b.setPreferredSize(new Dimension(34,30)); pagination.add(b); }
        prev.addActionListener(e->{ if(contractPage>1) contractPage--; refreshContractTable("", "Tất cả trạng thái","Tất cả học kỳ"); });
        next.addActionListener(e->{ if(contractPage<2) contractPage++; refreshContractTable("", "Tất cả trạng thái","Tất cả học kỳ"); });
        number.setText(String.valueOf(contractPage));
        panel.add(pagination,BorderLayout.SOUTH);
        table.putClientProperty("model", model);
        table.putClientProperty("pagination", number);
        table.putClientProperty("page", contractPage);
        refreshContractTable("", "Tất cả trạng thái","Tất cả học kỳ", model, number);
        return panel;
    }

    private void refreshContractTable(String q, String st, String hk) {
        // Locate the visible table and update it after toolbar filtering.
        findAndRefreshContract(content, q, st, hk);
    }
    private void findAndRefreshContract(Container root, String q, String st, String hk) {
        for(Component c:root.getComponents()) {
            if(c instanceof JTable) continue;
            if(c instanceof JScrollPane) {
                JTable t=((JScrollPane)c).getViewport().getView() instanceof JTable ? (JTable)((JScrollPane)c).getViewport().getView() : null;
                if(t!=null && t.getClientProperty("model") instanceof DefaultTableModel) {
                    refreshContractTable(q,st,hk,(DefaultTableModel)t.getClientProperty("model"),(JButton)t.getClientProperty("pagination"));
                    return;
                }
            }
            if(c instanceof Container) findAndRefreshContract((Container)c,q,st,hk);
        }
    }
    private void refreshContractTable(String q,String st,String hk,DefaultTableModel model,JButton pageButton) {
        model.setRowCount(0);
        List<Contract> filtered = new ArrayList<>();
        for(Contract c:contracts) {
            boolean matchQ=q==null || q.isEmpty() || q.toLowerCase().contains("tìm mã") || c.id.toLowerCase().contains(q.toLowerCase()) || c.student.toLowerCase().contains(q.toLowerCase());
            boolean matchS=st==null || st.startsWith("Tất cả") || c.status.equals(st);
            boolean matchH=hk==null || hk.startsWith("Tất cả") || c.semester.equals(hk);
            if(matchQ&&matchS&&matchH) filtered.add(c);
        }
        int pageSize=5, start=(contractPage-1)*pageSize;
        for(int i=start;i<Math.min(start+pageSize,filtered.size());i++) {
            Contract c=filtered.get(i);
            model.addRow(new Object[]{c.id,c.student,c.room,c.semester,c.start,c.end,c.status,"Xem   Chỉnh sửa"});
        }
        if(pageButton!=null) pageButton.setText(String.valueOf(contractPage));
    }

    private JPanel buildInvoices() {
        JPanel wrapper = new JPanel(new BorderLayout(0,14));
        wrapper.setOpaque(false);
        JPanel bar = cardPanel();
        bar.setLayout(new FlowLayout(FlowLayout.LEFT,8,9));
        JTextField search = new JTextField(21); search.setText("Tìm mã hóa đơn, mã hợp đồng...");
        styleTextField(search);
        JComboBox<String> period = new JComboBox<>(new String[]{"Tất cả kỳ","10/2026","09/2026"});
        JComboBox<String> status = new JComboBox<>(new String[]{"Tất cả trạng thái","Đã thanh toán","Chưa thanh toán"});
        styleCombo(period); styleCombo(status);
        JButton add = new JButton("+ Thêm hóa đơn"); styleButton(add,new Color(255,222,218),RED);
        add.addActionListener(e -> invoiceDialog());
        bar.add(search);bar.add(period);bar.add(status);bar.add(add);
        wrapper.add(bar,BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0,18)); center.setOpaque(false);
        center.add(buildStats(new String[]{"Tổng hóa đơn","Đã thanh toán","Chưa thanh toán","Kỳ thanh toán"},
                new String[]{String.format("%02d",invoices.size()),countInvoice("Đã thanh toán"),countInvoice("Chưa thanh toán"),"10/2026"}),BorderLayout.NORTH);
        JPanel tableCard=cardPanel(); tableCard.setLayout(new BorderLayout());
        String[] cols={"Mã hóa đơn","Mã hợp đồng","Kỳ hóa đơn","Tổng tiền","Hạn nộp","Trạng thái","Thao tác"};
        DefaultTableModel model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return c==6;}};
        JTable table=new JTable(model); styleTable(table);
        for(Invoice i:invoices) model.addRow(new Object[]{i.id,i.contract,i.period,i.amount,i.due,i.status,"Xem"});
        table.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox(),(r,a)->{
            if(r>=0&&r<model.getRowCount()) JOptionPane.showMessageDialog(this,
                    "Hóa đơn: "+model.getValueAt(r,0)+"\\nHợp đồng: "+model.getValueAt(r,1)+"\\nTổng tiền: "+model.getValueAt(r,3)+"\\nTrạng thái: "+model.getValueAt(r,5),
                    "Chi tiết hóa đơn",JOptionPane.INFORMATION_MESSAGE);
        }));
        JScrollPane scroll=new JScrollPane(table);scroll.setBorder(null);scroll.getViewport().setBackground(CARD);
        tableCard.add(scroll,BorderLayout.CENTER);
        center.add(tableCard,BorderLayout.CENTER);
        wrapper.add(center,BorderLayout.CENTER);

        Runnable filter=()->{
            model.setRowCount(0);
            String q=search.getText().trim().toLowerCase();
            String s=(String)status.getSelectedItem(), p=(String)period.getSelectedItem();
            for(Invoice i:invoices) if((q.isEmpty()||q.startsWith("tìm mã")||i.id.toLowerCase().contains(q)||i.contract.toLowerCase().contains(q))
                    &&(s.startsWith("Tất cả")||i.status.equals(s))&&(p.startsWith("Tất cả")||i.period.equals(p)))
                model.addRow(new Object[]{i.id,i.contract,i.period,i.amount,i.due,i.status,"Xem"});
        };
        search.addActionListener(e->filter.run());status.addActionListener(e->filter.run());period.addActionListener(e->filter.run());
        return wrapper;
    }
    private String countInvoice(String status){int n=0;for(Invoice i:invoices)if(i.status.equals(status))n++;return String.format("%02d",n);}

    private JPanel buildPlaceholder(String page) {
        JPanel p=cardPanel(); p.setLayout(new GridBagLayout());
        JLabel label=new JLabel("<html><center><b>"+page+"</b><br><br>Giao diện mục này chưa được triển khai trong mẫu hiện tại.</center></html>");
        label.setFont(new Font("Segoe UI",Font.PLAIN,18));label.setForeground(MUTED);p.add(label);
        return p;
    }

    private void contractDialog(Contract old) {
        JTextField id=new JTextField(old==null?"":old.id), student=new JTextField(old==null?"":old.student);
        JTextField room=new JTextField(old==null?"":old.room), semester=new JTextField(old==null?"HK1":old.semester);
        JComboBox<String> status=new JComboBox<>(new String[]{"Chờ duyệt","Đã duyệt","Từ chối"});
        if(old!=null)status.setSelectedItem(old.status);
        JPanel form=new JPanel(new GridLayout(0,2,8,8));
        form.add(new JLabel("Mã hợp đồng:"));form.add(id);form.add(new JLabel("Mã sinh viên:"));form.add(student);
        form.add(new JLabel("Mã phòng:"));form.add(room);form.add(new JLabel("Học kỳ:"));form.add(semester);
        form.add(new JLabel("Trạng thái:"));form.add(status);
        if(JOptionPane.showConfirmDialog(this,form,old==null?"Thêm hợp đồng":"Chỉnh sửa hợp đồng",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            if(id.getText().trim().isEmpty()||student.getText().trim().isEmpty()){
                JOptionPane.showMessageDialog(this,"Mã hợp đồng và mã sinh viên không được để trống.");return;
            }
            if(old==null) contracts.add(new Contract(id.getText().trim(),student.getText().trim(),room.getText().trim(),semester.getText().trim(),"-","-",(String)status.getSelectedItem()));
            else {old.id=id.getText().trim();old.student=student.getText().trim();old.room=room.getText().trim();old.semester=semester.getText().trim();old.status=(String)status.getSelectedItem();}
            showPage("Quản lý hợp đồng");
        }
    }
    private void showContract(Contract c){
        JOptionPane.showMessageDialog(this,"Mã hợp đồng: "+c.id+"\\nMã sinh viên: "+c.student+"\\nMã phòng: "+c.room+"\\nHọc kỳ: "+c.semester+"\\nTrạng thái: "+c.status,"Chi tiết hợp đồng",JOptionPane.INFORMATION_MESSAGE);
    }
    private void invoiceDialog(){
        JTextField id=new JTextField(), contract=new JTextField(), amount=new JTextField(), period=new JTextField("10/2026");
        JPanel p=new JPanel(new GridLayout(0,2,8,8));
        p.add(new JLabel("Mã hóa đơn:"));p.add(id);p.add(new JLabel("Mã hợp đồng:"));p.add(contract);
        p.add(new JLabel("Tổng tiền:"));p.add(amount);p.add(new JLabel("Kỳ hóa đơn:"));p.add(period);
        if(JOptionPane.showConfirmDialog(this,p,"Thêm hóa đơn",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            if(id.getText().trim().isEmpty()||contract.getText().trim().isEmpty()){
                JOptionPane.showMessageDialog(this,"Vui lòng nhập mã hóa đơn và mã hợp đồng.");return;
            }
            invoices.add(new Invoice(id.getText().trim(),contract.getText().trim(),period.getText().trim(),amount.getText().trim(),"Chưa xác định","Chưa thanh toán"));
            showPage("Quản lý hóa đơn");
        }
    }

    private JPanel cardPanel(){
        JPanel p=new JPanel();p.setBackground(CARD);
        p.setBorder(new CompoundBorder(new LineBorder(new Color(246,220,207),1,true),new EmptyBorder(4,4,4,4)));
        return p;
    }
    private void styleTextField(JTextField f){
        f.setFont(NORMAL);f.setForeground(TEXT);f.setBackground(new Color(250,243,240));
        f.setBorder(new CompoundBorder(new LineBorder(new Color(244,218,207),1,true),new EmptyBorder(8,10,8,10)));
        f.setPreferredSize(new Dimension(200,40));
    }
    private void styleCombo(JComboBox<String> c){
        c.setFont(NORMAL);c.setForeground(TEXT);c.setBackground(CARD);
        c.setPreferredSize(new Dimension(145,40));
    }
    private void styleButton(JButton b,Color bg,Color fg){
        b.setFont(BOLD);b.setForeground(fg);b.setBackground(bg);b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(9,15,9,15));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
    private void styleTable(JTable t){
        t.setFont(new Font("Segoe UI",Font.PLAIN,12));t.setForeground(TEXT);t.setBackground(CARD);
        t.setRowHeight(40);t.setShowGrid(false);t.setIntercellSpacing(new Dimension(0,0));
        t.setFillsViewportHeight(true);t.setSelectionBackground(new Color(255,239,231));
        JTableHeader h=t.getTableHeader();h.setFont(new Font("Segoe UI",Font.BOLD,12));
        h.setForeground(TEXT);h.setBackground(CARD);h.setPreferredSize(new Dimension(10,44));
        ((DefaultTableCellRenderer)h.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
        DefaultTableCellRenderer center=new DefaultTableCellRenderer();center.setHorizontalAlignment(SwingConstants.CENTER);
        for(int i=0;i<t.getColumnCount()-1;i++)t.getColumnModel().getColumn(i).setCellRenderer(center);
    }

    private static class Contract {
        String id,student,room,semester,start,end,status;
        Contract(String i,String s,String r,String sem,String st,String en,String state){id=i;student=s;room=r;semester=sem;start=st;end=en;status=state;}
    }
    private static class Invoice {
        String id,contract,period,amount,due,status;
        Invoice(String i,String c,String p,String a,String d,String s){id=i;contract=c;period=p;amount=a;due=d;status=s;}
    }
    private interface TableAction { void run(int row,String action); }
    private static class ButtonRenderer extends JPanel implements TableCellRenderer {
        JLabel label=new JLabel();
        ButtonRenderer(){setOpaque(true);setLayout(new FlowLayout(FlowLayout.CENTER,4,7));label.setOpaque(true);label.setBackground(new Color(255,222,215));label.setForeground(TEXT);label.setBorder(new EmptyBorder(3,12,3,12));add(label);}
        public Component getTableCellRendererComponent(JTable table,Object value,boolean selected,boolean focus,int row,int col){
            setBackground(selected?table.getSelectionBackground():CARD);
            label.setText(value==null?"Xem":value.toString());return this;
        }
    }
    private static class ButtonEditor extends AbstractCellEditor implements TableCellEditor {
        JPanel panel=new JPanel(new FlowLayout(FlowLayout.CENTER,4,5));
        JButton view=new JButton("Xem"), edit=new JButton("Chỉnh sửa");
        int row;TableAction action;boolean invoice;
        ButtonEditor(JCheckBox check,TableAction a){
            action=a;panel.setBackground(CARD);style(view);style(edit);panel.add(view);panel.add(edit);
            view.addActionListener(e->{fireEditingStopped();action.run(row,"Xem");});
            edit.addActionListener(e->{fireEditingStopped();action.run(row,"Chỉnh sửa");});
        }
        private void style(JButton b){b.setFont(new Font("Segoe UI",Font.PLAIN,11));b.setForeground(TEXT);b.setBackground(new Color(255,222,215));b.setBorder(new EmptyBorder(4,9,4,9));b.setFocusPainted(false);}
        public Component getTableCellEditorComponent(JTable t,Object v,boolean s,int r,int c){row=r;edit.setVisible(v!=null&&v.toString().contains("Chỉnh sửa"));return panel;}
        public Object getCellEditorValue(){return "";}
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch(Exception ignored) {}
        SwingUtilities.invokeLater(() -> new QuanLyKTXUI().setVisible(true));
    }
}

package code;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// MODULE CÀI ĐẶT BIỂU PHÍ, SỨC CHỨA & QUẢN LÝ TÀI KHOẢN NHÂN SỰ
public class SettingsPanel extends JPanel {
    private static final Color NEN_CHINH = new Color(17, 20, 22);
    private static final Color NEN_CARD = new Color(26, 30, 33);
    private static final Color NEN_INPUT = new Color(34, 39, 43);
    private static final Color NEN_CHON = new Color(53, 60, 66);
    private static final Color VIEN_KE = new Color(50, 58, 63);
    private static final Color CHU_CHINH = new Color(231, 234, 235);
    private static final Color CHU_PHU = new Color(152, 162, 168);
    private static final Color MAU_VANG = new Color(242, 183, 5);
    private static final Color MAU_NUT_XANH = new Color(31, 127, 70);
    private static final Color MAU_XANH_LA = new Color(31, 230, 71);
    private static final Color MAU_XANH_DUONG = new Color(59, 130, 246);
    private static final Color MAU_DO = new Color(220, 53, 69);

    // đồng bộ cài đặt về ParkingFrame, kiểm tra sức chứa trước rồi mới áp giá
    public interface SettingsApplyCallback {
        void onApply(int sucChuaOtoMoi, int sucChuaXeMayMoi, Runnable apDungGia);
    }

    private final SettingsApplyCallback onApply;
    private final UserAccount nguoiDungHienTai;
    private final AccountDAO accountDAO = new AccountDAO();

    // ô nhập biểu phí vé lượt
    private JTextField txtOtoNgay;
    private JTextField txtOtoDem;
    private JTextField txtXeMayNgay;
    private JTextField txtXeMayDem;

    // ô nhập biểu phí vé định kỳ
    private JTextField txtOtoTuan;
    private JTextField txtOtoThang;
    private JTextField txtXeMayTuan;
    private JTextField txtXeMayThang;

    // box chọn sức chứa
    private JSpinner spnSucChuaOto;
    private JSpinner spnSucChuaXeMay;

    // thành phần tab Quản lý tài khoản
    private DefaultTableModel modelTaiKhoan;
    private JTable bangTaiKhoan;
    private JLabel lblTongTaiKhoan;
    private JButton btnKhoaMo;
    private JButton btnDatLaiMK;
    private JButton btnXoaTK;
    private List<UserAccount> dsTaiKhoan = new ArrayList<>();

    public SettingsPanel(int sucChuaOtoBanDau, int sucChuaXeMayBanDau, SettingsApplyCallback onApply) {
        this(sucChuaOtoBanDau, sucChuaXeMayBanDau, null, onApply);
    }

    public SettingsPanel(int sucChuaOtoBanDau, int sucChuaXeMayBanDau,
                         UserAccount nguoiDungHienTai, SettingsApplyCallback onApply) {
        super(new BorderLayout(0, 14));
        this.nguoiDungHienTai = nguoiDungHienTai;
        this.onApply = onApply;

        setBackground(NEN_CHINH);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // 1. Header chung
        add(taoHeader(), BorderLayout.NORTH);

        // 2. Hai tab con: Biểu phí & Sức chứa | Tài khoản nhân sự
        JTabbedPane tabs = new JTabbedPane();
        tabs.putClientProperty("JTabbedPane.style", "showTabSeparators: true");
        tabs.setFont(AppFonts.bodyBold(15f));

        tabs.addTab("BIỂU PHÍ & SỨC CHỨA", taoTabBieuPhiSucChua(sucChuaOtoBanDau, sucChuaXeMayBanDau));
        tabs.addTab("TÀI KHOẢN NHÂN SỰ", taoTabTaiKhoan());

        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 1) {
                napDanhSachTaiKhoan();
            }
        });

        add(tabs, BorderLayout.CENTER);
        napGiaTriHienTai(sucChuaOtoBanDau, sucChuaXeMayBanDau);
        napDanhSachTaiKhoan();
    }

    private JPanel taoHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        header.putClientProperty("FlatLaf.style", "arc: 18; background: #1A1E21");

        JLabel tieuDe = new JLabel("CÀI ĐẶT HỆ THỐNG");
        tieuDe.setFont(AppFonts.display(26f));
        tieuDe.setForeground(CHU_CHINH);

        header.add(tieuDe, BorderLayout.WEST);
        return header;
    }

    // ==================== TAB 1: BIỂU PHÍ & SỨC CHỨA ====================
    private JComponent taoTabBieuPhiSucChua(int sucChuaOtoBanDau, int sucChuaXeMayBanDau) {
        JPanel noiDung = new ScrollableSettingsPanel(new BorderLayout());
        noiDung.setBackground(NEN_CHINH);
        noiDung.setBorder(BorderFactory.createEmptyBorder(14, 2, 16, 2));

        JPanel thanChinh = new JPanel();
        thanChinh.setLayout(new BoxLayout(thanChinh, BoxLayout.Y_AXIS));
        thanChinh.setOpaque(false);

        JPanel cardVeLuot = taoCardVeLuot();
        cardVeLuot.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel cardVeDinhKy = taoCardVeDinhKy();
        cardVeDinhKy.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel cardSucChua = taoCardSucChua(sucChuaOtoBanDau, sucChuaXeMayBanDau);
        cardSucChua.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel thanhNut = taoThanhNutDuoi();
        thanhNut.setAlignmentX(Component.LEFT_ALIGNMENT);

        thanChinh.add(cardVeLuot);
        thanChinh.add(Box.createVerticalStrut(16));
        thanChinh.add(cardVeDinhKy);
        thanChinh.add(Box.createVerticalStrut(16));
        thanChinh.add(cardSucChua);
        thanChinh.add(Box.createVerticalStrut(18));
        thanChinh.add(thanhNut);

        noiDung.add(thanChinh, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(noiDung);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(NEN_CHINH);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        return scroll;
    }

    // ==================== TAB 2: QUẢN LÝ TÀI KHOẢN NHÂN SỰ ====================
    private JPanel taoTabTaiKhoan() {
        JPanel bocNgoai = new JPanel(new BorderLayout());
        bocNgoai.setBackground(NEN_CHINH);
        bocNgoai.setBorder(BorderFactory.createEmptyBorder(14, 2, 4, 2));

        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBorder(BorderFactory.createEmptyBorder(18, 22, 20, 22));
        card.putClientProperty("FlatLaf.style", "arc: 18; background: #1A1E21");

        // 1. Thanh tiêu đề + nút Thêm tài khoản
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, VIEN_KE),
                BorderFactory.createEmptyBorder(0, 0, 12, 0)
        ));

        JPanel cumTrai = new JPanel(new GridLayout(2, 1, 0, 2));
        cumTrai.setOpaque(false);
        JLabel lblTieuDe = new JLabel("DANH SÁCH TÀI KHOẢN");
        lblTieuDe.setFont(AppFonts.display(20f));
        lblTieuDe.setForeground(CHU_CHINH);

        lblTongTaiKhoan = new JLabel("Tổng: 0 tài khoản");
        lblTongTaiKhoan.setFont(AppFonts.body(13f));
        lblTongTaiKhoan.setForeground(CHU_PHU);
        cumTrai.add(lblTieuDe);
        cumTrai.add(lblTongTaiKhoan);

        JButton btnThem = new JButton("+ THÊM TÀI KHOẢN");
        btnThem.setPreferredSize(new Dimension(180, 40));
        btnThem.setBackground(MAU_NUT_XANH);
        btnThem.setForeground(Color.WHITE);
        btnThem.setFont(AppFonts.bodyBold(13f));
        btnThem.setFocusPainted(false);
        btnThem.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnThem.putClientProperty("JButton.buttonType", "roundRect");
        btnThem.addActionListener(e -> xuLyThemTaiKhoan());

        JPanel bocNutThem = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        bocNutThem.setOpaque(false);
        bocNutThem.add(btnThem);

        topBar.add(cumTrai, BorderLayout.WEST);
        topBar.add(bocNutThem, BorderLayout.EAST);

        // 2. Bảng danh sách tài khoản
        String[] cot = {"TÊN ĐĂNG NHẬP", "HỌ TÊN", "VAI TRÒ", "TRẠNG THÁI"};
        modelTaiKhoan = new DefaultTableModel(cot, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        bangTaiKhoan = new JTable(modelTaiKhoan);
        bangTaiKhoan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bangTaiKhoan.setBackground(NEN_CARD);
        bangTaiKhoan.setForeground(CHU_CHINH);
        bangTaiKhoan.setSelectionBackground(NEN_CHON);
        bangTaiKhoan.setSelectionForeground(CHU_CHINH);
        bangTaiKhoan.setRowHeight(46);
        bangTaiKhoan.setFont(AppFonts.body(14f));
        bangTaiKhoan.setShowVerticalLines(false);
        bangTaiKhoan.setShowHorizontalLines(true);
        bangTaiKhoan.setGridColor(new Color(38, 44, 49));
        bangTaiKhoan.setIntercellSpacing(new Dimension(0, 1));
        bangTaiKhoan.setFocusable(false);
        bangTaiKhoan.setFillsViewportHeight(true);
        bangTaiKhoan.putClientProperty("JTable.rowHover", false);
        bangTaiKhoan.putClientProperty("FlatLaf.style", "hoverBackground: null");

        JTableHeader headerBang = bangTaiKhoan.getTableHeader();
        headerBang.setReorderingAllowed(false);
        headerBang.setPreferredSize(new Dimension(0, 38));
        headerBang.putClientProperty("FlatLaf.style", "hoverBackground: null; pressedBackground: null");
        headerBang.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
                lbl.setBackground(NEN_CARD);
                lbl.setForeground(CHU_PHU);
                lbl.setFont(AppFonts.bodyBold(13f));
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, VIEN_KE),
                        BorderFactory.createEmptyBorder(0, 14, 0, 14)
                ));
                return lbl;
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                lbl.setBackground(isSelected ? NEN_CHON : NEN_CARD);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));

                UserAccount tk = (row >= 0 && row < dsTaiKhoan.size()) ? dsTaiKhoan.get(row) : null;
                if (column == 0) {
                    lbl.setFont(AppFonts.bodyBold(14f));
                    lbl.setForeground(isSelected ? MAU_VANG : CHU_CHINH);
                } else if (column == 2 && tk != null) {
                    lbl.setFont(AppFonts.bodyBold(13f));
                    lbl.setForeground(tk.isAdmin() ? MAU_VANG : MAU_XANH_DUONG);
                } else if (column == 3 && tk != null) {
                    lbl.setFont(AppFonts.bodyBold(13f));
                    lbl.setForeground(tk.isHoatDong() ? MAU_XANH_LA : MAU_DO);
                } else {
                    lbl.setFont(AppFonts.body(14f));
                    lbl.setForeground(CHU_CHINH);
                }
                return lbl;
            }
        };
        for (int c = 0; c < bangTaiKhoan.getColumnCount(); c++) {
            bangTaiKhoan.getColumnModel().getColumn(c).setCellRenderer(cellRenderer);
        }

        bangTaiKhoan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                capNhatTrangThaiNutTaiKhoan();
            }
        });

        JScrollPane scrollBang = new JScrollPane(bangTaiKhoan);
        scrollBang.getViewport().setBackground(NEN_CARD);
        scrollBang.setBorder(BorderFactory.createLineBorder(VIEN_KE));

        // 3. Thanh nút thao tác phía dưới bảng
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);
        bottomBar.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        JLabel lblGhiChu = new JLabel("hello");
        lblGhiChu.setFont(AppFonts.body(12f));
        lblGhiChu.setForeground(CHU_PHU);

        JPanel nhomNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        nhomNut.setOpaque(false);

        btnKhoaMo = new JButton("KHÓA / MỞ KHÓA");
        btnKhoaMo.setPreferredSize(new Dimension(175, 42));
        btnKhoaMo.setBackground(NEN_INPUT);
        btnKhoaMo.setForeground(CHU_CHINH);
        btnKhoaMo.setFont(AppFonts.bodyBold(13f));
        btnKhoaMo.setFocusPainted(false);
        btnKhoaMo.setEnabled(false);
        btnKhoaMo.putClientProperty("JButton.buttonType", "roundRect");
        btnKhoaMo.addActionListener(e -> xuLyKhoaMoTaiKhoan());

        btnDatLaiMK = new JButton("ĐẶT LẠI MẬT KHẨU");
        btnDatLaiMK.setPreferredSize(new Dimension(175, 42));
        btnDatLaiMK.setBackground(MAU_VANG);
        btnDatLaiMK.setForeground(new Color(28, 22, 0));
        btnDatLaiMK.setFont(AppFonts.bodyBold(13f));
        btnDatLaiMK.setFocusPainted(false);
        btnDatLaiMK.setEnabled(false);
        btnDatLaiMK.putClientProperty("JButton.buttonType", "roundRect");
        btnDatLaiMK.addActionListener(e -> xuLyDatLaiMatKhau());

        btnXoaTK = new JButton("XÓA TÀI KHOẢN");
        btnXoaTK.setPreferredSize(new Dimension(155, 42));
        btnXoaTK.setBackground(NEN_INPUT);
        btnXoaTK.setForeground(CHU_PHU);
        btnXoaTK.setFont(AppFonts.bodyBold(13f));
        btnXoaTK.setFocusPainted(false);
        btnXoaTK.setEnabled(false);
        btnXoaTK.putClientProperty("JButton.buttonType", "roundRect");
        btnXoaTK.addActionListener(e -> xuLyXoaTaiKhoan());

        nhomNut.add(btnKhoaMo);
        nhomNut.add(btnDatLaiMK);
        nhomNut.add(btnXoaTK);

        nhomNut.add(btnKhoaMo);
        nhomNut.add(btnDatLaiMK);

        bottomBar.add(lblGhiChu, BorderLayout.WEST);
        bottomBar.add(nhomNut, BorderLayout.EAST);

        card.add(topBar, BorderLayout.NORTH);
        card.add(scrollBang, BorderLayout.CENTER);
        card.add(bottomBar, BorderLayout.SOUTH);

        bocNgoai.add(card, BorderLayout.CENTER);
        return bocNgoai;
    }

    private void napDanhSachTaiKhoan() {
        if (modelTaiKhoan == null) return;
        dsTaiKhoan = accountDAO.docTatCaTaiKhoan();
        modelTaiKhoan.setRowCount(0);

        for (UserAccount tk : dsTaiKhoan) {
            boolean laChinhMinh = (nguoiDungHienTai != null && tk.getId() == nguoiDungHienTai.getId());
            String tenDN = tk.getTenDangNhap() + (laChinhMinh ? "  (Bạn)" : "");
            String trangThai = tk.isHoatDong() ? "● Hoạt động" : "● Đã khóa";
            modelTaiKhoan.addRow(new Object[]{
                    tenDN,
                    tk.getHoTen(),
                    tk.getTenVaiTroHienThi(),
                    trangThai
            });
        }
        lblTongTaiKhoan.setText("Tổng: " + dsTaiKhoan.size() + " tài khoản");
        capNhatTrangThaiNutTaiKhoan();
    }

    private void capNhatTrangThaiNutTaiKhoan() {
        int row = bangTaiKhoan.getSelectedRow();
        if (row < 0 || row >= dsTaiKhoan.size()) {
            btnKhoaMo.setEnabled(false);
            btnKhoaMo.setText("KHÓA / MỞ KHÓA");
            btnKhoaMo.setBackground(NEN_INPUT);
            btnKhoaMo.setForeground(CHU_PHU);

            btnDatLaiMK.setEnabled(false);

            btnXoaTK.setEnabled(false);
            btnXoaTK.setBackground(NEN_INPUT);
            btnXoaTK.setForeground(CHU_PHU);
            return;
        }

        UserAccount tk = dsTaiKhoan.get(row);
        boolean khongDuocTacDong = tk.isAdmin()
                || (nguoiDungHienTai != null && tk.getId() == nguoiDungHienTai.getId());

        btnDatLaiMK.setEnabled(true);
        if (khongDuocTacDong) {
            btnKhoaMo.setEnabled(false);
            btnKhoaMo.setText("TÀI KHOẢN QUẢN LÝ");
            btnKhoaMo.setBackground(NEN_INPUT);
            btnKhoaMo.setForeground(CHU_PHU);

            btnXoaTK.setEnabled(false);
            btnXoaTK.setBackground(NEN_INPUT);
            btnXoaTK.setForeground(CHU_PHU);
        } else {
            if (tk.isHoatDong()) {
                btnKhoaMo.setEnabled(true);
                btnKhoaMo.setText("KHÓA TÀI KHOẢN");
                btnKhoaMo.setBackground(new Color(217, 119, 6));
                btnKhoaMo.setForeground(Color.WHITE);
            } else {
                btnKhoaMo.setEnabled(true);
                btnKhoaMo.setText("MỞ KHÓA TÀI KHOẢN");
                btnKhoaMo.setBackground(MAU_NUT_XANH);
                btnKhoaMo.setForeground(Color.WHITE);
            }
            btnXoaTK.setEnabled(true);
            btnXoaTK.setBackground(MAU_DO);
            btnXoaTK.setForeground(Color.WHITE);
        }
    }

    private void xuLyThemTaiKhoan() {
        JTextField txtUser = taoTextField("Lưu ý không có dấu, không cách!!!");
        JTextField txtHoTen = taoTextField("VD: Độ Mixi");
        JPasswordField txtPass = new JPasswordField();
        txtPass.setPreferredSize(new Dimension(280, 40));
        txtPass.putClientProperty("FlatLaf.style", "arc: 12; showRevealButton: true");
        JPasswordField txtPassLai = new JPasswordField();
        txtPassLai.setPreferredSize(new Dimension(280, 40));
        txtPassLai.putClientProperty("FlatLaf.style", "arc: 12; showRevealButton: true");



        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.add(new JLabel("Tên đăng nhập:"));
        form.add(txtUser);
        form.add(new JLabel("Họ và tên:"));
        form.add(txtHoTen);
        form.add(new JLabel("Mật khẩu (tối thiểu 4 ký tự):"));
        form.add(txtPass);
        form.add(new JLabel("Nhập lại mật khẩu:"));
        form.add(txtPassLai);

        int chon = JOptionPane.showConfirmDialog(this, form, "Thêm tài khoản nhân viên mới",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (chon != JOptionPane.OK_OPTION) return;

        String user = txtUser.getText().trim();
        String hoTen = txtHoTen.getText().trim();
        String pass = new String(txtPass.getPassword());
        String passLai = new String(txtPassLai.getPassword());
        String vaiTro = "STAFF";

        if (user.isEmpty() || hoTen.isEmpty() || pass.isEmpty()) {
            ToastNotification.warning(this, "Vui lòng nhập đầy đủ Tên đăng nhập, Họ tên và Mật khẩu!");
            return;
        }
        if (user.contains(" ")) {
            ToastNotification.warning(this, "Tên đăng nhập không được chứa khoảng trắng!");
            return;
        }
        if (pass.length() < 4) {
            ToastNotification.warning(this, "Mật khẩu phải có ít nhất 4 ký tự!");
            return;
        }
        if (!pass.equals(passLai)) {
            ToastNotification.warning(this, "Mật khẩu nhập lại không khớp!");
            return;
        }

        try {
            accountDAO.themTaiKhoan(user, pass, hoTen, vaiTro);
            napDanhSachTaiKhoan();
            ToastNotification.success(this, "Đã tạo tài khoản nhân viên " + user + "!");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể tạo tài khoản", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyKhoaMoTaiKhoan() {
        int row = bangTaiKhoan.getSelectedRow();
        if (row < 0 || row >= dsTaiKhoan.size()) return;
        UserAccount tk = dsTaiKhoan.get(row);

        // Chốt chặn không cho tự khóa tài khoản đang đăng nhập
        if (nguoiDungHienTai != null && tk.getId() == nguoiDungHienTai.getId()) {
            ToastNotification.warning(this, "Không thể tự khóa tài khoản đang đăng nhập!");
            return;
        }

        boolean trangThaiMoi = !tk.isHoatDong();
        String hanhDong = trangThaiMoi ? "mở khóa" : "khóa";
        int chon = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn " + hanhDong + " tài khoản '" + tk.getTenDangNhap() + "' (" + tk.getHoTen() + ")?",
                "Xác nhận " + hanhDong, JOptionPane.YES_NO_OPTION);
        if (chon != JOptionPane.YES_OPTION) return;

        try {
            accountDAO.capNhatTrangThai(tk.getId(), trangThaiMoi);
            napDanhSachTaiKhoan();
            ToastNotification.success(this, "Đã " + hanhDong + " tài khoản " + tk.getTenDangNhap() + "!");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyXoaTaiKhoan() {
        int row = bangTaiKhoan.getSelectedRow();
        if (row < 0 || row >= dsTaiKhoan.size()) return;
        UserAccount tk = dsTaiKhoan.get(row);

        if (tk.isAdmin() || (nguoiDungHienTai != null && tk.getId() == nguoiDungHienTai.getId())) {
            ToastNotification.warning(this, "Không thể xóa tài khoản Quản lý!");
            return;
        }

        int chon = JOptionPane.showConfirmDialog(this,
                "Xóa vĩnh viễn tài khoản nhân viên '" + tk.getTenDangNhap() + "' (" + tk.getHoTen() + ")?\n"
                        + "Thao tác này không thể hoàn tác (chỉ lịch sử giao dịch cũ được giữ lại).",
                "Xác nhận xóa tài khoản",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (chon != JOptionPane.YES_OPTION) return;

        try {
            accountDAO.xoaTaiKhoan(tk.getId());
            napDanhSachTaiKhoan();
            ToastNotification.success(this, "Đã xóa tài khoản " + tk.getTenDangNhap() + "!");
        } catch (IllegalArgumentException ex) {
            ToastNotification.warning(this, ex.getMessage());
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyDatLaiMatKhau() {
        int row = bangTaiKhoan.getSelectedRow();
        if (row < 0 || row >= dsTaiKhoan.size()) return;
        UserAccount tk = dsTaiKhoan.get(row);

        JPasswordField txtMoi = new JPasswordField();
        txtMoi.setPreferredSize(new Dimension(260, 40));
        txtMoi.putClientProperty("FlatLaf.style", "arc: 12; showRevealButton: true");
        JPasswordField txtLai = new JPasswordField();
        txtLai.setPreferredSize(new Dimension(260, 40));
        txtLai.putClientProperty("FlatLaf.style", "arc: 12; showRevealButton: true");

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
        form.add(new JLabel("Mật khẩu mới cho '" + tk.getTenDangNhap() + "' (tối thiểu 4 ký tự):"));
        form.add(txtMoi);
        form.add(new JLabel("Nhập lại mật khẩu mới:"));
        form.add(txtLai);

        int chon = JOptionPane.showConfirmDialog(this, form, "Đặt lại mật khẩu",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (chon != JOptionPane.OK_OPTION) return;

        String mkMoi = new String(txtMoi.getPassword());
        String mkLai = new String(txtLai.getPassword());
        if (mkMoi.length() < 4) {
            ToastNotification.warning(this, "Mật khẩu mới phải có ít nhất 4 ký tự!");
            return;
        }
        if (!mkMoi.equals(mkLai)) {
            ToastNotification.warning(this, "Mật khẩu nhập lại không khớp!");
            return;
        }

        try {
            accountDAO.doiMatKhau(tk.getId(), mkMoi);
            ToastNotification.success(this, "Đã đặt lại mật khẩu cho tài khoản " + tk.getTenDangNhap() + "!");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== CÁC THẺ CÀI ĐẶT BIỂU PHÍ & SỨC CHỨA ====================
    private JPanel taoCardVeLuot() {
        JPanel grid = new JPanel(new GridLayout(2, 2, 20, 14));
        grid.setOpaque(false);

        txtOtoNgay = taoTextField("VD: 20000");
        txtOtoDem = taoTextField("VD: 30000");
        txtXeMayNgay = taoTextField("VD: 3000");
        txtXeMayDem = taoTextField("VD: 8000");

        grid.add(taoNhomInput("Ô TÔ - BAN NGÀY (VNĐ)", txtOtoNgay));
        grid.add(taoNhomInput("Ô TÔ - BAN ĐÊM (VNĐ)", txtOtoDem));
        grid.add(taoNhomInput("XE MÁY - BAN NGÀY (VNĐ)", txtXeMayNgay));
        grid.add(taoNhomInput("XE MÁY - BAN ĐÊM (VNĐ)", txtXeMayDem));

        return bocCard("BIỂU PHÍ VÉ LƯỢT", "Khung giờ ban đêm: 22:00 - 06:00", grid);
    }

    private JPanel taoCardVeDinhKy() {
        JPanel grid = new JPanel(new GridLayout(2, 2, 20, 14));
        grid.setOpaque(false);

        txtOtoTuan = taoTextField("VD: 350000");
        txtOtoThang = taoTextField("VD: 1200000");
        txtXeMayTuan = taoTextField("VD: 30000");
        txtXeMayThang = taoTextField("VD: 100000");

        grid.add(taoNhomInput("Ô TÔ - VÉ TUẦN / 7 NGÀY (VNĐ)", txtOtoTuan));
        grid.add(taoNhomInput("Ô TÔ - VÉ THÁNG / 30 NGÀY (VNĐ)", txtOtoThang));
        grid.add(taoNhomInput("XE MÁY - VÉ TUẦN / 7 NGÀY (VNĐ)", txtXeMayTuan));
        grid.add(taoNhomInput("XE MÁY - VÉ THÁNG / 30 NGÀY (VNĐ)", txtXeMayThang));

        return bocCard("BIỂU PHÍ VÉ ĐỊNH KỲ", grid);
    }

    private JPanel taoCardSucChua(int otoBanDau, int xmBanDau) {
        JPanel grid = new JPanel(new GridLayout(1, 2, 20, 14));
        grid.setOpaque(false);

        spnSucChuaOto = taoSpinner(otoBanDau, 3, 60, 1);
        spnSucChuaXeMay = taoSpinner(xmBanDau, 5, 500, 5);

        grid.add(taoNhomInput("SỐ Ô ĐỖ KHU Ô TÔ (3 - 60 Ô)", spnSucChuaOto));
        grid.add(taoNhomInput("SỨC CHỨA KHU XE MÁY (5 - 500 XE)", spnSucChuaXeMay));

        return bocCard("SỨC CHỨA BÃI ĐỖ XE", grid);
    }

    private JPanel taoThanhNutDuoi() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 6));
        footer.setOpaque(false);

        JButton btnMacDinh = new JButton("KHÔI PHỤC MẶC ĐỊNH");
        btnMacDinh.setPreferredSize(new Dimension(210, 46));
        btnMacDinh.setBackground(NEN_INPUT);
        btnMacDinh.setForeground(CHU_CHINH);
        btnMacDinh.setFont(AppFonts.bodyBold(14f));
        btnMacDinh.setFocusPainted(false);
        btnMacDinh.putClientProperty("JButton.buttonType", "roundRect");
        btnMacDinh.addActionListener(e -> xuLyKhoiPhucMacDinh());

        JButton btnLuu = new JButton("LƯU CÀI ĐẶT");
        btnLuu.setPreferredSize(new Dimension(210, 46));
        btnLuu.setBackground(MAU_NUT_XANH);
        btnLuu.setForeground(Color.WHITE);
        btnLuu.setFont(AppFonts.bodyBold(15f));
        btnLuu.setFocusPainted(false);
        btnLuu.putClientProperty("JButton.buttonType", "roundRect");
        btnLuu.addActionListener(e -> xuLyLuuCaiDat());

        footer.add(btnMacDinh);
        footer.add(btnLuu);
        return footer;
    }

    private void napGiaTriHienTai(int sucChuaOto, int sucChuaXeMay) {
        txtOtoNgay.setText(String.valueOf(Car.getGiaBanNgayCauHinh()));
        txtOtoDem.setText(String.valueOf(Car.getGiaBanDemCauHinh()));
        txtXeMayNgay.setText(String.valueOf(Motorbike.getGiaBanNgayCauHinh()));
        txtXeMayDem.setText(String.valueOf(Motorbike.getGiaBanDemCauHinh()));

        txtOtoTuan.setText(String.valueOf(MonthlyPass.getGiaOtoTuan()));
        txtOtoThang.setText(String.valueOf(MonthlyPass.getGiaOtoThang()));
        txtXeMayTuan.setText(String.valueOf(MonthlyPass.getGiaXeMayTuan()));
        txtXeMayThang.setText(String.valueOf(MonthlyPass.getGiaXeMayThang()));

        spnSucChuaOto.setValue(sucChuaOto);
        spnSucChuaXeMay.setValue(sucChuaXeMay);
    }

    private void xuLyLuuCaiDat() {
        int otoNgay, otoDem, xmNgay, xmDem;
        long otoTuan, otoThang, xmTuan, xmThang;
        try {
            otoNgay = docGiaInt(txtOtoNgay, "Ô tô - Ban ngày");
            otoDem = docGiaInt(txtOtoDem, "Ô tô - Ban đêm");
            xmNgay = docGiaInt(txtXeMayNgay, "Xe máy - Ban ngày");
            xmDem = docGiaInt(txtXeMayDem, "Xe máy - Ban đêm");

            otoTuan = docGiaLong(txtOtoTuan, "Ô tô - Vé tuần");
            otoThang = docGiaLong(txtOtoThang, "Ô tô - Vé tháng");
            xmTuan = docGiaLong(txtXeMayTuan, "Xe máy - Vé tuần");
            xmThang = docGiaLong(txtXeMayThang, "Xe máy - Vé tháng");
        } catch (IllegalArgumentException ex) {
            ToastNotification.warning(this, ex.getMessage());
            return;
        }

        int sucChuaOtoMoi = (Integer) spnSucChuaOto.getValue();
        int sucChuaXeMayMoi = (Integer) spnSucChuaXeMay.getValue();

        Runnable apDungGia = () -> {
            Car.setGiaBanNgay(otoNgay);
            Car.setGiaBanDem(otoDem);
            Motorbike.setGiaBanNgay(xmNgay);
            Motorbike.setGiaBanDem(xmDem);

            MonthlyPass.setGiaOtoTuan(otoTuan);
            MonthlyPass.setGiaOtoThang(otoThang);
            MonthlyPass.setGiaXeMayTuan(xmTuan);
            MonthlyPass.setGiaXeMayThang(xmThang);
        };
        try {
            if (onApply != null) {
                onApply.onApply(sucChuaOtoMoi, sucChuaXeMayMoi, apDungGia);
            } else {
                apDungGia.run();
            }

            JOptionPane.showMessageDialog(this,
                    "Đã lưu và đồng bộ cài đặt mới trên toàn hệ thống!",
                    "Lưu thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Không thể lưu cài đặt", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void xuLyKhoiPhucMacDinh() {
        int chon = JOptionPane.showConfirmDialog(this,
                "Khôi phục toàn bộ biểu phí và sức chứa (12 Ô tô / 50 Xe máy) về mặc định?",
                "Xác nhận khôi phục", JOptionPane.YES_NO_OPTION);
        if (chon != JOptionPane.YES_OPTION) return;

        txtOtoNgay.setText(String.valueOf(Car.GIA_NGAY_MAC_DINH));
        txtOtoDem.setText(String.valueOf(Car.GIA_DEM_MAC_DINH));
        txtXeMayNgay.setText(String.valueOf(Motorbike.GIA_NGAY_MAC_DINH));
        txtXeMayDem.setText(String.valueOf(Motorbike.GIA_DEM_MAC_DINH));

        txtOtoTuan.setText("350000");
        txtOtoThang.setText("1200000");
        txtXeMayTuan.setText("30000");
        txtXeMayThang.setText("100000");

        spnSucChuaOto.setValue(12);
        spnSucChuaXeMay.setValue(50);

        xuLyLuuCaiDat();
    }

    private int docGiaInt(JTextField tf, String tenTruong) {
        long val = docGiaLong(tf, tenTruong);
        if (val > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Giá trị '" + tenTruong + "' quá lớn!");
        }
        return (int) val;
    }

    private long docGiaLong(JTextField tf, String tenTruong) {
        String raw = tf.getText().trim().replaceAll("[.,\\s]", "");
        if (raw.isEmpty()) {
            throw new IllegalArgumentException("Không được để trống mục '" + tenTruong + "'!");
        }
        try {
            long val = Long.parseLong(raw);
            if (val < 0) {
                throw new IllegalArgumentException("Mục '" + tenTruong + "' không được là số âm!");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Mục '" + tenTruong + "' phải là số nguyên hợp lệ!");
        }
    }

    // ui phụ trợ
    private JPanel bocCard(String tieuDe, JPanel noiDung) {
        return bocCard(tieuDe, null, noiDung);
    }

    private JPanel bocCard(String tieuDe, String ghiChuPhai, JPanel noiDung) {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBorder(BorderFactory.createEmptyBorder(18, 22, 20, 22));
        card.putClientProperty("FlatLaf.style", "arc: 18; background: #1A1E21");

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, VIEN_KE),
                BorderFactory.createEmptyBorder(0, 0, 10, 0)
        ));

        JLabel lbl = new JLabel(tieuDe);
        lbl.setFont(AppFonts.display(20f));
        lbl.setForeground(CHU_CHINH);
        head.add(lbl, BorderLayout.WEST);

        if (ghiChuPhai != null && !ghiChuPhai.isEmpty()) {
            JLabel lblGhiChu = new JLabel(ghiChuPhai);
            lblGhiChu.setFont(AppFonts.bodyBold(12f));
            lblGhiChu.setForeground(MAU_VANG);
            head.add(lblGhiChu, BorderLayout.EAST);
        }

        card.add(head, BorderLayout.NORTH);
        card.add(noiDung, BorderLayout.CENTER);
        return card;
    }

    private JTextField taoTextField(String placeholder) {
        JTextField tf = new JTextField();
        tf.setPreferredSize(new Dimension(0, 44));
        tf.setFont(AppFonts.body(15f));
        tf.setBackground(NEN_INPUT);
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.putClientProperty("FlatLaf.style", "arc: 12");
        tf.putClientProperty("JTextField.placeholderText", placeholder);
        return tf;
    }

    private JSpinner taoSpinner(int giaTri, int min, int max, int buoc) {
        JSpinner sp = new JSpinner(new SpinnerNumberModel(giaTri, min, max, buoc));
        sp.setPreferredSize(new Dimension(0, 44));
        sp.setFont(AppFonts.bodyBold(15f));
        sp.putClientProperty("FlatLaf.style", "arc: 12");
        JComponent editor = sp.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JFormattedTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setBackground(NEN_INPUT);
            tf.setForeground(Color.WHITE);
            tf.setCaretColor(Color.WHITE);
            tf.setHorizontalAlignment(SwingConstants.LEFT);
        }
        return sp;
    }

    private JPanel taoNhomInput(String tieuDe, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        JLabel lbl = new JLabel(tieuDe);
        lbl.setFont(AppFonts.bodyBold(12f));
        lbl.setForeground(CHU_PHU);
        p.add(lbl, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private static class ScrollableSettingsPanel extends JPanel implements Scrollable {
        public ScrollableSettingsPanel(LayoutManager layout) { super(layout); }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 20; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return Math.max(20, r.height - 20); }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }
}
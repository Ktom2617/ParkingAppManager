package code;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MonthlyPassPanel extends JPanel {
    private static final Color NEN_CHINH = new Color(17, 20, 22);
    private static final Color NEN_CARD = new Color(26, 30, 33);
    private static final Color NEN_INPUT = new Color(34, 39, 43);
    private static final Color NEN_KHOA = new Color(22, 26, 29);
    private static final Color NEN_CHON = new Color(53, 60, 66);
    private static final Color NEN_HOVER = new Color(43, 50, 56);
    private static final Color VIEN_KE = new Color(50, 58, 63);
    private static final Color CHU_CHINH = new Color(231, 234, 235);
    private static final Color CHU_PHU = new Color(152, 162, 168);
    private static final Color MAU_VANG = new Color(242, 183, 5);
    private static final Color MAU_XANH_LA = new Color(31, 230, 71);
    private static final Color MAU_NUT_XANH = new Color(31, 127, 70);
    private static final Color MAU_DO = new Color(220, 53, 69);
    private static final DateTimeFormatter DF_NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Map<MonthlyPass, JPanel> theTheoVe = new LinkedHashMap<>();
    private final ParkingManager quanLy;
    private final Runnable onDuLieuThayDoi;
    private MonthlyPass veDangChon = null;

    //khung trái dùng cardLayout để lật giữa đk và chi tiết
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel vungTrai = new JPanel(cardLayout);

    //thành phần form đăng ký
    private JLabel lblMaVeDuKien;
    private JTextField txtBienSoDK;
    private JComboBox<String> cboLoaiXeDK;
    private JTextField txtChuXeDK;
    private JTextField txtSdtDK;
    private JComboBox<String> cboLoaiVeDK;
    private JLabel lblPhiDK;

    //thành phần chi tiết/chỉnh sửa
    private JLabel lblTieuDeCT;
    private JLabel lblTrangThaiCT;
    private JTextField txtMaVeCT;
    private JTextField txtBienSoCT;
    private JTextField txtLoaiXeCT;
    private JTextField txtLoaiVeCT;
    private JTextField txtNgayDKCT;
    private JTextField txtNgayHHCT;
    private JTextField txtChuXeCT;
    private JTextField txtSdtCT;
    private JButton btnGiaHan;

    //thành phần khung phải (danh sách + search)
    private JPanel khungDanhSach;
    private JLabel lblDemTongVe;
    private JTextField txtTimKiem;
    private JLabel lblKetQuaTim;
    private String tuKhoaCu = "";
    private final List<MonthlyPass> ketQuaTim = new ArrayList<>();
    private int viTriTim = 0;

    public MonthlyPassPanel(ParkingManager quanLy, Runnable onDuLieuThayDoi) {
        super(new BorderLayout());
        this.quanLy = quanLy;
        this.onDuLieuThayDoi = onDuLieuThayDoi;

        setBackground(NEN_CHINH);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        //2 màn hình cho khung trái
        vungTrai.setOpaque(false);
        vungTrai.add(taoManHinhDangKy(), "DANG_KY");
        vungTrai.add(taoManHinhChiTiet(), "CHI_TIET");
        vungTrai.setMinimumSize(new Dimension(380, 0));

        JPanel vungPhai = taoKhungDanhSachPhai();
        vungPhai.setMinimumSize(new Dimension(260, 0));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, vungTrai, vungPhai);
        split.setResizeWeight(0.65);
        split.setDividerSize(12);
        split.setBorder(null);
        split.setOpaque(false);
        split.setContinuousLayout(true);

        //set trc tỉ lệ 65/35 lần đầu
        final boolean[] daDatTyLeChia = {false};
        split.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                if (!daDatTyLeChia[0] && split.getWidth() > 0) {
                    daDatTyLeChia[0] = true;
                    SwingUtilities.invokeLater(() -> split.setDividerLocation(0.95));
                }
            }
        });

        add(split, BorderLayout.CENTER);
        capNhatDanhSachPhai();
    }

    //TRÁI: form đăng ký
    private JPanel taoManHinhDangKy() {
        JPanel container = new JPanel(new BorderLayout(0, 18));
        container.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        container.putClientProperty("FlatLaf.style", "arc: 18; background: #1A1E21");

        //header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, VIEN_KE),
                BorderFactory.createEmptyBorder(0, 0, 14, 0)
        ));

        JPanel cumTieuDe = new JPanel(new GridLayout(2, 1, 0, 4));
        cumTieuDe.setOpaque(false);
        JLabel tieuDe = new JLabel("ĐĂNG KÝ VÉ ĐỊNH KỲ");
        tieuDe.setFont(AppFonts.display(26f));
        tieuDe.setForeground(CHU_CHINH);
        JLabel moTa = new JLabel("Điền thông tin xe và chủ sở hữu để phát hành vé tháng hoặc vé tuần.");
        moTa.setFont(AppFonts.body(13f));
        moTa.setForeground(CHU_PHU);
        cumTieuDe.add(tieuDe);
        cumTieuDe.add(moTa);

        lblMaVeDuKien = new JLabel("MÃ VÉ: " + quanLy.xemTruocMaVeDinhKyTiepTheo());
        lblMaVeDuKien.setFont(AppFonts.bodyBold(14f));
        lblMaVeDuKien.setForeground(MAU_VANG);
        lblMaVeDuKien.setVerticalAlignment(SwingConstants.TOP);

        header.add(cumTieuDe, BorderLayout.WEST);
        header.add(lblMaVeDuKien, BorderLayout.EAST);

        //form nhập liệu
        JPanel formGrid = new JPanel(new GridLayout(3, 2, 20, 18));
        formGrid.setOpaque(false);

        txtBienSoDK = taoTextField("VD: 36A-03667", true);
        cboLoaiXeDK = taoComboBox(new String[]{"Xe máy", "Ô tô"});
        txtChuXeDK = taoTextField("VD: Lionel Messi", true);
        txtSdtDK = taoTextField("VD: 0912345678", true);
        cboLoaiVeDK = taoComboBox(new String[]{"Vé tháng", "Vé tuần"});

        //hiện thị biểu phí
        lblPhiDK = new JLabel();
        lblPhiDK.setFont(AppFonts.display(30f));
        lblPhiDK.setForeground(MAU_VANG);
        JPanel khungPhi = new JPanel(new BorderLayout(0, 6));
        khungPhi.setOpaque(false);
        JLabel nhanPhi = new JLabel("PHÍ ĐĂNG KÝ");
        nhanPhi.setFont(AppFonts.bodyBold(13f));
        nhanPhi.setForeground(CHU_PHU);
        khungPhi.add(nhanPhi, BorderLayout.NORTH);
        khungPhi.add(lblPhiDK, BorderLayout.CENTER);

        formGrid.add(taoNhomInput("BIỂN SỐ XE *", txtBienSoDK));
        formGrid.add(taoNhomInput("LOẠI XE *", cboLoaiXeDK));
        formGrid.add(taoNhomInput("CHỦ XE *", txtChuXeDK));
        formGrid.add(taoNhomInput("SỐ ĐIỆN THOẠI *", txtSdtDK));
        formGrid.add(taoNhomInput("LOẠI VÉ *", cboLoaiVeDK));
        formGrid.add(khungPhi);

        Runnable capNhatGiaHienThi = () -> {
            long gia = MonthlyPass.tinhGiaVe(
                    (String) cboLoaiXeDK.getSelectedItem(),
                    (String) cboLoaiVeDK.getSelectedItem()
            );
            lblPhiDK.setText(dinhDangTien(gia));
        };
        cboLoaiXeDK.addActionListener(e -> capNhatGiaHienThi.run());
        cboLoaiVeDK.addActionListener(e -> capNhatGiaHienThi.run());
        capNhatGiaHienThi.run();

        JPanel bocForm = new JPanel(new BorderLayout());
        bocForm.setOpaque(false);
        bocForm.add(formGrid, BorderLayout.NORTH);

        //nút đky
        JButton btnDangKy = new JButton("ĐĂNG KÝ");
        btnDangKy.setPreferredSize(new Dimension(200, 46));
        btnDangKy.setBackground(MAU_NUT_XANH);
        btnDangKy.setForeground(Color.WHITE);
        btnDangKy.setFont(AppFonts.bodyBold(15f));
        btnDangKy.setFocusPainted(false);
        btnDangKy.putClientProperty("JButton.buttonType", "roundRect");
        btnDangKy.addActionListener(e -> xuLyDangKy());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, VIEN_KE));
        footer.add(btnDangKy);

        container.add(header, BorderLayout.NORTH);
        container.add(bocForm, BorderLayout.CENTER);
        container.add(footer, BorderLayout.SOUTH);
        return container;
    }

    //TRÁI2: chi tiết và chỉnh sửa
    private JPanel taoManHinhChiTiet() {
        JPanel container = new JPanel(new BorderLayout(0, 18));
        container.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        container.putClientProperty("FlatLaf.style", "arc: 18; background: #1A1E21");

        //header: bên trái là tiêu đề + trạng thái, rìa phải trên là nút X
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, VIEN_KE),
                BorderFactory.createEmptyBorder(0, 0, 14, 0)
        ));

        JPanel cumTrai = new JPanel(new GridLayout(2, 1, 0, 4));
        cumTrai.setOpaque(false);
        lblTieuDeCT = new JLabel("CHI TIẾT VÉ");
        lblTieuDeCT.setFont(AppFonts.display(26f));
        lblTieuDeCT.setForeground(CHU_CHINH);

        lblTrangThaiCT = new JLabel("ĐANG HOẠT ĐỘNG");
        lblTrangThaiCT.setFont(AppFonts.bodyBold(13f));
        cumTrai.add(lblTieuDeCT);
        cumTrai.add(lblTrangThaiCT);

        JButton btnDong = new JButton("X");
        btnDong.setFont(AppFonts.bodyBold(18f));
        btnDong.setForeground(CHU_PHU);
        btnDong.setBackground(NEN_INPUT);
        btnDong.setPreferredSize(new Dimension(40, 40));
        btnDong.setFocusPainted(false);
        btnDong.setToolTipText("Đóng và quay về Đăng ký");
        btnDong.putClientProperty("JButton.buttonType", "roundRect");
        btnDong.addActionListener(e -> dongManChiTiet());

        JPanel bocNutX = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bocNutX.setOpaque(false);
        bocNutX.add(btnDong);

        header.add(cumTrai, BorderLayout.CENTER);
        header.add(bocNutX, BorderLayout.EAST);

        //các trường thông tin (2 cột x 4 hàng)
        JPanel formGrid = new JPanel(new GridLayout(4, 2, 20, 16));
        formGrid.setOpaque(false);

        //các trường final (ko sửa)
        txtMaVeCT = taoTextField("", false);
        txtBienSoCT = taoTextField("", false);
        txtBienSoCT.setFont(AppFonts.BienSo(20f));
        txtLoaiXeCT = taoTextField("", false);
        txtLoaiVeCT = taoTextField("", false);
        txtNgayDKCT = taoTextField("", false);
        txtNgayHHCT = taoTextField("", false);

        //các trường cho phép chỉnh sửa
        txtChuXeCT = taoTextField("Nhập tên chủ xe...", true);
        txtSdtCT = taoTextField("Nhập số điện thoại...", true);

        formGrid.add(taoNhomInput("MÃ VÉ (ĐÃ KHÓA)", txtMaVeCT));
        formGrid.add(taoNhomInput("BIỂN SỐ XE (ĐÃ KHÓA)", txtBienSoCT));
        formGrid.add(taoNhomInput("LOẠI XE (ĐÃ KHÓA)", txtLoaiXeCT));
        formGrid.add(taoNhomInput("LOẠI VÉ (ĐÃ KHÓA)", txtLoaiVeCT));
        formGrid.add(taoNhomInput("NGÀY ĐĂNG KÝ (ĐÃ KHÓA)", txtNgayDKCT));
        formGrid.add(taoNhomInput("NGÀY HẾT HẠN", txtNgayHHCT));
        formGrid.add(taoNhomInput("CHỦ XE (CÓ THỂ SỬA)", txtChuXeCT));
        formGrid.add(taoNhomInput("SỐ ĐIỆN THOẠI (CÓ THỂ SỬA)", txtSdtCT));

        JPanel bocForm = new JPanel(new BorderLayout());
        bocForm.setOpaque(false);
        bocForm.add(formGrid, BorderLayout.NORTH);

        //2 nút lưu và gia hạn ở góc dưới giữa panel to (+ thêm nút xuất vé PDF)
        JButton btnLuu = new JButton("LƯU THAY ĐỔI");
        btnLuu.setPreferredSize(new Dimension(150, 46));
        btnLuu.setBackground(MAU_NUT_XANH);
        btnLuu.setForeground(Color.WHITE);
        btnLuu.setFont(AppFonts.bodyBold(14f));
        btnLuu.setFocusPainted(false);
        btnLuu.putClientProperty("JButton.buttonType", "roundRect");
        btnLuu.addActionListener(e -> xuLyLuuChinhSua());

        btnGiaHan = new JButton("GIA HẠN");
        btnGiaHan.setPreferredSize(new Dimension(168, 46));
        btnGiaHan.setBackground(MAU_VANG);
        btnGiaHan.setForeground(new Color(28, 22, 0));
        btnGiaHan.setFont(AppFonts.bodyBold(14f));
        btnGiaHan.setFocusPainted(false);
        btnGiaHan.putClientProperty("JButton.buttonType", "roundRect");
        btnGiaHan.addActionListener(e -> xuLyGiaHan());

        JButton btnXuatPdf = new JButton("XUẤT VÉ PDF");
        btnXuatPdf.setPreferredSize(new Dimension(145, 46));
        btnXuatPdf.setBackground(new Color(59, 130, 246));
        btnXuatPdf.setForeground(Color.WHITE);
        btnXuatPdf.setFont(AppFonts.bodyBold(14f));
        btnXuatPdf.setFocusPainted(false);
        btnXuatPdf.putClientProperty("JButton.buttonType", "roundRect");
        btnXuatPdf.addActionListener(e -> {
            if (veDangChon != null) {
                MonthlyPassTicketExporter.hienThiXemTruoc(this, veDangChon);
            }
        });

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, VIEN_KE));
        footer.add(btnLuu);
        footer.add(btnGiaHan);
        footer.add(btnXuatPdf);

        container.add(header, BorderLayout.NORTH);
        container.add(bocForm, BorderLayout.CENTER);
        container.add(footer, BorderLayout.SOUTH);
        return container;
    }

    //PHẢI: danh sách + search
    private JPanel taoKhungDanhSachPhai() {
        JPanel panelPhai = new JPanel(new BorderLayout(0, 12));
        panelPhai.setBorder(BorderFactory.createEmptyBorder(20, 16, 16, 16));
        panelPhai.putClientProperty("FlatLaf.style", "arc: 18; background: #1A1E21");

        // hader danh sách
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, VIEN_KE),
                BorderFactory.createEmptyBorder(0, 0, 12, 0)
        ));
        JLabel tieuDe = new JLabel("DANH SÁCH VÉ ĐỊNH KỲ");
        tieuDe.setFont(AppFonts.display(22f));
        tieuDe.setForeground(CHU_CHINH);

        lblDemTongVe = new JLabel("0 hoạt động");
        lblDemTongVe.setFont(AppFonts.bodyBold(12f));
        lblDemTongVe.setForeground(MAU_XANH_LA);

        header.add(tieuDe, BorderLayout.WEST);
        header.add(lblDemTongVe, BorderLayout.EAST);

        //vùng cuộn chứa 2 cụm: Đang hoạt động -> Đã hết hạn
        khungDanhSach = new JPanel();
        khungDanhSach.setLayout(new BoxLayout(khungDanhSach, BoxLayout.Y_AXIS));
        khungDanhSach.setOpaque(false);

        JPanel bocCuon = new ScrollableListPanel(new BorderLayout());
        bocCuon.setBackground(NEN_CARD);
        bocCuon.add(khungDanhSach, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(bocCuon);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(NEN_CARD);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);

        //ô Search đặt cố định ở dưới đáy
        txtTimKiem = new JTextField();
        txtTimKiem.setPreferredSize(new Dimension(0, 40));
        txtTimKiem.setBackground(NEN_INPUT);
        txtTimKiem.setForeground(Color.WHITE);
        txtTimKiem.setCaretColor(Color.WHITE);
        txtTimKiem.setFont(AppFonts.body(14f));
        txtTimKiem.putClientProperty("JTextField.placeholderText", "Tìm biển số, mã vé, chủ xe...");
        txtTimKiem.putClientProperty("JTextField.showClearButton", true);
        txtTimKiem.putClientProperty("FlatLaf.style", "arc: 12");

        lblKetQuaTim = new JLabel(" ");
        lblKetQuaTim.setFont(AppFonts.body(12f));
        lblKetQuaTim.setForeground(CHU_PHU);

        JPanel khuTimKiem = new JPanel(new BorderLayout(0, 6));
        khuTimKiem.setOpaque(false);
        khuTimKiem.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, VIEN_KE),
                BorderFactory.createEmptyBorder(12, 0, 0, 0)
        ));
        khuTimKiem.add(lblKetQuaTim, BorderLayout.NORTH);
        khuTimKiem.add(txtTimKiem, BorderLayout.CENTER);

        ganSuKienTimKiem();

        panelPhai.add(header, BorderLayout.NORTH);
        panelPhai.add(scroll, BorderLayout.CENTER);
        panelPhai.add(khuTimKiem, BorderLayout.SOUTH);
        return panelPhai;
    }

    //xử lý đăng ký
    private void xuLyDangKy() {
        String bienSo = txtBienSoDK.getText().trim().toUpperCase();
        String chuXe = txtChuXeDK.getText().trim();
        String sdt = txtSdtDK.getText().trim();
        String loaiXe = (String) cboLoaiXeDK.getSelectedItem();
        String loaiVe = (String) cboLoaiVeDK.getSelectedItem();

        if (bienSo.isEmpty() || chuXe.isEmpty() || sdt.isEmpty()) {
            ToastNotification.warning(this, "Vui lòng nhập đầy đủ Biển số, Chủ xe và Số điện thoại!");
            return;
        }

        try {
            //đẩy sang ParkingManager để kiểm tra trùng, lưu vé và cộng doanh thu chung
            MonthlyPass veMoi = quanLy.dangKyVeDinhKy(bienSo, loaiXe, chuXe, sdt, loaiVe);

            //xóa trắng form đăng ký
            txtBienSoDK.setText("");
            txtChuXeDK.setText("");
            txtSdtDK.setText("");
            lblMaVeDuKien.setText("MÃ VÉ: " + quanLy.xemTruocMaVeDinhKyTiepTheo());

            tuKhoaCu = "";
            capNhatDanhSachPhai();
            if (onDuLieuThayDoi != null) onDuLieuThayDoi.run(); //báo ParkingFrame cập nhật lại UI

//            JOptionPane.showMessageDialog(this,
//                    "Đăng ký thành công!\nMã vé: " + veMoi.getMaVe()
//                            + "\nBiển số: " + veMoi.getBienSo()
//                            + "\nHạn sử dụng: " + veMoi.getNgayHetHan().format(DF_NGAY)
//                            + "\nPhí đã thu: " + dinhDangTien(veMoi.getPhiDaThu()),
//                    "Đăng ký vé thành công", JOptionPane.INFORMATION_MESSAGE);

            //mở thẳng cửa sổ xem trước thẻ vé PDF
            MonthlyPassTicketExporter.hienThiXemTruoc(this, veMoi);
            ToastNotification.success(this, "Đã phát hành " + veMoi.getMaVe() + " cho xe " + veMoi.getBienSo());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Trùng biển số", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void moManChiTiet(MonthlyPass ve) {
        veDangChon = ve;
        lblTieuDeCT.setText(ve.getMaVe() + " - " + ve.getLoaiVe().toUpperCase());
        capNhatNhanTrangThai(ve);

        txtMaVeCT.setText(ve.getMaVe());
        txtBienSoCT.setText(ve.getBienSo());
        txtLoaiXeCT.setText(ve.getLoaiXe());
        txtLoaiVeCT.setText(ve.getLoaiVe());
        txtNgayDKCT.setText(ve.getNgayDangKy().format(DF_NGAY));
        txtNgayHHCT.setText(ve.getNgayHetHan().format(DF_NGAY));
        txtChuXeCT.setText(ve.getChuXe());
        txtSdtCT.setText(ve.getSoDienThoai());

        String textGiaHan = "Vé tháng".equals(ve.getLoaiVe()) ? "GIA HẠN (+30 NGÀY)" : "GIA HẠN (+7 NGÀY)";
        btnGiaHan.setText(textGiaHan);

        cardLayout.show(vungTrai, "CHI_TIET");
        capNhatVienTheDangChon();
    }

    private void dongManChiTiet() {
        veDangChon = null;
        cardLayout.show(vungTrai, "DANG_KY");
        capNhatVienTheDangChon();
    }

    private void xuLyLuuChinhSua() {
        if (veDangChon == null) return;
        String chuMoi = txtChuXeCT.getText().trim();
        String sdtMoi = txtSdtCT.getText().trim();

        if (chuMoi.isEmpty() || sdtMoi.isEmpty()) {
            ToastNotification.warning(this, "Tên chủ xe và Số điện thoại không được để trống!");
            return;
        }

        veDangChon.setChuXe(chuMoi);
        veDangChon.setSoDienThoai(sdtMoi);
        quanLy.capNhatThongTinVeDinhKy(veDangChon);
        tuKhoaCu = "";
        capNhatDanhSachPhai();
        if (onDuLieuThayDoi != null) onDuLieuThayDoi.run(); // đồng bộ tên chủ xe sang bãi đỗ
        JOptionPane.showMessageDialog(this, "Đã lưu thay đổi thông tin vé " + veDangChon.getMaVe() + "!");
    }

    private void xuLyGiaHan() {
        if (veDangChon == null) return;
        long phi = MonthlyPass.tinhGiaVe(veDangChon.getLoaiXe(), veDangChon.getLoaiVe());
        String chuKy = "Vé tháng".equals(veDangChon.getLoaiVe()) ? "30 ngày" : "7 ngày";

        int chon = JOptionPane.showConfirmDialog(this,
                "Xác nhận gia hạn thêm " + chuKy + " cho vé " + veDangChon.getMaVe()
                        + " (" + veDangChon.getBienSo() + ")?\nPhí gia hạn: " + dinhDangTien(phi),
                "Xác nhận gia hạn", JOptionPane.YES_NO_OPTION);
        if (chon != JOptionPane.YES_OPTION) return;
        else{if (onDuLieuThayDoi != null) onDuLieuThayDoi.run(); // đồng bộ tên chủ xe sang bãi đỗ
            ToastNotification.success(this, "Đã lưu thay đổi thông tin vé " + veDangChon.getMaVe() + "!");}

        try {
            quanLy.giaHanVeDinhKy(veDangChon); // gọi qua ParkingManager để cộng doanh thu và đồng bộ xe đang gửi
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể gia hạn", JOptionPane.WARNING_MESSAGE);
            return;
        }
        tuKhoaCu = "";
        capNhatDanhSachPhai();
        moManChiTiet(veDangChon);
        if (onDuLieuThayDoi != null) onDuLieuThayDoi.run(); // cập nhật lại Dashboard và Bãi đỗ
        ToastNotification.success(this, "Gia hạn " + veDangChon.getMaVe() + " thành công! Hạn mới: " + veDangChon.getNgayHetHan().format(DF_NGAY));
    }

    // tạo list thẻ và tìm kiếm
    private void capNhatDanhSachPhai() {
        khungDanhSach.removeAll();
        theTheoVe.clear();

        List<MonthlyPass> dsHoatDong = new ArrayList<>();
        List<MonthlyPass> dsHetHan = new ArrayList<>();
        for (MonthlyPass ve : quanLy.getDanhSachVeDinhKy()){
            if (ve.isConHieuLuc()) dsHoatDong.add(ve);
            else dsHetHan.add(ve);
        }

        lblDemTongVe.setText(dsHoatDong.size() + " hoạt động");

        //cụm 1: Đang hoạt động
        khungDanhSach.add(taoTieuDeCum("ĐANG HOẠT ĐỘNG (" + dsHoatDong.size() + ")", MAU_XANH_LA));
        khungDanhSach.add(Box.createVerticalStrut(8));
        if (dsHoatDong.isEmpty()) {
            khungDanhSach.add(taoDongTrong("Chưa có vé nào đang hoạt động"));
        } else {
            for (MonthlyPass ve : dsHoatDong) {
                JPanel card = taoTheVe(ve);
                theTheoVe.put(ve, card);
                khungDanhSach.add(card);
                khungDanhSach.add(Box.createVerticalStrut(8));
            }
        }

        //cụm 2: Đã hết hạn + lịch sử
        khungDanhSach.add(Box.createVerticalStrut(12));
        khungDanhSach.add(taoTieuDeCum("ĐÃ HẾT HẠN - LỊCH SỬ (" + dsHetHan.size() + ")", MAU_DO));
        khungDanhSach.add(Box.createVerticalStrut(8));
        if (dsHetHan.isEmpty()) {
            khungDanhSach.add(taoDongTrong("Chưa có vé hết hạn"));
        } else {
            for (MonthlyPass ve : dsHetHan) {
                JPanel card = taoTheVe(ve);
                theTheoVe.put(ve, card);
                khungDanhSach.add(card);
                khungDanhSach.add(Box.createVerticalStrut(8));
            }
        }

        capNhatVienTheDangChon();
        khungDanhSach.revalidate();
        khungDanhSach.repaint();
    }

    private JPanel taoTheVe(MonthlyPass ve) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setBackground(NEN_INPUT);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        //Dòng 1: icon + biển số + mã vé
        JPanel dongTren = new JPanel(new BorderLayout());
        dongTren.setOpaque(false);

        JPanel cumXe = new JPanel();
        cumXe.setLayout(new BoxLayout(cumXe, BoxLayout.X_AXIS));
        cumXe.setOpaque(false);

        JLabel lblIcon = new JLabel(new VehicleIcon("Ô tô".equals(ve.getLoaiXe())));
        lblIcon.setAlignmentY(Component.CENTER_ALIGNMENT);

        JComponent bienSoBadge = taoBienSoBadge(ve.getBienSo());
        bienSoBadge.setAlignmentY(Component.CENTER_ALIGNMENT);

        cumXe.add(lblIcon);
        cumXe.add(Box.createHorizontalStrut(8));
        cumXe.add(bienSoBadge);

        JLabel lblMa = new JLabel(ve.getMaVe());
        lblMa.setFont(AppFonts.bodyBold(12f));
        lblMa.setForeground(CHU_PHU);

        dongTren.add(cumXe, BorderLayout.WEST);
        dongTren.add(lblMa, BorderLayout.EAST);

        //Dòng 2: Tên chủ xe + trạng thái
        JPanel dongDuoi = new JPanel(new BorderLayout());
        dongDuoi.setOpaque(false);

        JLabel lblChu = new JLabel(ve.getChuXe());
        lblChu.setFont(AppFonts.body(13f));
        lblChu.setForeground(CHU_PHU);

        JLabel lblHan = new JLabel(chuoiTrangThaiNgan(ve));
        lblHan.setFont(AppFonts.bodyBold(12f));
        lblHan.setForeground(mauTrangThai(ve.getTrangThai()));

        dongDuoi.add(lblChu, BorderLayout.WEST);
        dongDuoi.add(lblHan, BorderLayout.EAST);

        card.add(dongTren, BorderLayout.NORTH);
        card.add(dongDuoi, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                moManChiTiet(ve);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (ve != veDangChon) {
                    card.setBackground(NEN_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (ve != veDangChon) {
                    card.setBackground(NEN_INPUT);
                }
            }
        });
        return card;
    }

    private JComponent taoBienSoBadge(String bienSo) {
        String text = bienSo.toUpperCase();
        Font fontBS = AppFonts.BienSo(18f);

        JPanel badge = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth() - 2;
                int h = getHeight() - 2;

                g2.setColor(new Color(248, 248, 243));
                g2.fillRoundRect(1, 1, w, h, 4, 4);
                g2.setColor(new Color(17, 20, 22));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, w, h, 4, 4);

                g2.setFont(fontBS);
                FontMetrics fm = g2.getFontMetrics();
                int xChu = (getWidth() - fm.stringWidth(text)) / 2;
                int yChu = (getHeight() - fm.getHeight()) / 2 + fm.getAscent() + 3;
                g2.drawString(text, xChu, yChu);
                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                FontMetrics fm = getFontMetrics(fontBS);
                return new Dimension(fm.stringWidth(text) + 16, 26);
            }

            @Override
            public Dimension getMaximumSize() {
                return getPreferredSize();
            }
        };
        badge.setOpaque(false);
        return badge;
    }

    private void capNhatVienTheDangChon() {
        for (Map.Entry<MonthlyPass, JPanel> entry : theTheoVe.entrySet()) {
            boolean dangChon = (entry.getKey() == veDangChon);
            JPanel card = entry.getValue();
            card.setBackground(dangChon ? NEN_CHON : NEN_INPUT);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(dangChon ? MAU_VANG : VIEN_KE, dangChon ? 2 : 1),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)
            ));
        }
    }

    private void ganSuKienTimKiem() {
        txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
            private void reset() {
                if (!txtTimKiem.getText().trim().toLowerCase().equals(tuKhoaCu)) {
                    lblKetQuaTim.setText(" ");
                }
            }
            @Override public void insertUpdate(DocumentEvent e) { reset(); }
            @Override public void removeUpdate(DocumentEvent e) { reset(); }
            @Override public void changedUpdate(DocumentEvent e) { reset(); }
        });
//tìm kiếm
        txtTimKiem.addActionListener(e -> {
            String tuKhoa = txtTimKiem.getText().trim().toLowerCase();
            if (tuKhoa.isEmpty()) {
                tuKhoaCu = "";
                ketQuaTim.clear();
                lblKetQuaTim.setText(" ");
                return;
            }

            if (!tuKhoa.equals(tuKhoaCu)) {
                tuKhoaCu = tuKhoa;
                ketQuaTim.clear();
                viTriTim = 0;

                //scan tìm kiếm thẻ
                for (MonthlyPass ve : theTheoVe.keySet()) {
                    boolean khop = ve.getBienSo().toLowerCase().contains(tuKhoa)
                            || ve.getMaVe().toLowerCase().contains(tuKhoa)
                            || ve.getChuXe().toLowerCase().contains(tuKhoa)
                            || ve.getSoDienThoai().contains(tuKhoa);
                    if (khop) ketQuaTim.add(ve);
                }
            }

            int tong = ketQuaTim.size();
            if (tong == 0) {
                lblKetQuaTim.setForeground(MAU_DO);
                lblKetQuaTim.setText("Không tìm thấy vé phù hợp");
                return;
            }

            MonthlyPass veTimThay = ketQuaTim.get(viTriTim);
            moManChiTiet(veTimThay);

            JPanel card = theTheoVe.get(veTimThay);
            if (card != null) {
                card.scrollRectToVisible(new Rectangle(0, 0, card.getWidth(), card.getHeight()));
            }

            lblKetQuaTim.setForeground(MAU_XANH_LA);
            if (tong == 1) {
                lblKetQuaTim.setText("Đã tìm thấy 1 vé");
            } else {
                lblKetQuaTim.setText(String.format("Tìm thấy %d vé (%d/%d) - Enter xem tiếp", tong, viTriTim + 1, tong));
                viTriTim = (viTriTim + 1) % tong;
            }
        });
    }

    private void capNhatNhanTrangThai(MonthlyPass ve) {
        MonthlyPass.TrangThai tt = ve.getTrangThai();
        lblTrangThaiCT.setForeground(mauTrangThai(tt));
        long conLai = ve.getSoNgayConLai();
        if (tt == MonthlyPass.TrangThai.DANG_HOAT_DONG) {
            lblTrangThaiCT.setText("● ĐANG HOẠT ĐỘNG (còn " + conLai + " ngày)");
        } else if (tt == MonthlyPass.TrangThai.SAP_HET_HAN) {
            lblTrangThaiCT.setText("● SẮP HẾT HẠN (còn " + conLai + " ngày)");
        } else {
            lblTrangThaiCT.setText("● ĐÃ HẾT HẠN (quá " + Math.abs(conLai) + " ngày)");
        }
    }

    private Color mauTrangThai(MonthlyPass.TrangThai tt) {
        if (tt == MonthlyPass.TrangThai.DANG_HOAT_DONG) return MAU_XANH_LA;
        if (tt == MonthlyPass.TrangThai.SAP_HET_HAN) return MAU_VANG;
        return MAU_DO;
    }

    private String chuoiTrangThaiNgan(MonthlyPass ve) {
        MonthlyPass.TrangThai tt = ve.getTrangThai();
        if (tt == MonthlyPass.TrangThai.DANG_HOAT_DONG) return "Hạn: " + ve.getNgayHetHan().format(DF_NGAY);
        if (tt == MonthlyPass.TrangThai.SAP_HET_HAN) return "Còn " + ve.getSoNgayConLai() + " ngày";
        return "Hết hạn";
    }

    private JPanel taoTieuDeCum(String text, Color mau) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(text);
        lbl.setFont(AppFonts.bodyBold(12f));
        lbl.setForeground(mau);
        p.add(lbl, BorderLayout.WEST);
        return p;
    }

    private JLabel taoDongTrong(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(AppFonts.body(13f));
        lbl.setForeground(CHU_PHU);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField taoTextField(String placeholder, boolean choSua) {
        JTextField tf = new JTextField();
        tf.setPreferredSize(new Dimension(0, 44));
        tf.setFont(AppFonts.body(15f));
        tf.setEditable(choSua);
        tf.setBackground(choSua ? NEN_INPUT : NEN_KHOA);
        tf.setForeground(choSua ? Color.WHITE : CHU_PHU);
        tf.setCaretColor(Color.WHITE);
        tf.putClientProperty("FlatLaf.style", "arc: 12");
        if (!placeholder.isEmpty()) {
            tf.putClientProperty("JTextField.placeholderText", placeholder);
        }
        return tf;
    }

    private JComboBox<String> taoComboBox(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setPreferredSize(new Dimension(0, 44));
        cb.setBackground(NEN_INPUT);
        cb.setForeground(Color.WHITE);
        cb.setFont(AppFonts.body(15f));
        cb.putClientProperty("FlatLaf.style", "arc: 12");
        return cb;
    }

    private JPanel taoNhomInput(String tieuDe, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        JLabel lbl = new JLabel(tieuDe);
        lbl.setFont(AppFonts.bodyBold(13f));
        lbl.setForeground(CHU_PHU);
        p.add(lbl, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private static String dinhDangTien(long soTien) {
        return String.format("%,d", soTien).replace(",", ".") + "đ";
    }

    // làm mới hiển thị phí đăng ký khi biểu phí bị đổi từ tab Cài đặt
    public void capNhatGiaHienThi() {
        if (cboLoaiXeDK == null || cboLoaiVeDK == null || lblPhiDK == null) return;
        long gia = MonthlyPass.tinhGiaVe(
                (String) cboLoaiXeDK.getSelectedItem(),
                (String) cboLoaiVeDK.getSelectedItem()
        );
        lblPhiDK.setText(dinhDangTien(gia));
    }

    private static class ScrollableListPanel extends JPanel implements Scrollable {
        public ScrollableListPanel(LayoutManager layout) { super(layout); }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 18; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return Math.max(20, r.height - 20); }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }
}
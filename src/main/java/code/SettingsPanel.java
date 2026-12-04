package code;

import javax.swing.*;
import java.awt.*;

//MODULE CÀI ĐẶT BIỂU PHÍ & SỨC CHỨA BÃI XE
public class SettingsPanel extends JPanel {
    private static final Color NEN_CHINH = new Color(17, 20, 22);
    private static final Color NEN_INPUT = new Color(34, 39, 43);
    private static final Color VIEN_KE = new Color(50, 58, 63);
    private static final Color CHU_CHINH = new Color(231, 234, 235);
    private static final Color CHU_PHU = new Color(152, 162, 168);
    private static final Color MAU_VANG = new Color(242, 183, 5);
    private static final Color MAU_NUT_XANH = new Color(31, 127, 70);

    //đồng bộ cài đặt về ParkingFrame, kiểm tra sức chứa trước rồi mới áp giá
    public interface SettingsApplyCallback {
        void onApply(int sucChuaOtoMoi, int sucChuaXeMayMoi, Runnable apDungGia);
    }

    private final SettingsApplyCallback onApply;

    //ô nhập biểu phí vé lượt
    private JTextField txtOtoNgay;
    private JTextField txtOtoDem;
    private JTextField txtXeMayNgay;
    private JTextField txtXeMayDem;

    //ô nhập biểu phí vé định kỳ
    private JTextField txtOtoTuan;
    private JTextField txtOtoThang;
    private JTextField txtXeMayTuan;
    private JTextField txtXeMayThang;

    //box chọn sức chứa
    private JSpinner spnSucChuaOto;
    private JSpinner spnSucChuaXeMay;

    public SettingsPanel(int sucChuaOtoBanDau, int sucChuaXeMayBanDau, SettingsApplyCallback onApply) {
        super(new BorderLayout());
        this.onApply = onApply;
        setBackground(NEN_CHINH);

        JPanel noiDung = new ScrollableSettingsPanel(new BorderLayout(0, 16));
        noiDung.setBackground(NEN_CHINH);
        noiDung.setBorder(BorderFactory.createEmptyBorder(18, 20, 24, 20));

        // 1. Header
        noiDung.add(taoHeader(), BorderLayout.NORTH);

        // 2. Thân chính gồm 3 thẻ cấu hình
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

        noiDung.add(thanChinh, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(noiDung);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(NEN_CHINH);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(20);

        add(scroll, BorderLayout.CENTER);
        napGiaTriHienTai(sucChuaOtoBanDau, sucChuaXeMayBanDau);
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
            //Lỗi nhập liệu nhẹ (bỏ trống, sai chữ số) -> báo nhanh bằng toast vàng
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

    //đọc số tiền nhập vào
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

    //ui phụ trợ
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
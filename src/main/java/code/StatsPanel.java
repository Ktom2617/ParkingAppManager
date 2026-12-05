package code;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// MODULE THỐNG KÊ & BÁO CÁO DOANH THU NHIỀU NGÀY
public class StatsPanel extends JPanel {
    private static final Color NEN_CHINH = new Color(17, 20, 22);
    private static final Color NEN_INPUT = new Color(34, 39, 43);
    private static final Color NEN_TRACK = new Color(34, 39, 43);
    private static final Color VIEN_KE = new Color(50, 58, 63);
    private static final Color CHU_CHINH = new Color(231, 234, 235);
    private static final Color CHU_PHU = new Color(152, 162, 168);
    private static final Color MAU_VANG = new Color(242, 183, 5);
    private static final Color MAU_XANH_LA = new Color(31, 230, 71);
    private static final Color MAU_XANH_DUONG = new Color(59, 130, 246);
    private static final Color MAU_TIM = new Color(168, 85, 247);
    private static final Color MAU_DO = new Color(220, 53, 69);

    private static final String[] CAC_KY_THONG_KE = {
            "Hôm nay",
            "Hôm qua",
            "7 ngày gần nhất",
            "Tháng này",
            "Tất cả"
    };

    private final ParkingManager quanLy;
    private int sucChuaOto = 12;
    private int sucChuaXeMay = 50;

    // Bộ lọc thời gian
    private JComboBox<String> cboKyThongKe;
    private JLabel lblKhoangNgay;

    // 4 thẻ KPI (giữ thêm nhãn tiêu đề để đổi theo kỳ lọc)
    private JLabel lblTieuDeDoanhThu;
    private JLabel lblTongDoanhThu;
    private JLabel lblChiTietDoanhThu;
    private JLabel lblTieuDeLuotGui;
    private JLabel lblTongLuotGui;
    private JLabel lblChiTietLuot;
    private JLabel lblTyLeLapDay;
    private JLabel lblChiTietLapDay;
    private JLabel lblVeDinhKy;
    private JLabel lblChiTietVeDK;

    // Các biểu đồ
    private JLabel lblTieuDeDonut;
    private DonutChartPanel bieuDoTron;
    private BarChartPanel bieuDoCot;
    private DailyRevenueChartPanel bieuDo7Ngay;
    private OccupancyBarPanel thanhOto;
    private OccupancyBarPanel thanhXeMay;

    // Animation
    private double tienDoAnim = 1.0;
    private long thoiDiemBatDauAnim = 0;
    private Timer timerAnim;
    private static final int THOI_LUONG_ANIM_MS = 650;

    public StatsPanel(ParkingManager quanLy) {
        super(new BorderLayout());
        this.quanLy = quanLy;
        setBackground(NEN_CHINH);

        JPanel noiDung = new ScrollableStatsPanel(new BorderLayout(0, 16));
        noiDung.setBackground(NEN_CHINH);
        noiDung.setBorder(BorderFactory.createEmptyBorder(18, 20, 24, 20));

        // 1. Header + Bộ lọc mốc thời gian
        noiDung.add(taoHeader(), BorderLayout.NORTH);

        // 2. Thân chính gồm 4 tầng: 4 thẻ KPI -> Donut + Lưu lượng -> Doanh thu 7 ngày -> Sức chứa
        JPanel thanChinh = new JPanel();
        thanChinh.setLayout(new BoxLayout(thanChinh, BoxLayout.Y_AXIS));
        thanChinh.setOpaque(false);

        JPanel hangKpi = taoHangKpi();
        hangKpi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel hangBieuDo = taoHangBieuDo();
        hangBieuDo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel hangDoanhThu7Ngay = taoKhungDoanhThu7Ngay();
        hangDoanhThu7Ngay.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel hangLapDay = taoKhungLapDay();
        hangLapDay.setAlignmentX(Component.LEFT_ALIGNMENT);

        thanChinh.add(hangKpi);
        thanChinh.add(Box.createVerticalStrut(16));
        thanChinh.add(hangBieuDo);
        thanChinh.add(Box.createVerticalStrut(16));
        thanChinh.add(hangDoanhThu7Ngay);
        thanChinh.add(Box.createVerticalStrut(16));
        thanChinh.add(hangLapDay);

        noiDung.add(thanChinh, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(noiDung);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(NEN_CHINH);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(20);

        add(scroll, BorderLayout.CENTER);
        capNhatDuLieu();
    }

    // Cho phép tab Cài đặt cập nhật lại sức chứa
    public void setSucChua(int sucChuaOto, int sucChuaXeMay) {
        this.sucChuaOto = sucChuaOto;
        this.sucChuaXeMay = sucChuaXeMay;
        capNhatDuLieu();
    }

    // ==================== LAYOUT ====================
    private JPanel taoHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        header.putClientProperty("FlatLaf.style", "arc: 18; background: #1A1E21");

        JPanel cumTrai = new JPanel(new GridLayout(2, 1, 0, 2));
        cumTrai.setOpaque(false);

        JLabel tieuDe = new JLabel("THỐNG KÊ & BÁO CÁO");
        tieuDe.setFont(AppFonts.display(26f));
        tieuDe.setForeground(CHU_CHINH);

        lblKhoangNgay = new JLabel("Kỳ báo cáo: Hôm nay");
        lblKhoangNgay.setFont(AppFonts.body(13f));
        lblKhoangNgay.setForeground(CHU_PHU);

        cumTrai.add(tieuDe);
        cumTrai.add(lblKhoangNgay);

        cboKyThongKe = new JComboBox<>(CAC_KY_THONG_KE);
        cboKyThongKe.setPreferredSize(new Dimension(175, 38));
        cboKyThongKe.setBackground(NEN_INPUT);
        cboKyThongKe.setForeground(Color.WHITE);
        cboKyThongKe.setFont(AppFonts.bodyBold(13f));
        cboKyThongKe.putClientProperty("FlatLaf.style", "arc: 12");
        cboKyThongKe.addActionListener(e -> lamMoiVaChayHieuUng());

        JButton btnLamMoi = new JButton("LÀM MỚI");
        btnLamMoi.setBackground(MAU_VANG);
        btnLamMoi.setForeground(new Color(28, 22, 0));
        btnLamMoi.setFont(AppFonts.bodyBold(13f));
        btnLamMoi.setPreferredSize(new Dimension(115, 38));
        btnLamMoi.setFocusPainted(false);
        btnLamMoi.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLamMoi.putClientProperty("JButton.buttonType", "roundRect");
        btnLamMoi.addActionListener(e -> lamMoiVaChayHieuUng());

        JButton btnXuatCsv = new JButton("XUẤT CSV");
        btnXuatCsv.setBackground(new Color(31, 127, 70));
        btnXuatCsv.setForeground(Color.WHITE);
        btnXuatCsv.setFont(AppFonts.bodyBold(13f));
        btnXuatCsv.setPreferredSize(new Dimension(115, 38));
        btnXuatCsv.setFocusPainted(false);
        btnXuatCsv.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnXuatCsv.putClientProperty("JButton.buttonType", "roundRect");
        btnXuatCsv.addActionListener(e -> xuLyXuatCsv());

        JPanel bocNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        bocNut.setOpaque(false);
        bocNut.add(cboKyThongKe);
        bocNut.add(btnXuatCsv);
        bocNut.add(btnLamMoi);

        header.add(cumTrai, BorderLayout.WEST);
        header.add(bocNut, BorderLayout.EAST);
        return header;
    }

    private JPanel taoHangKpi() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 14, 0));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        lblTieuDeDoanhThu = new JLabel("DOANH THU HÔM NAY");
        lblTongDoanhThu = new JLabel("0đ");
        lblChiTietDoanhThu = new JLabel("Lượt: 0đ | Định kỳ: 0đ");

        lblTieuDeLuotGui = new JLabel("LƯỢT GỬI HÔM NAY");
        lblTongLuotGui = new JLabel("0");
        lblChiTietLuot = new JLabel("Đang gửi: 0 | Đã trả: 0");

        lblTyLeLapDay = new JLabel("0%");
        lblChiTietLapDay = new JLabel("Ô tô: 0/12 | Xe máy: 0/50");

        lblVeDinhKy = new JLabel("0");
        lblChiTietVeDK = new JLabel("Sắp hết: 0 | Hết hạn: 0");

        grid.add(taoTheKpi(lblTieuDeDoanhThu, lblTongDoanhThu, lblChiTietDoanhThu, MAU_VANG));
        grid.add(taoTheKpi(lblTieuDeLuotGui, lblTongLuotGui, lblChiTietLuot, CHU_CHINH));
        grid.add(taoTheKpi(new JLabel("TỶ LỆ LẤP ĐẦY HIỆN TẠI"), lblTyLeLapDay, lblChiTietLapDay, MAU_XANH_DUONG));
        grid.add(taoTheKpi(new JLabel("VÉ ĐỊNH KỲ HOẠT ĐỘNG"), lblVeDinhKy, lblChiTietVeDK, MAU_XANH_LA));
        return grid;
    }

    private JPanel taoTheKpi(JLabel lblTitle, JLabel giaTri, JLabel moTaPhu, Color mauGiaTri) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        card.putClientProperty("FlatLaf.style", "arc: 16; background: #1A1E21");

        lblTitle.setFont(AppFonts.bodyBold(12f));
        lblTitle.setForeground(CHU_PHU);

        giaTri.setFont(AppFonts.display(32f));
        giaTri.setForeground(mauGiaTri);

        moTaPhu.setFont(AppFonts.body(12f));
        moTaPhu.setForeground(CHU_PHU);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(giaTri, BorderLayout.CENTER);
        card.add(moTaPhu, BorderLayout.SOUTH);
        return card;
    }

    private JPanel taoHangBieuDo() {
        JPanel grid = new JPanel(new GridLayout(1, 2, 16, 0));
        grid.setOpaque(false);
        grid.setPreferredSize(new Dimension(0, 340));
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 360));

        bieuDoTron = new DonutChartPanel();
        bieuDoCot = new BarChartPanel();
        lblTieuDeDonut = new JLabel("CƠ CẤU DOANH THU - HÔM NAY");

        grid.add(bocCardBieuDo(lblTieuDeDonut, null, bieuDoTron));
        grid.add(bocCardBieuDo(new JLabel("PHÂN BỔ LƯU LƯỢNG & VÉ"), null, bieuDoCot));
        return grid;
    }

    private JPanel taoKhungDoanhThu7Ngay() {
        bieuDo7Ngay = new DailyRevenueChartPanel();
        JPanel card = bocCardBieuDo(
                new JLabel("DOANH THU 7 NGÀY GẦN NHẤT"),
                "Tổng cả vé lượt & vé định kỳ",
                bieuDo7Ngay
        );
        card.setPreferredSize(new Dimension(0, 290));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        return card;
    }

    private JPanel bocCardBieuDo(JLabel lblT, String ghiChuPhai, JComponent chart) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.putClientProperty("FlatLaf.style", "arc: 18; background: #1A1E21");

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, VIEN_KE),
                BorderFactory.createEmptyBorder(0, 0, 10, 0)
        ));

        lblT.setFont(AppFonts.display(20f));
        lblT.setForeground(CHU_CHINH);
        head.add(lblT, BorderLayout.WEST);

        if (ghiChuPhai != null && !ghiChuPhai.isEmpty()) {
            JLabel lblGhiChu = new JLabel(ghiChuPhai);
            lblGhiChu.setFont(AppFonts.body(12f));
            lblGhiChu.setForeground(CHU_PHU);
            head.add(lblGhiChu, BorderLayout.EAST);
        }

        card.add(head, BorderLayout.NORTH);
        card.add(chart, BorderLayout.CENTER);
        return card;
    }

    private JPanel taoKhungLapDay() {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 20, 20));
        card.putClientProperty("FlatLaf.style", "arc: 18; background: #1A1E21");
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));

        JLabel tieuDe = new JLabel("TÌNH TRẠNG SỨC CHỨA THEO KHU VỰC (TRỰC TIẾP)");
        tieuDe.setFont(AppFonts.display(20f));
        tieuDe.setForeground(CHU_CHINH);

        thanhOto = new OccupancyBarPanel("KHU Ô TÔ");
        thanhXeMay = new OccupancyBarPanel("KHU XE MÁY");

        JPanel gridThanh = new JPanel(new GridLayout(2, 1, 0, 14));
        gridThanh.setOpaque(false);
        gridThanh.add(thanhOto);
        gridThanh.add(thanhXeMay);

        card.add(tieuDe, BorderLayout.NORTH);
        card.add(gridThanh, BorderLayout.CENTER);
        return card;
    }

    // ==================== CẬP NHẬT DỮ LIỆU ====================
    private LocalDate[] layKhoangNgayDangChon() {
        LocalDate homNay = LocalDate.now();
        int idx = (cboKyThongKe != null) ? cboKyThongKe.getSelectedIndex() : 0;
        switch (idx) {
            case 1: // Hôm qua
                LocalDate homQua = homNay.minusDays(1);
                return new LocalDate[]{homQua, homQua};
            case 2: // 7 ngày gần nhất
                return new LocalDate[]{homNay.minusDays(6), homNay};
            case 3: // Tháng này
                return new LocalDate[]{homNay.withDayOfMonth(1), homNay};
            case 4: // Tất cả
                return new LocalDate[]{null, null};
            default: // Hôm nay
                return new LocalDate[]{homNay, homNay};
        }
    }

    private void xuLyXuatCsv() {
        LocalDate[] khoang = layKhoangNgayDangChon();
        ParkingDAO.RevenueSummary tongHop = quanLy.getThongKeTheoKhoangNgay(khoang[0], khoang[1]);
        List<ParkingDAO.RevenueRecord> chiTiet = quanLy.getChiTietGiaoDichThu(khoang[0], khoang[1]);

        String moTaKy = lblKhoangNgay.getText().replace("Kỳ báo cáo: ", "");
        RevenueCsvExporter.xuatBaoCao(this, moTaKy, tongHop, chiTiet);
    }

    public void capNhatDuLieu() {
        LocalDate[] khoang = layKhoangNgayDangChon();
        LocalDate tuNgay = khoang[0];
        LocalDate denNgay = khoang[1];

        int idxKy = (cboKyThongKe != null) ? cboKyThongKe.getSelectedIndex() : 0;
        String tenKy = CAC_KY_THONG_KE[Math.max(0, idxKy)];
        DateTimeFormatter dfNgay = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        if (tuNgay == null || denNgay == null) {
            lblKhoangNgay.setText("Kỳ báo cáo: Toàn bộ dữ liệu trong cơ sở dữ liệu");
        } else if (tuNgay.equals(denNgay)) {
            lblKhoangNgay.setText("Kỳ báo cáo: " + tenKy + " (" + tuNgay.format(dfNgay) + ")");
        } else {
            lblKhoangNgay.setText("Kỳ báo cáo: " + tuNgay.format(dfNgay) + " - " + denNgay.format(dfNgay));
        }

        // 1. Đọc doanh thu & lượt gửi theo kỳ trực tiếp từ MySQL
        ParkingDAO.RevenueSummary tk = quanLy.getThongKeTheoKhoangNgay(tuNgay, denNgay);
        long dtOto = tk.doanhThuOto;
        long dtXeMay = tk.doanhThuXeMay;
        long dtDinhKy = tk.doanhThuVeDinhKy;
        long tongDt = tk.getTongDoanhThu();

        // 2. Đọc tình trạng trực tiếp trong bãi hiện tại
        int otoDangGui = 0;
        int xmDangGui = 0;
        List<ParkingTicket> dsVe = quanLy.getDanhSachVe();
        for (ParkingTicket ve : dsVe) {
            if (ve.isActive()) {
                if (ve.getMaViTri().startsWith("A")) otoDangGui++;
                else if (ve.getMaViTri().startsWith("M")) xmDangGui++;
            }
        }

        int veDKHoatDong = 0;
        int veDKSapHet = 0;
        int veDKHetHan = 0;
        for (MonthlyPass pass : quanLy.getDanhSachVeDinhKy()) {
            MonthlyPass.TrangThai tt = pass.getTrangThai();
            if (tt == MonthlyPass.TrangThai.DANG_HOAT_DONG) {
                veDKHoatDong++;
            } else if (tt == MonthlyPass.TrangThai.SAP_HET_HAN) {
                veDKHoatDong++;
                veDKSapHet++;
            } else {
                veDKHetHan++;
            }
        }

        int tongSucChua = Math.max(1, sucChuaOto + sucChuaXeMay);
        int tongDangGui = otoDangGui + xmDangGui;
        double phanTramLapDay = (tongDangGui * 100.0) / tongSucChua;

        // 3. Cập nhật nhãn tiêu đề & 4 thẻ KPI
        String hauToKy = (idxKy == 4) ? "TỔNG CỘNG" : tenKy.toUpperCase(Locale.ROOT);
        lblTieuDeDoanhThu.setText(idxKy == 4 ? "TỔNG DOANH THU" : "DOANH THU (" + hauToKy + ")");
        lblTieuDeLuotGui.setText(idxKy == 4 ? "TỔNG LƯỢT GỬI" : "LƯỢT GỬI (" + hauToKy + ")");
        lblTieuDeDonut.setText("CƠ CẤU DOANH THU - " + hauToKy);

        lblTongDoanhThu.setText(dinhDangTien(tongDt));
        lblChiTietDoanhThu.setText("Lượt: " + dinhDangTien(dtOto + dtXeMay) + " | Định kỳ: " + dinhDangTien(dtDinhKy));

        lblTongLuotGui.setText(String.valueOf(tk.soLuotVao));
        lblChiTietLuot.setText(idxKy == 4
                ? "Đang gửi: " + tongDangGui + " | Đã trả: " + tk.soLuotDaTra
                : "Vào kỳ này: " + tk.soLuotVao + " | Đã trả: " + tk.soLuotDaTra);

        lblTyLeLapDay.setText(String.format(Locale.US, "%.1f%%", phanTramLapDay));
        lblChiTietLapDay.setText("Ô tô: " + otoDangGui + "/" + sucChuaOto + " | Xe máy: " + xmDangGui + "/" + sucChuaXeMay);

        lblVeDinhKy.setText(String.valueOf(veDKHoatDong));
        lblChiTietVeDK.setText("Sắp hết hạn: " + veDKSapHet + " | Hết hạn: " + veDKHetHan);

        // 4. Đẩy dữ liệu vào toàn bộ biểu đồ
        bieuDoTron.capNhat(dtOto, dtXeMay, dtDinhKy);
        bieuDoCot.capNhat(
                new String[]{"Ô tô gửi", "Xe máy gửi", "Đã trả", "Vé định kỳ"},
                new int[]{otoDangGui, xmDangGui, tk.soLuotDaTra, veDKHoatDong},
                new Color[]{MAU_XANH_DUONG, MAU_VANG, MAU_XANH_LA, MAU_TIM}
        );
        bieuDo7Ngay.capNhat(quanLy.getDoanhThuTheoNgay(7));
        thanhOto.capNhat(otoDangGui, sucChuaOto);
        thanhXeMay.capNhat(xmDangGui, sucChuaXeMay);

        repaint();
    }

    // Làm mới dữ liệu & chạy animation mượt 60fps
    public void lamMoiVaChayHieuUng() {
        capNhatDuLieu();
        if (timerAnim != null && timerAnim.isRunning()) {
            timerAnim.stop();
        }
        tienDoAnim = 0.0;
        thoiDiemBatDauAnim = System.currentTimeMillis();

        timerAnim = new Timer(16, e -> {
            long daTroi = System.currentTimeMillis() - thoiDiemBatDauAnim;
            double t = Math.min(1.0, daTroi / (double) THOI_LUONG_ANIM_MS);
            tienDoAnim = 1.0 - Math.pow(1.0 - t, 3);
            bieuDoTron.repaint();
            bieuDoCot.repaint();
            bieuDo7Ngay.repaint();
            thanhOto.repaint();
            thanhXeMay.repaint();

            if (t >= 1.0) {
                tienDoAnim = 1.0;
                ((Timer) e.getSource()).stop();
            }
        });
        timerAnim.start();
    }

    private static String dinhDangTien(long soTien) {
        return String.format(Locale.US, "%,d", soTien).replace(",", ".") + "đ";
    }

    private static String dinhDangTienNgan(long soTien) {
        if (soTien <= 0) return "0đ";
        if (soTien >= 1_000_000) {
            double tr = soTien / 1_000_000.0;
            String s = (soTien % 1_000_000 == 0)
                    ? String.valueOf(soTien / 1_000_000)
                    : String.format(Locale.US, "%.2f", tr).replaceAll("0+$", "").replaceAll("\\.$", "");
            return s + "tr";
        }
        if (soTien >= 1_000) {
            return (soTien / 1_000) + "k";
        }
        return soTien + "đ";
    }

    // ==================== BIỂU ĐỒ 1: DONUT CHART ====================
    private class DonutChartPanel extends JPanel {
        private long dtOto, dtXeMay, dtDinhKy;

        public DonutChartPanel() {
            setOpaque(false);
        }

        public void capNhat(long dtOto, long dtXeMay, long dtDinhKy) {
            this.dtOto = dtOto;
            this.dtXeMay = dtXeMay;
            this.dtDinhKy = dtDinhKy;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                int pad = 12;
                int duongKinhNgoai = Math.max(90, Math.min(h - pad * 2, (int) (w * 0.46)));
                float doDay = Math.max(16f, duongKinhNgoai * 0.17f);
                int nuaDoDay = (int) Math.ceil(doDay / 2f);

                int duongKinh = duongKinhNgoai - (int) Math.ceil(doDay);
                int xVong = 16 + nuaDoDay;
                int yVong = (h - duongKinh) / 2;

                g2.setStroke(new BasicStroke(doDay, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
                g2.setColor(NEN_TRACK);
                g2.drawOval(xVong, yVong, duongKinh, duongKinh);

                long tong = dtOto + dtXeMay + dtDinhKy;
                long[] giaTri = {dtOto, dtXeMay, dtDinhKy};
                Color[] mauSac = {MAU_XANH_DUONG, MAU_VANG, MAU_XANH_LA};
                String[] nhan = {"Vé lượt Ô tô", "Vé lượt Xe máy", "Vé định kỳ"};

                if (tong > 0) {
                    double gocBatDau = 90.0;
                    for (int i = 0; i < giaTri.length; i++) {
                        if (giaTri[i] <= 0) continue;
                        double gocQuet = (giaTri[i] / (double) tong) * 360.0 * tienDoAnim;
                        g2.setColor(mauSac[i]);
                        g2.draw(new Arc2D.Double(xVong, yVong, duongKinh, duongKinh, gocBatDau, -gocQuet, Arc2D.OPEN));
                        gocBatDau -= gocQuet;
                    }
                }

                String textTong = dinhDangTien((long) (tong * tienDoAnim));
                g2.setFont(AppFonts.display(duongKinh > 140 ? 22f : 16f));
                FontMetrics fmTong = g2.getFontMetrics();
                int cx = xVong + duongKinh / 2;
                int cy = yVong + duongKinh / 2;
                g2.setColor(tong > 0 ? CHU_CHINH : CHU_PHU);
                g2.drawString(textTong, cx - fmTong.stringWidth(textTong) / 2, cy + 4);

                String sub = tong > 0 ? "TỔNG THU" : "CHƯA CÓ THU";
                g2.setFont(AppFonts.bodyBold(10f));
                FontMetrics fmSub = g2.getFontMetrics();
                g2.setColor(CHU_PHU);
                g2.drawString(sub, cx - fmSub.stringWidth(sub) / 2, cy + 20);

                int xLegend = xVong + duongKinh + nuaDoDay + 26;
                int yLegend = Math.max(24, (h - 150) / 2);
                for (int i = 0; i < nhan.length; i++) {
                    double pct = (tong > 0) ? (giaTri[i] * 100.0 / tong) : 0.0;

                    g2.setColor(mauSac[i]);
                    g2.fillRoundRect(xLegend, yLegend + 2, 12, 12, 4, 4);

                    g2.setFont(AppFonts.bodyBold(13f));
                    g2.setColor(CHU_CHINH);
                    g2.drawString(nhan[i], xLegend + 20, yLegend + 13);

                    g2.setFont(AppFonts.body(12f));
                    g2.setColor(CHU_PHU);
                    String dongTien = dinhDangTien(giaTri[i]) + String.format(Locale.US, " (%.0f%%)", pct);
                    g2.drawString(dongTien, xLegend + 20, yLegend + 31);

                    yLegend += 52;
                }
            } finally {
                g2.dispose();
            }
        }
    }

    // ==================== BIỂU ĐỒ 2: LƯU LƯỢNG & VÉ ====================
    private class BarChartPanel extends JPanel {
        private String[] nhan = {};
        private int[] giaTri = {};
        private Color[] mauSac = {};

        public BarChartPanel() {
            setOpaque(false);
        }

        public void capNhat(String[] nhan, int[] giaTri, Color[] mauSac) {
            this.nhan = nhan;
            this.giaTri = giaTri;
            this.mauSac = mauSac;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (nhan.length == 0) return;

            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                int padTrai = 36;
                int padPhai = 16;
                int padTren = 28;
                int padDuoi = 34;

                int rongBieuDo = Math.max(100, w - padTrai - padPhai);
                int caoBieuDo = Math.max(80, h - padTren - padDuoi);

                int maxVal = 4;
                for (int v : giaTri) {
                    if (v > maxVal) maxVal = v;
                }
                int buoc = (int) Math.ceil(maxVal / 4.0);
                int tranY = buoc * 4;

                g2.setFont(AppFonts.body(11f));
                FontMetrics fmY = g2.getFontMetrics();
                for (int i = 0; i <= 4; i++) {
                    int y = padTren + caoBieuDo - (int) ((i / 4.0) * caoBieuDo);
                    g2.setColor(i == 0 ? VIEN_KE : new Color(40, 46, 51));
                    g2.drawLine(padTrai, y, w - padPhai, y);

                    String valY = String.valueOf(buoc * i);
                    g2.setColor(CHU_PHU);
                    g2.drawString(valY, padTrai - fmY.stringWidth(valY) - 8, y + 4);
                }

                int soCot = nhan.length;
                int khoangCot = rongBieuDo / soCot;
                int rongCot = Math.max(24, Math.min(54, khoangCot - 26));

                for (int i = 0; i < soCot; i++) {
                    int xTam = padTrai + khoangCot * i + khoangCot / 2;
                    int xCot = xTam - rongCot / 2;

                    int caoCot = (int) ((giaTri[i] / (double) tranY) * caoBieuDo * tienDoAnim);
                    if (giaTri[i] > 0 && caoCot < 4) caoCot = 4;
                    int yCot = padTren + caoBieuDo - caoCot;

                    g2.setColor(NEN_TRACK);
                    g2.fillRoundRect(xCot, padTren, rongCot, caoBieuDo, 8, 8);

                    if (caoCot > 0) {
                        g2.setColor(mauSac[i]);
                        g2.fillRoundRect(xCot, yCot, rongCot, caoCot, 8, 8);
                    }

                    String txtSo = String.valueOf(giaTri[i]);
                    g2.setFont(AppFonts.bodyBold(13f));
                    FontMetrics fmSo = g2.getFontMetrics();
                    g2.setColor(CHU_CHINH);
                    g2.drawString(txtSo, xTam - fmSo.stringWidth(txtSo) / 2, Math.max(16, yCot - 6));

                    g2.setFont(AppFonts.body(12f));
                    FontMetrics fmNhan = g2.getFontMetrics();
                    g2.setColor(CHU_PHU);
                    g2.drawString(nhan[i], xTam - fmNhan.stringWidth(nhan[i]) / 2, padTren + caoBieuDo + 20);
                }
            } finally {
                g2.dispose();
            }
        }
    }

    // ==================== BIỂU ĐỒ 3: DOANH THU 7 NGÀY GẦN NHẤT ====================
    private class DailyRevenueChartPanel extends JPanel {
        private final DateTimeFormatter dfNgan = DateTimeFormatter.ofPattern("dd/MM");
        private final DateTimeFormatter dfDayDu = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        private LocalDate[] cacNgay = {};
        private long[] doanhThu = {};

        public DailyRevenueChartPanel() {
            setOpaque(false);
            ToolTipManager.sharedInstance().registerComponent(this);
        }

        public void capNhat(Map<LocalDate, Long> duLieu) {
            if (duLieu == null) duLieu = new LinkedHashMap<>();
            cacNgay = duLieu.keySet().toArray(new LocalDate[0]);
            doanhThu = new long[cacNgay.length];
            for (int i = 0; i < cacNgay.length; i++) {
                doanhThu[i] = duLieu.getOrDefault(cacNgay[i], 0L);
            }
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            if (cacNgay.length == 0) return null;
            int padTrai = 58;
            int padPhai = 16;
            int rongBieuDo = Math.max(100, getWidth() - padTrai - padPhai);
            int x = e.getX() - padTrai;
            if (x < 0 || x > rongBieuDo) return null;
            int idx = Math.min(cacNgay.length - 1, (int) ((x / (double) rongBieuDo) * cacNgay.length));
            return cacNgay[idx].format(dfDayDu) + ": " + dinhDangTien(doanhThu[idx]);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (cacNgay.length == 0) return;

            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                int padTrai = 58;
                int padPhai = 16;
                int padTren = 28;
                int padDuoi = 34;

                int rongBieuDo = Math.max(100, w - padTrai - padPhai);
                int caoBieuDo = Math.max(80, h - padTren - padDuoi);

                long maxVal = 0;
                for (long v : doanhThu) {
                    if (v > maxVal) maxVal = v;
                }
                long tranY = tinhTranYDep(maxVal);
                long buoc = tranY / 4;

                // Vẽ 4 vạch lưới ngang + mốc tiền trục Y
                g2.setFont(AppFonts.body(11f));
                FontMetrics fmY = g2.getFontMetrics();
                for (int i = 0; i <= 4; i++) {
                    int y = padTren + caoBieuDo - (int) ((i / 4.0) * caoBieuDo);
                    g2.setColor(i == 0 ? VIEN_KE : new Color(40, 46, 51));
                    g2.drawLine(padTrai, y, w - padPhai, y);

                    String nhanY = dinhDangTienNgan(buoc * i);
                    g2.setColor(CHU_PHU);
                    g2.drawString(nhanY, padTrai - fmY.stringWidth(nhanY) - 8, y + 4);
                }

                // Vẽ 7 cột doanh thu từng ngày
                LocalDate homNay = LocalDate.now();
                int soCot = cacNgay.length;
                int khoangCot = rongBieuDo / soCot;
                int rongCot = Math.max(26, Math.min(58, khoangCot - 24));

                for (int i = 0; i < soCot; i++) {
                    int xTam = padTrai + khoangCot * i + khoangCot / 2;
                    int xCot = xTam - rongCot / 2;

                    int caoCot = (int) ((doanhThu[i] / (double) tranY) * caoBieuDo * tienDoAnim);
                    if (doanhThu[i] > 0 && caoCot < 4) caoCot = 4;
                    int yCot = padTren + caoBieuDo - caoCot;

                    boolean laHomNay = cacNgay[i].equals(homNay);

                    g2.setColor(NEN_TRACK);
                    g2.fillRoundRect(xCot, padTren, rongCot, caoBieuDo, 8, 8);

                    if (caoCot > 0) {
                        g2.setColor(laHomNay ? MAU_VANG : MAU_XANH_DUONG);
                        g2.fillRoundRect(xCot, yCot, rongCot, caoCot, 8, 8);
                    }

                    // Giá trị rút gọn trên đỉnh cột
                    String txtTien = dinhDangTienNgan(doanhThu[i]);
                    g2.setFont(AppFonts.bodyBold(12f));
                    FontMetrics fmTien = g2.getFontMetrics();
                    g2.setColor(doanhThu[i] > 0 ? (laHomNay ? MAU_VANG : CHU_CHINH) : CHU_PHU);
                    g2.drawString(txtTien, xTam - fmTien.stringWidth(txtTien) / 2, Math.max(16, yCot - 6));

                    // Nhãn ngày dưới chân cột
                    String txtNgay = laHomNay ? "Hôm nay" : cacNgay[i].format(dfNgan);
                    g2.setFont(laHomNay ? AppFonts.bodyBold(12f) : AppFonts.body(12f));
                    FontMetrics fmNgay = g2.getFontMetrics();
                    g2.setColor(laHomNay ? MAU_VANG : CHU_PHU);
                    g2.drawString(txtNgay, xTam - fmNgay.stringWidth(txtNgay) / 2, padTren + caoBieuDo + 20);
                }
            } finally {
                g2.dispose();
            }
        }

        private long tinhTranYDep(long maxVal) {
            if (maxVal <= 0) return 100_000L;
            long donVi;
            if (maxVal <= 100_000L) donVi = 10_000L;
            else if (maxVal <= 500_000L) donVi = 50_000L;
            else if (maxVal <= 2_000_000L) donVi = 100_000L;
            else if (maxVal <= 10_000_000L) donVi = 500_000L;
            else donVi = 1_000_000L;

            long buoc = ((maxVal / 4) / donVi + 1) * donVi;
            return buoc * 4;
        }
    }

    // ==================== 4. THANH TỶ LỆ LẤP ĐẦY ====================
    private class OccupancyBarPanel extends JPanel {
        private final String tenKhu;
        private int dangGui = 0;
        private int sucChua = 1;

        public OccupancyBarPanel(String tenKhu) {
            this.tenKhu = tenKhu;
            setOpaque(false);
            setPreferredSize(new Dimension(0, 44));
        }

        public void capNhat(int dangGui, int sucChua) {
            this.dangGui = dangGui;
            this.sucChua = Math.max(1, sucChua);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                double tyLe = Math.min(1.0, dangGui / (double) sucChua);

                Color mauThanh = MAU_XANH_LA;
                if (tyLe >= 0.9) mauThanh = MAU_DO;
                else if (tyLe >= 0.7) mauThanh = MAU_VANG;

                g2.setFont(AppFonts.bodyBold(13f));
                g2.setColor(CHU_CHINH);
                g2.drawString(tenKhu, 0, 14);

                String chiSo = String.format(Locale.US, "%d / %d xe (%.1f%%)", dangGui, sucChua, tyLe * 100.0);
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(mauThanh);
                g2.drawString(chiSo, w - fm.stringWidth(chiSo), 14);

                int yThanh = 24;
                int caoThanh = 14;
                g2.setColor(NEN_TRACK);
                g2.fillRoundRect(0, yThanh, w, caoThanh, 10, 10);

                int rongTo = (int) (w * tyLe * tienDoAnim);
                if (dangGui > 0 && rongTo < 10) rongTo = 10;
                if (rongTo > 0) {
                    g2.setColor(mauThanh);
                    g2.fillRoundRect(0, yThanh, rongTo, caoThanh, 10, 10);
                }
            } finally {
                g2.dispose();
            }
        }
    }

    private static class ScrollableStatsPanel extends JPanel implements Scrollable {
        public ScrollableStatsPanel(LayoutManager layout) { super(layout); }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 20; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return Math.max(20, r.height - 20); }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }
}
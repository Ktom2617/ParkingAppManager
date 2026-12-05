package code;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

// LỚP TRUY XUẤT DỮ LIỆU MYSQL CHO TOÀN BỘ BÃI XE
// dao = data access object
public class ParkingDAO {

    // Dữ liệu cấu hình nạp từ bảng cau_hinh
    public static class ConfigData {
        public int giaOtoNgay = Car.GIA_NGAY_MAC_DINH;
        public int giaOtoDem = Car.GIA_DEM_MAC_DINH;
        public int giaXeMayNgay = Motorbike.GIA_NGAY_MAC_DINH;
        public int giaXeMayDem = Motorbike.GIA_DEM_MAC_DINH;
        public long giaOtoTuan = 350000;
        public long giaOtoThang = 1200000;
        public long giaXeMayTuan = 30000;
        public long giaXeMayThang = 100000;
        public int sucChuaOto = 12;
        public int sucChuaXeMay = 50;
    }

    // ==================== 1. CẤU HÌNH HỆ THỐNG ====================
    public ConfigData docCauHinh() {
        ConfigData cfg = new ConfigData();
        String sql = "SELECT * FROM cau_hinh WHERE id = 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                cfg.giaOtoNgay = rs.getInt("gia_oto_ngay");
                cfg.giaOtoDem = rs.getInt("gia_oto_dem");
                cfg.giaXeMayNgay = rs.getInt("gia_xemay_ngay");
                cfg.giaXeMayDem = rs.getInt("gia_xemay_dem");
                cfg.giaOtoTuan = rs.getLong("gia_oto_tuan");
                cfg.giaOtoThang = rs.getLong("gia_oto_thang");
                cfg.giaXeMayTuan = rs.getLong("gia_xemay_tuan");
                cfg.giaXeMayThang = rs.getLong("gia_xemay_thang");
                cfg.sucChuaOto = rs.getInt("suc_chua_oto");
                cfg.sucChuaXeMay = rs.getInt("suc_chua_xemay");
            }
        } catch (SQLException ex) {
            System.err.println("Lỗi đọc cấu hình từ MySQL: " + ex.getMessage());
        }
        return cfg;
    }

    public void luuCauHinh(int sucChuaOto, int sucChuaXeMay) {
        String sql = "UPDATE cau_hinh SET "
                + "gia_oto_ngay = ?, gia_oto_dem = ?, gia_xemay_ngay = ?, gia_xemay_dem = ?, "
                + "gia_oto_tuan = ?, gia_oto_thang = ?, gia_xemay_tuan = ?, gia_xemay_thang = ?, "
                + "suc_chua_oto = ?, suc_chua_xemay = ? WHERE id = 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Car.getGiaBanNgayCauHinh());
            ps.setInt(2, Car.getGiaBanDemCauHinh());
            ps.setInt(3, Motorbike.getGiaBanNgayCauHinh());
            ps.setInt(4, Motorbike.getGiaBanDemCauHinh());
            ps.setLong(5, MonthlyPass.getGiaOtoTuan());
            ps.setLong(6, MonthlyPass.getGiaOtoThang());
            ps.setLong(7, MonthlyPass.getGiaXeMayTuan());
            ps.setLong(8, MonthlyPass.getGiaXeMayThang());
            ps.setInt(9, sucChuaOto);
            ps.setInt(10, sucChuaXeMay);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không thể lưu cấu hình vào MySQL: " + ex.getMessage(), ex);
        }
    }

    // ==================== 2. VÉ ĐỊNH KỲ ====================
    public List<MonthlyPass> docTatCaVeDinhKy() {
        List<MonthlyPass> ds = new ArrayList<>();
        String sql = "SELECT * FROM ve_dinh_ky ORDER BY ngay_dang_ky DESC, ma_ve DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new MonthlyPass(
                        rs.getString("ma_ve"),
                        rs.getString("bien_so"),
                        rs.getString("loai_xe"),
                        rs.getString("chu_xe"),
                        rs.getString("so_dien_thoai"),
                        rs.getString("loai_ve"),
                        rs.getDate("ngay_dang_ky").toLocalDate(),
                        rs.getDate("ngay_het_han").toLocalDate(),
                        rs.getLong("phi_da_thu")
                ));
            }
        } catch (SQLException ex) {
            System.err.println("Lỗi đọc vé định kỳ: " + ex.getMessage());
        }
        return ds;
    }

    public void themVeDinhKy(MonthlyPass ve) {
        String sql = "INSERT INTO ve_dinh_ky "
                + "(ma_ve, bien_so, loai_xe, chu_xe, so_dien_thoai, loai_ve, ngay_dang_ky, ngay_het_han, phi_da_thu) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ve.getMaVe());
            ps.setString(2, ve.getBienSo());
            ps.setString(3, ve.getLoaiXe());
            ps.setString(4, ve.getChuXe());
            ps.setString(5, ve.getSoDienThoai());
            ps.setString(6, ve.getLoaiVe());
            ps.setDate(7, Date.valueOf(ve.getNgayDangKy()));
            ps.setDate(8, Date.valueOf(ve.getNgayHetHan()));
            ps.setLong(9, ve.getPhiDaThu());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không thể lưu vé định kỳ vào MySQL: " + ex.getMessage(), ex);
        }
    }

    public void capNhatVeDinhKy(MonthlyPass ve) {
        String sql = "UPDATE ve_dinh_ky SET chu_xe = ?, so_dien_thoai = ?, ngay_het_han = ?, phi_da_thu = ? "
                + "WHERE ma_ve = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ve.getChuXe());
            ps.setString(2, ve.getSoDienThoai());
            ps.setDate(3, Date.valueOf(ve.getNgayHetHan()));
            ps.setLong(4, ve.getPhiDaThu());
            ps.setString(5, ve.getMaVe());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không thể cập nhật vé định kỳ trong MySQL: " + ex.getMessage(), ex);
        }
    }

    // ==================== 3. GIAO DỊCH THU TIỀN VÉ ĐỊNH KỲ ====================
    public void themGiaoDichVeDinhKy(String maVe, String loaiGD, long soTien,
                                     LocalDateTime ngayThu, String nguoiThu) {
        String sql = "INSERT INTO giao_dich_ve_dinh_ky (ma_ve, loai_giao_dich, so_tien, ngay_thu, nguoi_thu) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maVe);
            ps.setString(2, loaiGD);
            ps.setLong(3, soTien);
            ps.setTimestamp(4, Timestamp.valueOf(ngayThu));
            ps.setString(5, nguoiThu);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không thể lưu giao dịch vé định kỳ: " + ex.getMessage(), ex);
        }
    }

    // Truyền tuNgay = null & denNgay = null để tính tổng toàn bộ (dùng sẵn cho Bước 3)
    public long tinhDoanhThuVeDinhKy(LocalDate tuNgay, LocalDate denNgay) {
        String sql = (tuNgay == null || denNgay == null)
                ? "SELECT COALESCE(SUM(so_tien), 0) FROM giao_dich_ve_dinh_ky"
                : "SELECT COALESCE(SUM(so_tien), 0) FROM giao_dich_ve_dinh_ky WHERE DATE(ngay_thu) BETWEEN ? AND ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (tuNgay != null && denNgay != null) {
                ps.setDate(1, Date.valueOf(tuNgay));
                ps.setDate(2, Date.valueOf(denNgay));
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong(1);
            }
        } catch (SQLException ex) {
            System.err.println("Lỗi tính doanh thu vé định kỳ: " + ex.getMessage());
        }
        return 0;
    }

    // ==================== 4. LƯỢT GỬI XE (VÉ LƯỢT & XE ĐANG ĐỖ) ====================
    public List<ParkingTicket> docTatCaVeGuiXe() {
        List<ParkingTicket> ds = new ArrayList<>();
        String sql = "SELECT * FROM ve_gui_xe ORDER BY id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String bienSo = rs.getString("bien_so");
                String loaiXe = rs.getString("loai_xe");
                Vehicle xe = "Ô tô".equalsIgnoreCase(loaiXe) ? new Car(bienSo) : new Motorbike(bienSo);

                Timestamp tsVao = rs.getTimestamp("gio_vao");
                Timestamp tsRa = rs.getTimestamp("gio_ra");

                ParkingTicket ve = new ParkingTicket(
                        rs.getInt("id"),
                        xe,
                        rs.getString("ma_vi_tri"),
                        tsVao.toLocalDateTime(),
                        tsRa != null ? tsRa.toLocalDateTime() : null,
                        rs.getLong("phi_gui"),
                        rs.getString("ma_ve_dinh_ky"),
                        rs.getString("loai_ve_dinh_ky"),
                        rs.getString("ma_ve_luot")
                );
                ds.add(ve);
            }
        } catch (SQLException ex) {
            System.err.println("Lỗi đọc danh sách vé gửi xe: " + ex.getMessage());
        }
        return ds;
    }

    public void themVeGuiXe(ParkingTicket ve) {
        String sql = "INSERT INTO ve_gui_xe "
                + "(ma_ve_luot, ma_ve_dinh_ky, loai_ve_dinh_ky, bien_so, loai_xe, ma_vi_tri, gio_vao, gio_ra, phi_gui) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, NULL, 0)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ve.getMaVeLuot());
            ps.setString(2, ve.getMaVeDinhKy());
            ps.setString(3, ve.getLoaiVeDinhKy());
            ps.setString(4, ve.getVehicle().getBienSo());
            ps.setString(5, ve.getVehicle().getLoaiXe());
            ps.setString(6, ve.getMaViTri());
            ps.setTimestamp(7, Timestamp.valueOf(ve.getGioVao()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    ve.setDbId(keys.getInt(1));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không thể lưu lượt nhận xe vào MySQL: " + ex.getMessage(), ex);
        }
    }

    public void capNhatCheckoutVeGuiXe(ParkingTicket ve, String nguoiThu) {
        String sql = "UPDATE ve_gui_xe SET gio_ra = ?, phi_gui = ?, ma_ve_dinh_ky = ?, loai_ve_dinh_ky = ?, nguoi_thu = ? "
                + "WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(ve.getGioRa()));
            ps.setLong(2, ve.getPhiGui());
            ps.setString(3, ve.getMaVeDinhKy());
            ps.setString(4, ve.getLoaiVeDinhKy());
            ps.setString(5, nguoiThu);
            ps.setInt(6, ve.getDbId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không thể lưu lượt trả xe vào MySQL: " + ex.getMessage(), ex);
        }
    }

    public void capNhatThongTinVeGuiXe(ParkingTicket ve) {
        String sql = "UPDATE ve_gui_xe SET bien_so = ?, loai_xe = ?, ma_ve_dinh_ky = ?, loai_ve_dinh_ky = ?, ma_ve_luot = ? "
                + "WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ve.getVehicle().getBienSo());
            ps.setString(2, ve.getVehicle().getLoaiXe());
            ps.setString(3, ve.getMaVeDinhKy());
            ps.setString(4, ve.getLoaiVeDinhKy());
            ps.setString(5, ve.getMaVeLuot());
            ps.setInt(6, ve.getDbId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không thể cập nhật thông tin xe trong MySQL: " + ex.getMessage(), ex);
        }
    }
    // ==================== 5. THỐNG KÊ DOANH THU NHIỀU NGÀY ====================
    public static class RevenueSummary {
        public long doanhThuOto;
        public long doanhThuXeMay;
        public long doanhThuVeDinhKy;
        public int soLuotVao;
        public int soLuotDaTra;

        public long getTongDoanhThu() {
            return doanhThuOto + doanhThuXeMay + doanhThuVeDinhKy;
        }
    }

    // Truyền tuNgay = null & denNgay = null để lấy tổng toàn bộ từ trước tới nay
    public RevenueSummary docThongKeDoanhThu(LocalDate tuNgay, LocalDate denNgay) {
        RevenueSummary kq = new RevenueSummary();
        boolean locTheoNgay = (tuNgay != null && denNgay != null);

        String sql = locTheoNgay
                ? "SELECT "
                + "COALESCE(SUM(CASE WHEN gio_ra IS NOT NULL AND DATE(gio_ra) BETWEEN ? AND ? AND ma_ve_dinh_ky IS NULL AND ma_vi_tri LIKE 'A%' THEN phi_gui ELSE 0 END), 0) AS dt_oto, "
                + "COALESCE(SUM(CASE WHEN gio_ra IS NOT NULL AND DATE(gio_ra) BETWEEN ? AND ? AND ma_ve_dinh_ky IS NULL AND ma_vi_tri NOT LIKE 'A%' THEN phi_gui ELSE 0 END), 0) AS dt_xemay, "
                + "COALESCE(SUM(CASE WHEN DATE(gio_vao) BETWEEN ? AND ? THEN 1 ELSE 0 END), 0) AS luot_vao, "
                + "COALESCE(SUM(CASE WHEN gio_ra IS NOT NULL AND DATE(gio_ra) BETWEEN ? AND ? THEN 1 ELSE 0 END), 0) AS luot_ra "
                + "FROM ve_gui_xe"
                : "SELECT "
                + "COALESCE(SUM(CASE WHEN gio_ra IS NOT NULL AND ma_ve_dinh_ky IS NULL AND ma_vi_tri LIKE 'A%' THEN phi_gui ELSE 0 END), 0) AS dt_oto, "
                + "COALESCE(SUM(CASE WHEN gio_ra IS NOT NULL AND ma_ve_dinh_ky IS NULL AND ma_vi_tri NOT LIKE 'A%' THEN phi_gui ELSE 0 END), 0) AS dt_xemay, "
                + "COUNT(*) AS luot_vao, "
                + "COALESCE(SUM(CASE WHEN gio_ra IS NOT NULL THEN 1 ELSE 0 END), 0) AS luot_ra "
                + "FROM ve_gui_xe";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (locTheoNgay) {
                Date dTu = Date.valueOf(tuNgay);
                Date dDen = Date.valueOf(denNgay);
                for (int i = 0; i < 4; i++) {
                    ps.setDate(i * 2 + 1, dTu);
                    ps.setDate(i * 2 + 2, dDen);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    kq.doanhThuOto = rs.getLong("dt_oto");
                    kq.doanhThuXeMay = rs.getLong("dt_xemay");
                    kq.soLuotVao = rs.getInt("luot_vao");
                    kq.soLuotDaTra = rs.getInt("luot_ra");
                }
            }
        } catch (SQLException ex) {
            System.err.println("Lỗi đọc thống kê doanh thu theo kỳ: " + ex.getMessage());
        }

        kq.doanhThuVeDinhKy = tinhDoanhThuVeDinhKy(tuNgay, denNgay);
        return kq;
    }

    // Tổng hợp doanh thu từng ngày (gộp vé lượt + vé định kỳ) cho N ngày gần nhất
    public Map<LocalDate, Long> docDoanhThuTheoNgay(int soNgay) {
        int n = Math.max(1, soNgay);
        LocalDate homNay = LocalDate.now();
        LocalDate tuNgay = homNay.minusDays(n - 1);

        Map<LocalDate, Long> ketQua = new LinkedHashMap<>();
        for (int i = n - 1; i >= 0; i--) {
            ketQua.put(homNay.minusDays(i), 0L);
        }

        String sqlVeLuot = "SELECT DATE(gio_ra) AS ngay, COALESCE(SUM(phi_gui), 0) AS tong "
                + "FROM ve_gui_xe "
                + "WHERE gio_ra IS NOT NULL AND DATE(gio_ra) BETWEEN ? AND ? "
                + "GROUP BY DATE(gio_ra)";

        String sqlVeDK = "SELECT DATE(ngay_thu) AS ngay, COALESCE(SUM(so_tien), 0) AS tong "
                + "FROM giao_dich_ve_dinh_ky "
                + "WHERE DATE(ngay_thu) BETWEEN ? AND ? "
                + "GROUP BY DATE(ngay_thu)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            congDoanhThuTheoNgay(conn, sqlVeLuot, tuNgay, homNay, ketQua);
            congDoanhThuTheoNgay(conn, sqlVeDK, tuNgay, homNay, ketQua);
        } catch (SQLException ex) {
            System.err.println("Lỗi đọc doanh thu theo từng ngày: " + ex.getMessage());
        }
        return ketQua;
    }

    private void congDoanhThuTheoNgay(Connection conn, String sql, LocalDate tuNgay,
                                      LocalDate denNgay, Map<LocalDate, Long> ketQua) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tuNgay));
            ps.setDate(2, Date.valueOf(denNgay));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date d = rs.getDate("ngay");
                    if (d != null) {
                        LocalDate ngay = d.toLocalDate();
                        if (ketQua.containsKey(ngay)) {
                            ketQua.put(ngay, ketQua.get(ngay) + rs.getLong("tong"));
                        }
                    }
                }
            }
        }
    }
    // Dòng chi tiết từng khoản thu để xuất báo cáo CSV đối soát
    public static class RevenueRecord {
        public LocalDateTime thoiGian;
        public String maVe;
        public String bienSo;
        public String loaiXe;
        public String nguonThu;
        public long soTien;
        public String nguoiThu;
    }

    public List<RevenueRecord> docChiTietGiaoDichThu(LocalDate tuNgay, LocalDate denNgay) {
        List<RevenueRecord> ds = new ArrayList<>();
        boolean locTheoNgay = (tuNgay != null && denNgay != null);

        String dkVeLuot = locTheoNgay ? " AND DATE(gio_ra) BETWEEN ? AND ? " : "";
        String dkVeDK = locTheoNgay ? " WHERE DATE(gd.ngay_thu) BETWEEN ? AND ? " : "";

        String sql = "SELECT gio_ra AS thoi_gian, "
                + "COALESCE(ma_ve_luot, '----') AS ma_ve, "
                + "bien_so, loai_xe, 'Vé lượt' AS nguon_thu, "
                + "phi_gui AS so_tien, nguoi_thu "
                + "FROM ve_gui_xe "
                + "WHERE gio_ra IS NOT NULL AND ma_ve_dinh_ky IS NULL " + dkVeLuot
                + "UNION ALL "
                + "SELECT gd.ngay_thu AS thoi_gian, "
                + "gd.ma_ve, COALESCE(v.bien_so, '--') AS bien_so, "
                + "COALESCE(v.loai_xe, '--') AS loai_xe, "
                + "CONCAT(CASE WHEN gd.loai_giao_dich = 'GIA_HAN' THEN 'Gia hạn ' ELSE 'Đăng ký ' END, COALESCE(v.loai_ve, 'Vé định kỳ')) AS nguon_thu, "
                + "gd.so_tien, gd.nguoi_thu "
                + "FROM giao_dich_ve_dinh_ky gd "
                + "LEFT JOIN ve_dinh_ky v ON gd.ma_ve = v.ma_ve " + dkVeDK
                + "ORDER BY thoi_gian DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (locTheoNgay) {
                Date dTu = Date.valueOf(tuNgay);
                Date dDen = Date.valueOf(denNgay);
                ps.setDate(1, dTu);
                ps.setDate(2, dDen);
                ps.setDate(3, dTu);
                ps.setDate(4, dDen);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RevenueRecord r = new RevenueRecord();
                    Timestamp ts = rs.getTimestamp("thoi_gian");
                    r.thoiGian = (ts != null) ? ts.toLocalDateTime() : null;
                    r.maVe = rs.getString("ma_ve");
                    r.bienSo = rs.getString("bien_so");
                    r.loaiXe = rs.getString("loai_xe");
                    r.nguonThu = rs.getString("nguon_thu");
                    r.soTien = rs.getLong("so_tien");
                    String nv = rs.getString("nguoi_thu");
                    r.nguoiThu = (nv != null && !nv.trim().isEmpty()) ? nv.trim() : "--";
                    ds.add(r);
                }
            }
        } catch (SQLException ex) {
            System.err.println("Lỗi đọc chi tiết giao dịch thu tiền: " + ex.getMessage());
        }
        return ds;
    }
}
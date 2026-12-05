package code;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
//XỬ LÝ VÉ THÁNG
public class MonthlyPass {
    //biểu phí
    private static long giaXeMayTuan = 30000;
    private static long giaXeMayThang = 100000;
    private static long giaOtoTuan = 350000;
    private static long giaOtoThang = 1200000;

    public enum TrangThai {//trạng thái enum
        DANG_HOAT_DONG,
        SAP_HET_HAN,
        HET_HAN
    }

    private final String maVe;
    private final String bienSo;
    private final String loaiXe;      // "Xe máy" hoặc "Ô tô"
    private final String loaiVe;      // "Vé tuần" hoặc "Vé tháng"
    private final LocalDate ngayDangKy;
    private String chuXe;
    private String soDienThoai;
    private LocalDate ngayHetHan;
    private long phiDaThu;

    public MonthlyPass(String maVe, String bienSo, String loaiXe, String chuXe,
                       String soDienThoai, String loaiVe, LocalDate ngayDangKy) {
        this.maVe = maVe;
        this.bienSo = bienSo.trim().toUpperCase();
        this.loaiXe = loaiXe;
        this.chuXe = chuXe.trim();
        this.soDienThoai = soDienThoai.trim();
        this.loaiVe = loaiVe;
        this.ngayDangKy = ngayDangKy;
        this.ngayHetHan = tinhNgayHetHanMoi(ngayDangKy, loaiVe);
        this.phiDaThu = tinhGiaVe(loaiXe, loaiVe);
    }

    //contructor
    public MonthlyPass(String maVe, String bienSo, String loaiXe, String chuXe,
                       String soDienThoai, String loaiVe, LocalDate ngayDangKy, LocalDate ngayHetHan) {
        this(maVe, bienSo, loaiXe, chuXe, soDienThoai, loaiVe, ngayDangKy);
        this.ngayHetHan = ngayHetHan;
    }
    //constructor nạp dữ liệu từ MySQL (giữ nguyên tổng phí đã thu)
    public MonthlyPass(String maVe, String bienSo, String loaiXe, String chuXe,
                       String soDienThoai, String loaiVe, LocalDate ngayDangKy,
                       LocalDate ngayHetHan, long phiDaThu) {
        this(maVe, bienSo, loaiXe, chuXe, soDienThoai, loaiVe, ngayDangKy, ngayHetHan);
        this.phiDaThu = phiDaThu;
    }

    public static long tinhGiaVe(String loaiXe, String loaiVe) {
        boolean laOto = "Ô tô".equals(loaiXe);
        boolean laVeThang = "Vé tháng".equals(loaiVe);
        if (laOto) {
            return laVeThang ? giaOtoThang : giaOtoTuan;
        }
        return laVeThang ? giaXeMayThang : giaXeMayTuan;
    }

    private static LocalDate tinhNgayHetHanMoi(LocalDate tuNgay, String loaiVe) {
        return "Vé tháng".equals(loaiVe) ? tuNgay.plusDays(30) : tuNgay.plusDays(7);
    }

    public long getSoNgayConLai() {
        return ChronoUnit.DAYS.between(LocalDate.now(), ngayHetHan);
    }

    public TrangThai getTrangThai() {
        long conLai = getSoNgayConLai();
        if (conLai < 0) return TrangThai.HET_HAN;
        if (conLai <= 3) return TrangThai.SAP_HET_HAN;
        return TrangThai.DANG_HOAT_DONG;
    }

    public boolean isConHieuLuc() {
        return getTrangThai() != TrangThai.HET_HAN;
    }

    //gia hạn; nếu còn hạn thì cộng tiếp vào ngày hết hạn cũ; nếu đã hết hạn thì tính từ hôm nay
    public long giaHan() {
        LocalDate mocTinh = isConHieuLuc() ? ngayHetHan : LocalDate.now();
        this.ngayHetHan = tinhNgayHetHanMoi(mocTinh, loaiVe);
        long phiGiaHan = tinhGiaVe(loaiXe, loaiVe);
        this.phiDaThu += phiGiaHan;
        return phiGiaHan;
    }

    //hàm getter cho value final
    public String getMaVe() { return maVe; }
    public String getBienSo() { return bienSo; }
    public String getLoaiXe() { return loaiXe; }
    public String getLoaiVe() { return loaiVe; }
    public LocalDate getNgayDangKy() { return ngayDangKy; }

    //getter, setter cho value bình thg
    public String getChuXe() { return chuXe; }
    public void setChuXe(String chuXe) { this.chuXe = chuXe.trim(); }
    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai.trim(); }
    public LocalDate getNgayHetHan() { return ngayHetHan; }
    public long getPhiDaThu() { return phiDaThu; }

    //getter, setter cho biểu phí
    public static long getGiaXeMayTuan() { return giaXeMayTuan; }
    public static void setGiaXeMayTuan(long gia) { giaXeMayTuan = gia; }
    public static long getGiaXeMayThang() { return giaXeMayThang; }
    public static void setGiaXeMayThang(long gia) { giaXeMayThang = gia; }
    public static long getGiaOtoTuan() { return giaOtoTuan; }
    public static void setGiaOtoTuan(long gia) { giaOtoTuan = gia; }
    public static long getGiaOtoThang() { return giaOtoThang; }
    public static void setGiaOtoThang(long gia) { giaOtoThang = gia; }
}
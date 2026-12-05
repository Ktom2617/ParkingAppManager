package code;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ParkingManager {
    private final ParkingDAO dao = new ParkingDAO();
    private final ArrayList<ParkingTicket> danhSachVe = new ArrayList<>();
    // ds quản lý vé định kỳ
    private final ArrayList<MonthlyPass> danhSachVeDinhKy = new ArrayList<>();
    private int boDemMaVeDinhKy = 0;
    private int boDemVeLuot = 0; // bộ đếm riêng cho vé lượt
    private long doanhThuVeDinhKyHomNay = 0;
    private String nguoiDungHienTai = null;

    public void setNguoiDungHienTai(String tenDangNhap) {
        this.nguoiDungHienTai = tenDangNhap;
    }

    public ParkingManager() {
        napDuLieuTuDatabase();
    }

    // Nạp cấu hình, vé định kỳ, lịch sử vé gửi xe và đồng bộ bộ đếm mã từ MySQL
    private void napDuLieuTuDatabase() {
        danhSachVeDinhKy.clear();
        danhSachVeDinhKy.addAll(dao.docTatCaVeDinhKy());
        for (MonthlyPass ve : danhSachVeDinhKy) {
            boDemMaVeDinhKy = Math.max(boDemMaVeDinhKy, tachSoTuMa(ve.getMaVe()));
        }

        danhSachVe.clear();
        danhSachVe.addAll(dao.docTatCaVeGuiXe());
        for (ParkingTicket ve : danhSachVe) {
            boDemVeLuot = Math.max(boDemVeLuot, tachSoTuMa(ve.getMaVeLuot()));
        }

        LocalDate homNay = LocalDate.now();
        doanhThuVeDinhKyHomNay = dao.tinhDoanhThuVeDinhKy(homNay, homNay);
    }

    private int tachSoTuMa(String ma) {
        if (ma == null) return 0;
        String so = ma.replaceAll("\\D+", "");
        if (so.isEmpty()) return 0;
        try {
            return Integer.parseInt(so);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    // Đọc cấu hình giá và sức chứa từ MySQL, trả về [sucChuaOto, sucChuaXeMay]
    public int[] napCauHinhHeThong() {
        ParkingDAO.ConfigData cfg = dao.docCauHinh();
        Car.setGiaBanNgay(cfg.giaOtoNgay);
        Car.setGiaBanDem(cfg.giaOtoDem);
        Motorbike.setGiaBanNgay(cfg.giaXeMayNgay);
        Motorbike.setGiaBanDem(cfg.giaXeMayDem);

        MonthlyPass.setGiaOtoTuan(cfg.giaOtoTuan);
        MonthlyPass.setGiaOtoThang(cfg.giaOtoThang);
        MonthlyPass.setGiaXeMayTuan(cfg.giaXeMayTuan);
        MonthlyPass.setGiaXeMayThang(cfg.giaXeMayThang);

        return new int[]{cfg.sucChuaOto, cfg.sucChuaXeMay};
    }

    public void luuCauHinhHeThong(int sucChuaOto, int sucChuaXeMay) {
        dao.luuCauHinh(sucChuaOto, sucChuaXeMay);
    }

    // Đặt lại các xe có gio_ra IS NULL lên đúng ô đỗ khi khởi động lại app
    public void khoiPhucXeDangDoLenBai(List<ParkingSlot> dsSlotOto, List<ParkingSlot> baiXeMay) {
        for (ParkingTicket ve : danhSachVe) {
            if (!ve.isActive()) continue;
            List<ParkingSlot> nguon = ve.getMaViTri().startsWith("A") ? dsSlotOto : baiXeMay;
            for (ParkingSlot slot : nguon) {
                if (slot.getId().equals(ve.getMaViTri()) && slot.isEmpty()) {
                    slot.parkVehicle(ve.getVehicle(), ve.getGioVao());
                    break;
                }
            }
        }
    }

    private String sinhMaVeLuotMoi() {
        boDemVeLuot++;
        return String.format("VL-%04d", boDemVeLuot);
    }

    private String sinhMaVeDinhKyMoi() {
        boDemMaVeDinhKy++;
        return String.format("VT-%04d", boDemMaVeDinhKy);
    }

    public String xemTruocMaVeDinhKyTiepTheo() {
        return String.format("VT-%04d", boDemMaVeDinhKy + 1);
    }

    public List<MonthlyPass> getDanhSachVeDinhKy() {
        return new ArrayList<>(danhSachVeDinhKy);
    }

    // tìm vé định kỳ còn hạn theo biển số
    public MonthlyPass timVeDinhKyHieuLuc(String bienSo) {
        if (bienSo == null || bienSo.trim().isEmpty()) return null;
        String bienChuan = chuanHoaBienSo(bienSo);
        for (MonthlyPass ve : danhSachVeDinhKy) {
            if (ve.isConHieuLuc() && chuanHoaBienSo(ve.getBienSo()).equals(bienChuan)) {
                return ve;
            }
        }
        return null;
    }

    // tìm vé định kỳ còn hạn khớp cả biển số lẫn loại xe
    public MonthlyPass timVeDinhKyHieuLuc(String bienSo, String loaiXe) {
        MonthlyPass ve = timVeDinhKyHieuLuc(bienSo);
        if (ve != null && ve.getLoaiXe().equalsIgnoreCase(loaiXe)) {
            return ve;
        }
        return null;
    }

    public MonthlyPass dangKyVeDinhKy(String bienSo, String loaiXe, String chuXe,
                                      String soDienThoai, String loaiVe) {
        // chặn đăng ký trùng biển số nếu đang có vé còn hạn
        MonthlyPass dangHoatDong = timVeDinhKyHieuLuc(bienSo);
        if (dangHoatDong != null) {
            throw new IllegalArgumentException(
                    "Biển số " + bienSo.trim().toUpperCase(java.util.Locale.ROOT)
                            + " đang có vé hoạt động (" + dangHoatDong.getMaVe()
                            + ").\nHãy chọn vé đó để gia hạn!"
            );
        }
        // chặn nếu biển số đang gửi trong bãi với loại xe khác
        String bienChuan = chuanHoaBienSo(bienSo);
        for (ParkingTicket ve : danhSachVe) {
            if (ve.isActive()
                    && chuanHoaBienSo(ve.getVehicle().getBienSo()).equals(bienChuan)
                    && !ve.getVehicle().getLoaiXe().equalsIgnoreCase(loaiXe)) {
                throw new IllegalArgumentException(
                        "Biển số " + bienSo.trim().toUpperCase(java.util.Locale.ROOT)
                                + " hiện đang gửi trong bãi ở khu " + ve.getVehicle().getLoaiXe()
                                + ", không thể đăng ký vé định kỳ cho " + loaiXe + "!"
                );
            }
        }
        MonthlyPass veMoi = new MonthlyPass(
                sinhMaVeDinhKyMoi(), bienSo, loaiXe, chuXe, soDienThoai, loaiVe, LocalDate.now()
        );
        dao.themVeDinhKy(veMoi);
        dao.themGiaoDichVeDinhKy(veMoi.getMaVe(), "DANG_KY", veMoi.getPhiDaThu(), LocalDateTime.now(), nguoiDungHienTai);

        danhSachVeDinhKy.add(0, veMoi); // đưa vé mới lên đầu
        doanhThuVeDinhKyHomNay += veMoi.getPhiDaThu(); // cộng luôn vào doanh thu hôm nay
        dongBoVeDangGuiVoiVeDinhKy(veMoi);
        return veMoi;
    }

    // Lưu chỉnh sửa tên chủ xe / SĐT của vé định kỳ xuống MySQL
    public void capNhatThongTinVeDinhKy(MonthlyPass ve) {
        if (ve == null) return;
        dao.capNhatVeDinhKy(ve);
    }

    public long giaHanVeDinhKy(MonthlyPass ve) {
        // chặn gia hạn vé cũ đã hết hạn nếu biển số này đang có một vé khác còn hiệu lực
        MonthlyPass veTrung = timVeDinhKyHieuLuc(ve.getBienSo());
        if (veTrung != null && veTrung != ve) {
            throw new IllegalArgumentException(
                    "Biển số " + ve.getBienSo() + " đang có vé hoạt động (" + veTrung.getMaVe() + "), không thể gia hạn vé cũ!"
            );
        }
        long phi = ve.giaHan();
        dao.capNhatVeDinhKy(ve);
        dao.themGiaoDichVeDinhKy(ve.getMaVe(), "GIA_HAN", phi, LocalDateTime.now(), nguoiDungHienTai);

        doanhThuVeDinhKyHomNay += phi;
        dongBoVeDangGuiVoiVeDinhKy(ve);
        return phi;
    }

    // nếu xe đang gửi trong bãi rồi mới đi đăng ký/gia hạn -> tự áp dụng miễn phí ngay và đồng bộ DB
    private void dongBoVeDangGuiVoiVeDinhKy(MonthlyPass pass) {
        String bienPass = chuanHoaBienSo(pass.getBienSo());
        for (ParkingTicket ve : danhSachVe) {
            if (ve.isActive()
                    && chuanHoaBienSo(ve.getVehicle().getBienSo()).equals(bienPass)
                    && ve.getVehicle().getLoaiXe().equalsIgnoreCase(pass.getLoaiXe())) {
                ve.ganVeDinhKy(pass);
                dao.capNhatThongTinVeGuiXe(ve);
            }
        }
    }

    public ParkingTicket timVeDangGui(String maViTri) {
        for (ParkingTicket ve : danhSachVe) {
            if (ve.isActive() && ve.getMaViTri().equals(maViTri)) {
                return ve;
            }
        }
        return null;
    }

    public ParkingTicket checkIn(ParkingSlot slot, Vehicle xe) {
        if (!slot.isEmpty()) {
            throw new IllegalStateException("Vị trí đã có xe!");
        }
        if (xe == null) {
            throw new IllegalArgumentException("Xe không hợp lệ!");
        }
        // chặn trùng biển số đang gửi trong bãi
        String bienMoi = chuanHoaBienSo(xe.getBienSo());
        for (ParkingTicket veDangGui : danhSachVe) {
            if (veDangGui.isActive()) {
                String bienCu = chuanHoaBienSo(veDangGui.getVehicle().getBienSo());
                if (bienMoi.equals(bienCu)) {
                    String viTriTrung = veDangGui.getMaViTri().startsWith("A")
                            ? "Khu Ô tô - " + veDangGui.getMaViTri()
                            : "Khu Xe máy";
                    throw new IllegalArgumentException(
                            "Biển số " + xe.getBienSo().toUpperCase(java.util.Locale.ROOT)
                                    + " đang gửi trong bãi (" + viTriTrung + ")!"
                    );
                }
            }
        }
        // chặn nếu biển số đã có vé định kỳ của loại xe khác
        kiemTraLechLoaiXeVoiVeDinhKy(xe);

        slot.parkVehicle(xe);
        MonthlyPass veDK = timVeDinhKyHieuLuc(xe.getBienSo(), xe.getLoaiXe());
        String maVeLuot = (veDK == null) ? sinhMaVeLuotMoi() : null;
        ParkingTicket ve = new ParkingTicket(xe, slot.getId(), slot.getThoiGianVao(), veDK, maVeLuot);

        dao.themVeGuiXe(ve);
        danhSachVe.add(ve);
        return ve;
    }

    public ParkingTicket checkOut(ParkingSlot slot) {
        if (slot.isEmpty()) {
            throw new IllegalStateException("Vị trí đang trống!");
        }
        for (ParkingTicket ve : danhSachVe) {
            if (ve.isActive() && ve.getMaViTri().equals(slot.getId())) {
                MonthlyPass veDK = timVeDinhKyHieuLuc(ve.getVehicle().getBienSo(), ve.getVehicle().getLoaiXe());
                if (veDK != null) {
                    ve.ganVeDinhKy(veDK);
                }
                ve.checkout(LocalDateTime.now());
                dao.capNhatCheckoutVeGuiXe(ve, nguoiDungHienTai);
                slot.removeVehicle();
                return ve;
            }
        }
        throw new IllegalStateException("Không tìm thấy vé đang gửi!");
    }

    public int getSoLuotGui() {
        return danhSachVe.size();
    }

    public int getSoXeDangGui() {
        int dem = 0;
        for (ParkingTicket ve : danhSachVe) {
            if (ve.isActive()) dem++;
        }
        return dem;
    }

    public long getDoanhThuHomNay() {
        long tongTien = doanhThuVeDinhKyHomNay;
        LocalDate homNay = LocalDate.now();
        for (ParkingTicket ve : danhSachVe) {
            if (!ve.isActive() && ve.getGioRa().toLocalDate().equals(homNay)) {
                tongTien += ve.getPhiGui();
            }
        }
        return tongTien;
    }

    public long getDoanhThuVeDinhKyHomNay() {
        return doanhThuVeDinhKyHomNay;
    }

    public long getDoanhThuVeLuotOtoHomNay() {
        long tong = 0;
        LocalDate homNay = LocalDate.now();
        for (ParkingTicket ve : danhSachVe) {
            if (!ve.isActive() && !ve.isVeDinhKy()
                    && ve.getGioRa().toLocalDate().equals(homNay)
                    && ve.getVehicle() instanceof Car) {
                tong += ve.getPhiGui();
            }
        }
        return tong;
    }

    public long getDoanhThuVeLuotXeMayHomNay() {
        long tong = 0;
        LocalDate homNay = LocalDate.now();
        for (ParkingTicket ve : danhSachVe) {
            if (!ve.isActive() && !ve.isVeDinhKy()
                    && ve.getGioRa().toLocalDate().equals(homNay)
                    && !(ve.getVehicle() instanceof Car)) {
                tong += ve.getPhiGui();
            }
        }
        return tong;
    }
    //thống kê doanh thu và lượt gửi theo khoảng ngày trực tiếp từ MySQL
    public ParkingDAO.RevenueSummary getThongKeTheoKhoangNgay(LocalDate tuNgay, LocalDate denNgay) {
        return dao.docThongKeDoanhThu(tuNgay, denNgay);
    }

    //doanh thu từng ngày trong n ngày gần nhất cho biểu đồ cột
    public Map<LocalDate, Long> getDoanhThuTheoNgay(int soNgay) {
        return dao.docDoanhThuTheoNgay(soNgay);
    }
    public List<ParkingDAO.RevenueRecord> getChiTietGiaoDichThu(LocalDate tuNgay, LocalDate denNgay) {
        return dao.docChiTietGiaoDichThu(tuNgay, denNgay);
    }

    public ArrayList<ParkingTicket> getDanhSachVe() {
        return new ArrayList<>(danhSachVe);
    }

    public void suaThongTinXe(ParkingSlot slot, Vehicle xeMoi) {
        if (slot == null || slot.isEmpty()) {
            throw new IllegalStateException("Vị trí không có xe!");
        }
        if (xeMoi == null || xeMoi.getBienSo() == null || xeMoi.getBienSo().trim().isEmpty()) {
            throw new IllegalArgumentException("Biển số không hợp lệ!");
        }
        ParkingTicket veCanSua = null;
        for (ParkingTicket ve : danhSachVe) {
            if (ve.isActive() && ve.getMaViTri().equals(slot.getId())) {
                veCanSua = ve;
                break;
            }
        }
        if (veCanSua == null) {
            throw new IllegalStateException("Không tìm thấy vé đang gửi!");
        }
        String bienMoi = chuanHoaBienSo(xeMoi.getBienSo());
        for (ParkingTicket ve : danhSachVe) {
            if (ve.isActive() && ve != veCanSua) {
                String bienCu = chuanHoaBienSo(ve.getVehicle().getBienSo());
                if (bienMoi.equals(bienCu)) {
                    throw new IllegalArgumentException("Biển số đã tồn tại trong bãi!");
                }
            }
        }
        kiemTraLechLoaiXeVoiVeDinhKy(xeMoi);
        slot.capNhatXe(xeMoi);
        veCanSua.capNhatXe(xeMoi);

        MonthlyPass veDKMoi = timVeDinhKyHieuLuc(xeMoi.getBienSo(), xeMoi.getLoaiXe());
        veCanSua.ganVeDinhKy(veDKMoi);
        if (veDKMoi == null && "----".equals(veCanSua.getMaVeHienThi())) {
            veCanSua.setMaVeLuot(sinhMaVeLuotMoi());
        }
        dao.capNhatThongTinVeGuiXe(veCanSua);
    }

    private void kiemTraLechLoaiXeVoiVeDinhKy(Vehicle xe) {
        MonthlyPass veDK = timVeDinhKyHieuLuc(xe.getBienSo());
        if (veDK != null && !veDK.getLoaiXe().equalsIgnoreCase(xe.getLoaiXe())) {
            throw new IllegalArgumentException(
                    "Biển số " + xe.getBienSo().toUpperCase(java.util.Locale.ROOT)
                            + " đã có vé định kỳ cho " + veDK.getLoaiXe()
                            + " (" + veDK.getMaVe() + "), không thể áp dụng cho " + xe.getLoaiXe() + "!"
            );
        }
    }

    private String chuanHoaBienSo(String bienSo) {
        return bienSo.toUpperCase(java.util.Locale.ROOT)
                .replaceAll("[\\s.-]", "");
    }
}
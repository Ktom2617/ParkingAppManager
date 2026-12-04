package code;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class ParkingManager {
    private ArrayList<ParkingTicket> danhSachVe = new ArrayList<>();
//ds quản lý vé đinh kỳ
    private ArrayList<MonthlyPass> danhSachVeDinhKy = new ArrayList<>();
    private int boDemMaVeDinhKy = 0;
    private int boDemVeLuot = 0; // bộ đếm riêng cho vé lượt
    private String sinhMaVeLuotMoi() {
        boDemVeLuot++;
        return String.format("VL-%04d", boDemVeLuot);
    }
    private long doanhThuVeDinhKyHomNay = 0;

    public ParkingManager() {
        taoDuLieuMauVeDinhKy();
    }

    //demo
    private void taoDuLieuMauVeDinhKy() {
        LocalDate homNay = LocalDate.now();
        danhSachVeDinhKy.add(new MonthlyPass(sinhMaVeDinhKyMoi(), "30A-69696", "Ô tô", "Nguyễn Tiến Đạt",
                "0936363636", "Vé tháng", homNay.minusDays(5), homNay.plusDays(25)));
        danhSachVeDinhKy.add(new MonthlyPass(sinhMaVeDinhKyMoi(), "37B1-54321", "Xe máy", "Hoàng Minh Hải",
                "0937373737", "Vé tuần", homNay.minusDays(5), homNay.plusDays(2)));
        danhSachVeDinhKy.add(new MonthlyPass(sinhMaVeDinhKyMoi(), "18A-36367", "Ô tô", "Vũ Việt Anh",
                "0987654321", "Vé tháng", homNay.minusDays(40), homNay.minusDays(10)));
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

    //tìm vé định kỳ còn hạn theo biển số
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

    //tìm vé định kỳ còn hạn khớp cả biển số lẫn loại xe
    public MonthlyPass timVeDinhKyHieuLuc(String bienSo, String loaiXe) {
        MonthlyPass ve = timVeDinhKyHieuLuc(bienSo);
        if (ve != null && ve.getLoaiXe().equalsIgnoreCase(loaiXe)) {
            return ve;
        }
        return null;
    }

    public MonthlyPass dangKyVeDinhKy(String bienSo, String loaiXe, String chuXe,
                                      String soDienThoai, String loaiVe) {
        //chặn đăng ký trùng biển số nếu đang có vé còn hạn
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
        danhSachVeDinhKy.add(0, veMoi); //đưa vé mới lên đầu
        doanhThuVeDinhKyHomNay += veMoi.getPhiDaThu(); //cộng luôn vào doanh thu hôm nay
        dongBoVeDangGuiVoiVeDinhKy(veMoi);
        return veMoi;
    }

    public long giaHanVeDinhKy(MonthlyPass ve) {
        //chặn gia hạn vé cũ đã hết hạn nếu biển số này đang có một vé khác còn hiệu lực
        MonthlyPass veTrung = timVeDinhKyHieuLuc(ve.getBienSo());
        if (veTrung != null && veTrung != ve) {
            throw new IllegalArgumentException(
                    "Biển số " + ve.getBienSo() + " đang có vé hoạt động (" + veTrung.getMaVe() + "), không thể gia hạn vé cũ!"
            );
        }
        long phi = ve.giaHan();
        doanhThuVeDinhKyHomNay += phi;
        dongBoVeDangGuiVoiVeDinhKy(ve);
        return phi;
    }

    //nếu xe đang gửi trong bãi rồi mới đi đăng ký/gia hạn -> tự áp dụng miễn phí ngay
    private void dongBoVeDangGuiVoiVeDinhKy(MonthlyPass pass) {
        String bienPass = chuanHoaBienSo(pass.getBienSo());
        for (ParkingTicket ve : danhSachVe) {
            if (ve.isActive()
                    && chuanHoaBienSo(ve.getVehicle().getBienSo()).equals(bienPass)
                    && ve.getVehicle().getLoaiXe().equalsIgnoreCase(pass.getLoaiXe())) {
                ve.ganVeDinhKy(pass);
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

    public ParkingTicket checkIn(ParkingSlot slot, Vehicle xe){
        if(!slot.isEmpty()){
            throw new IllegalStateException("Vị trí đã có xe!");
        }
        if (xe==null){
            throw new IllegalArgumentException("Xe không hợp lệ!");
        }
        //cặn trùng biển số đang gửi trong bãi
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
        //tự động kiểm tra xem xe vào bãi có vé định kỳ còn hạn không
        MonthlyPass veDK = timVeDinhKyHieuLuc(xe.getBienSo(), xe.getLoaiXe());
        String maVeLuot = (veDK == null) ? sinhMaVeLuotMoi() : null; // chỉ sinh mã lượt nếu không có vé định kỳ
        ParkingTicket ve = new ParkingTicket(xe, slot.getId(), slot.getThoiGianVao(), veDK, maVeLuot);
        danhSachVe.add(ve);
        return ve;
    }

    public ParkingTicket checkOut(ParkingSlot slot){
        if(slot.isEmpty()){
            throw new IllegalStateException("Vị trí đang trống!");
        }
        for(ParkingTicket ve:danhSachVe){
            if(ve.isActive()&&ve.getMaViTri().equals(slot.getId())){
                //kiểm tra lại lần cuối phòng trường hợp vừa đăng ký/gia hạn xong trước khi ra
                MonthlyPass veDK = timVeDinhKyHieuLuc(ve.getVehicle().getBienSo(), ve.getVehicle().getLoaiXe());
                if (veDK != null) {
                    ve.ganVeDinhKy(veDK);
                }
                ve.checkout(LocalDateTime.now());
                slot.removeVehicle();
                return ve;
            }
        }
        throw new IllegalStateException("Không tìm thấy vé đang gửi!");
    }

    public int getSoLuotGui() {
        return danhSachVe.size();
    }

    public int getSoXeDangGui(){
        int dem=0;
        for(ParkingTicket ve : danhSachVe){
            if (ve.isActive()){
                dem++;
            }
        }
        return dem;
    }

    public long getDoanhThuHomNay() {
        long tongTien = doanhThuVeDinhKyHomNay;
        LocalDate homNay = LocalDate.now();
        for (ParkingTicket ve : danhSachVe) {
            if (!ve.isActive() && ve.getGioRa().toLocalDate().equals(homNay)) {//kiểm tra xe được trả trong hôm nay.
                tongTien += ve.getPhiGui();
            }
        }
        return tongTien;
    }

    //tách doanh thu vé định kỳ hôm nay cho tab Thống kê
    public long getDoanhThuVeDinhKyHomNay() {
        return doanhThuVeDinhKyHomNay;
    }

    //tách doanh thu vé lượt Ô tô đã trả trong hôm nay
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

    //tách doanh thu vé lượt Xe máy đã trả trong hôm nay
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

    public ArrayList<ParkingTicket> getDanhSachVe() {
        return new ArrayList<>(danhSachVe);
    }

    public void suaThongTinXe(ParkingSlot slot, Vehicle xeMoi) {//edit xe đang gửi
        // 1. Kiem tra du lieu
        if (slot == null || slot.isEmpty()) {
            throw new IllegalStateException("Vị trí không có xe!");
        }
        if (xeMoi == null || xeMoi.getBienSo() == null
                || xeMoi.getBienSo().trim().isEmpty()) {
            throw new IllegalArgumentException("Biển số không hợp lệ!");
        }
        // 2. Tim ve dang gui cua vi tri
        ParkingTicket veCanSua = null;
        for (ParkingTicket ve : danhSachVe) {
            if (ve.isActive() && ve.getMaViTri().equals(slot.getId())) {
                veCanSua = ve;
                break;
            }
        }
        if (veCanSua == null) {
            throw new IllegalStateException(
                    "Không tìm thấy vé đang gửi!"
            );
        }
        // 3. Kiem tra bien so co trung voi xe khac khong
        String bienMoi = chuanHoaBienSo(xeMoi.getBienSo());
        for (ParkingTicket ve : danhSachVe) {
            if (ve.isActive() && ve != veCanSua) {
                String bienCu = chuanHoaBienSo(ve.getVehicle().getBienSo());
                if (bienMoi.equals(bienCu)) {
                    throw new IllegalArgumentException(
                            "Biển số đã tồn tại trong bãi!"
                    );
                }
            }
        }
        // 4. Cap nhat dong bo
        // chặn nếu biển số đã có vé định kỳ của loại xe khác
        kiemTraLechLoaiXeVoiVeDinhKy(xeMoi);
        slot.capNhatXe(xeMoi);
        veCanSua.capNhatXe(xeMoi);
        //cập nhật lại liên kết vé định kỳ theo biển số/loại xe mới
        MonthlyPass veDKMoi = timVeDinhKyHieuLuc(xeMoi.getBienSo(), xeMoi.getLoaiXe());
        veCanSua.ganVeDinhKy(veDKMoi);
        //nếu trước đó là xe vé tháng, chưa có mã lượt -> cấp mã lượt
        if (veDKMoi == null && "----".equals(veCanSua.getMaVeHienThi())) {
            veCanSua.setMaVeLuot(sinhMaVeLuotMoi());
        }
    }
    //chặn nhận hoặc sửa thành loại xe khác với vé định kỳ đang có hiệu lực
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
//xu ly ticket
package code;
import java.time.LocalDateTime;

public class ParkingTicket {
    private Vehicle vehicle;
    private String maViTri;
    private LocalDateTime gioVao;
    private LocalDateTime gioRa;
    private long phiGui;
    private String maVeDinhKy;
    private String loaiVeDinhKy;
    private String maVeLuot;
    private int dbId = -1; //khóa chính trong bảng ve_gui_xe

    public ParkingTicket(Vehicle vehicle, String maViTri, LocalDateTime gioVao){//constructỏ
        this(vehicle, maViTri, gioVao, null, null);
    }

    //constructor nạp chồng nhận thêm vé định kỳ
    public ParkingTicket(Vehicle vehicle, String maViTri, LocalDateTime gioVao, MonthlyPass veDinhKy){
        this(vehicle, maViTri, gioVao, veDinhKy, null);
    }

    //constructor đầy đủ nhận cả vé định kỳ hoặc mã vé lượt
    public ParkingTicket(Vehicle vehicle, String maViTri, LocalDateTime gioVao, MonthlyPass veDinhKy, String maVeLuot){
        this.vehicle=vehicle;
        this.maViTri=maViTri;
        this.gioVao=gioVao;
        this.gioRa=null;
        this.phiGui=0;
        this.maVeLuot = maVeLuot;
        ganVeDinhKy(veDinhKy);
    }

    //constructor khôi phục nguyên trạng bản ghi từ MySQL
    public ParkingTicket(int dbId, Vehicle vehicle, String maViTri, LocalDateTime gioVao,
                         LocalDateTime gioRa, long phiGui, String maVeDinhKy,
                         String loaiVeDinhKy, String maVeLuot) {
        this.dbId = dbId;
        this.vehicle = vehicle;
        this.maViTri = maViTri;
        this.gioVao = gioVao;
        this.gioRa = gioRa;
        this.phiGui = phiGui;
        this.maVeDinhKy = maVeDinhKy;
        this.loaiVeDinhKy = loaiVeDinhKy;
        this.maVeLuot = maVeLuot;
    }

    public int getDbId() { return dbId; }
    public void setDbId(int dbId) { this.dbId = dbId; }
    public String getMaVeLuot() { return maVeLuot; }

    //gắn hoặc gỡ trạng thái vé định kỳ cho lượt gửi này
    public void ganVeDinhKy(MonthlyPass veDinhKy) {
        if (veDinhKy != null && veDinhKy.isConHieuLuc()) {
            this.maVeDinhKy = veDinhKy.getMaVe();
            this.loaiVeDinhKy = veDinhKy.getLoaiVe();
        } else {
            this.maVeDinhKy = null;
            this.loaiVeDinhKy = null;
        }
    }
    public void setMaVeLuot(String maVeLuot) {
        this.maVeLuot = maVeLuot;
    }

    //trả về id hiển thị đồng bộ cho cả historypanel, bảng xe máy và SlotDetailPanel
    public String getMaVeHienThi() {
        if (isVeDinhKy()) {
            return maVeDinhKy;
        }
        return (maVeLuot != null) ? maVeLuot : "----";
    }

    public boolean isVeDinhKy() {
        return maVeDinhKy != null;
    }

    public String getMaVeDinhKy() {
        return maVeDinhKy;
    }

    public String getLoaiVeDinhKy() {
        return loaiVeDinhKy;
    }

    public boolean isActive(){//nếu hợp lệ
        return gioRa==null;
    }
    public void checkout(LocalDateTime gioRa){//cho xe ra
        if(!isActive()){
            throw new IllegalStateException("Vé đã được checkout");
        }
        if(gioRa==null||gioRa.isBefore(gioVao)){
            throw new IllegalArgumentException("Giờ ra không hợp lệ");
        }
        //miễn phí lượt nếu xe có vé định kỳ còn hạn
        this.phiGui = isVeDinhKy() ? 0 : vehicle.tinhPhi(gioVao,gioRa);
        this.gioRa=gioRa;
    }
    public void capNhatXe(Vehicle xeMoi) {//edit xe đang gửi
        if (!isActive()) {
            throw new IllegalStateException(
                    "Không thể sửa vé đã trả xe!"
            );
        }
        if (xeMoi == null) {
            throw new IllegalArgumentException("Xe mới không hợp lệ!");
        }
        this.vehicle = xeMoi;
    }
    //các hàm getter
    public Vehicle getVehicle(){
        return vehicle;
    }
    public String getMaViTri(){
        return maViTri;
    }
    public LocalDateTime getGioVao(){
        return gioVao;
    }
    public LocalDateTime getGioRa() {
        return gioRa;
    }
    public long getPhiGui() {
        return phiGui;
    }
}
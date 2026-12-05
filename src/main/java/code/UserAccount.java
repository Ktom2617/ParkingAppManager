package code;

// VE MODEL TÀI KHOẢN NGƯỜI DÙNG (ADMIN / STAFF)
public class UserAccount {
    private final int id;
    private final String tenDangNhap;
    private final String hoTen;
    private final String vaiTro; // "ADMIN" hoặc "STAFF"
    private final boolean trangThai; // true = hoạt động, false = đã khóa

    public UserAccount(int id, String tenDangNhap, String hoTen, String vaiTro, boolean trangThai) {
        this.id = id;
        this.tenDangNhap = tenDangNhap;
        this.hoTen = hoTen;
        this.vaiTro = vaiTro;
        this.trangThai = trangThai;
    }

    public int getId() { return id; }
    public String getTenDangNhap() { return tenDangNhap; }
    public String getHoTen() { return hoTen; }
    public String getVaiTro() { return vaiTro; }
    public boolean isHoatDong() { return trangThai; }
    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(vaiTro); }

    public String getTenVaiTroHienThi() {
        return isAdmin() ? "Quản lý" : "Nhân viên trực bãi";
    }

    //lấy 2 chữ cái viết tắt cho Avatar placeholder (VD: "Nhan vien" -> "NV", "Admin" -> "AD")
    public String getChuCaiDau() {
        if (hoTen == null || hoTen.trim().isEmpty()) return "??";
        String[] tu = hoTen.trim().split("\\s+");
        if (tu.length == 1) {
            String s = tu[0].toUpperCase();
            return s.length() >= 2 ? s.substring(0, 2) : s;
        }
        String truoc = tu[tu.length - 2].substring(0, 1).toUpperCase();
        String cuoi = tu[tu.length - 1].substring(0, 1).toUpperCase();
        return truoc + cuoi;
    }
}
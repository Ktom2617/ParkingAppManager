package code;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

//LỚP TRUY XUẤT DỮ LIỆU BẢNG TAI_KHOAN (MYSQL)
public class AccountDAO {

    // Băm mật khẩu bằng SHA-256 (ra chuỗi hex 64 ký tự chữ thường giống hàm SHA2 của MySQL)
    public static String bamMatKhau(String matKhau) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(matKhau.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(64);
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new RuntimeException("Không hỗ trợ SHA-256", ex);
        }
    }

    //xác thực đăng nhập
    public UserAccount dangNhap(String tenDangNhap, String matKhau) {
        String sql = "SELECT id, ten_dang_nhap, mat_khau_hash, ho_ten, vai_tro, trang_thai "
                + "FROM tai_khoan WHERE ten_dang_nhap = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Sai tên đăng nhập hoặc mật khẩu!");
                }
                String hashDB = rs.getString("mat_khau_hash");
                if (!hashDB.equalsIgnoreCase(bamMatKhau(matKhau))) {
                    throw new IllegalArgumentException("Sai tên đăng nhập hoặc mật khẩu!");
                }
                boolean hoatDong = rs.getInt("trang_thai") == 1;
                if (!hoatDong) {
                    throw new IllegalStateException("Tài khoản này đã bị khóa! Liên hệ Quản lý.");
                }
                return new UserAccount(
                        rs.getInt("id"),
                        rs.getString("ten_dang_nhap"),
                        rs.getString("ho_ten"),
                        rs.getString("vai_tro"),
                        true
                );
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Lỗi kết nối khi đăng nhập: " + ex.getMessage(), ex);
        }
    }

    public boolean kiemTraMatKhau(int id, String matKhauCu) {
        String sql = "SELECT mat_khau_hash FROM tai_khoan WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("mat_khau_hash").equalsIgnoreCase(bamMatKhau(matKhauCu));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Lỗi kiểm tra mật khẩu: " + ex.getMessage(), ex);
        }
        return false;
    }

    public void doiMatKhau(int id, String matKhauMoi) {
        String sql = "UPDATE tai_khoan SET mat_khau_hash = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bamMatKhau(matKhauMoi));
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không thể đổi mật khẩu: " + ex.getMessage(), ex);
        }
    }

    //phuc vu tab Quản lý tài khoản trong SettingsPanel
    public List<UserAccount> docTatCaTaiKhoan() {
        List<UserAccount> ds = new ArrayList<>();
        String sql = "SELECT id, ten_dang_nhap, ho_ten, vai_tro, trang_thai FROM tai_khoan ORDER BY id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new UserAccount(
                        rs.getInt("id"),
                        rs.getString("ten_dang_nhap"),
                        rs.getString("ho_ten"),
                        rs.getString("vai_tro"),
                        rs.getInt("trang_thai") == 1
                ));
            }
        } catch (SQLException ex) {
            System.err.println("Lỗi đọc danh sách tài khoản: " + ex.getMessage());
        }
        return ds;
    }

    public void themTaiKhoan(String tenDangNhap, String matKhau, String hoTen, String vaiTro) {
        String user = tenDangNhap.trim();
        String sqlCheck = "SELECT 1 FROM tai_khoan WHERE ten_dang_nhap = ?";
        String sqlInsert = "INSERT INTO tai_khoan (ten_dang_nhap, mat_khau_hash, ho_ten, vai_tro, trang_thai) "
                + "VALUES (?, ?, ?, ?, 1)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {
                psCheck.setString(1, user);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        throw new IllegalArgumentException("Tên đăng nhập '" + user + "' đã tồn tại!");
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                ps.setString(1, user);
                ps.setString(2, bamMatKhau(matKhau));
                ps.setString(3, hoTen.trim());
                ps.setString(4, vaiTro);
                ps.executeUpdate();
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không thể tạo tài khoản: " + ex.getMessage(), ex);
        }
    }

    public void capNhatTrangThai(int id, boolean hoatDong) {
        String sql = "UPDATE tai_khoan SET trang_thai = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hoatDong ? 1 : 0);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Không thể cập nhật trạng thái tài khoản: " + ex.getMessage(), ex);
        }
    }
    public void xoaTaiKhoan(int id) {
        String sql = "DELETE FROM tai_khoan WHERE id = ? AND vai_tro != 'ADMIN'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int dong = ps.executeUpdate();
            if (dong == 0) {
                throw new IllegalArgumentException("Không thể xóa tài khoản Quản lý!");
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Không thể xóa tài khoản: " + ex.getMessage(), ex);
        }
    }
}
package code;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

//XUẤT BÁO CÁO DOANH THU TỔNG HỢP + CHI TIẾT GIAO DỊCH RA FILE CSV
public class RevenueCsvExporter {
    private static final DateTimeFormatter DF_GIO = DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy");
    private static final DateTimeFormatter DF_FILE = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public static void xuatBaoCao(Component parent, String moTaKy,
                                  ParkingDAO.RevenueSummary tongHop,
                                  List<ParkingDAO.RevenueRecord> chiTiet) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Lưu báo cáo doanh thu (.csv)");
        chooser.setFileFilter(new FileNameExtensionFilter("Tệp CSV (*.csv)", "csv"));
        chooser.setSelectedFile(new File("BaoCaoDoanhThu_" + LocalDateTime.now().format(DF_FILE) + ".csv"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }

        if (file.exists()) {
            int chon = JOptionPane.showConfirmDialog(parent,
                    "Tệp '" + file.getName() + "' đã tồn tại. Bạn có muốn ghi đè không?",
                    "Xác nhận ghi đè", JOptionPane.YES_NO_OPTION);
            if (chon != JOptionPane.YES_OPTION) return;
        }

        try (BufferedWriter w = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            // Ghi BOM để Microsoft Excel nhận diện đúng UTF-8 tiếng Việt
            w.write('\uFEFF');

            // 1. Phần đầu & bảng tổng hợp
            w.write("BÁO CÁO DOANH THU BÃI ĐỖ XE\r\n");
            w.write("Kỳ báo cáo," + csv(moTaKy) + "\r\n");
            w.write("Thời điểm xuất," + csv(LocalDateTime.now().format(DF_GIO)) + "\r\n\r\n");

            w.write("I. TỔNG HỢP DOANH THU\r\n");
            w.write("Hạng mục,Giá trị\r\n");
            w.write("Doanh thu vé lượt Ô tô (VNĐ)," + tongHop.doanhThuOto + "\r\n");
            w.write("Doanh thu vé lượt Xe máy (VNĐ)," + tongHop.doanhThuXeMay + "\r\n");
            w.write("Doanh thu vé định kỳ (VNĐ)," + tongHop.doanhThuVeDinhKy + "\r\n");
            w.write("TỔNG DOANH THU (VNĐ)," + tongHop.getTongDoanhThu() + "\r\n");
            w.write("Tổng lượt xe vào," + tongHop.soLuotVao + "\r\n");
            w.write("Tổng lượt xe đã trả," + tongHop.soLuotDaTra + "\r\n\r\n");

            // 2. Bảng kê chi tiết từng giao dịch thu tiền
            w.write("II. CHI TIẾT GIAO DỊCH THU TIỀN (" + chiTiet.size() + " giao dịch)\r\n");
            w.write("STT,Thời gian,Mã vé,Biển số,Loại xe,Nguồn thu,Số tiền (VNĐ),Nhân viên thu\r\n");

            int stt = 1;
            for (ParkingDAO.RevenueRecord r : chiTiet) {
                String gio = (r.thoiGian != null) ? r.thoiGian.format(DF_GIO) : "--";
                w.write(stt++ + ","
                        + csv(gio) + ","
                        + csv(r.maVe) + ","
                        + csv(r.bienSo) + ","
                        + csv(r.loaiXe) + ","
                        + csv(r.nguonThu) + ","
                        + r.soTien + ","
                        + csv(r.nguoiThu) + "\r\n");
            }

            ToastNotification.success(parent, "Đã xuất báo cáo: " + file.getName());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent,
                    "Không thể ghi tệp CSV: " + ex.getMessage(),
                    "Lỗi xuất báo cáo", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String csv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
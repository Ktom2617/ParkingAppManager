package code;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;
import java.awt.*;
//QUẢN LÝ TOÀN BỘ PHIẾU THÔNG TIN GỬI XE
public class SlotDetailPanel extends JPanel {//Định nghĩa từ Jpanel

    // Các thành phần hiển thị của bảng chi tiết
    private JLabel maViTri = new JLabel("--");//phuc vu hien thi ma vi tri
    private JLabel trangThai = new JLabel("CHƯA CHỌN");//phuc vu hien thi trang thai
    private JLabel thongTinViTri = new JLabel("Chọn một ô để xem chi tiết");//phuc vu hien thi thong tin
    private JLabel bienSoHienThi = new JLabel("");//phuc vu hien thi bien so
    private JLabel phiHienThi = new JLabel("0đ");//phuc vu hien thi phi
    private JLabel loaiXeHienThi = new JLabel("--");
    private JLabel gioVaoHienThi = new JLabel("--");
    private JLabel daGuiHienThi = new JLabel("--");

    // Ghi nhớ vị trí đang xem
    private ParkingSlot viTriHienTai;


    public SlotDetailPanel() {
        super(new BorderLayout(0, 15));
        setOpaque(false);

        //Thiết lập màu sắc và font
        maViTri.setFont(AppFonts.display(44f));

        thongTinViTri.setForeground(Color.WHITE);
        thongTinViTri.setFont(AppFonts.body(15f));

        bienSoHienThi.setFont(AppFonts.BienSo(24f));
        bienSoHienThi.setForeground(new Color(17, 20, 22));
        bienSoHienThi.setBackground(new Color(248, 248, 243));
        bienSoHienThi.setOpaque(true);
        bienSoHienThi.setBorder(
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        );
        bienSoHienThi.setVisible(false);//ban đầu chưa chọn ô nào nên ẩn biển số

        phiHienThi.setFont(AppFonts.display(42f));
        phiHienThi.setForeground(new Color(242, 183, 5));
        phiHienThi.setVisible(false);

        loaiXeHienThi.setForeground(Color.WHITE);
        gioVaoHienThi.setForeground(Color.WHITE);

        //Hàng tiêu đề
        JPanel hangTieuDe = new JPanel(new BorderLayout());
        hangTieuDe.setOpaque(false);

        hangTieuDe.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                        0, 0, 1, 0, new Color(50, 58, 63)
                ),
                BorderFactory.createEmptyBorder(0, 0, 14, 0)
        ));

        hangTieuDe.add(maViTri, BorderLayout.WEST);
        hangTieuDe.add(trangThai, BorderLayout.EAST);

        //Khu vực biển số
        JPanel hangBienSo = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0)
        );
        hangBienSo.setOpaque(false);
        hangBienSo.add(bienSoHienThi);

        //Bảng loại xe và giờ vào
        JPanel bangThongTin = new JPanel(
                new GridLayout(3, 2, 10, 12)
        );
        bangThongTin.setOpaque(false);

        JLabel nhanLoaiXe = new JLabel("Loại xe");
        JLabel nhanGioVao = new JLabel("Giờ vào");
        JLabel nhanDaGui = new JLabel("Đã gửi");
        nhanDaGui.setForeground(new Color(152, 162, 168));
        daGuiHienThi.setForeground(Color.WHITE);

        Color mauChuPhu = new Color(152, 162, 168);
        nhanLoaiXe.setForeground(mauChuPhu);
        nhanGioVao.setForeground(mauChuPhu);

        bangThongTin.add(nhanLoaiXe);
        bangThongTin.add(loaiXeHienThi);
        bangThongTin.add(nhanGioVao);
        bangThongTin.add(gioVaoHienThi);
        bangThongTin.add(nhanDaGui);
        bangThongTin.add(daGuiHienThi);

        JPanel khuThongTin = new JPanel(new BorderLayout(0, 10));
        khuThongTin.setOpaque(false);
        khuThongTin.add(thongTinViTri, BorderLayout.NORTH);
        khuThongTin.add(bangThongTin, BorderLayout.CENTER);

        // Khu vực phí gửi xe
        JPanel khuPhi = new JPanel(new BorderLayout(0, 6));
        khuPhi.setOpaque(false);

        khuPhi.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                        1, 0, 0, 0, new Color(50, 58, 63)
                ),
                BorderFactory.createEmptyBorder(14, 0, 0, 0)
        ));

        JLabel nhanPhi = new JLabel("PHÍ HIỆN TẠI");
        nhanPhi.setForeground(mauChuPhu);

        khuPhi.add(nhanPhi, BorderLayout.NORTH);
        khuPhi.add(phiHienThi, BorderLayout.CENTER);

        //Ghép nội dung phiếu
        JPanel noiDungPhieu = new JPanel(new BorderLayout(0, 10));
        noiDungPhieu.setOpaque(false);
        noiDungPhieu.setBorder(
                BorderFactory.createEmptyBorder(8, 0, 12, 0)
        );

        noiDungPhieu.add(hangBienSo, BorderLayout.NORTH);
        noiDungPhieu.add(khuThongTin, BorderLayout.CENTER);
        noiDungPhieu.add(khuPhi, BorderLayout.SOUTH);

        add(hangTieuDe, BorderLayout.NORTH);
        add(noiDungPhieu, BorderLayout.CENTER);

        Timer timerGui = new Timer(1000, e -> {//tính tgian gửi
            capNhatThoiGianGui();
        });
        timerGui.start();
    }
    //hàm setTieuDe để dùng bên ParkingFrame
    public void setTieuDe(String tieuDe) {
        maViTri.setText(tieuDe);
    }

    //cập nhật toàn bộ phiếu theo vị trí được chọn
    public void capNhat(ParkingSlot viTri) {
        capNhat(viTri, null, null);
    }

    public void capNhat(ParkingSlot viTri, MonthlyPass veDinhKy) {
        capNhat(viTri, veDinhKy, null);
    }

    //nạp chồng nhận thêm vé định kỳ hoặc mã vé lượt để hiển thị đồng bộ
    public void capNhat(ParkingSlot viTri, MonthlyPass veDinhKy, String maVeLuot) {
        viTriHienTai = viTri;

        //case 1: Không có ô nào được chọn (Chuyển Tab)
        if (viTri == null) {
            maViTri.setText("--");
            trangThai.setText("CHƯA CHỌN");
            trangThai.setForeground(new Color(177, 161, 161));
            thongTinViTri.setForeground(Color.WHITE);
            thongTinViTri.setText("Chọn một ô để xem chi tiết");

            bienSoHienThi.setVisible(false);
            phiHienThi.setVisible(false);
            loaiXeHienThi.setText("--");
            gioVaoHienThi.setText("--");
            daGuiHienThi.setText("--");
            return;
        }

//        //auto gán tiêu đề cho Ô tô (Xe máy sẽ được ParkingFrame ghi đè sau)
//        if (viTri.getId().startsWith("A")) {
//            maViTri.setText(viTri.getId() + " - Ô TÔ");
//        }

        //case 2: Ô đang trống (Sẵn sàng nhận xe)
        if (viTri.isEmpty()) {
            trangThai.setText("TRỐNG");
            trangThai.setForeground(new Color(31, 230, 71));
            thongTinViTri.setForeground(Color.WHITE);
            thongTinViTri.setText("Sẵn sàng nhận xe.");

            bienSoHienThi.setVisible(false);
            phiHienThi.setVisible(false);
            loaiXeHienThi.setText("--");
            gioVaoHienThi.setText("--");
            daGuiHienThi.setText("--");
        }
        //case 3: Ô đã có xe -> hiển thị chi tiết
        else {
            Vehicle xe = viTri.getVehicle();

            bienSoHienThi.setText(xe.getBienSo());
            bienSoHienThi.setVisible(true);
            loaiXeHienThi.setText(xe.getLoaiXe());

            String gioVao = viTri.getThoiGianVao().format(DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy"));
            gioVaoHienThi.setText(gioVao);
            capNhatThoiGianGui();

            if (veDinhKy != null) {
                //xe có vé định kỳ còn hạn -> hiện nhãn xanh lá + tên chủ xe + phí 0đ
                trangThai.setText(veDinhKy.getLoaiVe().toUpperCase(Locale.ROOT));
                trangThai.setForeground(new Color(31, 230, 71));
                thongTinViTri.setForeground(new Color(31, 230, 71));
                thongTinViTri.setText(veDinhKy.getMaVe() + " - " + veDinhKy.getChuXe());

                phiHienThi.setForeground(new Color(31, 230, 71));
                phiHienThi.setText("0đ (Vé định kỳ)");
            } else {
                //xe vé lượt -> hiện dòng mã vé màu vàng
                trangThai.setText("VÉ LƯỢT");
                trangThai.setForeground(new Color(242, 183, 5));
                thongTinViTri.setForeground(new Color(242, 183, 5));
                String maHienThi = (maVeLuot != null && !maVeLuot.isEmpty()) ? maVeLuot : "----";
                thongTinViTri.setText(maHienThi + " - Vé lượt");

                String tien = String.format(Locale.US, "%,d", viTri.getPhiGui()).replace(",", ".");
                phiHienThi.setForeground(new Color(242, 183, 5));
                phiHienThi.setText(tien + "đ");
            }
            phiHienThi.setVisible(true);
        }
    }


    private void capNhatThoiGianGui() {//tính thời gian gửi của xe để hiển thị
        if (viTriHienTai == null || viTriHienTai.isEmpty()) {
            daGuiHienThi.setText("--");
            return;
        }
        Duration thoiGian = Duration.between(
                viTriHienTai.getThoiGianVao(),
                LocalDateTime.now()
        );

        long tongPhut = Math.max(0, thoiGian.toMinutes());
        long gio = tongPhut / 60;
        long phut = tongPhut % 60;

        if (gio == 0) {
            daGuiHienThi.setText(phut + " phút");
        } else {
            daGuiHienThi.setText(
                    gio + " giờ " + phut + " phút"
            );
        }
    }

}
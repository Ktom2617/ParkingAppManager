package code;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.time.Duration;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.List;
import java.util.ArrayList;

public class ParkingFrame {
    private static JButton nutDangChon = null;//nhớ nút hiện đang được chọn.
    private static javax.swing.border.Border vienGoc = null;//nhớ viền trắng ban đầu của nút đó để có thể khôi phục
    private static ParkingSlot viTriDangChon = null;//nhớ parking slot nào đang đc chon
    private static int sucChuaOtoMax = 12; //sức chứa khu ô tô (đổi động từ tab Cài đặt)
    private static int sucChuaXeMayMax = 50; //sức chứa khu xe máy (đổi động từ tab Cài đặt)
    public static void createWindow(UserAccount nguoiDung) {
        //reset trạng thái tĩnh khi đăng xuất và mở lại cửa sổ mới
        nutDangChon = null;
        vienGoc = null;
        viTriDangChon = null;
//        Color MAU_TRONG = new Color(33, 40, 45);//màu của slot khi empty
//        Color MAU_CO_XE = new Color(72, 68, 45);//màu của slot khi có xe
        //check database trc khi chạy
        String loiDB = DatabaseConnection.kiemTraKetNoi();
        if (loiDB != null) {
            JOptionPane.showMessageDialog(null,
                    "Không kết nối được tới MySQL (parking_manager_db)!\n"
                            + "Hãy bật dịch vụ MySQL và kiểm tra USER/PASSWORD trong DatabaseConnection.java.\n\nChi tiết: " + loiDB,
                    "Lỗi kết nối cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JFrame frame = new JFrame("Parking Manager System - Group 6");//tạo frame cửa số
        frame.setSize(900, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JPanel panel = new TrangCuonPanel(new BorderLayout(15, 15));
        panel.setBackground(new Color(17, 20, 22));//background
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("PARKING MANAGER - PARKING MAP", SwingConstants.CENTER);//title
        title.setFont(AppFonts.display(24f));


        JPanel map = new JPanel(new GridLayout(1, 3, 36, 0));//Bản đồ gồm 1 hàng, 3 dãy, cách nhau 36 pixel để dành chỗ cho làn đường
        map.setBackground(new Color(43, 49, 54));
        map.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        //Mỗi dãy có 4 ô xếp dọc, cách nhau 10 pixel
        JPanel cot1 = new JPanel(new GridLayout(4, 1, 0, 0));
        JPanel cot2 = new JPanel(new GridLayout(4, 1, 0, 0));
        JPanel cot3 = new JPanel(new GridLayout(4, 1, 0, 0));

        cot1.setOpaque(false);
        cot2.setOpaque(false);
        cot3.setOpaque(false);
        //đua vào bản đồ
        map.add(cot1);
        map.add(cot2);
        map.add(cot3);

        String[] bienSoXe = new String[12];//mảng lưu biển số xe
        ParkingManager quanLy = new ParkingManager();//quan lý đỗ xe bên class ParkingManagẻr
        if (nguoiDung != null) {
            quanLy.setNguoiDungHienTai(nguoiDung.getTenDangNhap());
        }//truyen ten đăng nhap hien tai vào quanLy
        int[] sucChuaDB = quanLy.napCauHinhHeThong();//nạp cấu hình cho mysql
        sucChuaOtoMax = sucChuaDB[0];
        sucChuaXeMayMax = sucChuaDB[1];
        HistoryPanel lichSuPanel = new HistoryPanel();//quản lý lịch sử
        JLabel soDangCoOto = new JLabel("0");//phục vụ cho hiển thị số liệu thống kê ở giao diện chính
        JLabel soDangCoXeMay = new JLabel("0");
        JLabel soConTrongOto = new JLabel("12");//phục vụ cho hiển thị số liệu thống kê ở giao diện chính
        JLabel soConTrongXeMay = new JLabel("50");
        JLabel soDoanhThu = new JLabel("0đ");//phuc vu hien thi doanh thu
        JButton nutTraXe = new JButton("TRẢ XE");//nút trả xe
        JButton nutNhanXe = new JButton("NHẬN XE");//nút nhận xe
        JButton nutSuaXe = new JButton("SỬA THÔNG TIN");//nút sửa thông tin xe đang gửi
        nutSuaXe.setEnabled(false);
        nutSuaXe.setFont(AppFonts.bodyBold(15f));
        nutSuaXe.putClientProperty("JButton.buttonType", "roundRect");
        // --- QUẢN LÝ XE MÁY ---
        List<ParkingSlot> baiXeMay = new ArrayList<>();
        for (int i = 0; i < sucChuaXeMayMax; i++) {
            baiXeMay.add(new ParkingSlot("M" + (i + 1))); //M1, M2... M50(tạm)
        }
        JLabel lblSucChuaXM = new JLabel("Đang gửi: 0 / 50 xe");
        lblSucChuaXM.setFont(AppFonts.bodyBold(16f));
        lblSucChuaXM.setForeground(Color.WHITE);
        // 5 cột  (giữ mã vị trí M1..M50 ẩn ở thuộc tính hoặc tìm theo biển số)
        String[] cotXeMay = {"ID VÉ", "BIỂN SỐ", "GIỜ VÀO", "ĐANG GỬI", "PHÍ TẠM TÍNH"};
        javax.swing.table.DefaultTableModel modelXeMay = new javax.swing.table.DefaultTableModel(cotXeMay, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable bangXeMay = new JTable(modelXeMay);

        // XỬ LÝ SỰ KIỆN KHU XE MÁY - A. Hàm làm mới bảng xe máy (Mới nhất lên đầu)
        Runnable capNhatBangXeMay = () -> {
            modelXeMay.setRowCount(0);
            int dem = 0;
            java.util.List<ParkingTicket> dsVe = quanLy.getDanhSachVe();
            DateTimeFormatter dfGio = DateTimeFormatter.ofPattern("HH:mm:ss");

            //duyệt ngược từ cuối danh sách về đầu để lượt gửi mới nhất nằm trên cùng
            for (int i = dsVe.size() - 1; i >= 0; i--) {
                ParkingTicket ve = dsVe.get(i);
                if (ve.isActive() && ve.getMaViTri().startsWith("M")) {
                    dem++;
                    String idVe = ve.getMaVeHienThi(); // đồng bộ ID vé từ ParkingTicket
                    String bienSo = ve.getVehicle().getBienSo();
                    String gioVao = ve.getGioVao().format(dfGio);

                    long tongPhut = Math.max(0, Duration.between(ve.getGioVao(), LocalDateTime.now()).toMinutes());
                    String tgGui = (tongPhut / 60 > 0)
                            ? String.format("%dh%02dp", tongPhut / 60, tongPhut % 60)
                            : (tongPhut % 60) + "p";

                    String chuoiPhi;
                    if (ve.isVeDinhKy()) {
                        chuoiPhi = "0đ (" + ve.getLoaiVeDinhKy() + ")";
                    } else {
                        long phi = ve.getVehicle().tinhPhi(ve.getGioVao(), LocalDateTime.now());
                        chuoiPhi = dinhDangTien(phi);
                    }

                    modelXeMay.addRow(new Object[]{idVe, bienSo, gioVao, tgGui, chuoiPhi});
                }
            }
            lblSucChuaXM.setText("Sức chứa xe máy còn lại: " + (sucChuaXeMayMax - dem) + " / " + sucChuaXeMayMax);
        };
//tạo ô nhâp liệu --UPDATE
        JTextField nhapBienSo = new JTextField();
        JComboBox<String> chonLoaiXe = new JComboBox<>(
                new String[]{"Xe máy", "Ô tô"}
        );
        chonLoaiXe.setSelectedItem("Ô tô"); // Ép mặc định là Ô tô
        chonLoaiXe.setEnabled(false);       // Khóa lại không cho chọn Xe máy ở Tab này
        //làm đẹp
        nhapBienSo.setPreferredSize(new Dimension(190, 44));
        chonLoaiXe.setPreferredSize(new Dimension(190, 44));
        JPanel formNhanXe = new JPanel(new GridLayout(2, 1, 0, 14));
        formNhanXe.setOpaque(false);
        JLabel nhanBienSo = new JLabel("BIỂN SỐ");
        JLabel nhanLoaiXe = new JLabel("LOẠI XE");
        JPanel nhomBienSo = new JPanel(new BorderLayout(0, 6));
        JPanel nhomLoaiXe = new JPanel(new BorderLayout(0, 6));

        nhomBienSo.setOpaque(false);
        nhomLoaiXe.setOpaque(false);

        nhomBienSo.add(nhanBienSo, BorderLayout.NORTH);
        nhomBienSo.add(nhapBienSo, BorderLayout.CENTER);

        nhomLoaiXe.add(nhanLoaiXe, BorderLayout.NORTH);
        nhomLoaiXe.add(chonLoaiXe, BorderLayout.CENTER);

        formNhanXe.add(nhomBienSo);
        formNhanXe.add(nhomLoaiXe);
//làm đẹp
        Color mauChuPhu = new Color(152, 162, 168);
        Color mauNenInput = new Color(34, 39, 43);

        nhanBienSo.setForeground(mauChuPhu);
        nhanLoaiXe.setForeground(mauChuPhu);
        nhanLoaiXe.setFont(AppFonts.bodyBold(13f));


        nhapBienSo.setBackground(mauNenInput);
        nhapBienSo.setForeground(Color.WHITE);
        nhapBienSo.setCaretColor(Color.WHITE);
        nhanBienSo.setFont(AppFonts.bodyBold(13f));

        chonLoaiXe.setBackground(mauNenInput);
        chonLoaiXe.setForeground(Color.WHITE);
        chonLoaiXe.setFont(AppFonts.body(15f));

        nhapBienSo.putClientProperty(
                "JTextField.placeholderText", "VD: 18A-36367");

        nhapBienSo.putClientProperty("FlatLaf.style", "arc: 12");
        chonLoaiXe.putClientProperty("FlatLaf.style", "arc: 12");

        formNhanXe.setVisible(false);

        SlotDetailPanel chiTietXe = new SlotDetailPanel();
        Map<ParkingSlot, JButton> nutTheoViTri = new LinkedHashMap<>();//phục vụ search
//TẠO MAP Ô TÔ
        List<ParkingSlot> dsSlotOto = new ArrayList<>(); // lưu danh sách slot ô tô theo thứ tự A1..An

        // hàm tạo nút cho từng ô đỗ ô tô (dùng chung lúc khởi tạo và lúc tăng sức chứa)
        java.util.function.Function<ParkingSlot, ParkingSlotButton> taoNutSlotOto = (parkingSlot) -> {
            String id = parkingSlot.getId();
            ParkingSlotButton slot = new ParkingSlotButton(id);//thêm 1 button
            slot.setFocusPainted(false);
            slot.setFont(AppFonts.bodyBold(14f));
            slot.setForeground(Color.WHITE);
            slot.setForeground(new Color(25, 35, 45));
            slot.setOpaque(true);
            slot.setPreferredSize(new Dimension(140, 115)); //giữ chiều cao ổn định khi tăng nhiều ô
            slot.setHorizontalTextPosition(SwingConstants.CENTER);
            slot.setVerticalTextPosition(SwingConstants.BOTTOM);
            slot.setIconTextGap(2);//icon nằm phía trên, chữ nằm ở dưới, cách nhau 2 pixel

            capNhatHienThiO(slot, parkingSlot, quanLy);

            slot.addActionListener(e -> {//gắn một hành động vào nút để Java biết phải làm gì khi người dùng tương tác
                //hệ thống xử lý chọn các ô
                //nếu trước đó đã chọn ô khác → trả ô cũ về viền trắng gốc
                if (nutDangChon != slot) {
                    if (nutDangChon != null) {
                        nutDangChon.setBorder(vienGoc);
                    }
                    //Lưu viền trắng gốc của ô mới và thêm viền vàng vào bên trong
                    vienGoc = slot.getBorder();

                    slot.setBorder(BorderFactory.createCompoundBorder(
                            vienGoc,
                            BorderFactory.createLineBorder(
                                    new Color(242, 183, 5), 3
                            )
                    ));
                };

                nutDangChon = slot;  //Ghi nhớ ô mới là nutDangChon
                viTriDangChon = parkingSlot;//Ghi nhớ vị chon
                chonLoaiXe.setSelectedItem("Ô tô");
                nutTraXe.setEnabled(!parkingSlot.isEmpty());//chọn ô có xe thì nút trả xe được bật. chọn ô trống thì nút bị khóa
                nutNhanXe.setEnabled(parkingSlot.isEmpty());//choọn ô trống thì bật nút này lên
                nutSuaXe.setEnabled(!parkingSlot.isEmpty());//ô có xe thì bật nút
                formNhanXe.setVisible(parkingSlot.isEmpty());//chỉ hiện form khi ô trống
                ParkingTicket veDangGui = parkingSlot.isEmpty() ? null : quanLy.timVeDangGui(parkingSlot.getId());
                MonthlyPass veDK = parkingSlot.isEmpty() ? null
                        : quanLy.timVeDinhKyHieuLuc(parkingSlot.getVehicle().getBienSo(), parkingSlot.getVehicle().getLoaiXe());
                String maVe = (veDangGui != null) ? veDangGui.getMaVeHienThi() : null;
                chiTietXe.capNhat(viTriDangChon, veDK, maVe);//cap nhat thong tin vi tri khi click
                //xử lý hiển thị tiêu đề slot detail
                chiTietXe.setTieuDe(viTriDangChon.getId() + " - Ô TÔ");
            });
            return slot;
        };

        // hàm vẽ lại 3 cột sơ đồ bãi ô tô theo số lượng ô hiện tại
        Runnable veLaiSoDoOto = () -> {
            int tongOto = dsSlotOto.size();
            int soHang = Math.max(1, (int) Math.ceil(tongOto / 3.0));

            cot1.removeAll();
            cot2.removeAll();
            cot3.removeAll();
            cot1.setLayout(new GridLayout(soHang, 1, 0, 0));
            cot2.setLayout(new GridLayout(soHang, 1, 0, 0));
            cot3.setLayout(new GridLayout(soHang, 1, 0, 0));

            int demCot1 = 0, demCot2 = 0, demCot3 = 0;
            for (int idx = 0; idx < tongOto; idx++) {
                ParkingSlot ps = dsSlotOto.get(idx);
                JButton slot = nutTheoViTri.get(ps);

                int cot = idx / soHang;
                int hangTrongCot = idx % soHang;
                boolean laOCuoiCot = (hangTrongCot == soHang - 1) || (idx == tongOto - 1);

                //xử lý vạch kẻ slot
                int vienTrai = (cot == 0) ? 3 : 0;
                int vienPhai = (cot == 2) ? 3 : 0;
                int vienDuoi = laOCuoiCot ? 3 : 0;
                slot.setBorder(BorderFactory.createMatteBorder(
                        3, vienTrai, vienDuoi, vienPhai,
                        new Color(233, 232, 223)
                ));

                if (cot == 0) { cot1.add(slot); demCot1++; }
                else if (cot == 1) { cot2.add(slot); demCot2++; }
                else { cot3.add(slot); demCot3++; }
            }

            // thêm ô tàng hình nếu tổng số ô không chia hết cho 3 để nút không bị kéo giãn
            for (int k = demCot1; k < soHang; k++) { JPanel p = new JPanel(); p.setOpaque(false); cot1.add(p); }
            for (int k = demCot2; k < soHang; k++) { JPanel p = new JPanel(); p.setOpaque(false); cot2.add(p); }
            for (int k = demCot3; k < soHang; k++) { JPanel p = new JPanel(); p.setOpaque(false); cot3.add(p); }

            map.revalidate();
            map.repaint();
        };

        // lặp tạo các ô đỗ ô tô ban đầu
        //tạo các ô đỗ ô tô ban đầu và khôi phục xe đang gửi từ MySQL
        for (int i = 1; i <= sucChuaOtoMax; i++) {
            dsSlotOto.add(new ParkingSlot("A" + i));
        }
        quanLy.khoiPhucXeDangDoLenBai(dsSlotOto, baiXeMay);
        for (ParkingSlot parkingSlot : dsSlotOto) {
            nutTheoViTri.put(parkingSlot, taoNutSlotOto.apply(parkingSlot));
        }
        veLaiSoDoOto.run();

        JPanel header = new JPanel(new BorderLayout(16, 0));//tạo giao diện - tạo tiêu đề headẻr
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        header.putClientProperty("FlatLaf.style",
                "arc: 18; background: #1A1E21");


        JLabel logo = new JLabel("P", SwingConstants.CENTER);
        logo.setFont(AppFonts.display(28f));
        logo.setForeground(new Color(28, 22, 0));
        logo.setBackground(new Color(242, 183, 5));
        logo.setOpaque(true);
        logo.setPreferredSize(new Dimension(38, 38));
        logo.setBorder(BorderFactory.createLineBorder(
                new Color(28, 22, 0), 2
        ));


        JLabel tenApp = new JLabel("Parking Manager");
        tenApp.setFont(AppFonts.display(26f));
        tenApp.setForeground(new Color(236, 235, 227));

        JLabel moTaApp = new JLabel("Nhóm 6");
        moTaApp.setFont(AppFonts.body(11f));
        moTaApp.setForeground(new Color(167, 174, 178));

        JPanel cumTen = new JPanel(new GridLayout(2, 1, 0, 0));
        cumTen.setOpaque(false);
        cumTen.add(tenApp);
        cumTen.add(moTaApp);

        JPanel cumLogo = new JPanel(new BorderLayout(10, 0));
        cumLogo.setOpaque(false);
        cumLogo.add(logo, BorderLayout.WEST);
        cumLogo.add(cumTen, BorderLayout.CENTER);

        header.add(cumLogo, BorderLayout.WEST);

//XỬ LÝ TÌM KIẾM- UPDATED
        JTextField timBienSo = new JTextField();
        timBienSo.putClientProperty("JTextField.placeholderText", "Tìm biển số xe...");
        timBienSo.putClientProperty("JTextField.showClearButton", true);
        timBienSo.setPreferredSize(new Dimension(185, 34));

        //1.Nhãn hiển thị trạng thái tìm kiếm ở ngay dưới ô nhập
        JLabel lblKetQuaTim = new JLabel(" ");
        lblKetQuaTim.setFont(AppFonts.body(12f));
        lblKetQuaTim.setForeground(new Color(152, 162, 168));
        lblKetQuaTim.setHorizontalAlignment(SwingConstants.RIGHT);

        // Bọc ô nhập và nhãn thành 1 khối (trên dưới)
        JPanel bocTimKiem = new JPanel(new BorderLayout(0, 4));
        bocTimKiem.setOpaque(false);
        bocTimKiem.add(timBienSo, BorderLayout.CENTER);
        bocTimKiem.add(lblKetQuaTim, BorderLayout.SOUTH);

        JPanel khungTimKiem = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        khungTimKiem.setOpaque(false);
        khungTimKiem.add(bocTimKiem); //đưa khối bọc vào Header
        header.add(khungTimKiem, BorderLayout.CENTER);

        //2.Các biến trạng thái để nhớ kết quả
        String[] tuKhoaCu = {""};
        List<Object> danhSachKetQua = new ArrayList<>();
        int[] viTriHienTai = {0};


//TẠO đồng hồ
        JLabel dongHo = new JLabel();
        JLabel ngayThang = new JLabel();

        dongHo.setFont(AppFonts.display(32f));
        dongHo.setForeground(new Color(233, 232, 223));
        dongHo.setHorizontalAlignment(SwingConstants.RIGHT);

        ngayThang.setFont(AppFonts.body(13f));
        ngayThang.setForeground(new Color(167, 174, 178));
        ngayThang.setHorizontalAlignment(SwingConstants.RIGHT);

        dongHo.setAlignmentX(Component.RIGHT_ALIGNMENT);
        ngayThang.setAlignmentX(Component.RIGHT_ALIGNMENT);

// Gom hai dong vao mot JPanel
        JPanel cumDongHo = new JPanel();
        cumDongHo.setOpaque(false);
        cumDongHo.setLayout(
                new BoxLayout(cumDongHo, BoxLayout.Y_AXIS)
        );

        cumDongHo.add(dongHo);
        cumDongHo.add(ngayThang);

// Dinh dang thoi gian
        DateTimeFormatter dinhDangGio =
                DateTimeFormatter.ofPattern("HH:mm:ss");

        DateTimeFormatter dinhDangNgay =
                DateTimeFormatter.ofPattern(
                        "EEEE, dd/MM/yyyy",
                        Locale.forLanguageTag("vi-VN")
                );
// Cap nhat ca hai dong
        Runnable capNhatDongHo = () -> {
            LocalDateTime hienTai = LocalDateTime.now();
            dongHo.setText(hienTai.format(dinhDangGio));
            ngayThang.setText(hienTai.format(dinhDangNgay));
        };
// Hien thi ngay khi mo ung dung
        capNhatDongHo.run();
// Cap nhat moi giay
        Timer timerDongHo = new Timer(
                1000,
                e -> capNhatDongHo.run()
        );
        timerDongHo.start();
        header.add(cumDongHo, BorderLayout.EAST);

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));//tạo giao dien thẻ thống kê/thông tin
        stats.setOpaque(false);
        // Tạo label cho Sức chứa
        JLabel sucChuaOto = new JLabel(String.valueOf(sucChuaOtoMax));
        JLabel sucChuaXeMay = new JLabel(String.valueOf(sucChuaXeMayMax));

        stats.add(createStatCard("SỨC CHỨA", sucChuaOto, sucChuaXeMay));
        stats.add(createStatCard("ĐANG CÓ XE", soDangCoOto, soDangCoXeMay));
        stats.add(createStatCard("CÒN TRỐNG", soConTrongOto, soConTrongXeMay));
        stats.add(createStatCard("DOANH THU HÔM NAY", soDoanhThu));
        soDoanhThu.setForeground(new Color(242, 183, 5));
        capNhatThongKe(quanLy, soDangCoOto, soDangCoXeMay, soConTrongOto, soConTrongXeMay, soDoanhThu);        lichSuPanel.capNhatLichSu(quanLy.getDanhSachVe());


        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setBackground(new Color(17, 20, 22));
        top.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        top.add(header, BorderLayout.NORTH);
        top.add(stats, BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);

        JPanel details = new JPanel(new BorderLayout());//bảng thông tin
        details.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        details.putClientProperty("FlatLaf.style",
                "arc: 18; background: #1A1E21");

        //panel cũ đã đc chuyển sang SlotDetailPanel

        JPanel vungNhapXe = new JPanel(new BorderLayout());
        vungNhapXe.setOpaque(false);
        vungNhapXe.add(formNhanXe, BorderLayout.NORTH);

        JPanel noiDungChiTiet = new JPanel(new BorderLayout(0, 12));
        noiDungChiTiet.setOpaque(false);

        noiDungChiTiet.add(chiTietXe, BorderLayout.NORTH);
        noiDungChiTiet.add(vungNhapXe, BorderLayout.CENTER);

        details.add(noiDungChiTiet, BorderLayout.CENTER);


        nutTraXe.setBackground(new Color(242, 183, 5));
        nutTraXe.setForeground(new Color(28, 22, 0));
        nutTraXe.setFont(AppFonts.bodyBold(15f));
        nutNhanXe.setBackground(new Color(31, 127, 70));
        nutNhanXe.setForeground(new Color(214, 206, 206));
        nutNhanXe.setFont(AppFonts.bodyBold(15f));

        nutTraXe.putClientProperty("JButton.buttonType", "roundRect");
        nutTraXe.setEnabled(false);

        JPanel actions = new JPanel(new GridLayout(3, 1, 0, 10));//taạo khung 3 nút
        actions.setOpaque(false);
        actions.setBorder(
                BorderFactory.createEmptyBorder(16, 0, 0, 0)
        );

        nutNhanXe.setEnabled(false); // Chưa gắn chức năng
        nutNhanXe.putClientProperty("JButton.buttonType", "roundRect");

        actions.add(nutNhanXe);
        actions.add(nutTraXe);
        actions.add(nutSuaXe);
        details.add(actions, BorderLayout.SOUTH);



        nutNhanXe.addActionListener(e -> {//hành động xử lý nút nhận xe

            if (viTriDangChon == null || !viTriDangChon.isEmpty()) {
                return;
            }

            String bienSo = nhapBienSo.getText().trim().toUpperCase(Locale.ROOT);//oo nhâp biển số


            if (bienSo.isEmpty()) {
                JOptionPane.showMessageDialog(
                        frame, "Biển số không được để trống!"
                );
                return;
            }

            String loaiXe = (String) chonLoaiXe.getSelectedItem();


            // Tạo đối tượng xe
            Vehicle xe;

            if (loaiXe.equals("Ô tô")) {
                xe = new Car(bienSo);
            } else {
                xe = new Motorbike(bienSo);
            }

            //check-in-lấy vị trí người dùng đã chọn và gửi xe vào đó
            ParkingSlot viTri = viTriDangChon;
            ParkingTicket veMoi;
            try {
                veMoi = quanLy.checkIn(viTri, xe);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(
                        frame,
                        ex.getMessage(),
                        "Không thể nhận xe",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            // Cập nhật giao diện(module hóa)
            if (nutDangChon != null) {
                capNhatHienThiO(nutDangChon, viTriDangChon, quanLy); // Chỉ cập nhật nút nếu đang ở Tab Ô tô
            }
            capNhatBangXeMay.run(); // Cập nhật lại danh sách bên Tab Xe máy


            MonthlyPass veDK = quanLy.timVeDinhKyHieuLuc(xe.getBienSo(), xe.getLoaiXe());
            chiTietXe.capNhat(viTriDangChon, veDK, veMoi.getMaVeHienThi());
            chiTietXe.setTieuDe(viTriDangChon.getId().startsWith("A")
                    ? viTriDangChon.getId() + " - Ô TÔ"
                    : "XE MÁY");
            capNhatThongKe(quanLy, soDangCoOto, soDangCoXeMay, soConTrongOto, soConTrongXeMay, soDoanhThu);            lichSuPanel.capNhatLichSu(quanLy.getDanhSachVe());

            nutNhanXe.setEnabled(false);
            nutTraXe.setEnabled(true);
            nutSuaXe.setEnabled(true);
            nhapBienSo.setText("");
            formNhanXe.setVisible(false);//sau khi nhận xe, ô nhập sẽ được xóa và form tự ẩn
            tuKhoaCu[0] = "";
            danhSachKetQua.clear();
            ToastNotification.success(frame, "Đã nhận " + loaiXe + " " + bienSo.toUpperCase(Locale.ROOT) + " (" + veMoi.getMaVeHienThi() + ")");
        });


        nutTraXe.addActionListener(e -> {//hành động xử lý nút trả xe

            if (viTriDangChon == null || viTriDangChon.isEmpty()) {
                return;
            }

            Vehicle xe = viTriDangChon.getVehicle();


            LocalDateTime gioVao = viTriDangChon.getThoiGianVao();
            LocalDateTime gioRaDuKien = LocalDateTime.now();

        // Tinh thoi gian da gui
            Duration thoiGian = Duration.between(gioVao, gioRaDuKien);
            long tongPhut = Math.max(0, thoiGian.toMinutes());
            long gio = tongPhut / 60;
            long phut = tongPhut % 60;
            String thoiGianGui;
            if (gio == 0) {
                thoiGianGui = phut + " phút";
            } else {
                thoiGianGui = gio + " giờ " + phut + " phút";
            }
        // Dinh dang ngay gio
            DateTimeFormatter dinhDang =
                    DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy");

        // Tinh phi theo thoi diem hien tai
            ParkingTicket veDangGui = quanLy.timVeDangGui(viTriDangChon.getId());
            //check nếu đã có vé tháng/tuần thì 0d
            MonthlyPass veDK = quanLy.timVeDinhKyHieuLuc(xe.getBienSo(), xe.getLoaiXe());
            boolean laVeDinhKy = (veDangGui != null && veDangGui.isVeDinhKy()) || veDK != null;

            long phiGui = laVeDinhKy ? 0 : xe.tinhPhi(gioVao, gioRaDuKien);
            String dongViTri = viTriDangChon.getId().startsWith("A")
                    ? "\nVị trí: " + viTriDangChon.getId()
                    : "";
            String dongVeDK = laVeDinhKy
                    ? "\nVé định kỳ: " + (veDK != null ? veDK.getMaVe() + " (" + veDK.getLoaiVe() + ")" : veDangGui.getMaVeDinhKy())
                    : "";
            String thongBao =
                    "Biển số: " + xe.getBienSo()
                            + "\nLoại xe: " + xe.getLoaiXe()
                            + dongViTri
                            + dongVeDK
                            + "\n"
                            + "\nGiờ vào: " + gioVao.format(dinhDang)
                            + "\nGiờ ra dự kiến: " + gioRaDuKien.format(dinhDang)
                            + "\nĐã gửi: " + thoiGianGui
                            + "\n"
                            + "\nPhí gửi: " + (laVeDinhKy ? "0đ (Miễn phí vé định kỳ)" : dinhDangTien(phiGui))
                            + "\n\nXác nhận trả xe?";


            int luaChon = JOptionPane.showConfirmDialog(//tạo lua chọn confỉrm
                    frame, thongBao, "Xác nhận trả xe",
                    JOptionPane.YES_NO_OPTION
            );

            if (luaChon != JOptionPane.YES_OPTION) {
                return;
            }

            ParkingTicket ve = quanLy.checkOut(viTriDangChon);

            if (nutDangChon != null) {
                capNhatHienThiO(nutDangChon, viTriDangChon, quanLy); // Chỉ cập nhật nút nếu đang ở Tab Ô tô
            }
            capNhatBangXeMay.run(); // Cập nhật lại danh sách bên Tab Xe máy

            chiTietXe.capNhat(viTriDangChon);
            capNhatThongKe(quanLy, soDangCoOto, soDangCoXeMay, soConTrongOto, soConTrongXeMay, soDoanhThu);            lichSuPanel.capNhatLichSu(quanLy.getDanhSachVe());

            nutTraXe.setEnabled(false);
            nutNhanXe.setEnabled(true);
            nutSuaXe.setEnabled(false);
            formNhanXe.setVisible(true);
            tuKhoaCu[0] = "";
            danhSachKetQua.clear();
            ToastNotification.success(frame, "Đã trả xe " + xe.getBienSo() + " - Thu " + dinhDangTien(ve.getPhiGui()));
            System.out.println("Đã trả xe: "+ xe.getBienSo()+ " tại slot "+ve.getMaViTri()+" ;Đã thu: " + ve.getPhiGui() + " VND");
        });


        nutSuaXe.addActionListener(e -> {//hành động xử lý nút sửa xe
            // 1. Kiem tra vi tri dang chon
            if (viTriDangChon == null || viTriDangChon.isEmpty()) {
                return;
            }

            Vehicle xeCu = viTriDangChon.getVehicle();

            // 2. Tao cac truong nhap
            JTextField nhapBienSoMoi = new JTextField(xeCu.getBienSo());

                JComboBox<String> chonLoaiXeMoi = new JComboBox<>(new String[]{"Xe máy", "Ô tô"});

            // Chon san loai xe hien tai
            chonLoaiXeMoi.setSelectedIndex(xeCu instanceof Car ? 1 : 0);
            chonLoaiXeMoi.setEnabled(false);

            // 3. Tạo giao diện hộp thoại
            JPanel formSua = new JPanel(new GridLayout(0, 1, 0, 8));
            formSua.add(new JLabel("BIỂN SỐ"));
            formSua.add(nhapBienSoMoi);
            formSua.add(new JLabel("LOẠI XE (Đã khóa)"));
            formSua.add(chonLoaiXeMoi);
            formSua.add(new JLabel("Giờ vào sẽ được giữ nguyên."));

            // 4. Hien hop thoai
            String dongViTri = viTriDangChon.getId().startsWith("A")
                    ? " - " + viTriDangChon.getId()
                    : "";
            int luaChon = JOptionPane.showConfirmDialog(
                    frame,
                    formSua,
                    "Sửa thông tin xe" + dongViTri,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );
            if (luaChon != JOptionPane.OK_OPTION) {
                return;
            }
            // 5. Lay du lieu moi
            String bienSoMoi = nhapBienSoMoi.getText()
                    .trim()
                    .toUpperCase(java.util.Locale.ROOT);

            if (bienSoMoi.isEmpty()) {
                JOptionPane.showMessageDialog(
                        frame, "Biển số không được để trống!"
                );
                return;
            }

            Vehicle xeMoi;
            if (chonLoaiXeMoi.getSelectedIndex() == 1) {
                xeMoi = new Car(bienSoMoi);
            } else {
                xeMoi = new Motorbike(bienSoMoi);
            }
            // 6. Yeu cau Manager sua thong tin
            try {
                quanLy.suaThongTinXe(viTriDangChon, xeMoi);//kiểm tra dữ liệu và đồng bộ xe trong ParkingSlot với vé đang hoạt động trong ParkingTicket

                // 7. Cap nhat giao dien
                if (nutDangChon != null) {
                    capNhatHienThiO(nutDangChon, viTriDangChon, quanLy);// Chỉ cập nhật nút nếu đang ở Tab Ô tô
                }
                capNhatBangXeMay.run(); // Cập nhật lại danh sách bên Tab Xe máy
                ParkingTicket veDangGui = quanLy.timVeDangGui(viTriDangChon.getId());
                MonthlyPass veDKMoi = quanLy.timVeDinhKyHieuLuc(xeMoi.getBienSo(), xeMoi.getLoaiXe());
                chiTietXe.capNhat(viTriDangChon, veDKMoi, veDangGui != null ? veDangGui.getMaVeHienThi() : null);
                lichSuPanel.capNhatLichSu(quanLy.getDanhSachVe());
                tuKhoaCu[0] = "";
                danhSachKetQua.clear();
                ToastNotification.success(frame, "Đã cập nhật thông tin xe " + bienSoMoi + "!");

            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(
                        frame,
                        ex.getMessage(),
                        "Không thể sửa thông tin",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });


        JPanel khungMap = new JPanel(new BorderLayout());//chuyển map vào trung tâm khung map
        khungMap.setBackground(new Color(26, 30, 33));
        khungMap.setBorder(BorderFactory.createLineBorder(
                new Color(50, 58, 63), 1
        ));
// Tieu de ban do
        JLabel tieuDeMap = new JLabel("SƠ ĐỒ BÃI XE Ô TÔ");
        tieuDeMap.setFont(AppFonts.display(24f));
        tieuDeMap.setForeground(new Color(231, 234, 235));

        JLabel moTaMap = new JLabel(
                "Chọn một ô để xem chi tiết hoặc nhận xe."
        );
        moTaMap.setFont(AppFonts.body(13f));
        moTaMap.setForeground(new Color(152, 162, 168));

        JPanel cumTieuDeMap = new JPanel(new GridLayout(2, 1, 0, 4));
        cumTieuDeMap.setOpaque(false);
        cumTieuDeMap.add(tieuDeMap);
        cumTieuDeMap.add(moTaMap);

        JPanel dauMap = new JPanel(new BorderLayout());
        dauMap.setOpaque(false);
        dauMap.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                        0, 0, 1, 0, new Color(50, 58, 63)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        dauMap.add(cumTieuDeMap, BorderLayout.WEST);
        khungMap.add(dauMap, BorderLayout.NORTH);
        JScrollPane scrollMap = new JScrollPane(map);
        scrollMap.setBorder(null);
        scrollMap.getViewport().setBackground(new Color(43, 49, 54));
        scrollMap.getVerticalScrollBar().setUnitIncrement(18);
        khungMap.add(scrollMap, BorderLayout.CENTER);

        JPanel chuThichMap = new JPanel(//chú thích
                new FlowLayout(FlowLayout.LEFT, 20, 10)
        );
        chuThichMap.setOpaque(false);

        JLabel chuThichTrong = new JLabel("□  Ô trống");
        JLabel chuThichCoXe = new JLabel("■  Có xe");
        JLabel chuThichDangChon = new JLabel("□  Đang chọn");

        chuThichTrong.setFont(AppFonts.body(13f));
        chuThichCoXe.setFont(AppFonts.body(13f));
        chuThichDangChon.setFont(AppFonts.body(13f));

        chuThichTrong.setForeground(new Color(152, 162, 168));
        chuThichCoXe.setForeground(new Color(231, 234, 235));
        chuThichDangChon.setForeground(new Color(242, 183, 5));

        chuThichMap.add(chuThichTrong);
        chuThichMap.add(chuThichCoXe);
        chuThichMap.add(chuThichDangChon);

        khungMap.add(chuThichMap, BorderLayout.SOUTH);

        //xử lý 2 map riêng cho xe máy và ô tô->chia thành 2 tab
        // 1.tạo TabbedPane
        JTabbedPane tabKhuVuc = new JTabbedPane();
        tabKhuVuc.putClientProperty("JTabbedPane.style", "showTabSeparators: true");
        tabKhuVuc.setFont(AppFonts.bodyBold(16f));

        // 2.thêm sơ đồ A1-A12 hiện tại vào Tab Ô TÔ
        tabKhuVuc.addTab("KHU Ô TÔ", khungMap);

        // 3.
        // --- GIAO DIỆN TAB KHU XE MÁY ---
        JPanel khungXeMay = new JPanel(new BorderLayout(0, 10));
        khungXeMay.setBackground(new Color(26, 30, 33));
        khungXeMay.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // a. Header của khu xe máy
        JPanel headKXM = new JPanel(new BorderLayout());
        headKXM.setOpaque(false);
        JButton btnThemXeMay = new JButton("+ THÊM XE MÁY MỚI");
        btnThemXeMay.setBackground(new Color(31, 127, 70));
        btnThemXeMay.setForeground(Color.WHITE);
        btnThemXeMay.setFont(AppFonts.bodyBold(13f));
        btnThemXeMay.putClientProperty("JButton.buttonType", "roundRect");
        btnThemXeMay.setFocusPainted(false);

        headKXM.add(lblSucChuaXM, BorderLayout.WEST);
        headKXM.add(btnThemXeMay, BorderLayout.EAST);

        // b. Bảng hiển thị xe máy
        Color mauNenBang = new Color(26, 30, 33);
        Color mauChonDong = new Color(53, 60, 66);
        Color mauKeBang = new Color(50, 58, 63);

        bangXeMay.setBackground(mauNenBang);
        bangXeMay.setForeground(new Color(231, 234, 235));
        bangXeMay.setSelectionBackground(mauChonDong);
        bangXeMay.setSelectionForeground(new Color(242, 183, 5));
        bangXeMay.setRowHeight(46);
        bangXeMay.setFont(AppFonts.body(14f));
        bangXeMay.setShowVerticalLines(false);
        bangXeMay.setShowHorizontalLines(false);
        bangXeMay.setIntercellSpacing(new Dimension(0, 0)); //khoảng cách giữa các cột về 0 để không đứt nét
        bangXeMay.setFocusable(false); //tắt viền focus xanh khi chuyển sang nút/tab khác
        bangXeMay.setFillsViewportHeight(true);
        bangXeMay.putClientProperty("JTable.rowHover", false);
        bangXeMay.putClientProperty("FlatLaf.style", "hoverBackground: null");

        //bỏ hiệu ứng sáng lên khi hover vào header ("VỊ TRÍ", "BIỂN SỐ"...)
        javax.swing.table.JTableHeader headerXM = bangXeMay.getTableHeader();
        headerXM.setReorderingAllowed(false);
        headerXM.setPreferredSize(new Dimension(0, 38));
        headerXM.putClientProperty("FlatLaf.style", "hoverBackground: null; pressedBackground: null");
        headerXM.setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
                lbl.setBackground(mauNenBang);
                lbl.setForeground(new Color(152, 162, 168));
                lbl.setFont(AppFonts.bodyBold(13f));
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, mauKeBang),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)
                ));
                return lbl;
            }
        });

        //render cho các cột chữ thông thường (Cột 0, 2, 3, 4)
        javax.swing.table.DefaultTableCellRenderer textRendererXM = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                lbl.setBackground(isSelected ? mauChonDong : mauNenBang);
                lbl.setForeground(isSelected ? new Color(242, 183, 5) : new Color(231, 234, 235));
                lbl.setFont(column == 0 || column == 4 ? AppFonts.bodyBold(14f) : AppFonts.body(14f));
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return lbl;
            }
        };
        for (int c = 0; c < bangXeMay.getColumnCount(); c++) {
            if (c != 1) bangXeMay.getColumnModel().getColumn(c).setCellRenderer(textRendererXM);
        }

        //render vẽ Icon Xe Máy + Biển số nền trắng
        bangXeMay.getColumnModel().getColumn(1).setCellRenderer(new javax.swing.table.TableCellRenderer() {
            private final Icon iconXM = new VehicleIcon(false);
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                String bienSo = value != null ? value.toString().toUpperCase(Locale.ROOT) : "";
                return new JPanel() {
                    {
                        setBackground(isSelected ? mauChonDong : mauNenBang);
                    }
                    @Override
                    protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        int h = getHeight();
                        int yIcon = (h - iconXM.getIconHeight()) / 2;
                        iconXM.paintIcon(this, g2, 10, yIcon);

                        //draw khung biển số trắng viền đen dùng font BienSo
                        Font fontBS = AppFonts.BienSo(18f);
                        FontMetrics fm = g2.getFontMetrics(fontBS);
                        int rongBien = fm.stringWidth(bienSo) + 14;
                        int caoBien = 26;
                        int xBien = 10 + iconXM.getIconWidth() + 10;
                        int yBien = (h - caoBien) / 2;

                        g2.setColor(new Color(248, 248, 243));
                        g2.fillRoundRect(xBien, yBien, rongBien, caoBien, 4, 4);
                        g2.setColor(new Color(17, 20, 22));
                        g2.setStroke(new BasicStroke(1.5f));
                        g2.drawRoundRect(xBien, yBien, rongBien, caoBien, 4, 4);

                        g2.setFont(fontBS);
                        int yChu = yBien + (caoBien - fm.getHeight()) / 2 + fm.getAscent() + 3;
                        g2.drawString(bienSo, xBien + 7, yChu);
                        g2.dispose();
                    }
                };
            }
        });
        bangXeMay.getColumnModel().getColumn(1).setPreferredWidth(190);

        JScrollPane scrollXeMay = new JScrollPane(bangXeMay);
        scrollXeMay.getViewport().setBackground(mauNenBang);
        scrollXeMay.setBorder(BorderFactory.createLineBorder(mauKeBang));
        khungXeMay.add(headKXM, BorderLayout.NORTH);
        khungXeMay.add(scrollXeMay, BorderLayout.CENTER);
        tabKhuVuc.addTab("KHU XE MÁY", khungXeMay);
        capNhatBangXeMay.run();

        //tự động làm mới cột đang gửi và phí tạm tính mỗi 30s
        Timer timerBangXeMay = new Timer(30000, e -> {
            int dongChon = bangXeMay.getSelectedRow();
            String bienSoCu = (dongChon >= 0 && dongChon < modelXeMay.getRowCount())
                    ? modelXeMay.getValueAt(dongChon, 1).toString()
                    : null;
            capNhatBangXeMay.run();
            if (bienSoCu != null) {
                for (int r = 0; r < modelXeMay.getRowCount(); r++) {
                    if (bienSoCu.equalsIgnoreCase(modelXeMay.getValueAt(r, 1).toString())) {
                        bangXeMay.setRowSelectionInterval(r, r);
                        break;
                    }
                }
            }
        });
        timerBangXeMay.start();
        // --- XỬ LÝ SỰ KIỆN KHU XE MÁY ---
        // --- XỬ LÝ SỰ KIỆN KHU XE MÁY ---


        // B. Bấm nút Thêm Xe Máy
        btnThemXeMay.addActionListener(e -> {
            // Tìm ô M đầu tiên còn trống
            ParkingSlot slotTrong = null;
            for (ParkingSlot s : baiXeMay) {
                if (s.isEmpty()) { slotTrong = s; break; }
            }
            if (slotTrong == null) {
                JOptionPane.showMessageDialog(frame, "Khu vực xe máy đã đầy!");
                return;
            }

            // Xóa viền ô tô bên Tab kia (nếu đang chọn)
            if (nutDangChon != null) {
                nutDangChon.setBorder(vienGoc);
                nutDangChon = null;
            }

            // Đẩy sang bảng Detail bên phải
            viTriDangChon = slotTrong;
            chiTietXe.capNhat(viTriDangChon);
            chiTietXe.setTieuDe("XE MÁY");

            chonLoaiXe.setSelectedItem("Xe máy");
            chonLoaiXe.setEnabled(false); // Khóa cứng là Xe máy

            formNhanXe.setVisible(true);
            nutNhanXe.setEnabled(true);
            nutTraXe.setEnabled(false);
            nutSuaXe.setEnabled(false);
            bangXeMay.clearSelection();
        });

        // C. Bấm vào một dòng trong Bảng Xe Máy
        bangXeMay.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && bangXeMay.getSelectedRow() != -1) {
                // Lấy ID vé ở cột 0 (VD: "0004")
                String idVeChon = modelXeMay.getValueAt(bangXeMay.getSelectedRow(), 0).toString();
                String bienSoChon = modelXeMay.getValueAt(bangXeMay.getSelectedRow(), 1).toString();

                if (nutDangChon != null) { nutDangChon.setBorder(vienGoc); nutDangChon = null; }

                for (ParkingSlot s : baiXeMay) {
                    if (!s.isEmpty() && s.getVehicle().getBienSo().equalsIgnoreCase(bienSoChon)) {
                        viTriDangChon = s;
                        MonthlyPass veDK = quanLy.timVeDinhKyHieuLuc(s.getVehicle().getBienSo(), s.getVehicle().getLoaiXe());
                        chiTietXe.capNhat(viTriDangChon, veDK, idVeChon); // Hàm này vẽ lại toàn bộ bảng

                        // Ghi đè tiêu đề bằng ID VÉ theo yêu cầu
                        chiTietXe.setTieuDe("XE MÁY");

                        formNhanXe.setVisible(false);
                        nutNhanXe.setEnabled(false);
                        nutTraXe.setEnabled(true);
                        nutSuaXe.setEnabled(true);
                        break;
                    }
                }
            }
        });
        // Xử lý sự kiện khi chuyển Tab Ô tô / Xe máy
        tabKhuVuc.addChangeListener(e -> {
            //1xóa viền vàng của nút ô tô cũ (nếu đang chọn)
            if (nutDangChon != null) {
                nutDangChon.setBorder(vienGoc);
                nutDangChon = null;
            }
            // 2reset vị trí đang chọn
            viTriDangChon = null;

            // 3xóa trắng bảng Detail bên phải
            chiTietXe.capNhat(null);

            // 4Đóng toàn bộ nút và form
            formNhanXe.setVisible(false);
            nutNhanXe.setEnabled(false);
            nutTraXe.setEnabled(false);
            nutSuaXe.setEnabled(false);
            bangXeMay.clearSelection();
        });
        //thay khungMap cũ = tabKhuVuc vào JSplitPane
        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, tabKhuVuc, details
        );
        split.setResizeWeight(0.67);
        split.setDividerSize(10);
        split.setBorder(null);

        split.setPreferredSize(new Dimension(900, 620));
        lichSuPanel.setPreferredSize(new Dimension(900, 300));

        panel.add(split, BorderLayout.CENTER);
        panel.add(lichSuPanel, BorderLayout.SOUTH);

        lichSuPanel.capNhatLichSu(quanLy.getDanhSachVe());

        JScrollPane cuonTrang = new JScrollPane(panel);//scroll
        cuonTrang.setBorder(null);
        cuonTrang.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        cuonTrang.getVerticalScrollBar().setUnitIncrement(20);

        //XỬ LÝ TÌM KIẾM PART 2
        //khi gõ chữ khác -> tự động xóa trắng nhãn kết quả
        timBienSo.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void reset() {
                if (!timBienSo.getText().trim().toLowerCase().equals(tuKhoaCu[0])) {
                    lblKetQuaTim.setText(" ");
                }
            }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { reset(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { reset(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { reset(); }
        });

        //3.Logic tìm kiếm và nhảy xoay vòng
        timBienSo.addActionListener(e -> {
            String tuKhoa = timBienSo.getText().trim().toLowerCase();
            if (tuKhoa.isEmpty()) {
                tuKhoaCu[0] = "";
                danhSachKetQua.clear();
                lblKetQuaTim.setText(" ");
                return;
            }

            //nếu nhập từ khóa mới -> quét lại toàn bộ bãi xe
            if (!tuKhoa.equals(tuKhoaCu[0])) {
                tuKhoaCu[0] = tuKhoa;
                danhSachKetQua.clear();
                viTriHienTai[0] = 0; //bắt đầu xem từ xe đầu tiên tìm được

                //quét ô tô
                for (Map.Entry<ParkingSlot, JButton> item : nutTheoViTri.entrySet()) {
                    ParkingSlot viTri = item.getKey();
                    if (!viTri.isEmpty() && viTri.getVehicle().getBienSo().toLowerCase().contains(tuKhoa)) {
                        danhSachKetQua.add(item.getValue()); //lưu lại nút ô tô
                    }
                }
                //quét Xe máy
                for (int i = 0; i < bangXeMay.getRowCount(); i++) {
                    String bienSoXM = bangXeMay.getValueAt(i, 1).toString().toLowerCase();
                    if (bienSoXM.contains(tuKhoa)) {
                        danhSachKetQua.add(i); //lưu lại thứ tự dòng của Xe máy
                    }
                }
            }

            //kiểm tra số lượng kết quả
            int tongSo = danhSachKetQua.size();
            if (tongSo == 0) {
                lblKetQuaTim.setForeground(new Color(220, 53, 69));
                lblKetQuaTim.setText("Không tìm thấy xe nào");
                ToastNotification.warning(frame, "Không có xe nào chứa biển số: " + tuKhoa);
                return;
            }

            //lấy kq ở vị trí hiện tại để trỏ tới
            Object kq = danhSachKetQua.get(viTriHienTai[0]);
            if (kq instanceof JButton) {
                tabKhuVuc.setSelectedIndex(0); //chuyển Tab Ô tô
                ((JButton) kq).doClick();
            } else if (kq instanceof Integer) {
                int row = (Integer) kq;
                tabKhuVuc.setSelectedIndex(1); //chuyển Tab Xe máy
                bangXeMay.setRowSelectionInterval(row, row);
                bangXeMay.scrollRectToVisible(bangXeMay.getCellRect(row, 0, true));
            }

            //cập nhật nhãn và tăng bộ đếm xoay vòng
            lblKetQuaTim.setForeground(new Color(31, 230, 71)); // Xanh lá
            if (tongSo == 1) {
                lblKetQuaTim.setText("Đã tìm thấy 1 xe");
            } else {
                lblKetQuaTim.setText(String.format("Tìm thấy %d xe (Đang xem xe :%d/%d) - Enter để xem tiếp", tongSo, viTriHienTai[0] + 1,tongSo));

                //thuật toán xoay vòng: Tăng lên 1, nếu vượt quá tổng số thì chia lấy dư về lại 0
                viTriHienTai[0] = (viTriHienTai[0] + 1) % tongSo;
            }
        });



        Runnable dongBoToanHeThong = () -> {
            for (Map.Entry<ParkingSlot, JButton> item : nutTheoViTri.entrySet()) {
                capNhatHienThiO(item.getValue(), item.getKey(), quanLy);
            }
            capNhatBangXeMay.run();
            capNhatThongKe(quanLy, soDangCoOto, soDangCoXeMay, soConTrongOto, soConTrongXeMay, soDoanhThu);
            lichSuPanel.capNhatLichSu(quanLy.getDanhSachVe());
            if (viTriDangChon != null && !viTriDangChon.isEmpty()) {
                ParkingTicket veDangGui = quanLy.timVeDangGui(viTriDangChon.getId());
                Vehicle xeChon = viTriDangChon.getVehicle();
                MonthlyPass veDK = quanLy.timVeDinhKyHieuLuc(xeChon.getBienSo(), xeChon.getLoaiXe());
                chiTietXe.capNhat(viTriDangChon, veDK, veDangGui != null ? veDangGui.getMaVeHienThi() : null);
            }
        };

        MonthlyPassPanel veThangPanel = new MonthlyPassPanel(quanLy, dongBoToanHeThong);

        //TAB thóng kê
        StatsPanel thongKePanel = new StatsPanel(quanLy);
        thongKePanel.setSucChua(sucChuaOtoMax, sucChuaXeMayMax);



        // TAB cài đặt
        SettingsPanel caiDatPanel = new SettingsPanel(sucChuaOtoMax, sucChuaXeMayMax, nguoiDung, (otoMoi, xmMoi, apDungGia) -> {
            // 1. Kiểm tra không cho giảm sức chứa đè lên ô ô tô đang có xe
            if (otoMoi < dsSlotOto.size()) {
                for (int i = otoMoi; i < dsSlotOto.size(); i++) {
                    if (!dsSlotOto.get(i).isEmpty()) {
                        throw new IllegalArgumentException(
                                "Ô " + dsSlotOto.get(i).getId() + " đang có xe đỗ, không thể giảm sức chứa Ô tô xuống " + otoMoi + "!"
                        );
                    }
                }
            }
            // 2. Kiểm tra không cho giảm sức chứa đè lên xe máy đang gửi
            if (xmMoi < baiXeMay.size()) {
                for (int i = xmMoi; i < baiXeMay.size(); i++) {
                    if (!baiXeMay.get(i).isEmpty()) {
                        throw new IllegalArgumentException(
                                "Đang có xe máy gửi tại vị trí " + baiXeMay.get(i).getId()
                                        + ", không thể giảm sức chứa Xe máy xuống " + xmMoi + "!"
                        );
                    }
                }
            }

            // 3. Qua bước kiểm tra -> áp dụng biểu phí mới
            apDungGia.run();

            // 4. Co giãn khu Ô tô nếu sức chứa thay đổi
            if (otoMoi != dsSlotOto.size()) {
                // bỏ chọn ô cũ để tránh lệch viền sau khi vẽ lại sơ đồ
                if (nutDangChon != null) {
                    nutDangChon.setBorder(vienGoc);
                    nutDangChon = null;
                }
                if (viTriDangChon != null && viTriDangChon.getId().startsWith("A")) {
                    viTriDangChon = null;
                    chiTietXe.capNhat(null);
                    formNhanXe.setVisible(false);
                    nutNhanXe.setEnabled(false);
                    nutTraXe.setEnabled(false);
                    nutSuaXe.setEnabled(false);
                }

                if (otoMoi > dsSlotOto.size()) {
                    for (int i = dsSlotOto.size() + 1; i <= otoMoi; i++) {
                        ParkingSlot psMoi = new ParkingSlot("A" + i);
                        dsSlotOto.add(psMoi);
                        nutTheoViTri.put(psMoi, taoNutSlotOto.apply(psMoi));
                    }
                } else {
                    for (int i = dsSlotOto.size() - 1; i >= otoMoi; i--) {
                        ParkingSlot psXoa = dsSlotOto.remove(i);
                        nutTheoViTri.remove(psXoa);
                    }
                }
                sucChuaOtoMax = otoMoi;
                veLaiSoDoOto.run();
                tuKhoaCu[0] = "";
                danhSachKetQua.clear();
            }

            // 5. Co giãn khu xe máy nếu sức chứa thay đổi
            if (xmMoi != baiXeMay.size()) {
                if (viTriDangChon != null && viTriDangChon.getId().startsWith("M")) {
                    viTriDangChon = null;
                    chiTietXe.capNhat(null);
                    formNhanXe.setVisible(false);
                    nutNhanXe.setEnabled(false);
                    nutTraXe.setEnabled(false);
                    nutSuaXe.setEnabled(false);
                    bangXeMay.clearSelection();
                }
                if (xmMoi > baiXeMay.size()) {
                    for (int i = baiXeMay.size() + 1; i <= xmMoi; i++) {
                        baiXeMay.add(new ParkingSlot("M" + i));
                    }
                } else {
                    for (int i = baiXeMay.size() - 1; i >= xmMoi; i--) {
                        baiXeMay.remove(i);
                    }
                }
                sucChuaXeMayMax = xmMoi;
                tuKhoaCu[0] = "";
                danhSachKetQua.clear();
            }

            // 6. Đồng bộ lại toàn bộ dashboard, map đỗ, vé định kỳ và thống kê
            sucChuaOto.setText(String.valueOf(sucChuaOtoMax));
            sucChuaXeMay.setText(String.valueOf(sucChuaXeMayMax));
            veThangPanel.capNhatGiaHienThi();
            thongKePanel.setSucChua(sucChuaOtoMax, sucChuaXeMayMax);
            quanLy.luuCauHinhHeThong(sucChuaOtoMax, sucChuaXeMayMax);
            dongBoToanHeThong.run();
        });

        // MENU SIDEBAR + CARDLAYOUT CHUYỂN TAB (PHÂN QUYỀN ADMIN / STAFF)
        boolean laAdmin = (nguoiDung == null || nguoiDung.isAdmin());
        CardLayout cardManHinh = new CardLayout();
        JPanel vungNoiDung = new JPanel(cardManHinh);
        vungNoiDung.setBackground(new Color(17, 20, 22));
        vungNoiDung.add(cuonTrang, "TAB_0");
        vungNoiDung.add(veThangPanel, "TAB_1");
        if (laAdmin) {
            vungNoiDung.add(thongKePanel, "TAB_2");
            vungNoiDung.add(caiDatPanel, "TAB_3");
        }

        SidebarPanel sidebar = new SidebarPanel(index -> {
            cardManHinh.show(vungNoiDung, "TAB_" + index);
            // Mỗi khi chuyển sang tab thống kê (index 2) -> tự làm mới dữ liệu và chạy effect
            if (index == 2 && laAdmin) {
                thongKePanel.lamMoiVaChayHieuUng();
            }
        });
        sidebar.themMuc("BÃI ĐỖ", new MenuIcon(0));
        sidebar.themMuc("VÉ ĐỊNH KỲ", new MenuIcon(1));
        if (laAdmin) {
            sidebar.themMuc("THỐNG KÊ", new MenuIcon(2));
            sidebar.themMuc("CÀI ĐẶT", new MenuIcon(3));
        }

        // Gắn khối Profile (Avatar placeholder + Tên + Popup Đổi mật khẩu / Đăng xuất)
        if (nguoiDung != null) {
            sidebar.setNguoiDung(
                    nguoiDung,
                    () -> moHopThoaiDoiMatKhau(frame, nguoiDung),
                    () -> {
                        int chon = JOptionPane.showConfirmDialog(frame,
                                "Bạn có chắc muốn đăng xuất khỏi tài khoản " + nguoiDung.getTenDangNhap() + "?",
                                "Xác nhận đăng xuất", JOptionPane.YES_NO_OPTION);
                        if (chon == JOptionPane.YES_OPTION) {
                            timerDongHo.stop();
                            timerBangXeMay.stop();
                            frame.dispose();
                            new LoginFrame().setVisible(true);
                        }
                    }
            );
        }

        JPanel giaoDienChinh = new JPanel(new BorderLayout());
        giaoDienChinh.setBackground(new Color(17, 20, 22));
        giaoDienChinh.add(sidebar, BorderLayout.WEST);
        giaoDienChinh.add(vungNoiDung, BorderLayout.CENTER);

        frame.setContentPane(giaoDienChinh);
        frame.setVisible(true);
        split.setDividerLocation(0.68);}

    // Hàm 1: Thẻ hiển thị đơn - Dùng cho label doanh thu
    private static JPanel createStatCard(String ten, JLabel number) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));
        card.putClientProperty("FlatLaf.style", "arc: 16; background: #1A1E21");

        JLabel title = new JLabel(ten);
        title.setFont(AppFonts.display(20f));
        title.setForeground(new Color(170, 175, 185));

        number.setFont(AppFonts.display(34f));
        number.setForeground(new Color(231, 234, 235));

        card.add(title, BorderLayout.NORTH);
        card.add(number, BorderLayout.CENTER);

        return card;
    }
    //Hàm 2: Nạp chồng: Thẻ hiển thị dual (Ô tô | Xe máy)
    private static JPanel createStatCard(String ten, JLabel soOto, JLabel soXeMay) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(15, 12, 15, 12));
        card.putClientProperty("FlatLaf.style", "arc: 16; background: #1A1E21");

        JLabel title = new JLabel(ten);
        title.setFont(AppFonts.display(20f));
        title.setForeground(new Color(170, 175, 185));

        // Khung chứa 2 thông số
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 0, 0));
        centerPanel.setOpaque(false);

        // Nửa trái: Ô tô
        soOto.setIcon(new VehicleIcon(true)); // Icon Ô tô
        soOto.setFont(AppFonts.display(26f)); // Chữ nhỏ lại một chút
        soOto.setForeground(new Color(231, 234, 235));
        soOto.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(50, 58, 63)), // Kẻ vạch dọc bên phải
                BorderFactory.createEmptyBorder(0, 0, 0, 8)
        ));
        soOto.setIconTextGap(6);

        // Nửa phải: Xe máy
        soXeMay.setIcon(new VehicleIcon(false)); // Icon Xe máy
        soXeMay.setFont(AppFonts.display(26f));
        soXeMay.setForeground(new Color(231, 234, 235));
        soXeMay.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        soXeMay.setIconTextGap(6);

        centerPanel.add(soOto);
        centerPanel.add(soXeMay);

        card.add(title, BorderLayout.NORTH);
        card.add(centerPanel, BorderLayout.CENTER);
        return card;
    }

    //hàm đếm xe
    private static void capNhatThongKe(ParkingManager quanLy,
                                       JLabel soDangCoOto, JLabel soDangCoXeMay,
                                       JLabel soConTrongOto, JLabel soConTrongXeMay,
                                       JLabel soDoanhThu) {
        int oto = 0;
        int xm = 0;
        for (ParkingTicket ve : quanLy.getDanhSachVe()) {
            if (ve.isActive()) {
                if (ve.getMaViTri().startsWith("A")) oto++;
                else if (ve.getMaViTri().startsWith("M")) xm++;
            }
        }

        soDangCoOto.setText(String.valueOf(oto));
        soDangCoXeMay.setText(String.valueOf(xm));

        soConTrongOto.setText(String.valueOf(sucChuaOtoMax - oto));
        soConTrongXeMay.setText(String.valueOf(sucChuaXeMayMax - xm));

        soDoanhThu.setText(dinhDangTien(quanLy.getDoanhThuHomNay()));
    }
    private static void capNhatThongKe(ParkingManager quanLy, JLabel soDangCo, JLabel soConTrong, JLabel soDoanhThu){
        int soXe=quanLy.getSoXeDangGui();//cập nhật số xe cho các ô tổng hợp trên giao diện
        soDangCo.setText(""+soXe);//chuyển int sang string, lay soXe
        soConTrong.setText(""+(12-soXe));//chuyển int sang string, lay cho trong
        long doanhThu = quanLy.getDoanhThuHomNay();
        soDoanhThu.setText(dinhDangTien(doanhThu));//lay doanh thu
    }

    //ham hiển thị thong tin chi tiet cu da dc chuyen sang SlotDetailPanel

    private static String dinhDangTien(long soTien) {//hàm định dạng tiền
        return String.format("%,d", soTien)
                .replace(",", ".") + "đ";
    }

    //hàm cập nhật slot chung(thay vì phải chia ra 3 tính huống tạo, nhận, trả)
    private static void capNhatHienThiO(JButton nut, ParkingSlot viTri, ParkingManager quanLy) {
        if (viTri.isEmpty()) {
            nut.setIcon(null);
            nut.setText("<html><center><font color='#E7EAEB'>TRỐNG</font></center></html>");
            nut.setBackground(new Color(43, 49, 54));
            if (nut instanceof ParkingSlotButton) {
                ((ParkingSlotButton) nut).capNhat(viTri, null);
            }
        } else {
            Vehicle xe = viTri.getVehicle();
            MonthlyPass veDK = quanLy.timVeDinhKyHieuLuc(xe.getBienSo(), xe.getLoaiXe());
            nut.setIcon(new VehicleIcon(xe instanceof Car));
            nut.setBackground(new Color(53, 60, 66));
            if (nut instanceof ParkingSlotButton) {
                ((ParkingSlotButton) nut).capNhat(viTri, veDK != null ? veDK.getLoaiVe() : null);
            }
        }
    }
//xử lý đổi mật khẩu
    private static void moHopThoaiDoiMatKhau(JFrame frame, UserAccount nguoiDung) {
        JPasswordField txtCu = new JPasswordField();
        JPasswordField txtMoi = new JPasswordField();
        JPasswordField txtNhapLai = new JPasswordField();

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 8));
        form.add(new JLabel("Mật khẩu hiện tại:"));
        form.add(txtCu);
        form.add(new JLabel("Mật khẩu mới (tối thiểu 4 ký tự):"));
        form.add(txtMoi);
        form.add(new JLabel("Nhập lại mật khẩu mới:"));
        form.add(txtNhapLai);

        int chon = JOptionPane.showConfirmDialog(frame, form,
                "Đổi mật khẩu - " + nguoiDung.getTenDangNhap(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (chon != JOptionPane.OK_OPTION) return;

        String mkCu = new String(txtCu.getPassword());
        String mkMoi = new String(txtMoi.getPassword());
        String mkLai = new String(txtNhapLai.getPassword());

        if (mkCu.isEmpty() || mkMoi.isEmpty()) {
            ToastNotification.warning(frame, "Không được để trống mật khẩu!");
            return;
        }
        if (mkMoi.length() < 4) {
            ToastNotification.warning(frame, "Mật khẩu mới phải có ít nhất 4 ký tự!");
            return;
        }
        if (!mkMoi.equals(mkLai)) {
            ToastNotification.warning(frame, "Mật khẩu nhập lại không khớp!");
            return;
        }

        AccountDAO dao = new AccountDAO();
        if (!dao.kiemTraMatKhau(nguoiDung.getId(), mkCu)) {
            ToastNotification.warning(frame, "Mật khẩu hiện tại không đúng!");
            return;
        }
        dao.doiMatKhau(nguoiDung.getId(), mkMoi);
        ToastNotification.success(frame, "Đổi mật khẩu thành công!");
    }

    private static class TrangCuonPanel extends JPanel implements Scrollable {//cuộn panel dể xem history
        public TrangCuonPanel(LayoutManager layout) {
            super(layout);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(
                Rectangle r, int orientation, int direction) {
            return 20;
        }

        @Override
        public int getScrollableBlockIncrement(
                Rectangle r, int orientation, int direction) {
            return Math.max(20, r.height - 20);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }


}

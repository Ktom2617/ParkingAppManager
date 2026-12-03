package code;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Iterator;
import java.util.Locale;

// MODULE VẼ THẺ VÉ ĐỊNH KỲ KÈM QR THẬT, XEM TRƯỚC, XUẤT PDF  JAVA VÀ IN ẤN
public class MonthlyPassTicketExporter {

    // Kích thước logic của thẻ vé nằm ngang
    private static final int CARD_W = 760;
    private static final int CARD_H = 340;
    private static final DateTimeFormatter DF_NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Bảng màu thẻ vé (Header đậm giống app, thân trắng kem dễ in)
    private static final Color MAU_HEADER = new Color(26, 30, 33);
    private static final Color MAU_NEN_THE = new Color(250, 249, 245);
    private static final Color MAU_VIEN_THE = new Color(26, 30, 33);
    private static final Color MAU_CHU_DAM = new Color(20, 24, 28);
    private static final Color MAU_CHU_PHU = new Color(108, 117, 125);
    private static final Color MAU_KE_NHAT = new Color(218, 222, 226);
    private static final Color MAU_VANG = new Color(242, 183, 5);
    private static final Color MAU_XANH_LA = new Color(22, 163, 74);
    private static final Color MAU_DO = new Color(220, 53, 69);

    // ==================== 1. HỘP THOẠI XEM TRƯỚC (PREVIEW DIALOG) ====================
    public static void hienThiXemTruoc(Component parent, MonthlyPass ve) {
        if (ve == null) return;

        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, "Thẻ vé định kỳ - " + ve.getMaVe(), Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(new Color(17, 20, 22));
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Tiêu đề hộp thoại
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel lblTitle = new JLabel("XEM TRƯỚC THẺ VÉ ĐỊNH KỲ");
        lblTitle.setFont(AppFonts.display(22f));
        lblTitle.setForeground(new Color(231, 234, 235));

        JLabel lblSub = new JLabel("Vui lòng kiểm tra lại thông tin");
        lblSub.setFont(AppFonts.body(12f));
        lblSub.setForeground(new Color(152, 162, 168));

        top.add(lblTitle, BorderLayout.WEST);
        top.add(lblSub, BorderLayout.EAST);

        // Khung vẽ trực tiếp tấm thẻ vé
        JPanel previewCanvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    int x = (getWidth() - CARD_W) / 2;
                    int y = (getHeight() - CARD_H) / 2;
                    g2.translate(x, y);
                    veTheVe(g2, ve);
                } finally {
                    g2.dispose();
                }
            }
        };
        previewCanvas.setOpaque(false);
        previewCanvas.setPreferredSize(new Dimension(CARD_W + 16, CARD_H + 16));

        // 3 nút thao tác ở đáy: LƯU PDF | IN NGAY | ĐÓNG
        JButton btnLuuPdf = new JButton("LƯU FILE PDF");
        btnLuuPdf.setPreferredSize(new Dimension(165, 42));
        btnLuuPdf.setBackground(new Color(31, 127, 70));
        btnLuuPdf.setForeground(Color.WHITE);
        btnLuuPdf.setFont(AppFonts.bodyBold(14f));
        btnLuuPdf.setFocusPainted(false);
        btnLuuPdf.putClientProperty("JButton.buttonType", "roundRect");
        btnLuuPdf.addActionListener(e -> xuLyChonVaLuuPdf(dialog, ve));

        JButton btnIn = new JButton("IN TRỰC TIẾP");
        btnIn.setPreferredSize(new Dimension(155, 42));
        btnIn.setBackground(MAU_VANG);
        btnIn.setForeground(new Color(28, 22, 0));
        btnIn.setFont(AppFonts.bodyBold(14f));
        btnIn.setFocusPainted(false);
        btnIn.putClientProperty("JButton.buttonType", "roundRect");
        btnIn.addActionListener(e -> inTrucTiep(dialog, ve));

        JButton btnDong = new JButton("ĐÓNG");
        btnDong.setPreferredSize(new Dimension(115, 42));
        btnDong.setBackground(new Color(34, 39, 43));
        btnDong.setForeground(new Color(231, 234, 235));
        btnDong.setFont(AppFonts.bodyBold(14f));
        btnDong.setFocusPainted(false);
        btnDong.putClientProperty("JButton.buttonType", "roundRect");
        btnDong.addActionListener(e -> dialog.dispose());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(50, 58, 63)));
        footer.add(btnLuuPdf);
        footer.add(btnIn);
        footer.add(btnDong);

        root.add(top, BorderLayout.NORTH);
        root.add(previewCanvas, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    private static void xuLyChonVaLuuPdf(Component parent, MonthlyPass ve) {
        JFileChooser chonFile = new JFileChooser();
        chonFile.setDialogTitle("Lưu thẻ vé định kỳ ra PDF");
        String tenMacDinh = "the-ve-" + ve.getMaVe().toLowerCase(Locale.ROOT) + ".pdf";
        chonFile.setSelectedFile(new File(tenMacDinh));

        if (chonFile.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chonFile.getSelectedFile();
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            file = new File(file.getParentFile(), file.getName() + ".pdf");
        }

        if (file.exists()) {
            int ghiDe = JOptionPane.showConfirmDialog(
                    parent, "File đã tồn tại. Bạn muốn ghi đè?",
                    "Xác nhận ghi đè", JOptionPane.YES_NO_OPTION);
            if (ghiDe != JOptionPane.YES_OPTION) return;
        }

        try {
            xuatPdf(ve, file);
            int moFile = JOptionPane.showConfirmDialog(
                    parent,
                    "Xuất file PDF thành công!\nĐường dẫn: " + file.getAbsolutePath() + "\n\nBạn có muốn mở file xem ngay không?",
                    "Xuất PDF thành công",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE
            );
            if (moFile == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent, "Không thể xuất file PDF: " + ex.getMessage(),
                    "Lỗi xuất PDF", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== 2. VẼ THẺ VÉ NẰM NGANG (GRAPHICS2D) ====================
    private static void veTheVe(Graphics2D g2, MonthlyPass ve) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Shape khungBoGoc = new RoundRectangle2D.Double(1, 1, CARD_W - 2, CARD_H - 2, 22, 22);
        Shape clipCu = g2.getClip();
        g2.setClip(khungBoGoc);

        // Nền giấy trắng kem toàn thẻ
        g2.setColor(MAU_NEN_THE);
        g2.fillRect(0, 0, CARD_W, CARD_H);

        // Thanh Header đen ở trên cùng
        int headerH = 68;
        g2.setColor(MAU_HEADER);
        g2.fillRect(0, 0, CARD_W, headerH);

        // Dải nhấn vàng mỏng dưới Header
        g2.setColor(MAU_VANG);
        g2.fillRect(0, headerH, CARD_W, 4);

        // Logo chữ P vàng giống hệt Header app chính
        int logoX = 24, logoY = 15, logoSize = 38;
        g2.setColor(MAU_VANG);
        g2.fillRoundRect(logoX, logoY, logoSize, logoSize, 6, 6);
        g2.setColor(new Color(28, 22, 0));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(logoX, logoY, logoSize, logoSize, 6, 6);

        g2.setFont(AppFonts.display(26f));
        FontMetrics fmLogo = g2.getFontMetrics();
        g2.drawString("P",
                logoX + (logoSize - fmLogo.stringWidth("P")) / 2,
                logoY + (logoSize - fmLogo.getHeight()) / 2 + fmLogo.getAscent() + 2);

        // Tiêu đề trên Header
        g2.setFont(AppFonts.display(23f));
        g2.setColor(new Color(240, 240, 236));
        g2.drawString("THẺ VÉ ĐỊNH KỲ", logoX + logoSize + 14, 34);

        g2.setFont(AppFonts.body(11f));
        g2.setColor(new Color(167, 174, 178));
        g2.drawString("Nhóm 6 - Parking Manager", logoX + logoSize + 14, 52);

        // Nhãn loại vé + Mã vé ở góc phải Header
        String loaiVeUpper = ve.getLoaiVe().toUpperCase(Locale.ROOT);
        g2.setFont(AppFonts.bodyBold(12f));
        FontMetrics fmBadge = g2.getFontMetrics();
        int badgeW = fmBadge.stringWidth(loaiVeUpper) + 22;
        int badgeH = 26;
        int badgeX = CARD_W - badgeW - 24;
        int badgeY = 21;

        g2.setColor(MAU_VANG);
        g2.fillRoundRect(badgeX, badgeY, badgeW, badgeH, 12, 12);
        g2.setColor(new Color(28, 22, 0));
        g2.drawString(loaiVeUpper, badgeX + 11, badgeY + 17);

        g2.setFont(AppFonts.display(22f));
        g2.setColor(Color.WHITE);
        FontMetrics fmId = g2.getFontMetrics();
        g2.drawString(ve.getMaVe(), badgeX - fmId.stringWidth(ve.getMaVe()) - 14, 42);

        // Đường răng cưa chia 2 khu vực (Trái: Thông tin | Phải: Cuống QR)
        int xChia = 528;
        Stroke strokeCu = g2.getStroke();
        g2.setColor(new Color(185, 192, 198));
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[]{6f, 5f}, 0f));
        g2.drawLine(xChia, headerH + 14, xChia, CARD_H - 14);
        g2.setStroke(strokeCu);

        // ---------------- KHU TRÁI: THÔNG TIN XE & CHỦ VÉ ----------------
        int xTrai = 28;
        int yBienSo = headerH + 22;

        // Vẽ khung biển số chuẩn font BienSo
        String textBienSo = ve.getBienSo().toUpperCase(Locale.ROOT);
        Font fontBS = AppFonts.BienSo(26f);
        g2.setFont(fontBS);
        FontMetrics fmBS = g2.getFontMetrics();
        int bsW = fmBS.stringWidth(textBienSo) + 28;
        int bsH = 42;

        g2.setColor(Color.WHITE);
        g2.fillRoundRect(xTrai, yBienSo, bsW, bsH, 6, 6);
        g2.setColor(MAU_VIEN_THE);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(xTrai, yBienSo, bsW, bsH, 6, 6);

        int yChuBS = yBienSo + (bsH - fmBS.getHeight()) / 2 + fmBS.getAscent() + 4;
        g2.drawString(textBienSo, xTrai + 14, yChuBS);

        // Nhãn loại xe ngay cạnh biển số
        int xLoaiXe = xTrai + bsW + 14;
        g2.setFont(AppFonts.bodyBold(11f));
        g2.setColor(MAU_CHU_PHU);
        g2.drawString("LOẠI XE", xLoaiXe, yBienSo + 14);

        g2.setFont(AppFonts.bodyBold(16f));
        g2.setColor(MAU_CHU_DAM);
        g2.drawString(ve.getLoaiXe().toUpperCase(Locale.ROOT), xLoaiXe, yBienSo + 35);

        // Lưới thông tin 2 cột x 2 hàng
        int yHang1 = yBienSo + 68;
        int yHang2 = yHang1 + 52;
        int xCot2 = xTrai + 255;

        veMucThongTin(g2, "CHỦ SỞ HỮU", ve.getChuXe(), xTrai, yHang1, MAU_CHU_DAM);
        veMucThongTin(g2, "SỐ ĐIỆN THOẠI", ve.getSoDienThoai(), xCot2, yHang1, MAU_CHU_DAM);
        veMucThongTin(g2, "NGÀY ĐĂNG KÝ", ve.getNgayDangKy().format(DF_NGAY), xTrai, yHang2, MAU_CHU_DAM);

        Color mauHan = MAU_XANH_LA;
        if (ve.getTrangThai() == MonthlyPass.TrangThai.SAP_HET_HAN) mauHan = new Color(202, 138, 4);
        else if (ve.getTrangThai() == MonthlyPass.TrangThai.HET_HAN) mauHan = MAU_DO;
        veMucThongTin(g2, "CÓ GIÁ TRỊ ĐẾN", ve.getNgayHetHan().format(DF_NGAY), xCot2, yHang2, mauHan);

        // Thanh tổng phí & ghi chú dưới đáy khu trái
        int yKeDuoi = CARD_H - 58;
        g2.setColor(MAU_KE_NHAT);
        g2.setStroke(new BasicStroke(1f));
        g2.drawLine(xTrai, yKeDuoi, xChia - 22, yKeDuoi);

        g2.setFont(AppFonts.bodyBold(11f));
        g2.setColor(MAU_CHU_PHU);
        g2.drawString("PHÍ ĐÃ THU", xTrai, yKeDuoi + 18);

        g2.setFont(AppFonts.display(22f));
        g2.setColor(MAU_CHU_DAM);
        g2.drawString(dinhDangTien(ve.getPhiDaThu()), xTrai, yKeDuoi + 42);

        g2.setFont(AppFonts.body(11f));
        g2.setColor(MAU_CHU_PHU);
        String ghiChu = "Vui lòng xuất trình thẻ khi ra/vào bãi";
        FontMetrics fmGC = g2.getFontMetrics();
        g2.drawString(ghiChu, xChia - 22 - fmGC.stringWidth(ghiChu), yKeDuoi + 36);

        // ---------------- KHU PHẢI: MÃ QR XÁC THỰC ----------------
        int khuPhaiRong = CARD_W - xChia;
        int qrBoxSize = 166;
        int qrBoxX = xChia + (khuPhaiRong - qrBoxSize) / 2;
        int qrBoxY = headerH + 24;

        // Khung trắng viền mảnh bọc QR (đảm bảo vùng quiet-zone để camera quét cực nhạy)
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(qrBoxX, qrBoxY, qrBoxSize, qrBoxSize, 10, 10);
        g2.setColor(MAU_KE_NHAT);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(qrBoxX, qrBoxY, qrBoxSize, qrBoxSize, 10, 10);

        String qrPayload = taoNoiDungQr(ve);
        boolean[][] maTranQr = QrCodeV2.encode(qrPayload);
        veMaTranQr(g2, maTranQr, qrBoxX + 12, qrBoxY + 12, qrBoxSize - 24);

        // Mã vé & chữ hướng dẫn ngay dưới mã QR
        int tamPhai = xChia + khuPhaiRong / 2;
        g2.setFont(AppFonts.display(20f));
        g2.setColor(MAU_CHU_DAM);
        FontMetrics fmQrMa = g2.getFontMetrics();
        g2.drawString(ve.getMaVe(), tamPhai - fmQrMa.stringWidth(ve.getMaVe()) / 2, qrBoxY + qrBoxSize + 28);

        g2.setFont(AppFonts.bodyBold(10f));
        g2.setColor(MAU_CHU_PHU);
        String txtQuet = "QUÉT MÃ QR ĐỂ XÁC THỰC";
        FontMetrics fmQuet = g2.getFontMetrics();
        g2.drawString(txtQuet, tamPhai - fmQuet.stringWidth(txtQuet) / 2, qrBoxY + qrBoxSize + 46);

        // Khôi phục clip và vẽ viền ngoài bo góc sắc nét
        g2.setClip(clipCu);
        g2.setColor(MAU_VIEN_THE);
        g2.setStroke(new BasicStroke(2f));
        g2.draw(khungBoGoc);
    }

    private static void veMucThongTin(Graphics2D g2, String nhan, String giaTri, int x, int y, Color mauGiaTri) {
        g2.setFont(AppFonts.bodyBold(11f));
        g2.setColor(MAU_CHU_PHU);
        g2.drawString(nhan, x, y);

        g2.setFont(AppFonts.bodyBold(16f));
        g2.setColor(mauGiaTri);
        g2.drawString(giaTri, x, y + 22);
    }

    private static String taoNoiDungQr(MonthlyPass ve) {
        String dayDu = ve.getMaVe() + "|" + ve.getBienSo() + "|" + ve.getNgayHetHan().format(DF_NGAY);
        if (dayDu.getBytes(StandardCharsets.UTF_8).length <= 32) {
            return dayDu;
        }
        return ve.getMaVe() + "|" + ve.getBienSo();
    }

    private static void veMaTranQr(Graphics2D g2, boolean[][] matrix, int x, int y, int size) {
        int n = matrix.length;
        double cell = size / (double) n;
        Object oldAA = g2.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
        // Tắt khử răng cưa khi vẽ ô vuông QR để viền đen trắng sắc nét tuyệt đối
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2.setColor(Color.BLACK);

        for (int r = 0; r < n; r++) {
            int py = y + (int) Math.floor(r * cell);
            int ph = (y + (int) Math.floor((r + 1) * cell)) - py;
            for (int c = 0; c < n; c++) {
                if (matrix[r][c]) {
                    int px = x + (int) Math.floor(c * cell);
                    int pw = (x + (int) Math.floor((c + 1) * cell)) - px;
                    g2.fillRect(px, py, pw, ph);
                }
            }
        }
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAA);
    }

    // ==================== 3. XUẤT PDF CHUẨN 1.4 (KHÔNG CẦN THƯ VIỆN NGOÀI) ====================
    public static void xuatPdf(MonthlyPass ve, File outputFile) throws IOException {
        // Render ảnh độ phân giải cao (3x ~ 300 DPI) có viền lề trắng xung quanh thẻ
        int pad = 20;
        int scale = 3;
        int imgW = (CARD_W + pad * 2) * scale;
        int imgH = (CARD_H + pad * 2) * scale;

        BufferedImage img = new BufferedImage(imgW, imgH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        try {
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, imgW, imgH);
            g2.scale(scale, scale);
            g2.translate(pad, pad);
            veTheVe(g2, ve);
        } finally {
            g2.dispose();
        }

        // Nén sang JPEG chất lượng cao (0.96) để nhúng vào luồng /DCTDecode của PDF
        byte[] jpegBytes = nenJpegChatLuongCao(img, 0.96f);

        // Kích thước trang PDF theo đơn vị point (1 pt = 1/72 inch, ngang ~19.5cm x 9cm)
        float pageW = 560f;
        float pageH = pageW * imgH / (float) imgW;

        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        long[] offsets = new long[6];

        ghiAscii(pdf, "%PDF-1.4\n%\u00E2\u00E3\u00CF\u00D3\n");

        // 1: Catalog
        offsets[1] = pdf.size();
        ghiAscii(pdf, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        // 2: Pages
        offsets[2] = pdf.size();
        ghiAscii(pdf, "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

        // 3: Page
        offsets[3] = pdf.size();
        ghiAscii(pdf, String.format(Locale.US,
                "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 %.2f %.2f] "
                        + "/Resources << /XObject << /Im0 4 0 R >> >> /Contents 5 0 R >>\nendobj\n",
                pageW, pageH));

        // 4: Image XObject (JPEG)
        offsets[4] = pdf.size();
        ghiAscii(pdf, String.format(Locale.US,
                "4 0 obj\n<< /Type /XObject /Subtype /Image /Width %d /Height %d "
                        + "/ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length %d >>\nstream\n",
                imgW, imgH, jpegBytes.length));
        pdf.write(jpegBytes);
        ghiAscii(pdf, "\nendstream\nendobj\n");

        // 5: Content Stream vẽ ảnh phủ vừa trang PDF
        String drawCmd = String.format(Locale.US, "q %.2f 0 0 %.2f 0 0 cm /Im0 Do Q\n", pageW, pageH);
        byte[] drawBytes = drawCmd.getBytes(StandardCharsets.US_ASCII);
        offsets[5] = pdf.size();
        ghiAscii(pdf, String.format(Locale.US, "5 0 obj\n<< /Length %d >>\nstream\n", drawBytes.length));
        pdf.write(drawBytes);
        ghiAscii(pdf, "endstream\nendobj\n");

        // Bảng xref chuẩn 20 byte mỗi dòng
        long xrefPos = pdf.size();
        ghiAscii(pdf, "xref\n0 6\n0000000000 65535 f \n");
        for (int i = 1; i <= 5; i++) {
            ghiAscii(pdf, String.format(Locale.US, "%010d 00000 n \n", offsets[i]));
        }
        ghiAscii(pdf, String.format(Locale.US,
                "trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n%d\n%%%%EOF\n", xrefPos));

        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            pdf.writeTo(fos);
        }
    }

    private static byte[] nenJpegChatLuongCao(BufferedImage img, float quality) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        ImageWriter writer = writers.next();
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(baos)) {
            writer.setOutput(ios);
            ImageWriteParam param = writer.getDefaultWriteParam();
            if (param.canWriteCompressed()) {
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality(quality);
            }
            writer.write(null, new IIOImage(img, null, null), param);
        } finally {
            writer.dispose();
        }
        return baos.toByteArray();
    }

    private static void ghiAscii(ByteArrayOutputStream out, String s) throws IOException {
        out.write(s.getBytes(StandardCharsets.ISO_8859_1));
    }

    // ==================== 4. IN TRỰC TIẾP QUA PRINTERJOB ====================
    public static void inTrucTiep(Component parent, MonthlyPass ve) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("TheVe_" + ve.getMaVe());
        job.setPrintable((graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) return Printable.NO_SUCH_PAGE;

            Graphics2D g2 = (Graphics2D) graphics.create();
            try {
                double maxW = pageFormat.getImageableWidth();
                double maxH = pageFormat.getImageableHeight();
                double scale = Math.min(1.0, Math.min(maxW / CARD_W, maxH / CARD_H));

                double drawW = CARD_W * scale;
                double x = pageFormat.getImageableX() + (maxW - drawW) / 2.0;
                double y = pageFormat.getImageableY() + 20.0;

                g2.translate(x, y);
                g2.scale(scale, scale);
                veTheVe(g2, ve);
            } finally {
                g2.dispose();
            }
            return Printable.PAGE_EXISTS;
        });

        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(parent, "Không thể in thẻ vé: " + ex.getMessage(),
                        "Lỗi in ấn", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static String dinhDangTien(long soTien) {
        return String.format(Locale.US, "%,d", soTien).replace(",", ".") + "đ";
    }

    // ==================== 5. BỘ MÃ HÓA QR CODE THẬT VERSION 2-L (25x25) ====================
    private static final class QrCodeV2 {
        private static final int SIZE = 25;
        private static final int DATA_CODEWORDS = 34;
        private static final int EC_CODEWORDS = 10;
        // Chuỗi format 15-bit cho EC Level L (01) + Mask 0 (000) đã XOR với 0x5412
        private static final int FORMAT_BITS_L_MASK0 = 0x77C4;

        public static boolean[][] encode(String text) {
            byte[] raw = text.getBytes(StandardCharsets.UTF_8);
            int len = Math.min(raw.length, 32);

            // 1. Đóng gói luồng bit chế độ Byte (0100 + 8-bit độ dài + dữ liệu + 0000 + đệm EC/11)
            byte[] data = new byte[DATA_CODEWORDS];
            int bitPos = 0;
            bitPos = ghiBits(data, bitPos, 0b0100, 4);
            bitPos = ghiBits(data, bitPos, len, 8);
            for (int i = 0; i < len; i++) {
                bitPos = ghiBits(data, bitPos, raw[i] & 0xFF, 8);
            }
            bitPos = ghiBits(data, bitPos, 0, 4); // Terminator 4 bit (đưa về tròn byte)

            int bytePos = bitPos / 8;
            boolean chan = true;
            while (bytePos < DATA_CODEWORDS) {
                data[bytePos++] = (byte) (chan ? 0xEC : 0x11);
                chan = !chan;
            }

            // 2. Tính 10 byte sửa lỗi Reed-Solomon trên trường GF(256)
            byte[] ec = tinhReedSolomon(data, EC_CODEWORDS);
            byte[] allBytes = new byte[DATA_CODEWORDS + EC_CODEWORDS];
            System.arraycopy(data, 0, allBytes, 0, DATA_CODEWORDS);
            System.arraycopy(ec, 0, allBytes, DATA_CODEWORDS, EC_CODEWORDS);

            // 3. Vẽ các mẫu chức năng (Finder, Timing, Alignment, Format)
            boolean[][] modules = new boolean[SIZE][SIZE];
            boolean[][] isFunc = new boolean[SIZE][SIZE];

            veFinder(modules, isFunc, 0, 0);
            veFinder(modules, isFunc, 0, SIZE - 7);
            veFinder(modules, isFunc, SIZE - 7, 0);
            veAlignment(modules, isFunc, 18, 18);

            for (int i = 8; i < SIZE - 8; i++) {
                datFunc(modules, isFunc, 6, i, i % 2 == 0);
                datFunc(modules, isFunc, i, 6, i % 2 == 0);
            }
            veFormatBits(modules, isFunc);

            // 4. Rải bit dữ liệu theo đường zigzag từ phải sang trái và áp Mask 0: (r + c) % 2 == 0
            int tongBit = allBytes.length * 8;
            int idxBit = 0;
            for (int right = SIZE - 1; right >= 1; right -= 2) {
                if (right == 6) right = 5;
                boolean diLen = ((right + 1) & 2) == 0;
                for (int vert = 0; vert < SIZE; vert++) {
                    int r = diLen ? (SIZE - 1 - vert) : vert;
                    for (int j = 0; j < 2; j++) {
                        int c = right - j;
                        if (!isFunc[r][c]) {
                            boolean bit = false;
                            if (idxBit < tongBit) {
                                bit = ((allBytes[idxBit >>> 3] >>> (7 - (idxBit & 7))) & 1) != 0;
                                idxBit++;
                            }
                            if ((r + c) % 2 == 0) bit = !bit; // Áp Mask 0
                            modules[r][c] = bit;
                        }
                    }
                }
            }
            return modules;
        }

        private static int ghiBits(byte[] buf, int bitPos, int val, int count) {
            for (int i = count - 1; i >= 0; i--) {
                if (((val >>> i) & 1) != 0) {
                    buf[bitPos >>> 3] |= (byte) (1 << (7 - (bitPos & 7)));
                }
                bitPos++;
            }
            return bitPos;
        }

        private static void datFunc(boolean[][] m, boolean[][] f, int r, int c, boolean dark) {
            if (r >= 0 && r < SIZE && c >= 0 && c < SIZE) {
                m[r][c] = dark;
                f[r][c] = true;
            }
        }

        private static void veFinder(boolean[][] m, boolean[][] f, int r0, int c0) {
            for (int dr = -1; dr <= 7; dr++) {
                for (int dc = -1; dc <= 7; dc++) {
                    int dist = Math.max(Math.abs(dr - 3), Math.abs(dc - 3));
                    boolean dark = (dr >= 0 && dr <= 6 && dc >= 0 && dc <= 6) && (dist != 2);
                    datFunc(m, f, r0 + dr, c0 + dc, dark);
                }
            }
        }

        private static void veAlignment(boolean[][] m, boolean[][] f, int rc, int cc) {
            for (int dr = -2; dr <= 2; dr++) {
                for (int dc = -2; dc <= 2; dc++) {
                    int dist = Math.max(Math.abs(dr), Math.abs(dc));
                    datFunc(m, f, rc + dr, cc + dc, dist != 1);
                }
            }
        }

        private static void veFormatBits(boolean[][] m, boolean[][] f) {
            for (int i = 0; i <= 5; i++) datFunc(m, f, i, 8, layBitFormat(i));
            datFunc(m, f, 7, 8, layBitFormat(6));
            datFunc(m, f, 8, 8, layBitFormat(7));
            datFunc(m, f, 8, 7, layBitFormat(8));
            for (int i = 9; i <= 14; i++) datFunc(m, f, 8, 14 - i, layBitFormat(i));

            for (int i = 0; i <= 7; i++) datFunc(m, f, 8, SIZE - 1 - i, layBitFormat(i));
            for (int i = 8; i <= 14; i++) datFunc(m, f, SIZE - 15 + i, 8, layBitFormat(i));
            datFunc(m, f, SIZE - 8, 8, true); // Dark module bắt buộc
        }

        private static boolean layBitFormat(int i) {
            return ((FORMAT_BITS_L_MASK0 >>> i) & 1) != 0;
        }

        private static byte[] tinhReedSolomon(byte[] data, int deg) {
            int[] gen = new int[deg];
            gen[deg - 1] = 1;
            int root = 1;
            for (int i = 0; i < deg; i++) {
                for (int j = 0; j < deg; j++) {
                    gen[j] = gfMul(gen[j], root);
                    if (j + 1 < deg) gen[j] ^= gen[j + 1];
                }
                root = gfMul(root, 0x02);
            }

            int[] ec = new int[deg];
            for (byte b : data) {
                int factor = (b & 0xFF) ^ ec[0];
                System.arraycopy(ec, 1, ec, 0, deg - 1);
                ec[deg - 1] = 0;
                for (int j = 0; j < deg; j++) {
                    ec[j] ^= gfMul(gen[j], factor);
                }
            }

            byte[] out = new byte[deg];
            for (int i = 0; i < deg; i++) out[i] = (byte) ec[i];
            return out;
        }

        private static int gfMul(int x, int y) {
            int r = 0;
            for (int i = 7; i >= 0; i--) {
                r = (r << 1) ^ ((r >>> 7) * 0x11D);
                r ^= ((y >>> i) & 1) * x;
            }
            return r;
        }
    }
}
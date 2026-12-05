package code;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

// SIDEBAR ĐIỀU HƯỚNG + KHỐI PROFILE ĐÁY SIDEBAR
public class SidebarPanel extends JPanel {
    private static final Color NEN_SIDEBAR = new Color(17, 20, 22);
    private static final Color VIEN_NGAN = new Color(38, 44, 49);
    private static final Color CHU_THUONG = new Color(152, 162, 168);
    private static final Color CHU_CHINH = new Color(231, 234, 235);
    private static final Color CHU_HOVER = new Color(216, 222, 226);
    private static final Color MAU_VANG = new Color(242, 183, 5);
    private static final Color MAU_NHAN_VIEN = new Color(59, 130, 246);

    private static final int RONG_MO = 192;
    private static final int RONG_GON = 68;
    private static final int PAD_TREN = 18;
    private static final int PAD_DUOI = 14;
    private static final int PAD_NGANG = 10;
    private static final int CHIEU_CAO_MUC = 48;
    private static final int KHOANG_CACH_MUC = 8;
    private static final int CHIEU_CAO_PROFILE = 54;
    private static final int KHOANG_CACH_PROFILE_THUGON = 6;
    private static final int THOI_LUONG_TRUOT_MS = 240;

    private static class MucMenu {
        final String ten;
        final MenuIcon icon;
        float mucChon;   // 0.0 -> 1.0 (mức độ sáng vàng)
        float mucHover;  // 0.0 -> 1.0 (mức độ nổi khi rê chuột)

        MucMenu(String ten, MenuIcon icon, boolean macDinhChon) {
            this.ten = ten;
            this.icon = icon;
            this.mucChon = macDinhChon ? 1f : 0f;
        }
    }

    private final List<MucMenu> dsMuc = new ArrayList<>();
    private final IntConsumer onTabChanged;

    private UserAccount nguoiDung;
    private Runnable onDoiMatKhau;
    private Runnable onDangXuat;

    private int tabDangChon = 0;
    private int mucDangHover = -1; // >= 0: tab menu, -2: nút thu gọn, -3: khối profile, -1: khoảng trống
    private float hoverThuGon = 0f;
    private float hoverProfile = 0f;
    private boolean dangMo = true;

    // Biến điều khiển animation trượt của khối Pill
    private double pillY = PAD_TREN;
    private double pillBatDauY = PAD_TREN;
    private double pillDichY = PAD_TREN;
    private long mocTruotMs = 0;
    private boolean dangTruot = false;
    private final Timer timerAnim;
    private static final int THOI_LUONG_CO_GIAN_MS = 200;
    private double rongHienTai = RONG_MO;
    private double rongBatDau = RONG_MO;
    private double rongDich = RONG_MO;
    private long mocCoGianMs = 0;
    private boolean dangCoGian = false;

    public SidebarPanel(IntConsumer onTabChanged) {
        this.onTabChanged = onTabChanged;
        setOpaque(true);
        setBackground(NEN_SIDEBAR);
        setPreferredSize(new Dimension(RONG_MO, 0));
        ToolTipManager.sharedInstance().registerComponent(this);

        timerAnim = new Timer(16, e -> capNhatAnimation());

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                capNhatHover(timMucTai(e.getX(), e.getY()));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                capNhatHover(-1);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                int muc = timMucTai(e.getX(), e.getY());
                if (muc >= 0) {
                    chonTab(muc, true);
                } else if (muc == -2) {
                    daoTrangThaiThuGon();
                } else if (muc == -3 && nguoiDung != null) {
                    hienMenuTaiKhoan();
                }
            }
        };
        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    public void setNguoiDung(UserAccount nguoiDung, Runnable onDoiMatKhau, Runnable onDangXuat) {
        this.nguoiDung = nguoiDung;
        this.onDoiMatKhau = onDoiMatKhau;
        this.onDangXuat = onDangXuat;
        repaint();
    }

    private void hienMenuTaiKhoan() {
        JPopupMenu popup = new JPopupMenu();

        JMenuItem itemTen = new JMenuItem(nguoiDung.getHoTen() + " (" + nguoiDung.getTenDangNhap() + ")");
        itemTen.setEnabled(false);
        itemTen.setFont(AppFonts.bodyBold(12f));

        JMenuItem itemDoiMK = new JMenuItem("Đổi mật khẩu");
        itemDoiMK.setFont(AppFonts.body(14f));
        itemDoiMK.addActionListener(e -> {
            if (onDoiMatKhau != null) onDoiMatKhau.run();
        });

        JMenuItem itemDangXuat = new JMenuItem("Đăng xuất");
        itemDangXuat.setFont(AppFonts.bodyBold(14f));
        itemDangXuat.setForeground(new Color(239, 68, 68));
        itemDangXuat.addActionListener(e -> {
            if (onDangXuat != null) onDangXuat.run();
        });

        popup.add(itemTen);
        popup.addSeparator();
        popup.add(itemDoiMK);
        popup.add(itemDangXuat);

        popup.show(this, getWidth() - 4, layToaDoYProfile());
    }

    public void themMuc(String ten, MenuIcon icon) {
        boolean laDauTien = dsMuc.isEmpty();
        dsMuc.add(new MucMenu(ten, icon, laDauTien));
        if (laDauTien) {
            pillY = layToaDoYMuc(0);
            pillBatDauY = pillY;
            pillDichY = pillY;
        }
        repaint();
    }

    public void chonTab(int index, boolean kichHoatCallback) {
        if (index < 0 || index >= dsMuc.size()) return;
        if (index != tabDangChon) {
            tabDangChon = index;
            pillBatDauY = pillY;
            pillDichY = layToaDoYMuc(index);
            mocTruotMs = System.currentTimeMillis();
            dangTruot = true;
            batTimer();
        }
        if (kichHoatCallback && onTabChanged != null) {
            onTabChanged.accept(index);
        }
    }

    private void daoTrangThaiThuGon() {
        dangMo = !dangMo;
        rongBatDau = rongHienTai;
        rongDich = dangMo ? RONG_MO : RONG_GON;
        mocCoGianMs = System.currentTimeMillis();
        dangCoGian = true;
        batTimer();
    }

    private void capNhatHover(int mucMoi) {
        if (mucMoi == mucDangHover) return;
        mucDangHover = mucMoi;
        setCursor(mucMoi != -1
                ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                : Cursor.getDefaultCursor());
        batTimer();
    }

    private void batTimer() {
        if (!timerAnim.isRunning()) {
            timerAnim.start();
        }
    }

    private void capNhatAnimation() {
        boolean conChay = false;

        // 1. Trượt khối pill theo đường cong cubic ease-out
        if (dangTruot) {
            long daTroi = System.currentTimeMillis() - mocTruotMs;
            double t = Math.min(1.0, daTroi / (double) THOI_LUONG_TRUOT_MS);
            double ease = 1.0 - Math.pow(1.0 - t, 3);
            pillY = pillBatDauY + (pillDichY - pillBatDauY) * ease;
            if (t >= 1.0) {
                pillY = pillDichY;
                dangTruot = false;
            } else {
                conChay = true;
            }
        }

        // 1b. Co giãn chiều rộng sidebar mượt (cubic ease-out)
        if (dangCoGian) {
            long daTroi = System.currentTimeMillis() - mocCoGianMs;
            double t = Math.min(1.0, daTroi / (double) THOI_LUONG_CO_GIAN_MS);
            double ease = 1.0 - Math.pow(1.0 - t, 3);
            rongHienTai = rongBatDau + (rongDich - rongBatDau) * ease;

            int wMoi = (int) Math.round(rongHienTai);
            if (getPreferredSize().width != wMoi) {
                setPreferredSize(new Dimension(wMoi, 0));
                Container parent = getParent();
                if (parent != null) {
                    parent.revalidate();
                }
            }

            if (t >= 1.0) {
                rongHienTai = rongDich;
                dangCoGian = false;
                setPreferredSize(new Dimension((int) rongDich, 0));
                Container parent = getParent();
                if (parent != null) {
                    parent.revalidate();
                    parent.repaint();
                }
            } else {
                conChay = true;
            }
        }

        // 2. Chuyển mượt độ sáng chọn và độ sáng hover cho từng mục
        float buoc = 0.16f;
        for (int i = 0; i < dsMuc.size(); i++) {
            MucMenu m = dsMuc.get(i);
            float dichChon = (i == tabDangChon) ? 1f : 0f;
            float dichHover = (i == mucDangHover && i != tabDangChon) ? 1f : 0f;

            if (Math.abs(dichChon - m.mucChon) <= buoc) {
                m.mucChon = dichChon;
            } else {
                m.mucChon += (dichChon > m.mucChon) ? buoc : -buoc;
                conChay = true;
            }

            if (Math.abs(dichHover - m.mucHover) <= buoc) {
                m.mucHover = dichHover;
            } else {
                m.mucHover += (dichHover > m.mucHover) ? buoc : -buoc;
                conChay = true;
            }
        }

        float dichHoverThuGon = (mucDangHover == -2) ? 1f : 0f;
        if (Math.abs(dichHoverThuGon - hoverThuGon) <= buoc) {
            hoverThuGon = dichHoverThuGon;
        } else {
            hoverThuGon += (dichHoverThuGon > hoverThuGon) ? buoc : -buoc;
            conChay = true;
        }

        float dichHoverProfile = (mucDangHover == -3) ? 1f : 0f;
        if (Math.abs(dichHoverProfile - hoverProfile) <= buoc) {
            hoverProfile = dichHoverProfile;
        } else {
            hoverProfile += (dichHoverProfile > hoverProfile) ? buoc : -buoc;
            conChay = true;
        }

        repaint();
        if (!conChay) {
            timerAnim.stop();
        }
    }

    private int layToaDoYMuc(int index) {
        return PAD_TREN + index * (CHIEU_CAO_MUC + KHOANG_CACH_MUC);
    }

    private int layToaDoYThuGon() {
        int themProfile = (nguoiDung != null) ? (CHIEU_CAO_PROFILE + KHOANG_CACH_PROFILE_THUGON + 18) : 16;
        int yToiThieu = layToaDoYMuc(dsMuc.size()) + themProfile;
        return Math.max(yToiThieu, getHeight() - PAD_DUOI - CHIEU_CAO_MUC);
    }

    private int layToaDoYProfile() {
        return layToaDoYThuGon() - KHOANG_CACH_PROFILE_THUGON - CHIEU_CAO_PROFILE;
    }

    private int timMucTai(int x, int y) {
        if (x < PAD_NGANG || x > getWidth() - PAD_NGANG) return -1;
        for (int i = 0; i < dsMuc.size(); i++) {
            int yMuc = layToaDoYMuc(i);
            if (y >= yMuc && y <= yMuc + CHIEU_CAO_MUC) {
                return i;
            }
        }
        if (nguoiDung != null) {
            int yProfile = layToaDoYProfile();
            if (y >= yProfile && y <= yProfile + CHIEU_CAO_PROFILE) {
                return -3;
            }
        }
        int yThuGon = layToaDoYThuGon();
        if (y >= yThuGon && y <= yThuGon + CHIEU_CAO_MUC) {
            return -2;
        }
        return -1;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        int muc = timMucTai(e.getX(), e.getY());
        if (muc == -3 && nguoiDung != null) {
            return nguoiDung.getHoTen() + " (" + nguoiDung.getTenVaiTroHienThi() + ") - Nhấn để tùy chọn";
        }
        if (dangMo) return null;
        if (muc >= 0) return dsMuc.get(muc).ten;
        if (muc == -2) return "Mở rộng menu";
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int pillW = w - PAD_NGANG * 2;
            double arc = dangMo ? 14.0 : 12.0;

            // Vạch ngăn dọc mảnh bên phải ngăn cách với vùng nội dung
            g2.setColor(VIEN_NGAN);
            g2.drawLine(w - 1, 0, w - 1, h);

            // 1. Vẽ nền hover mờ nhẹ cho mục đang rê chuột (chưa chọn)
            for (int i = 0; i < dsMuc.size(); i++) {
                MucMenu m = dsMuc.get(i);
                if (m.mucHover > 0.01f) {
                    int yMuc = layToaDoYMuc(i);
                    g2.setColor(new Color(255, 255, 255, Math.round(14 * m.mucHover)));
                    g2.fill(new RoundRectangle2D.Double(PAD_NGANG, yMuc, pillW, CHIEU_CAO_MUC, arc, arc));
                }
            }

            // 2. Vẽ khối Pill phẳng trượt mượt đằng sau tab đang chọn
            if (!dsMuc.isEmpty()) {
                RoundRectangle2D pill = new RoundRectangle2D.Double(PAD_NGANG, pillY, pillW, CHIEU_CAO_MUC, arc, arc);
                g2.setColor(new Color(43, 49, 54));
                g2.fill(pill);
                g2.setColor(new Color(58, 66, 72));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(pill);
            }

            float tyLeMo = (float) Math.max(0.0, Math.min(1.0,
                    (rongHienTai - RONG_GON) / (double) (RONG_MO - RONG_GON)));
            float alphaChu = Math.max(0f, Math.min(1f, (tyLeMo - 0.2f) / 0.8f));

            // 3. Vẽ icon và tiêu đề của từng mục (icon khóa cứng 1 cột dọc tuyệt đối)
            g2.setFont(AppFonts.bodyBold(14f));
            FontMetrics fm = g2.getFontMetrics();

            for (int i = 0; i < dsMuc.size(); i++) {
                MucMenu m = dsMuc.get(i);
                int yMuc = layToaDoYMuc(i);

                Color mauHover = tronMau(CHU_THUONG, CHU_HOVER, m.mucHover);
                Color mauHienTai = tronMau(mauHover, MAU_VANG, m.mucChon);

                int iconW = m.icon.getIconWidth();
                int iconH = m.icon.getIconHeight();
                int xIcon = (RONG_GON - iconW) / 2;
                int yIcon = yMuc + (CHIEU_CAO_MUC - iconH) / 2;

                m.icon.paintIcon(g2, xIcon, yIcon, mauHienTai);

                if (alphaChu > 0.02f) {
                    Graphics2D gText = (Graphics2D) g2.create();
                    gText.setClip(0, yMuc, Math.max(0, w - PAD_NGANG - 8), CHIEU_CAO_MUC);
                    gText.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alphaChu));
                    gText.setColor(mauHienTai);
                    int xChu = xIcon + iconW + 14;
                    int yChu = yMuc + (CHIEU_CAO_MUC - fm.getHeight()) / 2 + fm.getAscent();
                    gText.drawString(m.ten, xChu, yChu);
                    gText.dispose();
                }
            }

            // 4. Vẽ khối Profile (Avatar placeholder + Tên + Vai trò) ngay trên nút Thu gọn
            if (nguoiDung != null) {
                int yProfile = layToaDoYProfile();

                // Vạch kẻ ngang mảnh ngăn cách khu menu với khu tài khoản
                g2.setColor(VIEN_NGAN);
                g2.drawLine(PAD_NGANG + 4, yProfile - 8, w - PAD_NGANG - 4, yProfile - 8);

                if (hoverProfile > 0.01f) {
                    g2.setColor(new Color(255, 255, 255, Math.round(16 * hoverProfile)));
                    g2.fill(new RoundRectangle2D.Double(PAD_NGANG, yProfile, pillW, CHIEU_CAO_PROFILE, arc, arc));
                }

                // Ô vuông bo góc Avatar placeholder (thẳng trục dọc với các icon trên)
                int kichThuocAv = 34;
                int xAv = (RONG_GON - kichThuocAv) / 2;
                int yAv = yProfile + (CHIEU_CAO_PROFILE - kichThuocAv) / 2;
                Color mauNhan = nguoiDung.isAdmin() ? MAU_VANG : MAU_NHAN_VIEN;

                RoundRectangle2D khungAv = new RoundRectangle2D.Double(xAv, yAv, kichThuocAv, kichThuocAv, 10, 10);
                g2.setColor(new Color(43, 49, 54));
                g2.fill(khungAv);
                g2.setColor(new Color(mauNhan.getRed(), mauNhan.getGreen(), mauNhan.getBlue(), 130));
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(khungAv);

                // 2 chữ cái viết tắt căn giữa ô avatar
                g2.setFont(AppFonts.bodyBold(13f));
                FontMetrics fmAv = g2.getFontMetrics();
                String chuTat = nguoiDung.getChuCaiDau();
                int xChuAv = xAv + (kichThuocAv - fmAv.stringWidth(chuTat)) / 2;
                int yChuAv = yAv + (kichThuocAv - fmAv.getHeight()) / 2 + fmAv.getAscent();
                g2.setColor(mauNhan);
                g2.drawString(chuTat, xChuAv, yChuAv);

                // Tên + Vai trò (tự mờ dần khi thu gọn sidebar)
                if (alphaChu > 0.02f) {
                    Graphics2D gText = (Graphics2D) g2.create();
                    int xChuP = xAv + kichThuocAv + 10;
                    int maxRongChu = Math.max(0, w - PAD_NGANG - 8 - xChuP);
                    gText.setClip(xChuP, yProfile, maxRongChu, CHIEU_CAO_PROFILE);
                    gText.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alphaChu));

                    gText.setFont(AppFonts.bodyBold(13f));
                    FontMetrics fmTen = gText.getFontMetrics();
                    gText.setColor(CHU_CHINH);
                    String tenHienThi = catChu(nguoiDung.getHoTen(), fmTen, maxRongChu);
                    gText.drawString(tenHienThi, xChuP, yProfile + 23);

                    gText.setFont(AppFonts.body(11f));
                    gText.setColor(mauNhan);
                    gText.drawString(nguoiDung.getTenVaiTroHienThi(), xChuP, yProfile + 39);
                    gText.dispose();
                }
            }

            // 5. Vẽ nút Thu gọn / Mở rộng ở đáy sidebar
            int yThuGon = layToaDoYThuGon();
            if (hoverThuGon > 0.01f) {
                g2.setColor(new Color(255, 255, 255, Math.round(14 * hoverThuGon)));
                g2.fill(new RoundRectangle2D.Double(PAD_NGANG, yThuGon, pillW, CHIEU_CAO_MUC, arc, arc));
            }

            Color mauThuGon = tronMau(CHU_THUONG, CHU_HOVER, hoverThuGon);
            g2.setColor(mauThuGon);

            int iconHamW = 16;
            int xHam = (RONG_GON - iconHamW) / 2;
            int yHam = yThuGon + (CHIEU_CAO_MUC - 14) / 2;
            g2.fillRoundRect(xHam, yHam, 16, 2, 2, 2);
            g2.fillRoundRect(xHam, yHam + 6, 16, 2, 2, 2);
            g2.fillRoundRect(xHam, yHam + 12, 16, 2, 2, 2);

            if (alphaChu > 0.02f) {
                Graphics2D gText = (Graphics2D) g2.create();
                gText.setClip(0, yThuGon, Math.max(0, w - PAD_NGANG - 8), CHIEU_CAO_MUC);
                gText.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alphaChu));
                gText.setFont(AppFonts.bodyBold(12f));
                gText.setColor(mauThuGon);
                FontMetrics fmTG = gText.getFontMetrics();
                int yChuTG = yThuGon + (CHIEU_CAO_MUC - fmTG.getHeight()) / 2 + fmTG.getAscent();
                gText.drawString("THU GỌN", xHam + iconHamW + 15, yChuTG);
                gText.dispose();
            }
        } finally {
            g2.dispose();
        }
    }

    private static String catChu(String text, FontMetrics fm, int maxWidth) {
        if (text == null || maxWidth <= 0) return "";
        if (fm.stringWidth(text) <= maxWidth) return text;
        String dots = "...";
        int end = text.length();
        while (end > 0 && fm.stringWidth(text.substring(0, end) + dots) > maxWidth) {
            end--;
        }
        return end > 0 ? text.substring(0, end) + dots : dots;
    }

    private static Color tronMau(Color a, Color b, float t) {
        float k = Math.max(0f, Math.min(1f, t));
        int r = Math.round(a.getRed() + (b.getRed() - a.getRed()) * k);
        int g = Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * k);
        int bl = Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * k);
        return new Color(r, g, bl);
    }
}
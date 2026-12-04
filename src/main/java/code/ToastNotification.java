package code;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

// MODULE THÔNG BÁO TOAST NỔI GÓC DƯỚI PHẢI (TRƯỢT + MỜ DẦN + XẾP CHỒNG)
public class ToastNotification {

    public enum Type {
        SUCCESS(new Color(31, 230, 71)),
        WARNING(new Color(242, 183, 5)),
        ERROR(new Color(220, 53, 69)),
        INFO(new Color(59, 130, 246));

        final Color mauNhan;
        Type(Color mauNhan) {
            this.mauNhan = mauNhan;
        }
    }

    private static final Color NEN_TOAST = new Color(34, 39, 43);
    private static final Color VIEN_TOAST = new Color(64, 73, 80);
    private static final Color CHU_TOAST = new Color(236, 238, 240);

    private static final int MAX_TOAST = 3;
    private static final int MARGIN_PHAI = 24;
    private static final int MARGIN_DUOI = 24;
    private static final int KHOANG_CACH = 10;

    // Lưu danh sách toast đang hiện theo từng cửa sổ để xếp chồng gọn gàng
    private static final Map<JLayeredPane, List<ToastItem>> dsTheoCuaSo = new WeakHashMap<>();

    public static void success(Component anchor, String noiDung) {
        show(anchor, noiDung, Type.SUCCESS, 2500);
    }

    public static void warning(Component anchor, String noiDung) {
        show(anchor, noiDung, Type.WARNING, 3000);
    }

    public static void error(Component anchor, String noiDung) {
        show(anchor, noiDung, Type.ERROR, 3200);
    }

    public static void info(Component anchor, String noiDung) {
        show(anchor, noiDung, Type.INFO, 2500);
    }

    public static void show(Component anchor, String noiDung, Type loai, int thoiGianGiuMs) {
        if (anchor == null || noiDung == null || noiDung.trim().isEmpty()) return;

        Runnable tacVu = () -> {
            Window win = (anchor instanceof Window)
                    ? (Window) anchor
                    : SwingUtilities.getWindowAncestor(anchor);
            if (!(win instanceof RootPaneContainer)) return;

            JLayeredPane layer = ((RootPaneContainer) win).getLayeredPane();
            List<ToastItem> ds = dsTheoCuaSo.computeIfAbsent(layer, k -> new ArrayList<>());

            // Nếu vượt quá 3 thanh cùng lúc -> đóng ngay thanh cũ nhất
            while (ds.size() >= MAX_TOAST) {
                ds.get(0).dongNgay();
            }

            ToastItem item = new ToastItem(layer, ds, noiDung.trim(), loai, thoiGianGiuMs);
            ds.add(item);
            layer.add(item, JLayeredPane.POPUP_LAYER);
            capNhatViTriXepChong(layer, ds);
            item.batDauHieuUng();
        };

        if (SwingUtilities.isEventDispatchThread()) {
            tacVu.run();
        } else {
            SwingUtilities.invokeLater(tacVu);
        }
    }

    private static void capNhatViTriXepChong(JLayeredPane layer, List<ToastItem> ds) {
        int layerW = layer.getWidth();
        int layerH = layer.getHeight();
        int yHienTai = layerH - MARGIN_DUOI;

        // Thanh mới nhất nằm dưới cùng, các thanh cũ đẩy dần lên trên
        for (int i = ds.size() - 1; i >= 0; i--) {
            ToastItem item = ds.get(i);
            int w = item.getToastWidth();
            int h = item.getToastHeight();
            int x = Math.max(12, layerW - w - MARGIN_PHAI);
            yHienTai -= h;
            item.setTargetPosition(x, yHienTai);
            yHienTai -= KHOANG_CACH;
        }
    }

    // ==================== COMPONENT VẼ TỪNG THANH TOAST ====================
    private static class ToastItem extends JComponent {
        private static final int ANIM_VAO_MS = 220;
        private static final int ANIM_RA_MS = 260;

        private final JLayeredPane layer;
        private final List<ToastItem> dsChung;
        private final String noiDung;
        private final Type loai;
        private final int thoiGianGiuMs;

        private final int toastW;
        private final int toastH = 48;
        private final Font fontChu = AppFonts.bodyBold(13.5f);

        private int targetX, targetY;
        private float alpha = 0f;
        private int offsetY = 18;
        private int giaiDoan = 0; // 0: đang trượt vào, 1: đang giữ, 2: đang mờ đi
        private long mocThoiGian;
        private Timer timer;
        private boolean daXoa = false;

        public ToastItem(JLayeredPane layer, List<ToastItem> dsChung, String noiDung, Type loai, int thoiGianGiuMs) {
            this.layer = layer;
            this.dsChung = dsChung;
            this.noiDung = noiDung;
            this.loai = loai;
            this.thoiGianGiuMs = thoiGianGiuMs;

            FontMetrics fm = getFontMetrics(fontChu);
            int rongChu = fm.stringWidth(noiDung);
            this.toastW = Math.max(250, Math.min(480, rongChu + 72));

            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText("Nhấn để đóng nhanh");

            // Click vào thanh toast để ẩn ngay lập tức
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    batDauAn();
                }
            });
        }

        public int getToastWidth() { return toastW; }
        public int getToastHeight() { return toastH; }

        public void setTargetPosition(int x, int y) {
            this.targetX = x;
            this.targetY = y;
            setBounds(targetX, targetY + offsetY, toastW, toastH);
        }

        public void batDauHieuUng() {
            mocThoiGian = System.currentTimeMillis();
            timer = new Timer(16, e -> capNhatKhungHinh());
            timer.start();
        }

        private void batDauAn() {
            if (giaiDoan == 2 || daXoa) return;
            giaiDoan = 2;
            mocThoiGian = System.currentTimeMillis();
        }

        public void dongNgay() {
            if (daXoa) return;
            daXoa = true;
            if (timer != null) timer.stop();
            dsChung.remove(this);
            layer.remove(this);
            capNhatViTriXepChong(layer, dsChung);
            layer.repaint();
        }

        private void capNhatKhungHinh() {
            long daTroi = System.currentTimeMillis() - mocThoiGian;

            if (giaiDoan == 0) {
                // Trượt lên + rõ dần (cubic ease-out)
                double t = Math.min(1.0, daTroi / (double) ANIM_VAO_MS);
                double ease = 1.0 - Math.pow(1.0 - t, 3);
                alpha = (float) ease;
                offsetY = (int) Math.round(18 * (1.0 - ease));
                setBounds(targetX, targetY + offsetY, toastW, toastH);
                repaint();
                if (t >= 1.0) {
                    giaiDoan = 1;
                    mocThoiGian = System.currentTimeMillis();
                }
            } else if (giaiDoan == 1) {
                // Giữ nguyên hiển thị và bám sát lề phải nếu cửa sổ đổi kích thước
                capNhatViTriXepChong(layer, dsChung);
                if (daTroi >= thoiGianGiuMs) {
                    giaiDoan = 2;
                    mocThoiGian = System.currentTimeMillis();
                }
            } else {
                // Mờ dần + trượt nhẹ xuống rồi tự gỡ bỏ
                double t = Math.min(1.0, daTroi / (double) ANIM_RA_MS);
                alpha = (float) (1.0 - t);
                offsetY = (int) Math.round(10 * t);
                setBounds(targetX, targetY + offsetY, toastW, toastH);
                repaint();
                if (t >= 1.0) {
                    dongNgay();
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));

                int w = getWidth();
                int h = getHeight();
                Shape khung = new RoundRectangle2D.Double(1, 1, w - 2, h - 2, 14, 14);

                // Nền tối bo góc
                g2.setColor(NEN_TOAST);
                g2.fill(khung);

                // Dải màu nhấn sát cạnh trái (cắt theo bo góc của khung)
                Shape clipCu = g2.getClip();
                g2.setClip(khung);
                g2.setColor(loai.mauNhan);
                g2.fillRect(1, 1, 6, h - 2);
                g2.setClip(clipCu);

                // Viền mảnh ngoài cùng
                g2.setColor(VIEN_TOAST);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(khung);

                // Vẽ icon vector tương ứng trạng thái
                veIconTrangThai(g2, 18, (h - 20) / 2, 20);

                // Vẽ nội dung thông báo (tự cắt dấu ... nếu quá dài)
                g2.setFont(fontChu);
                g2.setColor(CHU_TOAST);
                FontMetrics fm = g2.getFontMetrics();
                int xChu = 48;
                int rongToiDa = w - xChu - 16;
                String text = catChuNeuDai(noiDung, fm, rongToiDa);
                int yChu = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(text, xChu, yChu);
            } finally {
                g2.dispose();
            }
        }

        private void veIconTrangThai(Graphics2D g2, int x, int y, int s) {
            g2.setColor(loai.mauNhan);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawOval(x, y, s, s);

            if (loai == Type.SUCCESS) {
                // Dấu tích xanh lá
                g2.drawLine(x + 5, y + 10, x + 9, y + 14);
                g2.drawLine(x + 9, y + 14, x + 15, y + 6);
            } else if (loai == Type.WARNING) {
                // Dấu chấm than vàng
                g2.drawLine(x + 10, y + 5, x + 10, y + 11);
                g2.fillOval(x + 9, y + 14, 3, 3);
            } else if (loai == Type.ERROR) {
                // Dấu X đỏ
                g2.drawLine(x + 6, y + 6, x + 14, y + 14);
                g2.drawLine(x + 14, y + 6, x + 6, y + 14);
            } else {
                // Chữ i xanh dương
                g2.fillOval(x + 9, y + 4, 3, 3);
                g2.drawLine(x + 10, y + 9, x + 10, y + 15);
            }
        }

        private String catChuNeuDai(String s, FontMetrics fm, int maxW) {
            if (fm.stringWidth(s) <= maxW) return s;
            String duoi = "...";
            int len = s.length();
            while (len > 0 && fm.stringWidth(s.substring(0, len) + duoi) > maxW) {
                len--;
            }
            return s.substring(0, len) + duoi;
        }
    }
}
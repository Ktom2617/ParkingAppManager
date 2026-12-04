package code;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
//XỬ LÝ ICON CHO MENU
public class MenuIcon implements Icon {
    private final int loai; // 0: Bãi Đỗ, 1: Vé Tháng, 2: Thống Kê, 3: Cài Đặt

    public MenuIcon(int loai) {
        this.loai = loai;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        Color mau = (c != null) ? c.getForeground() : Color.WHITE; // Lấy màu chữ hiện tại của Tab (để tự đổi màu khi hover/chọn)
        paintIcon(g2, x, y, mau);
        g2.dispose();
    }

    // Nạp chồng cho SidebarPanel vẽ trực tiếp với màu chuyển mượt (xám -> vàng)
    public void paintIcon(Graphics2D g2, int x, int y, Color mau) {
        Graphics2D gIcon = (Graphics2D) g2.create();
        try {
            gIcon.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            gIcon.setColor(mau);

            switch (loai) {
                case 0: // Bãi Đỗ (Biểu tượng lưới 4 ô)
                    gIcon.fillRoundRect(x + 1, y + 2, 6, 6, 2, 2);
                    gIcon.fillRoundRect(x + 9, y + 2, 6, 6, 2, 2);
                    gIcon.fillRoundRect(x + 1, y + 10, 6, 6, 2, 2);
                    gIcon.fillRoundRect(x + 9, y + 10, 6, 6, 2, 2);
                    break;
                case 1: // Vé Tháng (Biểu tượng thẻ Card)
                    gIcon.setStroke(new BasicStroke(1.6f));
                    gIcon.drawRoundRect(x + 1, y + 2, 16, 13, 4, 4);
                    gIcon.fillRect(x + 1, y + 6, 16, 3);
                    break;
                case 2: // Thống Kê (Biểu tượng biểu đồ cột)
                    gIcon.fillRoundRect(x + 1, y + 8, 4, 8, 2, 2);
                    gIcon.fillRoundRect(x + 7, y + 4, 4, 12, 2, 2);
                    gIcon.fillRoundRect(x + 13, y, 4, 16, 2, 2);
                    break;
                case 3: // Cài Đặt (Biểu tượng bánh răng đơn giản - vẽ nét rỗng để nhìn xuyên qua nền pill)
                    gIcon.setStroke(new BasicStroke(3f));
                    gIcon.draw(new Ellipse2D.Double(x + 4.0, y + 4.0, 9.0, 9.0));
                    break;
            }
        } finally {
            gIcon.dispose();
        }
    }

    @Override
    public int getIconWidth() { return 18; }
    @Override
    public int getIconHeight() { return 18; }
}
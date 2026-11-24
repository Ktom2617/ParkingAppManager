package code;

import javax.swing.*;
import java.awt.*;
//XỬ LÝ ICON CHO MENU
public class MenuIcon implements Icon {
    private final int loai; // 0: Bãi Đỗ, 1: Vé Tháng, 2: Thống Kê, 3: Cài Đặt

    public MenuIcon(int loai) {
        this.loai = loai;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(c.getForeground()); // Lấy màu chữ hiện tại của Tab (để tự đổi màu khi hover/chọn)

        switch (loai) {
            case 0: // Bãi Đỗ (Biểu tượng lưới 4 ô)
                g2.fillRect(x, y + 2, 6, 6);
                g2.fillRect(x + 8, y + 2, 6, 6);
                g2.fillRect(x, y + 10, 6, 6);
                g2.fillRect(x + 8, y + 10, 6, 6);
                break;
            case 1: // Vé Tháng (Biểu tượng thẻ Card)
                g2.drawRoundRect(x, y + 2, 16, 12, 4, 4);
                g2.fillRect(x, y + 5, 16, 3);
                break;
            case 2: // Thống Kê (Biểu tượng biểu đồ cột)
                g2.fillRect(x, y + 8, 4, 8);
                g2.fillRect(x + 6, y + 4, 4, 12);
                g2.fillRect(x + 12, y, 4, 16);
                break;
            case 3: // Cài Đặt (Biểu tượng bánh răng đơn giản)
                g2.fillOval(x + 2, y + 2, 12, 12);
                g2.setColor(c.getBackground());
                g2.fillOval(x + 5, y + 5, 6, 6);
                break;
        }
        g2.dispose();
    }

    @Override
    public int getIconWidth() { return 18; }
    @Override
    public int getIconHeight() { return 18; }
}
package code;

import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        FlatDarkLaf.setup(); // giao diện
        UIManager.put("defaultFont", AppFonts.body(15f));
        SwingUtilities.invokeLater(() -> {//check sql trc khi triển khai
            String loiDB = DatabaseConnection.kiemTraKetNoi();
            if (loiDB != null) {
                JOptionPane.showMessageDialog(null,
                        "Không kết nối được tới MySQL (parking_manager_db)!\n"
                                + "Hãy bật dịch vụ MySQL và kiểm tra USER/PASSWORD trong DatabaseConnection.java.\n\nChi tiết: " + loiDB,
                        "Lỗi kết nối cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new LoginFrame().setVisible(true);
        });
    }
}
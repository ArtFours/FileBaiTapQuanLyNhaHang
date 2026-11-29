package quanlynhahang;

import java.awt.Component;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class TienIch {

    public static void thongBao(Component cha, String noiDung) {
        JOptionPane.showMessageDialog(cha, noiDung, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean xacNhan(Component cha, String cauHoi) {
        int chon = JOptionPane.showConfirmDialog(cha, cauHoi, "Xác nhận", JOptionPane.YES_NO_OPTION);
        return chon == JOptionPane.YES_OPTION;
    }

    public static void baoLoi(Component cha, SQLException e) {
        String noiDung;
        if (e.getErrorCode() == 2627 || e.getErrorCode() == 2601) {
            noiDung = "Dữ liệu bị trùng (mã, tên hoặc số điện thoại đã tồn tại).";
        } else if (e.getErrorCode() == 547) {
            noiDung = "Dữ liệu không hợp lệ hoặc đang được sử dụng ở bảng khác nên không xóa/sửa được.";
        } else {
            noiDung = "Lỗi CSDL: " + e.getMessage();
        }
        JOptionPane.showMessageDialog(cha, noiDung, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public static String layMa(Object chuoi) {
        if (chuoi == null) return null;
        String s = chuoi.toString();
        int vitri = s.indexOf(" - ");
        return vitri < 0 ? s : s.substring(0, vitri);
    }
}

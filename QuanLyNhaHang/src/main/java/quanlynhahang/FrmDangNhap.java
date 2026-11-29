package quanlynhahang;

import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.*;

public class FrmDangNhap extends JFrame {

    private JTextField txtTenDangNhap = new JTextField();
    private JPasswordField txtMatKhau = new JPasswordField();
    private JButton btnDangNhap = new JButton("Đăng nhập");
    private JButton btnThoat = new JButton("Thoát");

    public FrmDangNhap() {
        setTitle("Đăng nhập - Quản lý nhà hàng");
        setSize(380, 220);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel pnl = new JPanel(new GridLayout(3, 2, 10, 10));
        pnl.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        pnl.add(new JLabel("Tên đăng nhập:"));
        pnl.add(txtTenDangNhap);
        pnl.add(new JLabel("Mật khẩu:"));
        pnl.add(txtMatKhau);
        pnl.add(btnDangNhap);
        pnl.add(btnThoat);
        add(pnl);

        getRootPane().setDefaultButton(btnDangNhap);
        btnDangNhap.addActionListener(e -> dangNhap());
        btnThoat.addActionListener(e -> System.exit(0));
    }

    private void dangNhap() {
        String user = txtTenDangNhap.getText().trim();
        String pass = new String(txtMatKhau.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            TienIch.thongBao(this, "Vui lòng nhập tên đăng nhập và mật khẩu!");
            return;
        }

        String sql = "SELECT RTRIM(t.MaNV), n.HoTen, t.Quyen FROM TAIKHOAN t "
                + "JOIN NHANVIEN n ON t.MaNV = n.MaNV "
                + "WHERE t.TenDangNhap = ? AND t.MatKhau = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Session.maNV = rs.getString(1);
                Session.hoTen = rs.getString(2);
                Session.quyen = rs.getString(3);
                new FrmMain().setVisible(true);
                dispose();
            } else {
                TienIch.thongBao(this, "Sai tên đăng nhập hoặc mật khẩu!");
            }
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }
}

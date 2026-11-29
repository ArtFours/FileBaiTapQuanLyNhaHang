package quanlynhahang;

import java.awt.GridLayout;
import javax.swing.*;

public class FrmMain extends JFrame {

    private JButton btnHoaDon = new JButton("Hóa đơn / Thanh toán");
    private JButton btnBan = new JButton("Quản lý bàn");
    private JButton btnKhachHang = new JButton("Khách hàng");
    private JButton btnMonAn = new JButton("Món ăn");
    private JButton btnNhanVien = new JButton("Nhân viên");
    private JButton btnDangXuat = new JButton("Đăng xuất");

    public FrmMain() {
        setTitle("Quản lý nhà hàng - Xin chào " + Session.hoTen + " (" + Session.quyen + ")");
        setSize(520, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel pnl = new JPanel(new GridLayout(3, 2, 15, 15));
        pnl.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        pnl.add(btnHoaDon);
        pnl.add(btnBan);
        pnl.add(btnKhachHang);
        pnl.add(btnMonAn);
        pnl.add(btnNhanVien);
        pnl.add(btnDangXuat);
        add(pnl);

        boolean laAdmin = "Admin".equals(Session.quyen);
        btnMonAn.setEnabled(laAdmin);
        btnNhanVien.setEnabled(laAdmin);

        btnHoaDon.addActionListener(e -> new FrmHoaDon().setVisible(true));
        btnBan.addActionListener(e -> new FrmBan().setVisible(true));
        btnKhachHang.addActionListener(e -> new FrmKhachHang().setVisible(true));
        btnMonAn.addActionListener(e -> new FrmMonAn().setVisible(true));
        btnNhanVien.addActionListener(e -> new FrmNhanVien().setVisible(true));
        btnDangXuat.addActionListener(e -> {
            new FrmDangNhap().setVisible(true);
            dispose();
        });
    }
}

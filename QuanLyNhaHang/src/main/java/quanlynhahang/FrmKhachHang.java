package quanlynhahang;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FrmKhachHang extends JFrame {

    private JTextField txtTimKiem = new JTextField(20);
    private JButton btnTim = new JButton("Tìm kiếm");

    private JTextField txtMa = new JTextField();
    private JTextField txtTen = new JTextField();
    private JTextField txtSdt = new JTextField();
    private JTextField txtDiaChi = new JTextField();
    private JTextField txtDiem = new JTextField("0");

    private JButton btnThem = new JButton("Thêm");
    private JButton btnSua = new JButton("Sửa");
    private JButton btnXoa = new JButton("Xóa");
    private JButton btnLamMoi = new JButton("Làm mới");

    private DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã KH", "Họ tên", "Số điện thoại", "Địa chỉ", "Điểm tích lũy"}, 0);
    private JTable table = new JTable(model);

    public FrmKhachHang() {
        setTitle("Quản lý khách hàng");
        setSize(800, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        taoGiaoDien();
        taoSuKien();
        taiDuLieu("");
    }

    private void taoGiaoDien() {
        JPanel pnlTim = new JPanel(new FlowLayout());
        pnlTim.add(new JLabel("Tìm theo mã / tên / SĐT:"));
        pnlTim.add(txtTimKiem);
        pnlTim.add(btnTim);

        JPanel pnlForm = new JPanel(new GridLayout(5, 2, 8, 8));
        pnlForm.add(new JLabel("Mã khách hàng:"));
        pnlForm.add(txtMa);
        pnlForm.add(new JLabel("Họ tên:"));
        pnlForm.add(txtTen);
        pnlForm.add(new JLabel("Số điện thoại:"));
        pnlForm.add(txtSdt);
        pnlForm.add(new JLabel("Địa chỉ:"));
        pnlForm.add(txtDiaChi);
        pnlForm.add(new JLabel("Điểm tích lũy:"));
        pnlForm.add(txtDiem);

        JPanel pnlNut = new JPanel(new FlowLayout());
        pnlNut.add(btnThem);
        pnlNut.add(btnSua);
        pnlNut.add(btnXoa);
        pnlNut.add(btnLamMoi);

        JPanel pnlDuoi = new JPanel(new BorderLayout(5, 5));
        pnlDuoi.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        pnlDuoi.add(pnlForm, BorderLayout.CENTER);
        pnlDuoi.add(pnlNut, BorderLayout.SOUTH);

        table.setDefaultEditor(Object.class, null);
        add(pnlTim, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(pnlDuoi, BorderLayout.SOUTH);
    }

    private void taoSuKien() {
        btnTim.addActionListener(e -> taiDuLieu(txtTimKiem.getText().trim()));
        btnThem.addActionListener(e -> themMoi());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnLamMoi.addActionListener(e -> lamMoi());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) hienThiLenForm();
        });
    }

    private void taiDuLieu(String tuKhoa) {
        model.setRowCount(0);
        String sql = "SELECT RTRIM(MaKH), HoTen, SoDienThoai, DiaChi, DiemTichLuy FROM KHACHHANG "
                + "WHERE MaKH LIKE ? OR HoTen LIKE ? OR SoDienThoai LIKE ? ORDER BY MaKH";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String k = "%" + tuKhoa + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            ps.setString(3, k);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getInt(5)});
            }
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void hienThiLenForm() {
        int dong = table.getSelectedRow();
        if (dong < 0) return;
        txtMa.setText(model.getValueAt(dong, 0).toString());
        txtTen.setText(model.getValueAt(dong, 1).toString());
        txtSdt.setText(model.getValueAt(dong, 2).toString());
        Object diaChi = model.getValueAt(dong, 3);
        txtDiaChi.setText(diaChi == null ? "" : diaChi.toString());
        txtDiem.setText(model.getValueAt(dong, 4).toString());
        txtMa.setEnabled(false);
    }

    private void lamMoi() {
        txtMa.setText("");
        txtTen.setText("");
        txtSdt.setText("");
        txtDiaChi.setText("");
        txtDiem.setText("0");
        txtMa.setEnabled(true);
        table.clearSelection();
    }

    private boolean kiemTra() {
        if (txtMa.getText().trim().isEmpty() || txtTen.getText().trim().isEmpty()) {
            TienIch.thongBao(this, "Vui lòng nhập mã và họ tên!");
            return false;
        }
        if (!txtSdt.getText().trim().matches("\\d{9,11}")) {
            TienIch.thongBao(this, "Số điện thoại phải gồm 9-11 chữ số!");
            return false;
        }
        try {
            if (Integer.parseInt(txtDiem.getText().trim()) < 0) {
                TienIch.thongBao(this, "Điểm tích lũy không được âm!");
                return false;
            }
        } catch (NumberFormatException e) {
            TienIch.thongBao(this, "Điểm tích lũy phải là số nguyên!");
            return false;
        }
        return true;
    }

    private void themMoi() {
        if (!txtMa.isEnabled()) {
            lamMoi();
            TienIch.thongBao(this, "Hãy nhập thông tin khách hàng mới rồi bấm Thêm.");
            return;
        }
        if (!kiemTra()) return;
        String sql = "INSERT INTO KHACHHANG(MaKH, HoTen, SoDienThoai, DiaChi, DiemTichLuy) VALUES(?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtMa.getText().trim());
            ps.setString(2, txtTen.getText().trim());
            ps.setString(3, txtSdt.getText().trim());
            ps.setString(4, txtDiaChi.getText().trim());
            ps.setInt(5, Integer.parseInt(txtDiem.getText().trim()));
            ps.executeUpdate();
            TienIch.thongBao(this, "Thêm khách hàng thành công!");
            taiDuLieu("");
            lamMoi();
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void sua() {
        if (table.getSelectedRow() < 0) {
            TienIch.thongBao(this, "Hãy chọn một khách hàng trong bảng để sửa!");
            return;
        }
        if (!kiemTra()) return;
        String sql = "UPDATE KHACHHANG SET HoTen = ?, SoDienThoai = ?, DiaChi = ?, DiemTichLuy = ? WHERE MaKH = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtTen.getText().trim());
            ps.setString(2, txtSdt.getText().trim());
            ps.setString(3, txtDiaChi.getText().trim());
            ps.setInt(4, Integer.parseInt(txtDiem.getText().trim()));
            ps.setString(5, txtMa.getText().trim());
            ps.executeUpdate();
            TienIch.thongBao(this, "Cập nhật thành công!");
            taiDuLieu("");
            lamMoi();
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void xoa() {
        if (table.getSelectedRow() < 0) {
            TienIch.thongBao(this, "Hãy chọn một khách hàng trong bảng để xóa!");
            return;
        }
        if (!TienIch.xacNhan(this, "Bạn có chắc muốn xóa khách hàng này?")) return;
        String sql = "DELETE FROM KHACHHANG WHERE MaKH = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtMa.getText().trim());
            ps.executeUpdate();
            TienIch.thongBao(this, "Đã xóa khách hàng!");
            taiDuLieu("");
            lamMoi();
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }
}

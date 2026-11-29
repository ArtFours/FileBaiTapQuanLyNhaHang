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

public class FrmNhanVien extends JFrame {

    private JTextField txtTimKiem = new JTextField(20);
    private JButton btnTim = new JButton("Tìm kiếm");

    private JTextField txtMa = new JTextField();
    private JTextField txtTen = new JTextField();
    private JComboBox<String> cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ"});
    private JTextField txtNgaySinh = new JTextField();
    private JTextField txtSdt = new JTextField();
    private JTextField txtDiaChi = new JTextField();
    private JComboBox<String> cboChucVu = new JComboBox<>(new String[]{"Quản lý", "Thu ngân", "Phục vụ", "Đầu bếp"});

    private JButton btnThem = new JButton("Thêm");
    private JButton btnSua = new JButton("Sửa");
    private JButton btnXoa = new JButton("Xóa");
    private JButton btnLamMoi = new JButton("Làm mới");

    private DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã NV", "Họ tên", "Giới tính", "Ngày sinh", "Số điện thoại", "Địa chỉ", "Chức vụ"}, 0);
    private JTable table = new JTable(model);

    public FrmNhanVien() {
        setTitle("Quản lý nhân viên");
        setSize(900, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        taoGiaoDien();
        taoSuKien();
        taiDuLieu("");
    }

    private void taoGiaoDien() {
        JPanel pnlTim = new JPanel(new FlowLayout());
        pnlTim.add(new JLabel("Tìm theo mã / tên / SĐT / chức vụ:"));
        pnlTim.add(txtTimKiem);
        pnlTim.add(btnTim);

        JPanel pnlForm = new JPanel(new GridLayout(7, 2, 8, 8));
        pnlForm.add(new JLabel("Mã nhân viên:"));
        pnlForm.add(txtMa);
        pnlForm.add(new JLabel("Họ tên:"));
        pnlForm.add(txtTen);
        pnlForm.add(new JLabel("Giới tính:"));
        pnlForm.add(cboGioiTinh);
        pnlForm.add(new JLabel("Ngày sinh (yyyy-MM-dd):"));
        pnlForm.add(txtNgaySinh);
        pnlForm.add(new JLabel("Số điện thoại:"));
        pnlForm.add(txtSdt);
        pnlForm.add(new JLabel("Địa chỉ:"));
        pnlForm.add(txtDiaChi);
        pnlForm.add(new JLabel("Chức vụ:"));
        pnlForm.add(cboChucVu);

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
        String sql = "SELECT RTRIM(MaNV), HoTen, GioiTinh, NgaySinh, SoDienThoai, DiaChi, ChucVu FROM NHANVIEN "
                + "WHERE MaNV LIKE ? OR HoTen LIKE ? OR SoDienThoai LIKE ? OR ChucVu LIKE ? ORDER BY MaNV";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String k = "%" + tuKhoa + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            ps.setString(3, k);
            ps.setString(4, k);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getDate(4).toString(), rs.getString(5), rs.getString(6), rs.getString(7)});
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
        cboGioiTinh.setSelectedItem(model.getValueAt(dong, 2));
        txtNgaySinh.setText(model.getValueAt(dong, 3).toString());
        txtSdt.setText(model.getValueAt(dong, 4).toString());
        Object diaChi = model.getValueAt(dong, 5);
        txtDiaChi.setText(diaChi == null ? "" : diaChi.toString());
        cboChucVu.setSelectedItem(model.getValueAt(dong, 6));
        txtMa.setEnabled(false);
    }

    private void lamMoi() {
        txtMa.setText("");
        txtTen.setText("");
        cboGioiTinh.setSelectedIndex(0);
        txtNgaySinh.setText("");
        txtSdt.setText("");
        txtDiaChi.setText("");
        cboChucVu.setSelectedIndex(0);
        txtMa.setEnabled(true);
        table.clearSelection();
    }

    private boolean kiemTra() {
        if (txtMa.getText().trim().isEmpty() || txtTen.getText().trim().isEmpty()) {
            TienIch.thongBao(this, "Vui lòng nhập mã và họ tên!");
            return false;
        }
        try {
            java.sql.Date.valueOf(txtNgaySinh.getText().trim());   // sai định dạng sẽ báo lỗi
        } catch (IllegalArgumentException e) {
            TienIch.thongBao(this, "Ngày sinh phải có dạng yyyy-MM-dd (VD: 2000-01-31)!");
            return false;
        }
        if (!txtSdt.getText().trim().matches("\\d{9,11}")) {
            TienIch.thongBao(this, "Số điện thoại phải gồm 9-11 chữ số!");
            return false;
        }
        return true;
    }

    private void themMoi() {
        if (!txtMa.isEnabled()) {
            lamMoi();
            TienIch.thongBao(this, "Hãy nhập thông tin nhân viên mới rồi bấm Thêm.");
            return;
        }
        if (!kiemTra()) return;
        // Cột NgayVaoLam không cần nhập: SQL tự lấy ngày hiện tại (DEFAULT GETDATE())
        String sql = "INSERT INTO NHANVIEN(MaNV, HoTen, GioiTinh, NgaySinh, SoDienThoai, DiaChi, ChucVu) "
                + "VALUES(?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtMa.getText().trim());
            ps.setString(2, txtTen.getText().trim());
            ps.setString(3, cboGioiTinh.getSelectedItem().toString());
            ps.setDate(4, java.sql.Date.valueOf(txtNgaySinh.getText().trim()));
            ps.setString(5, txtSdt.getText().trim());
            ps.setString(6, txtDiaChi.getText().trim());
            ps.setString(7, cboChucVu.getSelectedItem().toString());
            ps.executeUpdate();
            TienIch.thongBao(this, "Thêm nhân viên thành công!");
            taiDuLieu("");
            lamMoi();
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void sua() {
        if (table.getSelectedRow() < 0) {
            TienIch.thongBao(this, "Hãy chọn một nhân viên trong bảng để sửa!");
            return;
        }
        if (!kiemTra()) return;
        String sql = "UPDATE NHANVIEN SET HoTen = ?, GioiTinh = ?, NgaySinh = ?, SoDienThoai = ?, "
                + "DiaChi = ?, ChucVu = ? WHERE MaNV = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtTen.getText().trim());
            ps.setString(2, cboGioiTinh.getSelectedItem().toString());
            ps.setDate(3, java.sql.Date.valueOf(txtNgaySinh.getText().trim()));
            ps.setString(4, txtSdt.getText().trim());
            ps.setString(5, txtDiaChi.getText().trim());
            ps.setString(6, cboChucVu.getSelectedItem().toString());
            ps.setString(7, txtMa.getText().trim());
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
            TienIch.thongBao(this, "Hãy chọn một nhân viên trong bảng để xóa!");
            return;
        }
        if (!TienIch.xacNhan(this, "Bạn có chắc muốn xóa nhân viên này?")) return;
        String sql = "DELETE FROM NHANVIEN WHERE MaNV = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtMa.getText().trim());
            ps.executeUpdate();
            TienIch.thongBao(this, "Đã xóa nhân viên!");
            taiDuLieu("");
            lamMoi();
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }
}

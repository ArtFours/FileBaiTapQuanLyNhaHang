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

public class FrmBan extends JFrame {

    private JTextField txtTimKiem = new JTextField(20);
    private JButton btnTim = new JButton("Tìm kiếm");

    private JTextField txtMa = new JTextField();
    private JTextField txtTen = new JTextField();
    private JTextField txtKhuVuc = new JTextField();
    private JTextField txtSoGhe = new JTextField();
    private JComboBox<String> cboTrangThai = new JComboBox<>(new String[]{"Trống", "Có khách", "Đã đặt"});

    private JButton btnThem = new JButton("Thêm");
    private JButton btnSua = new JButton("Sửa");
    private JButton btnXoa = new JButton("Xóa");
    private JButton btnLamMoi = new JButton("Làm mới");

    private DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã bàn", "Tên bàn", "Khu vực", "Số ghế", "Trạng thái"}, 0);
    private JTable table = new JTable(model);

    public FrmBan() {
        setTitle("Quản lý bàn");
        setSize(800, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        taoGiaoDien();
        taoSuKien();
        taiDuLieu("");
    }

    private void taoGiaoDien() {
        JPanel pnlTim = new JPanel(new FlowLayout());
        pnlTim.add(new JLabel("Tìm theo mã / tên / khu vực:"));
        pnlTim.add(txtTimKiem);
        pnlTim.add(btnTim);

        JPanel pnlForm = new JPanel(new GridLayout(5, 2, 8, 8));
        pnlForm.add(new JLabel("Mã bàn:"));
        pnlForm.add(txtMa);
        pnlForm.add(new JLabel("Tên bàn:"));
        pnlForm.add(txtTen);
        pnlForm.add(new JLabel("Khu vực:"));
        pnlForm.add(txtKhuVuc);
        pnlForm.add(new JLabel("Số ghế:"));
        pnlForm.add(txtSoGhe);
        pnlForm.add(new JLabel("Trạng thái:"));
        pnlForm.add(cboTrangThai);

        JPanel pnlNut = new JPanel(new FlowLayout());
        pnlNut.add(btnThem);
        pnlNut.add(btnSua);
        pnlNut.add(btnXoa);
        pnlNut.add(btnLamMoi);

        JPanel pnlDuoi = new JPanel(new BorderLayout(5, 5));
        pnlDuoi.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        pnlDuoi.add(pnlForm, BorderLayout.CENTER);
        pnlDuoi.add(pnlNut, BorderLayout.SOUTH);

        table.setDefaultEditor(Object.class, null);   // không cho sửa trực tiếp trên bảng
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
        // Bấm vào một dòng trong bảng -> đưa dữ liệu lên form
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) hienThiLenForm();
        });
    }

    private void taiDuLieu(String tuKhoa) {
        model.setRowCount(0);   // xóa hết dòng cũ
        String sql = "SELECT RTRIM(MaBan), TenBan, KhuVuc, SoGhe, TrangThai FROM BAN "
                + "WHERE MaBan LIKE ? OR TenBan LIKE ? OR KhuVuc LIKE ? ORDER BY MaBan";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String k = "%" + tuKhoa + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            ps.setString(3, k);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getInt(4), rs.getString(5)});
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
        txtKhuVuc.setText(model.getValueAt(dong, 2).toString());
        txtSoGhe.setText(model.getValueAt(dong, 3).toString());
        cboTrangThai.setSelectedItem(model.getValueAt(dong, 4));
        txtMa.setEnabled(false);
    }

    private void lamMoi() {
        txtMa.setText("");
        txtTen.setText("");
        txtKhuVuc.setText("");
        txtSoGhe.setText("");
        cboTrangThai.setSelectedIndex(0);
        txtMa.setEnabled(true);
        table.clearSelection();
    }

    private boolean kiemTra() {
        if (txtMa.getText().trim().isEmpty() || txtTen.getText().trim().isEmpty()
                || txtKhuVuc.getText().trim().isEmpty()) {
            TienIch.thongBao(this, "Vui lòng nhập đủ mã, tên và khu vực!");
            return false;
        }
        try {
            int soGhe = Integer.parseInt(txtSoGhe.getText().trim());
            if (soGhe <= 0) {
                TienIch.thongBao(this, "Số ghế phải lớn hơn 0!");
                return false;
            }
        } catch (NumberFormatException e) {
            TienIch.thongBao(this, "Số ghế phải là số nguyên!");
            return false;
        }
        return true;
    }

    private void themMoi() {
        if (!txtMa.isEnabled()) { 
            lamMoi();
            TienIch.thongBao(this, "Hãy nhập thông tin bàn mới rồi bấm Thêm.");
            return;
        }
        if (!kiemTra()) return;
        String sql = "INSERT INTO BAN(MaBan, TenBan, KhuVuc, SoGhe, TrangThai) VALUES(?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtMa.getText().trim());
            ps.setString(2, txtTen.getText().trim());
            ps.setString(3, txtKhuVuc.getText().trim());
            ps.setInt(4, Integer.parseInt(txtSoGhe.getText().trim()));
            ps.setString(5, cboTrangThai.getSelectedItem().toString());
            ps.executeUpdate();
            TienIch.thongBao(this, "Thêm bàn thành công!");
            taiDuLieu("");
            lamMoi();
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void sua() {
        if (table.getSelectedRow() < 0) {
            TienIch.thongBao(this, "Hãy chọn một bàn trong bảng để sửa!");
            return;
        }
        if (!kiemTra()) return;
        String sql = "UPDATE BAN SET TenBan = ?, KhuVuc = ?, SoGhe = ?, TrangThai = ? WHERE MaBan = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtTen.getText().trim());
            ps.setString(2, txtKhuVuc.getText().trim());
            ps.setInt(3, Integer.parseInt(txtSoGhe.getText().trim()));
            ps.setString(4, cboTrangThai.getSelectedItem().toString());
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
            TienIch.thongBao(this, "Hãy chọn một bàn trong bảng để xóa!");
            return;
        }
        if (!TienIch.xacNhan(this, "Bạn có chắc muốn xóa bàn này?")) return;
        String sql = "DELETE FROM BAN WHERE MaBan = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtMa.getText().trim());
            ps.executeUpdate();
            TienIch.thongBao(this, "Đã xóa bàn!");
            taiDuLieu("");
            lamMoi();
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }
}

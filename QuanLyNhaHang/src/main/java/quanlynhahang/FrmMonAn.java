package quanlynhahang;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FrmMonAn extends JFrame {

    private JTextField txtTimKiem = new JTextField(20);
    private JButton btnTim = new JButton("Tìm kiếm");

    private JTextField txtMa = new JTextField();
    private JTextField txtTen = new JTextField();
    private JComboBox<String> cboLoai = new JComboBox<>();
    private JTextField txtDonGia = new JTextField();
    private JTextField txtDonVi = new JTextField("Phần");
    private JComboBox<String> cboTrangThai = new JComboBox<>(new String[]{"Còn bán", "Ngừng bán"});

    private JButton btnThem = new JButton("Thêm");
    private JButton btnSua = new JButton("Sửa");
    private JButton btnXoa = new JButton("Xóa");
    private JButton btnLamMoi = new JButton("Làm mới");

    private DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã món", "Tên món", "Loại món", "Đơn giá", "Đơn vị tính", "Trạng thái"}, 0);
    private JTable table = new JTable(model);

    public FrmMonAn() {
        setTitle("Quản lý món ăn");
        setSize(850, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        taoGiaoDien();
        taoSuKien();
        napLoaiMon();
        taiDuLieu("");
    }

    private void taoGiaoDien() {
        JPanel pnlTim = new JPanel(new FlowLayout());
        pnlTim.add(new JLabel("Tìm theo mã / tên món / loại:"));
        pnlTim.add(txtTimKiem);
        pnlTim.add(btnTim);

        JPanel pnlForm = new JPanel(new GridLayout(6, 2, 8, 8));
        pnlForm.add(new JLabel("Mã món:"));
        pnlForm.add(txtMa);
        pnlForm.add(new JLabel("Tên món:"));
        pnlForm.add(txtTen);
        pnlForm.add(new JLabel("Loại món:"));
        pnlForm.add(cboLoai);
        pnlForm.add(new JLabel("Đơn giá (đồng):"));
        pnlForm.add(txtDonGia);
        pnlForm.add(new JLabel("Đơn vị tính:"));
        pnlForm.add(txtDonVi);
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

    private void napLoaiMon() {
        cboLoai.removeAllItems();
        String sql = "SELECT RTRIM(MaLoai) + N' - ' + TenLoai FROM LOAIMON ORDER BY MaLoai";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                cboLoai.addItem(rs.getString(1));
            }
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void taiDuLieu(String tuKhoa) {
        model.setRowCount(0);
        String sql = "SELECT RTRIM(m.MaMon), m.TenMon, RTRIM(l.MaLoai) + N' - ' + l.TenLoai, "
                + "m.DonGia, m.DonViTinh, m.TrangThai "
                + "FROM MON m JOIN LOAIMON l ON m.MaLoai = l.MaLoai "
                + "WHERE m.MaMon LIKE ? OR m.TenMon LIKE ? OR l.TenLoai LIKE ? ORDER BY m.MaMon";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String k = "%" + tuKhoa + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            ps.setString(3, k);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getLong(4), rs.getString(5), rs.getString(6)});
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
        cboLoai.setSelectedItem(model.getValueAt(dong, 2));
        txtDonGia.setText(model.getValueAt(dong, 3).toString());
        txtDonVi.setText(model.getValueAt(dong, 4).toString());
        cboTrangThai.setSelectedItem(model.getValueAt(dong, 5));
        txtMa.setEnabled(false);
    }

    private void lamMoi() {
        txtMa.setText("");
        txtTen.setText("");
        txtDonGia.setText("");
        txtDonVi.setText("Phần");
        cboTrangThai.setSelectedIndex(0);
        if (cboLoai.getItemCount() > 0) cboLoai.setSelectedIndex(0);
        txtMa.setEnabled(true);
        table.clearSelection();
    }

    private boolean kiemTra() {
        if (txtMa.getText().trim().isEmpty() || txtTen.getText().trim().isEmpty()
                || txtDonVi.getText().trim().isEmpty()) {
            TienIch.thongBao(this, "Vui lòng nhập đủ mã, tên và đơn vị tính!");
            return false;
        }
        if (cboLoai.getSelectedItem() == null) {
            TienIch.thongBao(this, "Chưa có loại món nào trong CSDL!");
            return false;
        }
        try {
            if (Long.parseLong(txtDonGia.getText().trim()) <= 0) {
                TienIch.thongBao(this, "Đơn giá phải lớn hơn 0!");
                return false;
            }
        } catch (NumberFormatException e) {
            TienIch.thongBao(this, "Đơn giá phải là số nguyên (VD: 85000)!");
            return false;
        }
        return true;
    }

    private void themMoi() {
        if (!txtMa.isEnabled()) {
            lamMoi();
            TienIch.thongBao(this, "Hãy nhập thông tin món mới rồi bấm Thêm.");
            return;
        }
        if (!kiemTra()) return;
        String sql = "INSERT INTO MON(MaMon, TenMon, MaLoai, DonGia, DonViTinh, TrangThai) VALUES(?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtMa.getText().trim());
            ps.setString(2, txtTen.getText().trim());
            ps.setString(3, TienIch.layMa(cboLoai.getSelectedItem()));   // "LM1 - Khai vị" -> "LM1"
            ps.setLong(4, Long.parseLong(txtDonGia.getText().trim()));
            ps.setString(5, txtDonVi.getText().trim());
            ps.setString(6, cboTrangThai.getSelectedItem().toString());
            ps.executeUpdate();
            TienIch.thongBao(this, "Thêm món thành công!");
            taiDuLieu("");
            lamMoi();
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void sua() {
        if (table.getSelectedRow() < 0) {
            TienIch.thongBao(this, "Hãy chọn một món trong bảng để sửa!");
            return;
        }
        if (!kiemTra()) return;
        String sql = "UPDATE MON SET TenMon = ?, MaLoai = ?, DonGia = ?, DonViTinh = ?, TrangThai = ? WHERE MaMon = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtTen.getText().trim());
            ps.setString(2, TienIch.layMa(cboLoai.getSelectedItem()));
            ps.setLong(3, Long.parseLong(txtDonGia.getText().trim()));
            ps.setString(4, txtDonVi.getText().trim());
            ps.setString(5, cboTrangThai.getSelectedItem().toString());
            ps.setString(6, txtMa.getText().trim());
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
            TienIch.thongBao(this, "Hãy chọn một món trong bảng để xóa!");
            return;
        }
        if (!TienIch.xacNhan(this, "Bạn có chắc muốn xóa món này?")) return;
        String sql = "DELETE FROM MON WHERE MaMon = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtMa.getText().trim());
            ps.executeUpdate();
            TienIch.thongBao(this, "Đã xóa món!");
            taiDuLieu("");
            lamMoi();
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }
}

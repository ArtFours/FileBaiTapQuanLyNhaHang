package quanlynhahang;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FrmHoaDon extends JFrame {

    private JTextField txtTimKiem = new JTextField(20);
    private JButton btnTim = new JButton("Tìm kiếm");
    private JComboBox<String> cboBan = new JComboBox<>();
    private JComboBox<String> cboKhach = new JComboBox<>();
    private JTextField txtGiamGia = new JTextField("0", 5);
    private JButton btnTaoHD = new JButton("Tạo hóa đơn");
    private JButton btnCapNhat = new JButton("Cập nhật");
    private JButton btnXoaHD = new JButton("Xóa hóa đơn");
    private JButton btnLamMoi = new JButton("Làm mới");
    private DefaultTableModel modelHD = new DefaultTableModel(new String[]{
            "Mã HD", "Bàn", "Nhân viên", "Khách hàng", "Ngày lập", "Giảm giá (%)", "Tổng tiền", "Trạng thái"}, 0);
    private JTable tblHD = new JTable(modelHD);

    private JComboBox<String> cboMon = new JComboBox<>();
    private JSpinner spnSoLuong = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private JButton btnThemMon = new JButton("Thêm món");
    private JButton btnXoaMon = new JButton("Xóa món");
    private JButton btnThanhToan = new JButton("THANH TOÁN");
    private DefaultTableModel modelCT = new DefaultTableModel(
            new String[]{"Mã món", "Tên món", "Số lượng", "Đơn giá", "Thành tiền"}, 0);
    private JTable tblCT = new JTable(modelCT);

    private String maHDDangChon = null;
    private boolean daThanhToan = false;

    public FrmHoaDon() {
        setTitle("Hóa đơn - gọi món - thanh toán");
        setSize(1100, 780);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        taoGiaoDien();
        taoSuKien();
        napComboBox();
        taiHoaDon("");
    }

    private void taoGiaoDien() {
        JPanel pnlTim = new JPanel(new FlowLayout());
        pnlTim.add(new JLabel("Tìm theo mã HD / bàn / khách / nhân viên:"));
        pnlTim.add(txtTimKiem);
        pnlTim.add(btnTim);

        JPanel pnlNhap = new JPanel(new FlowLayout());
        pnlNhap.add(new JLabel("Bàn:"));
        pnlNhap.add(cboBan);
        pnlNhap.add(new JLabel("Khách hàng:"));
        pnlNhap.add(cboKhach);
        pnlNhap.add(new JLabel("Giảm giá (%):"));
        pnlNhap.add(txtGiamGia);
        pnlNhap.add(btnTaoHD);
        pnlNhap.add(btnCapNhat);
        pnlNhap.add(btnXoaHD);
        pnlNhap.add(btnLamMoi);

        JPanel pnlTren = new JPanel(new BorderLayout());
        pnlTren.setBorder(BorderFactory.createTitledBorder("Danh sách hóa đơn"));
        pnlTren.add(pnlTim, BorderLayout.NORTH);
        pnlTren.add(new JScrollPane(tblHD), BorderLayout.CENTER);
        pnlTren.add(pnlNhap, BorderLayout.SOUTH);

        JPanel pnlMon = new JPanel(new FlowLayout());
        pnlMon.add(new JLabel("Món:"));
        pnlMon.add(cboMon);
        pnlMon.add(new JLabel("Số lượng:"));
        pnlMon.add(spnSoLuong);
        pnlMon.add(btnThemMon);
        pnlMon.add(btnXoaMon);
        pnlMon.add(btnThanhToan);

        JPanel pnlDuoi = new JPanel(new BorderLayout());
        pnlDuoi.setBorder(BorderFactory.createTitledBorder("Các món trong hóa đơn đang chọn"));
        pnlDuoi.add(new JScrollPane(tblCT), BorderLayout.CENTER);
        pnlDuoi.add(pnlMon, BorderLayout.SOUTH);

        tblHD.setDefaultEditor(Object.class, null);
        tblCT.setDefaultEditor(Object.class, null);

        setLayout(new GridLayout(2, 1));
        add(pnlTren);
        add(pnlDuoi);
    }

    private void taoSuKien() {
        btnTim.addActionListener(e -> taiHoaDon(txtTimKiem.getText().trim()));
        btnTaoHD.addActionListener(e -> taoHoaDon());
        btnCapNhat.addActionListener(e -> capNhatHoaDon());
        btnXoaHD.addActionListener(e -> xoaHoaDon());
        btnLamMoi.addActionListener(e -> lamMoi());
        btnThemMon.addActionListener(e -> themMon());
        btnXoaMon.addActionListener(e -> xoaMon());
        btnThanhToan.addActionListener(e -> thanhToan());
        tblHD.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) hienThiHoaDon();
        });
    }

    private void napComboBox() {
        cboBan.removeAllItems();
        napCombo(cboBan, "SELECT RTRIM(MaBan) + N' - ' + TenBan FROM BAN ORDER BY TenBan");

        cboKhach.removeAllItems();
        cboKhach.addItem("Khách vãng lai"); 
        napCombo(cboKhach, "SELECT RTRIM(MaKH) + N' - ' + HoTen FROM KHACHHANG ORDER BY HoTen");

        cboMon.removeAllItems();
        napCombo(cboMon, "SELECT RTRIM(MaMon) + N' - ' + TenMon FROM MON WHERE TrangThai = N'Còn bán' ORDER BY TenMon");
    }

    private void napCombo(JComboBox<String> cbo, String sql) {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                cbo.addItem(rs.getString(1));
            }
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void taiHoaDon(String tuKhoa) {
        modelHD.setRowCount(0);
        String sql = "SELECT RTRIM(h.MaHD), RTRIM(b.MaBan) + N' - ' + b.TenBan, n.HoTen, "
                + "ISNULL(RTRIM(k.MaKH) + N' - ' + k.HoTen, N'Khách vãng lai'), "
                + "h.NgayLap, h.GiamGia, h.TongTien, h.TrangThai "
                + "FROM HOADON h "
                + "JOIN BAN b ON h.MaBan = b.MaBan "
                + "JOIN NHANVIEN n ON h.MaNV = n.MaNV "
                + "LEFT JOIN KHACHHANG k ON h.MaKH = k.MaKH "   // LEFT JOIN vì khách vãng lai không có mã KH
                + "WHERE h.MaHD LIKE ? OR b.TenBan LIKE ? OR k.HoTen LIKE ? OR n.HoTen LIKE ? "
                + "ORDER BY h.NgayLap DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String k = "%" + tuKhoa + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            ps.setString(3, k);
            ps.setString(4, k);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String ngay = rs.getTimestamp(5).toString().substring(0, 16);   // yyyy-MM-dd HH:mm
                String giam = rs.getBigDecimal(6).stripTrailingZeros().toPlainString();
                modelHD.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), ngay, giam, rs.getLong(7), rs.getString(8)});
            }
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void taiChiTiet() {
        modelCT.setRowCount(0);
        if (maHDDangChon == null) return;
        String sql = "SELECT RTRIM(d.MaMon), m.TenMon, d.SoLuong, d.DonGia, d.SoLuong * d.DonGia "
                + "FROM CHITIETHOADON d JOIN MON m ON d.MaMon = m.MaMon WHERE d.MaHD = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maHDDangChon);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelCT.addRow(new Object[]{rs.getString(1), rs.getString(2), rs.getInt(3),
                        rs.getLong(4), rs.getLong(5)});
            }
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void taiLaiVaChon(String maHD) {
        taiHoaDon(txtTimKiem.getText().trim());
        for (int i = 0; i < modelHD.getRowCount(); i++) {
            if (modelHD.getValueAt(i, 0).equals(maHD)) {
                tblHD.setRowSelectionInterval(i, i);
                return;
            }
        }
    }

    private void hienThiHoaDon() {
        int dong = tblHD.getSelectedRow();
        if (dong < 0) return;
        maHDDangChon = modelHD.getValueAt(dong, 0).toString();
        daThanhToan = "Đã thanh toán".equals(modelHD.getValueAt(dong, 7));
        cboBan.setSelectedItem(modelHD.getValueAt(dong, 1));
        cboKhach.setSelectedItem(modelHD.getValueAt(dong, 3));
        txtGiamGia.setText(modelHD.getValueAt(dong, 5).toString());
        cboBan.setEnabled(false);  
        taiChiTiet();
    }

    private void lamMoi() {
        maHDDangChon = null;
        daThanhToan = false;
        modelCT.setRowCount(0);
        txtGiamGia.setText("0");
        cboBan.setEnabled(true);
        tblHD.clearSelection();
        napComboBox();
    }

    private BigDecimal docGiamGia() {
        try {
            BigDecimal g = new BigDecimal(txtGiamGia.getText().trim());
            if (g.signum() < 0 || g.compareTo(new BigDecimal(100)) > 0) {
                TienIch.thongBao(this, "Giảm giá phải từ 0 đến 100 (%)!");
                return null;
            }
            return g;
        } catch (NumberFormatException e) {
            TienIch.thongBao(this, "Giảm giá phải là số!");
            return null;
        }
    }

    private boolean daChonHoaDonMo() {
        if (maHDDangChon == null) {
            TienIch.thongBao(this, "Hãy chọn một hóa đơn trong bảng trước!");
            return false;
        }
        if (daThanhToan) {
            TienIch.thongBao(this, "Hóa đơn này đã thanh toán, không thể chỉnh sửa!");
            return false;
        }
        return true;
    }

    private void taoHoaDon() {
        if (maHDDangChon != null) {
            lamMoi();
            TienIch.thongBao(this, "Hãy chọn bàn, khách hàng rồi bấm Tạo hóa đơn.");
            return;
        }
        if (cboBan.getSelectedItem() == null) {
            TienIch.thongBao(this, "Chưa có bàn nào. Hãy thêm bàn trước!");
            return;
        }
        BigDecimal giamGia = docGiamGia();
        if (giamGia == null) return;

        String maBan = TienIch.layMa(cboBan.getSelectedItem());
        String maKH = null;
        if (cboKhach.getSelectedIndex() > 0) {
            maKH = TienIch.layMa(cboKhach.getSelectedItem());
        }

        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement("SELECT TrangThai FROM BAN WHERE MaBan = ?")) {
                ps.setString(1, maBan);
                ResultSet rs = ps.executeQuery();
                if (rs.next() && "Có khách".equals(rs.getString(1))) {
                    TienIch.thongBao(this, "Bàn này đang có khách! Hãy chọn bàn khác hoặc thanh toán hóa đơn cũ.");
                    return;
                }
            }
            String maMoi;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT ISNULL(MAX(TRY_CAST(SUBSTRING(MaHD, 3, 10) AS INT)), 0) + 1 FROM HOADON")) {
                ResultSet rs = ps.executeQuery();
                rs.next();
                maMoi = "HD" + rs.getInt(1);
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO HOADON(MaHD, MaBan, MaNV, MaKH, GiamGia) VALUES(?, ?, ?, ?, ?)")) {
                ps.setString(1, maMoi);
                ps.setString(2, maBan);
                ps.setString(3, Session.maNV);
                ps.setString(4, maKH);
                ps.setBigDecimal(5, giamGia);
                ps.executeUpdate();
            }
            chaySql(con, "UPDATE BAN SET TrangThai = N'Có khách' WHERE MaBan = ?", maBan);

            TienIch.thongBao(this, "Đã tạo hóa đơn " + maMoi + ". Hãy chọn món bên dưới!");
            napComboBox();
            taiLaiVaChon(maMoi);
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void capNhatHoaDon() {
        if (!daChonHoaDonMo()) return;
        BigDecimal giamGia = docGiamGia();
        if (giamGia == null) return;
        String maKH = null;
        if (cboKhach.getSelectedIndex() > 0) {
            maKH = TienIch.layMa(cboKhach.getSelectedItem());
        }
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE HOADON SET MaKH = ?, GiamGia = ? WHERE MaHD = ?")) {
            ps.setString(1, maKH);
            ps.setBigDecimal(2, giamGia);
            ps.setString(3, maHDDangChon);
            ps.executeUpdate();
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
            return;
        }
        capNhatTongTien(maHDDangChon);
        TienIch.thongBao(this, "Cập nhật hóa đơn thành công!");
        taiLaiVaChon(maHDDangChon);
    }

    private void xoaHoaDon() {
        if (maHDDangChon == null) {
            TienIch.thongBao(this, "Hãy chọn một hóa đơn trong bảng để xóa!");
            return;
        }
        if (!TienIch.xacNhan(this, "Bạn có chắc muốn xóa hóa đơn " + maHDDangChon + "?")) return;
        try (Connection con = DBConnection.getConnection()) {
            if (!daThanhToan) {  
                chaySql(con, "UPDATE BAN SET TrangThai = N'Trống' WHERE MaBan = "
                        + "(SELECT MaBan FROM HOADON WHERE MaHD = ?)", maHDDangChon);
            }
            chaySql(con, "DELETE FROM HOADON WHERE MaHD = ?", maHDDangChon);
            TienIch.thongBao(this, "Đã xóa hóa đơn!");
            lamMoi();
            taiHoaDon("");
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void themMon() {
        if (!daChonHoaDonMo()) return;
        if (cboMon.getSelectedItem() == null) {
            TienIch.thongBao(this, "Chưa có món nào đang bán!");
            return;
        }
        String maMon = TienIch.layMa(cboMon.getSelectedItem());
        int soLuong = (Integer) spnSoLuong.getValue();
        String maHD = maHDDangChon;

        try (Connection con = DBConnection.getConnection()) {
            int soDongSua;
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE CHITIETHOADON SET SoLuong = SoLuong + ? WHERE MaHD = ? AND MaMon = ?")) {
                ps.setInt(1, soLuong);
                ps.setString(2, maHD);
                ps.setString(3, maMon);
                soDongSua = ps.executeUpdate();
            }
            if (soDongSua == 0) {
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO CHITIETHOADON(MaHD, MaMon, SoLuong, DonGia) "
                        + "SELECT ?, MaMon, ?, DonGia FROM MON WHERE MaMon = ?")) {
                    ps.setString(1, maHD);
                    ps.setInt(2, soLuong);
                    ps.setString(3, maMon);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
            return;
        }
        capNhatTongTien(maHD);
        taiLaiVaChon(maHD);
    }

    private void xoaMon() {
        if (!daChonHoaDonMo()) return;
        int dong = tblCT.getSelectedRow();
        if (dong < 0) {
            TienIch.thongBao(this, "Hãy chọn một món trong bảng bên dưới để xóa!");
            return;
        }
        String maMon = modelCT.getValueAt(dong, 0).toString();
        String maHD = maHDDangChon;
        try (Connection con = DBConnection.getConnection()) {
            chaySql(con, "DELETE FROM CHITIETHOADON WHERE MaHD = ? AND MaMon = ?", maHD, maMon);
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
            return;
        }
        capNhatTongTien(maHD);
        taiLaiVaChon(maHD);
    }

    private void thanhToan() {
        if (!daChonHoaDonMo()) return;
        if (modelCT.getRowCount() == 0) {
            TienIch.thongBao(this, "Hóa đơn chưa có món nào để thanh toán!");
            return;
        }
        if (!TienIch.xacNhan(this, "Thanh toán hóa đơn " + maHDDangChon + "?")) return;
        String maHD = maHDDangChon;
        try (Connection con = DBConnection.getConnection()) {
            chaySql(con, "UPDATE HOADON SET TrangThai = N'Đã thanh toán' WHERE MaHD = ?", maHD);
            chaySql(con, "UPDATE BAN SET TrangThai = N'Trống' WHERE MaBan = "
                    + "(SELECT MaBan FROM HOADON WHERE MaHD = ?)", maHD);
            chaySql(con, "UPDATE KHACHHANG SET DiemTichLuy = DiemTichLuy + "
                    + "CAST((SELECT TongTien FROM HOADON WHERE MaHD = ?) / 10000 AS INT) "
                    + "WHERE MaKH = (SELECT MaKH FROM HOADON WHERE MaHD = ?)", maHD, maHD);
            TienIch.thongBao(this, "Thanh toán thành công!");
            napComboBox();
            taiLaiVaChon(maHD);
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void capNhatTongTien(String maHD) {
        String sql = "UPDATE HOADON SET TongTien = ROUND(ISNULL((SELECT SUM(SoLuong * DonGia) "
                + "FROM CHITIETHOADON WHERE MaHD = ?), 0) * (1 - GiamGia / 100), 0) WHERE MaHD = ?";
        try (Connection con = DBConnection.getConnection()) {
            chaySql(con, sql, maHD, maHD);
        } catch (SQLException e) {
            TienIch.baoLoi(this, e);
        }
    }

    private void chaySql(Connection con, String sql, String... thamSo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < thamSo.length; i++) {
                ps.setString(i + 1, thamSo[i]);
            }
            ps.executeUpdate();
        }
    }
}

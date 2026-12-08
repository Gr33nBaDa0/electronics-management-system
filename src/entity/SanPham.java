package entity;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class SanPham {
    private String maSanPham;
    private String tenSanPham;
    private String loaiHang;
    private String thuongHieu;
    private double donGiaBan;
    private double giaNhap;
    private String thongSoKiThuat;
    private String xuatXu;
    private String trangThai;
    private int thoiHanBaoHanh;
    private int soLuongTon;
    private String hinhAnh;
    private String maVach;
    private boolean quanLySerial;
    private LocalDate ngayNhapGanNhat;

    public SanPham() {}

    public SanPham(String maSanPham) {
        this.maSanPham = maSanPham;
    }

    public SanPham(String maSanPham, String tenSanPham, String loaiHang, String thuongHieu, double donGiaBan,
			double giaNhap, String thongSoKiThuat, String xuatXu, String trangThai, int thoiHanBaoHanh, int soLuongTon,
			String hinhAnh) {
		this.maSanPham = maSanPham;
		this.tenSanPham = tenSanPham;
		this.loaiHang = loaiHang;
		this.thuongHieu = thuongHieu;
		this.donGiaBan = donGiaBan;
		this.giaNhap = giaNhap;
		this.thongSoKiThuat = thongSoKiThuat;
		this.xuatXu = xuatXu;
		this.trangThai = trangThai;
		this.thoiHanBaoHanh = thoiHanBaoHanh;
		this.soLuongTon = soLuongTon;
		this.hinhAnh = hinhAnh;
	}

    public SanPham(String maSanPham, String tenSanPham, String loaiHang, String thuongHieu, double donGiaBan,
            double giaNhap, String thongSoKiThuat, String xuatXu, String trangThai, int thoiHanBaoHanh, int soLuongTon,
            String hinhAnh, String maVach, boolean quanLySerial, LocalDate ngayNhapGanNhat) {
        this(maSanPham, tenSanPham, loaiHang, thuongHieu, donGiaBan, giaNhap, thongSoKiThuat, xuatXu, trangThai,
                thoiHanBaoHanh, soLuongTon, hinhAnh);
        this.maVach = maVach;
        this.quanLySerial = quanLySerial;
        this.ngayNhapGanNhat = ngayNhapGanNhat;
    }

	public String getMaSanPham() {
        return maSanPham;
    }

    public String getHinhAnh() {
        return hinhAnh;
    }

    public void setHinhAnh(String hinhAnh) {
        this.hinhAnh = hinhAnh;
    }

    public void setMaSanPham(String maSanPham) {
        this.maSanPham = maSanPham;
    }

    public String getTenSanPham() {
        return tenSanPham;
    }

    public void setTenSanPham(String tenSanPham) {
        this.tenSanPham = tenSanPham;
    }

    public String getLoaiHang() {
        return loaiHang;
    }

    public void setLoaiHang(String loaiHang) {
        this.loaiHang = loaiHang;
    }

    public String getThuongHieu() {
        return thuongHieu;
    }

    public void setThuongHieu(String thuongHieu) {
        this.thuongHieu = thuongHieu;
    }

    public double getDonGiaBan() {
        return donGiaBan;
    }

    public void setDonGiaBan(double donGiaBan) {
        this.donGiaBan = donGiaBan;
    }

    public double getGiaNhap() {
        return giaNhap;
    }

    public void setGiaNhap(double giaNhap) {
        this.giaNhap = giaNhap;
    }

    public String getThongSoKiThuat() {
        return thongSoKiThuat;
    }

    public void setThongSoKiThuat(String thongSoKiThuat) {
        this.thongSoKiThuat = thongSoKiThuat;
    }

    public String getXuatXu() {
        return xuatXu;
    }

    public void setXuatXu(String xuatXu) {
        this.xuatXu = xuatXu;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public int getThoiHanBaoHanh() {
        return thoiHanBaoHanh;
    }

    public void setThoiHanBaoHanh(int thoiHanBaoHanh) {
        this.thoiHanBaoHanh = thoiHanBaoHanh;
    }

    public int getSoLuongTon() {
        return soLuongTon;
    }

    public void setSoLuongTon(int soLuongTon) {
        this.soLuongTon = soLuongTon;
    }

    public String getMaVach() {
        return maVach;
    }

    public void setMaVach(String maVach) {
        this.maVach = maVach;
    }

    public boolean isQuanLySerial() {
        return quanLySerial;
    }

    public void setQuanLySerial(boolean quanLySerial) {
        this.quanLySerial = quanLySerial;
    }

    public LocalDate getNgayNhapGanNhat() {
        return ngayNhapGanNhat;
    }

    public void setNgayNhapGanNhat(LocalDate ngayNhapGanNhat) {
        this.ngayNhapGanNhat = ngayNhapGanNhat;
    }

    public int getSoNgayTon(LocalDate homNay) {
        if (ngayNhapGanNhat == null || homNay == null) {
            return 0;
        }
        return Math.max(0, (int) ChronoUnit.DAYS.between(ngayNhapGanNhat, homNay));
    }

    public boolean isTonThap() { return soLuongTon <= 5; }
    public String getCanhBaoTonKho() {
        return soLuongTon == 0 ? "Hết hàng" : isTonThap() ? "Tồn thấp" : "Còn hàng";
    }
    /** DAO cung cấp các dòng đã lọc theo khoảng ngày báo cáo. */
    public int getSoLuongDaBan(java.util.List<ChiTietHoaDon> ds) {
        int tong = 0;
        for (ChiTietHoaDon d : ds)
            if (maSanPham.equals(d.getSanPham().getMaSanPham())
                    && "Đã thanh toán".equals(d.getHoaDon().getTrangThaiThanhToan())) tong += d.getSoLuong();
        return tong;
    }
    public int getSoLuongDaTra(java.util.List<ChiTietDoiTra> ds) {
        int tong = 0;
        for (ChiTietDoiTra d : ds)
            if (maSanPham.equals(d.getChiTietHoaDon().getSanPham().getMaSanPham())
                    && d.getPhieuDoiTra() != null && "Hoàn tất".equals(d.getPhieuDoiTra().getTrangThai())) tong += d.getSoLuongTra();
        return tong;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SanPham)) return false;
        SanPham that = (SanPham) o;
        return java.util.Objects.equals(maSanPham, that.maSanPham);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(maSanPham);
    }

    @Override
    public String toString() {
        return maSanPham + " · " + tenSanPham;
    }
}

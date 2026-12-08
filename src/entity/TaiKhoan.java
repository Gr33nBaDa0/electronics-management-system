package entity;

public class TaiKhoan {
    private String tenDangNhap;
    private String quyen;
    private String matKhau;
    private NhanVien nhanVien;
    private boolean lanDauDangNhap;

    public TaiKhoan() {}

    public TaiKhoan(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public TaiKhoan(String tenDangNhap, String quyen, String matKhau, NhanVien nhanVien) {
        this(tenDangNhap, quyen, matKhau, nhanVien, false);
    }

    public TaiKhoan(
            String tenDangNhap,
            String quyen,
            String matKhau,
            NhanVien nhanVien,
            boolean lanDauDangNhap) {
        this.tenDangNhap = tenDangNhap;
        this.quyen = quyen;
        this.matKhau = matKhau;
        this.nhanVien = nhanVien;
        this.lanDauDangNhap = lanDauDangNhap;
    }

    public String getTenDangNhap() {
        return tenDangNhap;
    }

    public void setTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public String getQuyen() {
        return quyen;
    }

    public void setQuyen(String quyen) {
        this.quyen = quyen;
    }

    public String getMatKhau() {
        return matKhau;
    }

    public void setMatKhau(String matKhau) {
        this.matKhau = matKhau;
    }

    public NhanVien getNhanVien() {
        return nhanVien;
    }

    public void setNhanVien(NhanVien nhanVien) {
        this.nhanVien = nhanVien;
    }

    public boolean isLanDauDangNhap() {
        return lanDauDangNhap;
    }

    public void setLanDauDangNhap(boolean lanDauDangNhap) {
        this.lanDauDangNhap = lanDauDangNhap;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TaiKhoan)) return false;
        TaiKhoan that = (TaiKhoan) o;
        return java.util.Objects.equals(tenDangNhap, that.tenDangNhap);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(tenDangNhap);
    }

    @Override
    public String toString() {
        return String.valueOf(tenDangNhap);
    }
}

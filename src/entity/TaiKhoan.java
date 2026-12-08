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

    // Giữ equals/hashCode theo danh tính đối tượng mặc định để phiên đăng nhập (WeakHashMap)
    // trong TaiKhoan_DAO gắn chặt với đúng thể hiện TaiKhoan đã xác thực, tránh bị GC thu hồi nhầm khi đăng nhập lại.
    @Override
    public String toString() {
        return String.valueOf(tenDangNhap);
    }
}

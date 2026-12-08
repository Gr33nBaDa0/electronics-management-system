package entity;

import java.time.LocalDateTime;

public class NhatKyHeThong {
    private long maLog;
    private String tenDangNhap;
    private String maPhanCong;
    private String hanhDong;
    private LocalDateTime thoiGian;
    private String chiTiet;

    public NhatKyHeThong() {}

    public NhatKyHeThong(
            long maLog,
            String tenDangNhap,
            String maPhanCong,
            String hanhDong,
            LocalDateTime thoiGian,
            String chiTiet) {
        this.maLog = maLog;
        this.tenDangNhap = tenDangNhap;
        this.maPhanCong = maPhanCong;
        this.hanhDong = hanhDong;
        this.thoiGian = thoiGian;
        this.chiTiet = chiTiet;
    }

    public long getMaLog() {
        return maLog;
    }

    public void setMaLog(long maLog) {
        this.maLog = maLog;
    }

    public String getTenDangNhap() {
        return tenDangNhap;
    }

    public void setTenDangNhap(String tenDangNhap) {
        this.tenDangNhap = tenDangNhap;
    }

    public String getMaPhanCong() {
        return maPhanCong;
    }

    public void setMaPhanCong(String maPhanCong) {
        this.maPhanCong = maPhanCong;
    }

    public String getHanhDong() {
        return hanhDong;
    }

    public void setHanhDong(String hanhDong) {
        this.hanhDong = hanhDong;
    }

    public LocalDateTime getThoiGian() {
        return thoiGian;
    }

    public void setThoiGian(LocalDateTime thoiGian) {
        this.thoiGian = thoiGian;
    }

    public String getChiTiet() {
        return chiTiet;
    }

    public void setChiTiet(String chiTiet) {
        this.chiTiet = chiTiet;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NhatKyHeThong)) return false;
        NhatKyHeThong that = (NhatKyHeThong) o;
        return maLog == that.maLog;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(maLog);
    }

    @Override
    public String toString() {
        return maLog + " - " + tenDangNhap + " - " + hanhDong;
    }
}

package until;

import java.io.IOException;
import java.io.Reader;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ThietLap {
    private static final String TEN_FILE = "config.properties";

    private ThietLap() {}

    public static Path duongDan() {
        String tuyChon = System.getProperty("greensmart.config");
        if (tuyChon != null && !tuyChon.isBlank()) {
            return Path.of(tuyChon).toAbsolutePath().normalize();
        }

        Path viTri;
        try {
            viTri = Path.of(ThietLap.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        } catch (URISyntaxException e) {
            throw new IllegalStateException("Không xác định được vị trí cài đặt GreenSmart.", e);
        }
        if (!Files.isDirectory(viTri)) return viTri.resolveSibling(TEN_FILE);
        for (Path muc = viTri; muc != null; muc = muc.getParent()) {
            if (Files.isRegularFile(muc.resolve("src/main/App.java"))) {
                return muc.resolve(TEN_FILE);
            }
        }
        return viTri.resolve(TEN_FILE);
    }

    public static Properties doc() throws IOException {
        Path file = duongDan();
        if (Files.notExists(file) && System.getProperty("greensmart.config", "").isBlank()) {
            file = file.resolveSibling("config.example.properties");
        }
        Properties p = new Properties();
        if (Files.notExists(file)) return p;
        try (Reader r = Files.newBufferedReader(file)) {
            p.load(r);
        }
        return p;
    }

    public static String doc(String ten, String macDinh) {
        try {
            String giaTri = doc().getProperty(ten, macDinh);
            return giaTri == null || giaTri.isBlank() ? macDinh : giaTri.trim();
        } catch (IOException e) {
            throw new java.io.UncheckedIOException("Không đọc được cấu hình " + duongDan(), e);
        }
    }

    public static int docInt(String ten, int macDinh, int min, int max) {
        try {
            String raw = doc(ten, String.valueOf(macDinh));
            int giaTri = Integer.parseInt(raw.trim());
            if (giaTri < min || giaTri > max) {
                return macDinh;
            }
            return giaTri;
        } catch (Exception e) {
            return macDinh;
        }
    }

    public static void luu(String ten, String giaTri) throws IOException {
        Path file = duongDan();
        Properties p = doc();
        if (giaTri == null) {
            p.remove(ten);
        } else {
            p.setProperty(ten, giaTri.trim());
        }
        try (java.io.Writer w = Files.newBufferedWriter(file)) {
            p.store(w, "GreenSmart settings");
        }
    }
}

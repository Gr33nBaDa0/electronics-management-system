package until;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Path2D;
import java.io.File;
import java.net.URL;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.text.JTextComponent;

/**
 * Giao diện chung của GreenSmart: bảng màu, phông chữ, nút, bảng, tiêu đề và phím tắt. Mọi màn hình
 * lấy màu từ đây nên muốn đổi diện mạo chỉ cần sửa các hằng số bên dưới.
 */
public final class GiaoDien {
    // Màu dùng chung, cùng phong cách với màn đăng nhập. Navi đúng mã #1B5E20.
    public static final Color PRIMARY = new Color(0x1B5E20);
    public static final Color PRIMARY_DARK = new Color(0x144618);
    public static final Color PRIMARY_SOFT = new Color(0xE5EFE8);
    public static final Color DARK = new Color(0x1B5E20);
    public static final Color DARK_HOVER = new Color(0x2E7D32);
    public static final Color MENU_ACTIVE = new Color(0x388E3C);
    public static final Color MENU_TEXT = new Color(0xE5EFE8);
    public static final Color MENU_MUTED = new Color(0xB9D8BB);
    public static final Color ACCENT = new Color(0xF59E0B);
    public static final Color BACKGROUND = new Color(0xF5F7F6);
    public static final Color FORM_BACKGROUND = new Color(0xF8FBF8);
    public static final Color SURFACE = Color.WHITE;
    public static final Color TEXT = new Color(0x243B2E);
    public static final Color MUTED = new Color(0x627368);
    public static final Color BORDER = new Color(0xCEDDD2);
    public static final Color ERROR = new Color(0xB42318);
    public static final Color DANGER = new Color(0xDC2626);
    public static final Color SUCCESS = new Color(0x15803D);
    public static final Color ROW_ALT = new Color(0xF8FBF8);
    public static final Color ROW_HOVER = new Color(0xEEF7F1);
    public static final Color FOCUS_BG = new Color(0xF3FAF5);
    public static final Color WARNING_TEXT = new Color(0xB45309);
    public static final Color SELECT = new Color(0xDCEFE1);
    public static final Color DISABLED = new Color(0xEDF1EE);
    public static final int CO_CHU = 14;
    public static final int CAO_O_NHAP = 38;
    public static final String FONT_UU_TIEN = "Segoe UI";
    public static final DateTimeFormatter DINH_DANG_NGAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter DINH_DANG_NGAY_GIO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DINH_DANG_NGAY_LINH_HOAT =
            DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);

    /** Định dạng chuẩn dd/MM/yyyy cho mọi màn hình. */
    public static String ngayVN(LocalDate d) {
        return d == null ? "" : d.format(DINH_DANG_NGAY);
    }

    /** Định dạng chuẩn dd/MM/yyyy HH:mm không còn ký tự 'T' của LocalDateTime. */
    public static String ngayGioVN(LocalDateTime dt) {
        return dt == null ? "" : dt.format(DINH_DANG_NGAY_GIO);
    }

    /** Chuyển đổi linh hoạt Date/LocalDate/LocalDateTime/chuỗi ISO sang dd/MM/yyyy. */
    public static String ngayVN(Object giaTri) {
        if (giaTri == null) return "";
        if (giaTri instanceof LocalDate) return ((LocalDate) giaTri).format(DINH_DANG_NGAY);
        if (giaTri instanceof LocalDateTime)
            return ((LocalDateTime) giaTri).toLocalDate().format(DINH_DANG_NGAY);
        if (giaTri instanceof java.sql.Date)
            return ((java.sql.Date) giaTri).toLocalDate().format(DINH_DANG_NGAY);
        String s = giaTri.toString().trim();
        if (s.matches("\\d{4}-\\d{2}-\\d{2}")) {
            try {
                return LocalDate.parse(s).format(DINH_DANG_NGAY);
            } catch (DateTimeParseException ignore) {
            }
        }
        return s;
    }

    /** Đọc ngày ưu tiên chuẩn Việt Nam dd/MM/yyyy (vẫn tương thích ngược yyyy-MM-dd). */
    public static LocalDate docNgayVN(String chuoi, String tenTruong) {
        if (chuoi == null || chuoi.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Vui lòng nhập " + tenTruong + " theo định dạng dd/MM/yyyy.");
        }
        String s = chuoi.trim();
        try {
            if (s.contains("/")) {
                return LocalDate.parse(s, DINH_DANG_NGAY_LINH_HOAT);
            }
            if (s.matches("\\d{1,2}-\\d{1,2}-\\d{4}")) {
                return LocalDate.parse(s.replace('-', '/'), DINH_DANG_NGAY_LINH_HOAT);
            }
            return LocalDate.parse(s);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    tenTruong
                            + " phải đúng định dạng dd/MM/yyyy (ví dụ: "
                            + LocalDate.now().format(DINH_DANG_NGAY)
                            + ").");
        }
    }

    /** Đọc ngày lọc tùy chọn (cho phép để trống = không giới hạn). */
    public static LocalDate docNgayLocVN(String chuoi, String tenTruong) {
        if (chuoi == null || chuoi.trim().isEmpty()) return null;
        return docNgayVN(chuoi, tenTruong);
    }

    private static String hoPhong;
    private static boolean daApDung;

    public static Font phong(int kieu, int co) {
        return new Font(hoPhong(), kieu, co);
    }

    private static String hoPhong() {
        if (hoPhong == null) {
            String uuTien = FONT_UU_TIEN;
            hoPhong = "SansSerif";
            for (String f :
                    GraphicsEnvironment.getLocalGraphicsEnvironment()
                            .getAvailableFontFamilyNames()) {
                if (f.equalsIgnoreCase(uuTien)) {
                    hoPhong = f;
                    break;
                }
            }
        }
        return hoPhong;
    }

    /** Gọi một lần trước khi tạo cửa sổ đầu tiên. */
    public static void apDung() {
        if (daApDung) return;
        daApDung = true;
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // Dùng giao diện hiện có nếu hệ điều hành không hỗ trợ.
        }
        int co = CO_CHU;
        Font f = phong(Font.PLAIN, co);
        for (Object k : Collections.list(UIManager.getDefaults().keys())) {
            if (k.toString().endsWith(".font")) UIManager.put(k, f);
        }
        UIManager.put("defaultFont", f);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", BACKGROUND);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("TextField.background", SURFACE);
        UIManager.put("PasswordField.background", SURFACE);
        UIManager.put("TextField.selectionBackground", SELECT);
        UIManager.put("PasswordField.selectionBackground", SELECT);
        UIManager.put("ComboBox.background", SURFACE);
        UIManager.put("ComboBox.selectionBackground", SELECT);
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("Table.selectionBackground", SELECT);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("ToolTip.background", DARK);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("SplitPane.dividerSize", 10);
        UIManager.put("Button.gradient", null);
        UIManager.put("ToggleButton.gradient", null);
        UIManager.put("ScrollBar.gradient", null);
        UIManager.put("TabbedPane.gradient", null);
        UIManager.put("TabbedPane.tabInsets", new Insets(8, 16, 8, 16));
        UIManager.put("TabbedPane.selected", SURFACE);
        UIManager.put("TabbedPane.contentAreaColor", BACKGROUND);
        UIManager.put("ScrollBar.width", Integer.valueOf(10));
    }

    // ===== Nút bấm =====
    private static final int CHINH = 0, PHU = 1, NGUY_HIEM = 2, NOI_BAT = 3;

    private static int kieuNut(String t) {
        String s = t.toLowerCase();
        if (s.contains("xóa")
                || s.contains("hủy")
                || s.contains("từ chối")
                || s.contains("bỏ dòng")) return NGUY_HIEM;
        String[] chinh = {
            "lưu", "thanh toán", "xác nhận", "duyệt", "phân công", "mở ca", "đối soát",
            "lập báo cáo", "đăng nhập", "thêm", "sao lưu", "lấy", "xuất", "in "
        };
        for (String c : chinh) if (s.startsWith(c)) return CHINH;
        return PHU;
    }

    public static JButton nut(String text) {
        return new NutBo(text, kieuNut(text));
    }

    public static JButton nutChinh(String text) {
        return new NutBo(text, CHINH);
    }

    public static JButton nutVang(String text) {
        return new NutBo(text, NOI_BAT);
    }

    public static JButton nutNho(String text) {
        NutBo b = new NutBo(text, PHU, null);
        b.setPreferredSize(new Dimension(30, 28));
        b.setFont(phong(Font.BOLD, 13));
        return b;
    }

    // Bộ nhớ đệm icon tải từ thư mục resource/icons/*.png
    private static final Map<String, ImageIcon> KHO_ICON = new HashMap<>();

    /** Đọc file ảnh icon thật từ resource/icons/<khoa>_<phienBan>.png bằng ImageIcon. */
    public static ImageIcon taiIcon(String khoa, String phienBan) {
        if (khoa == null || khoa.isEmpty()) return null;
        String tenFile = khoa + "_" + phienBan + ".png";
        if (KHO_ICON.containsKey(tenFile)) {
            return KHO_ICON.get(tenFile);
        }
        ImageIcon ketQua = null;
        File tep = new File("resource/icons/" + tenFile);
        if (tep.isFile()) {
            ketQua = new ImageIcon(tep.getAbsolutePath());
        } else {
            URL url = GiaoDien.class.getResource("/icons/" + tenFile);
            if (url == null) url = GiaoDien.class.getResource("/resource/icons/" + tenFile);
            if (url != null) ketQua = new ImageIcon(url);
        }
        if (ketQua != null && ketQua.getIconWidth() <= 0) {
            ketQua = null;
        }
        KHO_ICON.put(tenFile, ketQua);
        return ketQua;
    }

    private static String chonKhoaIconNut(String nhan) {
        if (nhan == null) return null;
        String s = nhan.trim().toLowerCase(Locale.ROOT);
        if (s.length() <= 2) return null;
        if (s.contains("đăng xuất")) return "logout";
        if (s.contains("mật khẩu") || s.contains("đăng nhập")) return "lock";
        if (s.contains("nhập từ file") || s.contains("nhập csv")) return "import";
        if (s.contains("csv") || s.contains("tải mẫu")) return "csv";
        if (s.startsWith("in ") || s.contains("in lại") || s.contains("in hóa đơn") || s.contains("in bill")) return "print";
        if (s.contains("qr")) return "qr";
        if (s.contains("xóa") || s.contains("hủy") || s.contains("bỏ dòng") || s.contains("từ chối"))
            return "delete";
        if (s.contains("tải lại") || s.contains("làm mới") || s.contains("bỏ lọc")) return "refresh";
        if (s.contains("so sánh")) return "compare";
        if (s.contains("tìm") || s.contains("lọc") || s.contains("tra cứu")) return "search";
        if (s.contains("serial") || s.contains("mã vạch") || s.contains("quét")) return "barcode";
        if (s.contains("xem") || s.contains("chi tiết")) return "eye";
        if (s.contains("sửa") || s.contains("cập nhật")) return "edit";
        if (s.contains("giảm sl")) return "remove";
        if (s.contains("giỏ") || s.contains("pos")) return "cart";
        if (s.contains("thanh toán")
                || s.contains("tiền")
                || s.contains("hoàn tất")
                || s.contains("mở ca")
                || s.contains("kết ca")
                || s.contains("đóng ca")
                || s.contains("đối soát")) return "money";
        if (s.contains("báo cáo") || s.contains("thống kê")) return "chart";
        if (s.contains("sao lưu")) return "backup";
        if (s.contains("phân công")) return "shift";
        if (s.contains("lưu") || s.contains("xác nhận") || s.contains("duyệt") || s.contains("áp dụng"))
            return "save";
        if (s.contains("thêm") || s.contains("tạo mới") || s.contains("đơn mới") || s.contains("tăng sl"))
            return "add";
        return null;
    }

    private static String chonKhoaIconMenu(String nhan) {
        if (nhan == null) return null;
        String s = nhan.trim().toLowerCase(Locale.ROOT);
        if (s.contains("dashboard")) return "dashboard";
        if (s.contains("pos") || s.contains("bán hàng")) return "cart";
        if (s.contains("sản phẩm")) return "box";
        if (s.contains("phiếu nhập")) return "import";
        if (s.contains("đổi trả")) return "return";
        if (s.contains("khuyến mãi")) return "promo";
        if (s.contains("khách)") || s.contains("giá")) return "barcode";
        if (s.contains("tra cứu")) return "search";
        if (s.contains("hóa đơn")) return "print";
        if (s.contains("khách hàng") || s.contains("nhân viên")) return "user";
        if (s.contains("ca") || s.contains("log")) return "shift";
        if (s.contains("báo cáo")) return "chart";
        if (s.contains("sao lưu")) return "backup";
        if (s.contains("trợ giúp")) return "help";
        if (s.contains("về chúng tôi") || s.contains("giới thiệu")) return "user";
        return "box";
    }

    private static Color phaMau(Color a, Color b, float t) {
        float tiLe = Math.max(0f, Math.min(1f, t));
        int r = Math.round(a.getRed() + (b.getRed() - a.getRed()) * tiLe);
        int g = Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * tiLe);
        int bl = Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * tiLe);
        return new Color(r, g, bl);
    }

    /** Thanh cuộn mảnh hiện đại, ẩn 2 nút mũi tên 3D cổ điển của Java Swing. */
    private static final class ThanhCuonGon extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(0xBFD0C4);
            thumbHighlightColor = new Color(0x7FA38B);
            trackColor = SURFACE;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return taoNutCuonRong();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return taoNutCuonRong();
        }

        private static JButton taoNutCuonRong() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            g.setColor(trackColor);
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }

        @Override
        protected void paintThumb(Graphics g0, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean active = isThumbRollover() || isDragging;
            g.setColor(active ? thumbHighlightColor : thumbColor);
            int x = thumbBounds.x + 2;
            int y = thumbBounds.y + 2;
            int w = Math.max(4, thumbBounds.width - 4);
            int h = Math.max(4, thumbBounds.height - 4);
            g.fillRoundRect(x, y, w, h, 8, 8);
            g.dispose();
        }
    }

    /** Gắn thanh cuộn mảnh {@link ThanhCuonGon} cho JScrollPane. */
    public static void lamDepThanhCuon(JScrollPane sp) {
        if (sp == null) return;
        JScrollBar v = sp.getVerticalScrollBar();
        if (v != null) {
            v.setUI(new ThanhCuonGon());
            v.setPreferredSize(new Dimension(9, 0));
            v.setUnitIncrement(24);
        }
        JScrollBar h = sp.getHorizontalScrollBar();
        if (h != null) {
            h.setUI(new ThanhCuonGon());
            h.setPreferredSize(new Dimension(0, 9));
            h.setUnitIncrement(24);
        }
    }

    /**
     * Nút tự vẽ: bo góc mượt, chuyển màu dịu khi rê/nhấn, đọc icon thật từ resource/icons.
     */
    private static final class NutBo extends JButton {
        private final int kieu;
        private final String khoaIcon;

        NutBo(String text, int kieu) {
            this(text, kieu, chonKhoaIconNut(text));
        }

        NutBo(String text, int kieu, String khoaIcon) {
            super(text);
            this.kieu = kieu;
            this.khoaIcon = khoaIcon;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFont(phong(Font.BOLD, 13));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(text);
        }

        @Override
        public void setText(String text) {
            String cu = getText();
            String tipCu = getToolTipText();
            super.setText(text);
            if (text != null
                    && !text.isEmpty()
                    && (tipCu == null || tipCu.trim().isEmpty() || tipCu.equals(cu))) {
                setToolTipText(text);
            }
            revalidate();
        }

        @Override
        public Dimension getPreferredSize() {
            String t = getText() == null ? "" : getText();
            Font f = getFont() == null ? phong(Font.BOLD, 13) : getFont();
            FontMetrics fm = getFontMetrics(f);
            String khoaHienTai =
                    this.khoaIcon != null ? this.khoaIcon : chonKhoaIconNut(t);
            boolean coIcon = khoaHienTai != null && taiIcon(khoaHienTai, "dark") != null;
            int demNgang = coIcon ? 48 : 26;
            int minChu = fm.stringWidth(t) + (coIcon ? 36 : 16);
            int autoW = Math.max(82, fm.stringWidth(t) + demNgang);
            int autoH = 38;
            if (super.isPreferredSizeSet()) {
                Dimension d = super.getPreferredSize();
                return new Dimension(Math.max(d.width, minChu), d.height);
            }
            return new Dimension(autoW, autoH);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            boolean bat = isEnabled();
            boolean tren = bat && getModel().isRollover();
            boolean nhan = bat && getModel().isArmed();
            Color nen, chu, vien = null;
            String phienBanIcon;
            if (!bat) {
                nen = DISABLED;
                chu = new Color(0x9CA3AF);
                phienBanIcon = "muted";
            } else if (kieu == PHU) {
                nen = nhan ? SELECT : tren ? FORM_BACKGROUND : SURFACE;
                chu = PRIMARY_DARK;
                vien = tren || nhan ? PRIMARY : BORDER;
                phienBanIcon = "dark";
            } else {
                Color goc = kieu == NGUY_HIEM ? DANGER : kieu == NOI_BAT ? ACCENT : PRIMARY;
                Color dich = kieu == NOI_BAT ? new Color(0xB45309) : Color.BLACK;
                nen = nhan ? phaMau(goc, dich, 0.28f) : tren ? phaMau(goc, dich, 0.14f) : goc;
                chu = kieu == NOI_BAT ? PRIMARY_DARK : Color.WHITE;
                vien = phaMau(goc, Color.BLACK, 0.12f);
                phienBanIcon = kieu == NOI_BAT ? "dark" : "white";
            }
            g.setColor(nen);
            g.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
            if (vien != null) {
                g.setColor(vien);
                g.setStroke(new BasicStroke(1.1f));
                g.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
            }
            if (hasFocus() && bat) {
                g.setColor(ACCENT);
                g.setStroke(new BasicStroke(2f));
                g.drawRoundRect(2, 2, w - 5, h - 5, 8, 8);
            }
            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            g.setColor(chu);
            String t = getText() == null ? "" : getText();
            String khoaHienTai =
                    this.khoaIcon != null ? this.khoaIcon : chonKhoaIconNut(t);
            ImageIcon ic =
                    (khoaHienTai != null && w >= 56) ? taiIcon(khoaHienTai, phienBanIcon) : null;
            if (ic != null && (ic.getIconWidth() + 6 + fm.stringWidth(t) + 12) <= w) {
                int iw = ic.getIconWidth();
                int ih = ic.getIconHeight();
                int gap = t.isEmpty() ? 0 : 6;
                int tongRong = iw + gap + fm.stringWidth(t);
                int startX = Math.max(8, (w - tongRong) / 2);
                g.drawImage(ic.getImage(), startX, (h - ih) / 2, null);
                g.drawString(t, startX + iw + gap, (h - fm.getHeight()) / 2 + fm.getAscent());
            } else {
                String ve = t;
                int maxChu = Math.max(16, w - 12);
                if (fm.stringWidth(ve) > maxChu) {
                    while (!ve.isEmpty() && fm.stringWidth(ve + "…") > maxChu) {
                        ve = ve.substring(0, ve.length() - 1);
                    }
                    ve += "…";
                }
                g.drawString(ve, Math.max(6, (w - fm.stringWidth(ve)) / 2), (h - fm.getHeight()) / 2 + fm.getAscent());
            }
            g.dispose();
        }
    }

    /** Nút menu bên trái: nền tối, icon thật từ resource/icons, gợi ý phím tắt ở bên phải. */
    public static final class NutMenu extends JButton {
        private boolean hoatDong;
        private final String phim;
        private final String khoaIcon;

        public NutMenu(String text, String phim) {
            super(text);
            this.phim = phim == null ? "" : phim;
            this.khoaIcon = chonKhoaIconMenu(text);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(phong(Font.PLAIN, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(216, 35));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
            setMinimumSize(new Dimension(200, 35));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setToolTipText(text + (this.phim.isEmpty() ? "" : " (" + this.phim + ")"));
        }

        public void datHoatDong(boolean b) {
            hoatDong = b;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            if (hoatDong) {
                g.setColor(MENU_ACTIVE);
                g.fillRoundRect(0, 2, w, h - 4, 10, 10);
                g.setColor(ACCENT);
                g.fillRoundRect(0, 8, 4, h - 16, 4, 4);
            } else if (getModel().isRollover() || getModel().isArmed()) {
                g.setColor(DARK_HOVER);
                g.fillRoundRect(0, 2, w, h - 4, 10, 10);
            }
            ImageIcon ic = taiIcon(khoaIcon, "white");
            boolean gon = w < 150;
            int xChu = gon ? 8 : 12;
            if (ic != null) {
                g.drawImage(ic.getImage(), gon ? 7 : 11, (h - ic.getIconHeight()) / 2, null);
                xChu = gon ? 27 : 35;
            }
            int rongPill = 0;
            if (!gon && !this.phim.isEmpty()) {
                Font fontPhim = phong(Font.BOLD, 10);
                FontMetrics fmPhim = g.getFontMetrics(fontPhim);
                int wTxtPhim = fmPhim.stringWidth(this.phim);
                rongPill = wTxtPhim + 12;
                int xPill = w - rongPill - 8;
                int hPill = 18;
                int yPill = (h - hPill) / 2;
                g.setColor(new Color(255, 255, 255, hoatDong ? 44 : 22));
                g.fillRoundRect(xPill, yPill, rongPill, hPill, 7, 7);
                g.setFont(fontPhim);
                g.setColor(hoatDong ? Color.WHITE : MENU_MUTED);
                g.drawString(
                        this.phim,
                        xPill + 6,
                        yPill + (hPill - fmPhim.getHeight()) / 2 + fmPhim.getAscent());
            }
            g.setFont(hoatDong ? getFont().deriveFont(Font.BOLD) : getFont());
            FontMetrics fm = g.getFontMetrics();
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();
            g.setColor(hoatDong ? Color.WHITE : MENU_TEXT);
            int rongChu = Math.max(30, w - xChu - (gon ? 6 : rongPill > 0 ? rongPill + 16 : 12));
            String nhan = getText();
            if (fm.stringWidth(nhan) > rongChu) {
                while (!nhan.isEmpty() && fm.stringWidth(nhan + "…") > rongChu)
                    nhan = nhan.substring(0, nhan.length() - 1);
                nhan += "…";
            }
            g.drawString(nhan, xChu, y);
            g.dispose();
        }
    }

    private static boolean laGiaTriSoHoacTien(Object v) {
        if (v instanceof Number) return true;
        if (!(v instanceof String)) return false;
        String s = ((String) v).trim();
        if (s.isEmpty() || "—".equals(s)) return false;
        // Không căn phải SĐT (bắt đầu 0, đủ 10 số), mã vạch/CCCD (>=10 số liền) hoặc ngày dd/MM/yyyy
        if (s.matches("0\\d{9}") || s.matches("\\d{10,}") || s.matches("\\d{2}/\\d{2}/\\d{4}.*")) {
            return false;
        }
        return s.matches("[+-]?[\\d.,]+\\s*(?:đ|VNĐ|VND|%|tờ|điểm|ngày)")
                || s.matches("-?\\d{1,3}([.,]\\d{3})+([.,]\\d+)?")
                || s.matches("-?\\d+\\.\\d+")
                || s.matches("-?(0|[1-9]\\d{0,8})");
    }

    private static Color mauTrangThai(String s) {
        if (s == null) return null;
        String t = s.trim();
        if ("Đã thanh toán".equals(t)
                || "Đã nhập".equals(t)
                || "Đã duyệt".equals(t)
                || "Hoàn tất".equals(t)
                || "Đang bán".equals(t)
                || "Đang mở".equals(t)
                || "Trong kho".equals(t)
                || "Đang áp dụng".equals(t)) {
            return SUCCESS;
        }
        if ("Chờ duyệt".equals(t)
                || "Chưa thanh toán".equals(t)
                || "Chưa mở".equals(t)
                || "Giữ đơn nháp".equals(t)
                || "Hoàn tất · Chờ đối soát chi".equals(t)
                || "Tạm ngưng".equals(t)) {
            return WARNING_TEXT;
        }
        if ("Đã hủy".equals(t)
                || "Từ chối".equals(t)
                || "Ngưng bán".equals(t)
                || "Lỗi".equals(t)
                || "Lỗi đổi trả".equals(t)
                || "Hết hạn".equals(t)) {
            return ERROR;
        }
        return null;
    }

    // ===== Bảng dữ liệu =====
    public static JTable bang(DefaultTableModel m) {
        final int[] hoverRow = {-1};
        JTable t =
                new JTable(m) {
                    @Override
                    public boolean getScrollableTracksViewportWidth() {
                        if (getAutoResizeMode() != AUTO_RESIZE_OFF) {
                            return super.getScrollableTracksViewportWidth();
                        }
                        return getParent() != null
                                && getPreferredSize().width < getParent().getWidth();
                    }

                    @Override
                    public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                        Component c = super.prepareRenderer(r, row, col);
                        boolean chon = isRowSelected(row);
                        boolean hover = !chon && row == hoverRow[0];
                        c.setBackground(
                                chon ? SELECT : hover ? ROW_HOVER : row % 2 == 0 ? SURFACE : ROW_ALT);
                        c.setForeground(TEXT);
                        c.setFont(phong(Font.PLAIN, 14));
                        if (c instanceof JLabel) {
                            JLabel l = (JLabel) c;
                            Object v = getValueAt(row, col);
                            boolean so = laGiaTriSoHoacTien(v);
                            l.setHorizontalAlignment(
                                    so ? SwingConstants.RIGHT : SwingConstants.LEFT);
                            l.setBorder(
                                    BorderFactory.createCompoundBorder(
                                            BorderFactory.createMatteBorder(
                                                    0, 0, 1, 0, new Color(0xEDF3EF)),
                                            new EmptyBorder(0, 10, 0, 10)));
                            if (v instanceof String) {
                                Color mauTT = mauTrangThai((String) v);
                                if (mauTT != null) {
                                    l.setForeground(mauTT);
                                    l.setFont(phong(Font.BOLD, 13));
                                }
                            }
                        }
                        return c;
                    }
                };
        t.addMouseMotionListener(
                new MouseMotionAdapter() {
                    @Override
                    public void mouseMoved(MouseEvent e) {
                        int r = t.rowAtPoint(e.getPoint());
                        if (r != hoverRow[0]) {
                            hoverRow[0] = r;
                            t.repaint();
                        }
                    }
                });
        t.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseExited(MouseEvent e) {
                        if (hoverRow[0] != -1) {
                            hoverRow[0] = -1;
                            t.repaint();
                        }
                    }
                });
        t.setRowHeight(40);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFillsViewportHeight(true);
        t.setBackground(SURFACE);
        t.setGridColor(BORDER);
        t.setSelectionBackground(SELECT);
        t.setSelectionForeground(TEXT);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(100, 42));
        t.getTableHeader()
                .setDefaultRenderer(
                        new DefaultTableCellRenderer() {
                            @Override
                            public Component getTableCellRendererComponent(
                                    JTable tb, Object v, boolean s, boolean f, int r, int c) {
                                JLabel l = new JLabel(v == null ? "" : v.toString());
                                l.setOpaque(true);
                                l.setBackground(PRIMARY_SOFT);
                                l.setForeground(PRIMARY_DARK);
                                l.setFont(phong(Font.BOLD, 13));
                                l.setBorder(
                                        BorderFactory.createCompoundBorder(
                                                BorderFactory.createMatteBorder(
                                                        0, 0, 2, 1, new Color(0xCFE0D4)),
                                                new EmptyBorder(0, 10, 0, 10)));
                                return l;
                            }
                        });
        m.addTableModelListener(e -> lenLichChinhCot(t));
        // Khung viền gọn cho thanh cuộn chứa bảng, tạo ngay khi bảng được đặt vào JScrollPane.
        t.addHierarchyListener(
                e -> {
                    if (t.getParent() instanceof JViewport
                            && t.getParent().getParent() instanceof JScrollPane) {
                        JScrollPane sp = (JScrollPane) t.getParent().getParent();
                        sp.setBorder(BorderFactory.createLineBorder(BORDER));
                        sp.getViewport().setBackground(SURFACE);
                        lamDepThanhCuon(sp);
                    }
                });
        chinhCot(t);
        return t;
    }

    /** Gom nhiều lần addRow liên tiếp thành đúng 1 lần tính lại độ rộng cột trên EDT. */
    private static void lenLichChinhCot(JTable t) {
        if (Boolean.TRUE.equals(t.getClientProperty("greensmart.chinhCot.cho"))) {
            return;
        }
        t.putClientProperty("greensmart.chinhCot.cho", Boolean.TRUE);
        SwingUtilities.invokeLater(
                () -> {
                    t.putClientProperty("greensmart.chinhCot.cho", null);
                    chinhCot(t);
                });
    }

    /** Đặt độ rộng cột theo tiêu đề và nội dung (tối đa 200 dòng đầu) để chữ không bị cắt. */
    public static void chinhCot(JTable t) {
        for (int c = 0; c < t.getColumnCount(); c++) {
            javax.swing.table.TableColumn col = t.getColumnModel().getColumn(c);
            Component h =
                    t.getTableHeader()
                            .getDefaultRenderer()
                            .getTableCellRendererComponent(
                                    t, col.getHeaderValue(), false, false, -1, c);
            int w = h.getPreferredSize().width + 8;
            int n = Math.min(t.getRowCount(), 200);
            for (int r = 0; r < n; r++) {
                Component x = t.prepareRenderer(t.getCellRenderer(r, c), r, c);
                w = Math.max(w, x.getPreferredSize().width);
            }
            int rong = Math.max(50, Math.min(w + 12, 460));
            col.setPreferredWidth(rong);
            // Cột ngắn (mã, số, tiền) giữ nguyên đủ chữ; chỉ cột dài như tên/địa chỉ mới co lại khi
            // hẹp.
            col.setMinWidth(rong <= 170 ? rong : 60);
        }
    }

    // ===== Thành phần nhỏ =====
    public static JLabel tieuDe(String text) {
        JLabel l = new JLabel(text);
        l.setFont(phong(Font.BOLD, 24));
        l.setForeground(PRIMARY_DARK);
        l.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createEmptyBorder(), new EmptyBorder(0, 0, 4, 0)));
        return l;
    }

    public static JPanel dong(Component... cs) {
        JPanel p = new JPanel(new DongTuNgat());
        p.setOpaque(false);
        for (Component c : cs) p.add(c);
        return p;
    }

    // ===== Bố cục dùng chung cho các GUI =====
    public static void boCuc(JPanel p) {
        p.setLayout(new BorderLayout(10, 10));
        p.setBackground(BACKGROUND);
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
    }

    public static JPanel dauTrang(String ten, String moTa) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        p.add(tieuDe(ten), BorderLayout.NORTH);
        p.add(ghiChu(moTa), BorderLayout.CENTER);
        return p;
    }

    public static JTextArea ghiChu(String text) {
        JTextArea a = new JTextArea(text);
        a.setEditable(false);
        a.setOpaque(false);
        a.setFocusable(false);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setFont(phong(Font.PLAIN, 13));
        a.setForeground(MUTED);
        a.setPreferredSize(new Dimension(100, 32));
        return a;
    }

    /** Nhãn ở trên ô nhập, các ô trong cùng hàng có chiều rộng bằng nhau. */
    public static JPanel form(int soCot, Object... nhanVaO) {
        if (nhanVaO.length % 2 != 0) throw new IllegalArgumentException("Thiếu nhãn hoặc ô nhập.");
        JPanel p = new JPanel(new GridLayout(0, soCot, 14, 10));
        p.setOpaque(false);
        for (int i = 0; i < nhanVaO.length; i += 2) {
            JPanel o = new JPanel(new BorderLayout(0, 5));
            o.setOpaque(false);
            JLabel l = new JLabel(String.valueOf(nhanVaO[i]));
            l.setFont(phong(Font.BOLD, 13));
            l.setForeground(TEXT);
            Component c = (Component) nhanVaO[i + 1];
            trangTri(c);
            o.add(l, BorderLayout.NORTH);
            if (c instanceof JScrollPane) {
                o.add(c, BorderLayout.CENTER);
            } else {
                JPanel bocTren = new JPanel(new BorderLayout());
                bocTren.setOpaque(false);
                bocTren.add(c, BorderLayout.NORTH);
                o.add(bocTren, BorderLayout.CENTER);
            }
            p.add(o);
        }
        int soO = nhanVaO.length / 2;
        while (soO++ % soCot != 0) {
            JPanel rong = new JPanel();
            rong.setOpaque(false);
            p.add(rong);
        }
        return p;
    }

    /** Khung thẻ trắng bo góc có bóng đổ nhẹ giúp bố cục thoáng mắt và phân tầng rõ ràng. */
    private static final class TheBoGoc extends JPanel {
        private final Color vachTren;

        TheBoGoc(BorderLayout layout, Color vachTren) {
            super(layout);
            this.vachTren = vachTren;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            if (w > 4 && h > 4) {
                g.setColor(new Color(16, 42, 24, 14));
                g.fillRoundRect(0, 2, w - 1, h - 2, 14, 14);
                g.setColor(SURFACE);
                g.fillRoundRect(0, 0, w - 1, h - 3, 14, 14);
                if (vachTren != null) {
                    g.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, w - 1, h - 3, 14, 14));
                    g.setColor(vachTren);
                    g.fillRect(0, 0, w - 1, 3);
                    g.setClip(null);
                }
                g.setColor(BORDER);
                g.setStroke(new BasicStroke(1f));
                g.drawRoundRect(0, 0, w - 1, h - 3, 14, 14);
            }
            g.dispose();
            super.paintComponent(g0);
        }
    }

    /** Khối trắng bo góc: tiêu đề nhỏ có vạch nhấn, nội dung và hàng thao tác ở cuối. */
    public static JPanel the(String ten, Component noiDung, Component thaoTac) {
        JPanel p = new TheBoGoc(new BorderLayout(0, 10), null);
        p.setBorder(new EmptyBorder(13, 15, 14, 15));
        if (ten != null && !ten.isEmpty()) {
            JPanel thanhTieuDe = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            thanhTieuDe.setOpaque(false);
            thanhTieuDe.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE6EFE9)),
                            new EmptyBorder(0, 0, 7, 0)));
            JPanel vach =
                    new JPanel() {
                        @Override
                        protected void paintComponent(Graphics g0) {
                            Graphics2D g = (Graphics2D) g0.create();
                            g.setRenderingHint(
                                    RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                            g.setColor(PRIMARY);
                            g.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                            g.dispose();
                        }
                    };
            vach.setOpaque(false);
            vach.setPreferredSize(new Dimension(4, 16));
            JLabel l = new JLabel(ten);
            l.setFont(phong(Font.BOLD, 15));
            l.setForeground(PRIMARY_DARK);
            l.setBorder(new EmptyBorder(0, 8, 0, 0));
            thanhTieuDe.add(vach);
            thanhTieuDe.add(l);
            p.add(thanhTieuDe, BorderLayout.NORTH);
        }
        if (noiDung != null) p.add(noiDung, BorderLayout.CENTER);
        if (thaoTac != null) p.add(thaoTac, BorderLayout.SOUTH);
        return p;
    }

    public static JLabel nhan(String text, int co, boolean dam, Color mau) {
        JLabel l = new JLabel(text);
        l.setFont(phong(dam ? Font.BOLD : Font.PLAIN, co));
        l.setForeground(mau);
        return l;
    }

    public static JPanel soLieu(String ten, JLabel giaTri, String moTa) {
        giaTri.setFont(phong(Font.BOLD, 21));
        giaTri.setForeground(PRIMARY);
        JPanel p = new TheBoGoc(new BorderLayout(0, 4), PRIMARY);
        p.setBorder(new EmptyBorder(12, 14, 12, 14));
        p.add(nhan(ten, 13, true, PRIMARY_DARK), BorderLayout.NORTH);
        p.add(giaTri, BorderLayout.CENTER);
        p.add(nhan(moTa, 11, false, MUTED), BorderLayout.SOUTH);
        p.setPreferredSize(new Dimension(176, 102));
        p.setMinimumSize(new Dimension(136, 96));
        return p;
    }

    public static DefaultTableModel model(String... cot) {
        return new DefaultTableModel(cot, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    public static JPanel doc(Component... thanhPhan) {
        JPanel p = new JPanel();
        p.setLayout(new javax.swing.BoxLayout(p, javax.swing.BoxLayout.Y_AXIS));
        p.setOpaque(false);
        for (int i = 0; i < thanhPhan.length; i++) {
            Component c = thanhPhan[i];
            if (c instanceof JComponent) ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(c);
            if (i < thanhPhan.length - 1) p.add(javax.swing.Box.createVerticalStrut(12));
        }
        return p;
    }

    public static JScrollPane cuon(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));
        sp.setBackground(SURFACE);
        sp.getViewport().setBackground(SURFACE);
        lamDepThanhCuon(sp);
        return sp;
    }

    public static JScrollPane cuonForm(Component form) {
        class NoiDungForm extends JPanel implements javax.swing.Scrollable {
            NoiDungForm() {
                super(new BorderLayout());
                setBackground(SURFACE);
                add(form, BorderLayout.NORTH);
            }

            public Dimension getPreferredScrollableViewportSize() {
                return getPreferredSize();
            }

            public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
                return 24;
            }

            public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
                return 120;
            }

            public boolean getScrollableTracksViewportWidth() {
                return true;
            }

            public boolean getScrollableTracksViewportHeight() {
                return false;
            }
        }
        JScrollPane s = cuon(new NoiDungForm());
        s.setBorder(null);
        s.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return s;
    }

    public static JSplitPane tach(int kieu, Component a, Component b, double tyLe) {
        JSplitPane s = new JSplitPane(kieu, a, b);
        s.setBorder(null);
        s.setBackground(BACKGROUND);
        s.setDividerSize(12);
        s.setResizeWeight(tyLe);
        s.setContinuousLayout(true);
        s.setOneTouchExpandable(true);
        s.addHierarchyListener(
                e -> {
                    if (s.isShowing() && s.getClientProperty("greensmart.chia") == null) {
                        s.putClientProperty("greensmart.chia", Boolean.TRUE);
                        javax.swing.SwingUtilities.invokeLater(() -> s.setDividerLocation(tyLe));
                    }
                });
        return s;
    }

    /** Chỉ trang trí thành phần; dữ liệu vẫn được GUI nạp bằng model.addRow. */
    public static void trangTri(Component c) {
        if (c instanceof JTextComponent && !(c instanceof JTextArea)) {
            JTextComponent t = (JTextComponent) c;
            t.setFont(phong(Font.PLAIN, 14));
            t.setForeground(TEXT);
            t.setCaretColor(PRIMARY);
            t.setSelectionColor(SELECT);
            t.setSelectedTextColor(TEXT);
            t.setBackground(t.isEditable() ? SURFACE : DISABLED);
            Dimension d = t.getPreferredSize();
            t.setPreferredSize(new Dimension(d.width, CAO_O_NHAP));
            t.setMinimumSize(new Dimension(50, CAO_O_NHAP));
            if (t.getClientProperty("greensmart.oinhap") == null) {
                t.putClientProperty("greensmart.oinhap", Boolean.TRUE);
                t.setBorder(
                        BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(BORDER),
                                new EmptyBorder(0, 10, 0, 10)));
                t.addFocusListener(
                        new FocusAdapter() {
                            @Override
                            public void focusGained(FocusEvent e) {
                                if (t.isEditable()) {
                                    t.setBackground(FOCUS_BG);
                                    t.setBorder(
                                            BorderFactory.createCompoundBorder(
                                                    BorderFactory.createLineBorder(PRIMARY, 2),
                                                    new EmptyBorder(0, 9, 0, 9)));
                                } else {
                                    t.setBorder(
                                            BorderFactory.createCompoundBorder(
                                                    BorderFactory.createLineBorder(PRIMARY),
                                                    new EmptyBorder(0, 10, 0, 10)));
                                }
                            }

                            @Override
                            public void focusLost(FocusEvent e) {
                                t.setBackground(t.isEditable() ? SURFACE : DISABLED);
                                t.setBorder(
                                        BorderFactory.createCompoundBorder(
                                                BorderFactory.createLineBorder(BORDER),
                                                new EmptyBorder(0, 10, 0, 10)));
                            }
                        });
                t.addPropertyChangeListener(
                        "editable", e -> t.setBackground(t.isEditable() ? SURFACE : DISABLED));
            }
        } else if (c instanceof JComboBox) {
            JComboBox<?> cb = (JComboBox<?>) c;
            cb.setFont(phong(Font.PLAIN, 14));
            cb.setBackground(SURFACE);
            cb.setForeground(TEXT);
            Dimension d = cb.getPreferredSize();
            cb.setPreferredSize(new Dimension(Math.max(140, d.width), CAO_O_NHAP));
            cb.setMinimumSize(new Dimension(80, CAO_O_NHAP));
        } else if (c instanceof JSpinner) {
            JSpinner sp = (JSpinner) c;
            sp.setFont(phong(Font.PLAIN, 14));
            sp.setPreferredSize(new Dimension(90, CAO_O_NHAP));
        } else if (c instanceof JCheckBox) {
            JCheckBox cb = (JCheckBox) c;
            cb.setOpaque(false);
            cb.setForeground(MUTED);
            cb.setFont(phong(Font.PLAIN, 13));
        } else if (c instanceof JTabbedPane) {
            c.setFont(phong(Font.BOLD, 14));
            c.setBackground(SURFACE);
            c.setForeground(PRIMARY);
        }
        if (c instanceof Container) {
            for (Component x : ((Container) c).getComponents()) trangTri(x);
        }
    }

    /** Ưu tiên ảnh PNG logo nếu có; mặc định vẽ biểu tượng chiếc lá vector Java2D. */
    /** Đọc ảnh logo từ {@code resource/logo_greensmart.png} và thu phóng theo kích thước yêu cầu. */
    public static Image logoImage(int kichThuoc) {
        ImageIcon anh = null;
        File f = new File("resource/logo_greensmart.png");
        if (f.isFile()) {
            anh = new ImageIcon(f.getAbsolutePath());
        }
        if (anh == null || anh.getIconWidth() <= 0) {
            URL u = GiaoDien.class.getResource("/resource/logo_greensmart.png");
            if (u == null) u = GiaoDien.class.getResource("/logo_greensmart.png");
            if (u != null) anh = new ImageIcon(u);
        }
        if (anh != null && anh.getIconWidth() > 0 && anh.getIconHeight() > 0) {
            int w = anh.getIconWidth(), h = anh.getIconHeight();
            double tiLe = Math.min((double) kichThuoc / w, (double) kichThuoc / h);
            return anh.getImage()
                    .getScaledInstance(
                            Math.max(1, (int) Math.round(w * tiLe)),
                            Math.max(1, (int) Math.round(h * tiLe)),
                            Image.SCALE_SMOOTH);
        }
        return null;
    }

    public static Icon logo(int kichThuoc) {
        Image img = logoImage(kichThuoc);
        if (img != null) {
            return new ImageIcon(img);
        }
        return new Icon() {
            public int getIconWidth() {
                return kichThuoc;
            }

            public int getIconHeight() {
                return kichThuoc;
            }

            public void paintIcon(Component c, Graphics g0, int x, int y) {
                Graphics2D g = (Graphics2D) g0.create();
                g.translate(x, y);
                g.scale(kichThuoc / 100.0, kichThuoc / 100.0);
                g.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Path2D la = new Path2D.Double();
                la.moveTo(22, 75);
                la.curveTo(0, 46, 24, 21, 48, 20);
                la.curveTo(67, 19, 81, 14, 89, 5);
                la.curveTo(89, 43, 84, 70, 60, 82);
                la.curveTo(47, 89, 33, 86, 26, 80);
                la.lineTo(15, 94);
                la.quadTo(11, 98, 8, 93);
                la.closePath();
                g.setColor(PRIMARY);
                g.fill(la);
                Path2D gan = new Path2D.Double();
                gan.moveTo(23, 80);
                gan.quadTo(52, 48, 76, 29);
                g.setColor(c.getBackground());
                g.setStroke(new BasicStroke(3.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(gan);
                g.dispose();
            }
        };
    }

    /** FlowLayout vẫn tự xuống dòng; tính lại chiều cao để hàng sau không che lên bảng. */
    private static final class DongTuNgat extends FlowLayout {
        DongTuNgat() {
            super(FlowLayout.LEFT, 8, 5);
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            int rong = target.getWidth();
            Container cha = target.getParent();
            while (rong <= 0 && cha != null) {
                rong = cha.getWidth() - 32;
                cha = cha.getParent();
            }
            if (rong <= 0) return super.preferredLayoutSize(target);
            Insets in = target.getInsets();
            int toiDa = Math.max(100, rong - in.left - in.right - getHgap() * 2);
            int x = 0, h = 0, tong = getVgap() * 2, max = 0;
            for (Component c : target.getComponents()) {
                if (!c.isVisible()) continue;
                Dimension d = c.getPreferredSize();
                if (x > 0 && x + getHgap() + d.width > toiDa) {
                    max = Math.max(max, x);
                    tong += h + getVgap();
                    x = 0;
                    h = 0;
                }
                x += (x == 0 ? 0 : getHgap()) + d.width;
                h = Math.max(h, d.height);
            }
            max = Math.max(max, x);
            return new Dimension(
                    max + in.left + in.right + getHgap() * 2, tong + h + in.top + in.bottom);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension d = preferredLayoutSize(target);
            d.width = 100;
            return d;
        }
    }

    // ===== Phím tắt =====
    public static String tenPhim(KeyStroke ks) {
        String s = "";
        int m = ks.getModifiers();
        if ((m & InputEvent.CTRL_DOWN_MASK) != 0) s += "Ctrl+";
        if ((m & InputEvent.ALT_DOWN_MASK) != 0) s += "Alt+";
        if ((m & InputEvent.SHIFT_DOWN_MASK) != 0) s += "Shift+";
        return s + KeyEvent.getKeyText(ks.getKeyCode());
    }

    /** Gán phím tắt chạy một hành động; chỉ hoạt động khi màn hình đang hiển thị. */
    public static void phimTat(JComponent goc, String phim, Runnable viec) {
        KeyStroke ks = KeyStroke.getKeyStroke(phim);
        if (ks == null) throw new IllegalArgumentException("Phím không hợp lệ: " + phim);
        String ten = "phimtat-" + phim;
        goc.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ks, ten);
        goc.getActionMap()
                .put(
                        ten,
                        new AbstractAction() {
                            @Override
                            public void actionPerformed(ActionEvent e) {
                                if (goc.isShowing()) viec.run();
                            }
                        });
    }

    /** Gán phím tắt bấm một nút (bỏ qua nếu nút đang bị khóa) và ghi gợi ý vào tooltip. */
    public static void phimTat(JComponent goc, String phim, AbstractButton nut) {
        phimTat(
                goc,
                phim,
                () -> {
                    if (nut.isEnabled() && nut.isVisible()) nut.doClick();
                });
        String tenPhim = tenPhim(KeyStroke.getKeyStroke(phim));
        String tipCu = nut.getToolTipText();
        if (tipCu == null || tipCu.trim().isEmpty() || tipCu.equals(nut.getText())) {
            nut.setToolTipText(nut.getText() + " (" + tenPhim + ")");
        } else if (!tipCu.contains("(" + tenPhim + ")")) {
            nut.setToolTipText(tipCu + " (" + tenPhim + ")");
        }
    }

    /** Phím tắt chỉ có hiệu lực khi bảng đang giữ tiêu điểm, ví dụ Delete để bỏ dòng. */
    public static void phimTatBang(JTable bang, String phim, AbstractButton nut) {
        KeyStroke ks = KeyStroke.getKeyStroke(phim);
        if (ks == null) throw new IllegalArgumentException("Phím không hợp lệ: " + phim);
        String ten = "bang-" + phim;
        bang.getInputMap(JComponent.WHEN_FOCUSED).put(ks, ten);
        bang.getActionMap()
                .put(
                        ten,
                        new AbstractAction() {
                            @Override
                            public void actionPerformed(ActionEvent e) {
                                if (nut.isEnabled()) nut.doClick();
                            }
                        });
    }

    /**
     * Bộ phím tắt chuẩn cho màn hình danh mục: Ctrl+N tạo mới, Ctrl+S lưu, Ctrl+D xóa, F5 tải lại,
     * Ctrl+F nhảy vào ô tìm kiếm. Tham số nào không có thì truyền null.
     */
    public static void phimTatChuan(
            JComponent goc,
            AbstractButton moi,
            AbstractButton luu,
            AbstractButton xoa,
            AbstractButton tai,
            JComponent tim) {
        if (moi != null) phimTat(goc, "ctrl N", moi);
        if (luu != null) phimTat(goc, "ctrl S", luu);
        if (xoa != null) phimTat(goc, "ctrl D", xoa);
        if (tai != null) phimTat(goc, "F5", tai);
        if (tim != null) {
            phimTat(goc, "ctrl F", () -> tieuDiem(tim));
            String tipCu = tim.getToolTipText();
            if (tipCu == null || tipCu.trim().isEmpty()) {
                tim.setToolTipText("Tìm kiếm (Ctrl+F)");
            } else if (!tipCu.contains("Ctrl+F")) {
                tim.setToolTipText(tipCu + " (Ctrl+F)");
            }
        }
    }

    public static void tieuDiem(JComponent c) {
        c.requestFocusInWindow();
        if (c instanceof javax.swing.text.JTextComponent)
            ((javax.swing.text.JTextComponent) c).selectAll();
    }

    public static String lietKe(String... dong) {
        return String.join("\n", Arrays.asList(dong));
    }

    /** Icon lịch vector 14x14 dùng cho nút chọn ngày, không phụ thuộc font Unicode. */
    private static Icon taoIconLich() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g0, int x, int y) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color mau = c != null && !c.isEnabled() ? MUTED : PRIMARY_DARK;
                g.setColor(mau);
                g.setStroke(new BasicStroke(1.3f));
                g.drawRoundRect(x + 1, y + 3, 12, 10, 2, 2);
                g.drawLine(x + 1, y + 6, x + 13, y + 6);
                g.drawLine(x + 4, y + 1, x + 4, y + 4);
                g.drawLine(x + 10, y + 1, x + 10, y + 4);
                g.fillRect(x + 3, y + 8, 2, 2);
                g.fillRect(x + 6, y + 8, 2, 2);
                g.fillRect(x + 9, y + 8, 2, 2);
                g.fillRect(x + 3, y + 10, 2, 2);
                g.fillRect(x + 6, y + 10, 2, 2);
                g.dispose();
            }

            @Override
            public int getIconWidth() {
                return 14;
            }

            @Override
            public int getIconHeight() {
                return 14;
            }
        };
    }

    /**
     * Gói một ô nhập ngày {@code JTextField} (dd/MM/yyyy) cùng nút bật lịch chọn nhanh tháng/năm/ngày.
     * Vẫn giữ nguyên {@code txt} để người dùng có thể chọn lịch hoặc gõ tay bình thường.
     */
    public static JPanel oNgay(JTextField txt) {
        return oNgay(txt, false, false, null);
    }

    /**
     * Gói ô nhập ngày với tùy chọn: cho phép xóa trống, chỉ chọn từ hôm nay trở đi, và callback khi
     * ngày thay đổi trên lịch.
     */
    public static JPanel oNgay(
            JTextField txt, boolean choPhepTrong, boolean chiTuHomNay, Runnable onChange) {
        JPanel p = new JPanel(new BorderLayout(4, 0));
        p.setOpaque(false);
        p.add(txt, BorderLayout.CENTER);

        JButton btnLich = new JButton(taoIconLich());
        btnLich.setFocusable(false);
        btnLich.setOpaque(true);
        btnLich.setBackground(SURFACE);
        btnLich.setBorder(BorderFactory.createLineBorder(BORDER));
        btnLich.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLich.setToolTipText("Chọn ngày trên lịch");
        btnLich.setPreferredSize(new Dimension(36, CAO_O_NHAP));
        btnLich.setMinimumSize(new Dimension(36, CAO_O_NHAP));
        btnLich.addMouseListener(
                new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (txt.isEnabled() && txt.isEditable()) {
                            btnLich.setBackground(PRIMARY_SOFT);
                            btnLich.setBorder(BorderFactory.createLineBorder(PRIMARY));
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        btnLich.setBackground(SURFACE);
                        btnLich.setBorder(BorderFactory.createLineBorder(BORDER));
                    }
                });
        btnLich.addActionListener(
                e -> {
                    if (!txt.isEnabled() || !txt.isEditable()) {
                        return;
                    }
                    moLichChonNgay(txt, btnLich, choPhepTrong, chiTuHomNay, onChange);
                });
        p.add(btnLich, BorderLayout.EAST);
        return p;
    }

    private static void moLichChonNgay(
            JTextField txt,
            Component neo,
            boolean choPhepTrong,
            boolean chiTuHomNay,
            Runnable onChange) {
        LocalDate banDau = LocalDate.now();
        String hienTai = txt.getText() == null ? "" : txt.getText().trim();
        if (!hienTai.isEmpty()) {
            try {
                banDau = docNgayVN(hienTai, "Ngày");
            } catch (IllegalArgumentException ignore) {
                banDau = LocalDate.now();
            }
        }
        final LocalDate ngayDangChon = banDau;
        final LocalDate homNay = LocalDate.now();
        final LocalDate[] thangXem = {LocalDate.of(banDau.getYear(), banDau.getMonthValue(), 1)};

        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createLineBorder(BORDER));

        JPanel root = new JPanel(new BorderLayout(0, 6));
        root.setBackground(SURFACE);
        root.setBorder(new EmptyBorder(8, 8, 8, 8));

        JButton btnTruoc = new JButton("<");
        JButton btnSau = new JButton(">");
        btnTruoc.setFocusable(false);
        btnSau.setFocusable(false);
        btnTruoc.setMargin(new Insets(2, 6, 2, 6));
        btnSau.setMargin(new Insets(2, 6, 2, 6));
        btnTruoc.setBackground(SURFACE);
        btnSau.setBackground(SURFACE);

        String[] tenThang = {
            "Tháng 1", "Tháng 2", "Tháng 3", "Tháng 4", "Tháng 5", "Tháng 6",
            "Tháng 7", "Tháng 8", "Tháng 9", "Tháng 10", "Tháng 11", "Tháng 12"
        };
        JComboBox<String> cboThang = new JComboBox<>(tenThang);
        cboThang.setFont(phong(Font.PLAIN, 12));
        cboThang.setSelectedIndex(thangXem[0].getMonthValue() - 1);

        int namMin = Math.min(1950, banDau.getYear() - 5);
        int namMax = Math.max(homNay.getYear() + 10, banDau.getYear() + 5);
        Integer[] dsNam = new Integer[namMax - namMin + 1];
        for (int i = 0; i < dsNam.length; i++) {
            dsNam[i] = Integer.valueOf(namMin + i);
        }
        JComboBox<Integer> cboNam = new JComboBox<>(dsNam);
        cboNam.setFont(phong(Font.PLAIN, 12));
        cboNam.setSelectedItem(Integer.valueOf(thangXem[0].getYear()));

        JPanel thanhTren = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        thanhTren.setOpaque(false);
        thanhTren.add(btnTruoc);
        thanhTren.add(cboThang);
        thanhTren.add(cboNam);
        thanhTren.add(btnSau);

        JPanel luoiNgay = new JPanel(new GridLayout(7, 7, 2, 2));
        luoiNgay.setOpaque(false);

        final boolean[] dangDongBo = {false};
        Runnable veLuoi =
                new Runnable() {
                    @Override
                    public void run() {
                        luoiNgay.removeAll();
                        String[] thu = {"T2", "T3", "T4", "T5", "T6", "T7", "CN"};
                        for (int i = 0; i < thu.length; i++) {
                            JLabel l = new JLabel(thu[i], SwingConstants.CENTER);
                            l.setFont(phong(Font.BOLD, 11));
                            l.setForeground(i == 6 ? ERROR : PRIMARY_DARK);
                            luoiNgay.add(l);
                        }
                        LocalDate dauThang = thangXem[0];
                        int batDau = dauThang.getDayOfWeek().getValue() - 1; // 0 = T2 .. 6 = CN
                        int soNgay = dauThang.lengthOfMonth();
                        for (int i = 0; i < batDau; i++) {
                            luoiNgay.add(new JLabel(""));
                        }
                        for (int d = 1; d <= soNgay; d++) {
                            final LocalDate ngay = dauThang.withDayOfMonth(d);
                            JButton o = new JButton(String.valueOf(d));
                            o.setFocusable(false);
                            o.setMargin(new Insets(2, 2, 2, 2));
                            o.setPreferredSize(new Dimension(32, 26));
                            o.setFont(phong(ngay.equals(ngayDangChon) ? Font.BOLD : Font.PLAIN, 12));
                            boolean biKhoaQuaKhu = chiTuHomNay && ngay.isBefore(homNay);
                            o.setEnabled(!biKhoaQuaKhu);
                            o.setCursor(
                                    Cursor.getPredefinedCursor(
                                            biKhoaQuaKhu
                                                    ? Cursor.DEFAULT_CURSOR
                                                    : Cursor.HAND_CURSOR));
                            if (biKhoaQuaKhu) {
                                o.setBackground(DISABLED);
                                o.setForeground(MUTED);
                                o.setBorder(BorderFactory.createLineBorder(new Color(0xE2E8F0)));
                            } else if (ngay.equals(ngayDangChon)) {
                                o.setBackground(PRIMARY);
                                o.setForeground(Color.WHITE);
                                o.setBorder(BorderFactory.createLineBorder(PRIMARY_DARK));
                            } else if (ngay.equals(homNay)) {
                                o.setBackground(PRIMARY_SOFT);
                                o.setForeground(PRIMARY_DARK);
                                o.setBorder(BorderFactory.createLineBorder(PRIMARY));
                            } else {
                                o.setBackground(SURFACE);
                                o.setForeground(TEXT);
                                o.setBorder(BorderFactory.createLineBorder(new Color(0xE2E8F0)));
                            }
                            o.addActionListener(
                                    ev -> {
                                        txt.setText(ngayVN(ngay));
                                        popup.setVisible(false);
                                        if (onChange != null) onChange.run();
                                    });
                            luoiNgay.add(o);
                        }
                        int conLai = 42 - batDau - soNgay;
                        for (int i = 0; i < conLai; i++) {
                            luoiNgay.add(new JLabel(""));
                        }
                        luoiNgay.revalidate();
                        luoiNgay.repaint();
                    }
                };

        Runnable dongBoCombo =
                () -> {
                    dangDongBo[0] = true;
                    try {
                        cboThang.setSelectedIndex(thangXem[0].getMonthValue() - 1);
                        cboNam.setSelectedItem(Integer.valueOf(thangXem[0].getYear()));
                    } finally {
                        dangDongBo[0] = false;
                    }
                    veLuoi.run();
                };

        btnTruoc.addActionListener(
                ev -> {
                    thangXem[0] = thangXem[0].minusMonths(1);
                    dongBoCombo.run();
                });
        btnSau.addActionListener(
                ev -> {
                    thangXem[0] = thangXem[0].plusMonths(1);
                    dongBoCombo.run();
                });
        cboThang.addActionListener(
                ev -> {
                    if (dangDongBo[0]) return;
                    int th = cboThang.getSelectedIndex() + 1;
                    thangXem[0] = LocalDate.of(thangXem[0].getYear(), th, 1);
                    veLuoi.run();
                });
        cboNam.addActionListener(
                ev -> {
                    if (dangDongBo[0]) return;
                    Integer nam = (Integer) cboNam.getSelectedItem();
                    if (nam != null) {
                        thangXem[0] = LocalDate.of(nam.intValue(), thangXem[0].getMonthValue(), 1);
                        veLuoi.run();
                    }
                });

        JButton btnHomNay = new JButton("Hôm nay (" + ngayVN(homNay) + ")");
        btnHomNay.setFocusable(false);
        btnHomNay.setFont(phong(Font.BOLD, 11));
        btnHomNay.setBackground(PRIMARY_SOFT);
        btnHomNay.setForeground(PRIMARY_DARK);
        btnHomNay.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnHomNay.addActionListener(
                ev -> {
                    txt.setText(ngayVN(homNay));
                    popup.setVisible(false);
                    if (onChange != null) onChange.run();
                });

        JPanel thanhDuoi = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        thanhDuoi.setOpaque(false);
        thanhDuoi.add(btnHomNay);
        if (choPhepTrong) {
            JButton btnXoaTrang = new JButton("Xóa trống");
            btnXoaTrang.setFocusable(false);
            btnXoaTrang.setFont(phong(Font.PLAIN, 11));
            btnXoaTrang.setBackground(SURFACE);
            btnXoaTrang.setForeground(MUTED);
            btnXoaTrang.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btnXoaTrang.addActionListener(
                    ev -> {
                        txt.setText("");
                        popup.setVisible(false);
                        if (onChange != null) onChange.run();
                    });
            thanhDuoi.add(btnXoaTrang);
        }

        veLuoi.run();
        root.add(thanhTren, BorderLayout.NORTH);
        root.add(luoiNgay, BorderLayout.CENTER);
        root.add(thanhDuoi, BorderLayout.SOUTH);
        popup.add(root);
        popup.show(neo, -210, neo.getHeight() + 2);
    }

    private static final String[] CHU_SO_VN = {
        "không", "một", "hai", "ba", "bốn", "năm", "sáu", "bảy", "tám", "chín"
    };

    private static String docBaChuSo(int so, boolean dayDuTram) {
        int tram = so / 100;
        int chuc = (so % 100) / 10;
        int dv = so % 10;
        StringBuilder sb = new StringBuilder();
        if (tram > 0 || dayDuTram) {
            sb.append(CHU_SO_VN[tram]).append(" trăm");
        }
        if (chuc > 1) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(CHU_SO_VN[chuc]).append(" mươi");
            if (dv == 1) sb.append(" mốt");
            else if (dv == 4) sb.append(" bốn");
            else if (dv == 5) sb.append(" lăm");
            else if (dv > 0) sb.append(' ').append(CHU_SO_VN[dv]);
        } else if (chuc == 1) {
            if (sb.length() > 0) sb.append(' ');
            sb.append("mười");
            if (dv == 5) sb.append(" lăm");
            else if (dv > 0) sb.append(' ').append(CHU_SO_VN[dv]);
        } else if (dv > 0) {
            if (sb.length() > 0) sb.append(" linh ");
            sb.append(CHU_SO_VN[dv]);
        }
        return sb.toString();
    }

    /** Đổi số tiền nguyên (VNĐ) thành chữ tiếng Việt chuẩn (VD: 1.050.000 -> "Một triệu không trăm năm mươi nghìn đồng"). */
    public static String docSoTienBangChu(long soTien) {
        if (soTien == 0L) return "Không đồng";
        boolean am = soTien < 0L;
        long conLai = Math.abs(soTien);
        String[] donVi = {"", " nghìn", " triệu", " tỷ", " nghìn tỷ"};
        List<String> nhom = new ArrayList<>();
        int bac = 0;
        while (conLai > 0 && bac < donVi.length) {
            int ba = (int) (conLai % 1000L);
            conLai /= 1000L;
            if (ba > 0) {
                nhom.add(docBaChuSo(ba, conLai > 0) + donVi[bac]);
            }
            bac++;
        }
        Collections.reverse(nhom);
        String ketQua = String.join(" ", nhom).trim();
        if (ketQua.isEmpty()) return "Không đồng";
        String dau = (am ? "Âm " : "") + Character.toUpperCase(ketQua.charAt(0)) + ketQua.substring(1);
        return dau + " đồng";
    }

    /** Bọc ô nhập tiền với dòng chữ màu xám đọc số tiền thành chữ realtime bên dưới. */
    public static JPanel bocONhapTien(JTextField txt) {
        return bocONhapTien(txt, () -> true);
    }

    /** Bọc ô nhập tiền với điều kiện bật/tắt chế độ đọc chữ (ví dụ ô có thể chuyển giữa % và đ). */
    public static JPanel bocONhapTien(
            JTextField txt, java.util.function.BooleanSupplier dangLaTien) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        JLabel lblChu = new JLabel(" ");
        lblChu.setFont(phong(Font.ITALIC, 11));
        lblChu.setForeground(MUTED);
        p.add(txt, BorderLayout.NORTH);
        p.add(lblChu, BorderLayout.CENTER);

        Runnable capNhat =
                () -> {
                    if (dangLaTien != null && !dangLaTien.getAsBoolean()) {
                        lblChu.setText(" ");
                        return;
                    }
                    String raw = txt.getText() == null ? "" : txt.getText().trim();
                    if (raw.isEmpty()) {
                        lblChu.setText(" ");
                        return;
                    }
                    try {
                        double val = InHoaDon.soTien(raw);
                        if (val < 0 || val > 999_999_999_999_999.0) {
                            lblChu.setText(" ");
                        } else {
                            lblChu.setText(docSoTienBangChu(Math.round(val)));
                        }
                    } catch (NumberFormatException ignore) {
                        lblChu.setText(" ");
                    }
                };
        txt.getDocument()
                .addDocumentListener(
                        new javax.swing.event.DocumentListener() {
                            @Override
                            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                                capNhat.run();
                            }

                            @Override
                            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                                capNhat.run();
                            }

                            @Override
                            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                                capNhat.run();
                            }
                        });
        txt.putClientProperty("capNhatDocTien", capNhat);
        capNhat.run();
        return p;
    }

    /** Gắn bộ lọc tự động theo DocumentListener có chống giật (debounce delayMs; 0 = chạy ngay). */
    public static void ganLocTuDong(JTextField txt, int delayMs, Runnable onFilter) {
        if (txt == null || onFilter == null) return;
        javax.swing.Timer timer =
                delayMs > 0
                        ? new javax.swing.Timer(
                                delayMs,
                                ev -> onFilter.run())
                        : null;
        if (timer != null) {
            timer.setRepeats(false);
        }
        Runnable kichHoat =
                () -> {
                    if (timer != null) {
                        timer.restart();
                    } else {
                        onFilter.run();
                    }
                };
        txt.getDocument()
                .addDocumentListener(
                        new javax.swing.event.DocumentListener() {
                            @Override
                            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                                kichHoat.run();
                            }

                            @Override
                            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                                kichHoat.run();
                            }

                            @Override
                            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                                kichHoat.run();
                            }
                        });
    }

    /**
     * Đồng bộ lọc liên động 2 chiều Loại hàng ↔ Thương hiệu từ danh sách cặp {loaiHang, thuongHieu}.
     * Giữ nguyên mục "Tất cả" ở đầu và khôi phục lựa chọn cũ nếu vẫn hợp lệ.
     */
    public static void dongBoLienDongLoaiVaHang(
            List<String[]> capLoaiHang,
            JComboBox<String> cboLoai,
            JComboBox<String> cboHang,
            boolean thayDoiTuLoai) {
        String loaiChon =
                cboLoai.getSelectedItem() == null ? "Tất cả" : cboLoai.getSelectedItem().toString();
        String hangChon =
                cboHang.getSelectedItem() == null ? "Tất cả" : cboHang.getSelectedItem().toString();
        boolean locTheoLoai = !"Tất cả".equals(loaiChon);
        boolean locTheoHang = !"Tất cả".equals(hangChon);

        if (thayDoiTuLoai) {
            List<String> dsHang = new ArrayList<>();
            for (int i = 0; i < capLoaiHang.size(); i++) {
                String[] cap = capLoaiHang.get(i);
                if (cap == null || cap.length < 2) continue;
                String loai = cap[0] == null ? "" : cap[0].trim();
                String hang = cap[1] == null ? "" : cap[1].trim();
                if (hang.isEmpty()) continue;
                if (!locTheoLoai || loaiChon.equals(loai)) {
                    if (!dsHang.contains(hang)) dsHang.add(hang);
                }
            }
            Collections.sort(dsHang, String.CASE_INSENSITIVE_ORDER);
            cboHang.removeAllItems();
            cboHang.addItem("Tất cả");
            for (String h : dsHang) cboHang.addItem(h);
            if (locTheoHang && dsHang.contains(hangChon)) {
                cboHang.setSelectedItem(hangChon);
            } else {
                cboHang.setSelectedIndex(0);
            }
        } else {
            List<String> dsLoai = new ArrayList<>();
            for (int i = 0; i < capLoaiHang.size(); i++) {
                String[] cap = capLoaiHang.get(i);
                if (cap == null || cap.length < 2) continue;
                String loai = cap[0] == null ? "" : cap[0].trim();
                String hang = cap[1] == null ? "" : cap[1].trim();
                if (loai.isEmpty()) continue;
                if (!locTheoHang || hangChon.equals(hang)) {
                    if (!dsLoai.contains(loai)) dsLoai.add(loai);
                }
            }
            Collections.sort(dsLoai, String.CASE_INSENSITIVE_ORDER);
            cboLoai.removeAllItems();
            cboLoai.addItem("Tất cả");
            for (String l : dsLoai) cboLoai.addItem(l);
            if (locTheoLoai && dsLoai.contains(loaiChon)) {
                cboLoai.setSelectedItem(loaiChon);
            } else {
                cboLoai.setSelectedIndex(0);
            }
        }
    }

    /**
     * Chuẩn hóa chuỗi đọc từ máy quét mã vạch 1D USB HID (ví dụ Zebex Z-3100):
     * loại bỏ ký tự điều khiển ẩn (\r, \n, \t), bỏ dấu tiếng Việt phát sinh nếu Unikey Telex/VNI
     * đang bật, giữ nguyên các ký tự ASCII hợp lệ của Mã vạch / Serial / Mã hóa đơn.
     */
    public static String chuanHoaMaQuet(String raw) {
        if (raw == null) return "";
        String sach =
                Normalizer.normalize(raw, Normalizer.Form.NFD)
                        .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                        .replace('đ', 'd')
                        .replace('Đ', 'D')
                        .replaceAll("[\\p{Cntrl}]+", "")
                        .trim();
        return sach;
    }

    /**
     * Gắn cấu hình tương thích máy quét 1D (Zebex Z-3100 USB HID keyboard-wedge) cho ô nhập mã:
     * tắt bộ gõ IME trên ô chuyên quét để tránh Unikey làm sai mã Serial/Barcode, đồng thời chống
     * quét đúp cùng một mã trong vòng 700ms.
     */
    public static void ganBoQuet1D(JTextField txt, boolean tatIME, Runnable onScan) {
        if (txt == null) return;
        if (tatIME) {
            txt.enableInputMethods(false);
        }
        if (onScan == null) return;
        final String[] maGanNhat = {""};
        final long[] mocGanNhat = {0L};
        txt.addActionListener(
                ev -> {
                    String ma = tatIME ? chuanHoaMaQuet(txt.getText()) : txt.getText().trim();
                    if (tatIME && !ma.equals(txt.getText())) {
                        txt.setText(ma);
                    }
                    long bayGio = System.currentTimeMillis();
                    if (!ma.isEmpty()
                            && ma.equalsIgnoreCase(maGanNhat[0])
                            && (bayGio - mocGanNhat[0]) < 700L) {
                        return;
                    }
                    maGanNhat[0] = ma;
                    mocGanNhat[0] = bayGio;
                    onScan.run();
                });
    }

    /** Số dòng mặc định mỗi trang trên các bảng dữ liệu lớn để tránh tải tràn bộ nhớ / đơ UI. */
    public static final int SO_DONG_MOI_TRANG = 20;

    /**
     * Thanh phân trang gọn nhẹ dùng chung cho các JTable danh sách lớn (mặc định 20 dòng/trang).
     */
    public static final class ThanhPhanTrang extends JPanel {
        private final int kichThuocTrang;
        private final Runnable khiDoiTrang;
        private final JButton btnDau = taoNutTrang("«", "Trang đầu");
        private final JButton btnTruoc = taoNutTrang("‹ Trước", "Trang trước");
        private final JLabel lblTrang = nhan("Trang 1 / 1 (0 dòng)", 12, true, PRIMARY_DARK);
        private final JButton btnSau = taoNutTrang("Sau ›", "Trang kế tiếp");
        private final JButton btnCuoi = taoNutTrang("»", "Trang cuối");
        private int trangHienTai = 1;
        private int tongTrang = 1;
        private int tongDong = 0;

        public ThanhPhanTrang(Runnable khiDoiTrang) {
            this(SO_DONG_MOI_TRANG, khiDoiTrang);
        }

        public ThanhPhanTrang(int kichThuocTrang, Runnable khiDoiTrang) {
            super(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            this.kichThuocTrang = Math.max(1, kichThuocTrang);
            this.khiDoiTrang = khiDoiTrang;
            setOpaque(false);

            lblTrang.setBorder(new EmptyBorder(0, 6, 0, 6));
            add(btnDau);
            add(btnTruoc);
            add(lblTrang);
            add(btnSau);
            add(btnCuoi);

            btnDau.addActionListener(e -> chuyenTrang(1));
            btnTruoc.addActionListener(e -> chuyenTrang(trangHienTai - 1));
            btnSau.addActionListener(e -> chuyenTrang(trangHienTai + 1));
            btnCuoi.addActionListener(e -> chuyenTrang(tongTrang));
            capNhatTrangThaiNut();
        }

        private static JButton taoNutTrang(String text, String tip) {
            NutBo b = new NutBo(text, PHU, null);
            b.setFont(phong(Font.BOLD, 12));
            b.setToolTipText(tip);
            b.setBorder(new EmptyBorder(4, 10, 4, 10));
            int rongChu = b.getFontMetrics(b.getFont()).stringWidth(text == null ? "" : text);
            b.setPreferredSize(new Dimension(Math.max(32, rongChu + 20), 30));
            return b;
        }

        private void chuyenTrang(int trangMoi) {
            int dich = Math.max(1, Math.min(tongTrang, trangMoi));
            if (dich == trangHienTai) return;
            trangHienTai = dich;
            if (khiDoiTrang != null) {
                khiDoiTrang.run();
            }
        }

        public void veTrangDau() {
            this.trangHienTai = 1;
        }

        public void chuyenDenTrangChuaChiSo(int chiSo) {
            if (chiSo < 0) return;
            this.trangHienTai = (chiSo / kichThuocTrang) + 1;
        }

        public int getTongDong() {
            return tongDong;
        }

        public int getTrangHienTai() {
            return trangHienTai;
        }

        public int getTongTrang() {
            return tongTrang;
        }

        public <T> List<T> layTrangHienTai(List<T> toanBo) {
            List<T> ketQua = new ArrayList<>();
            this.tongDong = toanBo == null ? 0 : toanBo.size();
            this.tongTrang = Math.max(1, (this.tongDong + kichThuocTrang - 1) / kichThuocTrang);
            if (this.trangHienTai > this.tongTrang) {
                this.trangHienTai = this.tongTrang;
            }
            if (this.trangHienTai < 1) {
                this.trangHienTai = 1;
            }
            if (this.tongDong == 0) {
                lblTrang.setText("Trang 1 / 1 (0 dòng)");
                capNhatTrangThaiNut();
                return ketQua;
            }
            int batDau = (this.trangHienTai - 1) * kichThuocTrang;
            int ketThuc = Math.min(this.tongDong, batDau + kichThuocTrang);
            for (int i = batDau; i < ketThuc; i++) {
                ketQua.add(toanBo.get(i));
            }
            lblTrang.setText(
                    "Trang "
                            + this.trangHienTai
                            + " / "
                            + this.tongTrang
                            + "  ("
                            + (batDau + 1)
                            + "–"
                            + ketThuc
                            + " / "
                            + this.tongDong
                            + " dòng)");
            capNhatTrangThaiNut();
            return ketQua;
        }

        private void capNhatTrangThaiNut() {
            btnDau.setEnabled(trangHienTai > 1);
            btnTruoc.setEnabled(trangHienTai > 1);
            btnSau.setEnabled(trangHienTai < tongTrang);
            btnCuoi.setEnabled(trangHienTai < tongTrang);
        }
    }

    private GiaoDien() {}
}

package aplikasiperpustakaan;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.NumberFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class AplikasiPerpustakaan extends JFrame {

    // --- Palet Warna Sapphire Premium ---
    private static final Color SAPPHIRE_DARK = new Color(15, 41, 66);
    private static final Color SAPPHIRE_PRIMARY = new Color(23, 78, 128);
    private static final Color SAPPHIRE_ACCENT = new Color(37, 117, 186);
    private static final Color BG_LIGHT = new Color(244, 247, 250);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color BORDER_SOFT = new Color(210, 220, 230);
    private static final Color TEXT_DARK = new Color(25, 35, 45);
    private static final Color TEXT_MUTED = new Color(100, 115, 130);
    private static final long TARIF_DENDA_PER_HARI = 2000L;

    private final CardLayout rootLayout = new CardLayout();
    private final JPanel rootPanel = new JPanel(rootLayout);

    // --- Komponen Login Admin ---
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    // --- Komponen Daftar Hadir Terpisah ---
    private JTextField txtHadirNim;
    private JLabel lblHadirStatus;

    // --- Komponen Buka Dashboard Privat Anggota Terpisah ---
    private JTextField txtVisitorNim;
    private JButton btnSubmitVisitor;
    private JLabel lblVisitorGateStatus;
    private JLabel lblDashboardMemberHeader;
    private JLabel lblStatusBelumKembali;
    private DefaultTableModel modelVisitorKatalog;
    private DefaultTableModel modelVisitorKunjungan;
    private DefaultTableModel modelVisitorPinjaman;
    private DefaultTableModel modelVisitorPengembalian;
    private JLabel lblVisitorTotalDenda;
    private String nimPortalAktif = null;

    // --- Tab 1: Katalog Buku ---
    private JTextField txtKodeBuku, txtJudulBuku, txtIsbnBuku, txtPengarangBuku, txtPenerbitBuku, txtTahunBuku, txtStokBuku;
    private JTextField txtCariBuku;
    private DefaultTableModel modelBuku;

    // --- Tab 2: Data Anggota ---
    private JTextField txtNimAnggota, txtNamaAnggota, txtProdiAnggota, txtFakultasAnggota;
    private JTextField txtCariAnggota;
    private DefaultTableModel modelAnggota;

    // --- Tab 3: Sirkulasi Peminjaman ---
    private JTextField txtPinjamNim, txtPinjamNamaPreview, txtPinjamKodeBuku, txtPinjamJudulPreview, txtPinjamIsbnPreview;
    private JTextField txtPinjamJumlah, txtPinjamNoHp, txtPinjamTglPinjam, txtPinjamTglTempo;
    private JTextArea txtStrukPreview;
    private String lastStrukText = "";
    private String lastStrukFileName = "";
    private String lastNoHpPinjam = "";

    // --- Tab 4: Log Pengembalian ---
    private DefaultTableModel modelPinjamanAktif;
    private JTextField txtKembaliIdPinjam, txtKembaliNim, txtKembaliNamaPreview, txtKembaliKodeBuku, txtKembaliJudulPreview, txtKembaliTglPinjam, txtKembaliTglTempo, txtKembaliTglKembali;
    private JLabel lblEstimasiDenda;

    // --- Tab 5: Laporan Rekap Bulanan ---
    private JComboBox<String> cmbBulan;
    private JTextField txtTahunRekap;
    private JLabel lblTotalKasDenda;
    private DefaultTableModel modelRekapPeminjaman;
    private DefaultTableModel modelRekapPengembalian;
    private DefaultTableModel modelRekapKunjungan;

    public AplikasiPerpustakaan() {
        applyGlobalUiScale(19f);
        setTitle("SIPERPUS v3.3 — Sistem Informasi Perpustakaan (MySQL)");
        setSize(1480, 900);
        setMinimumSize(new Dimension(1280, 800));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
        refreshAllTables();
    }

    private void initUI() {
        rootPanel.add(buildLandingPanel(), "LANDING");
        rootPanel.add(buildLoginAdminPanel(), "LOGIN_ADMIN");
        rootPanel.add(buildDaftarHadirPanel(), "DAFTAR_HADIR");
        rootPanel.add(buildPortalMandiriPanel(), "PORTAL_MANDIRI");
        rootPanel.add(buildMemberPrivateDashboardPanel(), "MEMBER_DASHBOARD");
        rootPanel.add(buildAdminDashboardPanel(), "ADMIN_DASHBOARD");

        add(rootPanel);
        rootLayout.show(rootPanel, "LANDING");
    }

    // =========================================================================
    // 0. HALAMAN AWAL (PILIH MODE TERPISAH: DAFTAR HADIR / BUKA DASHBOARD / ADMIN)
    // =========================================================================
    private JPanel buildLandingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_LIGHT);

        panel.add(buildHeaderBanner("SIPERPUS v3.3 — SAPPHIRE EDITION",
                "Sistem Informasi Perpustakaan Terintegrasi Database MySQL (db_siperpus)"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(BG_LIGHT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        JPanel cardHadir = createCardPanel();
        cardHadir.setLayout(new BorderLayout(10, 10));
        cardHadir.setPreferredSize(new Dimension(430, 340));
        JLabel lblHTitle = new JLabel("Daftar Hadir Kunjungan", SwingConstants.CENTER);
        lblHTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblHTitle.setForeground(SAPPHIRE_PRIMARY);
        JLabel lblHDesc = new JLabel("<html><center>Khusus daftar hadir kunjungan harian.<br>Masukkan NIM sebelum masuk ke perpustakaan<br>agar tercatat di Riwayat Kunjungan.</center></html>", SwingConstants.CENTER);
        lblHDesc.setForeground(TEXT_MUTED);
        lblHDesc.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        JButton btnBukaHadir = createPrimaryButton("Daftar Hadir");
        btnBukaHadir.addActionListener(e -> {
            resetDaftarHadir();
            rootLayout.show(rootPanel, "DAFTAR_HADIR");
        });
        cardHadir.add(lblHTitle, BorderLayout.NORTH);
        cardHadir.add(lblHDesc, BorderLayout.CENTER);
        cardHadir.add(btnBukaHadir, BorderLayout.SOUTH);

        JPanel cardMandiri = createCardPanel();
        cardMandiri.setLayout(new BorderLayout(10, 10));
        cardMandiri.setPreferredSize(new Dimension(430, 340));
        JLabel lblMTitle = new JLabel("Dashboard Anggota", SwingConstants.CENTER);
        lblMTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblMTitle.setForeground(SAPPHIRE_ACCENT);
        JLabel lblMDesc = new JLabel("<html><center>Khusus lihat dashboard privat Anda.<br>Cek riwayat kunjungan, pinjaman, denda,<br>dan katalog buku tanpa absen ulang.</center></html>", SwingConstants.CENTER);
        lblMDesc.setForeground(TEXT_MUTED);
        lblMDesc.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        JButton btnBukaMandiri = createPrimaryButton("Buka Dashboard");
        btnBukaMandiri.addActionListener(e -> {
            resetBukaDashboard();
            rootLayout.show(rootPanel, "PORTAL_MANDIRI");
        });
        cardMandiri.add(lblMTitle, BorderLayout.NORTH);
        cardMandiri.add(lblMDesc, BorderLayout.CENTER);
        cardMandiri.add(btnBukaMandiri, BorderLayout.SOUTH);

        JPanel cardAdmin = createCardPanel();
        cardAdmin.setLayout(new BorderLayout(10, 10));
        cardAdmin.setPreferredSize(new Dimension(430, 340));
        JLabel lblATitle = new JLabel("Dashboard Petugas / Admin", SwingConstants.CENTER);
        lblATitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblATitle.setForeground(SAPPHIRE_DARK);
        JLabel lblADesc = new JLabel("<html><center>Kelola katalog buku, registrasi anggota,<br>sirkulasi peminjaman, pengembalian &amp; laporan.</center></html>", SwingConstants.CENTER);
        lblADesc.setForeground(TEXT_MUTED);
        lblADesc.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        JButton btnBukaAdmin = createPrimaryButton("Login Admin");
        btnBukaAdmin.addActionListener(e -> rootLayout.show(rootPanel, "LOGIN_ADMIN"));
        cardAdmin.add(lblATitle, BorderLayout.NORTH);
        cardAdmin.add(lblADesc, BorderLayout.CENTER);
        cardAdmin.add(btnBukaAdmin, BorderLayout.SOUTH);

        gbc.gridx = 0;
        center.add(cardHadir, gbc);
        gbc.gridx = 1;
        center.add(cardMandiri, gbc);
        gbc.gridx = 2;
        center.add(cardAdmin, gbc);

        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // 1. LOGIN ADMIN (btnLogin -> tabel admin)
    // =========================================================================
    private JPanel buildLoginAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_LIGHT);
        panel.add(buildHeaderBanner("Login Petugas / Admin", "Autentikasi menggunakan tabel admin pada db_siperpus"), BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG_LIGHT);

        JPanel card = createCardPanel();
        card.setLayout(new GridLayout(6, 1, 8, 8));
        card.setPreferredSize(new Dimension(560, 500));

        JLabel lblTitle = new JLabel("Masuk Akun Admin", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(SAPPHIRE_DARK);

        txtUsername = new JTextField();
        txtPassword = new JPasswordField();

        btnLogin = createPrimaryButton("Login");
        btnLogin.addActionListener(e -> prosesLoginAdmin());
        txtPassword.addActionListener(e -> prosesLoginAdmin());

        JButton btnKembali = createSecondaryButton("Kembali ke Menu Utama");
        btnKembali.addActionListener(e -> rootLayout.show(rootPanel, "LANDING"));

        card.add(lblTitle);
        card.add(createLabeledField("Username", txtUsername));
        card.add(createLabeledField("Password", txtPassword));
        card.add(new JLabel(""));
        card.add(btnLogin);
        card.add(btnKembali);

        wrapper.add(card);
        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    private void prosesLoginAdmin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "SELECT id_admin, username FROM admin WHERE username = ? AND password = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (conn == null) return;
            ps.setString(1, user);
            ps.setString(2, pass);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    txtUsername.setText("");
                    txtPassword.setText("");
                    refreshAllTables();
                    rootLayout.show(rootPanel, "ADMIN_DASHBOARD");
                } else {
                    JOptionPane.showMessageDialog(this, "Username atau password salah!", "Login Gagal", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Kesalahan query login:\n" + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // 2A-1. LAYAR TERPISAH: DAFTAR HADIR KUNJUNGAN HARI INI SAJA
    // =========================================================================
    private JPanel buildDaftarHadirPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_LIGHT);

        panel.add(buildHeaderBanner(
                "Daftar Hadir Kunjungan Perpustakaan",
                "Khusus mencatat kehadiran hari ini sebelum masuk ke perpustakaan (tidak membuka dashboard)"
        ), BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG_LIGHT);

        JPanel card = createCardPanel();
        card.setLayout(new GridLayout(6, 1, 8, 8));
        card.setPreferredSize(new Dimension(620, 520));

        JLabel lblTitle = new JLabel("Form Daftar Hadir Hari Ini", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(SAPPHIRE_DARK);

        JLabel lblSub = new JLabel("<html><center>Masukkan NIM Anda sebelum masuk ke perpustakaan.<br>Kehadiran akan disimpan ke database dan muncul di Riwayat Kunjungan.</center></html>", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblSub.setForeground(TEXT_MUTED);

        txtHadirNim = new JTextField();
        txtHadirNim.setFont(new Font("Segoe UI", Font.PLAIN, 20));

        lblHadirStatus = new JLabel("Tanggal hari ini: " + LocalDate.now() + " — Silakan isi NIM.", SwingConstants.CENTER);
        lblHadirStatus.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblHadirStatus.setForeground(SAPPHIRE_PRIMARY);

        JButton btnCatatHadir = createPrimaryButton("Simpan Daftar Hadir Hari Ini");
        btnCatatHadir.addActionListener(e -> prosesDaftarHadirSaja());
        txtHadirNim.addActionListener(e -> prosesDaftarHadirSaja());

        JButton btnKembali = createSecondaryButton("← Kembali ke Menu Utama");
        btnKembali.addActionListener(e -> {
            resetDaftarHadir();
            rootLayout.show(rootPanel, "LANDING");
        });

        card.add(lblTitle);
        card.add(lblSub);
        card.add(createLabeledField("NIM Anggota", txtHadirNim));
        card.add(lblHadirStatus);
        card.add(btnCatatHadir);
        card.add(btnKembali);

        wrapper.add(card);
        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    private void resetDaftarHadir() {
        if (txtHadirNim != null) txtHadirNim.setText("");
        if (lblHadirStatus != null) {
            lblHadirStatus.setForeground(SAPPHIRE_PRIMARY);
            lblHadirStatus.setText("Tanggal hari ini: " + LocalDate.now() + " — Silakan isi NIM.");
        }
    }

    private void prosesDaftarHadirSaja() {
        String nimInput = txtHadirNim.getText().trim();
        if (nimInput.isEmpty()) {
            lblHadirStatus.setForeground(new Color(180, 35, 24));
            lblHadirStatus.setText("NIM tidak boleh kosong!");
            JOptionPane.showMessageDialog(this, "NIM tidak boleh kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sqlCekAnggota = "SELECT nim, nama FROM anggota WHERE nim = ?";
        String sqlInsertPengunjung = "INSERT INTO pengunjung (nim, nama, tanggal_kunjungan) VALUES (?, ?, ?)";

        try (Connection conn = KoneksiDB.getConnection()) {
            if (conn == null) return;

            String namaAnggota;
            try (PreparedStatement psCek = conn.prepareStatement(sqlCekAnggota)) {
                psCek.setString(1, nimInput);
                try (ResultSet rs = psCek.executeQuery()) {
                    if (!rs.next()) {
                        lblHadirStatus.setForeground(new Color(180, 35, 24));
                        lblHadirStatus.setText("NIM '" + nimInput + "' tidak terdaftar!");
                        JOptionPane.showMessageDialog(
                                this,
                                "NIM '" + nimInput + "' tidak terdaftar pada tabel anggota!",
                                "NIM Tidak Ditemukan",
                                JOptionPane.WARNING_MESSAGE
                        );
                        return;
                    }
                    namaAnggota = rs.getString("nama");
                }
            }

            LocalDate hariIni = LocalDate.now();
            try (PreparedStatement psLog = conn.prepareStatement(sqlInsertPengunjung)) {
                psLog.setString(1, nimInput);
                psLog.setString(2, namaAnggota);
                psLog.setDate(3, Date.valueOf(hariIni));
                psLog.executeUpdate();
            }

            lblHadirStatus.setForeground(SAPPHIRE_PRIMARY);
            lblHadirStatus.setText("Daftar hadir berhasil: " + namaAnggota + " (" + nimInput + ") pada " + hariIni);
            txtHadirNim.setText("");

            JOptionPane.showMessageDialog(
                    this,
                    "Daftar hadir berhasil dicatat!\n" +
                    "NIM: " + nimInput + "\n" +
                    "Nama: " + namaAnggota + "\n" +
                    "Tanggal: " + hariIni + "\n\n" +
                    "Data sudah masuk ke Riwayat Kunjungan.",
                    "Daftar Hadir Tersimpan",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan daftar hadir:\n" + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // 2A-2. LAYAR TERPISAH: BUKA DASHBOARD PRIVAT ANGGOTA SAJA
    // =========================================================================
    private JPanel buildPortalMandiriPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_LIGHT);

        panel.add(buildHeaderBanner(
                "Buka Dashboard Privat Anggota",
                "Khusus melihat dashboard privat Anda (Riwayat Kunjungan, Pinjaman, Pengembalian, Denda & Katalog)"
        ), BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG_LIGHT);

        JPanel card = createCardPanel();
        card.setLayout(new GridLayout(6, 1, 8, 8));
        card.setPreferredSize(new Dimension(620, 520));

        JLabel lblTitle = new JLabel("Masuk Dashboard Anggota", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(SAPPHIRE_DARK);

        JLabel lblSub = new JLabel("<html><center>Masukkan NIM terdaftar untuk membuka dashboard privat Anda.<br>Menu ini khusus melihat data Anda tanpa mencatat absen baru.</center></html>", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblSub.setForeground(TEXT_MUTED);

        txtVisitorNim = new JTextField();
        txtVisitorNim.setFont(new Font("Segoe UI", Font.PLAIN, 20));

        lblVisitorGateStatus = new JLabel("Silakan masukkan NIM Anda untuk membuka dashboard.", SwingConstants.CENTER);
        lblVisitorGateStatus.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblVisitorGateStatus.setForeground(SAPPHIRE_PRIMARY);

        btnSubmitVisitor = createPrimaryButton("Buka Dashboard Privat");
        btnSubmitVisitor.addActionListener(e -> prosesPortalMandiri());
        txtVisitorNim.addActionListener(e -> prosesPortalMandiri());

        JButton btnKembali = createSecondaryButton("← Kembali ke Menu Utama");
        btnKembali.addActionListener(e -> {
            resetBukaDashboard();
            rootLayout.show(rootPanel, "LANDING");
        });

        card.add(lblTitle);
        card.add(lblSub);
        card.add(createLabeledField("NIM Anggota", txtVisitorNim));
        card.add(lblVisitorGateStatus);
        card.add(btnSubmitVisitor);
        card.add(btnKembali);

        wrapper.add(card);
        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // 2B. DASHBOARD PRIVAT ANGGOTA (TERPISAH — MUNCUL SETELAH NIM VALID)
    // =========================================================================
    private JPanel buildMemberPrivateDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_LIGHT);

        JPanel top = new JPanel(new BorderLayout());
        top.add(buildHeaderBanner(
                "Dashboard Privat Anggota — SIPERPUS v3.3",
                "Data privat khusus NIM aktif (Riwayat Kunjungan, Pinjaman, Pengembalian, Denda & Katalog)"
        ), BorderLayout.CENTER);

        JPanel pRightBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        pRightBtn.setBackground(SAPPHIRE_DARK);

        JButton btnGantiNim = createSecondaryButton("Ganti NIM / Keluar");
        btnGantiNim.addActionListener(e -> {
            resetBukaDashboard();
            rootLayout.show(rootPanel, "PORTAL_MANDIRI");
        });

        JButton btnMenuUtama = createSecondaryButton("Menu Utama");
        btnMenuUtama.addActionListener(e -> {
            resetBukaDashboard();
            rootLayout.show(rootPanel, "LANDING");
        });

        pRightBtn.add(btnGantiNim);
        pRightBtn.add(btnMenuUtama);
        top.add(pRightBtn, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBackground(BG_LIGHT);
        content.setBorder(new EmptyBorder(8, 12, 12, 12));

        JPanel infoCard = createCardPanel();
        infoCard.setLayout(new GridLayout(2, 1, 4, 4));
        lblDashboardMemberHeader = new JLabel("Anggota Aktif: -");
        lblDashboardMemberHeader.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblDashboardMemberHeader.setForeground(SAPPHIRE_DARK);

        lblStatusBelumKembali = new JLabel("Status Pengembalian: -");
        lblStatusBelumKembali.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblStatusBelumKembali.setForeground(SAPPHIRE_PRIMARY);

        infoCard.add(lblDashboardMemberHeader);
        infoCard.add(lblStatusBelumKembali);
        content.add(infoCard, BorderLayout.NORTH);

        modelVisitorKunjungan = new DefaultTableModel(
                new String[]{"Tanggal Kunjungan", "Bulan", "Tahun"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tblVKunjungan = new JTable(modelVisitorKunjungan);
        styleTable(tblVKunjungan);

        modelVisitorPinjaman = new DefaultTableModel(
                new String[]{"ID Pinjam", "Kode Buku", "Judul Buku", "Tgl Pinjam", "Jatuh Tempo", "Status Pinjam", "Estimasi/Denda (Rp)"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tblVPinjaman = new JTable(modelVisitorPinjaman);
        styleTable(tblVPinjaman);

        modelVisitorPengembalian = new DefaultTableModel(
                new String[]{"ID Kembali", "ID Pinjam", "Judul Buku", "Tgl Kembali", "Terlambat", "Status", "Denda (Rp)"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tblVPengembalian = new JTable(modelVisitorPengembalian);
        styleTable(tblVPengembalian);

        modelVisitorKatalog = new DefaultTableModel(
                new String[]{"Kode Buku", "Judul", "ISBN", "Pengarang", "Stok Tersedia"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tblVKatalog = new JTable(modelVisitorKatalog);
        styleTable(tblVKatalog);

        JTabbedPane privatTabs = new JTabbedPane();
        privatTabs.setFont(new Font("Segoe UI", Font.BOLD, 17));

        JPanel pKunjungan = new JPanel(new BorderLayout(6, 6));
        pKunjungan.setBackground(CARD_WHITE);
        pKunjungan.setBorder(new EmptyBorder(8, 8, 8, 8));
        pKunjungan.add(createSectionTitle("Riwayat Kunjungan Privat (Tanggal, Bulan, Tahun)"), BorderLayout.NORTH);
        pKunjungan.add(new JScrollPane(tblVKunjungan), BorderLayout.CENTER);
        privatTabs.addTab("Riwayat Kunjungan", pKunjungan);

        JPanel pPinjaman = new JPanel(new BorderLayout(6, 6));
        pPinjaman.setBackground(CARD_WHITE);
        pPinjaman.setBorder(new EmptyBorder(8, 8, 8, 8));
        pPinjaman.add(createSectionTitle("Riwayat Peminjaman & Status Belum Dikembalikan"), BorderLayout.NORTH);
        pPinjaman.add(new JScrollPane(tblVPinjaman), BorderLayout.CENTER);
        privatTabs.addTab("Riwayat Pinjaman", pPinjaman);

        JPanel pPengembalian = new JPanel(new BorderLayout(6, 6));
        pPengembalian.setBackground(CARD_WHITE);
        pPengembalian.setBorder(new EmptyBorder(8, 8, 8, 8));
        pPengembalian.add(createSectionTitle("Riwayat Pengembalian & Riwayat Denda Privat"), BorderLayout.NORTH);
        pPengembalian.add(new JScrollPane(tblVPengembalian), BorderLayout.CENTER);
        privatTabs.addTab("Riwayat Pengembalian & Denda", pPengembalian);

        JPanel pPrivatWrapper = createCardPanel();
        pPrivatWrapper.setLayout(new BorderLayout(6, 6));
        pPrivatWrapper.add(privatTabs, BorderLayout.CENTER);

        lblVisitorTotalDenda = new JLabel("Total Denda Privat: Rp 0");
        lblVisitorTotalDenda.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblVisitorTotalDenda.setForeground(new Color(180, 35, 24));
        pPrivatWrapper.add(lblVisitorTotalDenda, BorderLayout.SOUTH);

        JPanel pKatalog = createCardPanel();
        pKatalog.setLayout(new BorderLayout(6, 6));
        pKatalog.add(createSectionTitle("Katalog Buku Tersedia"), BorderLayout.NORTH);
        pKatalog.add(new JScrollPane(tblVKatalog), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, pPrivatWrapper, pKatalog);
        split.setResizeWeight(0.60);
        split.setBorder(null);
        content.add(split, BorderLayout.CENTER);

        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    private void resetBukaDashboard() {
        nimPortalAktif = null;
        if (txtVisitorNim != null) txtVisitorNim.setText("");
        if (lblVisitorGateStatus != null) {
            lblVisitorGateStatus.setForeground(SAPPHIRE_PRIMARY);
            lblVisitorGateStatus.setText("Silakan masukkan NIM Anda untuk membuka dashboard.");
        }
        if (lblDashboardMemberHeader != null) lblDashboardMemberHeader.setText("Anggota Aktif: -");
        if (lblStatusBelumKembali != null) lblStatusBelumKembali.setText("Status Pengembalian: -");
        if (modelVisitorKunjungan != null) modelVisitorKunjungan.setRowCount(0);
        if (modelVisitorPinjaman != null) modelVisitorPinjaman.setRowCount(0);
        if (modelVisitorPengembalian != null) modelVisitorPengembalian.setRowCount(0);
        if (modelVisitorKatalog != null) modelVisitorKatalog.setRowCount(0);
        if (lblVisitorTotalDenda != null) lblVisitorTotalDenda.setText("Total Denda Privat: Rp 0");
    }

    private void loadVisitorKatalog() {
        if (nimPortalAktif == null) return;
        modelVisitorKatalog.setRowCount(0);
        String sql = "SELECT kode_buku, judul, isbn, pengarang, stok FROM buku ORDER BY kode_buku ASC";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (conn == null) return;
            while (rs.next()) {
                modelVisitorKatalog.addRow(new Object[]{
                    rs.getString("kode_buku"),
                    rs.getString("judul"),
                    rs.getString("isbn"),
                    rs.getString("pengarang"),
                    rs.getInt("stok")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat katalog:\n" + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void prosesPortalMandiri() {
        String nimInput = txtVisitorNim.getText().trim();
        if (nimInput.isEmpty()) {
            lblVisitorGateStatus.setForeground(new Color(180, 35, 24));
            lblVisitorGateStatus.setText("NIM tidak boleh kosong!");
            JOptionPane.showMessageDialog(this, "NIM tidak boleh kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sqlCekAnggota = "SELECT nim, nama, prodi, fakultas FROM anggota WHERE nim = ?";
        String sqlKunjunganPrivat =
                "SELECT tanggal_kunjungan " +
                "FROM pengunjung " +
                "WHERE nim = ? " +
                "ORDER BY tanggal_kunjungan DESC";
        String sqlPinjamanPrivat =
                "SELECT p.id_peminjaman, p.kode_buku, b.judul, p.jumlah, p.tgl_pinjam, p.tgl_jatuh_tempo, " +
                "       p.status_pinjam, COALESCE(pg.denda, 0) AS denda_tercatat " +
                "FROM peminjaman p " +
                "JOIN buku b ON p.kode_buku = b.kode_buku " +
                "LEFT JOIN pengembalian pg ON p.id_peminjaman = pg.id_peminjaman " +
                "WHERE p.nim = ? " +
                "ORDER BY p.id_peminjaman DESC";
        String sqlPengembalianPrivat =
                "SELECT pg.id_pengembalian, p.id_peminjaman, b.judul, pg.tgl_kembali, " +
                "       pg.hari_terlambat, pg.status, pg.denda " +
                "FROM pengembalian pg " +
                "JOIN peminjaman p ON pg.id_peminjaman = p.id_peminjaman " +
                "JOIN buku b ON p.kode_buku = b.kode_buku " +
                "WHERE p.nim = ? " +
                "ORDER BY pg.id_pengembalian DESC";

        Locale localeId = new Locale("id", "ID");
        DateTimeFormatter fmtBulanTahun = DateTimeFormatter.ofPattern("MMMM yyyy", localeId);

        try (Connection conn = KoneksiDB.getConnection()) {
            if (conn == null) return;

            String namaAnggota;
            String prodiAnggota;
            String fakultasAnggota;
            try (PreparedStatement psCek = conn.prepareStatement(sqlCekAnggota)) {
                psCek.setString(1, nimInput);
                try (ResultSet rs = psCek.executeQuery()) {
                    if (!rs.next()) {
                        lblVisitorGateStatus.setForeground(new Color(180, 35, 24));
                        lblVisitorGateStatus.setText("NIM '" + nimInput + "' tidak terdaftar!");
                        JOptionPane.showMessageDialog(
                                this,
                                "NIM '" + nimInput + "' tidak terdaftar pada tabel anggota!",
                                "NIM Tidak Ditemukan",
                                JOptionPane.WARNING_MESSAGE
                        );
                        return;
                    }
                    namaAnggota = rs.getString("nama");
                    prodiAnggota = rs.getString("prodi");
                    fakultasAnggota = rs.getString("fakultas");
                }
            }

            nimPortalAktif = nimInput;
            LocalDate hariIni = LocalDate.now();

            modelVisitorKunjungan.setRowCount(0);
            modelVisitorPinjaman.setRowCount(0);
            modelVisitorPengembalian.setRowCount(0);
            lblVisitorTotalDenda.setText("Total Denda Privat: Rp 0");

            lblDashboardMemberHeader.setText(
                    "Anggota: " + namaAnggota + " | NIM: " + nimPortalAktif +
                    " | Prodi: " + prodiAnggota + " (" + fakultasAnggota + ")"
            );
            loadVisitorKatalog();

            // 1. Riwayat Kunjungan (Tanggal, Bulan, Tahun) khusus nimPortalAktif
            try (PreparedStatement psK = conn.prepareStatement(sqlKunjunganPrivat)) {
                psK.setString(1, nimPortalAktif);
                try (ResultSet rsK = psK.executeQuery()) {
                    while (rsK.next()) {
                        LocalDate tglK = rsK.getDate("tanggal_kunjungan").toLocalDate();
                        modelVisitorKunjungan.addRow(new Object[]{
                            tglK.toString(),
                            tglK.format(fmtBulanTahun),
                            tglK.getYear()
                        });
                    }
                }
            }

            // 2. Riwayat Peminjaman & cek buku belum dikembalikan khusus nimPortalAktif
            int jumlahBelumKembali = 0;
            StringBuilder daftarBelumKembali = new StringBuilder();
            long totalDenda = 0;
            try (PreparedStatement psP = conn.prepareStatement(sqlPinjamanPrivat)) {
                psP.setString(1, nimPortalAktif);
                try (ResultSet rsP = psP.executeQuery()) {
                    while (rsP.next()) {
                        String statusPinjam = rsP.getString("status_pinjam");
                        LocalDate tglTempo = rsP.getDate("tgl_jatuh_tempo").toLocalDate();
                        long denda = rsP.getLong("denda_tercatat");
                        String judulBuku = rsP.getString("judul");

                        boolean belumKembali = !"DIKEMBALIKAN".equalsIgnoreCase(statusPinjam);
                        if (belumKembali) {
                            jumlahBelumKembali++;
                            if (daftarBelumKembali.length() > 0) daftarBelumKembali.append(", ");
                            daftarBelumKembali.append(judulBuku).append(" (Tempo: ").append(tglTempo).append(")");
                            if (denda == 0) {
                                long hariTelat = hitungHariKerjaTerlambat(tglTempo, hariIni);
                                denda = hariTelat * TARIF_DENDA_PER_HARI;
                            }
                        }
                        totalDenda += denda;

                        modelVisitorPinjaman.addRow(new Object[]{
                            rsP.getInt("id_peminjaman"),
                            rsP.getString("kode_buku"),
                            judulBuku,
                            rsP.getDate("tgl_pinjam").toString(),
                            tglTempo.toString(),
                            belumKembali ? "Belum Dikembalikan (" + statusPinjam + ")" : statusPinjam,
                            formatRupiah(denda)
                        });
                    }
                }
            }

            // 3. Riwayat Pengembalian & Riwayat Denda khusus nimPortalAktif
            try (PreparedStatement psKm = conn.prepareStatement(sqlPengembalianPrivat)) {
                psKm.setString(1, nimPortalAktif);
                try (ResultSet rsKm = psKm.executeQuery()) {
                    while (rsKm.next()) {
                        modelVisitorPengembalian.addRow(new Object[]{
                            rsKm.getInt("id_pengembalian"),
                            rsKm.getInt("id_peminjaman"),
                            rsKm.getString("judul"),
                            rsKm.getDate("tgl_kembali").toString(),
                            rsKm.getLong("hari_terlambat") + " hari kerja",
                            rsKm.getString("status"),
                            formatRupiah(rsKm.getLong("denda"))
                        });
                    }
                }
            }

            if (jumlahBelumKembali > 0) {
                lblStatusBelumKembali.setForeground(new Color(180, 35, 24));
                lblStatusBelumKembali.setText("Peringatan: Ada " + jumlahBelumKembali + " buku belum dikembalikan -> " + daftarBelumKembali);
            } else {
                lblStatusBelumKembali.setForeground(SAPPHIRE_PRIMARY);
                lblStatusBelumKembali.setText("Status Pengembalian: Tidak ada buku yang belum dikembalikan.");
            }
            lblVisitorTotalDenda.setText("Total Denda Privat: " + formatRupiah(totalDenda));

            txtVisitorNim.setText("");
            rootLayout.show(rootPanel, "MEMBER_DASHBOARD");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat Dashboard Privat:\n" + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // 3-7. DASHBOARD ADMIN & 5 TAB UTAMA
    // =========================================================================
    private JPanel buildAdminDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_LIGHT);

        JPanel top = new JPanel(new BorderLayout());
        top.add(buildHeaderBanner("Dashboard Admin — SIPERPUS v3.3", "Manajemen Database MySQL (db_siperpus)"), BorderLayout.CENTER);

        JButton btnLogout = createSecondaryButton("Logout");
        btnLogout.addActionListener(e -> {
            refreshAllTables();
            rootLayout.show(rootPanel, "LANDING");
        });
        JPanel pLogout = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 14));
        pLogout.setBackground(SAPPHIRE_DARK);
        pLogout.add(btnLogout);
        top.add(pLogout, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tabs.addTab("Katalog Buku", buildTabKatalogBuku());
        tabs.addTab("Data Anggota", buildTabDataAnggota());
        tabs.addTab("Sirkulasi Peminjaman", buildTabSirkulasiPeminjaman());
        tabs.addTab("Log Pengembalian", buildTabLogPengembalian());
        tabs.addTab("Laporan Rekap Bulanan", buildTabLaporanRekap());

        panel.add(tabs, BorderLayout.CENTER);
        return panel;
    }

    // --- Tab 1: Katalog Buku ---
    private JPanel buildTabKatalogBuku() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel formCard = createCardPanel();
        formCard.setLayout(new GridLayout(4, 4, 8, 8));
        formCard.setBorder(BorderFactory.createTitledBorder("Tambah Buku Baru (INSERT ke tabel buku)"));

        txtKodeBuku = new JTextField();
        txtJudulBuku = new JTextField();
        txtIsbnBuku = new JTextField();
        txtPengarangBuku = new JTextField();
        txtPenerbitBuku = new JTextField();
        txtTahunBuku = new JTextField();
        txtStokBuku = new JTextField();

        JButton btnSimpanBuku = createPrimaryButton("Simpan Buku");
        btnSimpanBuku.addActionListener(e -> tambahBuku());

        formCard.add(createLabeledField("Kode Buku", txtKodeBuku));
        formCard.add(createLabeledField("Judul Buku", txtJudulBuku));
        formCard.add(createLabeledField("ISBN", txtIsbnBuku));
        formCard.add(createLabeledField("Pengarang", txtPengarangBuku));
        formCard.add(createLabeledField("Penerbit", txtPenerbitBuku));
        formCard.add(createLabeledField("Tahun Terbit", txtTahunBuku));
        formCard.add(createLabeledField("Stok Awal", txtStokBuku));
        formCard.add(btnSimpanBuku);

        JPanel tableCard = createCardPanel();
        tableCard.setLayout(new BorderLayout(8, 8));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.setBackground(CARD_WHITE);
        searchBar.add(new JLabel("Cari Buku (Kode / Judul / Pengarang):"));
        txtCariBuku = new JTextField(24);
        JButton btnCariBuku = createPrimaryButton("Cari");
        JButton btnResetBuku = createSecondaryButton("Tampilkan Semua");

        btnCariBuku.addActionListener(e -> loadBuku(txtCariBuku.getText().trim()));
        txtCariBuku.addActionListener(e -> loadBuku(txtCariBuku.getText().trim()));
        btnResetBuku.addActionListener(e -> {
            txtCariBuku.setText("");
            loadBuku("");
        });

        searchBar.add(txtCariBuku);
        searchBar.add(btnCariBuku);
        searchBar.add(btnResetBuku);

        modelBuku = new DefaultTableModel(
                new String[]{"Kode Buku", "Judul", "ISBN", "Pengarang", "Penerbit", "Tahun", "Stok", "Dipinjam"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tblBuku = new JTable(modelBuku);
        styleTable(tblBuku);

        tableCard.add(searchBar, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(tblBuku), BorderLayout.CENTER);

        panel.add(formCard, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private void tambahBuku() {
        String kode = txtKodeBuku.getText().trim();
        String judul = txtJudulBuku.getText().trim();
        String isbn = txtIsbnBuku.getText().trim();
        String pengarang = txtPengarangBuku.getText().trim();
        String penerbit = txtPenerbitBuku.getText().trim();
        String tahunStr = txtTahunBuku.getText().trim();
        String stokStr = txtStokBuku.getText().trim();

        if (kode.isEmpty() || judul.isEmpty() || tahunStr.isEmpty() || stokStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode buku, judul, tahun terbit, dan stok wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int tahun, stok;
        try {
            tahun = Integer.parseInt(tahunStr);
            stok = Integer.parseInt(stokStr);
            if (stok < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Tahun terbit dan stok harus berupa angka valid!", "Error Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String sql = "INSERT INTO buku (kode_buku, judul, isbn, pengarang, penerbit, tahun_terbit, stok, dipinjam) VALUES (?, ?, ?, ?, ?, ?, ?, 0)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (conn == null) return;
            ps.setString(1, kode);
            ps.setString(2, judul);
            ps.setString(3, isbn);
            ps.setString(4, pengarang);
            ps.setString(5, penerbit);
            ps.setInt(6, tahun);
            ps.setInt(7, stok);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Buku berhasil ditambahkan ke database!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            txtKodeBuku.setText("");
            txtJudulBuku.setText("");
            txtIsbnBuku.setText("");
            txtPengarangBuku.setText("");
            txtPenerbitBuku.setText("");
            txtTahunBuku.setText("");
            txtStokBuku.setText("");
            loadBuku("");
            loadVisitorKatalog();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menambah buku:\n" + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadBuku(String keyword) {
        modelBuku.setRowCount(0);
        boolean hasKeyword = keyword != null && !keyword.isEmpty();
        String sql = hasKeyword
                ? "SELECT kode_buku, judul, isbn, pengarang, penerbit, tahun_terbit, stok, dipinjam " +
                  "FROM buku WHERE kode_buku LIKE ? OR judul LIKE ? OR pengarang LIKE ? ORDER BY kode_buku ASC"
                : "SELECT kode_buku, judul, isbn, pengarang, penerbit, tahun_terbit, stok, dipinjam " +
                  "FROM buku ORDER BY kode_buku ASC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (conn == null) return;
            if (hasKeyword) {
                String pattern = "%" + keyword + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelBuku.addRow(new Object[]{
                        rs.getString("kode_buku"),
                        rs.getString("judul"),
                        rs.getString("isbn"),
                        rs.getString("pengarang"),
                        rs.getString("penerbit"),
                        rs.getInt("tahun_terbit"),
                        rs.getInt("stok"),
                        rs.getInt("dipinjam")
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data buku:\n" + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- Tab 2: Data Anggota ---
    private JPanel buildTabDataAnggota() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel formCard = createCardPanel();
        formCard.setLayout(new GridLayout(2, 3, 8, 8));
        formCard.setBorder(BorderFactory.createTitledBorder("Registrasi Anggota Baru (INSERT ke tabel anggota)"));

        txtNimAnggota = new JTextField();
        txtNamaAnggota = new JTextField();
        txtProdiAnggota = new JTextField();
        txtFakultasAnggota = new JTextField();

        JButton btnDaftarAnggota = createPrimaryButton("Daftar Anggota");
        btnDaftarAnggota.addActionListener(e -> daftarAnggota());

        formCard.add(createLabeledField("NIM", txtNimAnggota));
        formCard.add(createLabeledField("Nama Lengkap", txtNamaAnggota));
        formCard.add(createLabeledField("Program Studi", txtProdiAnggota));
        formCard.add(createLabeledField("Fakultas", txtFakultasAnggota));
        formCard.add(new JLabel(""));
        formCard.add(btnDaftarAnggota);

        JPanel tableCard = createCardPanel();
        tableCard.setLayout(new BorderLayout(8, 8));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.setBackground(CARD_WHITE);
        searchBar.add(new JLabel("Cari NIM / Nama Anggota:"));
        txtCariAnggota = new JTextField(22);
        JButton btnCariAnggota = createPrimaryButton("Cari");
        JButton btnResetAnggota = createSecondaryButton("Tampilkan Semua");

        btnCariAnggota.addActionListener(e -> loadAnggota(txtCariAnggota.getText().trim()));
        txtCariAnggota.addActionListener(e -> loadAnggota(txtCariAnggota.getText().trim()));
        btnResetAnggota.addActionListener(e -> {
            txtCariAnggota.setText("");
            loadAnggota("");
        });

        searchBar.add(txtCariAnggota);
        searchBar.add(btnCariAnggota);
        searchBar.add(btnResetAnggota);

        modelAnggota = new DefaultTableModel(new String[]{"NIM", "Nama", "Prodi", "Fakultas"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tblAnggota = new JTable(modelAnggota);
        styleTable(tblAnggota);

        tableCard.add(searchBar, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(tblAnggota), BorderLayout.CENTER);

        panel.add(formCard, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private void daftarAnggota() {
        String nim = txtNimAnggota.getText().trim();
        String nama = txtNamaAnggota.getText().trim();
        String prodi = txtProdiAnggota.getText().trim();
        String fakultas = txtFakultasAnggota.getText().trim();

        if (nim.isEmpty() || nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "NIM dan Nama wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "INSERT INTO anggota (nim, nama, prodi, fakultas) VALUES (?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (conn == null) return;
            ps.setString(1, nim);
            ps.setString(2, nama);
            ps.setString(3, prodi);
            ps.setString(4, fakultas);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Anggota baru berhasil didaftarkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            txtNimAnggota.setText("");
            txtNamaAnggota.setText("");
            txtProdiAnggota.setText("");
            txtFakultasAnggota.setText("");
            loadAnggota("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mendaftarkan anggota:\n" + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadAnggota(String keyword) {
        modelAnggota.setRowCount(0);
        boolean hasKeyword = keyword != null && !keyword.isEmpty();
        String sql = hasKeyword
                ? "SELECT nim, nama, prodi, fakultas FROM anggota WHERE nim LIKE ? OR nama LIKE ? ORDER BY nim ASC"
                : "SELECT nim, nama, prodi, fakultas FROM anggota ORDER BY nim ASC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (conn == null) return;
            if (hasKeyword) {
                String pattern = "%" + keyword + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelAnggota.addRow(new Object[]{
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getString("prodi"),
                        rs.getString("fakultas")
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data anggota:\n" + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- Tab 3: Sirkulasi Peminjaman ---
    private JPanel buildTabSirkulasiPeminjaman() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 12));
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel formCard = createCardPanel();
        formCard.setLayout(new GridLayout(10, 1, 6, 6));
        formCard.setBorder(BorderFactory.createTitledBorder("Form Peminjaman Buku"));

        txtPinjamNim = new JTextField();
        txtPinjamNamaPreview = new JTextField();
        txtPinjamNamaPreview.setEditable(false);

        txtPinjamKodeBuku = new JTextField();
        txtPinjamJudulPreview = new JTextField();
        txtPinjamJudulPreview.setEditable(false);
        txtPinjamIsbnPreview = new JTextField();
        txtPinjamIsbnPreview.setEditable(false);

        txtPinjamJumlah = new JTextField("1");
        txtPinjamNoHp = new JTextField();

        LocalDate today = LocalDate.now();
        txtPinjamTglPinjam = new JTextField(today.toString());
        txtPinjamTglTempo = new JTextField(today.plusDays(7).toString());

        txtPinjamNim.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                autoFillAnggota();
            }
        });

        txtPinjamKodeBuku.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                autoFillBuku();
            }
        });

        JButton btnPinjam = createPrimaryButton("Eksekusi Pinjam & Cetak Struk (.txt)");
        btnPinjam.addActionListener(e -> eksekusiPeminjaman());

        formCard.add(createLabeledField("NIM Anggota", txtPinjamNim));
        formCard.add(createLabeledField("Nama Anggota (Otomatis)", txtPinjamNamaPreview));
        formCard.add(createLabeledField("Kode Buku (Ketik untuk Auto-Fill)", txtPinjamKodeBuku));
        formCard.add(createLabeledField("Judul Buku (Otomatis)", txtPinjamJudulPreview));
        formCard.add(createLabeledField("ISBN (Otomatis)", txtPinjamIsbnPreview));
        formCard.add(createLabeledField("Jumlah Pinjam", txtPinjamJumlah));
        formCard.add(createLabeledField("No. HP / WhatsApp", txtPinjamNoHp));
        formCard.add(createLabeledField("Tgl Pinjam (YYYY-MM-DD)", txtPinjamTglPinjam));
        formCard.add(createLabeledField("Tgl Jatuh Tempo (YYYY-MM-DD)", txtPinjamTglTempo));
        formCard.add(btnPinjam);

        JPanel strukCard = createCardPanel();
        strukCard.setLayout(new BorderLayout(8, 8));
        strukCard.setBorder(BorderFactory.createTitledBorder("Preview Struk & Simulasi WA / Print"));

        txtStrukPreview = new JTextArea();
        txtStrukPreview.setEditable(false);
        txtStrukPreview.setFont(new Font("Consolas", Font.PLAIN, 17));
        strukCard.add(new JScrollPane(txtStrukPreview), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actionPanel.setBackground(CARD_WHITE);

        JButton btnSimulasiWA = createSecondaryButton("Simulasi Kirim WA");
        btnSimulasiWA.addActionListener(e -> simulasiKirimWA());

        JButton btnSimulasiPrint = createSecondaryButton("Simulasi Print Struk");
        btnSimulasiPrint.addActionListener(e -> simulasiPrintStruk());

        actionPanel.add(btnSimulasiWA);
        actionPanel.add(btnSimulasiPrint);
        strukCard.add(actionPanel, BorderLayout.SOUTH);

        panel.add(formCard);
        panel.add(strukCard);
        return panel;
    }

    private void autoFillAnggota() {
        String nim = txtPinjamNim.getText().trim();
        if (nim.isEmpty()) {
            txtPinjamNamaPreview.setText("");
            return;
        }
        String sql = "SELECT nama FROM anggota WHERE nim = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (conn == null) return;
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                txtPinjamNamaPreview.setText(rs.next() ? rs.getString("nama") : "(Tidak ditemukan)");
            }
        } catch (SQLException ignored) {
        }
    }

    private void autoFillBuku() {
        String kode = txtPinjamKodeBuku.getText().trim();
        if (kode.isEmpty()) {
            txtPinjamJudulPreview.setText("");
            txtPinjamIsbnPreview.setText("");
            return;
        }
        String sql = "SELECT judul, isbn, stok FROM buku WHERE kode_buku = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (conn == null) return;
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    txtPinjamJudulPreview.setText(rs.getString("judul") + " (Stok: " + rs.getInt("stok") + ")");
                    txtPinjamIsbnPreview.setText(rs.getString("isbn"));
                } else {
                    txtPinjamJudulPreview.setText("(Tidak ditemukan)");
                    txtPinjamIsbnPreview.setText("");
                }
            }
        } catch (SQLException ignored) {
        }
    }

    private void eksekusiPeminjaman() {
        String nim = txtPinjamNim.getText().trim();
        String kodeBuku = txtPinjamKodeBuku.getText().trim();
        String jumlahStr = txtPinjamJumlah.getText().trim();
        String noHp = txtPinjamNoHp.getText().trim();
        String tglPinjamStr = txtPinjamTglPinjam.getText().trim();
        String tglTempoStr = txtPinjamTglTempo.getText().trim();

        if (nim.isEmpty() || kodeBuku.isEmpty() || jumlahStr.isEmpty() || tglPinjamStr.isEmpty() || tglTempoStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lengkapi NIM, Kode Buku, Jumlah, dan Tanggal!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int jumlah;
        LocalDate tglPinjam, tglTempo;
        try {
            jumlah = Integer.parseInt(jumlahStr);
            if (jumlah <= 0) throw new NumberFormatException();
            tglPinjam = LocalDate.parse(tglPinjamStr);
            tglTempo = LocalDate.parse(tglTempoStr);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Format jumlah atau tanggal (YYYY-MM-DD) tidak valid!", "Error Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String sqlCekAnggota = "SELECT nama FROM anggota WHERE nim = ?";
        String sqlCekBuku = "SELECT judul, isbn, stok FROM buku WHERE kode_buku = ? FOR UPDATE";
        String sqlInsertPinjam =
                "INSERT INTO peminjaman (nim, kode_buku, jumlah, no_hp, tgl_pinjam, tgl_jatuh_tempo, status_pinjam) " +
                "VALUES (?, ?, ?, ?, ?, ?, 'DIPINJAM')";
        String sqlUpdateBuku =
                "UPDATE buku SET stok = stok - ?, dipinjam = dipinjam + ? WHERE kode_buku = ?";

        Connection conn = KoneksiDB.getConnection();
        if (conn == null) return;

        try {
            conn.setAutoCommit(false);

            String namaAnggota;
            try (PreparedStatement psA = conn.prepareStatement(sqlCekAnggota)) {
                psA.setString(1, nim);
                try (ResultSet rsA = psA.executeQuery()) {
                    if (!rsA.next()) {
                        conn.rollback();
                        JOptionPane.showMessageDialog(this, "NIM anggota tidak ditemukan!", "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    namaAnggota = rsA.getString("nama");
                }
            }

            String judulBuku, isbnBuku;
            int stokSaatIni;
            try (PreparedStatement psB = conn.prepareStatement(sqlCekBuku)) {
                psB.setString(1, kodeBuku);
                try (ResultSet rsB = psB.executeQuery()) {
                    if (!rsB.next()) {
                        conn.rollback();
                        JOptionPane.showMessageDialog(this, "Kode buku tidak ditemukan!", "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    judulBuku = rsB.getString("judul");
                    isbnBuku = rsB.getString("isbn");
                    stokSaatIni = rsB.getInt("stok");
                }
            }

            if (stokSaatIni < jumlah) {
                conn.rollback();
                JOptionPane.showMessageDialog(this, "Stok buku tidak mencukupi! Stok tersedia: " + stokSaatIni, "Stok Kurang", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int idPinjamBaru = 0;
            try (PreparedStatement psP = conn.prepareStatement(sqlInsertPinjam, Statement.RETURN_GENERATED_KEYS)) {
                psP.setString(1, nim);
                psP.setString(2, kodeBuku);
                psP.setInt(3, jumlah);
                psP.setString(4, noHp);
                psP.setDate(5, Date.valueOf(tglPinjam));
                psP.setDate(6, Date.valueOf(tglTempo));
                psP.executeUpdate();
                try (ResultSet rsKeys = psP.getGeneratedKeys()) {
                    if (rsKeys.next()) {
                        idPinjamBaru = rsKeys.getInt(1);
                    }
                }
            }

            try (PreparedStatement psU = conn.prepareStatement(sqlUpdateBuku)) {
                psU.setInt(1, jumlah);
                psU.setInt(2, jumlah);
                psU.setString(3, kodeBuku);
                psU.executeUpdate();
            }

            conn.commit();

            lastNoHpPinjam = noHp;
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            lastStrukFileName = "Struk_Pinjam_" + idPinjamBaru + "_" + timestamp + ".txt";
            lastStrukText = buildStrukContent(idPinjamBaru, nim, namaAnggota, kodeBuku, judulBuku, isbnBuku, jumlah, noHp, tglPinjam, tglTempo);
            txtStrukPreview.setText(lastStrukText);

            simpanStrukKeFolder(lastStrukFileName, lastStrukText);
            JOptionPane.showMessageDialog(this, "Peminjaman berhasil! Struk disimpan ke folder Struk_Peminjaman.", "Sukses", JOptionPane.INFORMATION_MESSAGE);

            refreshAllTables();

        } catch (SQLException ex) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
            JOptionPane.showMessageDialog(this, "Transaksi peminjaman gagal:\n" + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }

    private String buildStrukContent(int idPinjam, String nim, String nama, String kodeBuku,
                                     String judul, String isbn, int jumlah, String noHp,
                                     LocalDate tglPinjam, LocalDate tglTempo) {
        StringBuilder sb = new StringBuilder();
        sb.append("==================================================\n");
        sb.append("        STRUK PEMINJAMAN BUKU - SIPERPUS v3.3     \n");
        sb.append("==================================================\n");
        sb.append("ID Peminjaman  : ").append(idPinjam).append("\n");
        sb.append("NIM / Anggota  : ").append(nim).append(" - ").append(nama).append("\n");
        sb.append("No. HP / WA    : ").append(noHp.isEmpty() ? "-" : noHp).append("\n");
        sb.append("Kode Buku      : ").append(kodeBuku).append("\n");
        sb.append("Judul Buku     : ").append(judul).append("\n");
        sb.append("ISBN           : ").append(isbn == null ? "-" : isbn).append("\n");
        sb.append("Jumlah Pinjam  : ").append(jumlah).append(" eks\n");
        sb.append("Tgl Pinjam     : ").append(tglPinjam).append("\n");
        sb.append("Jatuh Tempo    : ").append(tglTempo).append("\n");
        sb.append("Denda Telat    : Rp 2.000 / hari kerja (Sen-Jum)\n");
        sb.append("==================================================\n");
        sb.append(" Harap kembalikan buku tepat waktu. Terima kasih.  \n");
        sb.append("==================================================\n");
        return sb.toString();
    }

    private void simpanStrukKeFolder(String fileName, String content) {
        File folder = new File("Struk_Peminjaman");
        if (!folder.exists()) {
            folder.mkdirs();
        }
        File outFile = new File(folder, fileName);
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(outFile), StandardCharsets.UTF_8))) {
            bw.write(content);
            bw.flush();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan file .txt struk:\n" + ex.getMessage(), "Error File", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void simulasiKirimWA() {
        if (lastStrukText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada struk peminjaman untuk dikirim.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String tujuan = lastNoHpPinjam.isEmpty() ? "(No. HP belum diisi)" : lastNoHpPinjam;
        JOptionPane.showMessageDialog(
                this,
                "[SIMULASI WHATSAPP]\nPesan terkirim ke: " + tujuan + "\n\n" + lastStrukText,
                "Simulasi Kirim WA",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void simulasiPrintStruk() {
        if (lastStrukText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada struk peminjaman untuk dicetak.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(
                this,
                "[SIMULASI PRINT STRUK]\nFile: Struk_Peminjaman/" + lastStrukFileName + "\nStatus: Siap dicetak ke printer thermal/standar.",
                "Simulasi Print",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // --- Tab 4: Log Pengembalian ---
    private JPanel buildTabLogPengembalian() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        modelPinjamanAktif = new DefaultTableModel(
                new String[]{"ID Pinjam", "NIM", "Nama Anggota", "Kode Buku", "Judul Buku", "Jumlah", "Tgl Pinjam", "Jatuh Tempo", "Estimasi Denda"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tblAktif = new JTable(modelPinjamanAktif);
        styleTable(tblAktif);

        tblAktif.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblAktif.getSelectedRow() >= 0) {
                int row = tblAktif.getSelectedRow();
                txtKembaliIdPinjam.setText(modelPinjamanAktif.getValueAt(row, 0).toString());
                txtKembaliNim.setText(modelPinjamanAktif.getValueAt(row, 1).toString());
                txtKembaliNamaPreview.setText(modelPinjamanAktif.getValueAt(row, 2).toString());
                txtKembaliKodeBuku.setText(modelPinjamanAktif.getValueAt(row, 3).toString());
                txtKembaliJudulPreview.setText(modelPinjamanAktif.getValueAt(row, 4).toString());
                txtKembaliTglPinjam.setText(modelPinjamanAktif.getValueAt(row, 6).toString());
                txtKembaliTglTempo.setText(modelPinjamanAktif.getValueAt(row, 7).toString());
                updateEstimasiDenda();
            }
        });

        JPanel topCard = createCardPanel();
        topCard.setLayout(new BorderLayout(6, 6));
        topCard.setPreferredSize(new Dimension(0, 230));
        topCard.add(createSectionTitle("Daftar Peminjaman Aktif (Otomatis tersaring/muncul saat NIM & Kode Buku diinput)"), BorderLayout.NORTH);
        topCard.add(new JScrollPane(tblAktif), BorderLayout.CENTER);

        JPanel formCard = createCardPanel();
        formCard.setLayout(new GridLayout(4, 3, 8, 8));
        formCard.setBorder(BorderFactory.createTitledBorder("Input NIM, Kode Buku & Tanggal Kembali -> Data Pinjaman & Denda Otomatis Muncul"));

        txtKembaliNim = new JTextField();
        txtKembaliKodeBuku = new JTextField();
        txtKembaliTglKembali = new JTextField(LocalDate.now().toString());

        txtKembaliIdPinjam = new JTextField();
        txtKembaliIdPinjam.setEditable(false);
        txtKembaliNamaPreview = new JTextField();
        txtKembaliNamaPreview.setEditable(false);
        txtKembaliJudulPreview = new JTextField();
        txtKembaliJudulPreview.setEditable(false);
        txtKembaliTglPinjam = new JTextField();
        txtKembaliTglPinjam.setEditable(false);
        txtKembaliTglTempo = new JTextField();
        txtKembaliTglTempo.setEditable(false);

        KeyAdapter autoCariListener = new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                lookupPeminjamanOtomatis();
            }
        };
        txtKembaliNim.addKeyListener(autoCariListener);
        txtKembaliKodeBuku.addKeyListener(autoCariListener);
        txtKembaliTglKembali.addKeyListener(autoCariListener);

        txtKembaliNim.addActionListener(e -> lookupPeminjamanOtomatis());
        txtKembaliKodeBuku.addActionListener(e -> lookupPeminjamanOtomatis());
        txtKembaliTglKembali.addActionListener(e -> lookupPeminjamanOtomatis());

        lblEstimasiDenda = new JLabel("Denda Otomatis: Rp 0 (0 hari kerja terlambat)");
        lblEstimasiDenda.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblEstimasiDenda.setForeground(new Color(180, 35, 24));

        JButton btnCekPinjaman = createSecondaryButton("Cek Data & Denda");
        btnCekPinjaman.addActionListener(e -> lookupPeminjamanOtomatis());

        JButton btnProsesKembali = createPrimaryButton("Proses Pengembalian");
        btnProsesKembali.addActionListener(e -> prosesPengembalian());

        // Baris 1: 3 input utama admin
        formCard.add(createLabeledField("1. NIM Anggota", txtKembaliNim));
        formCard.add(createLabeledField("2. Kode Buku", txtKembaliKodeBuku));
        formCard.add(createLabeledField("3. Tanggal Kembali (YYYY-MM-DD)", txtKembaliTglKembali));

        // Baris 2: Data peminjaman otomatis muncul
        formCard.add(createLabeledField("ID Peminjaman (Otomatis)", txtKembaliIdPinjam));
        formCard.add(createLabeledField("Nama Anggota (Otomatis)", txtKembaliNamaPreview));
        formCard.add(createLabeledField("Judul Buku (Otomatis)", txtKembaliJudulPreview));

        // Baris 3: Tanggal pinjam, jatuh tempo, dan denda otomatis
        formCard.add(createLabeledField("Tanggal Pinjam (Otomatis)", txtKembaliTglPinjam));
        formCard.add(createLabeledField("Tanggal Jatuh Tempo (Otomatis)", txtKembaliTglTempo));
        formCard.add(lblEstimasiDenda);

        // Baris 4: Tombol aksi
        formCard.add(new JLabel(""));
        formCard.add(btnCekPinjaman);
        formCard.add(btnProsesKembali);

        panel.add(topCard, BorderLayout.CENTER);
        panel.add(formCard, BorderLayout.SOUTH);
        return panel;
    }

    private void lookupPeminjamanOtomatis() {
        String nim = txtKembaliNim.getText().trim();
        String kodeBuku = txtKembaliKodeBuku.getText().trim();

        loadPinjamanAktifFiltered(nim, kodeBuku);

        if (nim.isEmpty() || kodeBuku.isEmpty()) {
            txtKembaliIdPinjam.setText("");
            txtKembaliNamaPreview.setText("");
            txtKembaliJudulPreview.setText("");
            txtKembaliTglPinjam.setText("");
            txtKembaliTglTempo.setText("");
            lblEstimasiDenda.setText("Denda Otomatis: Rp 0 (Isi NIM & Kode Buku)");
            lblEstimasiDenda.setForeground(SAPPHIRE_PRIMARY);
            return;
        }

        String sql =
                "SELECT p.id_peminjaman, a.nama, b.judul, p.tgl_pinjam, p.tgl_jatuh_tempo " +
                "FROM peminjaman p " +
                "JOIN anggota a ON p.nim = a.nim " +
                "JOIN buku b ON p.kode_buku = b.kode_buku " +
                "WHERE p.nim = ? AND p.kode_buku = ? AND p.status_pinjam = 'DIPINJAM' " +
                "ORDER BY p.id_peminjaman ASC LIMIT 1";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (conn == null) return;
            ps.setString(1, nim);
            ps.setString(2, kodeBuku);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    txtKembaliIdPinjam.setText(String.valueOf(rs.getInt("id_peminjaman")));
                    txtKembaliNamaPreview.setText(rs.getString("nama"));
                    txtKembaliJudulPreview.setText(rs.getString("judul"));
                    txtKembaliTglPinjam.setText(rs.getDate("tgl_pinjam").toString());
                    txtKembaliTglTempo.setText(rs.getDate("tgl_jatuh_tempo").toString());
                    updateEstimasiDenda();
                } else {
                    txtKembaliIdPinjam.setText("");
                    txtKembaliNamaPreview.setText("(Tidak ada pinjaman aktif)");
                    txtKembaliJudulPreview.setText("(Tidak ada pinjaman aktif)");
                    txtKembaliTglPinjam.setText("");
                    txtKembaliTglTempo.setText("");
                    lblEstimasiDenda.setText("Denda Otomatis: Rp 0 (Pinjaman aktif tidak ditemukan)");
                    lblEstimasiDenda.setForeground(new Color(180, 35, 24));
                }
            }
        } catch (SQLException ignored) {
        }
    }

    private void updateEstimasiDenda() {
        String tempoStr = txtKembaliTglTempo.getText().trim();
        String kembaliStr = txtKembaliTglKembali.getText().trim();
        if (tempoStr.isEmpty() || kembaliStr.isEmpty()) {
            lblEstimasiDenda.setText("Denda Otomatis: Rp 0 (0 hari kerja terlambat)");
            lblEstimasiDenda.setForeground(SAPPHIRE_PRIMARY);
            return;
        }
        try {
            LocalDate tempo = LocalDate.parse(tempoStr);
            LocalDate kembali = LocalDate.parse(kembaliStr);
            long hariTelat = hitungHariKerjaTerlambat(tempo, kembali);
            long denda = hariTelat * TARIF_DENDA_PER_HARI;
            lblEstimasiDenda.setText("Denda Otomatis: " + formatRupiah(denda) + " (" + hariTelat + " hari kerja terlambat)");
            lblEstimasiDenda.setForeground(denda > 0 ? new Color(180, 35, 24) : SAPPHIRE_PRIMARY);
        } catch (Exception ex) {
            lblEstimasiDenda.setText("Denda Otomatis: Format tanggal tidak valid");
            lblEstimasiDenda.setForeground(new Color(180, 35, 24));
        }
    }

    private void prosesPengembalian() {
        String nim = txtKembaliNim.getText().trim();
        String kodeBuku = txtKembaliKodeBuku.getText().trim();
        String kembaliStr = txtKembaliTglKembali.getText().trim();

        if (nim.isEmpty() || kodeBuku.isEmpty() || kembaliStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Isi NIM Anggota, Kode Buku, dan Tanggal Kembali terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate tglKembali;
        try {
            tglKembali = LocalDate.parse(kembaliStr);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal kembali harus YYYY-MM-DD!", "Error Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String sqlAmbilPinjam =
                "SELECT p.id_peminjaman, a.nama, b.judul, p.jumlah, p.tgl_pinjam, p.tgl_jatuh_tempo, p.status_pinjam " +
                "FROM peminjaman p " +
                "JOIN anggota a ON p.nim = a.nim " +
                "JOIN buku b ON p.kode_buku = b.kode_buku " +
                "WHERE p.nim = ? AND p.kode_buku = ? AND p.status_pinjam = 'DIPINJAM' " +
                "ORDER BY p.id_peminjaman ASC LIMIT 1 FOR UPDATE";
        String sqlInsertKembali =
                "INSERT INTO pengembalian (id_peminjaman, tgl_kembali, hari_terlambat, denda, status) " +
                "VALUES (?, ?, ?, ?, ?)";
        String sqlUpdatePinjam =
                "UPDATE peminjaman SET status_pinjam = 'DIKEMBALIKAN' WHERE id_peminjaman = ?";
        String sqlUpdateBuku =
                "UPDATE buku SET stok = stok + ?, dipinjam = GREATEST(dipinjam - ?, 0) WHERE kode_buku = ?";

        Connection conn = KoneksiDB.getConnection();
        if (conn == null) return;

        try {
            conn.setAutoCommit(false);

            int idPinjam;
            String namaAnggota;
            String judulBuku;
            int jumlah;
            LocalDate tglPinjam;
            LocalDate tglTempo;

            try (PreparedStatement psA = conn.prepareStatement(sqlAmbilPinjam)) {
                psA.setString(1, nim);
                psA.setString(2, kodeBuku);
                try (ResultSet rs = psA.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        JOptionPane.showMessageDialog(this, "Tidak ada data peminjaman aktif untuk NIM '" + nim + "' dan Kode Buku '" + kodeBuku + "'!", "Data Tidak Ditemukan", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    idPinjam = rs.getInt("id_peminjaman");
                    namaAnggota = rs.getString("nama");
                    judulBuku = rs.getString("judul");
                    jumlah = rs.getInt("jumlah");
                    tglPinjam = rs.getDate("tgl_pinjam").toLocalDate();
                    tglTempo = rs.getDate("tgl_jatuh_tempo").toLocalDate();
                }
            }

            long hariTerlambat = hitungHariKerjaTerlambat(tglTempo, tglKembali);
            long denda = hariTerlambat * TARIF_DENDA_PER_HARI;
            String statusKembali = hariTerlambat > 0 ? "Terlambat" : "Tepat Waktu";

            try (PreparedStatement psIns = conn.prepareStatement(sqlInsertKembali)) {
                psIns.setInt(1, idPinjam);
                psIns.setDate(2, Date.valueOf(tglKembali));
                psIns.setLong(3, hariTerlambat);
                psIns.setLong(4, denda);
                psIns.setString(5, statusKembali);
                psIns.executeUpdate();
            }

            try (PreparedStatement psUpdP = conn.prepareStatement(sqlUpdatePinjam)) {
                psUpdP.setInt(1, idPinjam);
                psUpdP.executeUpdate();
            }

            try (PreparedStatement psUpdB = conn.prepareStatement(sqlUpdateBuku)) {
                psUpdB.setInt(1, jumlah);
                psUpdB.setInt(2, jumlah);
                psUpdB.setString(3, kodeBuku);
                psUpdB.executeUpdate();
            }

            conn.commit();

            JOptionPane.showMessageDialog(
                    this,
                    "Pengembalian berhasil diproses!\n" +
                    "ID Pinjam: " + idPinjam + "\n" +
                    "Anggota: " + namaAnggota + " (" + nim + ")\n" +
                    "Buku: " + judulBuku + " (" + kodeBuku + ")\n" +
                    "Tgl Pinjam: " + tglPinjam + " | Jatuh Tempo: " + tglTempo + "\n" +
                    "Tgl Kembali: " + tglKembali + "\n" +
                    "Status: " + statusKembali + "\n" +
                    "Hari Kerja Terlambat: " + hariTerlambat + "\n" +
                    "Total Denda: " + formatRupiah(denda),
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE
            );

            txtKembaliNim.setText("");
            txtKembaliKodeBuku.setText("");
            txtKembaliIdPinjam.setText("");
            txtKembaliNamaPreview.setText("");
            txtKembaliJudulPreview.setText("");
            txtKembaliTglPinjam.setText("");
            txtKembaliTglTempo.setText("");
            lblEstimasiDenda.setText("Denda Otomatis: Rp 0 (0 hari kerja terlambat)");
            lblEstimasiDenda.setForeground(SAPPHIRE_PRIMARY);

            refreshAllTables();

        } catch (SQLException ex) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
            JOptionPane.showMessageDialog(this, "Gagal memproses pengembalian:\n" + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }

    private void loadPinjamanAktif() {
        String nimFilter = txtKembaliNim != null ? txtKembaliNim.getText().trim() : "";
        String kodeFilter = txtKembaliKodeBuku != null ? txtKembaliKodeBuku.getText().trim() : "";
        loadPinjamanAktifFiltered(nimFilter, kodeFilter);
    }

    private void loadPinjamanAktifFiltered(String nimFilter, String kodeFilter) {
        modelPinjamanAktif.setRowCount(0);
        StringBuilder sql = new StringBuilder(
                "SELECT p.id_peminjaman, p.nim, a.nama, p.kode_buku, b.judul, p.jumlah, p.tgl_pinjam, p.tgl_jatuh_tempo " +
                "FROM peminjaman p " +
                "JOIN anggota a ON p.nim = a.nim " +
                "JOIN buku b ON p.kode_buku = b.kode_buku " +
                "WHERE p.status_pinjam = 'DIPINJAM' "
        );
        boolean hasNim = nimFilter != null && !nimFilter.isEmpty();
        boolean hasKode = kodeFilter != null && !kodeFilter.isEmpty();
        if (hasNim) sql.append("AND p.nim LIKE ? ");
        if (hasKode) sql.append("AND p.kode_buku LIKE ? ");
        sql.append("ORDER BY p.id_peminjaman ASC");

        LocalDate acuanKembali = LocalDate.now();
        if (txtKembaliTglKembali != null && !txtKembaliTglKembali.getText().trim().isEmpty()) {
            try {
                acuanKembali = LocalDate.parse(txtKembaliTglKembali.getText().trim());
            } catch (Exception ignored) {
            }
        }

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            if (conn == null) return;
            int idx = 1;
            if (hasNim) ps.setString(idx++, "%" + nimFilter + "%");
            if (hasKode) ps.setString(idx++, "%" + kodeFilter + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDate tglTempo = rs.getDate("tgl_jatuh_tempo").toLocalDate();
                    long hariTelat = hitungHariKerjaTerlambat(tglTempo, acuanKembali);
                    long denda = hariTelat * TARIF_DENDA_PER_HARI;
                    modelPinjamanAktif.addRow(new Object[]{
                        rs.getInt("id_peminjaman"),
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getString("kode_buku"),
                        rs.getString("judul"),
                        rs.getInt("jumlah"),
                        rs.getDate("tgl_pinjam").toString(),
                        tglTempo.toString(),
                        formatRupiah(denda)
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat peminjaman aktif:\n" + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- Tab 5: Laporan Rekap Bulanan ---
    private JPanel buildTabLaporanRekap() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel filterBar = createCardPanel();
        filterBar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 6));

        String[] bulanItems = {
            "01 - Januari", "02 - Februari", "03 - Maret", "04 - April",
            "05 - Mei", "06 - Juni", "07 - Juli", "08 - Agustus",
            "09 - September", "10 - Oktober", "11 - November", "12 - Desember"
        };
        cmbBulan = new JComboBox<>(bulanItems);
        cmbBulan.setSelectedIndex(LocalDate.now().getMonthValue() - 1);

        txtTahunRekap = new JTextField(String.valueOf(LocalDate.now().getYear()), 6);

        JButton btnMuatRekap = createPrimaryButton("Tampilkan Rekap");
        btnMuatRekap.addActionListener(e -> loadLaporanRekap());

        lblTotalKasDenda = new JLabel("Total Kas Denda: Rp 0");
        lblTotalKasDenda.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTotalKasDenda.setForeground(SAPPHIRE_DARK);

        filterBar.add(new JLabel("Bulan:"));
        filterBar.add(cmbBulan);
        filterBar.add(new JLabel("Tahun:"));
        filterBar.add(txtTahunRekap);
        filterBar.add(btnMuatRekap);
        filterBar.add(lblTotalKasDenda);

        panel.add(filterBar, BorderLayout.NORTH);

        modelRekapPeminjaman = new DefaultTableModel(
                new String[]{"ID Pinjam", "NIM", "Nama", "Kode Buku", "Judul", "Jumlah", "Tgl Pinjam", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tblRekapPinjam = new JTable(modelRekapPeminjaman);
        styleTable(tblRekapPinjam);

        modelRekapPengembalian = new DefaultTableModel(
                new String[]{"ID Kembali", "ID Pinjam", "Tgl Kembali", "Hari Telat", "Denda (Rp)", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tblRekapKembali = new JTable(modelRekapPengembalian);
        styleTable(tblRekapKembali);

        modelRekapKunjungan = new DefaultTableModel(
                new String[]{
                    "NIM",
                    "Nama Mahasiswa",
                    "Prodi",
                    "Tanggal Kunjungan",
                    "Bulan Kunjungan",
                    "Tahun Kunjungan",
                    "Total Kunjungan Bulanan",
                    "Total Kunjungan Tahunan"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tblRekapKunjungan = new JTable(modelRekapKunjungan);
        styleTable(tblRekapKunjungan);

        JTabbedPane subTabs = new JTabbedPane();
        subTabs.addTab("Riwayat Peminjaman Global", new JScrollPane(tblRekapPinjam));
        subTabs.addTab("Riwayat Pengembalian & Denda", new JScrollPane(tblRekapKembali));
        subTabs.addTab("Rekap Kunjungan per Mahasiswa", new JScrollPane(tblRekapKunjungan));

        panel.add(subTabs, BorderLayout.CENTER);
        return panel;
    }

    private void loadLaporanRekap() {
        int bulan = cmbBulan.getSelectedIndex() + 1;
        int tahun;
        try {
            tahun = Integer.parseInt(txtTahunRekap.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Tahun rekap harus berupa angka!", "Error Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        modelRekapPeminjaman.setRowCount(0);
        modelRekapPengembalian.setRowCount(0);
        modelRekapKunjungan.setRowCount(0);

        String sqlPinjam =
                "SELECT p.id_peminjaman, p.nim, a.nama, p.kode_buku, b.judul, p.jumlah, p.tgl_pinjam, p.status_pinjam " +
                "FROM peminjaman p " +
                "JOIN anggota a ON p.nim = a.nim " +
                "JOIN buku b ON p.kode_buku = b.kode_buku " +
                "WHERE MONTH(p.tgl_pinjam) = ? AND YEAR(p.tgl_pinjam) = ? " +
                "ORDER BY p.id_peminjaman DESC";

        String sqlKembali =
                "SELECT id_pengembalian, id_peminjaman, tgl_kembali, hari_terlambat, denda, status " +
                "FROM pengembalian " +
                "WHERE MONTH(tgl_kembali) = ? AND YEAR(tgl_kembali) = ? " +
                "ORDER BY id_pengembalian DESC";

        String sqlSumDenda =
                "SELECT COALESCE(SUM(denda), 0) AS total_denda " +
                "FROM pengembalian " +
                "WHERE MONTH(tgl_kembali) = ? AND YEAR(tgl_kembali) = ?";

        String sqlKunjungan =
                "SELECT pg.nim, a.nama, a.prodi, pg.tanggal_kunjungan, " +
                "       (SELECT COUNT(*) FROM pengunjung p2 " +
                "        WHERE p2.nim = pg.nim AND MONTH(p2.tanggal_kunjungan) = ? AND YEAR(p2.tanggal_kunjungan) = ?) AS total_bulanan, " +
                "       (SELECT COUNT(*) FROM pengunjung p3 " +
                "        WHERE p3.nim = pg.nim AND YEAR(p3.tanggal_kunjungan) = ?) AS total_tahunan " +
                "FROM pengunjung pg " +
                "JOIN anggota a ON pg.nim = a.nim " +
                "WHERE MONTH(pg.tanggal_kunjungan) = ? AND YEAR(pg.tanggal_kunjungan) = ? " +
                "ORDER BY pg.tanggal_kunjungan DESC, pg.nim ASC";

        Locale localeId = new Locale("id", "ID");
        DateTimeFormatter fmtNamaBulan = DateTimeFormatter.ofPattern("MMMM", localeId);

        try (Connection conn = KoneksiDB.getConnection()) {
            if (conn == null) return;

            try (PreparedStatement ps1 = conn.prepareStatement(sqlPinjam)) {
                ps1.setInt(1, bulan);
                ps1.setInt(2, tahun);
                try (ResultSet rs = ps1.executeQuery()) {
                    while (rs.next()) {
                        modelRekapPeminjaman.addRow(new Object[]{
                            rs.getInt("id_peminjaman"),
                            rs.getString("nim"),
                            rs.getString("nama"),
                            rs.getString("kode_buku"),
                            rs.getString("judul"),
                            rs.getInt("jumlah"),
                            rs.getDate("tgl_pinjam").toString(),
                            rs.getString("status_pinjam")
                        });
                    }
                }
            }

            try (PreparedStatement ps2 = conn.prepareStatement(sqlKembali)) {
                ps2.setInt(1, bulan);
                ps2.setInt(2, tahun);
                try (ResultSet rs = ps2.executeQuery()) {
                    while (rs.next()) {
                        modelRekapPengembalian.addRow(new Object[]{
                            rs.getInt("id_pengembalian"),
                            rs.getInt("id_peminjaman"),
                            rs.getDate("tgl_kembali").toString(),
                            rs.getLong("hari_terlambat"),
                            formatRupiah(rs.getLong("denda")),
                            rs.getString("status")
                        });
                    }
                }
            }

            try (PreparedStatement psSum = conn.prepareStatement(sqlSumDenda)) {
                psSum.setInt(1, bulan);
                psSum.setInt(2, tahun);
                try (ResultSet rs = psSum.executeQuery()) {
                    if (rs.next()) {
                        lblTotalKasDenda.setText("Total Kas Denda: " + formatRupiah(rs.getLong("total_denda")));
                    }
                }
            }

            try (PreparedStatement ps3 = conn.prepareStatement(sqlKunjungan)) {
                ps3.setInt(1, bulan);
                ps3.setInt(2, tahun);
                ps3.setInt(3, tahun);
                ps3.setInt(4, bulan);
                ps3.setInt(5, tahun);
                try (ResultSet rs = ps3.executeQuery()) {
                    while (rs.next()) {
                        LocalDate tglK = rs.getDate("tanggal_kunjungan").toLocalDate();
                        modelRekapKunjungan.addRow(new Object[]{
                            rs.getString("nim"),
                            rs.getString("nama"),
                            rs.getString("prodi"),
                            tglK.toString(),
                            tglK.format(fmtNamaBulan),
                            tglK.getYear(),
                            rs.getInt("total_bulanan"),
                            rs.getInt("total_tahunan")
                        });
                    }
                }
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan rekap:\n" + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // UTILITAS: DENDA HARI KERJA, REFRESH & STYLING SAPPHIRE
    // =========================================================================
    private long hitungHariKerjaTerlambat(LocalDate tglJatuhTempo, LocalDate tglKembali) {
        if (!tglKembali.isAfter(tglJatuhTempo)) {
            return 0L;
        }
        long hariKerja = 0L;
        LocalDate cursor = tglJatuhTempo.plusDays(1);
        while (!cursor.isAfter(tglKembali)) {
            DayOfWeek dow = cursor.getDayOfWeek();
            if (dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY) {
                hariKerja++;
            }
            cursor = cursor.plusDays(1);
        }
        return hariKerja;
    }

    private String formatRupiah(long nominal) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        return nf.format(nominal).replace(",00", "");
    }

    private void refreshAllTables() {
        if (modelBuku != null) loadBuku("");
        if (modelAnggota != null) loadAnggota("");
        if (modelPinjamanAktif != null) loadPinjamanAktif();
        if (modelVisitorKatalog != null) loadVisitorKatalog();
        if (modelRekapPeminjaman != null) loadLaporanRekap();
    }

    private JPanel buildHeaderBanner(String title, String subtitle) {
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(SAPPHIRE_DARK);
        banner.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel lblT = new JLabel(title);
        lblT.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblT.setForeground(Color.WHITE);

        JLabel lblS = new JLabel(subtitle);
        lblS.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        lblS.setForeground(new Color(185, 215, 240));

        banner.add(lblT, BorderLayout.NORTH);
        banner.add(lblS, BorderLayout.SOUTH);
        return banner;
    }

    private JPanel createCardPanel() {
        JPanel p = new JPanel();
        p.setBackground(CARD_WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT, 1),
                new EmptyBorder(12, 12, 12, 12)
        ));
        return p;
    }

    private JPanel createLabeledField(String label, Component field) {
        JPanel p = new JPanel(new BorderLayout(4, 2));
        p.setBackground(CARD_WHITE);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        lbl.setForeground(TEXT_DARK);
        p.add(lbl, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JLabel createSectionTitle(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lbl.setForeground(SAPPHIRE_PRIMARY);
        return lbl;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(SAPPHIRE_ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 17));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(230, 238, 246));
        btn.setForeground(SAPPHIRE_DARK);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 17));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        table.setRowHeight(38);
        table.setGridColor(BORDER_SOFT);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 17));
        table.getTableHeader().setBackground(SAPPHIRE_PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
    }

    private void applyGlobalUiScale(float fontSize) {
        int px = Math.round(fontSize);
        Font baseFont = new Font("Segoe UI", Font.PLAIN, px);
        Font boldFont = new Font("Segoe UI", Font.BOLD, px);
        javax.swing.UIDefaults defaults = javax.swing.UIManager.getDefaults();
        for (Object key : defaults.keySet()) {
            Object val = defaults.get(key);
            if (val instanceof javax.swing.plaf.FontUIResource) {
                javax.swing.plaf.FontUIResource fur = (javax.swing.plaf.FontUIResource) val;
                int style = fur.isBold() ? Font.BOLD : Font.PLAIN;
                Font target = key.toString().toLowerCase().contains("bold") ? boldFont : baseFont;
                defaults.put(key, new javax.swing.plaf.FontUIResource(target.deriveFont(style, fontSize)));
            }
        }
        defaults.put("TextField.font", new javax.swing.plaf.FontUIResource(new Font("Segoe UI", Font.PLAIN, px)));
        defaults.put("PasswordField.font", new javax.swing.plaf.FontUIResource(new Font("Segoe UI", Font.PLAIN, px)));
        defaults.put("ComboBox.font", new javax.swing.plaf.FontUIResource(new Font("Segoe UI", Font.PLAIN, px)));
        defaults.put("TitledBorder.font", new javax.swing.plaf.FontUIResource(new Font("Segoe UI", Font.BOLD, Math.max(12, px - 1))));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AplikasiPerpustakaan().setVisible(true));
    }
}
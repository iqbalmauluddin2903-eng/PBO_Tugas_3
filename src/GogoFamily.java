import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class GogoFamily extends JFrame {

    // Tema Warna Oranye GOGO Family
    private static final Color ORANGE = new Color(230, 81, 0);
    private static final Color BG_WARM = new Color(252, 248, 243);
    private static final Color GREEN = new Color(46, 125, 50);

    // Data Menu Sederhana
    private final String[] namaMenu = {
            "Ayam Goreng Dada (Rp18.000)", "Ayam Goreng Paha (Rp16.000)",
            "Ayam Geprek Sambal (Rp20.000)", "Ayam Crispy Pedas (Rp19.000)",
            "Paket GOGO Family (Rp75.000)"
    };
    private final int[] hargaMenu = { 18000, 16000, 20000, 19000, 75000 };

    // Komponen GUI
    private JLabel lblStatusDb, lblOmzet, lblJam, lblDapur;
    private JTextField txtNama;
    private JComboBox<String> cbMenu;
    private JSpinner spJumlah;
    private JTable tabel;
    private DefaultTableModel model;
    private JProgressBar progressBar;

    // Multithreading
    private final ExecutorService dapurPool = Executors.newFixedThreadPool(2); // 2 Koki Paralel
    private final ScheduledExecutorService jamPool = Executors.newSingleThreadScheduledExecutor();

    // Shared Resource
    private int totalOmzet = 0;
    private int idLokal = 1;
    private boolean dbAktif = false;

    // Koneksi Database
    private static final String DB_URL = "jdbc:mysql://localhost:3306/db_gogo_family";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    public GogoFamily() {
        super("GOGO Family — Kasir & Dapur");
        buatGUI();
        mulaiThreadJam();
        muatDataDatabase();
    }

    private void buatGUI() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(920, 560);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(BG_WARM);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ORANGE);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel lblJudul = new JLabel("GOGO FAMILY  |  POS & Kitchen Thread");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblJudul.setForeground(Color.WHITE);

        JPanel infoKanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        infoKanan.setOpaque(false);
        lblStatusDb = buatLabelHeader("DB: Mengecek...");
        lblOmzet = buatLabelHeader("Omzet: Rp0");
        lblJam = buatLabelHeader("00:00:00");
        lblJam.setFont(new Font("Monospaced", Font.BOLD, 14));
        infoKanan.add(lblStatusDb);
        infoKanan.add(lblOmzet);
        infoKanan.add(lblJam);

        header.add(lblJudul, BorderLayout.WEST);
        header.add(infoKanan, BorderLayout.EAST);
        getContentPane().add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(9, 1, 6, 6));
        form.setBackground(Color.WHITE);
        form.setPreferredSize(new Dimension(280, 0));
        form.setBorder(new CompoundBorder(
                new EmptyBorder(0, 12, 0, 0),
                new CompoundBorder(new LineBorder(new Color(230, 220, 210), 1, true),
                        new EmptyBorder(16, 16, 16, 16))));

        JLabel lblForm = new JLabel("Input Pesanan Baru");
        lblForm.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblForm.setForeground(ORANGE);

        txtNama = new JTextField();
        cbMenu = new JComboBox<>(namaMenu);
        spJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));

        JButton btnPesan = new JButton("Pesan & Masak");
        btnPesan.setBackground(ORANGE);
        btnPesan.setForeground(Color.WHITE);
        btnPesan.setFont(new Font("SansSerif", Font.BOLD, 13));

        JButton btnHapus = new JButton("Hapus Pesanan Terpilih");
        btnHapus.setForeground(Color.RED.darker());

        form.add(lblForm);
        form.add(new JLabel("Nama Pelanggan:"));
        form.add(txtNama);
        form.add(new JLabel("Pilih Menu:"));
        form.add(cbMenu);
        form.add(new JLabel("Jumlah Porsi:"));
        form.add(spJumlah);
        form.add(btnPesan);
        form.add(btnHapus);
        getContentPane().add(form, BorderLayout.WEST);

        JPanel panelTabel = new JPanel(new BorderLayout(0, 8));
        panelTabel.setBackground(Color.WHITE);
        panelTabel.setBorder(new CompoundBorder(
                new EmptyBorder(0, 0, 0, 12),
                new CompoundBorder(new LineBorder(new Color(230, 220, 210), 1, true),
                        new EmptyBorder(14, 14, 14, 14))));

        JLabel lblTabel = new JLabel("Daftar Pesanan & Status Dapur");
        lblTabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        panelTabel.add(lblTabel, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[] { "ID", "Pelanggan", "Menu", "Qty", "Total (Rp)", "Status" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabel = new JTable(model);
        tabel.setRowHeight(28);
        tabel.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());
        panelTabel.add(new JScrollPane(tabel), BorderLayout.CENTER);
        getContentPane().add(panelTabel, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setBackground(Color.WHITE);
        footer.setBorder(new CompoundBorder(
                new EmptyBorder(0, 12, 12, 12),
                new CompoundBorder(new LineBorder(new Color(230, 220, 210), 1, true),
                        new EmptyBorder(10, 16, 10, 16))));

        lblDapur = new JLabel("Dapur Siap (2 Koki Standby)");
        lblDapur.setFont(new Font("SansSerif", Font.BOLD, 13));
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(260, 22));
        progressBar.setForeground(ORANGE);

        footer.add(lblDapur, BorderLayout.WEST);
        footer.add(progressBar, BorderLayout.EAST);
        getContentPane().add(footer, BorderLayout.SOUTH);

        btnPesan.addActionListener(e -> prosesPesanan());
        txtNama.addActionListener(e -> prosesPesanan()); // Tekan Enter langsung pesan
        btnHapus.addActionListener(e -> hapusPesanan());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int pilih = JOptionPane.showConfirmDialog(GogoFamily.this,
                        "Keluar dari aplikasi GOGO Family?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
                if (pilih == JOptionPane.YES_OPTION) {
                    jamPool.shutdownNow();
                    dapurPool.shutdownNow();
                    dispose();
                    System.exit(0);
                }
            }
        });
    }

    private void mulaiThreadJam() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm:ss");
        jamPool.scheduleAtFixedRate(() -> {
            String waktu = LocalTime.now().format(fmt);
            SwingUtilities.invokeLater(() -> lblJam.setText(waktu));
        }, 0, 1, TimeUnit.SECONDS);
    }

    private synchronized void tambahOmzet(int nominal) {
        totalOmzet += nominal;
        int nilaiBaru = totalOmzet;
        SwingUtilities.invokeLater(() -> lblOmzet.setText(String.format("Omzet: Rp%,d", nilaiBaru)));
    }

    private void prosesPesanan() {
        String pelanggan = txtNama.getText().trim();
        if (pelanggan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama pelanggan harus diisi!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idx = cbMenu.getSelectedIndex();
        String menu = namaMenu[idx].split(" \\(")[0];
        int qty = (int) spJumlah.getValue();
        int total = hargaMenu[idx] * qty;

        int id = simpanKeDatabase(pelanggan, menu, qty, total);
        if (id == -1)
            id = idLokal++;

        int row = model.getRowCount();
        model.addRow(new Object[] { id, pelanggan, menu, qty, String.format("%,d", total), "Diproses" });
        txtNama.setText("");
        spJumlah.setValue(1);

        final int orderId = id;
        dapurPool.submit(() -> {
            String koki = Thread.currentThread().getName();
            try {
                for (int p = 25; p <= 100; p += 25) {
                    Thread.sleep(700);
                    final int persen = p;
                    SwingUtilities.invokeLater(() -> {
                        lblDapur.setText("[" + koki + "] Memasak pesanan #" + orderId + " (" + pelanggan + ")...");
                        progressBar.setValue(persen);
                    });
                }

                updateStatusDatabase(orderId, "Selesai");
                tambahOmzet(total);

                SwingUtilities.invokeLater(() -> {
                    if (row < model.getRowCount())
                        model.setValueAt("Selesai", row, 5);
                    lblDapur.setText("Pesanan #" + orderId + " (" + pelanggan + ") SELESAI!");
                });
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        });
    }

    private void hapusPesanan() {
        int row = tabel.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris pesanan yang mau dihapus.");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        hapusDariDatabase(id);
        model.removeRow(row);
    }

    private void muatDataDatabase() {
        dapurPool.submit(() -> {
            try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                    Statement st = c.createStatement();
                    ResultSet rs = st.executeQuery("SELECT * FROM pesanan ORDER BY id ASC")) {

                dbAktif = true;
                SwingUtilities.invokeLater(() -> {
                    lblStatusDb.setText("DB: Terhubung (db_gogo_family)");
                    model.setRowCount(0);
                });

                while (rs.next()) {
                    int id = rs.getInt("id"), qty = rs.getInt("jumlah"), total = rs.getInt("total");
                    String nama = rs.getString("pelanggan"), menu = rs.getString("menu"), stt = rs.getString("status");
                    if ("Selesai".equalsIgnoreCase(stt))
                        tambahOmzet(total);
                    SwingUtilities.invokeLater(
                            () -> model.addRow(new Object[] { id, nama, menu, qty, String.format("%,d", total), stt }));
                }
            } catch (SQLException e) {
                dbAktif = false;
                SwingUtilities.invokeLater(() -> lblStatusDb.setText("DB: Mode Offline"));
            }
        });
    }

    private int simpanKeDatabase(String pelanggan, String menu, int qty, int total) {
        if (!dbAktif)
            return -1;
        String sql = "INSERT INTO pesanan (pelanggan, menu, jumlah, total, status) VALUES (?, ?, ?, ?, 'Diproses')";
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pelanggan);
            ps.setString(2, menu);
            ps.setInt(3, qty);
            ps.setInt(4, total);
            ps.executeUpdate();
            ResultSet key = ps.getGeneratedKeys();
            if (key.next())
                return key.getInt(1);
        } catch (SQLException ignored) {
        }
        return -1;
    }

    private void updateStatusDatabase(int id, String status) {
        if (!dbAktif)
            return;
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                PreparedStatement ps = c.prepareStatement("UPDATE pesanan SET status=? WHERE id=?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException ignored) {
        }
    }

    private void hapusDariDatabase(int id) {
        if (!dbAktif)
            return;
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                PreparedStatement ps = c.prepareStatement("DELETE FROM pesanan WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ignored) {
        }
    }

    // Helper Styling & Warna Status Tabel
    private JLabel buatLabelHeader(String teks) {
        JLabel l = new JLabel(teks);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        return l;
    }

    static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            l.setFont(new Font("SansSerif", Font.BOLD, 12));
            if (!sel) {
                boolean selesai = "Selesai".equals(String.valueOf(val));
                l.setBackground(selesai ? new Color(232, 245, 233) : new Color(255, 243, 224));
                l.setForeground(selesai ? GREEN : ORANGE);
            }
            return l;
        }
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new GogoFamily().setVisible(true));
    }
}
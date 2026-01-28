import Koneksi.Koneksi;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;

public class MenuDashboard extends javax.swing.JFrame {

    private DefaultCategoryDataset dataset = new DefaultCategoryDataset();

    public MenuDashboard() {
        initComponents();
        setLocationRelativeTo(null);

        loadProdukTerlaris();
        loadProdukTerjual();
        loadPendapatan();
        loadChartPenjualan();
        loadTableProdukTerjual();
        loadTableKinerjaKasir();
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        jPanel1 = new JPanel();
        jPanel2 = new JPanel();
        jpCard = new JPanel();
        lblProdukTerlaris = new JLabel("-", SwingConstants.CENTER);

        jPanel3 = new JPanel();
        jLabel1 = new JLabel("Produk Terjual");
        jLabel5 = new JLabel("0", SwingConstants.CENTER);

        jPanel4 = new JPanel();
        jLabel4 = new JLabel("Pendapatan");
        jLabel6 = new JLabel("Rp 0", SwingConstants.CENTER);

        panelChart = new JPanel(new BorderLayout());

        jPanel5 = new JPanel(new BorderLayout());
        tblProdukTerjual = new JTable();
        jScrollPane1 = new JScrollPane(tblProdukTerjual);

        jPanel6 = new JPanel(new BorderLayout());
        tblKinerja = new JTable();
        jScrollPane2 = new JScrollPane(tblKinerja);

        jLabel2 = new JLabel("DASHBOARD", SwingConstants.CENTER);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLayout(new BorderLayout());

        // ===== HEADER =====
        jPanel1.setBackground(new Color(93, 64, 55));
        jPanel1.setPreferredSize(new Dimension(1200, 80));
        jLabel2.setForeground(Color.WHITE);
        jLabel2.setFont(new Font("Segoe UI", Font.BOLD, 24));
        jPanel1.add(jLabel2);

        // ===== CONTENT =====
        jPanel2.setBackground(new Color(250, 248, 245));
        jPanel2.setLayout(new BorderLayout(10, 10));

        JPanel panelCard = new JPanel(new GridLayout(1, 3, 20, 0));
        panelCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        panelCard.setOpaque(false);

        // CARD PRODUK TERLARIS
        jpCard.setBackground(new Color(93, 64, 55));
        jpCard.setLayout(new BorderLayout());
        lblProdukTerlaris.setForeground(Color.WHITE);
        lblProdukTerlaris.setFont(new Font("Segoe UI", Font.BOLD, 18));
        jpCard.add(new JLabel("Produk Terlaris", SwingConstants.CENTER), BorderLayout.NORTH);
        jpCard.add(lblProdukTerlaris, BorderLayout.CENTER);

        // CARD PRODUK TERJUAL
        jPanel3.setBackground(new Color(93, 64, 55));
        jPanel3.setLayout(new BorderLayout());
        jLabel1.setForeground(Color.WHITE);
        jLabel1.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel1.setFont(new Font("Segoe UI", Font.BOLD, 18));
        jLabel5.setForeground(Color.WHITE);
        jLabel5.setFont(new Font("Segoe UI", Font.BOLD, 24));
        jPanel3.add(jLabel1, BorderLayout.NORTH);
        jPanel3.add(jLabel5, BorderLayout.CENTER);

        // CARD PENDAPATAN (SUDAH TENGAH)
        jPanel4.setBackground(new Color(93, 64, 55));
        jPanel4.setLayout(new BorderLayout());
        jLabel4.setForeground(Color.WHITE);
        jLabel4.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel4.setFont(new Font("Segoe UI", Font.BOLD, 18));
        jLabel6.setForeground(Color.WHITE);
        jLabel6.setFont(new Font("Segoe UI", Font.BOLD, 24));
        jPanel4.add(jLabel4, BorderLayout.NORTH);
        jPanel4.add(jLabel6, BorderLayout.CENTER);

        panelCard.add(jpCard);
        panelCard.add(jPanel3);
        panelCard.add(jPanel4);

        // ===== CHART =====
        panelChart.setPreferredSize(new Dimension(600, 250));
        panelChart.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // ===== TABLE =====
        jPanel5.add(jScrollPane1, BorderLayout.CENTER);
        jPanel6.add(jScrollPane2, BorderLayout.CENTER);

        JPanel panelBottom = new JPanel(new GridLayout(1, 2, 10, 0));
        panelBottom.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        panelBottom.add(jPanel5);
        panelBottom.add(jPanel6);

        jPanel2.add(panelCard, BorderLayout.NORTH);
        jPanel2.add(panelChart, BorderLayout.CENTER);
        jPanel2.add(panelBottom, BorderLayout.SOUTH);

        add(jPanel1, BorderLayout.NORTH);
        add(jPanel2, BorderLayout.CENTER);
    }

    // ================= DATA =================

    private void loadProdukTerlaris() {
        String sql =
            "SELECT b.Nama_Barang, SUM(d.qty) total " +
            "FROM detail_transaksi d JOIN barang b ON d.id_produk=b.id_barang " +
            "GROUP BY d.id_produk ORDER BY total DESC LIMIT 1";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            lblProdukTerlaris.setText(rs.next() ? rs.getString(1) : "-");

        } catch (Exception e) {
            lblProdukTerlaris.setText("-");
        }
    }

    private void loadProdukTerjual() {
        try (Connection c = Koneksi.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT SUM(qty) FROM detail_transaksi")) {

            jLabel5.setText(r.next() ? r.getString(1) : "0");

        } catch (Exception e) {
            jLabel5.setText("0");
        }
    }

    private void loadPendapatan() {
        try (Connection c = Koneksi.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT SUM(subtotal) FROM detail_transaksi")) {

            NumberFormat rp = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
            jLabel6.setText(r.next() ? rp.format(r.getDouble(1)) : "Rp 0");

        } catch (Exception e) {
            jLabel6.setText("Rp 0");
        }
    }

    private void loadChartPenjualan() {
        dataset.clear();

        String sql =
            "SELECT t.tanggal_transaksi, SUM(d.subtotal) " +
            "FROM transaksi t JOIN detail_transaksi d ON t.id_transaksi=d.id_transaksi " +
            "GROUP BY t.tanggal_transaksi";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                dataset.addValue(rs.getDouble(2), "Pendapatan", rs.getDate(1));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        JFreeChart chart = ChartFactory.createLineChart(
            "Grafik Penjualan", "Tanggal", "Pendapatan", dataset
        );

        panelChart.removeAll();
        panelChart.add(new ChartPanel(chart), BorderLayout.CENTER);
        panelChart.revalidate();
        panelChart.repaint();
    }

    private void loadTableProdukTerjual() {
        DefaultTableModel m = new DefaultTableModel(
            new String[]{"Produk", "Qty", "Total"}, 0
        );

        try (Connection c = Koneksi.getConnection();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(
                 "SELECT b.Nama_Barang,SUM(d.qty),SUM(d.subtotal) " +
                 "FROM detail_transaksi d JOIN barang b ON d.id_produk=b.id_barang GROUP BY d.id_produk"
             )) {

            NumberFormat rp = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
            while (r.next()) {
                m.addRow(new Object[]{r.getString(1), r.getInt(2), rp.format(r.getDouble(3))});
            }
            tblProdukTerjual.setModel(m);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTableKinerjaKasir() {
        DefaultTableModel m = new DefaultTableModel(
            new String[]{"Nama Kasir", "Transaksi", "Status"}, 0
        );
        m.addRow(new Object[]{"Kasir A", 35, "Baik"});
        m.addRow(new Object[]{"Kasir B", 28, "Cukup"});
        m.addRow(new Object[]{"Kasir C", 42, "Sangat Baik"});
        tblKinerja.setModel(m);
    }

    // ===== VARIABLE =====
    private JPanel jPanel1, jPanel2, jPanel3, jPanel4, jPanel5, jPanel6, jpCard, panelChart;
    private JLabel jLabel1, jLabel2, jLabel4, jLabel5, jLabel6, lblProdukTerlaris;
    private JTable tblProdukTerjual, tblKinerja;
    private JScrollPane jScrollPane1, jScrollPane2;
}

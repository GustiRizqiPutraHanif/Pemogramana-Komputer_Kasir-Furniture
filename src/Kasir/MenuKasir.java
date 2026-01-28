/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Kasir;

import Koneksi.Koneksi;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;
import java.sql.*;
import javax.swing.table.DefaultTableCellRenderer;

/** 
 *
 * @author ASUS
 */
public class MenuKasir extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MenuKasir.class.getName());
    private int idKasir;
    /**
     * Creates new form MenuKasir
     */
    public MenuKasir(int idUser) {
    initComponents();        // ✅ WAJIB PALING ATAS
    initTableProduk();       // aman
    initTableKeranjang();    // aman
    loadProduk();            // aman
    formatKolomHarga();
    updateTotal();
    this.setLocationRelativeTo(null);
    this.idKasir = idUser;
}
    
    private void updateTotal() {
    double total = getTotalBelanja();
    NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    jLabel4.setText("TOTAL : " + rupiah.format(total));
}
    
    private boolean keranjangKosong() {
        DefaultTableModel model = (DefaultTableModel) TblKeranjang.getModel();
        return model.getRowCount() == 0;
    }

    public double getTotalBelanja() {
    double total = 0;
    DefaultTableModel model = (DefaultTableModel) TblKeranjang.getModel();

    for (int i = 0; i < model.getRowCount(); i++) {
        total += Double.parseDouble(model.getValueAt(i, 4).toString());
    }
    return total;
}


    public void transaksiSelesai(String metode) {
        JOptionPane.showMessageDialog(this,
                "Pembayaran berhasil\nMetode: " + metode,
                "TRANSAKSI SELESAI",
                JOptionPane.INFORMATION_MESSAGE);

        ((DefaultTableModel) TblKeranjang.getModel()).setRowCount(0);
    }

    void setVisible() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    // ================== INNER CLASS DIALOG PEMBAYARAN ==================

    class DialogPembayaran extends JDialog {

        JRadioButton rbCash, rbBank, rbQris;

        DialogPembayaran(JFrame parent) {
            super(parent, true);
            setTitle("Pilih Metode Pembayaran");
            setSize(350, 250);
            setLocationRelativeTo(parent);
            initUI();
        }

        private void initUI() {
            rbCash = new JRadioButton("Cash");
            rbBank = new JRadioButton("Transfer Bank");
            rbQris = new JRadioButton("QRIS");

            ButtonGroup group = new ButtonGroup();
            group.add(rbCash);
            group.add(rbBank);
            group.add(rbQris);

            JButton btnLanjut = new JButton("Lanjutkan");
            JButton btnBatal = new JButton("Batal");

            btnLanjut.addActionListener(e -> prosesPembayaran());
            btnBatal.addActionListener(e -> dispose());

            JPanel radioPanel = new JPanel(new GridLayout(3, 1));
            radioPanel.setBorder(BorderFactory.createTitledBorder("Metode Pembayaran"));
            radioPanel.add(rbCash);
            radioPanel.add(rbBank);
            radioPanel.add(rbQris);

            JPanel buttonPanel = new JPanel();
            buttonPanel.add(btnLanjut);
            buttonPanel.add(btnBatal);

            setLayout(new BorderLayout());
            add(radioPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }

        private void prosesPembayaran() {
            if (rbCash.isSelected()) {
                prosesCash();
            } else if (rbBank.isSelected()) {
                prosesBank();
            } else if (rbQris.isSelected()) {
                prosesQris();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Pilih metode pembayaran terlebih dahulu!");
            }
        }

        private void prosesCash() {
            String input = JOptionPane.showInputDialog(
                    this,
                    "Masukkan uang tunai:",
                    "Pembayaran Cash",
                    JOptionPane.PLAIN_MESSAGE);

            if (input == null) return;

            double bayar;
try {
    bayar = Double.parseDouble(input);
} catch (NumberFormatException e) {
    JOptionPane.showMessageDialog(this, "Input harus angka!");
    return;
}

        double total = getTotalBelanja();

        if (bayar < total) {
            JOptionPane.showMessageDialog(this, "Uang tidak mencukupi!");
            return;
        }

        double kembalian = bayar - total;

        simpanTransaksi("CASH");

        JOptionPane.showMessageDialog(this,
            "Pembayaran berhasil\n" +
            "Total : Rp " + total +
            "\nBayar : Rp " + bayar +
            "\nKembalian : Rp " + kembalian
        );

        DialogNota nota = new DialogNota(MenuKasir.this, "CASH", bayar);
        nota.setVisible(true);

        transaksiSelesai("CASH");
        dispose();


        }

        private void prosesBank() {
           double total = getTotalBelanja();
           JOptionPane.showMessageDialog(this,
            "TRANSFER BANK\n\n" +
            "BCA 1234567890\n" +
            "A/N TOKO FURNITURE\n\n" +
            "Total : Rp " + total
        );

        simpanTransaksi("BANK");
        DialogNota nota = new DialogNota((JFrame) getParent(), "BANK", total);
        nota.setVisible(true);
        transaksiSelesai("BANK");
        dispose();
}


        private void prosesQris() {
            double total = getTotalBelanja();
            JOptionPane.showMessageDialog(this,
                "SCAN QRIS\n\nTotal : Rp " + total
            );
    
            simpanTransaksi("QRIS");
            DialogNota nota = new DialogNota((JFrame) getParent(), "QRIS", total);
            nota.setVisible(true);
            transaksiSelesai("QRIS");
            dispose();
        }
    }
    
    public void simpanTransaksi(String metodePembayaran) {
    Connection conn = null;
    PreparedStatement psPenjualan = null;
    PreparedStatement psDetail = null;
    ResultSet rs = null;

    try {
        conn = Koneksi.getConnection();
        conn.setAutoCommit(false);

        // INSERT PENJUALAN
        String sqlPenjualan =
            "INSERT INTO tabel_penjualan " +
            "(tanggal, metode_pembayaran, total_harga, id_user) " +
            "VALUES (NOW(), ?, ?, ?)";

        psPenjualan = conn.prepareStatement(
            sqlPenjualan, Statement.RETURN_GENERATED_KEYS
        );

        psPenjualan.setString(1, metodePembayaran);
        psPenjualan.setDouble(2, getTotalBelanja());
        psPenjualan.setInt(3, idKasir);
        psPenjualan.executeUpdate();

        rs = psPenjualan.getGeneratedKeys();
        if (!rs.next()) {
            throw new SQLException("Gagal mendapatkan ID penjualan");
        }
        int idPenjualan = rs.getInt(1);

        // INSERT DETAIL
        String sqlDetail =
            "INSERT INTO tabel_detail_penjualan " +
            "(id_penjualan, id_barang, jumlah, harga_jual, subtotal) " +
            "VALUES (?, ?, ?, ?, ?)";

        psDetail = conn.prepareStatement(sqlDetail);

        DefaultTableModel model = (DefaultTableModel) TblKeranjang.getModel();
        for (int i = 0; i < model.getRowCount(); i++) {
            psDetail.setInt(1, idPenjualan);
            psDetail.setInt(2, Integer.parseInt(model.getValueAt(i, 0).toString()));
            psDetail.setInt(3, Integer.parseInt(model.getValueAt(i, 2).toString()));
            psDetail.setDouble(4, Double.parseDouble(model.getValueAt(i, 3).toString()));
            psDetail.setDouble(5, Double.parseDouble(model.getValueAt(i, 4).toString()));
            psDetail.addBatch();
        }

        psDetail.executeBatch();
        conn.commit();

    } catch (Exception e) {
        try { if (conn != null) conn.rollback(); } catch (SQLException ex) {}
        JOptionPane.showMessageDialog(this,
            "Gagal simpan transaksi:\n" + e.getMessage());
    }
}


    private void initTableProduk() {
    DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Nama Barang", "Harga", "Stok"}, 0
    );
    TblProduk.setModel(model);
}
    private void initTableKeranjang() {
    DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Nama", "Qty", "Harga", "Subtotal"}, 0
    );
    TblKeranjang.setModel(model);
}

    class DialogNota extends JDialog {

    DialogNota(JFrame parent, String metode, double bayar) {
        super(parent, "NOTA PEMBAYARAN", true);
        setSize(420, 520);
        setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10,10,10,10));

        JLabel judul = new JLabel("TOKO FURNITURE", SwingConstants.CENTER);
        judul.setFont(new Font("Segoe UI", Font.BOLD, 18));

        DefaultTableModel modelNota = new DefaultTableModel(
            new String[]{"Barang","Qty","Harga","Subtotal"}, 0
        );

        DefaultTableModel keranjang =
            (DefaultTableModel) TblKeranjang.getModel();

        for (int i=0;i<keranjang.getRowCount();i++){
            modelNota.addRow(new Object[]{
                keranjang.getValueAt(i,1),
                keranjang.getValueAt(i,2),
                keranjang.getValueAt(i,3),
                keranjang.getValueAt(i,4)
            });
        }

        JTable tbl = new JTable(modelNota);
        tbl.setEnabled(false);

        double total = getTotalBelanja();

        JPanel bawah = new JPanel(new GridLayout(4,1));
        bawah.add(new JLabel("Total : Rp " + total));
        bawah.add(new JLabel("Bayar : Rp " + bayar));
        bawah.add(new JLabel("Metode : " + metode));
        bawah.add(new JLabel("Terima kasih 🙏"));

        panel.add(judul, BorderLayout.NORTH);
        panel.add(new JScrollPane(tbl), BorderLayout.CENTER);
        panel.add(bawah, BorderLayout.SOUTH);

        add(panel);
    }
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        TblProduk = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        TblKeranjang = new javax.swing.JTable();
        btnHapus = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        jSeparator1 = new javax.swing.JSeparator();
        BtnPembayaran = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        BtnKeranjang = new javax.swing.JButton();
        lblLogo = new javax.swing.JLabel();
        btnRiwayat = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setSize(new java.awt.Dimension(1100, 700));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(93, 64, 55));

        jPanel3.setBackground(new java.awt.Color(250, 248, 245));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setLayout(new java.awt.BorderLayout());

        TblProduk.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID", "Nama Barang", "Harga Jual", "Stok"
            }
        ));
        jScrollPane1.setViewportView(TblProduk);

        jPanel2.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel3.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 50, 510, 480));

        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        TblKeranjang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Nama", "Qty", "Harga", "Subtotal"
            }
        ));
        jScrollPane3.setViewportView(TblKeranjang);

        jPanel4.add(jScrollPane3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 470, 250));

        btnHapus.setBackground(new java.awt.Color(198, 40, 40));
        btnHapus.setForeground(new java.awt.Color(255, 255, 255));
        btnHapus.setText("HAPUS BARANG");
        btnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusActionPerformed(evt);
            }
        });
        jPanel4.add(btnHapus, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 270, 160, 30));

        jPanel3.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 50, 470, 310));

        jPanel5.setBackground(new java.awt.Color(215, 204, 180));

        jSeparator1.setBackground(new java.awt.Color(0, 0, 0));
        jSeparator1.setForeground(new java.awt.Color(0, 0, 0));

        BtnPembayaran.setBackground(new java.awt.Color(93, 64, 55));
        BtnPembayaran.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        BtnPembayaran.setForeground(new java.awt.Color(255, 255, 255));
        BtnPembayaran.setText("PROSES PEMBAYARAN (CHECKOUT)");
        BtnPembayaran.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPembayaranActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(93, 64, 55));
        jLabel4.setText("TOTAL : RP");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator1)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap(22, Short.MAX_VALUE)
                .addComponent(BtnPembayaran)
                .addContainerGap())
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 234, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(101, 101, 101)
                .addComponent(BtnPembayaran, javax.swing.GroupLayout.DEFAULT_SIZE, 56, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel3.add(jPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 370, 470, 220));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(93, 64, 55));
        jLabel1.setText("KERANJANG BELANJA");
        jPanel3.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 10, -1, -1));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(93, 64, 55));
        jLabel2.setText("KATALOG FURNITURE");
        jPanel3.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 10, -1, -1));

        BtnKeranjang.setBackground(new java.awt.Color(93, 64, 55));
        BtnKeranjang.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        BtnKeranjang.setForeground(new java.awt.Color(255, 255, 255));
        BtnKeranjang.setText("TAMBAHKAN KE KERANJANG>>>");
        BtnKeranjang.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnKeranjangActionPerformed(evt);
            }
        });
        jPanel3.add(BtnKeranjang, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 540, 510, 40));

        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/kelompok1/Img/logo_150x150.png"))); // NOI18N

        btnRiwayat.setBackground(new java.awt.Color(120, 85, 75));
        btnRiwayat.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnRiwayat.setForeground(new java.awt.Color(255, 255, 255));
        btnRiwayat.setText("RIWAYAT PEMBELIAN >>>");
        btnRiwayat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRiwayatActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 1170, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnRiwayat)
                .addGap(89, 89, 89))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(9, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(btnRiwayat, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 591, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1130, 700));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnPembayaranActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPembayaranActionPerformed
    if (keranjangKosong()) {
        JOptionPane.showMessageDialog(this, 
            "Keranjang masih kosong!");
        return;
    }
    
    
    
    DialogPembayaran dialog = new DialogPembayaran(this);
    dialog.setVisible(true);
    }//GEN-LAST:event_BtnPembayaranActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
    int row = TblKeranjang.getSelectedRow();
    if (row >= 0) {
        ((DefaultTableModel) TblKeranjang.getModel()).removeRow(row);
        updateTotal(); // ⭐ WAJIB
    } else {
        JOptionPane.showMessageDialog(this,
            "Pilih barang yang ingin dihapus!");
    }
    }//GEN-LAST:event_btnHapusActionPerformed

    private void BtnKeranjangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeranjangActionPerformed
    int row = TblProduk.getSelectedRow();
    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Pilih barang terlebih dahulu!");
        return;
    }

    DefaultTableModel modelProduk = (DefaultTableModel) TblProduk.getModel();
    DefaultTableModel modelKeranjang = (DefaultTableModel) TblKeranjang.getModel();

    int id = Integer.parseInt(modelProduk.getValueAt(row, 0).toString());
    String nama = modelProduk.getValueAt(row, 1).toString();
    double harga = (double) modelProduk.getValueAt(row, 2);

    String qtyStr = JOptionPane.showInputDialog(this, "Masukkan jumlah:");
    if (qtyStr == null) return;

    int qty = Integer.parseInt(qtyStr);
    double subtotal = harga * qty;

    modelKeranjang.addRow(new Object[]{
        id, nama, qty, harga, subtotal
    });

    updateTotal();
    }//GEN-LAST:event_BtnKeranjangActionPerformed

    private void btnRiwayatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRiwayatActionPerformed
    new MenuRiwayat().setVisible(true);
    this.dispose();
    }//GEN-LAST:event_btnRiwayatActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new MenuKasir(1).setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnKeranjang;
    private javax.swing.JButton BtnPembayaran;
    private javax.swing.JTable TblKeranjang;
    private javax.swing.JTable TblProduk;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnRiwayat;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lblLogo;
    // End of variables declaration//GEN-END:variables

    private void loadProduk() {
    DefaultTableModel model = (DefaultTableModel) TblProduk.getModel();
    model.setRowCount(0);

    try (Connection conn = Koneksi.getConnection();
         Statement st = conn.createStatement();
         ResultSet rs = st.executeQuery(
            "SELECT id_barang, Nama_Barang, Harga_Jual, Stok FROM tabel_barang"
         )) {

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("id_barang"),
                rs.getString("Nama_Barang"),
                rs.getDouble("Harga_Jual"),
                rs.getInt("Stok")
            });
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
}


   private void formatKolomHarga() {
    NumberFormat rupiah =
        NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    // Produk
    TblProduk.getColumnModel().getColumn(2)
        .setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                if (value instanceof Number) {
                    setText(rupiah.format(value));
                }
                setHorizontalAlignment(RIGHT);
            }
        });

    // Keranjang: Harga
    TblKeranjang.getColumnModel().getColumn(3)
        .setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                if (value instanceof Number) {
                    setText(rupiah.format(value));
                }
                setHorizontalAlignment(RIGHT);
            }
        });

    // Keranjang: Subtotal
    TblKeranjang.getColumnModel().getColumn(4)
        .setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                if (value instanceof Number) {
                    setText(rupiah.format(value));
                }
                setHorizontalAlignment(RIGHT);
            }
        });
}

}

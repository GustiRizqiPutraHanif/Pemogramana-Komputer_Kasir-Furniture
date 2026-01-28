/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Koneksi;
import java.sql.Connection;
/**
 *
 * @author ASUS
 */
public class TesKoneksi {
    public static void main(String[] args) {
        try {
            Connection conn = Koneksi.getConnection();
            if (conn != null) {
                System.out.println("Tes koneksi sukses!");
            }
        } catch (Exception e) {
        }
    }
}

package controller;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PelayananController {

    private Connection connect() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/bengkelin", "root", "");
    }

    public List<String[]> getPelangganList() {
        List<String[]> list = new ArrayList<>();
        String query = "SELECT id, nama, nomor_telepon FROM pelanggan";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                list.add(new String[]{rs.getString("id"), rs.getString("nama") + " — " + rs.getString("nomor_telepon")});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<String[]> getKendaraanByPelanggan(int idPelanggan) {
        List<String[]> list = new ArrayList<>();
        String query = "SELECT id, nomor_polisi, merek_motor, tipe_motor FROM kendaraan WHERE id_pelanggan = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, idPelanggan);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{rs.getString("id"), rs.getString("nomor_polisi") + " · " + rs.getString("merek_motor") + " " + rs.getString("tipe_motor")});
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<String[]> getProdukList() {
        List<String[]> list = new ArrayList<>();
        String query = "SELECT id, merek_ban, tipe_ban, ukuran_ban, stok FROM produk WHERE stok > 0";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                list.add(new String[]{rs.getString("id"), rs.getString("merek_ban") + " " + rs.getString("tipe_ban") + " · " + rs.getString("ukuran_ban") + " (Stok: " + rs.getInt("stok") + ")"});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public String generateNomorAntrean() {
        String nomorAntrean = "A001";
        String query = "SELECT nomor_antrean FROM pelayanan WHERE tanggal = CURDATE() ORDER BY id DESC LIMIT 1";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                String lastAntrean = rs.getString("nomor_antrean");
                int num = Integer.parseInt(lastAntrean.substring(1)) + 1;
                nomorAntrean = String.format("A%03d", num);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return nomorAntrean;
    }

    public boolean simpanPelayanan(int idPelanggan, int idKendaraan, int idProduk, int qty, String nomorAntrean) {
        String query = "INSERT INTO pelayanan (tanggal, id_pelanggan, id_kendaraan, id_produk, qty, nomor_antrean, waktu_masuk, status) " +
                       "VALUES (CURDATE(), ?, ?, ?, ?, ?, CURTIME(), 'Menunggu')";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, idPelanggan);
            pstmt.setInt(2, idKendaraan);
            pstmt.setInt(3, idProduk);
            pstmt.setInt(4, qty);
            pstmt.setString(5, nomorAntrean);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
package dao;

import database.DbHelper;
import model.Bilet;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BiletDAO {

    private LogDAO logDAO = new LogDAO();

    public boolean biletAl(int kullaniciId, int etkinlikId, int adet) {
        String sql = "INSERT INTO Biletler (KullaniciId, EtkinlikId) VALUES (?, ?)";
        String updateKontenjan = "UPDATE Etkinlikler SET Kontenjan = Kontenjan - ? WHERE Id = ? AND Kontenjan >= ?";
        
        Connection conn = null;
        try {
            conn = DbHelper.getConnection();
            conn.setAutoCommit(false); // Transaction başlat

            // Önce kontenjan düş
            try (PreparedStatement pstmtUpdate = conn.prepareStatement(updateKontenjan)) {
                pstmtUpdate.setInt(1, adet);
                pstmtUpdate.setInt(2, etkinlikId);
                pstmtUpdate.setInt(3, adet);
                int affected = pstmtUpdate.executeUpdate();
                if (affected == 0) {
                    conn.rollback();
                    return false; // Kontenjan yok
                }
            }

            // Biletleri oluştur
            try (PreparedStatement pstmtInsert = conn.prepareStatement(sql)) {
                for (int i = 0; i < adet; i++) {
                    pstmtInsert.setInt(1, kullaniciId);
                    pstmtInsert.setInt(2, etkinlikId);
                    pstmtInsert.addBatch();
                }
                pstmtInsert.executeBatch();
            }

            conn.commit();
            
            // Loglama (Transaction başarılı olduktan sonra)
            logDAO.logEkle(kullaniciId, "Bilet Satın Alma", "Etkinlik ID: " + etkinlikId + ", Adet: " + adet, etkinlikId, null);
            
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
        return false;
    }

    public List<Bilet> kullaniciBiletleriniGetir(int kullaniciId) {
        List<Bilet> liste = new ArrayList<>();
        String sql = "SELECT b.*, e.EtkinlikAdi, e.Tarih as EtkinlikTarihi, e.Ucret, m.MekanAdi " +
                     "FROM Biletler b " +
                     "JOIN Etkinlikler e ON b.EtkinlikId = e.Id " +
                     "JOIN Mekanlar m ON e.MekanId = m.Id " +
                     "WHERE b.KullaniciId = ? " +
                     "ORDER BY b.SatinAlmaTarihi DESC";
        
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, kullaniciId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Bilet b = new Bilet();
                    b.setId(rs.getInt("Id"));
                    b.setKullaniciId(rs.getInt("KullaniciId"));
                    b.setEtkinlikId(rs.getInt("EtkinlikId"));
                    b.setSatinAlmaTarihi(rs.getTimestamp("SatinAlmaTarihi"));
                    b.setDurum(rs.getString("Durum"));
                    b.setEtkinlikAdi(rs.getString("EtkinlikAdi"));
                    b.setEtkinlikTarihi(rs.getTimestamp("EtkinlikTarihi"));
                    b.setMekanAdi(rs.getString("MekanAdi"));
                    b.setUcret(rs.getDouble("Ucret"));
                    liste.add(b);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    public boolean biletIptalEt(int biletId) {
        // İptal edilirken kontenjanı geri artırmak mantıklı olur.
        String sqlDurum = "UPDATE Biletler SET Durum = 'IPTAL' WHERE Id = ? AND Durum = 'AKTIF'";
        String sqlEtkinlikId = "SELECT EtkinlikId, KullaniciId FROM Biletler WHERE Id = ?";
        String sqlKontenjan = "UPDATE Etkinlikler SET Kontenjan = Kontenjan + 1 WHERE Id = ?";
        
        Connection conn = null;
        try {
            conn = DbHelper.getConnection();
            conn.setAutoCommit(false);
            
            int etkinlikId = 0;
            int kullaniciId = 0;
            
            // Bilet bilgilerini al
            try (PreparedStatement pstmt = conn.prepareStatement(sqlEtkinlikId)) {
                pstmt.setInt(1, biletId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    etkinlikId = rs.getInt("EtkinlikId");
                    kullaniciId = rs.getInt("KullaniciId");
                } else {
                    return false; // Bilet bulunamadı
                }
            }

            // Durumu güncelle
            try (PreparedStatement pstmt = conn.prepareStatement(sqlDurum)) {
                pstmt.setInt(1, biletId);
                int affected = pstmt.executeUpdate();
                if (affected == 0) {
                    conn.rollback();
                    return false; // Zaten iptal veya yok
                }
            }
            
            // Kontenjanı artır
            try (PreparedStatement pstmt = conn.prepareStatement(sqlKontenjan)) {
                pstmt.setInt(1, etkinlikId);
                pstmt.executeUpdate();
            }

            conn.commit();
            
            // Loglama
            logDAO.logEkle(kullaniciId, "Bilet İptali", "Bilet iptal edildi", etkinlikId, biletId);
            
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
        return false;
    }
}

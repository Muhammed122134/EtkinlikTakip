package dao;

import database.DbHelper;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Types;

public class LogDAO {

    // Eski metodun imzasını koruyarak (overload) geriye dönük uyumluluk sağlıyoruz
    public void logEkle(int kullaniciId, String islem, String detay) {
        logEkle(kullaniciId, islem, detay, null, null);
    }

    public void logEkle(int kullaniciId, String islem, String detay, Integer etkinlikId, Integer biletId) {
        String sql = "INSERT INTO Loglar (KullaniciId, Islem, Detay, EtkinlikId, BiletId) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, kullaniciId);
            pstmt.setString(2, islem);
            pstmt.setString(3, detay);
            
            if (etkinlikId != null) {
                pstmt.setInt(4, etkinlikId);
            } else {
                pstmt.setNull(4, Types.INTEGER);
            }
            
            if (biletId != null) {
                pstmt.setInt(5, biletId);
            } else {
                pstmt.setNull(5, Types.INTEGER);
            }
            
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Object[]> tumLoglariGetir() {
        List<Object[]> liste = new ArrayList<>();
        // Loglar tablosunu Kullanicilar ve Etkinlikler ile JOIN yapıyoruz
        String sql = "SELECT L.Id, K.Ad + ' ' + K.Soyad as AdSoyad, L.Islem, L.Detay, L.Tarih, E.EtkinlikAdi " +
                     "FROM Loglar L " +
                     "LEFT JOIN Kullanicilar K ON L.KullaniciId = K.Id " +
                     "LEFT JOIN Etkinlikler E ON L.EtkinlikId = E.Id " +
                     "ORDER BY L.Tarih DESC";
        
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                Object[] row = new Object[5];
                row[0] = rs.getInt("Id");
                row[1] = rs.getString("AdSoyad");
                if (row[1] == null) row[1] = "Silinmiş Kullanıcı / Sistem";
                row[2] = rs.getString("Islem");
                
                String detay = rs.getString("Detay");
                String etkinlikAdi = rs.getString("EtkinlikAdi");
                
                // Detay sütununa Etkinlik adını da ekleyerek gösterelim
                if (etkinlikAdi != null) {
                    row[3] = detay + " [Etkinlik: " + etkinlikAdi + "]";
                } else {
                    row[3] = detay;
                }
                
                row[4] = rs.getTimestamp("Tarih");
                liste.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }
}

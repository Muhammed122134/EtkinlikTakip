package dao;

import database.DbHelper;
import model.Etkinlik;
import model.Kategori;
import model.Sehir;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EtkinlikDAO {
    
    private LogDAO logDAO = new LogDAO();

    public List<Etkinlik> tumEtkinlikleriGetir() {
        List<Etkinlik> liste = new ArrayList<>();
        String sql = "SELECT e.*, k.KategoriAdi, m.MekanAdi, s.SehirAdi " +
                     "FROM Etkinlikler e " +
                     "JOIN Kategoriler k ON e.KategoriId = k.Id " +
                     "JOIN Mekanlar m ON e.MekanId = m.Id " +
                     "JOIN Sehirler s ON m.SehirId = s.Id " +
                     "ORDER BY e.Tarih ASC";
        
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                Etkinlik et = new Etkinlik();
                et.setId(rs.getInt("Id"));
                et.setEtkinlikAdi(rs.getString("EtkinlikAdi"));
                et.setKategoriId(rs.getInt("KategoriId"));
                et.setKategoriAdi(rs.getString("KategoriAdi"));
                et.setMekanId(rs.getInt("MekanId"));
                et.setMekanAdi(rs.getString("MekanAdi"));
                et.setSehirAdi(rs.getString("SehirAdi"));
                et.setTarih(rs.getTimestamp("Tarih"));
                et.setUcret(rs.getDouble("Ucret"));
                et.setKontenjan(rs.getInt("Kontenjan"));
                liste.add(et);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    public List<Etkinlik> filtrele(String sehir, String kategori, String arama) {
        List<Etkinlik> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                     "SELECT e.*, k.KategoriAdi, m.MekanAdi, s.SehirAdi " +
                     "FROM Etkinlikler e " +
                     "JOIN Kategoriler k ON e.KategoriId = k.Id " +
                     "JOIN Mekanlar m ON e.MekanId = m.Id " +
                     "JOIN Sehirler s ON m.SehirId = s.Id " +
                     "WHERE 1=1 ");
        
        if (sehir != null && !sehir.isEmpty() && !sehir.equals("Tüm Şehirler")) {
            sql.append("AND s.SehirAdi = ? ");
        }
        if (kategori != null && !kategori.isEmpty() && !kategori.equals("Tüm Kategoriler")) {
            sql.append("AND k.KategoriAdi = ? ");
        }
        if (arama != null && !arama.isEmpty()) {
            sql.append("AND e.EtkinlikAdi LIKE ? ");
        }
        
        sql.append("ORDER BY e.Tarih ASC");

        try (Connection conn = DbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            
            int index = 1;
            if (sehir != null && !sehir.isEmpty() && !sehir.equals("Tüm Şehirler")) {
                pstmt.setString(index++, sehir);
            }
            if (kategori != null && !kategori.isEmpty() && !kategori.equals("Tüm Kategoriler")) {
                pstmt.setString(index++, kategori);
            }
            if (arama != null && !arama.isEmpty()) {
                pstmt.setString(index++, "%" + arama + "%");
            }
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Etkinlik et = new Etkinlik();
                    et.setId(rs.getInt("Id"));
                    et.setEtkinlikAdi(rs.getString("EtkinlikAdi"));
                    et.setKategoriId(rs.getInt("KategoriId"));
                    et.setKategoriAdi(rs.getString("KategoriAdi"));
                    et.setMekanId(rs.getInt("MekanId"));
                    et.setMekanAdi(rs.getString("MekanAdi"));
                    et.setSehirAdi(rs.getString("SehirAdi"));
                    et.setTarih(rs.getTimestamp("Tarih"));
                    et.setUcret(rs.getDouble("Ucret"));
                    et.setKontenjan(rs.getInt("Kontenjan"));
                    liste.add(et);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    public boolean etkinlikEkle(Etkinlik e, int adminId) {
        String sql = "INSERT INTO Etkinlikler (EtkinlikAdi, KategoriId, MekanId, Tarih, Ucret, Kontenjan) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, e.getEtkinlikAdi());
            pstmt.setInt(2, e.getKategoriId());
            pstmt.setInt(3, e.getMekanId());
            pstmt.setTimestamp(4, new Timestamp(e.getTarih().getTime()));
            pstmt.setDouble(5, e.getUcret());
            pstmt.setInt(6, e.getKontenjan());
            
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                // Eklenen ID'yi al
                try (ResultSet rsKeys = pstmt.getGeneratedKeys()) {
                    if (rsKeys.next()) {
                        int newId = rsKeys.getInt(1);
                        e.setId(newId); // Nesneye de set edelim
                        // Logla
                        logDAO.logEkle(adminId, "Etkinlik Ekleme", "Etkinlik: " + e.getEtkinlikAdi(), newId, null);
                    } else {
                        // ID alınamazsa null geç
                        logDAO.logEkle(adminId, "Etkinlik Ekleme", "Etkinlik: " + e.getEtkinlikAdi());
                    }
                }
                return true;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return false;
    }

    public boolean etkinlikSil(int id, int adminId) {
        String etkinlikAdi = "";
        // Silmeden önce adını alalım (Log için)
        String sqlSelect = "SELECT EtkinlikAdi FROM Etkinlikler WHERE Id = ?";
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlSelect)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                etkinlikAdi = rs.getString("EtkinlikAdi");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        Connection conn = null;
        try {
            conn = DbHelper.getConnection();
            conn.setAutoCommit(false); // Transaction başlat

            // Önce bağlı biletleri sil
            String sqlBiletSil = "DELETE FROM Biletler WHERE EtkinlikId = ?";
            try (PreparedStatement pstmtBilet = conn.prepareStatement(sqlBiletSil)) {
                pstmtBilet.setInt(1, id);
                pstmtBilet.executeUpdate();
            }

            // Sonra etkinliği sil
            String sqlEtkinlikSil = "DELETE FROM Etkinlikler WHERE Id = ?";
            try (PreparedStatement pstmtEtkinlik = conn.prepareStatement(sqlEtkinlikSil)) {
                pstmtEtkinlik.setInt(1, id);
                int affected = pstmtEtkinlik.executeUpdate();
                
                if (affected > 0) {
                    // Etkinlik silindi, FK kaldırıldığı için ID'yi loglayabiliriz.
                    logDAO.logEkle(adminId, "Etkinlik Silme", "Silinen Etkinlik: " + etkinlikAdi, id, null);
                    conn.commit(); // Başarılıysa onayla
                    return true;
                }
            }
            conn.rollback(); // Başarısızsa geri al
        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            ex.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // Varsayılana döndür
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return false;
    }

    public boolean etkinlikGuncelle(Etkinlik e, int adminId) {
        String sql = "UPDATE Etkinlikler SET EtkinlikAdi=?, KategoriId=?, MekanId=?, Tarih=?, Ucret=?, Kontenjan=? WHERE Id=?";
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, e.getEtkinlikAdi());
            pstmt.setInt(2, e.getKategoriId());
            pstmt.setInt(3, e.getMekanId());
            pstmt.setTimestamp(4, new Timestamp(e.getTarih().getTime()));
            pstmt.setDouble(5, e.getUcret());
            pstmt.setInt(6, e.getKontenjan());
            pstmt.setInt(7, e.getId());
            
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                logDAO.logEkle(adminId, "Etkinlik Güncelleme", "Etkinlik güncellendi: " + e.getEtkinlikAdi(), e.getId(), null);
                return true;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return false;
    }
    
    public List<Sehir> getSehirler() {
        List<Sehir> liste = new ArrayList<>();
        String sql = "SELECT * FROM Sehirler ORDER BY SehirAdi";
        try (Connection conn = DbHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(new Sehir(rs.getInt("Id"), rs.getString("SehirAdi")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    public List<Kategori> getKategoriler() {
        List<Kategori> liste = new ArrayList<>();
        String sql = "SELECT * FROM Kategoriler ORDER BY KategoriAdi";
        try (Connection conn = DbHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(new Kategori(rs.getInt("Id"), rs.getString("KategoriAdi")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }
}

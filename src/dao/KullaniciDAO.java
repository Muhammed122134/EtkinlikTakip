package dao;

import database.DbHelper;
import model.Kullanici;

import java.sql.*;

public class KullaniciDAO {
    
    private LogDAO logDAO = new LogDAO();

    public Kullanici girisYap(String email, String sifre) {
        String sql = "SELECT * FROM Kullanicilar WHERE Email = ? AND Sifre = ?";
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email);
            pstmt.setString(2, sifre);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Kullanici k = new Kullanici(
                        rs.getInt("Id"),
                        rs.getString("Ad"),
                        rs.getString("Soyad"),
                        rs.getString("TcNo"),
                        rs.getString("Email"),
                        rs.getString("Telefon"),
                        rs.getString("Sifre"),
                        rs.getString("Rol")
                    );
                    logDAO.logEkle(k.getId(), "Giriş", "Kullanıcı giriş yaptı.");
                    return k;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean kayitOl(Kullanici k) {
        String sql = "INSERT INTO Kullanicilar (Ad, Soyad, TcNo, Email, Telefon, Sifre, Rol) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, k.getAd());
            pstmt.setString(2, k.getSoyad());
            pstmt.setString(3, k.getTcNo());
            pstmt.setString(4, k.getEmail());
            pstmt.setString(5, k.getTelefon());
            pstmt.setString(6, k.getSifre());
            pstmt.setString(7, k.getRol());
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int newId = rs.getInt(1);
                        k.setId(newId);
                        logDAO.logEkle(newId, "Kayıt", "Yeni kullanıcı kaydı: " + k.getEmail());
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean profilGuncelle(Kullanici k) {
        String sql = "UPDATE Kullanicilar SET Telefon = ?, Email = ?, Sifre = ? WHERE Id = ?";
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, k.getTelefon());
            pstmt.setString(2, k.getEmail());
            pstmt.setString(3, k.getSifre());
            pstmt.setInt(4, k.getId());
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                logDAO.logEkle(k.getId(), "Güncelleme", "Profil güncellendi.");
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}

package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.sql.Date;
import java.util.Calendar;

public class DataSeeder {

    public static void main(String[] args) {
        System.out.println("Veri ekleme işlemi başlatılıyor...");
        seedSehirler();
        seedMekanlar();
        seedEtkinlikler();
        System.out.println("Veri ekleme işlemi tamamlandı!");
    }

    private static void seedSehirler() {
        String[] sehirler = {
            "Adana", "Adıyaman", "Afyonkarahisar", "Ağrı", "Amasya", "Ankara", "Antalya", "Artvin", "Aydın", "Balıkesir",
            "Bilecik", "Bingöl", "Bitlis", "Bolu", "Burdur", "Bursa", "Çanakkale", "Çankırı", "Çorum", "Denizli",
            "Diyarbakır", "Edirne", "Elazığ", "Erzincan", "Erzurum", "Eskişehir", "Gaziantep", "Giresun", "Gümüşhane", "Hakkari",
            "Hatay", "Isparta", "Mersin", "İstanbul", "İzmir", "Kars", "Kastamonu", "Kayseri", "Kırklareli", "Kırşehir",
            "Kocaeli", "Konya", "Kütahya", "Malatya", "Manisa", "Kahramanmaraş", "Mardin", "Muğla", "Muş", "Nevşehir",
            "Niğde", "Ordu", "Rize", "Sakarya", "Samsun", "Siirt", "Sinop", "Sivas", "Tekirdağ", "Tokat",
            "Trabzon", "Tunceli", "Şanlıurfa", "Uşak", "Van", "Yozgat", "Zonguldak", "Aksaray", "Bayburt", "Karaman",
            "Kırıkkale", "Batman", "Şırnak", "Bartın", "Ardahan", "Iğdır", "Yalova", "Karabük", "Kilis", "Osmaniye", "Düzce"
        };

        try (Connection conn = DbHelper.getConnection()) {
            String checkSql = "SELECT COUNT(*) FROM Sehirler WHERE SehirAdi = ?";
            String insertSql = "INSERT INTO Sehirler (SehirAdi) VALUES (?)";

            for (String sehir : sehirler) {
                try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                    checkStmt.setString(1, sehir);
                    ResultSet rs = checkStmt.executeQuery();
                    rs.next();
                    if (rs.getInt(1) == 0) {
                        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                            insertStmt.setString(1, sehir);
                            insertStmt.executeUpdate();
                            System.out.println(sehir + " eklendi.");
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void seedMekanlar() {
        try (Connection conn = DbHelper.getConnection()) {
            String selectSehirler = "SELECT Id, SehirAdi FROM Sehirler";
            String insertMekan = "INSERT INTO Mekanlar (MekanAdi, Adres, SehirId) VALUES (?, ?, ?)";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(selectSehirler);
            
            List<Integer> sehirIds = new ArrayList<>();
            List<String> sehirAdlari = new ArrayList<>();
            
            while (rs.next()) {
                sehirIds.add(rs.getInt("Id"));
                sehirAdlari.add(rs.getString("SehirAdi"));
            }

            PreparedStatement ps = conn.prepareStatement(insertMekan);
            
            for (int i = 0; i < sehirIds.size(); i++) {
                int sehirId = sehirIds.get(i);
                String sehirAdi = sehirAdlari.get(i);
                
                // Kontrol etmeden ekliyoruz, unique constraint yoksa duplicate olabilir ama demo için ok.
                // Daha güvenli olması için try-catch
                try {
                    ps.setString(1, sehirAdi + " Kültür Merkezi");
                    ps.setString(2, "Merkez Mah. No:1 " + sehirAdi);
                    ps.setInt(3, sehirId);
                    ps.executeUpdate();
                } catch(Exception e) {}

                try {
                    ps.setString(1, sehirAdi + " Spor Salonu");
                    ps.setString(2, "Gençlik Cad. No:5 " + sehirAdi);
                    ps.setInt(3, sehirId);
                    ps.executeUpdate();
                } catch(Exception e) {}

                try {
                    ps.setString(1, sehirAdi + " Açıkhava Sahnesi");
                    ps.setString(2, "Sahil Yolu " + sehirAdi);
                    ps.setInt(3, sehirId);
                    ps.executeUpdate();
                } catch(Exception e) {}
            }
            System.out.println("Mekanlar eklendi.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void seedEtkinlikler() {
        Random random = new Random();
        try (Connection conn = DbHelper.getConnection()) {
            // ID'leri çek
            List<Integer> mekanIds = new ArrayList<>();
            List<Integer> kategoriIds = new ArrayList<>();
            List<String> kategoriAdlari = new ArrayList<>();

            Statement stmt = conn.createStatement();
            ResultSet rsMekan = stmt.executeQuery("SELECT Id FROM Mekanlar");
            while (rsMekan.next()) mekanIds.add(rsMekan.getInt(1));
            
            Statement stmt2 = conn.createStatement();
            ResultSet rsKat = stmt2.executeQuery("SELECT Id, KategoriAdi FROM Kategoriler");
            while (rsKat.next()) {
                kategoriIds.add(rsKat.getInt("Id"));
                kategoriAdlari.add(rsKat.getString("KategoriAdi"));
            }

            if (mekanIds.isEmpty() || kategoriIds.isEmpty()) return;

            String insertSql = "INSERT INTO Etkinlikler (EtkinlikAdi, KategoriId, MekanId, Tarih, Ucret, Kontenjan) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(insertSql);

            for (int i = 0; i < 500; i++) {
                int rMekanIndex = random.nextInt(mekanIds.size());
                int rKatIndex = random.nextInt(kategoriIds.size());
                
                int mekanId = mekanIds.get(rMekanIndex);
                int kategoriId = kategoriIds.get(rKatIndex);
                String katAdi = kategoriAdlari.get(rKatIndex);

                String etkinlikAdi = generateEtkinlikAdi(katAdi, i);
                
                // Tarih (Bugünden itibaren 90 gün içinde)
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.DAY_OF_YEAR, random.nextInt(90) + 1);
                cal.set(Calendar.HOUR_OF_DAY, 18 + random.nextInt(4)); // 18:00 - 22:00 arası
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                
                double ucret = 50 + random.nextInt(450); // 50-500 TL
                int kontenjan = 100 + random.nextInt(900); // 100-1000 Kişi

                ps.setString(1, etkinlikAdi);
                ps.setInt(2, kategoriId);
                ps.setInt(3, mekanId);
                ps.setTimestamp(4, new java.sql.Timestamp(cal.getTimeInMillis()));
                ps.setDouble(5, ucret);
                ps.setInt(6, kontenjan);
                
                ps.addBatch();
                
                if (i % 100 == 0) ps.executeBatch();
            }
            ps.executeBatch();
            System.out.println("Etkinlikler eklendi.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static String generateEtkinlikAdi(String kategori, int i) {
        String[] sifatlar = {"Büyük", "Muhteşem", "Geleneksel", "Uluslararası", "Yerel", "Gençlik", "Bahar", "Kış"};
        String[] ekler = {"Festivali", "Gecesi", "Buluşması", "Şenliği", "Zirvesi", "Günleri"};
        Random r = new Random();
        
        String sifat = sifatlar[r.nextInt(sifatlar.length)];
        String ek = ekler[r.nextInt(ekler.length)];
        
        return sifat + " " + kategori + " " + ek + " #" + (i+1);
    }
}

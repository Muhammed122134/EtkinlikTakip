package model;

public class Kullanici {
    private int id;
    private String ad;
    private String soyad;
    private String tcNo;
    private String email;
    private String telefon;
    private String sifre;
    private String rol; // "ADMIN" or "USER"

    public Kullanici() {}

    public Kullanici(int id, String ad, String soyad, String tcNo, String email, String telefon, String sifre, String rol) {
        this.id = id;
        this.ad = ad;
        this.soyad = soyad;
        this.tcNo = tcNo;
        this.email = email;
        this.telefon = telefon;
        this.sifre = sifre;
        this.rol = rol;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }
    public String getSoyad() { return soyad; }
    public void setSoyad(String soyad) { this.soyad = soyad; }
    public String getTcNo() { return tcNo; }
    public void setTcNo(String tcNo) { this.tcNo = tcNo; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }
    public String getSifre() { return sifre; }
    public void setSifre(String sifre) { this.sifre = sifre; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}

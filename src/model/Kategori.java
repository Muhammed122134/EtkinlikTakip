package model;

public class Kategori {
    private int id;
    private String kategoriAdi;

    public Kategori(int id, String kategoriAdi) {
        this.id = id;
        this.kategoriAdi = kategoriAdi;
    }

    public int getId() { return id; }
    public String getKategoriAdi() { return kategoriAdi; }

    @Override
    public String toString() {
        return kategoriAdi;
    }
}

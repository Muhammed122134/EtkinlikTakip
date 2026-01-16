package model;

public class Sehir {
    private int id;
    private String sehirAdi;

    public Sehir(int id, String sehirAdi) {
        this.id = id;
        this.sehirAdi = sehirAdi;
    }

    public int getId() { return id; }
    public String getSehirAdi() { return sehirAdi; }
    
    @Override
    public String toString() {
        return sehirAdi;
    }
}

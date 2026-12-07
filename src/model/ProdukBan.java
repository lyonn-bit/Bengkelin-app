package model;

public class ProdukBan {
    private int idBan;
    private String kodeBan;
    private String merkBan;
    private String ukuranBan;
    private String jenisBan;
    private String compound;
    private double hargaJual;
    private int stok;
    private int stokMinimum;
    private String statusStok;
    private String spesifikasiInfo;

    public ProdukBan(int idBan, String kodeBan, String merkBan, String ukuranBan,
                     String jenisBan, String compound, double hargaJual,
                     int stok, int stokMinimum, String statusStok, String spesifikasiInfo) {
        this.idBan = idBan;
        this.kodeBan = kodeBan;
        this.merkBan = merkBan;
        this.ukuranBan = ukuranBan;
        this.jenisBan = jenisBan;
        this.compound = compound;
        this.hargaJual = hargaJual;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
        this.statusStok = statusStok;
        this.spesifikasiInfo = spesifikasiInfo;
    }

    public int getIdBan() { return idBan; }
    public String getKodeBan() { return kodeBan; }
    public String getMerkBan() { return merkBan; }
    public String getUkuranBan() { return ukuranBan; }
    public String getJenisBan() { return jenisBan; }
    public String getCompound() { return compound; }
    public double getHargaJual() { return hargaJual; }
    public int getStok() { return stok; }
    public int getStokMinimum() { return stokMinimum; }
    public String getStatusStok() { return statusStok; }
    public String getSpesifikasiInfo() { return spesifikasiInfo; }
}
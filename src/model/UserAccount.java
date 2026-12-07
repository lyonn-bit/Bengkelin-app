package model;

public class UserAccount {
    private int idUser;
    private String namaLengkap;
    private String username;
    private String role;
    private boolean statusAktif;

    public UserAccount(int idUser, String namaLengkap, String username, String role, boolean statusAktif) {
        this.idUser = idUser;
        this.namaLengkap = namaLengkap;
        this.username = username;
        this.role = role;
        this.statusAktif = statusAktif;
    }

    public int getIdUser() { return idUser; }
    public String getNamaLengkap() { return namaLengkap; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public boolean isStatusAktif() { return statusAktif; }
}
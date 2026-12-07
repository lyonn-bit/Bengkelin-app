package model;

import java.util.HashMap;
import java.util.Map;

public class UserSession {
    public static class Permission {
        public final boolean lihat;
        public final boolean tambah;
        public final boolean ubah;
        public final boolean hapus;

        public Permission(boolean lihat, boolean tambah, boolean ubah, boolean hapus) {
            this.lihat = lihat;
            this.tambah = tambah;
            this.ubah = ubah;
            this.hapus = hapus;
        }
    }

    private static int idUser;
    private static String namaLengkap;
    private static String username;
    private static String role;
    private static final Map<String, Permission> permissions = new HashMap<>();

    public static void startSession(int id, String nama, String uname, String userRole) {
        idUser = id;
        namaLengkap = nama;
        username = uname;
        role = userRole;
        permissions.clear();
    }

    public static void addPermission(String modulKey, boolean lihat, boolean tambah, boolean ubah, boolean hapus) {
        permissions.put(modulKey, new Permission(lihat, tambah, ubah, hapus));
    }

    public static boolean can(String modulKey, String action) {
        if ("Admin".equalsIgnoreCase(role)) {
            return true;
        }
        Permission p = permissions.get(modulKey);
        if (p == null) {
            return false;
        }
        return switch (action.toLowerCase()) {
            case "lihat" -> p.lihat;
            case "tambah" -> p.tambah;
            case "ubah" -> p.ubah;
            case "hapus" -> p.hapus;
            default -> false;
        };
    }

    public static void clear() {
        idUser = 0;
        namaLengkap = null;
        username = null;
        role = null;
        permissions.clear();
    }

    public static int getIdUser() { return idUser; }
    public static String getNamaLengkap() { return namaLengkap; }
    public static String getUsername() { return username; }
    public static String getRole() { return role; }
}
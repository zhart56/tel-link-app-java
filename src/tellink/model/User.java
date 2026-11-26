package tellink.model;

/** Entity: baris tabel users. */
public class User {
    public final int userId;
    public final String email;
    public final String password;
    public final String nama;
    public final String role;

    public User(int userId, String email, String password, String nama, String role) {
        this.userId = userId;
        this.email = email;
        this.password = password;
        this.nama = nama;
        this.role = role;
    }
}

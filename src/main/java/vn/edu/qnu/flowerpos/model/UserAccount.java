package vn.edu.qnu.flowerpos.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class UserAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    private String fullName;
    private String phone;
    private String defaultAddress;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    public UserAccount() {}

    public UserAccount(String username, String password, String fullName, String phone, String defaultAddress, Role role) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.phone = phone;
        this.defaultAddress = defaultAddress;
        this.role = role;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getDefaultAddress() { return defaultAddress; }
    public Role getRole() { return role; }
}

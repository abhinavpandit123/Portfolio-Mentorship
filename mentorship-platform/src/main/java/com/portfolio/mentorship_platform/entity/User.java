package com.portfolio.mentorship_platform.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;


@Entity
@Table(
        name="users",
        uniqueConstraints =@UniqueConstraint(
                name="uk_users_email",
                columnNames = "email"
        )
)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false ,length=100)
    private String name ;
    @Column(nullable = false,length = 150,unique = true)
    private  String email;
    @Column(nullable = false)
    private String password;

    @Column(nullable = false, columnDefinition = "boolean default true")
    private boolean enabled = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 20)
    private Role role=Role.USER;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
protected User()
{

}
public User(String name ,String email,String password)
{
    this.name=name;
    this.email=email;
    this.password=password;
    this.role=Role.USER;
}
@PrePersist  // For execution the query
    protected void onCreate()
{
    createdAt =LocalDateTime.now();
}

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

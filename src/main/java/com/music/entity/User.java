package com.music.entity;

import jakarta.persistence.*;
import java.util.Objects;

/** Пользователь сервиса (music.user). */
@Entity
@Table(name = "user", schema = "music")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer id;

    @Column(name = "username", nullable = false, length = 64)
    private String username;

    protected User() {}

    public User(String username) {
        this.username = username;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User u)) return false;
        return Objects.equals(username, u.username);
    }

    @Override
    public int hashCode() { return Objects.hashCode(username); }

    @Override
    public String toString() {
        return String.format("Пользователь{id=%d, '%s'}", id, username);
    }
}

package com.music.entity;

import jakarta.persistence.*;
import java.util.Objects;

/** Подписка пользователя (music.subscription). */
@Entity
@Table(name = "subscription", schema = "music")
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sub_id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** null = нет подписки, true = премиум, false = базовая. */
    @Column(name = "listening_type")
    private Boolean listeningType;

    protected Subscription() {}

    public Subscription(User user, Boolean listeningType) {
        this.user = user;
        this.listeningType = listeningType;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Boolean getListeningType() { return listeningType; }
    public void setListeningType(Boolean listeningType) { this.listeningType = listeningType; }

    public String getTypeName() {
        if (listeningType == null) return "Нет";
        return listeningType ? "Премиум" : "Базовая";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Subscription s)) return false;
        return Objects.equals(id, s.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }

    @Override
    public String toString() {
        return String.format("Подписка{id=%d, user=%s, тип=%s}",
                id, user != null ? user.getUsername() : "?", getTypeName());
    }
}

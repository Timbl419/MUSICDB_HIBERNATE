package com.music.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Запись в истории прослушиваний (music.listenhist).
 * В исходной таблице первичного ключа нет (только FK track_id, user_id),
 * поэтому для соответствия требованиям JPA добавлен технический суррогатный ключ {@code id}.
 */
@Entity
@Table(name = "listenhist", schema = "music")
public class ListenHist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "track_id", nullable = false)
    private Track track;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "listen_time", nullable = false)
    private LocalDateTime listenTime;

    protected ListenHist() {}

    public ListenHist(Track track, User user, LocalDateTime listenTime) {
        this.track = track;
        this.user = user;
        this.listenTime = listenTime;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Track getTrack() { return track; }
    public void setTrack(Track track) { this.track = track; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public LocalDateTime getListenTime() { return listenTime; }
    public void setListenTime(LocalDateTime listenTime) { this.listenTime = listenTime; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ListenHist l)) return false;
        return Objects.equals(id, l.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }

    @Override
    public String toString() {
        return String.format("Прослушивание{id=%d, track=%s, user=%s, %s}",
                id, track != null ? track.getTrackName() : "?",
                user != null ? user.getUsername() : "?", listenTime);
    }
}

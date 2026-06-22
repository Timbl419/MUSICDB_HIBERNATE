package com.music.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Добавление трека пользователем в коллекцию/избранное (music.trackadd).
 * В исходной таблице отдельного первичного ключа нет (только FK track_id, user_id),
 * поэтому для соответствия требованиям JPA добавлен технический суррогатный ключ {@code id}.
 */
@Entity
@Table(name = "trackadd", schema = "music")
public class TrackAdd {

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

    @Column(name = "add_time", nullable = false)
    private LocalDateTime addTime;

    protected TrackAdd() {}

    public TrackAdd(Track track, User user, LocalDateTime addTime) {
        this.track = track;
        this.user = user;
        this.addTime = addTime;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Track getTrack() { return track; }
    public void setTrack(Track track) { this.track = track; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public LocalDateTime getAddTime() { return addTime; }
    public void setAddTime(LocalDateTime addTime) { this.addTime = addTime; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TrackAdd t)) return false;
        return Objects.equals(id, t.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }

    @Override
    public String toString() {
        return String.format("ДобавлениеТрека{id=%d, track=%s, user=%s, %s}",
                id, track != null ? track.getTrackName() : "?",
                user != null ? user.getUsername() : "?", addTime);
    }
}

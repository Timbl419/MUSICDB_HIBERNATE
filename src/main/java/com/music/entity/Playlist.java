package com.music.entity;

import jakarta.persistence.*;
import java.util.Objects;

/** Плейлист пользователя (music.playlist). */
@Entity
@Table(name = "playlist", schema = "music")
public class Playlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "playlist_id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** Трек может быть не задан (NULL) — например, пустой плейлист. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "track_id")
    private Track track;

    @Column(name = "playlist_name", nullable = false, length = 64)
    private String playlistName;

    @Column(name = "playlist_pic", nullable = false, length = 255)
    private String playlistPic;

    protected Playlist() {}

    public Playlist(User user, Track track, String playlistName, String playlistPic) {
        this.user = user;
        this.track = track;
        this.playlistName = playlistName;
        this.playlistPic = playlistPic;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Track getTrack() { return track; }
    public void setTrack(Track track) { this.track = track; }
    public String getPlaylistName() { return playlistName; }
    public void setPlaylistName(String playlistName) { this.playlistName = playlistName; }
    public String getPlaylistPic() { return playlistPic; }
    public void setPlaylistPic(String playlistPic) { this.playlistPic = playlistPic; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Playlist p)) return false;
        return Objects.equals(id, p.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }

    @Override
    public String toString() {
        return String.format("Плейлист{id=%d, user=%s, '%s'}",
                id, user != null ? user.getUsername() : "?", playlistName);
    }
}

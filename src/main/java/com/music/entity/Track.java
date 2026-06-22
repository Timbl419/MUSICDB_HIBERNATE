package com.music.entity;

import jakarta.persistence.*;
import java.time.LocalTime;
import java.util.Objects;

/** Трек / песня (music.track). */
@Entity
@Table(name = "track", schema = "music")
public class Track {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "track_id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "genre_id", nullable = false)
    private Genre genre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "artist_id", nullable = false)
    private Artist artist;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "album_id", nullable = false)
    private Album album;

    @Column(name = "track_name", nullable = false, length = 64)
    private String trackName;

    @Column(name = "track_len", nullable = false)
    private LocalTime trackLen;

    protected Track() {}

    public Track(Genre genre, Artist artist, Album album, String trackName, LocalTime trackLen) {
        this.genre = genre;
        this.artist = artist;
        this.album = album;
        this.trackName = trackName;
        this.trackLen = trackLen;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Genre getGenre() { return genre; }
    public void setGenre(Genre genre) { this.genre = genre; }
    public Artist getArtist() { return artist; }
    public void setArtist(Artist artist) { this.artist = artist; }
    public Album getAlbum() { return album; }
    public void setAlbum(Album album) { this.album = album; }
    public String getTrackName() { return trackName; }
    public void setTrackName(String trackName) { this.trackName = trackName; }
    public LocalTime getTrackLen() { return trackLen; }
    public void setTrackLen(LocalTime trackLen) { this.trackLen = trackLen; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Track t)) return false;
        return Objects.equals(trackName, t.trackName) && Objects.equals(artist, t.artist);
    }

    @Override
    public int hashCode() { return Objects.hash(trackName, artist); }

    @Override
    public String toString() {
        return String.format("Трек{id=%d, '%s', исполнитель=%s, альбом=%s, %s}",
                id, trackName, artist != null ? artist.getArtistName() : "?",
                album != null ? album.getAlbumName() : "?", trackLen);
    }
}

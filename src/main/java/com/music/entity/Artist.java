package com.music.entity;

import jakarta.persistence.*;
import java.util.Objects;

/** Исполнитель (music.artist). */
@Entity
@Table(name = "artist", schema = "music")
public class Artist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "artist_id")
    private Integer id;

    @Column(name = "artist_name", nullable = false, length = 64)
    private String artistName;

    protected Artist() {}

    public Artist(String artistName) {
        this.artistName = artistName;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getArtistName() { return artistName; }
    public void setArtistName(String artistName) { this.artistName = artistName; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Artist a)) return false;
        return Objects.equals(artistName, a.artistName);
    }

    @Override
    public int hashCode() { return Objects.hashCode(artistName); }

    @Override
    public String toString() {
        return String.format("Исполнитель{id=%d, '%s'}", id, artistName);
    }
}

package com.music.entity;

import jakarta.persistence.*;
import java.util.Objects;

/** Музыкальный альбом (music.album). */
@Entity
@Table(name = "album", schema = "music")
public class Album {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "album_id")
    private Integer id;

    @Column(name = "album_year", nullable = false)
    private Short albumYear;

    @Column(name = "album_lable", nullable = false, length = 64)
    private String albumLabel;

    @Column(name = "album_name", nullable = false, length = 64)
    private String albumName;

    protected Album() {}

    public Album(Short albumYear, String albumLabel, String albumName) {
        this.albumYear = albumYear;
        this.albumLabel = albumLabel;
        this.albumName = albumName;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Short getAlbumYear() { return albumYear; }
    public void setAlbumYear(Short albumYear) { this.albumYear = albumYear; }
    public String getAlbumLabel() { return albumLabel; }
    public void setAlbumLabel(String albumLabel) { this.albumLabel = albumLabel; }
    public String getAlbumName() { return albumName; }
    public void setAlbumName(String albumName) { this.albumName = albumName; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Album a)) return false;
        return Objects.equals(albumName, a.albumName) && Objects.equals(albumYear, a.albumYear);
    }

    @Override
    public int hashCode() { return Objects.hash(albumName, albumYear); }

    @Override
    public String toString() {
        return String.format("Альбом{id=%d, '%s', %d, лейбл='%s'}", id, albumName, albumYear, albumLabel);
    }
}

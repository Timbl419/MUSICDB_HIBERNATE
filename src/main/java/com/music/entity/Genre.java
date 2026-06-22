package com.music.entity;

import jakarta.persistence.*;
import java.util.Objects;

/** Музыкальный жанр (music.genre). */
@Entity
@Table(name = "genre", schema = "music")
public class Genre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "genre_id")
    private Integer id;

    @Column(name = "genre_name", nullable = false, length = 64)
    private String genreName;

    protected Genre() {}

    public Genre(String genreName) {
        this.genreName = genreName;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getGenreName() { return genreName; }
    public void setGenreName(String genreName) { this.genreName = genreName; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Genre g)) return false;
        return Objects.equals(genreName, g.genreName);
    }

    @Override
    public int hashCode() { return Objects.hashCode(genreName); }

    @Override
    public String toString() {
        return String.format("Жанр{id=%d, '%s'}", id, genreName);
    }
}

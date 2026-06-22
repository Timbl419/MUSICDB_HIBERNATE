package com.music.repository;

import com.music.entity.Genre;

/** Repository для жанров — чистый CRUD из GenericRepository. */
public class GenreRepository extends GenericRepository<Genre, Integer> {
    public GenreRepository() { super(Genre.class); }
}

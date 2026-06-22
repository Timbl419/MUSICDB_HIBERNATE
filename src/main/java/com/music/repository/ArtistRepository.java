package com.music.repository;

import com.music.entity.Artist;

/** Repository для исполнителей — чистый CRUD из GenericRepository. */
public class ArtistRepository extends GenericRepository<Artist, Integer> {
    public ArtistRepository() { super(Artist.class); }
}

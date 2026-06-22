package com.music.repository;

import com.music.entity.Album;

/** Repository для альбомов — чистый CRUD из GenericRepository. */
public class AlbumRepository extends GenericRepository<Album, Integer> {
    public AlbumRepository() { super(Album.class); }
}

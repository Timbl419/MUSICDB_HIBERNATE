package com.music.repository;

import com.music.entity.Playlist;
import com.music.util.HibernateUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

/** Repository для плейлистов. */
public class PlaylistRepository extends GenericRepository<Playlist, Integer> {

    public PlaylistRepository() { super(Playlist.class); }

    public List<Playlist> findByUser(int userId) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                    "FROM Playlist p WHERE p.user.id = :userId ORDER BY p.id",
                    Playlist.class).setParameter("userId", userId).getResultList();
        }
    }
}

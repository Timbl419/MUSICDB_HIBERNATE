package com.music.repository;

import com.music.entity.Track;
import com.music.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;

/** Repository для треков. Демонстрирует: FK-навигацию, batch insert через Hibernate. */
public class TrackRepository extends GenericRepository<Track, Integer> {

    public TrackRepository() { super(Track.class); }

    public List<Track> findByArtist(int artistId) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                    "FROM Track t WHERE t.artist.id = :artistId ORDER BY t.id",
                    Track.class).setParameter("artistId", artistId).getResultList();
        }
    }

    public List<Track> findByAlbum(int albumId) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                    "FROM Track t WHERE t.album.id = :albumId ORDER BY t.id",
                    Track.class).setParameter("albumId", albumId).getResultList();
        }
    }

    /** Batch insert — массовая вставка треков (использует hibernate.jdbc.batch_size). */
    public int batchInsert(List<Track> tracks) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            for (int i = 0; i < tracks.size(); i++) {
                em.persist(tracks.get(i));
                if (i > 0 && i % 25 == 0) { em.flush(); em.clear(); }
            }
            tx.commit();
            return tracks.size();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}

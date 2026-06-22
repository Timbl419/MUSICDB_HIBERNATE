package com.music.repository;

import com.music.entity.ListenHist;
import com.music.entity.Track;
import com.music.entity.User;
import com.music.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository для истории прослушиваний.
 * Демонстрирует: транзакционная запись прослушивания (аналог ListenHistDao.listenTrack из JDBC).
 */
public class ListenHistRepository extends GenericRepository<ListenHist, Integer> {

    public ListenHistRepository() { super(ListenHist.class); }

    public List<ListenHist> findByUser(int userId) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                    "FROM ListenHist lh WHERE lh.user.id = :userId ORDER BY lh.listenTime DESC",
                    ListenHist.class).setParameter("userId", userId).getResultList();
        }
    }

    /**
     * Транзакционное прослушивание:
     * 1. Проверяем, что пользователь и трек существуют.
     * 2. Записываем в историю.
     * При отсутствии пользователя/трека — откат и исключение, как в JDBC-версии.
     */
    public void listenTrack(int userId, int trackId) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            User user = em.find(User.class, userId);
            if (user == null) {
                tx.rollback();
                throw new IllegalArgumentException("Пользователь id=" + userId + " не найден");
            }

            Track track = em.find(Track.class, trackId);
            if (track == null) {
                tx.rollback();
                throw new IllegalArgumentException("Трек id=" + trackId + " не найден");
            }

            ListenHist entry = new ListenHist(track, user, LocalDateTime.now());
            em.persist(entry);

            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}

package com.music.service;

import com.music.util.HibernateUtil;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static com.music.service.CrudDemoService.truncate;

/**
 * Примеры бизнес-запросов на JPQL.
 * Полный аналог com.music.service.BusinessQueryService из проекта MUSIC_JDBC (10 запросов),
 * реализованный через Hibernate/JPQL вместо «сырого» SQL.
 */
public class BusinessQueryService {

    // 1. Топ треков по количеству прослушиваний
    public void topTracksByListens() {
        System.out.println("=== Топ треков по прослушиваниям ===");
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            List<Object[]> rows = em.createQuery("""
                    SELECT t.trackName, t.artist.artistName, COUNT(lh)
                    FROM Track t
                    LEFT JOIN ListenHist lh ON lh.track = t
                    GROUP BY t.id, t.trackName, t.artist.artistName
                    ORDER BY COUNT(lh) DESC
                    """, Object[].class).setMaxResults(10).getResultList();

            System.out.printf("%-4s %-28s %-22s %-10s%n", "#", "Трек", "Исполнитель", "Прослушиваний");
            int rank = 1;
            for (Object[] row : rows) {
                System.out.printf("%-4s %-28s %-22s %-10d%n",
                        "#" + rank, truncate((String) row[0], 27), truncate((String) row[1], 21), (long) row[2]);
                rank++;
            }
        }
        System.out.println();
    }

    // 2. Активность пользователей (история прослушиваний)
    public void userActivity() {
        System.out.println("=== Активность пользователей ===");
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            List<Object[]> rows = em.createQuery("""
                    SELECT u.username, COUNT(lh), COUNT(DISTINCT lh.track), MIN(lh.listenTime), MAX(lh.listenTime)
                    FROM User u
                    LEFT JOIN ListenHist lh ON lh.user = u
                    GROUP BY u.id, u.username
                    ORDER BY COUNT(lh) DESC
                    """, Object[].class).getResultList();

            System.out.printf("%-15s %-10s %-14s %-20s %-20s%n",
                    "Пользователь", "Всего", "Уник. треков", "Первое", "Последнее");
            for (Object[] row : rows) {
                LocalDateTime first = (LocalDateTime) row[3];
                LocalDateTime last = (LocalDateTime) row[4];
                System.out.printf("%-15s %-10d %-14d %-20s %-20s%n",
                        row[0], (long) row[1], (long) row[2],
                        first == null ? "—" : first.toLocalDate().toString(),
                        last == null ? "—" : last.toLocalDate().toString());
            }
        }
        System.out.println();
    }

    // 3. Популярность жанров
    public void genrePopularity() {
        System.out.println("=== Популярность жанров ===");
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            List<Object[]> rows = em.createQuery("""
                    SELECT g.genreName, COUNT(DISTINCT t), COUNT(lh)
                    FROM Genre g
                    LEFT JOIN Track t ON t.genre = g
                    LEFT JOIN ListenHist lh ON lh.track = t
                    GROUP BY g.id, g.genreName
                    ORDER BY COUNT(lh) DESC, COUNT(DISTINCT t) DESC
                    """, Object[].class).getResultList();

            System.out.printf("%-18s %-10s %-12s%n", "Жанр", "Треков", "Прослушиваний");
            for (Object[] row : rows) {
                System.out.printf("%-18s %-10d %-12d%n", row[0], (long) row[1], (long) row[2]);
            }
        }
        System.out.println();
    }

    // 4. История прослушиваний конкретного пользователя
    public void userListenHistory(int userId) {
        System.out.println("=== История прослушиваний пользователя #" + userId + " ===");
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            List<Object[]> rows = em.createQuery("""
                    SELECT u.username, t.trackName, t.artist.artistName, t.album.albumName, lh.listenTime
                    FROM ListenHist lh
                    JOIN lh.user u
                    JOIN lh.track t
                    WHERE u.id = :userId
                    ORDER BY lh.listenTime DESC
                    """, Object[].class).setParameter("userId", userId).getResultList();

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
            boolean first = true;
            for (Object[] row : rows) {
                if (first) {
                    System.out.println("Пользователь: " + row[0]);
                    System.out.printf("%-26s %-20s %-22s %-18s%n", "Трек", "Исполнитель", "Альбом", "Время");
                    first = false;
                }
                System.out.printf("%-26s %-20s %-22s %-18s%n",
                        truncate((String) row[1], 25), truncate((String) row[2], 19), truncate((String) row[3], 21),
                        ((LocalDateTime) row[4]).format(fmt));
            }
            if (first) System.out.println("Нет данных");
        }
        System.out.println();
    }

    // 5. Плейлисты пользователей
    public void playlistsOverview() {
        System.out.println("=== Обзор плейлистов ===");
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            List<Object[]> rows = em.createQuery("""
                    SELECT u.username, pl.playlistName, t.trackName, t.artist.artistName
                    FROM Playlist pl
                    JOIN pl.user u
                    LEFT JOIN pl.track t
                    ORDER BY u.username, pl.id
                    """, Object[].class).getResultList();

            System.out.printf("%-15s %-22s %-26s %-20s%n", "Пользователь", "Плейлист", "Трек", "Исполнитель");
            for (Object[] row : rows) {
                System.out.printf("%-15s %-22s %-26s %-20s%n",
                        row[0], truncate((String) row[1], 21),
                        truncate(row[2] == null ? "—" : (String) row[2], 25),
                        truncate(row[3] == null ? "—" : (String) row[3], 19));
            }
        }
        System.out.println();
    }

    // 6. Треки, добавленные в коллекцию (trackadd)
    public void popularAddedTracks() {
        System.out.println("=== Самые добавляемые треки ===");
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            List<Object[]> rows = em.createQuery("""
                    SELECT t.trackName, t.artist.artistName, COUNT(ta)
                    FROM TrackAdd ta
                    JOIN ta.track t
                    GROUP BY t.id, t.trackName, t.artist.artistName
                    ORDER BY COUNT(ta) DESC
                    """, Object[].class).getResultList();

            System.out.printf("%-28s %-22s %-12s%n", "Трек", "Исполнитель", "Добавлений");
            for (Object[] row : rows) {
                System.out.printf("%-28s %-22s %-12d%n",
                        truncate((String) row[0], 27), truncate((String) row[1], 21), (long) row[2]);
            }
        }
        System.out.println();
    }

    // 7. Статистика по подпискам
    public void subscriptionStats() {
        System.out.println("=== Статистика подписок ===");
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            List<Object[]> rows = em.createQuery("""
                    SELECT
                        CASE
                            WHEN s.listeningType IS NULL THEN 'Нет подписки'
                            WHEN s.listeningType = TRUE  THEN 'Премиум'
                            ELSE 'Базовая'
                        END,
                        COUNT(u)
                    FROM User u
                    LEFT JOIN Subscription s ON s.user = u
                    GROUP BY s.listeningType
                    ORDER BY COUNT(u) DESC
                    """, Object[].class).getResultList();

            System.out.printf("%-18s %-12s%n", "Тип подписки", "Пользователей");
            for (Object[] row : rows) {
                System.out.printf("%-18s %-12d%n", row[0], (long) row[1]);
            }
        }
        System.out.println();
    }

    // 8. Самые продуктивные исполнители (по количеству треков)
    public void topArtistsByTracks() {
        System.out.println("=== Топ исполнителей по количеству треков ===");
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            List<Object[]> rows = em.createQuery("""
                    SELECT ar.artistName,
                           COUNT(DISTINCT t),
                           COUNT(DISTINCT t.album),
                           SUM(CAST(EXTRACT(HOUR FROM t.trackLen) AS double) * 60
                               + CAST(EXTRACT(MINUTE FROM t.trackLen) AS double)
                               + CAST(EXTRACT(SECOND FROM t.trackLen) AS double) / 60)
                    FROM Artist ar
                    JOIN Track t ON t.artist = ar
                    GROUP BY ar.id, ar.artistName
                    ORDER BY COUNT(DISTINCT t) DESC
                    """, Object[].class).getResultList();

            System.out.printf("%-22s %-10s %-12s %-14s%n", "Исполнитель", "Треков", "Альбомов", "Минут всего");
            for (Object[] row : rows) {
                System.out.printf("%-22s %-10d %-12d %-14.1f%n",
                        truncate((String) row[0], 21), (long) row[1], (long) row[2], (double) row[3]);
            }
        }
        System.out.println();
    }

    // 9. Треки, прослушанные на заданную дату
    public void listensOnDate(String date) {
        System.out.println("=== Прослушивания за " + date + " ===");
        LocalDate day = LocalDate.parse(date);
        LocalDateTime from = day.atStartOfDay();
        LocalDateTime to = day.plusDays(1).atStartOfDay();

        try (EntityManager em = HibernateUtil.createEntityManager()) {
            List<Object[]> rows = em.createQuery("""
                    SELECT u.username, t.trackName, t.artist.artistName, lh.listenTime
                    FROM ListenHist lh
                    JOIN lh.user u
                    JOIN lh.track t
                    WHERE lh.listenTime >= :from AND lh.listenTime < :to
                    ORDER BY lh.listenTime
                    """, Object[].class)
                    .setParameter("from", from).setParameter("to", to).getResultList();

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
            System.out.printf("%-15s %-28s %-22s %-8s%n", "Пользователь", "Трек", "Исполнитель", "Время");
            if (rows.isEmpty()) {
                System.out.println("Нет данных за эту дату");
            }
            for (Object[] row : rows) {
                System.out.printf("%-15s %-28s %-22s %-8s%n",
                        row[0], truncate((String) row[1], 27), truncate((String) row[2], 21),
                        ((LocalDateTime) row[3]).format(fmt));
            }
        }
        System.out.println();
    }

    // 10. Альбомы без прослушиваний (хранились, но никто не слушал)
    public void albumsWithNoListens() {
        System.out.println("=== Альбомы без прослушиваний ===");
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            List<Object[]> rows = em.createQuery("""
                    SELECT al.albumName, al.albumYear, al.albumLabel, COUNT(t)
                    FROM Album al
                    LEFT JOIN Track t ON t.album = al
                    WHERE al.id NOT IN (
                        SELECT DISTINCT t2.album.id
                        FROM ListenHist lh
                        JOIN lh.track t2
                    )
                    GROUP BY al.id, al.albumName, al.albumYear, al.albumLabel
                    ORDER BY al.albumName
                    """, Object[].class).getResultList();

            System.out.printf("%-26s %-6s %-20s %-8s%n", "Альбом", "Год", "Лейбл", "Треков");
            if (rows.isEmpty()) {
                System.out.println("Все альбомы имеют прослушивания");
            }
            for (Object[] row : rows) {
                System.out.printf("%-26s %-6d %-20s %-8d%n",
                        truncate((String) row[0], 25), (short) row[1], truncate((String) row[2], 19), (long) row[3]);
            }
        }
        System.out.println();
    }
}

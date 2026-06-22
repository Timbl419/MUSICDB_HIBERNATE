package com.music.service;

import com.music.entity.*;
import com.music.repository.*;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Демонстрация CRUD-операций через Hibernate Repository.
 * Полный аналог com.music.service.CrudDemoService из проекта MUSIC_JDBC,
 * но реализованный через Hibernate/JPA вместо ручного JDBC.
 */
public class CrudDemoService {

    private final UserRepository         userRepo         = new UserRepository();
    private final ArtistRepository       artistRepo       = new ArtistRepository();
    private final AlbumRepository        albumRepo        = new AlbumRepository();
    private final GenreRepository        genreRepo        = new GenreRepository();
    private final TrackRepository        trackRepo        = new TrackRepository();
    private final PlaylistRepository     playlistRepo     = new PlaylistRepository();
    private final SubscriptionRepository subscriptionRepo = new SubscriptionRepository();
    private final ListenHistRepository   listenHistRepo   = new ListenHistRepository();

    // ── CREATE ────────────────────────────────────────────────────────────────

    public void demoCreate() {
        System.out.println("=== CREATE — Создание записей ===");

        User user = userRepo.save(new User("test_user"));
        System.out.printf("Создан пользователь: id=%d, '%s'%n", user.getId(), user.getUsername());

        Subscription sub = subscriptionRepo.save(new Subscription(user, true));
        System.out.printf("Создана подписка: id=%d, user=%d, тип=%s%n", sub.getId(), user.getId(), sub.getTypeName());

        Artist artist = artistRepo.save(new Artist("Test Artist"));
        System.out.printf("Создан исполнитель: id=%d, '%s'%n", artist.getId(), artist.getArtistName());

        Album album = albumRepo.save(new Album((short) 2025, "Test Label", "Test Album"));
        System.out.printf("Создан альбом: id=%d, '%s' (%d)%n", album.getId(), album.getAlbumName(), album.getAlbumYear());

        List<Genre> genres = genreRepo.findAll();
        if (genres.isEmpty()) throw new IllegalStateException("Нет жанров в БД. Сначала добавьте хотя бы один жанр.");
        Genre firstGenre = genres.get(0);
        System.out.printf("Используется жанр: id=%d, '%s'%n", firstGenre.getId(), firstGenre.getGenreName());

        Track track = trackRepo.save(new Track(firstGenre, artist, album, "Test Track", LocalTime.of(0, 3, 30)));
        System.out.printf("Создан трек: id=%d, '%s', %s%n", track.getId(), track.getTrackName(), track.getTrackLen());

        Playlist playlist = playlistRepo.save(new Playlist(user, track, "Тестовый плейлист", "pics/test.jpg"));
        System.out.printf("Создан плейлист: id=%d, '%s'%n", playlist.getId(), playlist.getPlaylistName());

        System.out.println();
    }

    // ── READ ──────────────────────────────────────────────────────────────────

    public void demoRead() {
        System.out.println("=== READ — Чтение данных ===");

        System.out.println("Все пользователи:");
        System.out.printf("%-5s %-20s%n", "ID", "Username");
        for (User u : userRepo.findAll()) {
            System.out.printf("%-5d %-20s%n", u.getId(), u.getUsername());
        }

        System.out.println("\nВсе жанры:");
        System.out.printf("%-5s %-20s%n", "ID", "Название");
        for (Genre g : genreRepo.findAll()) {
            System.out.printf("%-5d %-20s%n", g.getId(), g.getGenreName());
        }

        System.out.println("\nВсе исполнители:");
        System.out.printf("%-5s %-25s%n", "ID", "Имя");
        for (Artist a : artistRepo.findAll()) {
            System.out.printf("%-5d %-25s%n", a.getId(), a.getArtistName());
        }

        System.out.println("\nВсе альбомы:");
        System.out.printf("%-5s %-25s %-6s %-20s%n", "ID", "Название", "Год", "Лейбл");
        for (Album al : albumRepo.findAll()) {
            System.out.printf("%-5d %-25s %-6d %-20s%n",
                    al.getId(), truncate(al.getAlbumName(), 24), al.getAlbumYear(), al.getAlbumLabel());
        }

        System.out.println("\nВсе треки:");
        System.out.printf("%-5s %-28s %-8s%n", "ID", "Название", "Длина");
        for (Track t : trackRepo.findAll()) {
            System.out.printf("%-5d %-28s %-8s%n",
                    t.getId(), truncate(t.getTrackName(), 27), t.getTrackLen());
        }

        System.out.println("\nПоиск пользователя по id=1:");
        userRepo.findById(1).ifPresentOrElse(
                u -> System.out.println(u),
                () -> System.out.println("Не найден"));

        System.out.println("\nПоиск альбома по id=1:");
        albumRepo.findById(1).ifPresentOrElse(
                a -> System.out.println(a),
                () -> System.out.println("Не найден"));

        System.out.println();
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    public void demoUpdate() {
        System.out.println("=== UPDATE — Обновление данных ===");

        userRepo.findById(1).ifPresent(u -> {
            String old = u.getUsername();
            u.setUsername("alice_updated");
            User updated = userRepo.update(u);
            System.out.printf("Обновлён пользователь id=1: '%s' → '%s' (успех=true)%n", old, updated.getUsername());
            updated.setUsername(old);
            userRepo.update(updated);
        });

        albumRepo.findById(1).ifPresent(a -> {
            String old = a.getAlbumName();
            a.setAlbumName("Abbey Road (Remastered)");
            Album updated = albumRepo.update(a);
            System.out.printf("Обновлён альбом id=1: '%s' → '%s' (успех=true)%n", old, updated.getAlbumName());
            updated.setAlbumName(old);
            albumRepo.update(updated);
        });

        subscriptionRepo.findById(1).ifPresent(s -> {
            Boolean old = s.getListeningType();
            s.setListeningType(false);
            Subscription updated = subscriptionRepo.update(s);
            System.out.printf("Обновлена подписка id=1: %s → %s (успех=true)%n",
                    old == null ? "Нет" : (old ? "Премиум" : "Базовая"), updated.getTypeName());
            updated.setListeningType(old);
            subscriptionRepo.update(updated);
        });

        System.out.println();
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    public void demoDelete() {
        System.out.println("=== DELETE — Удаление данных ===");

        User temp = userRepo.save(new User("temp_delete_user"));
        System.out.printf("Создан временный пользователь id=%d%n", temp.getId());

        boolean deleted = userRepo.deleteById(temp.getId());
        System.out.printf("Удалён пользователь id=%d (успех=%b)%n", temp.getId(), deleted);

        boolean notFound = userRepo.deleteById(99999);
        System.out.printf("Удаление несуществующего id=99999 (успех=%b)%n", notFound);

        System.out.println();
    }

    // ── BATCH INSERT ──────────────────────────────────────────────────────────

    public void demoBatchInsert() {
        System.out.println("=== BATCH INSERT — Массовая вставка треков ===");

        Artist batchArtist = artistRepo.save(new Artist("Batch Artist"));
        Album batchAlbum = albumRepo.save(new Album((short) 2024, "Batch Label", "Batch Album"));
        System.out.printf("Создан исполнитель id=%d и альбом id=%d для batch%n", batchArtist.getId(), batchAlbum.getId());

        Genre genre = genreRepo.findAll().get(0);

        List<Track> tracks = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            tracks.add(new Track(genre, batchArtist, batchAlbum, "Batch Track " + i, LocalTime.of(0, 3, i * 5)));
        }

        long start = System.nanoTime();
        int count = trackRepo.batchInsert(tracks);
        long elapsed = (System.nanoTime() - start) / 1_000_000;
        System.out.printf("Вставлено %d треков за %d мс (batch)%n", count, elapsed);

        List<Track> batchTracks = trackRepo.findByAlbum(batchAlbum.getId());
        for (Track t : batchTracks) trackRepo.deleteById(t.getId());
        albumRepo.deleteById(batchAlbum.getId());
        artistRepo.deleteById(batchArtist.getId());
        System.out.printf("Удалено %d временных треков, альбом и исполнитель%n", batchTracks.size());

        System.out.println();
    }

    // ── TRANSACTION ───────────────────────────────────────────────────────────

    public void demoTransaction() {
        System.out.println("=== TRANSACTION — Запись прослушивания ===");
        System.out.println("Попытка записать прослушивание: пользователь=1, трек=1");

        listenHistRepo.listenTrack(1, 1);
        System.out.println("Прослушивание записано успешно!");

        System.out.println("Попытка записать прослушивание несуществующим пользователем (id=99999)...");
        try {
            listenHistRepo.listenTrack(99999, 1);
        } catch (IllegalArgumentException e) {
            System.out.printf("Ожидаемая ошибка: %s%n", e.getMessage());
        }

        System.out.println("Попытка записать прослушивание несуществующего трека (id=99999)...");
        try {
            listenHistRepo.listenTrack(1, 99999);
        } catch (IllegalArgumentException e) {
            System.out.printf("Ожидаемая ошибка: %s%n", e.getMessage());
        }

        System.out.println();
    }

    // ── Утилита ───────────────────────────────────────────────────────────────

    public static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}

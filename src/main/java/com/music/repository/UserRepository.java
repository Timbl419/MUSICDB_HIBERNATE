package com.music.repository;

import com.music.entity.User;

/** Repository для пользователей — чистый CRUD из GenericRepository. */
public class UserRepository extends GenericRepository<User, Integer> {
    public UserRepository() { super(User.class); }
}

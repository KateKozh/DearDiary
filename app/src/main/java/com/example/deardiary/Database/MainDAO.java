package com.example.deardiary.Database;

import static androidx.room.OnConflictStrategy.REPLACE;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.deardiary.Models.Notes;
import com.example.deardiary.Models.User;

import java.util.List;

@Dao
public interface MainDAO {
    @Insert
    long insertUser(User user); //вставка нового пользователя

    //поиск пользователя с таким именем и паролем
    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    User login(String username, String password);

    //проверка существует ли имя
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    User getUserByUsername(String username);

    //получить пользователя по айди
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    User getUserById(long userId);

    //обновить пользователя
    @Update
    void updateUser(User user);

    //получить всех пользователей(нужно админу)
    @Query("SELECT * FROM users")
    List<User> getAllUsers();

    //удалить пользователя по ID
    @Query("DELETE FROM users WHERE id = :userId")
    void deleteUser(long userId);

    //удалить все заметки пользователя
    @Query("DELETE FROM notes WHERE user_id = :userId")
    void deleteUserNotes(long userId);

    @Insert(onConflict = REPLACE) //для вставки данных
    void insert(Notes notes);

    //получить все заметки (только для админа)
    @Query("SELECT * FROM notes ORDER BY pinned DESC, id DESC")
    List<Notes> getAllNotesForAdmin();

    @Query("SELECT * FROM notes WHERE user_id = :userId ORDER BY pinned DESC, id DESC")
    List<Notes> getNotesForUser(long userId); //получение заметок пользователя

    @Update
    void update(Notes notes);

    @Delete
    void delete(Notes notes);

    @Query("UPDATE notes SET pinned = :pin WHERE ID = :id")
    void pin (int id, boolean pin);


}

package com.example.deardiary.Database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.deardiary.Models.Notes;
import com.example.deardiary.Models.User;


@Database(entities = {Notes.class, User.class}, version = 4, exportSchema = false) //таблицы в бд
public abstract class RoomDB extends RoomDatabase {

    private static RoomDB database;
    private static String DATABASE_NAME = "NoteApp";

    public synchronized static RoomDB getInstance(Context context){ //создание бд
        if (database == null){
            database = Room.databaseBuilder(context.getApplicationContext(), RoomDB.class, DATABASE_NAME)
                    .allowMainThreadQueries() //отключает проверку на выполнение запросов
                    .fallbackToDestructiveMigration() //удаляет существующую базу данных и создает новую
                    .build();
        }
        return database;
    }
    public abstract MainDAO mainDAO();
}

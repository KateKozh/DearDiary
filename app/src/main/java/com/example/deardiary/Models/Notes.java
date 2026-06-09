package com.example.deardiary.Models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity (tableName = "notes")
public class Notes implements Serializable {
    @PrimaryKey(autoGenerate = true)
    int ID = 0;

    @ColumnInfo(name = "title") //оглавление
    String title = "";

    @ColumnInfo(name = "notes") //содержание
    String notes = "";

    @ColumnInfo(name = "date") //дата
    String date = "";

    @ColumnInfo(name = "pinned") //закрепить
    boolean pinned = false;

    @ColumnInfo(name = "user_id", defaultValue = "0")
    private long userId;

    @ColumnInfo(name = "image_path", defaultValue = "")
    String imagePath = "";  //путь к сохранённому фото на устройстве

    public int getID() {
        return ID;
    }

    public void setID(int ID) {
        this.ID = ID;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public boolean isPinned() {
        return pinned;
    }

    public void setPinned(boolean pinned) {
        this.pinned = pinned;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    //есть ли фото у заметки
    public boolean hasImage() {
        return imagePath != null && !imagePath.isEmpty();
    }
}

package com.example.deardiary;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.deardiary.Models.Notes;

import java.text.SimpleDateFormat;
import java.util.Date;

public class NotesTakerActivity extends AppCompatActivity {

    EditText edit_text_notes, edit_text_title;
    ImageView imageview_save;
    Button btnSelectImage, btnRemoveImage;
    ImageView ivSelectedImage;
    Notes notes;
    boolean isOldNote = false;
    private String selectedImagePath = "";

    //запрос разрешений
    private final ActivityResultLauncher<String> documentLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    //постоянный доступ к файлу
                    getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    selectedImagePath = uri.toString();
                    ivSelectedImage.setImageURI(uri);
                    ivSelectedImage.setVisibility(View.VISIBLE);
                }
            }
    );
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        documentLauncher.launch("image/*");
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes_taker);

        imageview_save = findViewById(R.id.imageview_save);
        edit_text_notes = findViewById(R.id.edit_text_notes);
        edit_text_title = findViewById(R.id.edit_text_title);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnRemoveImage = findViewById(R.id.btnRemoveImage);
        ivSelectedImage = findViewById(R.id.ivSelectedImage);

        notes = new Notes();

        try {
            notes = (Notes) getIntent().getSerializableExtra("old_note");
            if (notes != null) {
                edit_text_title.setText(notes.getTitle());
                edit_text_notes.setText(notes.getNotes());
                isOldNote = true;

                //Загружаем фото, если есть
                if (notes.hasImage() && notes.getImagePath() != null && !notes.getImagePath().isEmpty()) {
                    selectedImagePath = notes.getImagePath();
                    ivSelectedImage.setImageURI(Uri.parse(selectedImagePath));
                    ivSelectedImage.setVisibility(View.VISIBLE);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        //кнопка выбора фото
        btnSelectImage.setOnClickListener(v -> openGallery());

        btnRemoveImage.setOnClickListener(v -> {
            selectedImagePath = "";
            ivSelectedImage.setImageDrawable(null);
            ivSelectedImage.setVisibility(View.GONE);
            Toast.makeText(this, "Фото удалено", Toast.LENGTH_SHORT).show();
        });

        imageview_save.setOnClickListener(v -> saveNote());
    }


    private void saveNote() {
        String title = edit_text_title.getText().toString();
        String description = edit_text_notes.getText().toString();

        if (description.isEmpty()) {
            Toast.makeText(this, "Пожалуйста, введите содержание заметки", Toast.LENGTH_SHORT).show();
            return;
        }

        SimpleDateFormat formatter = new SimpleDateFormat("EEE, d MMM yyyy HH:mm:ss");
        Date date = new Date();

        long currentUserId = getSharedPreferences("app_prefs", MODE_PRIVATE).getLong("user_id", -1);

        if (!isOldNote) {
            notes = new Notes();
        }

        notes.setTitle(title);
        notes.setNotes(description);
        notes.setDate(formatter.format(date));
        notes.setUserId(currentUserId);
        notes.setImagePath(selectedImagePath);  //путь к фото

        Intent intent = new Intent();
        intent.putExtra("notes", notes);
        setResult(Activity.RESULT_OK, intent);
        finish();
    }
}
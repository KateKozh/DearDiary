package com.example.deardiary;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.deardiary.Database.RoomDB;
import com.example.deardiary.Models.User;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvRegisterLink;
    private RoomDB database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        database = RoomDB.getInstance(this);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegisterLink = findViewById(R.id.tvRegisterLink);

        btnLogin.setOnClickListener(v -> login());

        tvRegisterLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        new Thread(() -> {
            //существует ли пользователь с именем "admin"
            User admin = database.mainDAO().getUserByUsername("admin");

            if (admin == null) {
                //админа нет - создаём
                User newAdmin = new User("admin", "admin");
                newAdmin.setAdmin(true);  //делаем администратором
                database.mainDAO().insertUser(newAdmin);
            }
        }).start();
    }

    private void login() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        //проверка в отдельном потоке
        new Thread(() -> {
            User user = database.mainDAO().login(username, password);

            runOnUiThread(() -> {
                if (user != null) {
                    //сохранение данных пользователя
                    getSharedPreferences("app_prefs", MODE_PRIVATE)
                            .edit()
                            .putLong("user_id", user.getId())
                            .putString("username", user.getUsername())
                            .putBoolean("is_logged_in", true)
                            .apply();

                    if (user.isAdmin()) {
                        //админ-панель
                        Toast.makeText(LoginActivity.this,
                                "Добро пожаловать, администратор!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, AdminActivity.class));
                    } else {
                        //список заметок
                        Toast.makeText(LoginActivity.this,
                                "Добро пожаловать, " + username, Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    }
                    finish();
                } else {
                    Toast.makeText(this, "Неверное имя пользователя или пароль", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}
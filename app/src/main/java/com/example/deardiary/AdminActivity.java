package com.example.deardiary;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.deardiary.Adapter.UserAdapter;
import com.example.deardiary.Database.RoomDB;
import com.example.deardiary.Models.User;

import java.util.List;

public class AdminActivity extends AppCompatActivity {

    private RecyclerView recyclerViewUsers; //список пользователей
    private Button btnBack;
    private RoomDB database;  //база данных
    private List<User> userList; //список пользователей из БД
    private UserAdapter userAdapter;  //адаптер для списка

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        //экземпляр базы данных
        database = RoomDB.getInstance(this);

        recyclerViewUsers = findViewById(R.id.recyclerViewUsers);
        btnBack = findViewById(R.id.btnBack);

        //список пользователей
        loadUsers();

        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }



    //загрузка списка пользователей из базы данных
    private void loadUsers() {
        new Thread(() -> {
            userList = database.mainDAO().getAllUsers();

            //обновление UI в главном потоке
            runOnUiThread(() -> {
                userAdapter = new UserAdapter(userList, database, this::loadUsers);
                recyclerViewUsers.setLayoutManager(new LinearLayoutManager(this));
                recyclerViewUsers.setAdapter(userAdapter);
            });
        }).start();
    }
}
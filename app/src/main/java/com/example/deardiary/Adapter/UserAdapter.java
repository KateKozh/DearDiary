package com.example.deardiary.Adapter;

import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.deardiary.Database.RoomDB;
import com.example.deardiary.Models.User;
import com.example.deardiary.R;

import java.util.List;

//адаптер для отображения списка пользователей в админ-панели
public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private List<User> userList; //Список всех пользователей
    private RoomDB database; //База данных
    private Runnable onDataChanged; //Функция для обновления списка после удаления

    private Context context;
    // Конструктор
    public UserAdapter(List<User> userList, RoomDB database, Runnable onDataChanged) {
        this.userList = userList;
        this.database = database;
        this.onDataChanged = onDataChanged;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        //загружаем layout для одного элемента списка
        this.context = parent.getContext();
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        //получаем пользователя из списка
        User user = userList.get(position);

        //устанавливаем имя пользователя
        holder.tvUsername.setText(user.getUsername());

        //устанавливаем тип пользователя
        if (user.isAdmin()) {
            holder.tvUserType.setText("Администратор");
            holder.btnDelete.setEnabled(false);
            holder.btnDelete.setText("Нельзя");
        } else {
            holder.tvUserType.setText("Обычный пользователь");
            holder.btnDelete.setEnabled(true);
            holder.btnDelete.setText("Удалить");
        }

        //обработчик нажатия на кнопку "Удалить"
        holder.btnDelete.setOnClickListener(v -> {
            new Thread(() -> {
                //удаляем все заметки этого пользователя
                database.mainDAO().deleteUserNotes(user.getId());
                //удаляем самого пользователя
                database.mainDAO().deleteUser(user.getId());

                //возвращаемся в главный поток для обновления UI
                new Handler(Looper.getMainLooper()).post(() -> {
                    //удаляем пользователя из списка
                    userList.remove(position);
                    //уведомляем адаптер, что элемент удалён
                    notifyItemRemoved(position);
                    //обновляем весь список
                    if (onDataChanged != null) {
                        onDataChanged.run();
                    }
                    Toast.makeText(v.getContext(),
                            "Пользователь " + user.getUsername() + " удалён",
                            Toast.LENGTH_SHORT).show();
                });
            }).start();
        });
    }

    @Override
    public int getItemCount() {
        return userList == null ? 0 : userList.size();
    }

    //внутренний класс для хранения элементов одного пользователя
    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvUsername; //Имя пользователя
        TextView tvUserType; //Тип
        Button btnDelete; //Кнопка удаления

        UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUsername = itemView.findViewById(R.id.tvUsername);
            tvUserType = itemView.findViewById(R.id.tvUserType);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
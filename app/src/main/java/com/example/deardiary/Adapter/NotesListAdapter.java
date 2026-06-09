package com.example.deardiary.Adapter;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.deardiary.Models.Notes;
import com.example.deardiary.NotesClickListener;
import com.example.deardiary.R;

import java.util.List;

public class NotesListAdapter extends RecyclerView.Adapter<NotesListAdapter.NotesViewHolder> {

    private List<Notes> notes;
    private NotesClickListener listener;

    public NotesListAdapter(List<Notes> notes, NotesClickListener listener) {
        this.notes = notes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NotesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.notes_list, parent, false);
        return new NotesViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotesViewHolder holder, int position) {
        Notes note = notes.get(position);

        holder.textview_title.setText(note.getTitle());
        holder.textview_title.setSelected(true);
        holder.textview_notes.setText(note.getNotes());
        holder.textview_date.setText(note.getDate());

        //показывает фото
        if (note.hasImage() && note.getImagePath() != null && !note.getImagePath().isEmpty()) {
            holder.imageview_note.setVisibility(View.VISIBLE);
            holder.imageview_note.setImageURI(Uri.parse(note.getImagePath()));
        } else {
            holder.imageview_note.setVisibility(View.GONE);
        }

        //показывает иконку закрепления
        if (note.isPinned()) {
            holder.imageview_pin.setImageResource(R.drawable.pinicon);
            holder.imageview_pin.setVisibility(View.VISIBLE);
        } else {
            holder.imageview_pin.setVisibility(View.GONE);
        }

        //обработчики нажатий
        holder.itemView.setOnClickListener(v -> listener.onClick(note));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(note, holder.notes_container);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return notes == null ? 0 : notes.size();
    }

    public void filterList(List<Notes> filteredList) {
        this.notes = filteredList;
        notifyDataSetChanged();
    }

    //внутренний класс ViewHolder
    static class NotesViewHolder extends RecyclerView.ViewHolder {
        TextView textview_title, textview_notes, textview_date;
        ImageView imageview_pin;
        ImageView imageview_note;
        CardView notes_container;

        public NotesViewHolder(@NonNull View itemView) {
            super(itemView);
            textview_title = itemView.findViewById(R.id.textview_title);
            textview_notes = itemView.findViewById(R.id.textview_notes);
            textview_date = itemView.findViewById(R.id.textview_date);
            imageview_pin = itemView.findViewById(R.id.imageview_pin);
            imageview_note = itemView.findViewById(R.id.ivNoteImage);
            notes_container = itemView.findViewById(R.id.notes_container);
        }
    }
}
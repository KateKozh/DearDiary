package com.example.deardiary;

import androidx.cardview.widget.CardView;

import com.example.deardiary.Models.Notes;

public interface NotesClickListener {

    void onClick(Notes notes);
    void onLongClick(Notes notes, CardView cardView);
}

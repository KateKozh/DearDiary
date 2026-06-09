package com.example.deardiary.fragments;



import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.deardiary.Adapter.NotesListAdapter;
import com.example.deardiary.Database.RoomDB;
import com.example.deardiary.MainActivity;
import com.example.deardiary.Models.Notes;
import com.example.deardiary.NotesClickListener;
import com.example.deardiary.NotesTakerActivity;
import com.example.deardiary.R;

import java.util.ArrayList;
import java.util.List;

public class NotesFragment extends Fragment implements PopupMenu.OnMenuItemClickListener {

    RecyclerView recyclerView;
    ImageButton fab_add;
    NotesListAdapter notesListAdapter;
    RoomDB database;
    List<Notes> notes = new ArrayList<>();
    SearchView searchView_home;
    Notes selectedNote;

    private long currentUserId;
    private String currentUsername;

    public NotesFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_notes, container, false);

        currentUserId = requireActivity()
                .getSharedPreferences("app_prefs", Activity.MODE_PRIVATE)
                .getLong("user_id", -1);

        currentUsername = requireActivity().getSharedPreferences("app_prefs", Activity.MODE_PRIVATE).getString("username", "");

        recyclerView = view.findViewById(R.id.recycler_home);
        fab_add = view.findViewById(R.id.fab_add);
        searchView_home = view.findViewById(R.id.searchView_home);

        ImageView ivLogout = view.findViewById(R.id.ivLogout);

        database = RoomDB.getInstance(requireContext());

        notes.clear();
        notes.addAll(database.mainDAO().getNotesForUser(currentUserId));

        updateRecycler(notes);

        ivLogout.setOnClickListener(v -> {

            ((MainActivity) requireActivity())
                    .loadFragment(new ProfileFragment());

        });

        fab_add.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), NotesTakerActivity.class);
            startActivityForResult(intent, 101);
        });

        searchView_home.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return true;
            }
        });

        return view;
    }

    private void filter(String newText) {

        List<Notes> filteredList = new ArrayList<>();

        boolean isFilterApplied = !newText.isEmpty();

        for (Notes singleNote : notes) {

            if (isFilterApplied &&
                    (singleNote.getTitle().toLowerCase().contains(newText.toLowerCase())
                            || singleNote.getNotes().toLowerCase().contains(newText.toLowerCase()))) {

                filteredList.add(singleNote);
            }
        }

        if (isFilterApplied) {
            notesListAdapter.filterList(filteredList);
        } else {
            notesListAdapter.filterList(notes);
        }
    }

    private void refreshNotesList() {

        notes.clear();

        notes.addAll(database.mainDAO().getNotesForUser(currentUserId));

        notesListAdapter.notifyDataSetChanged();
    }

    private void updateRecycler(List<Notes> notes) {

        recyclerView.setHasFixedSize(true);

        recyclerView.setLayoutManager(
                new StaggeredGridLayoutManager(2, LinearLayoutManager.VERTICAL));

        notesListAdapter = new NotesListAdapter(notes, notesClickListener);

        recyclerView.setAdapter(notesListAdapter);
    }

    @Override
    public void onActivityResult(int requestCode,
                                 int resultCode,
                                 @Nullable Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 101) {

            if (resultCode == Activity.RESULT_OK && data != null) {

                Notes new_notes =
                        (Notes) data.getSerializableExtra("notes");

                if (new_notes != null) {

                    database.mainDAO().insert(new_notes);

                    refreshNotesList();
                }
            }
        }

        if (requestCode == 102) {

            if (resultCode == Activity.RESULT_OK && data != null) {

                Notes updated_note =
                        (Notes) data.getSerializableExtra("notes");

                if (updated_note != null) {

                    database.mainDAO().update(updated_note);

                    refreshNotesList();
                }
            }
        }
    }

    private final NotesClickListener notesClickListener = new NotesClickListener() {

        @Override
        public void onClick(Notes notes) {

            Intent intent = new Intent(getActivity(), NotesTakerActivity.class);

            intent.putExtra("old_note", notes);

            startActivityForResult(intent, 102);
        }

        @Override
        public void onLongClick(Notes notes, CardView cardView) {

            selectedNote = notes;

            showPopUp(cardView);
        }
    };

    private void showPopUp(CardView cardView) {

        PopupMenu popupMenu = new PopupMenu(requireContext(), cardView);

        popupMenu.setOnMenuItemClickListener(this);

        popupMenu.inflate(R.menu.popup_menu);

        popupMenu.show();
    }

    @Override
    public boolean onMenuItemClick(android.view.MenuItem item) {

        int itemId = item.getItemId();

        if (itemId == R.id.pin) {

            if (selectedNote != null) {

                if (selectedNote.isPinned()) {

                    database.mainDAO().pin(selectedNote.getID(), false);

                    Toast.makeText(getContext(),
                            "Заметка откреплена",
                            Toast.LENGTH_SHORT).show();

                } else {

                    database.mainDAO().pin(selectedNote.getID(), true);

                    Toast.makeText(getContext(),
                            "Заметка закреплена",
                            Toast.LENGTH_SHORT).show();
                }

                refreshNotesList();
            }

            return true;
        }

        else if (itemId == R.id.delete) {

            database.mainDAO().delete(selectedNote);

            refreshNotesList();

            Toast.makeText(getContext(),
                    "Заметка удалена",
                    Toast.LENGTH_SHORT).show();

            return true;
        }

        return false;


    }

    @Override
    public void onResume() {
        super.onResume();

        if (database != null) {
            refreshNotesList();
        }
    }
}
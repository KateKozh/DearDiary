package com.example.deardiary.fragments;


import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.example.deardiary.LoginActivity;
import com.example.deardiary.R;

public class ProfileFragment extends Fragment {

    public ProfileFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        TextView tvUsername = view.findViewById(R.id.tvUsername);
        Button btnBack = view.findViewById(R.id.btnBack);
        Button btnLogout = view.findViewById(R.id.btnLogout);

        String username = requireActivity()
                .getSharedPreferences("app_prefs", requireActivity().MODE_PRIVATE)
                .getString("username", "");

        tvUsername.setText(username);

        btnBack.setOnClickListener(v -> {
            requireActivity()
                    .getSupportFragmentManager()
                    .popBackStack();

        });

        btnLogout.setOnClickListener(v -> {
            requireActivity()
                    .getSharedPreferences("app_prefs", requireActivity().MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply();

            Intent intent = new Intent(getActivity(),
                    LoginActivity.class);

            startActivity(intent);
            requireActivity().finish();

        });

        return view;
    }
}
package com.example.admin;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import com.aniketjain.weatherapp.R;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;


public class AddEditNewsFragment extends DialogFragment {

    private EditText edtTitle, edtDesc, edtUrl;
    private MaterialButton btnSubmit;
    private News newsToEdit;
    private DatabaseReference newsRef;

    public static AddEditNewsFragment newInstance(News news) {
        AddEditNewsFragment fragment = new AddEditNewsFragment();
        Bundle args = new Bundle();
        args.putSerializable("news", news);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_edit_news, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        edtTitle = view.findViewById(R.id.edtTitle);
        edtDesc = view.findViewById(R.id.edtDescription);
        edtUrl = view.findViewById(R.id.edtUrl);
        btnSubmit = view.findViewById(R.id.btnSubmit);
        newsRef = FirebaseDatabase.getInstance().getReference("news");

        if (getArguments() != null) {
            newsToEdit = (News) getArguments().getSerializable("news");
            if (newsToEdit != null) {
                edtTitle.setText(newsToEdit.title);
                edtDesc.setText(newsToEdit.description);
                edtUrl.setText(newsToEdit.url);
                btnSubmit.setText("Update News");
            }
        }

        btnSubmit.setOnClickListener(v -> {
            String title = edtTitle.getText().toString().trim();
            String desc = edtDesc.getText().toString().trim();
            String url = edtUrl.getText().toString().trim();

            if (TextUtils.isEmpty(title) || TextUtils.isEmpty(desc)) {
                Toast.makeText(getContext(), "Title & Description required", Toast.LENGTH_SHORT).show();
                return;
            }

            if (newsToEdit == null) {
                String id = newsRef.push().getKey();
                News news = new News(id, title, desc, url, System.currentTimeMillis());
                newsRef.child(id).setValue(news);
                Toast.makeText(getContext(), "News added", Toast.LENGTH_SHORT).show();
            } else {
                newsToEdit.title = title;
                newsToEdit.description = desc;
                newsToEdit.url = url;
                newsRef.child(newsToEdit.id).setValue(newsToEdit);
                Toast.makeText(getContext(), "News updated", Toast.LENGTH_SHORT).show();
            }

            dismiss();
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }

}
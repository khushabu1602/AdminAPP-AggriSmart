package com.example.admin;

import android.app.AlertDialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.aniketjain.weatherapp.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;


public class AIAssistantFragment extends Fragment {

    private RecyclerView priceRecycler;
    private FloatingActionButton fabAdd;
    private List<MarketPriceModel> priceList = new ArrayList<>();
    private MarketPriceAdapter adapter;
    private DatabaseReference databaseRef;

    public AIAssistantFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_a_i_assistant, container, false);

        priceRecycler = view.findViewById(R.id.priceRecycler);
        fabAdd = view.findViewById(R.id.fabAdd);

        databaseRef = FirebaseDatabase.getInstance().getReference("market_prices");

        adapter = new MarketPriceAdapter(getContext(), priceList);
        priceRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
        priceRecycler.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> showAddPopup());

        fetchDataFromFirebase();

        return view;
    }

    private void showAddPopup() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_crop, null);
        builder.setView(dialogView);

        EditText etCrop = dialogView.findViewById(R.id.etCrop);
        EditText etMin = dialogView.findViewById(R.id.etMin);
        EditText etMax = dialogView.findViewById(R.id.etMax);
        EditText etMandi = dialogView.findViewById(R.id.etMandi);
        Button btnSave = dialogView.findViewById(R.id.btnSave);

        AlertDialog dialog = builder.create();
        dialog.show();

        btnSave.setOnClickListener(v -> {
            String crop = etCrop.getText().toString().trim();
            String min = etMin.getText().toString().trim();
            String max = etMax.getText().toString().trim();
            String mandi = etMandi.getText().toString().trim();

            if (crop.isEmpty() || min.isEmpty() || max.isEmpty() || mandi.isEmpty()) {
                Toast.makeText(getContext(), "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            long timestamp = System.currentTimeMillis();
            MarketPriceModel model = new MarketPriceModel(crop, Integer.parseInt(min), Integer.parseInt(max), mandi, timestamp);
            databaseRef.child(String.valueOf(timestamp)).setValue(model);
            dialog.dismiss();
        });
    }

    private void fetchDataFromFirebase() {
        databaseRef.orderByChild("timestamp").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                priceList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    MarketPriceModel model = snap.getValue(MarketPriceModel.class);
                    priceList.add(model);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load data", Toast.LENGTH_SHORT).show();
            }
        });
    }

}
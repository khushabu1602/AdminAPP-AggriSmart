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


public class RentalMachineFragment extends Fragment {


    RecyclerView recyclerRental;
    FloatingActionButton fabAdd;
    List<MachineRentalModel> rentalList;
    MachineRentalAdapter adapter;
    DatabaseReference ref;

    public RentalMachineFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_rental_machine, container, false);

        recyclerRental = v.findViewById(R.id.recyclerRental);
        fabAdd = v.findViewById(R.id.fabAddRental);
        rentalList = new ArrayList<>();
        adapter = new MachineRentalAdapter(getContext(), rentalList);
        recyclerRental.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerRental.setAdapter(adapter);

        ref = FirebaseDatabase.getInstance().getReference("machine_rentals");

        fabAdd.setOnClickListener(view -> showAddDialog());

        loadData();
        return v;

    }

    private void loadData() {
        ref.orderByChild("timestamp").addValueEventListener(new ValueEventListener() {
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                rentalList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    MachineRentalModel model = snap.getValue(MachineRentalModel.class);
                    rentalList.add(model);
                }
                adapter.notifyDataSetChanged();
            }
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void showAddDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_machine_rental, null);
        builder.setView(dialogView);
        builder.setTitle("Add Machine for Rent");

        EditText etPerson = dialogView.findViewById(R.id.etPerson);
        EditText etMobile = dialogView.findViewById(R.id.etMobile);
        EditText etMachine = dialogView.findViewById(R.id.etMachine);
        EditText etPrice = dialogView.findViewById(R.id.etPrice);
        EditText etAddress = dialogView.findViewById(R.id.etAddress);

        builder.setPositiveButton("Submit", (dialog, which) -> {
            String person = etPerson.getText().toString().trim();
            String mobile = etMobile.getText().toString().trim();
            String machine = etMachine.getText().toString().trim();
            String price = etPrice.getText().toString().trim();
            String address = etAddress.getText().toString().trim();

            if (person.isEmpty() || mobile.isEmpty() || machine.isEmpty() || price.isEmpty() || address.isEmpty()) {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            long ts = System.currentTimeMillis();
            MachineRentalModel model = new MachineRentalModel(person, mobile, machine, price, address, ts);
            ref.child(String.valueOf(ts)).setValue(model);
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

}
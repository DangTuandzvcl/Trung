package com.tuanda.ph49753.trung;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;


import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.tuanda.ph49753.trung.db.DBHelper;
import com.tuanda.ph49753.trung.model.Contact;
import com.tuanda.ph49753.trung.ui.ContactAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;


import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {


    private RecyclerView recyclerView;
    private ContactAdapter adapter;
    private DBHelper db;
    private List<Contact> contactList = new ArrayList<>();
    private ActivityResultLauncher<Intent> addEditLauncher;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        db = new DBHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        FloatingActionButton fab = findViewById(R.id.fabAdd);


        adapter = new ContactAdapter(this, contactList, (contact, view) -> showContactMenu(contact));
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);


        fab.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, AddEditContactActivity.class);
            addEditLauncher.launch(i);
        });


        addEditLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
// refresh list after add or edit
            loadContacts();
        });


        loadContacts();
    }


    private void loadContacts() {
        contactList = db.getAllContacts();
        adapter.setContacts(contactList);
    }
    private void showContactMenu(Contact contact) {
        String[] items = {"Xem chi tiết", "Sửa", "Xóa"};
        new AlertDialog.Builder(this)
                .setTitle(contact.getName())
                .setItems(items, (dialog, which) -> {
                    switch (which) {
                        case 0: // view
                            showContactDetails(contact);
                            break;
                        case 1: // edit
                            Intent i = new Intent(MainActivity.this, AddEditContactActivity.class);
                            i.putExtra("id", contact.getId());
                            addEditLauncher.launch(i);
                            break;
                        case 2: // delete
                            confirmDelete(contact);
                            break;
                    }
                })
                .show();
    }


    private void showContactDetails(Contact c) {
        String message = "Tên: " + c.getName() + "\nSĐT: " + c.getPhone() + "\nEmail: " + c.getEmail();
        new AlertDialog.Builder(this)
                .setTitle("Chi tiết liên hệ")
                .setMessage(message)
                .setPositiveButton("Đóng", null)
                .show();
    }


    private void confirmDelete(Contact c) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa liên hệ " + c.getName() + "?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    int rows = db.deleteContact(c.getId());
                    if (rows > 0) {
                        Toast.makeText(MainActivity.this, "Đã xóa", Toast.LENGTH_SHORT).show();
                        loadContacts();
                    } else {
                        Toast.makeText(MainActivity.this, "Xóa thất bại", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
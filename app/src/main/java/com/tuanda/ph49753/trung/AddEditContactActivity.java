package com.tuanda.ph49753.trung;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.tuanda.ph49753.trung.db.DBHelper;
import com.tuanda.ph49753.trung.model.Contact;

public class AddEditContactActivity extends AppCompatActivity {

    private EditText etName, etPhone, etEmail;
    private Button btnSave;
    private DBHelper db;
    private int contactId = -1;
    private boolean isEditing = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_contact);

        // 🔹 Ánh xạ view
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        btnSave = findViewById(R.id.btnSave);

        // 🔹 Khởi tạo DB
        db = new DBHelper(this);

        // 🔹 Kiểm tra xem có đang sửa không
        if (getIntent() != null && getIntent().hasExtra("id")) {
            contactId = getIntent().getIntExtra("id", -1);
            if (contactId != -1) {
                Contact existingContact = db.getContactById(contactId);
                if (existingContact != null) {
                    etName.setText(existingContact.getName());
                    etPhone.setText(existingContact.getPhone());
                    etEmail.setText(existingContact.getEmail());
                    isEditing = true;
                }
            }
        }

        // 🔹 Đổi tiêu đề và nút theo trạng thái
        if (isEditing) {
            setTitle("Sửa liên hệ");
            btnSave.setText("Cập nhật");
        } else {
            setTitle("Thêm liên hệ mới");
            btnSave.setText("Lưu liên hệ");
        }

        // 🔹 Sự kiện lưu
        btnSave.setOnClickListener(v -> saveContact());
    }

    private void saveContact() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        // 🔹 Kiểm tra rỗng
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone)) {
            Toast.makeText(this, "Tên và SĐT không được để trống", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isEditing) {
            // 🔹 Thêm liên hệ mới
            Contact newContact = new Contact();
            newContact.setName(name);
            newContact.setPhone(phone);
            newContact.setEmail(email);

            long result = db.addContact(newContact);
            if (result > 0) {
                Toast.makeText(this, "Đã lưu liên hệ mới", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Lưu thất bại", Toast.LENGTH_SHORT).show();
            }
        } else {
            // 🔹 Cập nhật liên hệ cũ
            Contact updatedContact = new Contact(contactId, name, phone, email);
            int rows = db.updateContact(updatedContact);

            if (rows > 0) {
                Toast.makeText(this, "Đã cập nhật liên hệ", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
            }
        }
    }
}

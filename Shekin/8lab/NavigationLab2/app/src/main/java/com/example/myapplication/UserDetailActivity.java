package com.example.myapplication;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Activity для детального просмотра и редактирования записи.
 */
public class UserDetailActivity extends AppCompatActivity {

    public static final String EXTRA_USER_ID = "user_id";

    private TextView textViewTitle, textViewId;
    private EditText editTextName, editTextAge, editTextEmail;
    private Button buttonSave, buttonDelete, buttonBack;

    private DatabaseHelper dbHelper;
    private int userId = -1;
    private boolean isNewUser = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_detail);

        dbHelper = new DatabaseHelper(this);

        initViews();
        
        userId = getIntent().getIntExtra(EXTRA_USER_ID, -1);
        isNewUser = (userId == -1);

        if (isNewUser) {
            textViewTitle.setText("Новый пользователь");
            textViewId.setText("ID: (будет присвоен)");
        } else {
            loadUser();
        }

        setupButtons();
    }

    private void initViews() {
        textViewTitle = findViewById(R.id.textView_title);
        textViewId = findViewById(R.id.textView_id);
        editTextName = findViewById(R.id.editText_name);
        editTextAge = findViewById(R.id.editText_age);
        editTextEmail = findViewById(R.id.editText_email);
        buttonSave = findViewById(R.id.button_save);
        buttonDelete = findViewById(R.id.button_delete);
        buttonBack = findViewById(R.id.button_back);
    }

    private void loadUser() {
        Cursor cursor = dbHelper.getUserById(userId);
        
        if (cursor != null && cursor.moveToFirst()) {
            int idIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_ID);
            int nameIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_NAME);
            int ageIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_AGE);
            int emailIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_EMAIL);

            int id = cursor.getInt(idIndex);
            String name = cursor.getString(nameIndex);
            int age = cursor.getInt(ageIndex);
            String email = cursor.getString(emailIndex);

            textViewId.setText("ID: " + id);
            editTextName.setText(name);
            editTextAge.setText(String.valueOf(age));
            editTextEmail.setText(email != null ? email : "");

            textViewTitle.setText("Редактирование");
        } else {
            Toast.makeText(this, "Запись не найдена", Toast.LENGTH_SHORT).show();
            finish();
        }
        
        if (cursor != null) {
            cursor.close();
        }
    }

    private void setupButtons() {
        buttonSave.setOnClickListener(v -> saveUser());
        
        buttonDelete.setOnClickListener(v -> {
            if (!isNewUser) {
                confirmDelete();
            }
        });

        buttonBack.setOnClickListener(v -> finish());
    }

    private void saveUser() {
        String name = editTextName.getText().toString().trim();
        String ageStr = editTextAge.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();

        if (!validateInput(name, ageStr)) {
            return;
        }

        try {
            int age = Integer.parseInt(ageStr);

            if (age <= 0 || age > 150) {
                Toast.makeText(this, "Возраст должен быть от 1 до 150", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isNewUser) {
                long newId = dbHelper.addUser(name, age, email.isEmpty() ? null : email);
                Toast.makeText(this, "Пользователь добавлен с ID: " + newId, Toast.LENGTH_SHORT).show();
            } else {
                int count = dbHelper.updateUser(userId, name, age, email.isEmpty() ? null : email);
                if (count > 0) {
                    Toast.makeText(this, "Данные обновлены", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Ошибка при обновлении", Toast.LENGTH_SHORT).show();
                }
            }

            finish();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Некорректный возраст", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Удаление записи")
                .setMessage("Вы уверены, что хотите удалить эту запись?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    int count = dbHelper.deleteUser(userId);
                    if (count > 0) {
                        Toast.makeText(UserDetailActivity.this, "Запись удалена", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private boolean validateInput(String name, String ageStr) {
        if (TextUtils.isEmpty(name)) {
            Toast.makeText(this, "Введите имя", Toast.LENGTH_SHORT).show();
            editTextName.requestFocus();
            return false;
        }

        if (name.length() < 2 || name.length() > 50) {
            Toast.makeText(this, "Имя должно быть от 2 до 50 символов", Toast.LENGTH_SHORT).show();
            editTextName.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(ageStr)) {
            Toast.makeText(this, "Введите возраст", Toast.LENGTH_SHORT).show();
            editTextAge.requestFocus();
            return false;
        }

        return true;
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}

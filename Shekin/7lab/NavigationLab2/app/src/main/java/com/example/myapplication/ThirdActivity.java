package com.example.myapplication;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ThirdActivity extends AppCompatActivity {

    private EditText editTextName, editTextAge, editTextId;
    private Button addButton, updateButton, deleteButton, buttonToMain, buttonToSecond;
    private TableLayout tableLayout;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_third);

        dbHelper = new DatabaseHelper(this);

        initViews();
        setupNavigation();
        setupDatabaseButtons();
        loadUsers();
    }

    private void initViews() {
        editTextName = findViewById(R.id.editTextName);
        editTextAge = findViewById(R.id.editTextAge);
        editTextId = findViewById(R.id.editTextId);
        addButton = findViewById(R.id.addButton);
        updateButton = findViewById(R.id.updateButton);
        deleteButton = findViewById(R.id.deleteButton);
        buttonToMain = findViewById(R.id.button_to_main);
        buttonToSecond = findViewById(R.id.button_to_second);
        tableLayout = findViewById(R.id.tableLayout);
    }

    private void setupNavigation() {
        buttonToMain.setOnClickListener(v -> {
            Intent intent = new Intent(ThirdActivity.this, MainActivity.class);
            startActivity(intent);
        });

        buttonToSecond.setOnClickListener(v -> {
            Intent intent = new Intent(ThirdActivity.this, SecondActivity.class);
            startActivity(intent);
        });
    }

    private void setupDatabaseButtons() {
        addButton.setOnClickListener(v -> addUser());
        updateButton.setOnClickListener(v -> updateUser());
        deleteButton.setOnClickListener(v -> deleteUser());
    }

    private void addUser() {
        String name = editTextName.getText().toString().trim();
        String ageStr = editTextAge.getText().toString().trim();

        if (name.isEmpty() || ageStr.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int age = Integer.parseInt(ageStr);

            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COLUMN_NAME, name);
            values.put(DatabaseHelper.COLUMN_AGE, age);

            long id = db.insert(DatabaseHelper.TABLE_USERS, null, values);
            db.close();

            if (id != -1) {
                Toast.makeText(this, "Пользователь добавлен с ID: " + id, Toast.LENGTH_SHORT).show();
                clearInputs();
                loadUsers();
            } else {
                Toast.makeText(this, "Ошибка при добавлении", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Некорректный возраст", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateUser() {
        String idStr = editTextId.getText().toString().trim();
        String name = editTextName.getText().toString().trim();
        String ageStr = editTextAge.getText().toString().trim();

        if (idStr.isEmpty() || name.isEmpty() || ageStr.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            int age = Integer.parseInt(ageStr);

            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COLUMN_NAME, name);
            values.put(DatabaseHelper.COLUMN_AGE, age);

            int count = db.update(DatabaseHelper.TABLE_USERS, values,
                    DatabaseHelper.COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
            db.close();

            if (count > 0) {
                Toast.makeText(this, "Пользователь обновлен", Toast.LENGTH_SHORT).show();
                clearInputs();
                loadUsers();
            } else {
                Toast.makeText(this, "Пользователь с ID " + id + " не найден", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Некорректный ID или возраст", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteUser() {
        String idStr = editTextId.getText().toString().trim();

        if (idStr.isEmpty()) {
            Toast.makeText(this, "Введите ID для удаления", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int id = Integer.parseInt(idStr);

            SQLiteDatabase db = dbHelper.getWritableDatabase();
            int count = db.delete(DatabaseHelper.TABLE_USERS,
                    DatabaseHelper.COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
            db.close();

            if (count > 0) {
                Toast.makeText(this, "Пользователь удален", Toast.LENGTH_SHORT).show();
                clearInputs();
                loadUsers();
            } else {
                Toast.makeText(this, "Пользователь с ID " + id + " не найден", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Некорректный ID", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadUsers() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_USERS,
                new String[]{DatabaseHelper.COLUMN_ID, DatabaseHelper.COLUMN_NAME, DatabaseHelper.COLUMN_AGE},
                null, null, null, null, DatabaseHelper.COLUMN_ID + " DESC");

        tableLayout.removeAllViews();

        TableRow headerRow = new TableRow(this);
        headerRow.setBackgroundColor(Color.parseColor("#FF4081"));

        addTextToRow(headerRow, "ID", true);
        addTextToRow(headerRow, "Имя", true);
        addTextToRow(headerRow, "Возраст", true);

        tableLayout.addView(headerRow);
        addDivider();

        while (cursor.moveToNext()) {
            TableRow row = new TableRow(this);

            int idIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_ID);
            int nameIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_NAME);
            int ageIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_AGE);

            if (idIndex >= 0 && nameIndex >= 0 && ageIndex >= 0) {
                addTextToRow(row, String.valueOf(cursor.getInt(idIndex)), false);
                addTextToRow(row, cursor.getString(nameIndex), false);
                addTextToRow(row, String.valueOf(cursor.getInt(ageIndex)), false);

                tableLayout.addView(row);
                addDivider();
            }
        }

        cursor.close();
        db.close();
    }

    private void addTextToRow(TableRow row, String text, boolean isHeader) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, isHeader ? 16 : 14);
        textView.setTextColor(isHeader ? Color.WHITE : Color.BLACK);
        textView.setPadding(16, 12, 16, 12);
        textView.setGravity(Gravity.CENTER);

        TableRow.LayoutParams params = new TableRow.LayoutParams(
                0, TableRow.LayoutParams.WRAP_CONTENT, 1f);
        textView.setLayoutParams(params);

        if (!isHeader) {
            textView.setBackgroundColor(Color.parseColor("#F5F5F5"));
        }

        row.addView(textView);
    }

    private void addDivider() {
        View divider = new View(this);
        divider.setLayoutParams(new TableRow.LayoutParams(
                TableRow.LayoutParams.MATCH_PARENT, 2));
        divider.setBackgroundColor(Color.parseColor("#BDBDBD"));
        tableLayout.addView(divider);
    }

    private void clearInputs() {
        editTextName.setText("");
        editTextAge.setText("");
        editTextId.setText("");
        editTextName.requestFocus();
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
package com.example.myapplication;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Activity для работы с базой данных SQLite.
 * Реализует полный CRUD: Create, Read, Update, Delete.
 */
public class ThirdActivity extends AppCompatActivity {

    private EditText editTextSearch, editTextId;
    private Button addButton, updateButton, deleteButton, deleteAllButton;
    private Button buttonToMain, buttonToSecond;
    private ImageButton buttonSearch;
    private TableLayout tableLayout;
    private TextView textViewRecordsCount;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_third);

        dbHelper = new DatabaseHelper(this);

        initViews();
        setupNavigation();
        setupCrudButtons();
        setupSearch();
        loadUsers();
    }

    private void initViews() {
        editTextSearch = findViewById(R.id.editTextSearch);
        editTextId = findViewById(R.id.editTextId);
        addButton = findViewById(R.id.addButton);
        updateButton = findViewById(R.id.updateButton);
        deleteButton = findViewById(R.id.deleteButton);
        deleteAllButton = findViewById(R.id.deleteAllButton);
        buttonSearch = findViewById(R.id.buttonSearch);
        buttonToMain = findViewById(R.id.button_to_main);
        buttonToSecond = findViewById(R.id.button_to_second);
        tableLayout = findViewById(R.id.tableLayout);
        textViewRecordsCount = findViewById(R.id.textView_records_count);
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

    private void setupCrudButtons() {
        // Добавление записи - переход к новому пользователю
        addButton.setOnClickListener(v -> {
            Intent intent = new Intent(ThirdActivity.this, UserDetailActivity.class);
            startActivity(intent);
        });

        // Обновление по ID
        updateButton.setOnClickListener(v -> {
            String idStr = editTextId.getText().toString().trim();
            if (TextUtils.isEmpty(idStr)) {
                Toast.makeText(this, "Введите ID записи для редактирования", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                int id = Integer.parseInt(idStr);
                Intent intent = new Intent(ThirdActivity.this, UserDetailActivity.class);
                intent.putExtra(UserDetailActivity.EXTRA_USER_ID, id);
                startActivity(intent);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Некорректный ID", Toast.LENGTH_SHORT).show();
            }
        });

        // Удаление по ID
        deleteButton.setOnClickListener(v -> {
            String idStr = editTextId.getText().toString().trim();
            if (TextUtils.isEmpty(idStr)) {
                Toast.makeText(this, "Введите ID для удаления", Toast.LENGTH_SHORT).show();
                return;
            }
            confirmDelete(Integer.parseInt(idStr));
        });

        // Удаление всех записей
        deleteAllButton.setOnClickListener(v -> confirmDeleteAll());
    }

    private void setupSearch() {
        buttonSearch.setOnClickListener(v -> searchUsers());
        
        editTextSearch.setOnEditorActionListener((v, actionId, event) -> {
            searchUsers();
            return true;
        });
    }

    // ==================== CREATE ====================
    // Создание записей теперь осуществляется через UserDetailActivity

    // ==================== READ ====================

    private void loadUsers() {
        Cursor cursor = dbHelper.getAllUsers();
        displayCursor(cursor);
        cursor.close();
    }

    private void searchUsers() {
        String query = editTextSearch.getText().toString().trim();
        
        if (query.isEmpty()) {
            loadUsers();
            return;
        }

        Cursor cursor = dbHelper.searchUsersByName(query);
        displayCursor(cursor);
        cursor.close();
    }

    private void displayCursor(Cursor cursor) {
        tableLayout.removeAllViews();

        // Заголовок таблицы
        TableRow headerRow = createHeaderRow();
        tableLayout.addView(headerRow);
        addDivider();

        int count = 0;
        while (cursor.moveToNext()) {
            int idIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_ID);
            int nameIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_NAME);
            int ageIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_AGE);
            int emailIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_EMAIL);

            if (idIndex >= 0 && nameIndex >= 0 && ageIndex >= 0) {
                int id = cursor.getInt(idIndex);
                String name = cursor.getString(nameIndex);
                int age = cursor.getInt(ageIndex);
                String email = cursor.getString(emailIndex);

                TableRow row = createDataRow(id, name, age, email);
                tableLayout.addView(row);
                addDivider();
                count++;
            }
        }

        updateRecordsCount(count);
    }

    private TableRow createHeaderRow() {
        TableRow row = new TableRow(this);
        row.setBackgroundColor(Color.parseColor("#3F51B5"));

        addHeaderTextToRow(row, "ID");
        addHeaderTextToRow(row, "Имя");
        addHeaderTextToRow(row, "Возраст");
        addHeaderTextToRow(row, "Email");

        return row;
    }

    private TableRow createDataRow(int id, String name, int age, String email) {
        TableRow row = new TableRow(this);

        addDataTextToRow(row, String.valueOf(id));
        
        // Имя с кликом для редактирования
        TextView nameView = addDataTextToRow(row, name);
        nameView.setOnClickListener(v -> onRecordClick(id, name, age, email));
        nameView.setTextColor(Color.parseColor("#1976D2"));
        nameView.setClickable(true);

        addDataTextToRow(row, String.valueOf(age));
        addDataTextToRow(row, email != null ? email : "-");

        return row;
    }

    private void onRecordClick(int id, String name, int age, String email) {
        // Переход к редактированию записи
        Intent intent = new Intent(ThirdActivity.this, UserDetailActivity.class);
        intent.putExtra(UserDetailActivity.EXTRA_USER_ID, id);
        startActivity(intent);
    }

    private void addDivider() {
        View divider = new View(this);
        divider.setLayoutParams(new TableRow.LayoutParams(
                TableRow.LayoutParams.MATCH_PARENT, 1));
        divider.setBackgroundColor(Color.parseColor("#BDBDBD"));
        tableLayout.addView(divider);
    }

    private TextView addHeaderTextToRow(TableRow row, String text) {
        TextView textView = createTextView(text, true);
        textView.setTextColor(Color.WHITE);
        row.addView(textView);
        return textView;
    }

    private TextView addDataTextToRow(TableRow row, String text) {
        TextView textView = createTextView(text, false);
        row.addView(textView);
        return textView;
    }

    private TextView createTextView(String text, boolean isHeader) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, isHeader ? 14 : 13);
        textView.setPadding(8, 10, 8, 10);
        textView.setGravity(Gravity.CENTER);

        TableRow.LayoutParams params = new TableRow.LayoutParams(
                0, TableRow.LayoutParams.WRAP_CONTENT, 1f);
        textView.setLayoutParams(params);

        if (!isHeader) {
            textView.setBackgroundColor(Color.parseColor("#F5F5F5"));
        }

        return textView;
    }

    private void updateRecordsCount(int count) {
        textViewRecordsCount.setText("Записей: " + count);
    }

    // ==================== DELETE ====================

    private void confirmDelete(int id) {
        new AlertDialog.Builder(this)
                .setTitle("Удаление записи")
                .setMessage("Вы уверены, что хотите удалить запись с ID=" + id + "?")
                .setPositiveButton("Удалить", (dialog, which) -> deleteUser(id))
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void deleteUser(int id) {
        int count = dbHelper.deleteUser(id);

        if (count > 0) {
            Toast.makeText(this, "Пользователь удален", Toast.LENGTH_SHORT).show();
            editTextId.setText("");
            loadUsers();
        } else {
            Toast.makeText(this, "Пользователь с ID " + id + " не найден", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDeleteAll() {
        int count = dbHelper.getUsersCount();
        
        if (count == 0) {
            Toast.makeText(this, "База данных пуста", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Удаление всех записей")
                .setMessage("Вы уверены, что хотите удалить ВСЕ " + count + " записей?")
                .setPositiveButton("Удалить всё", (dialog, which) -> deleteAllUsers())
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void deleteAllUsers() {
        int count = dbHelper.deleteAllUsers();
        Toast.makeText(this, "Удалено записей: " + count, Toast.LENGTH_SHORT).show();
        editTextId.setText("");
        editTextSearch.setText("");
        loadUsers();
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}

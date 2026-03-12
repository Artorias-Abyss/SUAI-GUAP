package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Helper класс для работы с SQLite базой данных пользователей.
 * Реализует CRUD операции: Create, Read, Update, Delete.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "UserDatabase.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_USERS = "users";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_AGE = "age";
    public static final String COLUMN_EMAIL = "email";

    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_NAME + " TEXT NOT NULL,"
            + COLUMN_AGE + " INTEGER NOT NULL,"
            + COLUMN_EMAIL + " TEXT" + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Добавляем колонку email для версии 2
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_EMAIL + " TEXT");
        } else {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
            onCreate(db);
        }
    }

    // ==================== CREATE ====================

    /**
     * Добавление нового пользователя в базу данных
     * @param name имя пользователя
     * @param age возраст
     * @param email email (может быть null)
     * @return ID новой записи или -1 при ошибке
     */
    public long addUser(String name, int age, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_AGE, age);
        values.put(COLUMN_EMAIL, email);

        long id = db.insert(TABLE_USERS, null, values);
        db.close();
        return id;
    }

    // ==================== READ ====================

    /**
     * Получение всех пользователей из базы данных
     * @return Cursor со всеми записями
     */
    public Cursor getAllUsers() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_USERS,
                new String[]{COLUMN_ID, COLUMN_NAME, COLUMN_AGE, COLUMN_EMAIL},
                null, null, null, null,
                COLUMN_ID + " DESC");
    }

    /**
     * Поиск пользователя по ID
     * @param id ID пользователя
     * @return Cursor с найденной записью или null
     */
    public Cursor getUserById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_USERS,
                new String[]{COLUMN_ID, COLUMN_NAME, COLUMN_AGE, COLUMN_EMAIL},
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)},
                null, null, null);
    }

    /**
     * Поиск пользователей по имени (частичное совпадение)
     * @param name часть имени для поиска
     * @return Cursor с найденными записями
     */
    public Cursor searchUsersByName(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_USERS,
                new String[]{COLUMN_ID, COLUMN_NAME, COLUMN_AGE, COLUMN_EMAIL},
                COLUMN_NAME + " LIKE ?",
                new String[]{"%" + name + "%"},
                null, null,
                COLUMN_NAME + " ASC");
    }

    /**
     * Проверка существования пользователя с таким именем
     * @param name имя для проверки
     * @return true если пользователь существует
     */
    public boolean isUserExists(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_ID},
                COLUMN_NAME + " = ?",
                new String[]{name},
                null, null, null);

        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    /**
     * Получение количества записей в базе
     * @return количество пользователей
     */
    public int getUsersCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USERS, null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    // ==================== UPDATE ====================

    /**
     * Обновление данных пользователя
     * @param id ID пользователя
     * @param name новое имя
     * @param age новый возраст
     * @param email новый email
     * @return количество обновленных записей (1 если успешно)
     */
    public int updateUser(int id, String name, int age, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_AGE, age);
        values.put(COLUMN_EMAIL, email);

        int count = db.update(TABLE_USERS, values,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return count;
    }

    // ==================== DELETE ====================

    /**
     * Удаление пользователя по ID
     * @param id ID пользователя для удаления
     * @return количество удаленных записей (1 если успешно)
     */
    public int deleteUser(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int count = db.delete(TABLE_USERS,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return count;
    }

    /**
     * Удаление всех пользователей
     * @return количество удаленных записей
     */
    public int deleteAllUsers() {
        SQLiteDatabase db = this.getWritableDatabase();
        int count = db.delete(TABLE_USERS, null, null);
        db.close();
        return count;
    }

    /**
     * Закрытие соединения с базой данных
     */
    @Override
    public synchronized void close() {
        super.close();
    }
}

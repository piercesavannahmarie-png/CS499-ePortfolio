
package com.example.myweightjourney_savannahpierce;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME =
            "MyWeightJourney.db";

    private static final int DATABASE_VERSION = 1;

    // Users table
    private static final String TABLE_USERS = "users";
    private static final String USER_ID = "id";
    private static final String USERNAME = "username";
    private static final String PASSWORD = "password";

    // Weight entries table
    private static final String TABLE_WEIGHTS = "weights";
    private static final String WEIGHT_ID = "id";
    private static final String WEIGHT_USERNAME = "username";
    private static final String WEIGHT_DATE = "date";
    private static final String WEIGHT_VALUE = "weight";

    // Password security settings
    private static final String HASH_PREFIX = "PBKDF2";
    private static final int HASH_ITERATIONS = 210000;
    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH_BITS = 256;

    private static final SecureRandom SECURE_RANDOM =
            new SecureRandom();

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createUsersTable =
                "CREATE TABLE " + TABLE_USERS + " (" +
                        USER_ID +
                        " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        USERNAME + " TEXT UNIQUE NOT NULL, " +
                        PASSWORD + " TEXT NOT NULL)";

        String createWeightsTable =
                "CREATE TABLE " + TABLE_WEIGHTS + " (" +
                        WEIGHT_ID +
                        " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        WEIGHT_USERNAME + " TEXT NOT NULL, " +
                        WEIGHT_DATE + " TEXT NOT NULL, " +
                        WEIGHT_VALUE + " REAL NOT NULL)";

        db.execSQL(createUsersTable);
        db.execSQL(createWeightsTable);
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion
    ) {
        // No schema migration is required for password hashing.
        // Existing data is preserved for the current version.
        //
        // Future schema changes should use non-destructive
        // migration statements instead of dropping tables.
    }

    /**
     * Hash a password using PBKDF2 and a random salt.
     *
     * Stored format:
     * PBKDF2:iterations:salt:hash
     */
    private String hashPassword(String password) {

        byte[] salt = new byte[SALT_LENGTH];
        SECURE_RANDOM.nextBytes(salt);

        byte[] hash = derivePasswordHash(
                password,
                salt,
                HASH_ITERATIONS
        );

        if (hash == null) {
            return null;
        }

        return HASH_PREFIX + ":" +
                HASH_ITERATIONS + ":" +
                Base64.encodeToString(
                        salt,
                        Base64.NO_WRAP
                ) + ":" +
                Base64.encodeToString(
                        hash,
                        Base64.NO_WRAP
                );
    }

    /**
     * Derive a password hash with PBKDF2-HMAC-SHA256.
     */
    private byte[] derivePasswordHash(
            String password,
            byte[] salt,
            int iterations
    ) {

        PBEKeySpec specification = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                HASH_LENGTH_BITS
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            return factory.generateSecret(
                    specification
            ).getEncoded();

        } catch (Exception exception) {
            return null;

        } finally {
            specification.clearPassword();
        }
    }

    /**
     * Verify a password against its stored hash.
     */
    private boolean verifyHashedPassword(
            String enteredPassword,
            String storedPassword
    ) {

        try {
            String[] parts = storedPassword.split(":");

            if (parts.length != 4 ||
                    !HASH_PREFIX.equals(parts[0])) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            if (iterations != HASH_ITERATIONS) {
                return false;
            }

            byte[] salt = Base64.decode(
                    parts[2],
                    Base64.NO_WRAP
            );

            byte[] storedHash = Base64.decode(
                    parts[3],
                    Base64.NO_WRAP
            );

            if (salt.length != SALT_LENGTH ||
                    storedHash.length != HASH_LENGTH_BITS / 8) {
                return false;
            }

            byte[] enteredHash = derivePasswordHash(
                    enteredPassword,
                    salt,
                    iterations
            );

            return enteredHash != null &&
                    MessageDigest.isEqual(
                            enteredHash,
                            storedHash
                    );

        } catch (Exception exception) {
            return false;
        }
    }

    /**
     * Create a new account with a hashed password.
     */
    public boolean addUser(
            String username,
            String password
    ) {

        if (username == null ||
                username.trim().isEmpty() ||
                password == null ||
                password.isEmpty()) {
            return false;
        }

        String passwordHash = hashPassword(password);

        if (passwordHash == null) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(USERNAME, username);
        values.put(PASSWORD, passwordHash);

        long result = db.insert(
                TABLE_USERS,
                null,
                values
        );

        return result != -1;
    }

    /**
     * Check whether a username exists.
     */
    public boolean userExists(String username) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{USER_ID},
                USERNAME + " = ?",
                new String[]{username},
                null,
                null,
                null
        );

        try {
            return cursor.moveToFirst();

        } finally {
            cursor.close();
        }
    }

    /**
     * Authenticate a user.
     *
     * Existing plain-text passwords are upgraded
     * to hashed passwords after successful login.
     */
    public boolean checkUser(
            String username,
            String password
    ) {

        if (username == null ||
                password == null) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{USER_ID, PASSWORD},
                USERNAME + " = ?",
                new String[]{username},
                null,
                null,
                null
        );

        String storedPassword;

        try {
            if (!cursor.moveToFirst()) {
                return false;
            }

            storedPassword = cursor.getString(
                    cursor.getColumnIndexOrThrow(PASSWORD)
            );

        } finally {
            cursor.close();
        }

        if (storedPassword == null) {
            return false;
        }

        // Verify passwords already stored as hashes.
        if (storedPassword.startsWith(
                HASH_PREFIX + ":"
        )) {

            return verifyHashedPassword(
                    password,
                    storedPassword
            );
        }

        // Compatibility with accounts created before
        // password hashing was introduced.
        boolean legacyPasswordMatches =
                MessageDigest.isEqual(
                        storedPassword.getBytes(
                                StandardCharsets.UTF_8
                        ),
                        password.getBytes(
                                StandardCharsets.UTF_8
                        )
                );

        if (!legacyPasswordMatches) {
            return false;
        }

        // Upgrade the old password after successful login.
        String upgradedHash = hashPassword(password);

        if (upgradedHash == null) {
            return false;
        }

        ContentValues updatedValues = new ContentValues();
        updatedValues.put(PASSWORD, upgradedHash);

        int updatedRows = db.update(
                TABLE_USERS,
                updatedValues,
                USERNAME + " = ? AND " + PASSWORD + " = ?",
                new String[]{username, storedPassword}
        );

        return updatedRows > 0;
    }

    /**
     * Add a weight entry for the logged-in user.
     */
    public boolean addWeight(
            String username,
            String date,
            double weight
    ) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(WEIGHT_USERNAME, username);
        values.put(WEIGHT_DATE, date);
        values.put(WEIGHT_VALUE, weight);

        long result = db.insert(
                TABLE_WEIGHTS,
                null,
                values
        );

        return result != -1;
    }

    /**
     * Retrieve weight records for one user.
     */
    public Cursor getWeights(String username) {

        SQLiteDatabase db = getReadableDatabase();

        return db.query(
                TABLE_WEIGHTS,
                null,
                WEIGHT_USERNAME + " = ?",
                new String[]{username},
                null,
                null,
                WEIGHT_ID + " DESC"
        );
    }

    /**
     * Update a record only when its ID and
     * username both match.
     */
    public boolean updateWeight(
            int id,
            String username,
            String date,
            double weight
    ) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(WEIGHT_DATE, date);
        values.put(WEIGHT_VALUE, weight);

        int rowsUpdated = db.update(
                TABLE_WEIGHTS,
                values,
                WEIGHT_ID + " = ? AND " +
                        WEIGHT_USERNAME + " = ?",
                new String[]{
                        String.valueOf(id),
                        username
                }
        );

        return rowsUpdated > 0;
    }

    /**
     * Delete a record only when its ID and
     * username both match.
     */
    public boolean deleteWeight(
            int id,
            String username
    ) {

        SQLiteDatabase db = getWritableDatabase();

        int rowsDeleted = db.delete(
                TABLE_WEIGHTS,
                WEIGHT_ID + " = ? AND " +
                        WEIGHT_USERNAME + " = ?",
                new String[]{
                        String.valueOf(id),
                        username
                }
        );

        return rowsDeleted > 0;
    }
}

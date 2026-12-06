
package com.example.myweightjourney_savannahpierce;

import android.content.ContentValues;
import android.content.Context;
import android.content.ContextWrapper;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Base64;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.UUID;

import static org.junit.Assert.*;

/**
 * Automated database security and data isolation tests.
 *
 * Developer: Savannah Pierce
 * Course: CS 499 - Computer Science Capstone
 * Category: Software Design and Engineering
 *
 * Tests password storage, authentication, legacy password
 * migration, SQL injection resistance, and record ownership.
 *
 * Each test uses a separate temporary SQLite database.
 */
@RunWith(AndroidJUnit4.class)
public class DatabaseSecurityTest {

    private Context context;
    private DatabaseHelper databaseHelper;
    private String testDatabaseName;

    private static final String USER_ONE = "test_user_one";
    private static final String USER_TWO = "test_user_two";
    private static final String PASSWORD = "TestPassword123!";

    /**
     * Creates an isolated database before each test.
     */
    @Before
    public void setUp() {

        context = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        testDatabaseName =
                "security_test_" + UUID.randomUUID() + ".db";

        // Redirect database creation to a temporary test database.
        Context isolatedContext = new ContextWrapper(context) {

            @Override
            public SQLiteDatabase openOrCreateDatabase(
                    String name,
                    int mode,
                    SQLiteDatabase.CursorFactory factory) {

                return super.openOrCreateDatabase(
                        testDatabaseName,
                        mode,
                        factory
                );
            }

            @Override
            public SQLiteDatabase openOrCreateDatabase(
                    String name,
                    int mode,
                    SQLiteDatabase.CursorFactory factory,
                    android.database.DatabaseErrorHandler errorHandler) {

                return super.openOrCreateDatabase(
                        testDatabaseName,
                        mode,
                        factory,
                        errorHandler
                );
            }

            @Override
            public java.io.File getDatabasePath(String name) {
                return super.getDatabasePath(testDatabaseName);
            }
        };

        databaseHelper = new DatabaseHelper(isolatedContext);

        databaseHelper.getWritableDatabase();
    }

    /**
     * Removes only the temporary test database.
     */
    @After
    public void tearDown() {

        if (databaseHelper != null) {
            databaseHelper.close();
        }

        if (context != null && testDatabaseName != null) {
            context.deleteDatabase(testDatabaseName);
        }
    }

    /**
     * Retrieves a stored password for verification.
     */
    private String getStoredPassword(String username) {

        SQLiteDatabase db =
                databaseHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                "users",
                new String[]{"password"},
                "username = ?",
                new String[]{username},
                null,
                null,
                null
        )) {

            assertTrue(cursor.moveToFirst());

            return cursor.getString(
                    cursor.getColumnIndexOrThrow("password")
            );
        }
    }

    /**
     * Returns the number of weight records for a user.
     */
    private int getWeightCount(String username) {

        try (Cursor cursor =
                     databaseHelper.getWeights(username)) {

            return cursor.getCount();
        }
    }

    /**
     * Retrieves the most recently inserted weight record ID.
     */
    private int getWeightId(String username) {

        try (Cursor cursor =
                     databaseHelper.getWeights(username)) {

            assertTrue(cursor.moveToFirst());

            return cursor.getInt(
                    cursor.getColumnIndexOrThrow("id")
            );
        }
    }

    /**
     * Retrieves the most recently inserted weight value.
     */
    private double getStoredWeight(String username) {

        try (Cursor cursor =
                     databaseHelper.getWeights(username)) {

            assertTrue(cursor.moveToFirst());

            return cursor.getDouble(
                    cursor.getColumnIndexOrThrow("weight")
            );
        }
    }

    /**
     * Creates two independent test accounts.
     */
    private void createTestUsers() {

        assertTrue(
                databaseHelper.addUser(USER_ONE, PASSWORD)
        );

        assertTrue(
                databaseHelper.addUser(USER_TWO, PASSWORD)
        );
    }

    // -------------------------------------------------
    // Password security tests
    // -------------------------------------------------

    @Test
    public void password_isNotStoredAsPlaintext() {

        assertTrue(
                databaseHelper.addUser(USER_ONE, PASSWORD)
        );

        String storedPassword = getStoredPassword(USER_ONE);

        assertNotEquals(PASSWORD, storedPassword);

        assertTrue(storedPassword.startsWith("PBKDF2:"));

        assertFalse(storedPassword.contains(PASSWORD));
    }

    @Test
    public void passwordHash_hasExpectedFormat() {

        assertTrue(
                databaseHelper.addUser(USER_ONE, PASSWORD)
        );

        String storedPassword = getStoredPassword(USER_ONE);

        String[] parts = storedPassword.split(":");

        assertEquals(4, parts.length);
        assertEquals("PBKDF2", parts[0]);
        assertEquals("210000", parts[1]);

        byte[] salt = Base64.decode(
                parts[2], Base64.NO_WRAP
        );

        byte[] hash = Base64.decode(
                parts[3], Base64.NO_WRAP
        );

        assertEquals(16, salt.length);
        assertEquals(32, hash.length);
    }

    @Test
    public void identicalPasswords_useDifferentSalts() {

        createTestUsers();

        String[] firstPassword =
                getStoredPassword(USER_ONE).split(":");

        String[] secondPassword =
                getStoredPassword(USER_TWO).split(":");

        assertNotEquals(
                firstPassword[2],
                secondPassword[2]
        );

        assertNotEquals(
                firstPassword[3],
                secondPassword[3]
        );

        assertTrue(
                databaseHelper.checkUser(USER_ONE, PASSWORD)
        );

        assertTrue(
                databaseHelper.checkUser(USER_TWO, PASSWORD)
        );
    }

    // -------------------------------------------------
    // Authentication tests
    // -------------------------------------------------

    @Test
    public void correctPassword_allowsLogin() {

        assertTrue(
                databaseHelper.addUser(USER_ONE, PASSWORD)
        );

        assertTrue(
                databaseHelper.checkUser(USER_ONE, PASSWORD)
        );
    }

    @Test
    public void incorrectPassword_rejectsLogin() {

        assertTrue(
                databaseHelper.addUser(USER_ONE, PASSWORD)
        );

        assertFalse(
                databaseHelper.checkUser(
                        USER_ONE,
                        "IncorrectPassword!"
                )
        );
    }

    @Test
    public void unknownUsername_rejectsLogin() {

        assertFalse(
                databaseHelper.checkUser(
                        "unknown_user",
                        PASSWORD
                )
        );
    }

    @Test
    public void nullCredentials_rejectLogin() {

        assertFalse(
                databaseHelper.checkUser(null, PASSWORD)
        );

        assertFalse(
                databaseHelper.checkUser(USER_ONE, null)
        );
    }

    @Test
    public void duplicateUsername_isRejected() {

        assertTrue(
                databaseHelper.addUser(USER_ONE, PASSWORD)
        );

        assertFalse(
                databaseHelper.addUser(
                        USER_ONE,
                        "DifferentPassword123!"
                )
        );

        // Confirm that the original password still works.
        assertTrue(
                databaseHelper.checkUser(USER_ONE, PASSWORD)
        );
    }

    @Test
    public void invalidRegistration_isRejected() {

        assertFalse(
                databaseHelper.addUser("", PASSWORD)
        );

        assertFalse(
                databaseHelper.addUser("   ", PASSWORD)
        );

        assertFalse(
                databaseHelper.addUser(null, PASSWORD)
        );

        assertFalse(
                databaseHelper.addUser(USER_ONE, "")
        );

        assertFalse(
                databaseHelper.addUser(USER_ONE, null)
        );
    }

    // -------------------------------------------------
    // Legacy password migration tests
    // -------------------------------------------------

    @Test
    public void legacyPassword_isUpgradedAfterLogin() {

        SQLiteDatabase db =
                databaseHelper.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("username", USER_ONE);
        values.put("password", PASSWORD);

        assertTrue(
                db.insert("users", null, values) != -1
        );

        // Simulate an account from the original application.
        assertEquals(
                PASSWORD,
                getStoredPassword(USER_ONE)
        );

        // Successful login should upgrade the stored password.
        assertTrue(
                databaseHelper.checkUser(USER_ONE, PASSWORD)
        );

        String upgradedPassword =
                getStoredPassword(USER_ONE);

        assertNotEquals(PASSWORD, upgradedPassword);

        assertTrue(
                upgradedPassword.startsWith("PBKDF2:")
        );

        // Confirm that the upgraded password still works.
        assertTrue(
                databaseHelper.checkUser(USER_ONE, PASSWORD)
        );
    }

    @Test
    public void incorrectLegacyPassword_doesNotUpgradeAccount() {

        SQLiteDatabase db =
                databaseHelper.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("username", USER_ONE);
        values.put("password", PASSWORD);

        assertTrue(
                db.insert("users", null, values) != -1
        );

        assertFalse(
                databaseHelper.checkUser(
                        USER_ONE,
                        "WrongPassword!"
                )
        );

        assertEquals(
                PASSWORD,
                getStoredPassword(USER_ONE)
        );
    }

    // -------------------------------------------------
    // SQL injection resistance tests
    // -------------------------------------------------

    @Test
    public void sqlInjectionUsername_doesNotBypassLogin() {

        assertTrue(
                databaseHelper.addUser(USER_ONE, PASSWORD)
        );

        assertFalse(
                databaseHelper.checkUser(
                        "' OR '1'='1' --",
                        PASSWORD
                )
        );

        // Confirm that the legitimate account remains intact.
        assertTrue(
                databaseHelper.checkUser(USER_ONE, PASSWORD)
        );
    }

    @Test
    public void sqlInjectionPassword_doesNotBypassLogin() {

        assertTrue(
                databaseHelper.addUser(USER_ONE, PASSWORD)
        );

        assertFalse(
                databaseHelper.checkUser(
                        USER_ONE,
                        "' OR '1'='1' --"
                )
        );
    }

    // -------------------------------------------------
    // User data isolation tests
    // -------------------------------------------------

    @Test
    public void weightRecords_areSeparatedByUsername() {

        createTestUsers();

        assertTrue(
                databaseHelper.addWeight(
                        USER_ONE, "11/01/2026", 180
                )
        );

        assertTrue(
                databaseHelper.addWeight(
                        USER_ONE, "11/15/2026", 175
                )
        );

        assertTrue(
                databaseHelper.addWeight(
                        USER_TWO, "11/01/2026", 220
                )
        );

        assertEquals(2, getWeightCount(USER_ONE));
        assertEquals(1, getWeightCount(USER_TWO));

        assertEquals(
                175, getStoredWeight(USER_ONE), 0.0001
        );

        assertEquals(
                220, getStoredWeight(USER_TWO), 0.0001
        );

        try (Cursor cursor =
                     databaseHelper.getWeights(USER_ONE)) {

            while (cursor.moveToNext()) {

                assertEquals(
                        USER_ONE,
                        cursor.getString(
                                cursor.getColumnIndexOrThrow(
                                        "username"
                                )
                        )
                );
            }
        }
    }

    @Test
    public void unknownUser_cannotRetrieveExistingRecords() {

        createTestUsers();

        assertTrue(
                databaseHelper.addWeight(
                        USER_ONE, "11/01/2026", 180
                )
        );

        assertEquals(
                0, getWeightCount("unknown_user")
        );
    }

    @Test
    public void crossAccountUpdate_isRejected() {

        createTestUsers();

        assertTrue(
                databaseHelper.addWeight(
                        USER_ONE, "11/01/2026", 180
                )
        );

        int recordId = getWeightId(USER_ONE);

        assertFalse(
                databaseHelper.updateWeight(
                        recordId,
                        USER_TWO,
                        "11/15/2026",
                        999
                )
        );

        // Verify that the original record was not modified.
        assertEquals(
                180, getStoredWeight(USER_ONE), 0.0001
        );
    }

    @Test
    public void crossAccountDeletion_isRejected() {

        createTestUsers();

        assertTrue(
                databaseHelper.addWeight(
                        USER_ONE, "11/01/2026", 180
                )
        );

        int recordId = getWeightId(USER_ONE);

        assertFalse(
                databaseHelper.deleteWeight(
                        recordId,
                        USER_TWO
                )
        );

        // Verify that the original record still exists.
        assertEquals(1, getWeightCount(USER_ONE));
    }

    @Test
    public void recordOwner_canUpdateOwnRecord() {

        createTestUsers();

        assertTrue(
                databaseHelper.addWeight(
                        USER_ONE, "11/01/2026", 180
                )
        );

        int recordId = getWeightId(USER_ONE);

        assertTrue(
                databaseHelper.updateWeight(
                        recordId,
                        USER_ONE,
                        "11/15/2026",
                        175
                )
        );

        assertEquals(
                175, getStoredWeight(USER_ONE), 0.0001
        );
    }

    @Test
    public void recordOwner_canDeleteOwnRecord() {

        createTestUsers();

        assertTrue(
                databaseHelper.addWeight(
                        USER_ONE, "11/01/2026", 180
                )
        );

        int recordId = getWeightId(USER_ONE);

        assertTrue(
                databaseHelper.deleteWeight(
                        recordId,
                        USER_ONE
                )
        );

        assertEquals(0, getWeightCount(USER_ONE));
    }

    @Test
    public void sameDayRecords_areReturnedNewestFirst() {

        createTestUsers();

        assertTrue(
                databaseHelper.addWeight(
                        USER_ONE, "11/15/2026", 180
                )
        );

        assertTrue(
                databaseHelper.addWeight(
                        USER_ONE, "11/15/2026", 175
                )
        );

        try (Cursor cursor =
                     databaseHelper.getWeights(USER_ONE)) {

            assertTrue(cursor.moveToFirst());

            int weightIndex =
                    cursor.getColumnIndexOrThrow("weight");

            int idIndex =
                    cursor.getColumnIndexOrThrow("id");

            int newestId = cursor.getInt(idIndex);

            assertEquals(
                    175, cursor.getDouble(weightIndex), 0.0001
            );

            assertTrue(cursor.moveToNext());

            assertEquals(
                    180, cursor.getDouble(weightIndex), 0.0001
            );

            assertTrue(
                    newestId > cursor.getInt(idIndex)
            );
        }
    }
}

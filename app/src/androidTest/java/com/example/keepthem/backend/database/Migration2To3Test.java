package com.example.keepthem.backend.database;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.database.Cursor;

import androidx.room.testing.MigrationTestHelper;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;

/** Upgrades a v2 database built from {@code schemas/.../2.json} with real-looking JSON history. */
@RunWith(AndroidJUnit4.class)
public class Migration2To3Test {

    private static final String DB = "migration-test";
    private static final String ANNA = "11111111-1111-1111-1111-111111111111";
    private static final String BORIS = "22222222-2222-2222-2222-222222222222";
    private static final String VERA = "33333333-3333-3333-3333-333333333333";

    @Rule
    public final MigrationTestHelper helper =
            new MigrationTestHelper(
                    InstrumentationRegistry.getInstrumentation(), KEEP_THEM_DATABASE.class);

    @Test
    public void migrate2To3_keepsContactsAndMovesHistory() throws IOException {
        try (SupportSQLiteDatabase v2 = helper.createDatabase(DB, 2)) {
            insertV2(v2, ANNA, "Anna", 5_000L, 7, "[\"1000\",\"2000\"]");
            insertV2(v2, BORIS, "Boris", 9_000L, 30, "[]");
            insertV2(v2, VERA, "Vera", 4_000L, 14, "{broken");
        }

        SupportSQLiteDatabase v3 =
                helper.runMigrationsAndValidate(DB, 3, true, new Migration2To3());

        assertEquals(3, count(v3, "SELECT COUNT(*) FROM contacts"));
        assertEquals(
                5_000L,
                count(v3, "SELECT last_interaction FROM contacts WHERE id = '" + ANNA + "'"));
        assertEquals(2, count(v3, interactionsOf(ANNA)));
        assertEquals(1, count(v3, interactionsOf(BORIS)));
        assertEquals(1, count(v3, interactionsOf(VERA)));
        assertEquals(
                9_000L,
                count(v3, "SELECT timestamp FROM interactions WHERE contact_id = '" + BORIS + "'"));
        assertFalse(hasColumn(v3, "contacts", "interaction_checker"));
        assertTrue(hasColumn(v3, "notes", "contact_id"));
        assertEquals(0, count(v3, "SELECT COUNT(*) FROM contact_channels"));
        v3.close();
    }

    @Test
    public void migrate2To3_cascadeDeleteRemovesMigratedHistory() throws IOException {
        try (SupportSQLiteDatabase v2 = helper.createDatabase(DB, 2)) {
            insertV2(v2, ANNA, "Anna", 5_000L, 7, "[\"1000\"]");
        }

        SupportSQLiteDatabase v3 =
                helper.runMigrationsAndValidate(DB, 3, true, new Migration2To3());
        v3.execSQL("PRAGMA foreign_keys = ON");
        v3.execSQL("DELETE FROM contacts WHERE id = '" + ANNA + "'");

        assertEquals(0, count(v3, "SELECT COUNT(*) FROM interactions"));
        v3.close();
    }

    private static void insertV2(
            SupportSQLiteDatabase db,
            String id,
            String name,
            long lastInteraction,
            int thresholdDays,
            String history) {
        db.execSQL(
                "INSERT INTO contacts (id, name, last_interaction, threshold_days,"
                        + " interaction_checker) VALUES (?, ?, ?, ?, ?)",
                new Object[] {id, name, lastInteraction, thresholdDays, history});
    }

    private static String interactionsOf(String contactId) {
        return "SELECT COUNT(*) FROM interactions WHERE contact_id = '" + contactId + "'";
    }

    private static long count(SupportSQLiteDatabase db, String sql) {
        try (Cursor cursor = db.query(sql)) {
            assertTrue(cursor.moveToFirst());
            return cursor.getLong(0);
        }
    }

    private static boolean hasColumn(SupportSQLiteDatabase db, String table, String column) {
        try (Cursor cursor = db.query("PRAGMA table_info(`" + table + "`)")) {
            int nameIndex = cursor.getColumnIndexOrThrow("name");
            while (cursor.moveToNext()) {
                if (column.equals(cursor.getString(nameIndex))) return true;
            }
            return false;
        }
    }
}

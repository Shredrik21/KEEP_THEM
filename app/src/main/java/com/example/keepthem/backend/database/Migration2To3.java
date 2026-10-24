package com.example.keepthem.backend.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.NonNull;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.UUID;

/**
 * v2 → v3: moves the JSON history from {@code contacts.interaction_checker} into the new table
 * {@code interactions}, drops that column, adds {@code notes} (with {@code contact_id}) and {@code
 * contact_channels}. Bad history JSON is skipped, see {@link InteractionHistoryParser}.
 *
 * <p>The CREATE statements are copied from {@code schemas/.../3.json}; keep them in sync.
 */
public final class Migration2To3 extends Migration {

    private static final String CREATE_CONTACTS =
            "CREATE TABLE IF NOT EXISTS `contacts` (`id` TEXT NOT NULL, `name` TEXT,"
                    + " `last_interaction` INTEGER NOT NULL, `threshold_days` INTEGER NOT NULL,"
                    + " PRIMARY KEY(`id`))";

    private static final String CREATE_INTERACTIONS =
            "CREATE TABLE IF NOT EXISTS `interactions` (`id` TEXT NOT NULL, `contact_id` TEXT NOT"
                    + " NULL, `timestamp` INTEGER NOT NULL, `channel` TEXT, `comment` TEXT,"
                    + " PRIMARY KEY(`id`), FOREIGN KEY(`contact_id`) REFERENCES `contacts`(`id`)"
                    + " ON UPDATE NO ACTION ON DELETE CASCADE )";

    private static final String CREATE_INTERACTIONS_INDEX =
            "CREATE INDEX IF NOT EXISTS `index_interactions_contact_id_timestamp` ON"
                    + " `interactions` (`contact_id`, `timestamp`)";

    private static final String CREATE_NOTES =
            "CREATE TABLE IF NOT EXISTS `notes` (`id` TEXT NOT NULL, `contact_id` TEXT NOT NULL,"
                    + " `title` TEXT, `description` TEXT, `notification_date` INTEGER NOT NULL,"
                    + " PRIMARY KEY(`id`), FOREIGN KEY(`contact_id`) REFERENCES `contacts`(`id`)"
                    + " ON UPDATE NO ACTION ON DELETE CASCADE )";

    private static final String CREATE_NOTES_INDEX =
            "CREATE INDEX IF NOT EXISTS `index_notes_contact_id` ON `notes` (`contact_id`)";

    private static final String CREATE_CHANNELS =
            "CREATE TABLE IF NOT EXISTS `contact_channels` (`id` TEXT NOT NULL, `contact_id` TEXT"
                    + " NOT NULL, `type` TEXT NOT NULL, `handle` TEXT NOT NULL, PRIMARY KEY(`id`),"
                    + " FOREIGN KEY(`contact_id`) REFERENCES `contacts`(`id`) ON UPDATE NO ACTION"
                    + " ON DELETE CASCADE )";

    private static final String CREATE_CHANNELS_INDEX =
            "CREATE INDEX IF NOT EXISTS `index_contact_channels_contact_id` ON `contact_channels`"
                    + " (`contact_id`)";

    public Migration2To3() {
        super(2, 3);
    }

    @Override
    public void migrate(@NonNull SupportSQLiteDatabase db) {
        // Rebuild contacts without interaction_checker; the old table stays until history is moved.
        db.execSQL("ALTER TABLE `contacts` RENAME TO `contacts_v2`");
        db.execSQL(CREATE_CONTACTS);
        db.execSQL(
                "INSERT INTO `contacts` (`id`, `name`, `last_interaction`, `threshold_days`)"
                        + " SELECT `id`, `name`, `last_interaction`, `threshold_days`"
                        + " FROM `contacts_v2`");

        db.execSQL(CREATE_INTERACTIONS);
        db.execSQL(CREATE_INTERACTIONS_INDEX);
        // v2 never registered notes; drop a leftover table from older builds, if any.
        db.execSQL("DROP TABLE IF EXISTS `notes`");
        db.execSQL(CREATE_NOTES);
        db.execSQL(CREATE_NOTES_INDEX);
        db.execSQL(CREATE_CHANNELS);
        db.execSQL(CREATE_CHANNELS_INDEX);

        moveHistory(db);
        db.execSQL("DROP TABLE `contacts_v2`");
    }

    private static void moveHistory(SupportSQLiteDatabase db) {
        try (Cursor cursor =
                db.query(
                        "SELECT `id`, `last_interaction`, `interaction_checker` FROM"
                            + " `contacts_v2`")) {
            while (cursor.moveToNext()) {
                String contactId = cursor.getString(0);
                long lastInteraction = cursor.getLong(1);
                String json = cursor.isNull(2) ? null : cursor.getString(2);
                for (InteractionHistoryParser.Entry entry :
                        InteractionHistoryParser.parse(json, lastInteraction)) {
                    db.insert(
                            "interactions",
                            SQLiteDatabase.CONFLICT_ABORT,
                            interactionRow(contactId, entry));
                }
            }
        }
    }

    private static ContentValues interactionRow(
            String contactId, InteractionHistoryParser.Entry entry) {
        ContentValues row = new ContentValues();
        row.put("id", UUID.randomUUID().toString());
        row.put("contact_id", contactId);
        row.put("timestamp", entry.timestamp());
        row.putNull("channel");
        row.put("comment", entry.comment());
        return row;
    }
}

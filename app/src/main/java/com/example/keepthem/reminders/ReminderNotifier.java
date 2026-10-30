package com.example.keepthem.reminders;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavDeepLinkBuilder;

import com.example.keepthem.R;
import com.example.keepthem.backend.contact.domain.Contact;
import com.example.keepthem.frontend.activity_main.MainActivity;
import com.example.keepthem.frontend.contact_detail.ContactDetailFragment;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Builds and posts reminder notifications; a tap opens the contact screen (deep link). */
public final class ReminderNotifier {

    public static final String CHANNEL_ID = "reminders";
    private static final int DIGEST_ID = 1;

    private ReminderNotifier() {}

    public static void createChannel(Context context) {
        NotificationChannel channel =
                new NotificationChannel(
                        CHANNEL_ID,
                        context.getString(R.string.reminder_channel_name),
                        NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription(context.getString(R.string.reminder_channel_description));
        context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }

    /** One grouped notification; with a single contact the tap opens that contact. */
    public static void notifyCooled(Context context, List<Contact> cooled) {
        if (cooled.isEmpty() || !canPost(context)) return;
        List<String> names = new ArrayList<>();
        for (Contact contact : cooled) names.add(contact.getName());
        String text = String.join(", ", names);
        PendingIntent tap =
                cooled.size() == 1
                        ? contactScreen(context, cooled.get(0).getId())
                        : homeScreen(context);
        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_heart)
                        .setContentTitle(openTitle(context, cooled.size()))
                        .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                        .setPublicVersion(publicVersion(context))
                        .setContentText(text)
                        .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                        .setContentIntent(tap)
                        .setAutoCancel(true);
        post(context, DIGEST_ID, builder);
    }

    /** "Сегодня стоит написать" for one name, "Сегодня стоит написать · 3" for several. */
    static String openTitle(Context context, int count) {
        return count == 1
                ? context.getString(R.string.reminder_open_title)
                : context.getString(R.string.reminder_open_title_many, count);
    }

    public static void notifyNote(Context context, UUID contactId, String noteId, String title) {
        if (!canPost(context)) return;
        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_heart)
                        .setContentTitle(context.getString(R.string.reminder_note_title))
                        .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                        .setPublicVersion(publicVersion(context))
                        .setContentText(title)
                        .setContentIntent(contactScreen(context, contactId))
                        .setAutoCancel(true);
        post(context, noteId.hashCode(), builder);
    }

    /** Reminders are on and Android lets the app post notifications. */
    /** What the lock screen shows: no names and no note text. */
    private static android.app.Notification publicVersion(Context context) {
        return new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_heart)
                .setContentTitle(context.getString(R.string.app_name))
                .setContentText(context.getString(R.string.reminder_public_text))
                .build();
    }

    public static boolean canPost(Context context) {
        if (!ReminderSettings.of(context).isEnabled()) return false;
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false;
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || ContextCompat.checkSelfPermission(
                                context, Manifest.permission.POST_NOTIFICATIONS)
                        == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressWarnings("MissingPermission") // checked in canPost
    private static void post(Context context, int id, NotificationCompat.Builder builder) {
        NotificationManagerCompat.from(context).notify(id, builder.build());
    }

    private static PendingIntent contactScreen(Context context, UUID contactId) {
        return new NavDeepLinkBuilder(context)
                .setComponentName(MainActivity.class)
                .setGraph(R.navigation.nav_graph)
                .setDestination(R.id.contactDetail)
                .setArguments(ContactDetailFragment.args(contactId))
                .createPendingIntent();
    }

    private static PendingIntent homeScreen(Context context) {
        return new NavDeepLinkBuilder(context)
                .setComponentName(MainActivity.class)
                .setGraph(R.navigation.nav_graph)
                .setDestination(R.id.pager)
                .createPendingIntent();
    }
}

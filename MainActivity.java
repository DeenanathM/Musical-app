package com.example.musiclibrary;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // ─── Database Constants ──────────────────────────────────────
    static final String DB_NAME    = "MusicLibraryDB";
    static final int    DB_VERSION = 1;
    static final String TABLE      = "songs";

    static final String COL_ID       = "id";
    static final String COL_TITLE    = "title";
    static final String COL_ARTIST   = "artist";
    static final String COL_ALBUM    = "album";
    static final String COL_YEAR     = "year";
    static final String COL_GENRE    = "genre";
    static final String COL_DURATION = "duration";

    // ─── UI Fields ───────────────────────────────────────────────
    EditText etId, etTitle, etArtist, etAlbum, etYear, etGenre, etDuration;
    Button   btnAdd, btnViewAll, btnUpdate, btnDelete, btnSearch, btnClear;
    TextView tvOutput;

    MusicDBHelper dbHelper;

    // ════════════════════════════════════════════════════════════
    //  Inner DB Helper Class
    // ════════════════════════════════════════════════════════════
    static class MusicDBHelper extends SQLiteOpenHelper {

        public MusicDBHelper(Context context) {
            super(context, DB_NAME, null, DB_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            String create =
                "CREATE TABLE " + TABLE + " (" +
                COL_ID       + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE    + " TEXT NOT NULL, " +
                COL_ARTIST   + " TEXT NOT NULL, " +
                COL_ALBUM    + " TEXT, " +
                COL_YEAR     + " INTEGER, " +
                COL_GENRE    + " TEXT, " +
                COL_DURATION + " TEXT)";
            db.execSQL(create);
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE);
            onCreate(db);
        }

        // ── CREATE ───────────────────────────────────────────────
        public long addSong(String title, String artist, String album,
                            String year, String genre, String duration) {
            SQLiteDatabase db = getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(COL_TITLE,    title);
            cv.put(COL_ARTIST,   artist);
            cv.put(COL_ALBUM,    album);
            cv.put(COL_YEAR,     year.isEmpty() ? 0 : Integer.parseInt(year));
            cv.put(COL_GENRE,    genre);
            cv.put(COL_DURATION, duration);
            long id = db.insert(TABLE, null, cv);
            db.close();
            return id;
        }

        // ── READ ALL ─────────────────────────────────────────────
        public String getAllSongs() {
            SQLiteDatabase db = getReadableDatabase();
            Cursor c = db.rawQuery("SELECT * FROM " + TABLE + " ORDER BY " + COL_TITLE, null);
            StringBuilder sb = new StringBuilder();

            if (c.getCount() == 0) {
                sb.append("No songs in library yet.\nAdd your first song above!");
            } else {
                sb.append("Total Songs: ").append(c.getCount()).append("\n");
                sb.append("══════════════════════════════════\n");
                while (c.moveToNext()) {
                    sb.append(formatSong(c));
                    sb.append("──────────────────────────────────\n");
                }
            }
            c.close();
            db.close();
            return sb.toString();
        }

        // ── READ ONE ─────────────────────────────────────────────
        public String getSongById(int id) {
            SQLiteDatabase db = getReadableDatabase();
            Cursor c = db.rawQuery(
                "SELECT * FROM " + TABLE + " WHERE " + COL_ID + "=?",
                new String[]{String.valueOf(id)}
            );
            String result;
            if (c.moveToFirst()) {
                result = "Song Found:\n══════════════════════════════════\n"
                       + formatSong(c);
            } else {
                result = "No song found with ID: " + id;
            }
            c.close();
            db.close();
            return result;
        }

        // ── UPDATE ───────────────────────────────────────────────
        public int updateSong(int id, String title, String artist, String album,
                              String year, String genre, String duration) {
            SQLiteDatabase db = getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(COL_TITLE,    title);
            cv.put(COL_ARTIST,   artist);
            cv.put(COL_ALBUM,    album);
            cv.put(COL_YEAR,     year.isEmpty() ? 0 : Integer.parseInt(year));
            cv.put(COL_GENRE,    genre);
            cv.put(COL_DURATION, duration);
            int rows = db.update(TABLE, cv, COL_ID + "=?",
                                 new String[]{String.valueOf(id)});
            db.close();
            return rows;
        }

        // ── DELETE ───────────────────────────────────────────────
        public int deleteSong(int id) {
            SQLiteDatabase db = getWritableDatabase();
            int rows = db.delete(TABLE, COL_ID + "=?",
                                 new String[]{String.valueOf(id)});
            db.close();
            return rows;
        }

        // ── HELPER: Format one row ───────────────────────────────
        private String formatSong(Cursor c) {
            int    id       = c.getInt(c.getColumnIndexOrThrow(COL_ID));
            String title    = c.getString(c.getColumnIndexOrThrow(COL_TITLE));
            String artist   = c.getString(c.getColumnIndexOrThrow(COL_ARTIST));
            String album    = c.getString(c.getColumnIndexOrThrow(COL_ALBUM));
            int    year     = c.getInt(c.getColumnIndexOrThrow(COL_YEAR));
            String genre    = c.getString(c.getColumnIndexOrThrow(COL_GENRE));
            String duration = c.getString(c.getColumnIndexOrThrow(COL_DURATION));

            return "ID       : " + id       + "\n" +
                   "Title    : " + title    + "\n" +
                   "Artist   : " + artist   + "\n" +
                   "Album    : " + (album.isEmpty()    ? "—" : album)    + "\n" +
                   "Year     : " + (year == 0          ? "—" : year)     + "\n" +
                   "Genre    : " + (genre.isEmpty()    ? "—" : genre)    + "\n" +
                   "Duration : " + (duration.isEmpty() ? "—" : duration) + "\n";
        }
    }

    // ════════════════════════════════════════════════════════════
    //  Activity Lifecycle
    // ════════════════════════════════════════════════════════════
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new MusicDBHelper(this);

        // Bind views
        etId       = findViewById(R.id.etId);
        etTitle    = findViewById(R.id.etTitle);
        etArtist   = findViewById(R.id.etArtist);
        etAlbum    = findViewById(R.id.etAlbum);
        etYear     = findViewById(R.id.etYear);
        etGenre    = findViewById(R.id.etGenre);
        etDuration = findViewById(R.id.etDuration);
        btnAdd     = findViewById(R.id.btnAdd);
        btnViewAll = findViewById(R.id.btnViewAll);
        btnUpdate  = findViewById(R.id.btnUpdate);
        btnDelete  = findViewById(R.id.btnDelete);
        btnSearch  = findViewById(R.id.btnSearch);
        btnClear   = findViewById(R.id.btnClear);
        tvOutput   = findViewById(R.id.tvOutput);

        // ── ADD SONG ─────────────────────────────────────────────
        btnAdd.setOnClickListener(v -> {
            String title  = etTitle.getText().toString().trim();
            String artist = etArtist.getText().toString().trim();
            if (title.isEmpty() || artist.isEmpty()) {
                toast("Title and Artist are required.");
                return;
            }
            long id = dbHelper.addSong(
                title, artist,
                etAlbum.getText().toString().trim(),
                etYear.getText().toString().trim(),
                etGenre.getText().toString().trim(),
                etDuration.getText().toString().trim()
            );
            if (id != -1)
                show("Song added!\nAssigned ID: " + id +
                     "\n\nTitle  : " + title +
                     "\nArtist : " + artist);
            else
                show("Failed to add song.");
        });

        // ── VIEW ALL ─────────────────────────────────────────────
        btnViewAll.setOnClickListener(v ->
            show(dbHelper.getAllSongs())
        );

        // ── UPDATE ───────────────────────────────────────────────
        btnUpdate.setOnClickListener(v -> {
            String idStr  = etId.getText().toString().trim();
            String title  = etTitle.getText().toString().trim();
            String artist = etArtist.getText().toString().trim();
            if (idStr.isEmpty() || title.isEmpty() || artist.isEmpty()) {
                toast("ID, Title and Artist are required for update.");
                return;
            }
            int rows = dbHelper.updateSong(
                Integer.parseInt(idStr), title, artist,
                etAlbum.getText().toString().trim(),
                etYear.getText().toString().trim(),
                etGenre.getText().toString().trim(),
                etDuration.getText().toString().trim()
            );
            show(rows > 0
                ? "Song ID " + idStr + " updated successfully."
                : "No song found with ID: " + idStr);
        });

        // ── DELETE ───────────────────────────────────────────────
        btnDelete.setOnClickListener(v -> {
            String idStr = etId.getText().toString().trim();
            if (idStr.isEmpty()) { toast("Enter a Song ID to delete."); return; }
            int rows = dbHelper.deleteSong(Integer.parseInt(idStr));
            show(rows > 0
                ? "Song ID " + idStr + " deleted from library."
                : "No song found with ID: " + idStr);
        });

        // ── SEARCH ───────────────────────────────────────────────
        btnSearch.setOnClickListener(v -> {
            String idStr = etId.getText().toString().trim();
            if (idStr.isEmpty()) { toast("Enter a Song ID to search."); return; }
            show(dbHelper.getSongById(Integer.parseInt(idStr)));
        });

        // ── CLEAR ────────────────────────────────────────────────
        btnClear.setOnClickListener(v -> {
            etId.setText("");
            etTitle.setText("");
            etArtist.setText("");
            etAlbum.setText("");
            etYear.setText("");
            etGenre.setText("");
            etDuration.setText("");
            tvOutput.setText("Songs will appear here...");
        });
    }

    // ─── Helpers ─────────────────────────────────────────────────
    void show(String msg)  { tvOutput.setText(msg); }
    void toast(String msg) { Toast.makeText(this, msg, Toast.LENGTH_SHORT).show(); }
}

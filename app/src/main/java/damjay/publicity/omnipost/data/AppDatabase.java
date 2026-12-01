package damjay.publicity.omnipost.data;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;
import damjay.publicity.omnipost.data.dao.AlumniSendDao;
import damjay.publicity.omnipost.data.dao.CaptionVarDao;
import damjay.publicity.omnipost.data.dao.DraftDao;
import damjay.publicity.omnipost.data.dao.MemberDao;
import damjay.publicity.omnipost.data.dao.SeriesDao;
import damjay.publicity.omnipost.data.dao.TaskDao;
import damjay.publicity.omnipost.data.entity.AlumniSend;
import damjay.publicity.omnipost.data.entity.CaptionVar;
import damjay.publicity.omnipost.data.entity.Draft;
import damjay.publicity.omnipost.data.entity.Member;
import damjay.publicity.omnipost.data.entity.Series;
import damjay.publicity.omnipost.data.entity.Task;

@Database(
  entities = {
    Task.class, Draft.class, Member.class, Series.class, CaptionVar.class, AlumniSend.class
  },
  version = 18,
  exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {
  public abstract TaskDao taskDao();

  public abstract DraftDao draftDao();

  public abstract MemberDao memberDao();

  public abstract SeriesDao seriesDao();

  public abstract CaptionVarDao captionVarDao();

  public abstract AlumniSendDao alumniSendDao();

  static final Migration MIGRATION_1_2 = new Migration(1, 2) {
    @Override
    public void migrate(@NonNull SupportSQLiteDatabase db) {
      db.execSQL("ALTER TABLE tasks ADD COLUMN snoozeUntilMillis INTEGER NOT NULL DEFAULT 0");
    }
  };

  static final Migration MIGRATION_2_3 = new Migration(2, 3) {
    @Override
    public void migrate(@NonNull SupportSQLiteDatabase db) {
      db.execSQL("ALTER TABLE tasks ADD COLUMN timesLocked INTEGER NOT NULL DEFAULT 0");
    }
  };

  static final Migration MIGRATION_3_4 = new Migration(3, 4) {
    @Override
    public void migrate(@NonNull SupportSQLiteDatabase db) {
      db.execSQL("ALTER TABLE tasks ADD COLUMN seriesId INTEGER NOT NULL DEFAULT 0");
      db.execSQL(
        "CREATE TABLE IF NOT EXISTS post_series ("
          + "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
          + "title TEXT NOT NULL, "
          + "kind TEXT NOT NULL, "
          + "caption TEXT NOT NULL, "
          + "eventAtMillis INTEGER NOT NULL, "
          + "postHour INTEGER NOT NULL, "
          + "postMinute INTEGER NOT NULL, "
          + "lastOfPrevMonth INTEGER NOT NULL, "
          + "tenth INTEGER NOT NULL, "
          + "twentieth INTEGER NOT NULL, "
          + "enabled INTEGER NOT NULL, "
          + "seedKey TEXT NOT NULL)");
    }
  };

  static final Migration MIGRATION_4_5 = new Migration(4, 5) {
    @Override
    public void migrate(@NonNull SupportSQLiteDatabase db) {
      db.execSQL(
        "ALTER TABLE post_series ADD COLUMN endAtMillis INTEGER NOT NULL DEFAULT 0");
      db.execSQL(
        "ALTER TABLE post_series ADD COLUMN vars TEXT NOT NULL DEFAULT ''");
    }
  };

  static final Migration MIGRATION_5_6 = new Migration(5, 6) {
    @Override
    public void migrate(@NonNull SupportSQLiteDatabase db) {
      db.execSQL(
        "ALTER TABLE post_series ADD COLUMN weekdays INTEGER NOT NULL DEFAULT 0");
      db.execSQL(
        "CREATE TABLE IF NOT EXISTS caption_vars ("
          + "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
          + "name TEXT NOT NULL, "
          + "label TEXT NOT NULL, "
          + "value TEXT NOT NULL)");
      db.execSQL(
        "CREATE UNIQUE INDEX IF NOT EXISTS index_caption_vars_name ON caption_vars(name)");
    }
  };

  static final Migration MIGRATION_6_7 = new Migration(6, 7) {
    @Override
    public void migrate(@NonNull SupportSQLiteDatabase db) {
      db.execSQL(
        "ALTER TABLE tasks ADD COLUMN captionSavedAt INTEGER NOT NULL DEFAULT 0");
    }
  };

  static final Migration MIGRATION_7_8 = new Migration(7, 8) {
    @Override
    public void migrate(@NonNull SupportSQLiteDatabase db) {
      db.execSQL(
        "ALTER TABLE members ADD COLUMN kind TEXT NOT NULL DEFAULT 'member'");
      db.execSQL(
        "ALTER TABLE members ADD COLUMN skipCaption INTEGER NOT NULL DEFAULT 0");
      db.execSQL(
        "ALTER TABLE tasks ADD COLUMN titleLocked INTEGER NOT NULL DEFAULT 0");
      db.execSQL(
        "ALTER TABLE tasks ADD COLUMN skipCaption INTEGER NOT NULL DEFAULT 0");
      db.execSQL(
        "ALTER TABLE post_series ADD COLUMN skipCaption INTEGER NOT NULL DEFAULT 0");
    }
  };

  static final Migration MIGRATION_8_9 = new Migration(8, 9) {
    @Override
    public void migrate(@NonNull SupportSQLiteDatabase db) {
      db.execSQL("ALTER TABLE members ADD COLUMN phone TEXT NOT NULL DEFAULT ''");
      db.execSQL("ALTER TABLE members ADD COLUMN photoStatus TEXT NOT NULL DEFAULT ''");
    }
  };

  static final Migration MIGRATION_9_10 = new Migration(9, 10) {
    @Override
    public void migrate(@NonNull SupportSQLiteDatabase db) {
      db.execSQL("ALTER TABLE members ADD COLUMN firstName TEXT NOT NULL DEFAULT ''");
      db.execSQL("ALTER TABLE members ADD COLUMN lastName TEXT NOT NULL DEFAULT ''");
      db.execSQL("ALTER TABLE members ADD COLUMN gender TEXT NOT NULL DEFAULT ''");
      db.execSQL("ALTER TABLE members ADD COLUMN email TEXT NOT NULL DEFAULT ''");
      db.execSQL("ALTER TABLE members ADD COLUMN positionHeld TEXT NOT NULL DEFAULT ''");
      db.execSQL("ALTER TABLE members ADD COLUMN gradSet TEXT NOT NULL DEFAULT ''");
      db.execSQL("ALTER TABLE members ADD COLUMN introduced INTEGER NOT NULL DEFAULT 0");
    }
  };

  static final Migration MIGRATION_10_11 = new Migration(10, 11) {
    @Override
    public void migrate(@NonNull SupportSQLiteDatabase db) {
      db.execSQL("ALTER TABLE members ADD COLUMN desk TEXT NOT NULL DEFAULT ''");
    }
  };

  static final Migration MIGRATION_11_12 = new Migration(11, 12) {
    @Override
    public void migrate(@NonNull SupportSQLiteDatabase db) {
      db.execSQL("ALTER TABLE members ADD COLUMN honorific TEXT NOT NULL DEFAULT ''");
      db.execSQL("ALTER TABLE members ADD COLUMN captionHnm TEXT NOT NULL DEFAULT ''");
      db.execSQL("ALTER TABLE members ADD COLUMN captionDetails TEXT NOT NULL DEFAULT ''");
      db.execSQL(
        "CREATE TABLE IF NOT EXISTS alumni_sends ("
          + "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
          + "memberId INTEGER NOT NULL, "
          + "yearMonth INTEGER NOT NULL, "
          + "kind TEXT NOT NULL, "
          + "sentAt INTEGER NOT NULL)");
      db.execSQL(
        "CREATE UNIQUE INDEX IF NOT EXISTS index_alumni_sends_memberId_yearMonth_kind "
          + "ON alumni_sends (memberId, yearMonth, kind)");
    }
  };

  static final Migration MIGRATION_12_13 = new Migration(12, 13) {
    @Override
    public void migrate(@NonNull SupportSQLiteDatabase db) {
      db.execSQL("ALTER TABLE members ADD COLUMN contactSaved INTEGER NOT NULL DEFAULT 0");
    }
  };

  static final Migration MIGRATION_13_14 = new Migration(13, 14) {
    @Override
    public void migrate(@NonNull SupportSQLiteDatabase db) {
      db.execSQL("ALTER TABLE members ADD COLUMN notOnWhatsApp INTEGER NOT NULL DEFAULT 0");
    }
  };

  static final Migration MIGRATION_14_15 = new Migration(14, 15) {
    @Override
    public void migrate(@NonNull SupportSQLiteDatabase db) {
      db.execSQL("ALTER TABLE post_series ADD COLUMN monthDays INTEGER NOT NULL DEFAULT 0");
      db.execSQL("ALTER TABLE post_series ADD COLUMN monthOrdinals INTEGER NOT NULL DEFAULT 0");
    }
  };

  static final Migration MIGRATION_15_16 = new Migration(15, 16) {
    @Override
    public void migrate(@NonNull SupportSQLiteDatabase db) {
      db.execSQL("ALTER TABLE members ADD COLUMN captionInfo TEXT NOT NULL DEFAULT ''");
      db.execSQL("ALTER TABLE members ADD COLUMN personalOnly INTEGER NOT NULL DEFAULT 0");
    }
  };

  static final Migration MIGRATION_16_17 = new Migration(16, 17) {
    @Override
    public void migrate(@NonNull SupportSQLiteDatabase db) {
      db.execSQL("ALTER TABLE members ADD COLUMN originalPhone TEXT NOT NULL DEFAULT ''");
    }
  };

  static final Migration MIGRATION_17_18 = new Migration(17, 18) {
    @Override
    public void migrate(@NonNull SupportSQLiteDatabase db) {
      db.execSQL("ALTER TABLE members ADD COLUMN inGroup INTEGER NOT NULL DEFAULT 0");
    }
  };

  private static volatile AppDatabase INSTANCE;

  public static AppDatabase get(Context context) {
    if (INSTANCE == null) {
      synchronized (AppDatabase.class) {
        if (INSTANCE == null) {
          INSTANCE = Room.databaseBuilder(
              context.getApplicationContext(),
              AppDatabase.class,
              "omnipost.db")
            .addMigrations(
              MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6,
              MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11,
              MIGRATION_11_12, MIGRATION_12_13, MIGRATION_13_14, MIGRATION_14_15,
              MIGRATION_15_16, MIGRATION_16_17, MIGRATION_17_18)
            .fallbackToDestructiveMigration()
            .build();
        }
      }
    }
    return INSTANCE;
  }
}

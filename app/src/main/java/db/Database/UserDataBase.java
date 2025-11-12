package db.Database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import data_object.bean.TicketBookingDetails;
import data_object.bean.TicketRefundDetails;
import data_object.bean.TicketTypeBean;
import data_object.bean.UserBean;
import db.converter.DateConverter;
import db.dao.RefundDao;
import db.dao.TicketsTypeDao;
import db.dao.TransactionDao;
import db.dao.UserDao;

/*, exportSchema = false*/
@Database(entities = {UserBean.class, TicketTypeBean.class, TicketBookingDetails.class, TicketRefundDetails.class}, version = 6,exportSchema = false)
@TypeConverters({DateConverter.class})
public abstract class UserDataBase extends RoomDatabase {
    private static UserDataBase instance;
    public abstract UserDao userDao();
    public abstract TicketsTypeDao ticketsTypeDao();
    @TypeConverters(DateConverter.class)
    public abstract TransactionDao transactionDao();
    @TypeConverters(DateConverter.class)
    public abstract RefundDao refundDao();

    public static synchronized UserDataBase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    UserDataBase.class, "Smart_ticket_database")
                    .addMigrations(MIGRATION_2_3,MIGRATION_3_4,MIGRATION_4_5,MIGRATION_5_6)
                    .build();
        }
        return instance;
    }

    // Migration from 2 to 3, Room 2.1.0
    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL(
                    "ALTER TABLE user ADD COLUMN location_id INTEGER");
            database.execSQL(
                    "ALTER TABLE user ADD COLUMN location_name TEXT");
            database.execSQL(
                    "ALTER TABLE user ADD COLUMN location_address TEXT");
            database.execSQL(
                    "ALTER TABLE user ADD COLUMN location_desc TEXT");
            database.execSQL(
                    "ALTER TABLE user ADD COLUMN location_url TEXT");
            database.execSQL(
                    "ALTER TABLE user ADD COLUMN location_gst TEXT");
        }
    };
    // Migration from 3 to 4, Room 2.1.0
    static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL(
                    "ALTER TABLE user ADD COLUMN admin_name TEXT");
            database.execSQL(
                    "ALTER TABLE user ADD COLUMN admin_pwd TEXT");
        }
    };
    // Migration from 4 to 5, Room 2.1.0
    static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL(
                    "ALTER TABLE booking_transactions ADD COLUMN is_vip INTEGER");
        }
    };
    // Migration from 4 to 5, Room 2.1.0
    static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL(
                    "ALTER TABLE booking_transactions ADD COLUMN reprint_count INTEGER");
        }
    };

}

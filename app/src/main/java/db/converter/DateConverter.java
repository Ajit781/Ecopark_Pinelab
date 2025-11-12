package db.converter;

import android.util.Log;

import androidx.room.TypeConverter;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DateConverter {

    static DateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd");

    @TypeConverter
  public static String toTimestamp(Date date){
      return dateTimeFormat.format(date);
  }

    @TypeConverter
    public static Date fromTimestamp(String value) {
        if (value != null) {
            try {
                return dateTimeFormat.parse(value);
            } catch (ParseException e) {
                e.printStackTrace();
            }
            return null;
        } else {
            return null;
        }
    }
}
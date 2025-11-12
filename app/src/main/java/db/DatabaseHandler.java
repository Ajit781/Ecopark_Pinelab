package db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;

import data_object.EcoParkModel;


public class DatabaseHandler extends SQLiteOpenHelper {

    private static final int DATABASE_VERSION = 10;
    private static final String DATABASE_NAME = "citylity_table";
    private static final String TABLE_USERS = "users";
    private static final String TABLE_SEARCHEDADDRESS = "searchedaddress";
    private static final String TABLE_RECENTSEARCHEDADDRESS = "recentsearchedaddress";
    private static final String TABLE_FAVSEARCHEDADDRESS = "favsearchedaddress";
    private static final String TABLE_CHECK_FAV = "check_fav";
    private static final String TABLE_BRANDS = "brands";
    private static final String TABLE_FUEL = "fuel";
    private static final String TABLE_BODY_TYPE = "bodytype";
    private static final String TABLE_VIDEO_TYPE = "Offile_video_list";
    private static final String TABLE_ASSIGNED_DRIVER = "assigned_driver";

    private static final String KEY_UID = "user_id";
    private static final String KEY_NAME = "name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_MOBILE = "mobile";
    private static final String KEY_IMAGE = "image";
    private static final String KEY_PROMO = "promo";


    private static final String KEY_BRAND_ID = "id";
    private static final String KEY_BRAND_IMAGE = "image";
    private static final String KEY_BRAND_NAME = "brand_name";
    private static final String KEY_CHECKED = "checked";
    private static final String KEY_VIEWTYPE_BRANDS = "viewtype";

    /******** this is for location search database field ***********/
    private static final String KEY_PLACEID = "placeid";
    private static final String KEY_PLACEADDRESS = "placeaddress";
    private static final String KEY_LAT = "lat";
    private static final String KEY_LNG = "lng";
    private static final String KEY_SECONDARY_TEXT = "secondary_text";
    private static final String KEY_SHORT_TEXT = "short_text";
    private static final String KEY_PLACE_TAG_TEXT = "place_tag";
    private static final String KEY_IMAGETYPE = "image_type";
    /******* end of section *********/

    private static final String KEY_CARID = "id";
    private static final String KEY_CARIMAGE = "car_img";
    private static final String KEY_CARAME = "car_name";
    private static final String KEY_CARPRICELOW = "car_price_low";
    private static final String KEY_CARPRICEHIGH = "car_price_high";
    private static final String KEY_CARMODEL = "car_model";
    private static final String KEY_CARENGINECAPACITY = "car_enginecapacity";
    private static final String KEY_CARHORSEPOWER = "car_enginehorsepower";
    private static final String KEY_CARMILLEAGE = "car_milleage";
    private static final String KEY_STATUS = "status";
    private static final String KEY_RELEASEDATE = "release_date";
    private static final String KEY_TYPE = "type";
    private static final String KEY_FAVOURITE = "favourite";
    private static final String KEY_VIEWTYPE = "viewtype";

    private static final String KEY_FUEL_ID = "ID";
    private static final String KEY_FUEL_NAME = "fuel_name";
    private static final String KEY_FUEL_IMAGE = "image_path";
    private static final String KEY_FUEL_CHECK = "fuel_check";
    private static final String KEY_FUEL_VIEW_TYPE = "fuel_view_type";

    private static final String KEY_BODY_ID = "id";
    private static final String KEY_BODY_NAME = "body_type";
    private static final String KEY_BODY_IMAGE = "image_path";
    private static final String KEY_BODY_CHECK = "body_check";
    private static final String KEY_BODY_VIEW_TYPE = "body_view_type";


    private static final String KEY_VIDEO_ID = "video_id";
    private static final String KEY_VIDEO_CAPTION = "video_caption";
    private static final String KEY_VIDEO_LENGTH = "video_length";
    private static final String KEY_VIDEO_THUMB = "video_thumb";
    private static final String KEY_VIDEO_URL = "video_url";
    private static final String KEY_FREE_VERSION = "free_version";
    private static final String KEY_FILE_NAME = "file_name";
    private static final String KEY_FILE_KEY = "file_key";
    private static final String KEY_IMAGE_OFFLINE= "image_offline";
    private static final String KEY_DOWNLOAD_FLAG= "download_flag";
    private static final String KEY_SERVER_PATH= "server_path";
    private static final String KEY_YOUTUBE_CODE= "youtube_code";
    private static final String KEY_DESCRIPTION= "description";
    private static final String KEY_VIDEO_VIEWTYPE = "viewtype";



    EcoParkModel dataModel = EcoParkModel.getInstance();


    public DatabaseHandler(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        //3rd argument to be passed is CursorFactory instance
    }
    /******** creating database table ***********/
    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USER_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                +  KEY_UID + " TEXT,"
                +  KEY_NAME + " TEXT,"
                +  KEY_EMAIL + " TEXT,"
                +  KEY_MOBILE + " TEXT,"
                +  KEY_PROMO + " TEXT,"
                +  KEY_IMAGE + " TEXT" + ")";

        /************* Table for google address search **************/

        String CREATE_SEARCHEDADDRESS_TABLE = "CREATE TABLE " + TABLE_SEARCHEDADDRESS + "("
                +  KEY_PLACEID + " TEXT,"
                +  KEY_PLACEADDRESS + " TEXT,"
                +  KEY_LAT + " TEXT,"
                +  KEY_LNG + " TEXT,"
                +  KEY_SECONDARY_TEXT + " TEXT,"
                +  KEY_SHORT_TEXT + " TEXT"+ ")";

        String CREATE_RECENTSEARCHEDADDRESS_TABLE = "CREATE TABLE " + TABLE_RECENTSEARCHEDADDRESS + "("
                +  KEY_PLACEID + " TEXT,"
                +  KEY_PLACEADDRESS + " TEXT,"
                +  KEY_LAT + " TEXT,"
                +  KEY_LNG + " TEXT,"
                +  KEY_SECONDARY_TEXT + " TEXT,"
                +  KEY_PLACE_TAG_TEXT + " TEXT,"
                +  KEY_IMAGETYPE + " INTEGER,"
                +  KEY_SHORT_TEXT + " TEXT"+ ")";

        String CREATE_FAVSEARCHEDADDRESS_TABLE = "CREATE TABLE " + TABLE_FAVSEARCHEDADDRESS + "("
                +  KEY_PLACEID + " TEXT,"
                +  KEY_PLACEADDRESS + " TEXT,"
                +  KEY_LAT + " TEXT,"
                +  KEY_LNG + " TEXT,"
                +  KEY_SECONDARY_TEXT + " TEXT,"
                +  KEY_PLACE_TAG_TEXT + " TEXT,"
                +  KEY_IMAGETYPE + " INTEGER,"
                +  KEY_SHORT_TEXT + " TEXT"+ ")";

        String CREATE_FAVOURITE_TABLE = "CREATE TABLE " + TABLE_CHECK_FAV + "("
                +  KEY_CARID + " TEXT,"
                +  KEY_CARIMAGE + " TEXT,"
                +  KEY_CARAME + " TEXT,"
                +  KEY_CARPRICELOW + " TEXT,"
                +  KEY_CARPRICEHIGH + " TEXT,"
                +  KEY_CARMODEL + " TEXT,"
                +  KEY_CARENGINECAPACITY + " TEXT,"
                +  KEY_CARHORSEPOWER + " TEXT,"
                +  KEY_CARMILLEAGE + " TEXT,"
                +  KEY_STATUS + " TEXT,"
                +  KEY_RELEASEDATE + " TEXT,"
                +  KEY_TYPE + " TEXT,"
                +  KEY_FAVOURITE + " INTEGER,"
                +  KEY_VIEWTYPE + " INTEGER" + ")";
        String CREATE_BRANND_TABLE = "CREATE TABLE " + TABLE_BRANDS + "("
                +  KEY_BRAND_ID + " TEXT,"
                +  KEY_BRAND_IMAGE + " TEXT,"
                +  KEY_BRAND_NAME + " TEXT,"
                +  KEY_VIEWTYPE_BRANDS + " INTEGER,"
                +  KEY_CHECKED + " INTEGER"+ ")";

        String CREATE_FUEL_TABLE = "CREATE TABLE " + TABLE_FUEL + "("
                +  KEY_FUEL_ID + " TEXT,"
                +  KEY_FUEL_NAME + " TEXT,"
                +  KEY_FUEL_IMAGE + " TEXT,"
                +  KEY_FUEL_CHECK + " INTEGER,"
                +  KEY_FUEL_VIEW_TYPE + " INTEGER"+ ")";

        String CREATE_BODY_TABLE = "CREATE TABLE " + TABLE_BODY_TYPE + "("
                +  KEY_BODY_ID + " TEXT,"
                +  KEY_BODY_NAME + " TEXT,"
                +  KEY_BODY_IMAGE + " TEXT,"
                +  KEY_BODY_CHECK + " INTEGER,"
                +  KEY_BODY_VIEW_TYPE + " INTEGER"+ ")";

        String CREATE_OFFLINEVIDEO_TABLE = "CREATE TABLE " + TABLE_VIDEO_TYPE + "("
                +  KEY_VIDEO_ID + " TEXT,"
                +  KEY_VIDEO_CAPTION + " TEXT,"
                +  KEY_VIDEO_LENGTH + " TEXT,"
                +  KEY_VIDEO_THUMB + " TEXT,"
                +  KEY_VIDEO_URL + " TEXT,"
                +  KEY_FREE_VERSION + " TEXT,"
                +  KEY_FILE_NAME + " TEXT,"
                +  KEY_FILE_KEY + " TEXT,"
                +  KEY_DOWNLOAD_FLAG + " TEXT,"
                +  KEY_YOUTUBE_CODE + " TEXT,"
                +  KEY_SERVER_PATH + " TEXT,"
                +  KEY_DESCRIPTION + " TEXT,"
                +  KEY_IMAGE_OFFLINE + " BLOB,"
                +  KEY_VIDEO_VIEWTYPE + " INTEGER"+ ")";


        db.execSQL(CREATE_USER_TABLE);
        db.execSQL(CREATE_SEARCHEDADDRESS_TABLE);
        db.execSQL(CREATE_RECENTSEARCHEDADDRESS_TABLE);
        db.execSQL(CREATE_FAVSEARCHEDADDRESS_TABLE);



    }

    // Upgrading database
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        // Drop older table if existed
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SEARCHEDADDRESS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECENTSEARCHEDADDRESS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVSEARCHEDADDRESS);

        // Create tables again
        onCreate(db);
    }

    /**
     * This method is for inserting the user details
     *
     * @param user_id
     * @param name
     * @param email
     * @param mobile
     * @param image
     * @param promo
     */
    public void addUser(String user_id, String name, String email, String mobile,
                        String image, String promo){

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(KEY_UID,user_id);
        values.put(KEY_NAME,name);
        values.put(KEY_EMAIL,email);
        values.put(KEY_MOBILE,mobile);
        values.put(KEY_IMAGE,image);
        values.put(KEY_PROMO,promo);

        // Inserting Row
        db.insert(TABLE_USERS, null, values);
        //2nd argument is String containing nullColumnHack
        db.close(); // Closing database connection
    }


    /**
     * This method is for inserting the user details
     *
     * @param placeid
     * @param placeaddress
     * @param lat
     * @param lng
     * @param secondary_text
     * @param short_text
     */
    public void addSearchedAddress(String placeid, String placeaddress, String lat, String lng, String secondary_text, String short_text){

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(KEY_PLACEID,placeid);
        values.put(KEY_PLACEADDRESS,placeaddress);
        values.put(KEY_LAT,lat);
        values.put(KEY_LNG,lng);
        values.put(KEY_SECONDARY_TEXT,secondary_text);
        values.put(KEY_SHORT_TEXT,short_text);

        // Inserting Row
        db.insert(TABLE_SEARCHEDADDRESS, null, values);
        //2nd argument is String containing nullColumnHack
        db.close(); // Closing database connection
    }


    /**
     * This method is for inserting the user details
     *
     * @param searchedGoogleAddressBean)
     */
//    public void addRecentSearchedAddress(SearchedGoogleAddressBean searchedGoogleAddressBean){
//
//        SQLiteDatabase db = this.getWritableDatabase();
//
//        ContentValues values = new ContentValues();
//
//        values.put(KEY_PLACEID,searchedGoogleAddressBean.getPlace_id());
//        values.put(KEY_PLACEADDRESS,searchedGoogleAddressBean.getAddress());
//        values.put(KEY_LAT,searchedGoogleAddressBean.getLat());
//        values.put(KEY_LNG,searchedGoogleAddressBean.getLng());
//        values.put(KEY_SECONDARY_TEXT,searchedGoogleAddressBean.getSecondary_text());
//        values.put(KEY_PLACE_TAG_TEXT,searchedGoogleAddressBean.getPlace_tag());
//        values.put(KEY_IMAGETYPE,searchedGoogleAddressBean.getImage_type());
//        values.put(KEY_SHORT_TEXT,searchedGoogleAddressBean.getShort_text());
//
//        // Inserting Row
//        db.insert(TABLE_RECENTSEARCHEDADDRESS, null, values);
//        //2nd argument is String containing nullColumnHack
//        db.close(); // Closing database connection
//    }

    /**
     * This method is for inserting the user details
     *
     * @param searchedGoogleAddressBean)
     */
//    public void addFavSearchedAddress(SearchedGoogleAddressBean searchedGoogleAddressBean){
//
//        SQLiteDatabase db = this.getWritableDatabase();
//
//        ContentValues values = new ContentValues();
//
//        values.put(KEY_PLACEID,searchedGoogleAddressBean.getPlace_id());
//        values.put(KEY_PLACEADDRESS,searchedGoogleAddressBean.getAddress());
//        values.put(KEY_LAT,searchedGoogleAddressBean.getLat());
//        values.put(KEY_LNG,searchedGoogleAddressBean.getLng());
//        values.put(KEY_SECONDARY_TEXT,searchedGoogleAddressBean.getSecondary_text());
//        values.put(KEY_PLACE_TAG_TEXT,searchedGoogleAddressBean.getPlace_tag());
//        values.put(KEY_IMAGETYPE,searchedGoogleAddressBean.getImage_type());
//        values.put(KEY_SHORT_TEXT,searchedGoogleAddressBean.getShort_text());
//
//        // Inserting Row
//        db.insert(TABLE_FAVSEARCHEDADDRESS, null, values);
//        //2nd argument is String containing nullColumnHack
//        db.close(); // Closing database connection
//    }


    /**
     * This method is for getting the body type car list
     *
//     */
//    public ArrayList<GoogleAddressBean> getSearchedAddress(){
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        Cursor cursor = db.rawQuery("select * from " + TABLE_SEARCHEDADDRESS, null);
//
//        ArrayList<GoogleAddressBean> googleAddressBeansArrayList=new ArrayList<GoogleAddressBean>();
//        if (cursor != null) {
//            if (cursor.moveToFirst()) {
//                while (!cursor.isAfterLast()) {
//                    GoogleAddressBean bodyTypeBean = new GoogleAddressBean();
//                    bodyTypeBean.setPlace_id(cursor.getString(0));
//                    bodyTypeBean.setAddress(cursor.getString(1));
//                    bodyTypeBean.setLat(cursor.getString(2));
//                    bodyTypeBean.setLng(cursor.getString(3));
//                    bodyTypeBean.setSecondary_text(cursor.getString(4));
//                    bodyTypeBean.setShort_text(cursor.getString(5));
//
//                    googleAddressBeansArrayList.add(bodyTypeBean);
//                    cursor.moveToNext();
//                }
//
//            }
//            dataModel.searchedgoogleAddressBeansArrayList.removeAll(dataModel.searchedgoogleAddressBeansArrayList);
//            dataModel.searchedgoogleAddressBeansArrayList.addAll(googleAddressBeansArrayList);
//        }
//        db.close();
//        return dataModel.searchedgoogleAddressBeansArrayList;
//    }


    /**
     * This method is for getting the body type car list
     *
     */
//    public ArrayList<SearchedGoogleAddressBean> getRecentSearchedAddress(){
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        Cursor cursor = db.rawQuery("select * from " + TABLE_RECENTSEARCHEDADDRESS, null);
//
//        ArrayList<SearchedGoogleAddressBean> googleAddressBeansArrayList=new ArrayList<SearchedGoogleAddressBean>();
//        if (cursor != null) {
//            if (cursor.moveToFirst()) {
//                while (!cursor.isAfterLast()) {
//                    SearchedGoogleAddressBean bodyTypeBean = new SearchedGoogleAddressBean();
//                    bodyTypeBean.setPlace_id(cursor.getString(0));
//                    bodyTypeBean.setAddress(cursor.getString(1));
//                    bodyTypeBean.setLat(cursor.getString(2));
//                    bodyTypeBean.setLng(cursor.getString(3));
//                    bodyTypeBean.setSecondary_text(cursor.getString(4));
//                    bodyTypeBean.setPlace_tag(cursor.getString(5));
//                    bodyTypeBean.setImage_type(cursor.getInt(6));
//                    bodyTypeBean.setShort_text(cursor.getString(7));
//
//                    Log.e("recent_search", cursor.getString(5));
//
//                    googleAddressBeansArrayList.add(bodyTypeBean);
//                    cursor.moveToNext();
//                }
//
//            }
//            dataModel.searchedGoogleAddressBeansArrayList.removeAll(dataModel.searchedGoogleAddressBeansArrayList);
//            dataModel.searchedGoogleAddressBeansArrayList.addAll(googleAddressBeansArrayList);
//        }
//        db.close();
//        return dataModel.searchedGoogleAddressBeansArrayList;
//    }
//
//    /**
//     * This method is for getting the body type car list
//     *
//     */
//    public ArrayList<SearchedGoogleAddressBean> getFavSearchedAddress(){
//        SQLiteDatabase db = this.getReadableDatabase();
//
//        Cursor cursor = db.rawQuery("select * from " + TABLE_FAVSEARCHEDADDRESS, null);
//
//        ArrayList<SearchedGoogleAddressBean> googleAddressBeansArrayList=new ArrayList<SearchedGoogleAddressBean>();
//        if (cursor != null) {
//            if (cursor.moveToFirst()) {
//                while (!cursor.isAfterLast()) {
//                    SearchedGoogleAddressBean bodyTypeBean = new SearchedGoogleAddressBean();
//                    bodyTypeBean.setPlace_id(cursor.getString(0));
//                    bodyTypeBean.setAddress(cursor.getString(1));
//                    bodyTypeBean.setLat(cursor.getString(2));
//                    bodyTypeBean.setLng(cursor.getString(3));
//                    bodyTypeBean.setSecondary_text(cursor.getString(4));
//                    bodyTypeBean.setPlace_tag(cursor.getString(5));
//                    bodyTypeBean.setImage_type(cursor.getInt(6));
//                    bodyTypeBean.setShort_text(cursor.getString(7));
//
//                    googleAddressBeansArrayList.add(bodyTypeBean);
//                    cursor.moveToNext();
//                }
//
//            }
//            dataModel.favsearchedGoogleAddressBeansArrayList.removeAll(dataModel.favsearchedGoogleAddressBeansArrayList);
//            dataModel.favsearchedGoogleAddressBeansArrayList.addAll(googleAddressBeansArrayList);
//        }
//        db.close();
//        return dataModel.favsearchedGoogleAddressBeansArrayList;
//    }

    /**
     * This method is for searching from table recent with placeid
     *
     */
    public boolean getSearchforplaceid(String placeid){
        boolean searchresult = false;
        int count = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("select * from "+TABLE_RECENTSEARCHEDADDRESS+" where "+KEY_PLACEID+" = '"+placeid+"'", null);
        count = cursor.getCount();

        if(count != 0){
            searchresult = true;

        }else {
            searchresult = false;
        }
        cursor.close();

        return searchresult;
    }


    /**
     * This method is for searching from table search with placeid
     *
     */
    public boolean getSearchforhomeplaceid(String placeid){
        boolean searchresult = false;
        int count = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("select * from "+TABLE_SEARCHEDADDRESS+" where "+KEY_PLACEID+" = '"+placeid+"'", null);
        count = cursor.getCount();

        if(count != 0){
            searchresult = true;

        }else {
            searchresult = false;
        }
        cursor.close();

        return searchresult;
    }

    /**
     * This method is for searching from table recent @placetag
     *
     */
    public boolean getSearchforplacetag(String placetag){
        boolean searchresult = false;
        int count = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("select * from "+ TABLE_RECENTSEARCHEDADDRESS+" where "+ KEY_PLACE_TAG_TEXT +" = '"+placetag+"'",
                null);
        count = cursor.getCount();

        if(count != 0){
            searchresult = true;

        }else {
            searchresult = false;
        }

        cursor.close();

        return searchresult;
    }


    /**
     * This method is for searching from table recent @placetag, @placeid
     *
     */
    public boolean getSearchforplacetagandplaceid(String placetag, String placeid){
        boolean searchresult = false;
        int count = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("select * from `recentsearchedaddress` where "+KEY_PLACE_TAG_TEXT+" = '"+placetag+"' and "+KEY_PLACEID+" = '"+placeid+"'", null);
        count = cursor.getCount();

        if(count != 0){
            searchresult = true;

        }else {
            searchresult = false;
        }

        cursor.close();

        return searchresult;
    }




    /*********
     * update user details
    * */
    public int updateUser(String user_id , String name, String email, String mobile,
                          String image) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(KEY_NAME, name);
        values.put(KEY_MOBILE, mobile);

        // updating row
        return db.update(TABLE_USERS, values, KEY_UID + " = ?",
                new String[] { String.valueOf(user_id) });
    }

    /*********
     * update fav searchtable with placeid
     * */
//    public int updateFavTable(SearchedGoogleAddressBean searchedGoogleAddressBean, String placeid) {
//        SQLiteDatabase db = this.getWritableDatabase();
//
//        ContentValues values = new ContentValues();
//
//        values.put(KEY_PLACEID,searchedGoogleAddressBean.getPlace_id());
//        values.put(KEY_PLACEADDRESS,searchedGoogleAddressBean.getAddress());
//        values.put(KEY_LAT,searchedGoogleAddressBean.getLat());
//        values.put(KEY_LNG,searchedGoogleAddressBean.getLng());
//        values.put(KEY_SECONDARY_TEXT,searchedGoogleAddressBean.getSecondary_text());
//        values.put(KEY_PLACE_TAG_TEXT,searchedGoogleAddressBean.getPlace_tag());
//        values.put(KEY_IMAGETYPE,searchedGoogleAddressBean.getImage_type());
//        values.put(KEY_SHORT_TEXT,searchedGoogleAddressBean.getShort_text());
//
//        // updating row
//        return db.update(TABLE_FAVSEARCHEDADDRESS, values, KEY_PLACEID + " = ?",
//                new String[] { String.valueOf(placeid) });
//    }

    /*********
     * update recent searchtable with placeid
     * */
//    public int updateRecentTable(SearchedGoogleAddressBean searchedGoogleAddressBean, String placeid) {
//        SQLiteDatabase db = this.getWritableDatabase();
//
//        ContentValues values = new ContentValues();
//
//        values.put(KEY_PLACEID,searchedGoogleAddressBean.getPlace_id());
//        values.put(KEY_PLACEADDRESS,searchedGoogleAddressBean.getAddress());
//        values.put(KEY_LAT,searchedGoogleAddressBean.getLat());
//        values.put(KEY_LNG,searchedGoogleAddressBean.getLng());
//        values.put(KEY_SECONDARY_TEXT,searchedGoogleAddressBean.getSecondary_text());
//        values.put(KEY_PLACE_TAG_TEXT,searchedGoogleAddressBean.getPlace_tag());
//        values.put(KEY_IMAGETYPE,searchedGoogleAddressBean.getImage_type());
//        values.put(KEY_SHORT_TEXT,searchedGoogleAddressBean.getShort_text());
//
//        // updating row
//        return db.update(TABLE_RECENTSEARCHEDADDRESS, values, KEY_PLACEID + " = ?",
//                new String[] { String.valueOf(placeid) });
//    }

    /*********
     * update fav searchtable with placetag
     * */
//    public int updateFavTablewithplacetag(SearchedGoogleAddressBean searchedGoogleAddressBean, String placetag) {
//        SQLiteDatabase db = this.getWritableDatabase();
//
//        ContentValues values = new ContentValues();
//
//        values.put(KEY_PLACEID,searchedGoogleAddressBean.getPlace_id());
//        values.put(KEY_PLACEADDRESS,searchedGoogleAddressBean.getAddress());
//        values.put(KEY_LAT,searchedGoogleAddressBean.getLat());
//        values.put(KEY_LNG,searchedGoogleAddressBean.getLng());
//        values.put(KEY_SECONDARY_TEXT,searchedGoogleAddressBean.getSecondary_text());
//        values.put(KEY_PLACE_TAG_TEXT,searchedGoogleAddressBean.getPlace_tag());
//        values.put(KEY_IMAGETYPE,searchedGoogleAddressBean.getImage_type());
//        values.put(KEY_SHORT_TEXT,searchedGoogleAddressBean.getShort_text());
//
//        // updating row
//        return db.update(TABLE_FAVSEARCHEDADDRESS, values, KEY_PLACE_TAG_TEXT + " = ?",
//                new String[] { String.valueOf(placetag) });
//    }

    /*********
     * update recent searchtable with placetag
     * */
//    public int updateRecentTableplacetag(SearchedGoogleAddressBean searchedGoogleAddressBean, String placetag) {
//        SQLiteDatabase db = this.getWritableDatabase();
//
//        ContentValues values = new ContentValues();
//
//        values.put(KEY_PLACEID,searchedGoogleAddressBean.getPlace_id());
//        values.put(KEY_PLACEADDRESS,searchedGoogleAddressBean.getAddress());
//        values.put(KEY_LAT,searchedGoogleAddressBean.getLat());
//        values.put(KEY_LNG,searchedGoogleAddressBean.getLng());
//        values.put(KEY_SECONDARY_TEXT,searchedGoogleAddressBean.getSecondary_text());
//        values.put(KEY_PLACE_TAG_TEXT,searchedGoogleAddressBean.getPlace_tag());
//        values.put(KEY_IMAGETYPE,searchedGoogleAddressBean.getImage_type());
//        values.put(KEY_SHORT_TEXT,searchedGoogleAddressBean.getShort_text());
//
//        // updating row
//        return db.update(TABLE_RECENTSEARCHEDADDRESS, values, KEY_PLACE_TAG_TEXT + " = ?",
//                new String[] { String.valueOf(placetag) });
//    }

    /*********
     * update favourite car details
     * */
    public int updatecardetails(String id, String car_img, String car_name, String car_price_low,
                                String car_price_high, String car_model, String car_enginecapacity,
                                String car_enginehorsepower, String car_milleage, String status,
                                String release_date, String type, int favourite, int viewtype) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(KEY_CARIMAGE,car_img);
        values.put(KEY_CARAME,car_name);
        values.put(KEY_CARPRICELOW,car_price_low);
        values.put(KEY_CARPRICEHIGH,car_price_high);
        values.put(KEY_CARMODEL,car_model);
        values.put(KEY_CARENGINECAPACITY,car_enginecapacity);
        values.put(KEY_CARHORSEPOWER,car_enginehorsepower);
        values.put(KEY_CARMILLEAGE,car_milleage);
        values.put(KEY_STATUS,status);
        values.put(KEY_RELEASEDATE,release_date);
        values.put(KEY_TYPE,type);
        values.put(KEY_FAVOURITE,favourite);
        values.put(KEY_VIEWTYPE,viewtype);

        // updating row
        return db.update(TABLE_CHECK_FAV, values, KEY_CARID + " = ?",
                new String[] { String.valueOf(id) });
    }

    /*
    * delete user table completely
    * */
    public void deleteUsers() {
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete All Rows
        db.delete(TABLE_USERS, null, null);
        db.close();

    }
    /*
    * delete favourite car table completely
    * */
    public void deletefavourite() {
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete All Rows
        db.delete(TABLE_CHECK_FAV, null, null);
        db.close();

    }
    /*
        * delete brands car table completely
        * */
    public void deletebrands() {
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete All Rows
        db.delete(TABLE_BRANDS, null, null);
        db.close();

    }
    /*
        * delete brands car table completely
        * */
    public void deleteVideo() {
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete All Rows
        db.delete(TABLE_VIDEO_TYPE, null, null);
        db.close();

    }

    /*
        * delete fuels car table completely
        * */
    public void deletefuels() {
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete All Rows
        db.delete(TABLE_FUEL, null, null);
        db.close();

    }

    /*
       * delete body type car table completely
       * */
    public void deletebodytype() {
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete All Rows
        db.delete(TABLE_BODY_TYPE, null, null);
        db.close();

    }


    /*
    * delete a row of the car table
    * */
    public void deletefavouritecarrow(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete particular Row
        db.execSQL("DELETE FROM " + TABLE_CHECK_FAV+ " WHERE "+KEY_CARID+"='"+id+"'");
        db.close();

    }


    /*
     * delete a row of the Recent table
     * */
    public void deletefavouritecRecentarrow(String placeid) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete particular Row
        db.execSQL("DELETE FROM " + TABLE_RECENTSEARCHEDADDRESS+ " WHERE "+KEY_PLACEID+"='"+placeid+"'");
        db.close();

    }


    /*
     * delete a row of the fav table
     * */
    public void deletefavouritecFAVarrow(String placeid) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete particular Row
        db.execSQL("DELETE FROM " + TABLE_FAVSEARCHEDADDRESS+ " WHERE "+KEY_PLACEID+"='"+placeid+"'");
        db.close();

    }

    /*
    * delete a row of the car table
    * */
    public void deleteofflinevideolist(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete particular Row
        db.execSQL("DELETE FROM " + TABLE_VIDEO_TYPE+ " WHERE "+KEY_VIDEO_ID+"='"+id+"'");
        db.close();

    }

    /*
   * delete a row of the car table
   * */
    public void deletefromsearchedvideolist(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete particular Row
        db.execSQL("DELETE FROM " + TABLE_SEARCHEDADDRESS+ " WHERE "+KEY_PLACEID+"='"+id+"'");
        db.close();

    }

    /*
  * delete address table completely
  * */
    public void deleteAddress() {
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete All Rows
        db.delete(TABLE_SEARCHEDADDRESS, null, null);
        db.close();

    }
   /*
  * delete address table completely
  * */
    public void deleteFavSearchAddress() {
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete All Rows
        db.delete(TABLE_FAVSEARCHEDADDRESS, null, null);
        db.close();

    }
   /*
  * delete address table completely
  * */
    public void deleteRecentSearchAddress() {
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete All Rows
        db.delete(TABLE_RECENTSEARCHEDADDRESS, null, null);
        db.close();

    }

}

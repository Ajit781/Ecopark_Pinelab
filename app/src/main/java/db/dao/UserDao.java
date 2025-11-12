package db.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import data_object.bean.UserBean;


@Dao
public interface UserDao {

    @Insert
    void insert(UserBean userBean);

    @Update
    void update(UserBean userBean);


    @Delete
    void delete(UserBean userBean);

    @Query("DELETE FROM user")
    void deleteAllUser();

    @Query("SELECT * FROM user ORDER BY agent_id DESC")
    LiveData<List<UserBean>> getAllUser();

    @Query("SELECT * FROM user WHERE agent_id = :User_id")
    LiveData<UserBean> getUser(String User_id);
}

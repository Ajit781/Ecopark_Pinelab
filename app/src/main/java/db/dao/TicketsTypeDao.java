package db.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import data_object.bean.TicketTypeBean;


@Dao
public interface TicketsTypeDao {

    @Insert
    void insert(TicketTypeBean ticketTypeBean);

    @Update
    void update(TicketTypeBean ticketTypeBean);


    @Delete
    void delete(TicketTypeBean ticketTypeBean);

    @Query("DELETE FROM ticket_type")
    void deleteAllTickettypes();

    @Query("SELECT * FROM ticket_type ORDER BY activity_id ASC")
    LiveData<List<TicketTypeBean>> getAllTickettypes();

    @Query("SELECT * FROM ticket_type WHERE activity_id = :ticket_id")
    LiveData<TicketTypeBean> getTickettypes(int ticket_id);
}

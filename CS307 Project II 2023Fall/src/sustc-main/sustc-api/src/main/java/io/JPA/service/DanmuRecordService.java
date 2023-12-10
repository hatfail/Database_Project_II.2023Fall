package JPA.service;

import JPA.repository.DanmuRecordRepository;
import io.sustc.dto.DanmuRecord;
import javafx.util.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Service
public abstract class DanmuRecordService {
    private final DanmuRecordRepository DR;
    @Autowired
    public DanmuRecordService(DanmuRecordRepository DR) {
        this.DR = DR;
    }

    @Query("insert into danmu (bv, mid, time, post_time, content, id) values (?1,?2,?3,?4,?5,?6)")
    public abstract void saves(String bv, Long mid, float time, Timestamp pt, String content, Long id);

    @Query("select * from danmu where bv = :bv order by time asc")
    public abstract Optional<List<DanmuRecord>> findBybv(@Param("bv") String bv);

    @Query("select * from danmu where id = :id")
    public abstract Optional<DanmuRecord> findByid(@Param("id") Long id);

    @Query("select * from danmu where mid = :mid")
    public abstract Optional<DanmuRecord> findBymid(@Param("mid") Long mid);

    @Query("insert into like_danmu (mid, id) values(?,?)")
    public abstract void likedanmu(Long mid,Long id);

    @Query("delete from like_danmu where (mid = ?1) and (id = ?2)")
    public abstract void dislikedanmu(Long mid, Long id);

    @Query("select mid, id from like_danmu where (mid = ?1) and (id = ?2)")
    public abstract Optional<Pair<Long, Long>> checkifExistLike(Long mid, Long id);
    @Query("select distinct id from danmu where bv = ?1 time > ?2 and time < ?3 order by time asc")
    public abstract Optional<List<Long>> displayDanmuFalse(String bv,float Timestart, float Timeend);

    @Query("select id from danmu where bv = ?1 time > ?2 and time < ?3 order by time asc")
    public abstract Optional<List<Long>> displayDanmuTrue(String bv,float Timestart, float Timeend);

    public Long findAmount() {
        return DR.count();
    }
}

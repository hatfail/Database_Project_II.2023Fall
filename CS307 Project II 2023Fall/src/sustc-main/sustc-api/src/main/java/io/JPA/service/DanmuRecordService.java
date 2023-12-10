package JPA.service;

import JPA.repository.DanmuRecordRepository;
import io.sustc.dto.DanmuRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public abstract class DanmuRecordService {
    public static DanmuRecordRepository DR;
    @Autowired
    public DanmuRecordService(DanmuRecordRepository DR) {
        this.DR = DR;
    }
    public static DanmuRecord save(DanmuRecord dr) {
        return DR.save(dr);
    }
    public static DanmuRecord findById(Long mid) {
        return DR.findById(mid).orElse(null);
    }
    @Query("select * from danmu where bv = :bv order by time asc")
    abstract List<DanmuRecord> findBybv(@Param("bv") String bv);

    @Query("select * from danmu where mid = :mid")
    abstract DanmuRecord findBymid(@Param("mid") Long mid);

    @Query("insert into like_danmu (mid, id) values(?,?)")
    abstract void likedanmu(Long mid,Long id);

    @Query("select distinct id from danmu where bv = ?1 time > ?2 and time < ?3 order by time asc")
    abstract List<Long> displayDanmuFalse(String bv,float Timestart, float Timeend);

    @Query("select id from danmu where bv = ?1 time > ?2 and time < ?3 order by time asc")
    abstract List<Long> displayDanmuTrue(float Timestart, float Timeend);

    public static Long findAmount() {
        return DR.count();
    }
}

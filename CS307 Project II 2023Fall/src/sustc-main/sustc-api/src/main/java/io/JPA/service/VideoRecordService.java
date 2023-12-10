package JPA.service;

import JPA.repository.VideoRecordRepository;
import io.sustc.dto.VideoRecord;
import javafx.util.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public abstract class VideoRecordService {
    private final VideoRecordRepository VR;
    @Autowired
    public VideoRecordService(VideoRecordRepository VR) {
        this.VR = VR;
    }

    @Query("select * from videos where bv = :bv")
    abstract VideoRecord findBybv(@Param("bv") String bv);

    public VideoRecord save(VideoRecord vr) {
        return VR.save(vr);
    }

    @Query("select * from videos where (owner_name like '%:keyword%') or (description like '%:keyword%') or (title like '%:keyword%')")
    abstract List<VideoRecord> findBykeyword(@Param("keyword") String keyword);

    @Query("select avg(time) from (select time from view_ where bv = :bv) z")
    abstract Float ReturnAvgViewTime(@Param(":bv") String bv);

    @Query("insert into like_ (mid, bv) values (?1,?2)")
    abstract boolean LikeVideo(Long mid, String bv);

    @Query("insert into Coin_ (mid, bv) values (?1,?2)")
    abstract boolean CoinVideo(Long mid, String bv);

    @Query("insert into favorite (mid, bv) values (?1,?2)")
    abstract boolean CollectVideo(Long mid, String bv);

    @Query("delete from favorite where (mid = ?1) and (bv = ?2)")
    abstract boolean DiscollectVideo(Long mid, String bv);

    @Query("select * from favorite where (mid = ?1) and (bv = ?2")
    abstract Pair<Long, String> findFavorite(Long mid, String bv);

    @Query("select * from favorite where (mid = ?1) and (bv = ?2")
    abstract Pair<Long, String> findCoin(Long mid, String bv);

    @Query("select * from favorite where (mid = ?1) and (bv = ?2")
    abstract Pair<Long, String> findLike(Long mid, String bv);
}

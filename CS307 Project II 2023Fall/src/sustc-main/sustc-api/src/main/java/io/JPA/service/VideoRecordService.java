package JPA.service;

import JPA.repository.VideoRecordRepository;
import io.sustc.dto.VideoRecord;
import javafx.util.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Service
public abstract class VideoRecordService {
    private final VideoRecordRepository VR;

    @Autowired
    public VideoRecordService(VideoRecordRepository VR) {
        this.VR = VR;
    }

    public long VideoAmount() {
        return VR.count();
    }
    @Query("select * from videos where bv = :bv")
    public abstract Optional<VideoRecord> findBybv(@Param("bv") String bv);

    @Query("delete from videos where (bv = ?1) and (owner_mid) = ?2")
    public abstract void deleteVideo(String bv, long owner_mid);

    @Query("insert into videos (bv, duration, owner_mid, description, public_time, title, commit_time, owner_name) values (?1,?2,?3,?4,?5,?6,?7,?8)")
    public abstract void saveVR(String bv, float duration, long owner_mid, String description, Timestamp public_time, String title, Timestamp commit_time, String owner_name);

    @Query("select * from videos where (owner_name like '%:keyword%') or (description like '%:keyword%') or (title like '%:keyword%')")
    public abstract Optional<List<VideoRecord>> findBykeyword(@Param("keyword") String keyword);

    @Query("select avg(time) from (select time from view_ where bv = :bv) z")
    public abstract Float ReturnAvgViewTime(@Param(":bv") String bv);

    @Query("insert into like_ (mid, bv) values (?1,?2)")
    public abstract void LikeVideo(Long mid, String bv);

    @Query("insert into coin (mid, bv) values (?1,?2)")
    public abstract void CoinVideo(Long mid, String bv);

    @Query("insert into favorite (mid, bv) values (?1,?2)")
    public abstract void CollectVideo(Long mid, String bv);

    @Query("delete from favorite where (mid = ?1) and (bv = ?2)")
    public abstract void DiscollectVideo(Long mid, String bv);

    @Query("delete from like_ where (mid = ?1) and (bv = ?2)")
    public abstract void DislikeVideo(Long mid, String bv);

    @Query("select * from favorite where (mid = ?1) and (bv = ?2")
    public abstract Optional<Pair<Long, String>> findFavorite(Long mid, String bv);

    @Query("select * from favorite where (mid = ?1) and (bv = ?2")
    public abstract Optional<Pair<Long, String>> findCoin(Long mid, String bv);

    @Query("select * from favorite where (mid = ?1) and (bv = ?2")
    public abstract Optional<Pair<Long, String>> findLike(Long mid, String bv);

    @Query("select * from videos where (owner_mid = ?1) and (title = ?2)")
    public abstract Optional<VideoRecord> findRepeat(long owner_mid, String title);
}

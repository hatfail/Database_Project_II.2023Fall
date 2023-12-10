package JPA.service;

import JPA.repository.UserRecordRepository;
import io.sustc.dto.UserRecord;
import javafx.util.Pair;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

@Service
public abstract class UserRecordService {
    private final UserRecordRepository UR;
    public UserRecordService (UserRecordRepository UR) {
        this.UR = UR;
    }

    public UserRecord save(UserRecord ur) {
        return UR.save(ur);
    }

    public UserRecord fingById(Long mid) {
        return UR.findById(mid).orElse(null);
    }

    @Query("select * from users where qq = :qq")
    public abstract UserRecord findByqq(@Param("qq") String qq);

    @Query("select * from users where wechat = :wechat")
    public abstract UserRecord findBywechat(@Param("wechat") String wechat);

    @Query("insert into followers (follower,mid) values (?1,?2)")
    public abstract void Following(Long mid,Long followee);

    @Query("delete from followers where (follower = ?1) and (mid = ?2)")
    public abstract void DisFollowing(Long mid,Long followee);

    @Query("select follower, mid from followers where (follower = ?1) and (mid = ?2)")
    public abstract Pair<Long, Long> FindFollowing(Long mid, Long followee);

}

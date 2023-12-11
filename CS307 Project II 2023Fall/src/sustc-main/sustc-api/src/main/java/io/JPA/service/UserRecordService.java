package JPA.service;

import JPA.repository.UserRecordRepository;
import io.sustc.dto.UserRecord;
import javafx.util.Pair;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public abstract class UserRecordService {
    private final UserRecordRepository UR;

    public UserRecordService(UserRecordRepository UR) {
        this.UR = UR;
    }

    @Query("insert into users (mid, name, sex, birthday, level, sign, coin, identity, password, qq, wechat) values (?1,?2,?3,?4,?5,?6,?7,?8,?9,?10,?11)")
    public abstract void saveUR(long mid, String name, String sex, String bir, short level, String sign, long coin, UserRecord.Identity id, String pas, String qq, String wechat);

    public Optional<UserRecord> findById(Long mid) {
        return UR.findById(mid);
    }

    public long GetTotalUsers() {
        return UR.count();
    }

    @Query("delete from users where mid = ?1")
    public abstract void UserDelete(long mid);

    @Query("select * from users where qq = :qq")
    public abstract Optional<UserRecord> findByqq(@Param("qq") String qq);

    @Query("select * from users where name = :name")
    public abstract Optional<UserRecord> findByname(@Param("name") String name);

    @Query("select * from users where wechat = :wechat")
    public abstract Optional<UserRecord> findBywechat(@Param("wechat") String wechat);

    @Query("insert into followers (follower,mid) values (?1,?2)")
    public abstract void Following(long mid, long followee);

    @Query("delete from followers where (follower = ?1) and (mid = ?2)")
    public abstract void DisFollowing(long mid, long followee);

    @Query("select follower, mid from followers where (follower = ?1) and (mid = ?2)")
    public abstract Optional<Pair<Long, Long>> FindFollowing(long mid, long followee);

    @Query("select follower from followers where follower = ?1")
    public abstract Optional<long[]> Getfollowee(Long follower);

    @Query("select follower from followers where mid = ?1")
    public abstract Optional<long[]> Getfollower(Long follower);

    @Query("select bv from like_ where mid = ?1")
    public abstract Optional<String[]> GetLike(Long mid);

    @Query("select bv from favorite where mid = ?1")
    public abstract Optional<String[]> GetCollect(Long mid);

    @Query("select bv from videos where owner_mid = ?1")
    public abstract Optional<String[]> GetPost(Long mid);

    @Query("select bv from view where mid = ?1")
    public abstract Optional<String[]> GetWatch(Long mid);
}

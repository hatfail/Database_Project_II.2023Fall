package JPA.service;

import JPA.repository.UserRecordRepository;
import io.sustc.dto.UserRecord;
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

}

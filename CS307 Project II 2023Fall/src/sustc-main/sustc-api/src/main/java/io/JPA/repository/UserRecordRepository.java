package JPA.repository;

import io.sustc.dto.UserRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public abstract class UserRecordRepository implements JpaRepository<UserRecord, Long> {
}

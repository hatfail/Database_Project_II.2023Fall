package JPA.repository;

import io.sustc.dto.DanmuRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public abstract class DanmuRecordRepository implements JpaRepository<DanmuRecord, Long> {
}

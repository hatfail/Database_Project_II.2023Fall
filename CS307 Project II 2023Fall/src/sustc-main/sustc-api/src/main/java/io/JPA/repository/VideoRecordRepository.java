package JPA.repository;

import io.sustc.dto.VideoRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public abstract class VideoRecordRepository implements JpaRepository<VideoRecord, Long> {
}

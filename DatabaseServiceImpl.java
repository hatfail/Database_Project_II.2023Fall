package io.sustc.service.impl;

import io.sustc.dto.DanmuRecord;
import io.sustc.dto.UserRecord;
import io.sustc.dto.VideoRecord;
import io.sustc.service.DatabaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/**
 * It's important to mark your implementation class with {@link Service} annotation.
 * As long as the class is annotated and implements the corresponding interface, you can place it under any package.
 */
@Service
@Slf4j
public class DatabaseServiceImpl implements DatabaseService {

    /**
     * Getting a {@link DataSource} instance from the framework, whose connections are managed by HikariCP.
     * <p>
     * Marking a field with {@link Autowired} annotation enables our framework to automatically
     * provide you a well-configured instance of {@link DataSource}.
     * Learn more: <a href="https://www.baeldung.com/spring-dependency-injection">Dependency Injection</a>
     */
    @Autowired
    private DataSource dataSource;

    @Override
    public List<Integer> getGroupMembers() {
        return Arrays.asList(12210126, 12210116, 12210125);
    }

    @Override
    public void importData(
            List<DanmuRecord> danmuRecords,
            List<UserRecord> userRecords,
            List<VideoRecord> videoRecords
    ) {
        long i = 1;
        for (UserRecord ur : userRecords) {
            long mid = ur.getMid();
            try {
                UserServiceImpl.URS.saveUR(ur.getMid(), ur.getName(), ur.getSex(), ur.getBirthday(), ur.getLevel(), ur.getSign(), ur.getCoin(), ur.getIdentity(), ur.getPassword(), ur.getQq(), ur.getWechat());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            long[] following = ur.getFollowing();
            for (long follower : following) {
                try {
                    UserServiceImpl.URS.saveFollower(mid, follower);
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        for (VideoRecord vr : videoRecords) {
            String bv = vr.getBv();
            try {
                VideoServiceImpl.VRS.saveVR(vr.getBv(), vr.getDuration(), vr.getOwnerMid(), vr.getDescription(), vr.getPublicTime(), vr.getTitle(), vr.getReviewTime(), vr.getOwnerName());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            long[] coin = vr.getCoin();
            long[] like = vr.getLike();
            long[] favorite = vr.getFavorite();
            long len = vr.getViewerMids().length;
            for (long l : coin) {
                try {
                    VideoServiceImpl.VRS.saveCoin(bv, l);
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
            for (long l : like) {
                try {
                    VideoServiceImpl.VRS.saveLike(bv, l);
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
            for (long l : favorite) {
                try {
                    VideoServiceImpl.VRS.saveFavorite(bv, l);
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
            for (int ii = 0; ii < len; ii++) {
                try {
                    VideoServiceImpl.VRS.saveView(bv, vr.getViewerMids()[ii], vr.getViewTime()[ii]);
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
            for (DanmuRecord DR : danmuRecords) {
                try {
                    DanmuServiceImpl.DRS.saves(DR.getBv(), DR.getMid(), DR.getTime(), DR.getPostTime(), DR.getContent(), i);
                    i++;
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                long[] likeby = DR.getLikedBy();
                for (long mid : likeby) {
                    try {
                        DanmuServiceImpl.DRS.saveLike(mid, i);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        }
    }

    /*
     * The following code is just a quick example of using jdbc datasource.
     * Practically, the code interacts with database is usually written in a DAO layer.
     *
     * Reference: [Data Access Object pattern](https://www.baeldung.com/java-dao-pattern)
     */

    @Override
    public void truncate() {
        // You can use the default truncate script provided by us in most cases,
        // but if it doesn't work properly, you may need to modify it.

        String sql = "DO $$\n" +
                "DECLARE\n" +
                "    tables CURSOR FOR\n" +
                "        SELECT tablename\n" +
                "        FROM pg_tables\n" +
                "        WHERE schemaname = 'public';\n" +
                "BEGIN\n" +
                "    FOR t IN tables\n" +
                "    LOOP\n" +
                "        EXECUTE 'TRUNCATE TABLE ' || QUOTE_IDENT(t.tablename) || ' CASCADE;';\n" +
                "    END LOOP;\n" +
                "END $$;\n";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Integer sum(int a, int b) {
        String sql = "SELECT ?+?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, a);
            stmt.setInt(2, b);
            log.info("SQL: {}", stmt);

            ResultSet rs = stmt.executeQuery();
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

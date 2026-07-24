package io.sustc.service.impl;

import io.sustc.dto.DanmuRecord;
import io.sustc.dto.UserRecord;
import io.sustc.dto.VideoRecord;
import io.sustc.service.DatabaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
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
@Component
public class DatabaseServiceImpl implements DatabaseService {
    @Autowired
    private DataSource dataSource;
    private Connection connection;

    @PostConstruct
    public void initialize() {
        try {
            connection = dataSource.getConnection();
            connection.setAutoCommit(false);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

//    @Autowired
//    public DatabaseServiceImpl(DatabaseConfig DBC) throws SQLException {
//        this.connection = DBC.dataSource().getConnection();
//    }
    public void DisableKey() throws SQLException {
        String[] query = {"ALTER TABLE followers DISABLE TRIGGER ALL",
                "ALTER TABLE videos DISABLE TRIGGER ALL" ,
                "ALTER TABLE like_ DISABLE TRIGGER ALL" ,
                "ALTER TABLE coin DISABLE TRIGGER ALL" ,
                "ALTER TABLE favorite DISABLE TRIGGER ALL" ,
                "ALTER TABLE view_ DISABLE TRIGGER ALL" ,
                "ALTER TABLE danmu DISABLE TRIGGER ALL" ,
                "ALTER TABLE like_danmu DISABLE TRIGGER ALL"};
        for (int i = 0; i < query.length; i++) {
            PreparedStatement statement = connection.prepareStatement(query[i]);
            statement.executeUpdate();
            statement.close();
        }
    }
    public void EnableKey() throws SQLException {
        String[] query = {"ALTER TABLE followers ENABLE TRIGGER ALL" ,
                "ALTER TABLE videos ENABLE TRIGGER ALL" ,
                "ALTER TABLE like_ ENABLE TRIGGER ALL" ,
                "ALTER TABLE coin ENABLE TRIGGER ALL" ,
                "ALTER TABLE favorite ENABLE TRIGGER ALL" ,
                "ALTER TABLE view_ ENABLE TRIGGER ALL" ,
                "ALTER TABLE danmu ENABLE TRIGGER ALL" ,
                "ALTER TABLE like_danmu ENABLE TRIGGER ALL"};
        for (int i = 0; i < query.length; i++) {
            PreparedStatement statement = connection.prepareStatement(query[i]);
            statement.executeUpdate();
            statement.close();
        }
    }

    /**
     * Getting a {@link DataSource} instance from the framework, whose connections are managed by HikariCP.
     * <p>
     * Marking a field with {@link Autowired} annotation enables our framework to automatically
     * provide you a well-configured instance of {@link DataSource}.
     * Learn more: <a href="https://www.baeldung.com/spring-dependency-injection">Dependency Injection</a>
     */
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
        long danmuId = 1;
        try {
            DisableKey();
            connection.commit();

            for (UserRecord ur : userRecords) {
                UserServiceImpl.URS.saveUR(ur.getMid(), ur.getName(), ur.getSex(), ur.getLevel(), ur.getSign(), ur.getCoin(), ur.getIdentity(), ur.getPassword(), ur.getQq(), ur.getWechat());
            }

            for (VideoRecord vrx : videoRecords) {
                VideoServiceImpl.VRS.saveVR(vrx.getBv(), vrx.getDuration(), vrx.getOwnerMid(), vrx.getDescription(), vrx.getPublicTime(), vrx.getTitle(), vrx.getReviewTime(), vrx.getOwnerName());
            }

            for (DanmuRecord DR : danmuRecords) {
                long currentDanmuId = danmuId++;
                DanmuServiceImpl.DRS.saves(DR.getBv(), DR.getMid(), DR.getTime(), DR.getPostTime(), DR.getContent(), currentDanmuId);
                if (DR.getLikedBy() != null) {
                    for (long mid : DR.getLikedBy()) {
                        DanmuServiceImpl.DRS.saveLike(mid, currentDanmuId);
                    }
                }
            }

            for (UserRecord ur : userRecords) {
                long mid = ur.getMid();
                if (ur.getFollowing() != null) {
                    for (long follower : ur.getFollowing()) {
                        UserServiceImpl.URS.saveFollower(mid, follower);
                    }
                }
            }

            for (VideoRecord vr : videoRecords) {
                String bv = vr.getBv();
                if (vr.getCoin() != null) {
                    for (long l : vr.getCoin()) {
                        VideoServiceImpl.VRS.saveCoin(bv, l);
                    }
                }
            }

            for (VideoRecord vr : videoRecords) {
                String bv = vr.getBv();
                if (vr.getLike() != null) {
                    for (long l : vr.getLike()) {
                        VideoServiceImpl.VRS.saveLike(bv, l);
                    }
                }
            }

            for (VideoRecord vr : videoRecords) {
                String bv = vr.getBv();
                if (vr.getFavorite() != null) {
                    for (long l : vr.getFavorite()) {
                        VideoServiceImpl.VRS.saveFavorite(bv, l);
                    }
                }
            }

            for (VideoRecord vr : videoRecords) {
                String bv = vr.getBv();
                if (vr.getViewerMids() != null && vr.getViewTime() != null) {
                    int len = Math.min(vr.getViewerMids().length, vr.getViewTime().length);
                    for (int ii = 0; ii < len; ii++) {
                        VideoServiceImpl.VRS.saveView(bv, vr.getViewerMids()[ii], vr.getViewTime()[ii]);
                    }
                }
            }
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
            throw new RuntimeException(e);
        } finally {
            try {
                EnableKey();
                connection.commit();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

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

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
            // 处理异常，比如记录日志或抛出自定义异常
            e.printStackTrace();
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
        for (int i = 0; i < 8; i++) {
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
        for (int i = 0; i < 8; i++) {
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
        long start = System.currentTimeMillis();
        try {
            DisableKey();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        long i =1;
        for (UserRecord ur : userRecords) {
            try {
                UserServiceImpl.URS.saveUR(ur.getMid(), ur.getName(), ur.getSex(), ur.getLevel(), ur.getSign(), ur.getCoin(), ur.getIdentity(), ur.getPassword(), ur.getQq(), ur.getWechat());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        for (VideoRecord vrx : videoRecords) {
            try {
                VideoServiceImpl.VRS.saveVR(vrx.getBv(), vrx.getDuration(), vrx.getOwnerMid(), vrx.getDescription(), vrx.getPublicTime(), vrx.getTitle(), vrx.getReviewTime(), vrx.getOwnerName());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            for (DanmuRecord DR : danmuRecords) {
                try {
                    DanmuServiceImpl.DRS.saves(DR.getBv(), DR.getMid(), DR.getTime(), DR.getPostTime(), DR.getContent(), i);
                    i++;
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                for (long mid : DR.getLikedBy()) {
                    try {
                        DanmuServiceImpl.DRS.saveLike(mid, i);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        }
        Thread x1=new Thread(()->{
            for (UserRecord ur : userRecords) {
                long mid = ur.getMid();
                for (long follower : ur.getFollowing()) {
                    try {
                        UserServiceImpl.URS.saveFollower(mid, follower);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });

        Thread x3=new Thread(()->{
            for (VideoRecord vr : videoRecords) {
                String bv = vr.getBv();
                for (long l : vr.getCoin()) {
                    try {
                        VideoServiceImpl.VRS.saveCoin(bv, l);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });
//        x3.start();
        Thread x4=new Thread(()->{
            for (VideoRecord vr : videoRecords) {
                String bv = vr.getBv();
                for (long l : vr.getLike()) {
                    try {
                        VideoServiceImpl.VRS.saveLike(bv, l);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });
//        x4.start();
        Thread x5=new Thread(()->{
            for (VideoRecord vr : videoRecords) {
                String bv = vr.getBv();
                for (long l : vr.getFavorite()) {
                    try {
                        VideoServiceImpl.VRS.saveFavorite(bv, l);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });
//        x5.start();
        Thread x6=new Thread(()->{
            for (VideoRecord vr : videoRecords) {
                String bv = vr.getBv();
                for (int ii = 0; ii < vr.getViewerMids().length; ii++) {
                    try {
                        VideoServiceImpl.VRS.saveView(bv, vr.getViewerMids()[ii], vr.getViewTime()[ii]);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });

        try{
            x1.start();
            x3.start();
            x4.start();
            x5.start();
            x6.start();

            x1.join();
            x3.join();
            x4.join();
            x5.join();
            x6.join();
        }catch(InterruptedException e){
            e.printStackTrace();
        }
        long end = System.currentTimeMillis();
        long timeduration = end - start;
        long ms = timeduration % 1000;
        timeduration /= 1000;
        long hour = timeduration / 3600, min = timeduration % 3600 / 60, sec = timeduration % 60;
        String s = "Insert into Table Favorite uses " + hour + " hour" + min + " min" + sec + " sec" + ms + "ms";
        System.out.println(s);
        try {
            EnableKey();
        } catch (SQLException e) {
            throw new RuntimeException(e);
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

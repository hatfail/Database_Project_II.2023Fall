package io.sustc.Recordservice;

import io.sustc.dto.UserRecord;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.*;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
@Component
@Configuration
@Service
@Slf4j
public abstract class UserRecordService {
    @Autowired
    private DataSource dataSource;

    @Data
    @Builder
    public static class recommendvideo {
        long common_view;
        Timestamp public_time;
        short level;
        String bv;
    }

    public void saveUR(long mid, String name, String sex, short level, String sign, long coin,
                       UserRecord.Identity id, String pas, String qq, String wechat) throws SQLException, SQLException {
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement statement = connection.prepareStatement("insert into users (mid, name, sex," +
                    " level, sign, coin," +
                    " identity, password," +
                    " qq ,wechat)" +
                    " values (?, ?, ?, ?, ?, ?, ?, ? ,?, ?)");
            statement.setLong(1, mid);
            statement.setString(2, name);
            statement.setString(3, sex);
            statement.setShort(4, level);
            statement.setString(5, sign);
            statement.setLong(6, coin);
            statement.setString(7, id.toString());
            statement.setString(8, pas);
            statement.setString(9, qq);
            statement.setString(10, wechat);
            int rowsInserted = 0;
            try {
                statement.executeUpdate();
            } finally {

            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void saveFollower(long mid, long followee) throws SQLException {
        String query = "INSERT INTO followers (mid,follower) VALUES (?,?)";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setLong(1, mid);
                preparedStatement.setLong(2, followee);
                int rowsAffected = preparedStatement.executeUpdate();
                if (rowsAffected == 0) {
                    throw new SQLException("Failed to save Follower.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<UserRecord> findById(long mid) throws SQLException {
//        System.out.println("0-------------------");
//        if (dataSource == null) System.out.println("-2------------------");
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement("select * from users where mid=?;")) {
                preparedStatement.setLong(1, mid);
                ResultSet resultSet = null;
//                System.out.println("1-------------------------");
                try {
                    resultSet = preparedStatement.executeQuery();
                    if (resultSet.next()) {
//                        System.out.println("2-------------------------------");
                        UserRecord userRecord = new UserRecord();
                        userRecord.setMid(resultSet.getLong("mid"));
                        userRecord.setName(resultSet.getString("name"));
                        userRecord.setSex(resultSet.getString("sex"));
                        userRecord.setBirthday(resultSet.getString("birthday"));
                        userRecord.setLevel(resultSet.getByte("level"));
                        userRecord.setSign(resultSet.getString("sign"));
                        userRecord.setPassword(resultSet.getString("password"));
                        userRecord.setQq(resultSet.getString("qq"));
                        userRecord.setWechat(resultSet.getString("wechat"));
                        if (resultSet.getString("identity").equals("USER"))
                            userRecord.setIdentity(UserRecord.Identity.USER);
                        else userRecord.setIdentity(UserRecord.Identity.SUPERUSER);
                        userRecord.setCoin(resultSet.getInt("coin"));
                        return Optional.ofNullable(userRecord);
                    }
//                  else System.out.println("3-------------------------");
                } finally {
                    if (resultSet != null) {
                        try {
                            resultSet.close();
                        } catch (SQLException ex) {
                            System.out.println(ex.getMessage());
                        }
                    }
                    if (preparedStatement != null) {
                        try {
                            preparedStatement.close();
                        } catch (SQLException ex) {
                            System.out.println(ex.getMessage());
                        }
                    }
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void UserDelete(long mid) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement statement = connection.prepareStatement("DELETE FROM users WHERE mid = ?");
            statement.setLong(1, mid);
            int rowsDeleted = 0;
            try {
                rowsDeleted = statement.executeUpdate();
            } finally {
                if (statement != null) {
                    try {
                        statement.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<UserRecord> findByqq(String qq) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("select * from users where qq=?");
            preparedStatement.setString(1, qq);
            ResultSet resultSet = null;
            try {
                resultSet = preparedStatement.executeQuery();
                if (resultSet.next()) {
                    UserRecord userRecord = new UserRecord();
                    userRecord.setMid(resultSet.getLong("mid"));
                    userRecord.setName(resultSet.getString("name"));
                    userRecord.setSex(resultSet.getString("sex"));
                    userRecord.setBirthday(resultSet.getString("birthday"));
                    userRecord.setLevel(resultSet.getByte("level"));
                    userRecord.setSign(resultSet.getString("sign"));
                    userRecord.setPassword(resultSet.getString("password"));
                    userRecord.setQq(resultSet.getString("qq"));
                    userRecord.setWechat(resultSet.getString("wechat"));
                    if (resultSet.getString("identity").equals("USER"))
                        userRecord.setIdentity(UserRecord.Identity.USER);
                    else userRecord.setIdentity(UserRecord.Identity.SUPERUSER);
                    userRecord.setCoin(resultSet.getInt("coin"));
                    return Optional.of(userRecord);
                }
            } finally {
                if (resultSet != null) {
                    try {
                        resultSet.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
                if (preparedStatement != null) {
                    try {
                        preparedStatement.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<UserRecord> findByname(String name) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("select * from users where name=?");
            preparedStatement.setString(1, name);
            ResultSet resultSet = null;
            try {
                resultSet = preparedStatement.executeQuery();
                if (resultSet.next()) {
                    UserRecord userRecord = new UserRecord();
                    userRecord.setMid(resultSet.getLong("mid"));
                    userRecord.setName(resultSet.getString("name"));
                    userRecord.setSex(resultSet.getString("sex"));
                    userRecord.setBirthday(resultSet.getString("birthday"));
                    userRecord.setLevel(resultSet.getByte("level"));
                    userRecord.setSign(resultSet.getString("sign"));
                    userRecord.setPassword(resultSet.getString("password"));
                    userRecord.setQq(resultSet.getString("qq"));
                    userRecord.setWechat(resultSet.getString("wechat"));
                    if (resultSet.getString("identity").equals("USER"))
                        userRecord.setIdentity(UserRecord.Identity.USER);
                    else userRecord.setIdentity(UserRecord.Identity.SUPERUSER);
                    userRecord.setCoin(resultSet.getInt("coin"));
                    return Optional.of(userRecord);
                }
            } finally {
                if (resultSet != null) {
                    try {
                        resultSet.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
                if (preparedStatement != null) {
                    try {
                        preparedStatement.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<UserRecord> findBywechat(String wechat) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("select * from users where wechat = ?");
            preparedStatement.setString(1, wechat);
            ResultSet resultSet = null;
            try {
                resultSet = preparedStatement.executeQuery();
                if (resultSet.next()) {
                    UserRecord userRecord = new UserRecord();
                    userRecord.setMid(resultSet.getLong("mid"));
                    userRecord.setName(resultSet.getString("name"));
                    userRecord.setSex(resultSet.getString("sex"));
                    userRecord.setBirthday(resultSet.getString("birthday"));
                    userRecord.setLevel(resultSet.getByte("level"));
                    userRecord.setSign(resultSet.getString("sign"));
                    userRecord.setPassword(resultSet.getString("password"));
                    userRecord.setQq(resultSet.getString("qq"));
                    userRecord.setWechat(resultSet.getString("wechat"));
                    if (resultSet.getString("identity").equals("USER"))
                        userRecord.setIdentity(UserRecord.Identity.USER);
                    else userRecord.setIdentity(UserRecord.Identity.SUPERUSER);
                    userRecord.setCoin(resultSet.getInt("coin"));
                    return Optional.ofNullable(userRecord);
                }
            } finally {
                if (resultSet != null) {
                    try {
                        resultSet.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
                if (preparedStatement != null) {
                    try {
                        preparedStatement.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void Following(long mid, long followee) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement statement = connection.prepareStatement("insert into followers (follower,mid) values (?,?)");
            statement.setLong(1, mid);
            statement.setLong(2, followee);
            int rowsInserted = 0;
            try {
                rowsInserted = statement.executeUpdate();
            } finally {
                if (statement != null) {
                    try {
                        statement.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void DisFollowing(long mid, long followee) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement statement = connection.prepareStatement("delete from followers where follower=? and mid=?");
            statement.setLong(1, mid);
            statement.setLong(2, followee);
            int rowsDeleted = 0;
            try {
                rowsDeleted = statement.executeUpdate();
            } finally {
                if (statement != null) {
                    try {
                        statement.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<SimpleEntry<Long, Long>> FindFollowing(long mid, long followee) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("select follower,mid from followers where follower=? and mid=?");
            preparedStatement.setLong(1, mid);
            preparedStatement.setLong(2, followee);
            ResultSet resultSet = null;
            try {
                resultSet = preparedStatement.executeQuery();
                if (resultSet.next()) {
                    long f, m;
                    f = resultSet.getLong("follower");
                    m = resultSet.getLong("mid");
                    SimpleEntry<Long, Long> pair = new SimpleEntry<>(f, m);
                    return Optional.ofNullable(pair);
                }
            } finally {
                if (resultSet != null) {
                    try {
                        resultSet.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
                if (preparedStatement != null) {
                    try {
                        preparedStatement.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<long[]> Getfollowee(long follower) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("select follower from followers where mid=?");
            preparedStatement.setLong(1, follower);
            ResultSet resultSet = null;
            try {
                resultSet = preparedStatement.executeQuery();
                List<Long> followeeList = new ArrayList<>();
                while (resultSet.next()) {
                    followeeList.add(resultSet.getLong("follower"));
                }
                long[] followees = new long[followeeList.size()];
                for (int i = 0; i < followees.length; i++) {
                    followees[i] = followeeList.get(i);
                }
                return Optional.of(followees);
            } finally {
                if (resultSet != null) {
                    try {
                        resultSet.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
                if (preparedStatement != null) {
                    try {
                        preparedStatement.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<long[]> Getfollower(long follower) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("select mid from followers where follower=?");
            preparedStatement.setLong(1, follower);
            ResultSet resultSet = null;
            try {
                resultSet = preparedStatement.executeQuery();
                List<Long> followerList = new ArrayList<>();
                while (resultSet.next()) {
                    followerList.add(resultSet.getLong("mid"));
                }
                long[] followers = new long[followerList.size()];
                for (int i = 0; i < followers.length; i++) {
                    followers[i] = followerList.get(i);
                }
                return Optional.of(followers);
            } finally {
                if (resultSet != null) {
                    try {
                        resultSet.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
                if (preparedStatement != null) {
                    try {
                        preparedStatement.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<String[]> GetLike(long mid) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("select bv from like_ where mid = ?");
            preparedStatement.setLong(1, mid);
            ResultSet resultSet = null;
            try {
                resultSet = preparedStatement.executeQuery();
                List<String> likeList = new ArrayList<>();
                while (resultSet.next()) {
                    likeList.add(resultSet.getString("bv"));
                }
                String[] likes = new String[likeList.size()];
                likes = likeList.toArray(likes);
                return Optional.of(likes);
            } finally {
                if (resultSet != null) {
                    try {
                        resultSet.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
                if (preparedStatement != null) {
                    try {
                        preparedStatement.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<String[]> GetCollect(long mid) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement("select bv from favorite where mid=?");
            preparedStatement.setLong(1, mid);
            ResultSet resultSet = null;
            try {
                resultSet = preparedStatement.executeQuery();
                List<String> collectList = new ArrayList<>();
                while (resultSet.next()) {
                    collectList.add(resultSet.getString("bv"));
                }
                String[] collects = new String[collectList.size()];
                collects = collectList.toArray(collects);
                return Optional.of(collects);
            } finally {
                if (resultSet != null) {
                    try {
                        resultSet.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
                if (preparedStatement != null) {
                    try {
                        preparedStatement.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<String[]> GetPost(long mid) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement prepareStatement = connection.prepareStatement("select bv from videos where owner_mid=?");
            prepareStatement.setLong(1, mid);
            ResultSet resultSet = null;
            try {
                resultSet = prepareStatement.executeQuery();
                List<String> postList = new ArrayList<>();
                while (resultSet.next()) {
                    postList.add(resultSet.getString("bv"));
                }
                String[] posts = new String[postList.size()];
                posts = postList.toArray(posts);
                return Optional.of(posts);
            } finally {
                if (resultSet != null) {
                    try {
                        resultSet.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
                if (prepareStatement != null) {
                    try {
                        prepareStatement.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<String[]> GetWatch(long mid) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement prepareStatement = connection.prepareStatement("select bv from view_ where mid=?");
            prepareStatement.setLong(1, mid);
            ResultSet resultSet = null;
            try {
                resultSet = prepareStatement.executeQuery();
                List<String> watchList = new ArrayList<>();
                while (resultSet.next()) {
                    watchList.add(resultSet.getString("bv"));
                }
                String[] watches = new String[watchList.size()];
                watches = watchList.toArray(watches);
                return Optional.of(watches);
            } finally {
                if (resultSet != null) {
                    try {
                        resultSet.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
                if (prepareStatement != null) {
                    try {
                        prepareStatement.close();
                    } catch (SQLException ex) {
                        System.out.println(ex.getMessage());
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public void DeleteFollowing(long mid) throws SQLException {
        String query = "DELETE FROM followers WHERE mid = ? OR follower = ?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setLong(1, mid);
                preparedStatement.setLong(2, mid);
                int rowsDeleted = 0;
                try {
                    rowsDeleted = preparedStatement.executeUpdate();
                } finally {
                    if (preparedStatement != null) {
                        try {
                            preparedStatement.close();
                        } catch (SQLException ex) {
                            System.out.println(ex.getMessage());
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void DeleteLike(long mid) throws SQLException {
        String query = "DELETE FROM like_ WHERE mid = ?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setLong(1, mid);
                int rowsDeleted = 0;
                try {
                    rowsDeleted = preparedStatement.executeUpdate();
                } finally {
                    if (preparedStatement != null) {
                        try {
                            preparedStatement.close();
                        } catch (SQLException ex) {
                            System.out.println(ex.getMessage());
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void Deletefavorite(long mid) throws SQLException {
        String query = "DELETE FROM favorite WHERE mid = ?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setLong(1, mid);
                int rowsDeleted = 0;
                try {
                    rowsDeleted = preparedStatement.executeUpdate();
                } finally {
                    if (preparedStatement != null) {
                        try {
                            preparedStatement.close();
                        } catch (SQLException ex) {
                            System.out.println(ex.getMessage());
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void DeleteCoin(long mid) throws SQLException {
        String query = "DELETE FROM coin WHERE mid = ?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setLong(1, mid);
                int rowsDeleted = 0;
                try {
                    rowsDeleted = preparedStatement.executeUpdate();
                } finally {
                    if (preparedStatement != null) {
                        try {
                            preparedStatement.close();
                        } catch (SQLException ex) {
                            System.out.println(ex.getMessage());
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void DeleteView(long mid) throws SQLException {
        String query = "DELETE FROM view_ WHERE mid = ?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setLong(1, mid);
                int rowsDeleted = 0;
                try {
                    rowsDeleted = preparedStatement.executeUpdate();
                } finally {
                    if (preparedStatement != null) {
                        try {
                            preparedStatement.close();
                        } catch (SQLException ex) {
                            System.out.println(ex.getMessage());
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<List<String>> FindBvByOwner(long mid) throws SQLException {
        String query = "SELECT bv FROM videos WHERE owner_mid = ?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setLong(1, mid);
                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    List<String> bvs = new ArrayList<>();
                    while (resultSet.next()) {
                        bvs.add(resultSet.getString(1));
                    }
                    return Optional.ofNullable(bvs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<List<recommendvideo>> GetRecommendVideoForUser(long mid) throws SQLException {
        String query = "SELECT viewrecord.BV, COUNT(*) AS common_view, u.level as owner_level, v.public_time\n" +
                "FROM (SELECT BV FROM ((SELECT mid, follower FROM followers WHERE mid = ? OR follower = ?) friends\n" +
                "INNER JOIN view_ vi ON (friends.mid = vi.mid OR friends.follower = vi.mid) AND vi.mid <> ?)) viewrecord\n" +
                "INNER JOIN videos v ON viewrecord.BV = v.BV\n" +
                "INNER JOIN users u ON u.mid = v.owner_mid\n" +
                "GROUP BY viewrecord.BV, u.level, v.public_time\n" +
                "ORDER BY common_view DESC, u.level DESC, v.public_time DESC";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setLong(1, mid);
                preparedStatement.setLong(2, mid);
                preparedStatement.setLong(3, mid);
                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    List<recommendvideo> ret = new ArrayList<>();
                    while (resultSet.next()) {
                        recommendvideo rec = new recommendvideo((long) 0, null, (short) 0, "");
                        rec.bv = resultSet.getString("bv");
                        rec.common_view = resultSet.getLong("common_view");
                        rec.level = resultSet.getShort("owner_level");
                        rec.public_time = resultSet.getTimestamp("public_time");
                        ret.add(rec);
                    }
                    return Optional.ofNullable(ret);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<List<List<Long>>> GetRecommendfriends(long mid) throws SQLException {
        String query = "SELECT u2.mid AS user_id, u2.level, COUNT(*) AS common_followings\n" +
                "FROM (SELECT f1.mid AS follow_id, f2.follower AS user_id from users u\n" +
                "INNER JOIN followers f1 ON (u.mid = f1.mid AND f1.follower = ?)\n" +
                "INNER JOIN followers f2 ON f1.mid = f2.mid\n" +
                "WHERE f2.follower NOT IN (SELECT mid FROM followers WHERE follower = ?) ) z\n" +
                "INNER JOIN users u2 ON z.user_id = u2.mid\n" +
                "WHERE user_id <> ?\n" +
                "GROUP BY u2.mid, u2.level\n" +
                "ORDER BY common_followings DESC, u2.level DESC, user_id ASC";
        try (Connection connection = dataSource.getConnection()) {
            List<List<Long>> ret = new ArrayList<>();
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setLong(1, mid);
                preparedStatement.setLong(2, mid);
                preparedStatement.setLong(3, mid);
                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    while (resultSet.next()) {
                        List<Long> record = new ArrayList<>();
                        record.add(resultSet.getLong(1));
                        record.add(resultSet.getLong(2));
                        record.add(resultSet.getLong(3));
                        ret.add(record);
                    }
                    return Optional.ofNullable(ret);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void CoinVideo(long mid) {
        String query = "UPDATE users SET coin = coin - 1 WHERE mid = ?";
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setLong(1,mid);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

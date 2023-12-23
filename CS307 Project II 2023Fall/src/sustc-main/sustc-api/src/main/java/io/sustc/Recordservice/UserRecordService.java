package io.sustc.Recordservice;

import io.sustc.dto.UserRecord;
import org.springframework.beans.factory.annotation.Autowired;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class UserRecordService {
    private final Connection connection;

    @Autowired
    public UserRecordService(DataSource dataSource) throws SQLException {
        this.connection = dataSource.getConnection();
    }

    public void saveUR(long mid, String name, String sex, String bir, short level, String sign, long coin,
                       UserRecord.Identity id, String pas, String qq, String wechat) throws SQLException, SQLException {
        PreparedStatement statement = connection.prepareStatement("insert into users (mid, name, sex," +
                " birthday, level, sign, coin," +
                " identity, password," +
                " qq ,wechat)" +
                " values (?, ?, ?, ?, ?, ?, ?, ?, ? ,?, ?)");
        statement.setLong(1, mid);
        statement.setString(2, name);
        statement.setString(3, sex);
        statement.setString(4, bir);
        statement.setShort(5, level);
        statement.setString(6, sign);
        statement.setLong(7, coin);
        statement.setString(8, id.toString());
        statement.setString(9, pas);
        statement.setString(10, qq);
        statement.setString(11, wechat);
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
    }

    public void saveFollower(long mid, long followee) throws SQLException {
        String query = "INSERT INTO followers (mid,follower) VALUES (?,?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setLong(1,mid);
            preparedStatement.setLong(2,followee);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Failed to save Follower.");
            }
        }

    }

    public Optional<UserRecord> findById(long mid) throws SQLException {
        try (PreparedStatement preparedStatement = connection.prepareStatement("select * from users where mid=?")) {
            preparedStatement.setLong(1, mid);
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
                    if (userRecord.getIdentity().equals("USER")) userRecord.setIdentity(UserRecord.Identity.USER);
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
        }
    }

    public long GetTotalUsers() throws SQLException {
        long totalUsers = 0;
        PreparedStatement preparedStatement = connection.prepareStatement("SELECT count(*) AS total_users FROM users");
        ResultSet resultSet = null;
        try {
            resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                totalUsers = resultSet.getLong("total_users");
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
        return totalUsers;
    }

    public void UserDelete(long mid) throws SQLException {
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
    }

    public Optional<UserRecord> findByqq(String qq) throws SQLException {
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
                if (userRecord.getIdentity().equals("USER")) userRecord.setIdentity(UserRecord.Identity.USER);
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
    }

    public Optional<UserRecord> findByname(String name) throws SQLException {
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
                if (userRecord.getIdentity().equals("USER")) userRecord.setIdentity(UserRecord.Identity.USER);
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
    }

    public Optional<UserRecord> findBywechat(String wechat) throws SQLException {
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
                if (userRecord.getIdentity().equals("USER")) userRecord.setIdentity(UserRecord.Identity.USER);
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
    }

    public void Following(long mid, long followee) throws SQLException {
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
    }

    public void DisFollowing(long mid, long followee) throws SQLException {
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
    }

    public Optional<SimpleEntry<Long, Long>> FindFollowing(long mid, long followee) throws SQLException {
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
                return Optional.of(pair);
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
    }

    public Optional<long[]> Getfollowee(long follower) throws SQLException {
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
    }

    public Optional<long[]> Getfollower(long follower) throws SQLException {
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
    }

    public Optional<List<Long>> GetfollowerList(long follower) throws SQLException {
        PreparedStatement preparedStatement = connection.prepareStatement("select mid from followers where follower=?");
        preparedStatement.setLong(1, follower);
        ResultSet resultSet = null;
        try {
            resultSet = preparedStatement.executeQuery();
            List<Long> followerList = new ArrayList<>();
            while (resultSet.next()) {
                followerList.add(resultSet.getLong("mid"));
            }
            return Optional.of(followerList);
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
    }

    public Optional<String[]> GetLike(long mid) throws SQLException {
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
    }

    public Optional<String[]> GetCollect(long mid) throws SQLException {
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
    }

    public Optional<String[]> GetPost(long mid) throws SQLException {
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
    }

    public Optional<String[]> GetWatch(long mid) throws SQLException {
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
    }

    public Optional<List<SimpleEntry<Long, Long>>> GetFriends(long mid) throws SQLException {
        String query = "SELECT * FROM followers WHERE mid = ? OR folloeer = ?";
        PreparedStatement preparedStatement = connection.prepareStatement(query);
        preparedStatement.setLong(1, mid);
        preparedStatement.setLong(2, mid);
        try (ResultSet resultSet = preparedStatement.executeQuery()) {
            List<SimpleEntry<Long, Long>> friends = new ArrayList<>();
            while (resultSet.next()) {
                long midd, followers;
                followers = resultSet.getLong(1);
                midd = resultSet.getLong(2);
                friends.add(new SimpleEntry<>(followers, midd));
            }
            return Optional.ofNullable(friends);
        } catch (SQLException e) {
            return null;
        }
    }

    public Optional<List<Long>> GetallUsers() throws SQLException {
        String query = "SELECT mid FROM users";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                List<Long> ret = new ArrayList<>();
                while (resultSet.next()) {
                    ret.add(resultSet.getLong(1));
                }
                return Optional.ofNullable(ret);
            }
        }
    }
}

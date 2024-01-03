package io.sustc.Recordservice;

import io.sustc.dto.VideoRecord;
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
public abstract class VideoRecordService {

    @Autowired
    private DataSource dataSource;

    public long VideoAmount() throws SQLException {
        String query = "SELECT COUNT(*) FROM videos";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(query);
                 ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getLong(1);
                } else {
                    throw new SQLException("Failed to retrieve video amount.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void saveLike(String bv, long mid) throws SQLException {
        String query = "INSERT INTO like_ (mid,bv) VALUES (?,?)";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setString(2, bv);
                preparedStatement.setLong(1, mid);
                int rowsAffected = preparedStatement.executeUpdate();
                if (rowsAffected == 0) {
                    throw new SQLException("Failed to save Like.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void saveFavorite(String bv, long mid) throws SQLException {
        String query = "INSERT INTO favorite (mid,bv) VALUES (?,?)";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setString(2, bv);
                preparedStatement.setLong(1, mid);
                int rowsAffected = preparedStatement.executeUpdate();
                if (rowsAffected == 0) {
                    throw new SQLException("Failed to save Favorite.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void saveCoin(String bv, long mid) throws SQLException {
        String query = "INSERT INTO coin (mid,bv) VALUES (?,?)";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setString(2, bv);
                preparedStatement.setLong(1, mid);
                int rowsAffected = preparedStatement.executeUpdate();
                if (rowsAffected == 0) {
                    throw new SQLException("Failed to save Coin.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void saveView(String bv, long mid, float time) throws SQLException {
        String query = "INSERT INTO view_ (mid,bv,time) VALUES (?,?,?)";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setString(2, bv);
                preparedStatement.setLong(1, mid);
                preparedStatement.setFloat(3, time);
                int rowsAffected = preparedStatement.executeUpdate();
                if (rowsAffected == 0) {
                    throw new SQLException("Failed to save View.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<VideoRecord> findBybv(String bv) throws SQLException {
        String query = "SELECT * FROM videos WHERE bv=?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(query)) {
                statement.setString(1, bv);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        VideoRecord videoRecord = new VideoRecord();
                        videoRecord.setOwnerMid(resultSet.getLong("owner_mid"));
                        videoRecord.setBv(resultSet.getString("bv"));
                        videoRecord.setTitle(resultSet.getString("title"));
                        videoRecord.setOwnerName(resultSet.getString("owner_name"));
                        videoRecord.setDescription(resultSet.getString("description"));
                        videoRecord.setDuration(resultSet.getFloat("duration"));
                        videoRecord.setCommitTime(resultSet.getTimestamp("commit_time"));
                        videoRecord.setPublicTime(resultSet.getTimestamp("public_time"));
                        videoRecord.setReviewTime(resultSet.getTimestamp("review_time"));
                        videoRecord.setReviewer(resultSet.getLong("reviewer"));
                        return Optional.of(videoRecord);
                    } else {
                        return Optional.empty();
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteVideo(String bv) throws SQLException {
        String query = "DELETE FROM videos WHERE bv=?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(query)) {
                statement.setString(1, bv);
                int rowsAffected = statement.executeUpdate();
                if (rowsAffected == 0) {
                    throw new SQLException("Failed to delete video.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void saveVR(String bv, float duration, long owner_mid, String description, Timestamp public_time, String title, Timestamp commit_time, String owner_name) throws SQLException {
        String query = "INSERT INTO videos(bv,duration,owner_mid,description,public_time,title,commit_time,owner_name) VALUES(?,?,?,?,?,?,?,?)";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(query)) {
                statement.setString(1, bv);
                statement.setFloat(2, duration);
                statement.setLong(3, owner_mid);
                statement.setString(4, description);
                statement.setTimestamp(5, public_time);
                statement.setString(6, title);
                statement.setTimestamp(7, commit_time);
                statement.setString(8, owner_name);
                int rowsAffected = statement.executeUpdate();
                if (rowsAffected == 0) {
                    throw new SQLException("Failed to save video.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Float ReturnAvgViewTime(String bv) throws SQLException {
        String query = "SELECT AVG(time) FROM view_ WHERE bv=?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setString(1, bv);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    if (resultSet.next()) {
                        return resultSet.getFloat(1);
                    } else {
                        return null;
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void likeVideo(Long mid, String bv) throws SQLException {
        String query = "INSERT INTO like_(mid,bv) VALUES(?,?)";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setLong(1, mid);
                preparedStatement.setString(2, bv);

                int rowsAffected = preparedStatement.executeUpdate();
                if (rowsAffected == 0) {
                    throw new SQLException("Failed to like video.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void coinVideo(Long mid, String bv) throws SQLException {
        String query = "INSERT INTO coin(mid,bv) VALUES(?,?)";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setLong(1, mid);
                preparedStatement.setString(2, bv);

                int rowsAffected = preparedStatement.executeUpdate();
                if (rowsAffected == 0) {
                    throw new SQLException("Failed to coin video.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void collectVideo(Long mid, String bv) throws SQLException {
        String query = "INSERT INTO favorite(mid,bv) VALUES(?,?)";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setLong(1, mid);
                preparedStatement.setString(2, bv);

                int rowsAffected = preparedStatement.executeUpdate();
                if (rowsAffected == 0) {
                    throw new SQLException("Failed to collect video.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void discollectVideo(Long mid, String bv) throws SQLException {
        String query = "DELETE FROM favorite WHERE mid=? AND bv=?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setLong(1, mid);
                preparedStatement.setString(2, bv);
                int rowsAffected = preparedStatement.executeUpdate();
                if (rowsAffected == 0) {
                    throw new SQLException("Failed to discollect video.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void dislikeVideo(Long mid, String bv) throws SQLException {
        String query = "DELETE FROM like_ WHERE mid=? AND bv=?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setLong(1, mid);
                preparedStatement.setString(2, bv);
                int rowsAffected = preparedStatement.executeUpdate();
                if (rowsAffected == 0) {
                    throw new SQLException("Failed to dislike video.");
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<SimpleEntry<Long, String>> findFavorite(Long mid, String bv) throws SQLException {
        String query = "SELECT * FROM favorite WHERE mid=? AND bv=?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setLong(1, mid);
                preparedStatement.setString(2, bv);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    if (resultSet.next()) {
                        SimpleEntry<Long, String> pair = new SimpleEntry<>(resultSet.getLong("mid"), resultSet.getString("bv"));
                        return Optional.of(pair);
                    } else {
                        return Optional.empty();
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<SimpleEntry<Long, String>> findCoin(Long mid, String bv) throws SQLException {
        String query = "SELECT * FROM coin WHERE mid=? AND bv=?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setLong(1, mid);
                preparedStatement.setString(2, bv);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    if (resultSet.next()) {
                        SimpleEntry<Long, String> pair = new SimpleEntry<>(resultSet.getLong("mid"), resultSet.getString("bv"));
                        return Optional.of(pair);
                    } else {
                        return Optional.empty();
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<SimpleEntry<Long, String>> findLike(Long mid, String bv) throws SQLException {
        String query = "SELECT * FROM like_ WHERE mid = ? AND bv = ?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatment = connection.prepareStatement(query)) {
                preparedStatment.setLong(1, mid);
                preparedStatment.setString(2, bv);

                try (ResultSet resultSet = preparedStatment.executeQuery()) {
                    if (resultSet.next()) {
                        SimpleEntry<Long, String> pair = new SimpleEntry<>(resultSet.getLong("mid"), resultSet.getString("bv"));
                        return Optional.of(pair);
                    } else {
                        return Optional.empty();
                    }
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<VideoRecord> findRepeat(long owner_mid, String title) throws SQLException {
        String query = "SELECT * FROM videos WHERE owner_mid=? AND title=?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(query)) {
                statement.setLong(1, owner_mid);
                statement.setString(2, title);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        VideoRecord videoRecord = new VideoRecord();
                        // Set values from result set to video record object
                        return Optional.of(videoRecord);
                    } else {
                        return Optional.empty();
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void UpdateVideoInfo(String title, String description, Timestamp public_time, Timestamp commit_time, String bv) throws SQLException {
        String query = "UPDATE videos SET title=?, description=?, public_time=?, review_time=NULL, commit_time = ? WHERE bv=?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement statement = connection.prepareStatement(query)) {
                statement.setString(1, title);
                statement.setString(2, description);
                statement.setTimestamp(3, public_time);
                statement.setTimestamp(4,commit_time);
                statement.setString(5, bv);
                int rowsAffected = statement.executeUpdate();
                if (rowsAffected == 0) {
                    throw new SQLException("Failed to update video information.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Long> GetTotalView(String bv) throws SQLException {
        String query = "SELECT COUNT(*) FROM view_ WHERE bv = ?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setString(1, bv);
                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    if (resultSet.next()) {
                        return Optional.of(resultSet.getLong(1));
                    } else {
                        return null;
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void ReviewVideo(Timestamp review_time, long reviewer_mid, String bv) throws SQLException {
        String query = "UPDATE videos SET commit_time=?, reviewer = ? WHERE bv=?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setTimestamp(1, review_time);
                preparedStatement.setLong(2, reviewer_mid);
                preparedStatement.setString(3, bv);
                int rowsAffected = preparedStatement.executeUpdate();
                if (rowsAffected == 0) {
                    throw new SQLException("Failed to review video.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<List<String>> GetAllVideos() throws SQLException {
        String query = "SELECT bv, title, description, owner_name FROM videos";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    List<List<String>> ret = new ArrayList<>();
                    while (resultSet.next()) {
                        List<String> LS = new ArrayList<>();
                        LS.add(resultSet.getString("bv"));
                        LS.add(resultSet.getString("title"));
                        LS.add(resultSet.getString("description"));
                        LS.add(resultSet.getString("owner_name"));
                        ret.add(LS);
                    }
                    return ret;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<List<SimpleEntry<String, Long>>> findRecommend(String bv) throws SQLException {
        String query = "SELECT bv, count(*) as cnt from view_ where EXISTS(SELECT * FROM (SELECT * FROM view_ WHERE bv = ? AND EXISTS(select * FROM users WHERE mid = view_.mid)) z where view_.mid = z.mid)\n" +
                "             AND bv <> ? group by bv order by cnt desc";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setString(1, bv);
                preparedStatement.setString(2, bv);
                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    List<SimpleEntry<String, Long>> ret = new ArrayList<>();
                    while (resultSet.next()) {
                        ret.add(new SimpleEntry<>(resultSet.getString(1), resultSet.getLong(2)));
                    }
                    return Optional.ofNullable(ret);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<List<SimpleEntry<String,List<Double>>>> FindGeneralRecommend() throws SQLException {
        String query = "SELECT v.bv AS bv, 1.0*l.count/vi.count AS l,\n" +
                "       1.0*c.count/vi.count AS c, 1.0*f.count/vi.count AS f,\n" +
                "       1.0*d.count/vi.count AS d , avg*1.0/duration as viewrate\n" +
                "FROM videos v\n" +
                "LEFT JOIN (\n" +
                "  SELECT bv, COUNT(*) AS count\n" +
                "  FROM like_\n" +
                "  GROUP BY bv\n" +
                ") l ON v.bv = l.bv\n" +
                "LEFT JOIN (\n" +
                "  SELECT bv, COUNT(*) AS count\n" +
                "  FROM coin\n" +
                "  GROUP BY bv\n" +
                ") c ON v.bv = c.bv\n" +
                "LEFT JOIN (\n" +
                "  SELECT bv, COUNT(*) AS count\n" +
                "  FROM favorite\n" +
                "  GROUP BY bv\n" +
                ") f ON v.bv = f.bv\n" +
                "LEFT JOIN (\n" +
                "  SELECT bv, COUNT(*) AS count\n" +
                "  FROM danmu\n" +
                "  GROUP BY bv\n" +
                ") d ON v.bv = d.bv\n" +
                "LEFT JOIN (\n" +
                "    SELECT bv, COUNT(*) AS count\n" +
                "    FROM view_\n" +
                "    GROUP BY bv\n" +
                ") vi on vi.bv = v.bv\n" +
                "LEFT JOIN (\n" +
                "    SELECT bv, AVG(time) as avg FROM view_\n" +
                "    GROUP BY bv\n" +
                ") AVGview on AVGview.BV = v.bv";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    List<SimpleEntry<String, List<Double>>> ret = new ArrayList<>();
                    while (resultSet.next()) {
                        List<Double> gen = new ArrayList<>();
                        String bv = new String();
                        bv = resultSet.getString(1);
                        gen.add(resultSet.getDouble(2));
                        gen.add(resultSet.getDouble(3));
                        gen.add(resultSet.getDouble(4));
                        gen.add(resultSet.getDouble(5));
                        gen.add(resultSet.getDouble(6));
                        ret.add(new SimpleEntry<>(bv, gen));
                    }
                    return Optional.ofNullable(ret);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void DeleteLike(String bv) throws SQLException {
        String query = "DELETE FROM like_ WHERE bv = ?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setString(1, bv);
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

    public void DeleteCoin(String bv) throws SQLException {
        String query = "DELETE FROM coin WHERE bv = ?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setString(1, bv);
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

    public void DeleteFavorite(String bv) throws SQLException {
        String query = "DELETE FROM favorite WHERE bv = ?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setString(1, bv);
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

    public void DeleteView(String bv) throws SQLException {
        String query = "DELETE FROM view_ WHERE bv = ?";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setString(1, bv);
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
}

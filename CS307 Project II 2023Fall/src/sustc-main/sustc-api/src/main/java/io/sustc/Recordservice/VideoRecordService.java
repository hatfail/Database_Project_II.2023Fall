package io.sustc.Recordservice;

import io.sustc.dto.VideoRecord;
import org.springframework.beans.factory.annotation.Autowired;

import javax.sql.DataSource;
import java.sql.*;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class VideoRecordService {
    private final Connection connection;

    @Autowired
    public VideoRecordService(DataSource dataSource) throws SQLException {
        this.connection = dataSource.getConnection();
    }

    public long VideoAmount() throws SQLException {
        String query = "SELECT COUNT(*) FROM videos";
        try (PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getLong(1);
            } else {
                throw new SQLException("Failed to retrieve video amount.");
            }
        }
    }

    public void saveLike(String bv,long mid) throws SQLException {
        String query = "INSERT INTO like_ (mid,bv) VALUES (?,?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(2,bv);
            preparedStatement.setLong(1,mid);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Failed to save Like.");
            }
        }
    }

    public void saveFavorite(String bv,long mid) throws SQLException {
        String query = "INSERT INTO favorite (mid,bv) VALUES (?,?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(2,bv);
            preparedStatement.setLong(1,mid);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Failed to save Favorite.");
            }
        }
    }

    public void saveCoin(String bv,long mid) throws SQLException {
        String query = "INSERT INTO coin (mid,bv) VALUES (?,?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(2,bv);
            preparedStatement.setLong(1,mid);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Failed to save Coin.");
            }
        }
    }

    public void saveView(String bv,long mid, float time) throws SQLException {
        String query = "INSERT INTO view_ (mid,bv,time) VALUES (?,?,?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(2,bv);
            preparedStatement.setLong(1,mid);
            preparedStatement.setFloat(3,time);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Failed to save View.");
            }
        }
    }

    public Optional<VideoRecord> findBybv(String bv) throws SQLException {
        String query = "SELECT * FROM videos WHERE bv=?";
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
    }

    public void deleteVideo(String bv, long owner_mid) throws SQLException {
        String query = "DELETE FROM videos WHERE bv=? AND owner_mid=?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, bv);
            statement.setLong(2, owner_mid);
            int rowsAffected = statement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Failed to delete video.");
            }
        }
    }

    public void saveVR(String bv, float duration, long owner_mid, String description, Timestamp public_time, String title, Timestamp commit_time, String owner_name) throws SQLException {
        String query = "INSERT INTO videos(bv,duration,owner_mid,description,public_time,title,commit_time,owner_name) VALUES(?,?,?,?,?,?,?,?)";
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
    }

    public Optional<List<VideoRecord>> findByKeyword(String keyword) throws SQLException {
        String query = "SELECT * FROM videos WHERE owner_name LIKE ? OR description LIKE ? OR title LIKE ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, "%" + keyword + "%");
            preparedStatement.setString(2, "%" + keyword + "%");
            preparedStatement.setString(3, "%" + keyword + "%");
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                List<VideoRecord> videoRecords = new ArrayList<>();
                while (resultSet.next()) {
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
                    videoRecords.add(videoRecord);
                }
                return Optional.of(videoRecords);
            } catch (SQLException e) {
            }
            return Optional.empty();
        }
    }

    public Float ReturnAvgViewTime(String bv) throws SQLException {
        String query = "SELECT AVG(time) FROM view_ WHERE bv=?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, bv);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getFloat("AVG(time)");
                } else {
                    return null;
                }
            }
        }
    }

    public void likeVideo(Long mid, String bv) throws SQLException {
        String query = "INSERT INTO like_(mid,bv) VALUES(?,?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setLong(1, mid);
            preparedStatement.setString(2, bv);

            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Failed to like video.");
            }
        }
    }

    public void coinVideo(Long mid, String bv) throws SQLException {
        String query = "INSERT INTO coin(mid,bv) VALUES(?,?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setLong(1, mid);
            preparedStatement.setString(2, bv);

            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Failed to coin video.");
            }
        }
    }

    public void collectVideo(Long mid, String bv) throws SQLException {
        String query = "INSERT INTO favorite(mid,bv) VALUES(?,?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setLong(1, mid);
            preparedStatement.setString(2, bv);

            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Failed to collect video.");
            }
        }
    }

    public void discollectVideo(Long mid, String bv) throws SQLException {
        String query = "DELETE FROM favorite WHERE mid=? AND bv=?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setLong(1, mid);
            preparedStatement.setString(2, bv);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Failed to discollect video.");
            }
        }
    }

    public void dislikeVideo(Long mid, String bv) throws SQLException {
        String query = "DELETE FROM like_ WHERE mid=? AND bv=?";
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
    }

    public Optional<SimpleEntry<Long, String>> findFavorite(Long mid, String bv) throws SQLException {
        String query = "SELECT * FROM favorite WHERE mid=? AND bv=?";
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
    }

    public Optional<SimpleEntry<Long, String>> findCoin(Long mid, String bv) throws SQLException {
        String query = "SELECT * FROM coin WHERE mid=? AND bv=?";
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
    }

    public Optional<SimpleEntry<Long, String>> findLike(Long mid, String bv) throws SQLException {
        String query = "SELECT * FROM like_ WHERE mid=? AND bv=?";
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
    }

    public Optional<VideoRecord> findRepeat(long owner_mid, String title) throws SQLException {
        String query = "SELECT * FROM videos WHERE owner_mid=? AND title=?";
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
    }

    public void UpdateVideoInfo(String title, String description, Timestamp public_time, String bv) throws SQLException {
        String query = "UPDATE videos SET title=?, description=?, public_time=?, commit_time=NULL WHERE bv=?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, title);
            statement.setString(2, description);
            statement.setTimestamp(3, public_time);
            statement.setString(4, bv);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Failed to update video information.");
            }
        }
    }

    public Optional<Long> GetTotalView(String bv) throws SQLException {
        String query = "SELECT COUNT(*) FROM view_ WHERE bv=?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, bv);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(resultSet.getLong("COUNT(*)"));
                } else {
                    return null;
                }
            }
        }
    }

    public Optional<Long> GetTotalLike(String bv) throws SQLException {
        String query = "SELECT COUNT(*) FROM like_ WHERE bv=?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, bv);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(resultSet.getLong("COUNT(*)"));
                } else {
                    return null;
                }
            }
        }
    }

    public Optional<Long> GetTotalCoin(String bv) throws SQLException {
        String query = "SELECT COUNT(*) FROM coin WHERE bv=?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, bv);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(resultSet.getLong("COUNT(*)"));
                } else {
                    return null;
                }
            }
        }
    }

    public Optional<Long> GetTotalDanmu(String bv) throws SQLException {
        String query = "SELECT COUNT(*) FROM danmu WHERE bv=?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, bv);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(resultSet.getLong("COUNT(*)"));
                } else {
                    return null;
                }
            }
        }
    }

    public Optional<Long> GetTotalFavorite(String bv) throws SQLException {
        String query = "SELECT COUNT(*) FROM favorite WHERE bv=?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, bv);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(resultSet.getLong("COUNT(*)"));
                } else {
                    return null;
                }
            }
        }
    }

    public Optional<Float> GetViewTime(String bv) throws SQLException {
        String query = "SELECT AVG(time) FROM view_ WHERE bv=?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, bv);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(resultSet.getFloat(1));
                } else {
                    return null;
                }
            }
        }
    }

    public void ReviewVideo(Timestamp commit_time, long reviewer_mid, String bv) throws SQLException {
        String query = "UPDATE videos SET commit_time=?, reviewer = ? WHERE bv=?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setTimestamp(1, commit_time);
            preparedStatement.setLong(2, reviewer_mid);
            preparedStatement.setString(3, bv);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Failed to review video.");
            }
        }
    }

    public List<String> GetAllVideos() throws SQLException {
        String query = "SELECT bv FROM videos";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                List<String> LS = new ArrayList<>();
                while (resultSet.next()) {
                    String s = resultSet.getString("bv");
                    LS.add(s);
                }
                return LS;
            }
        }
    }

    public Optional<Long> findRecommend(String bv1, String bv2) throws SQLException {
        String query = "SELECT count(*) FROM " +
                "(SELECT * FROM view_ WHERE bv = ? AND EXISTS(select * FROM users WHERE mid = view_.mid)" +
                "UNION SELECT * FROM view_ WHERE bv = ? AND EXISTS(select * FROM users WHERE mid = view_.mid)) z";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, bv1);
            preparedStatement.setString(2, bv2);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(resultSet.getLong("COUNT(*)"));
                } else {
                    return null;
                }
            }
        }
    }

    public boolean findView(String bv, long mid) throws SQLException {
        String query = "SELECT * FROM view_ WHERE bv = ? AND mid = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setLong(2, mid);
            preparedStatement.setString(1, bv);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return true;
                } else return false;
            }
        }
    }
}

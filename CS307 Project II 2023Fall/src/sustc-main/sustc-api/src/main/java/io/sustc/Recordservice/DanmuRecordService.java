package io.sustc.Recordservice;

import io.sustc.dto.DanmuRecord;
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
public abstract class DanmuRecordService {
    @Autowired
    private DataSource dataSource;

    public void saves(String bv, long mid, float time, Timestamp pt, String content, long id) throws SQLException {
        String query = "INSERT INTO danmu (bv, mid, time, post_time, content, id) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, bv);
            statement.setLong(2, mid);
            statement.setFloat(3, time);
            statement.setTimestamp(4, pt);
            statement.setString(5, content);
            statement.setLong(6, id);
            int rowsAffected = statement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Failed to insert danmu record");
            }
            statement.close();
        }
    }

    public void saveLike(long mid,long id) throws SQLException {
        String query = "INSERT INTO like_danmu (mid,id) VALUES (?,?)";
        try (Connection connection = dataSource.getConnection()) {
            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                preparedStatement.setLong(1, mid);
                preparedStatement.setLong(2, id);
                int rowsAffected = preparedStatement.executeUpdate();
                if (rowsAffected == 0) {
                    throw new SQLException("Failed to save Coin.");
                }
            }
        }
    }

    public Optional<List<DanmuRecord>> findBybv(String bv) throws SQLException {
        List<DanmuRecord> records = new ArrayList<>();
        String query = "SELECT * FROM danmu WHERE bv=? ORDER BY time ASC";
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, bv);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                DanmuRecord record = new DanmuRecord();
                record.setBv(resultSet.getString("bv"));
                record.setMid(resultSet.getLong("mid"));
                record.setTime(resultSet.getFloat("time"));
                record.setContent(resultSet.getString("content"));
                record.setPostTime(resultSet.getTimestamp("post_time"));
                records.add(record);
            }
            resultSet.close();
            preparedStatement.close();
            return Optional.ofNullable(records);
        }
    }

    public Optional<DanmuRecord> findByid(long id) throws SQLException {
        String query = "SELECT * FROM danmu WHERE id=?";
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setLong(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();
            DanmuRecord record = null;
            if (resultSet.next()) {
                record = new DanmuRecord();
                record.setBv(resultSet.getString("bv"));
                record.setMid(resultSet.getLong("mid"));
                record.setTime(resultSet.getFloat("time"));
                record.setContent(resultSet.getString("content"));
                record.setPostTime(resultSet.getTimestamp("post_time"));
            }
            resultSet.close();
            preparedStatement.close();
            return Optional.ofNullable(record);
        }
    }

    public void likedanmu(long mid, long id) throws SQLException {
        String query = "INSERT INTO like_danmu (mid, id) VALUES (?, ?)";
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setLong(1, mid);
            statement.setLong(2, id);
            int rowsAffected = statement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Failed to insert like_danmu");
            }
            statement.close();
        }
    }

    public void dislikedanmu(long mid, long id) throws SQLException {
        String query = "DELETE FROM like_danmu WHERE (mid = ?) AND (id = ?)";
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setLong(1, mid);
            statement.setLong(2, id);
            int rowsAffected = statement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Failed to delete like_danmu");
            }
            statement.close();
        }
    }

    public Optional<SimpleEntry<Long, Long>> checkifExistLike(Long mid, Long id) throws SQLException {
        String query = "SELECT mid, id FROM like_danmu WHERE (mid = ?) AND (id = ?)";
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setLong(1, mid);
            preparedStatement.setLong(2, id);
            ResultSet resultSet = preparedStatement.executeQuery();
            SimpleEntry<Long, Long> pair = null;
            if (resultSet.next()) {
                pair = new SimpleEntry<>(resultSet.getLong("mid"), resultSet.getLong("id"));
            }
            resultSet.close();
            preparedStatement.close();
            return Optional.ofNullable(pair);
        }
    }

    public Optional<List<Long>> displayDanmuTrue(String bv, float Timestart, float Timeend) throws SQLException {
        List<Long> ids = new ArrayList<>();
        String query = "WITH ranked_data AS (\n" +
                "    SELECT\n" +
                "        id,\n" +
                "        content,\n" +
                "        time,\n" +
                "        ROW_NUMBER() OVER (PARTITION BY content ORDER BY time ASC) AS row_num\n" +
                "    FROM\n" +
                "        danmu\n" +
                "    WHERE\n" +
                "        bv = ? AND time > ? AND time < ?\n" +
                ")\n" +
                "SELECT\n" +
                "    id,\n" +
                "    content,\n" +
                "    time\n" +
                "FROM\n" +
                "    ranked_data\n" +
                "WHERE\n" +
                "    row_num = 1;";
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, bv);
            preparedStatement.setFloat(2, Timestart);
            preparedStatement.setFloat(3, Timeend);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                ids.add(resultSet.getLong("id"));
            }
            resultSet.close();
            preparedStatement.close();
            return Optional.ofNullable(ids);
        }
    }

    public void Delete_danmuBybv(String bv) throws SQLException {
        String query = "DELETE FROM like_danmu WHERE bv = ?";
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
        }
    }
    public void Delete_danmuByMid(long mid) throws SQLException {
        String query = "DELETE FROM like_danmu WHERE bv = ?";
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
        }
    }
}

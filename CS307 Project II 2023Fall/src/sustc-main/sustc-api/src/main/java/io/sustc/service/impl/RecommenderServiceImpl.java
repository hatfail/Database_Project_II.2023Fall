package io.sustc.service.impl;

import io.sustc.Recordservice.UserRecordService;
import io.sustc.Recordservice.VideoRecordService;
import io.sustc.dto.AuthInfo;
import io.sustc.service.RecommenderService;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static io.sustc.service.impl.UserServiceImpl.fillMid;
import static java.lang.Math.min;

@Service
public class RecommenderServiceImpl implements RecommenderService {
    public static VideoRecordService VRS;

    @Override
    public List<String> recommendNextVideo(String bv) {
        List<String> rec = new ArrayList<>();
        try {
            if (!VRS.findBybv(bv).isPresent()) {
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        List<SimpleEntry<String, Long>> candidates;
        try {
            candidates = VRS.findRecommend(bv).orElse(Collections.emptyList());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        candidates.sort(new Comparator<SimpleEntry<String, Long>>() {
            @Override
            public int compare(SimpleEntry<String, Long> o1, SimpleEntry<String, Long> o2) {
                int byScore = Long.compare(o2.getValue(), o1.getValue());
                if (byScore != 0) return byScore;
                return o1.getKey().compareTo(o2.getKey());
            }
        });
        for (int i = 0; i < min(5, candidates.size()); i++) {
            rec.add(candidates.get(i).getKey());
        }
        return rec;
    }

    @Override
    public List<String> generalRecommendations(int pageSize, int pageNum) {
        if ((pageNum <= 0) || (pageSize <= 0)) {
            return null;
        }
        List<SimpleEntry<String, List<Double>>> raw;
        try {
            raw = VRS.FindGeneralRecommend().orElse(Collections.emptyList());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        List<SimpleEntry<String, Double>> scored = new ArrayList<>();
        for (SimpleEntry<String, List<Double>> entry : raw) {
            List<Double> values = entry.getValue();
            double score = 0;
            for (Double value : values) {
                score += clampRate(value);
            }
            scored.add(new SimpleEntry<>(entry.getKey(), score));
        }
        scored.sort(new Comparator<SimpleEntry<String, Double>>() {
            @Override
            public int compare(SimpleEntry<String, Double> o1, SimpleEntry<String, Double> o2) {
                int byScore = Double.compare(o2.getValue(), o1.getValue());
                if (byScore != 0) return byScore;
                return o1.getKey().compareTo(o2.getKey());
            }
        });
        List<String> ordered = new ArrayList<>();
        for (SimpleEntry<String, Double> entry : scored) {
            ordered.add(entry.getKey());
        }
        return paginate(ordered, pageSize, pageNum);
    }

    @Override
    public List<String> recommendVideosForUser(AuthInfo auth, int pageSize, int pageNum) {
        if (!UserServiceImpl.checkAuth(auth)) {
            return null;
        }
        if ((pageNum <= 0) || (pageSize <= 0)) {
            return null;
        }
        auth = fillMid(auth);
        long mid = auth.getMid();

        Set<String> watched = new HashSet<>();
        try {
            String[] watchedVideos = UserServiceImpl.URS.GetWatch(mid).orElse(new String[0]);
            Collections.addAll(watched, watchedVideos);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        List<String> ordered = new ArrayList<>();
        try {
            List<UserRecordService.recommendvideo> raw = UserServiceImpl.URS.GetRecommendVideoForUser(mid).orElse(Collections.emptyList());
            for (UserRecordService.recommendvideo recommendvideo : raw) {
                String bv = recommendvideo.getBv();
                if (bv != null && !watched.contains(bv) && !ordered.contains(bv)) {
                    ordered.add(bv);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        if (ordered.isEmpty()) {
            return generalRecommendations(pageSize, pageNum);
        }
        return paginate(ordered, pageSize, pageNum);
    }

    @Override
    public List<Long> recommendFriends(AuthInfo auth, int pageSize, int pageNum) {
        if (!UserServiceImpl.checkAuth(auth)) {
            return null;
        }
        if ((pageNum <= 0) || (pageSize <= 0)) {
            return null;
        }
        auth = fillMid(auth);
        List<Long> ordered = new ArrayList<>();
        try {
            List<List<Long>> raw = UserServiceImpl.URS.GetRecommendfriends(auth.getMid()).orElse(Collections.emptyList());
            for (List<Long> row : raw) {
                if (!row.isEmpty()) {
                    ordered.add(row.get(0));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return paginateLong(ordered, pageSize, pageNum);
    }

    private static double clampRate(Double value) {
        if (value == null || value.isNaN() || value < 0) {
            return 0;
        }
        return min(value, 1.0);
    }

    private static List<String> paginate(List<String> values, int pageSize, int pageNum) {
        List<String> result = new ArrayList<>();
        int start = (pageNum - 1) * pageSize;
        if (start >= values.size()) return result;
        for (int i = start; i < min(values.size(), start + pageSize); i++) {
            result.add(values.get(i));
        }
        return result;
    }

    private static List<Long> paginateLong(List<Long> values, int pageSize, int pageNum) {
        List<Long> result = new ArrayList<>();
        int start = (pageNum - 1) * pageSize;
        if (start >= values.size()) return result;
        for (int i = start; i < min(values.size(), start + pageSize); i++) {
            result.add(values.get(i));
        }
        return result;
    }
}

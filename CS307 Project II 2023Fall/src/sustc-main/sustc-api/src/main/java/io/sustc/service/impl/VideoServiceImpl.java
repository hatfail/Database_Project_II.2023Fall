package io.sustc.service.impl;

import JPA.service.VideoRecordService;
import io.sustc.dto.AuthInfo;
import io.sustc.dto.PostVideoReq;
import io.sustc.dto.VideoRecord;
import io.sustc.service.VideoService;

import java.util.*;

public class VideoServiceImpl implements VideoService {
    public static VideoRecordService VRS;
    public static boolean checkVideoPublic(VideoRecord vr) {
        Date date = new Date(String.valueOf(vr.getPublicTime()));
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        if (System.currentTimeMillis()<calendar.getTimeInMillis()) return false;
        return true;
    }
    @Override
    public String postVideo(AuthInfo auth, PostVideoReq req) {
        return null;
    }

    @Override
    public boolean deleteVideo(AuthInfo auth, String bv) {
        return false;
    }

    @Override
    public boolean updateVideoInfo(AuthInfo auth, String bv, PostVideoReq req) {
        return false;
    }

    @Override
    public List<String> searchVideo(AuthInfo auth, String keywords, int pageSize, int pageNum) {
        return null;
    }

    @Override
    public double getAverageViewRate(String bv) {
        return 0;
    }

    @Override
    public Set<Integer> getHotspot(String bv) {
        return null;
    }

    @Override
    public boolean reviewVideo(AuthInfo auth, String bv) {
        return false;
    }

    @Override
    public boolean coinVideo(AuthInfo auth, String bv) {
        return false;
    }

    @Override
    public boolean likeVideo(AuthInfo auth, String bv) {
        return false;
    }

    @Override
    public boolean collectVideo(AuthInfo auth, String bv) {
        return false;
    }
}

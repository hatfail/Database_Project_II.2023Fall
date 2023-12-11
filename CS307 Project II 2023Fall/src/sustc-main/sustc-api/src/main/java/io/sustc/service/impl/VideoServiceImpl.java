package io.sustc.service.impl;

import JPA.service.VideoRecordService;
import io.sustc.dto.AuthInfo;
import io.sustc.dto.PostVideoReq;
import io.sustc.dto.UserRecord;
import io.sustc.dto.VideoRecord;
import io.sustc.service.VideoService;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Set;

public class VideoServiceImpl implements VideoService {
    public static VideoRecordService VRS;
    public static boolean checkVideoPublic(Timestamp PublicTime) {
        Date date = new Date(String.valueOf(PublicTime));
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        if (System.currentTimeMillis()<calendar.getTimeInMillis()) return false;
        return true;
    }
    public static String MakeBV(long id) {
        final long xor = 177451812;
        final long add = 87283*100000+48608;
        String dict = new String("0123456789aAbBcCdDeEfFgGhHiIjJkKlLmMnNoOpPqQrRsStTuUvVwWxXyYzZ");
        long mod = dict.length();
        String bv = new String("BV");
        id = (id ^ xor) + add;
        while (id>0) {
            bv = bv + dict.charAt((int) (id % mod));
            id /= mod;
        }
        return bv;
    }
    @Override
    public String postVideo(AuthInfo auth, PostVideoReq req) {
        String bv = new String();
        VideoRecord VR = new VideoRecord();
        if (!UserServiceImpl.checkAuth(auth)) return null;
        if (!checkVideoPublic(req.getPublicTime())) return null;
        if (req.getDuration()<10) return null;
        if ((req.getTitle()==null)||(req.getTitle().length()==0)) return null;
        if (VRS.findRepeat(auth.getMid(),req.getTitle()).isPresent()) return null;
        bv = MakeBV(VRS.VideoAmount());
        VR.setBv(bv);
        VR.setDuration(req.getDuration());
        VR.setOwnerMid(auth.getMid());
        VR.setDescription(req.getDescription());
        VR.setPublicTime(req.getPublicTime());
        VR.setTitle(req.getTitle());
        VR.setCommitTime((Timestamp) new Date(System.currentTimeMillis()));
        VR.setOwnerName(UserServiceImpl.URS.findById(auth.getMid()).get().getName());
        VRS.saveVR(VR.getBv(),VR.getDuration(),VR.getOwnerMid(),VR.getDescription(),VR.getPublicTime(),VR.getTitle(),VR.getCommitTime(),VR.getOwnerName());
        return bv;
    }

    @Override
    public boolean deleteVideo(AuthInfo auth, String bv) {
        if (!UserServiceImpl.checkAuth(auth)) return false;
        if (!VRS.findBybv(bv).isPresent()) return false;
        if ((VRS.findBybv(bv).get().getOwnerMid()!= auth.getMid())&&(UserServiceImpl.URS.findById(auth.getMid()).get().getIdentity()!= UserRecord.Identity.SUPERUSER)) return false;
        VRS.deleteVideo(bv, auth.getMid());
        return true;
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

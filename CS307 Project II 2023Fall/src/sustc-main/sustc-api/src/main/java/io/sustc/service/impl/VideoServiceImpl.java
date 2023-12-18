package io.sustc.service.impl;

import io.sustc.Recordservice.VideoRecordService;
import io.sustc.dto.*;
import io.sustc.service.VideoService;
import java.util.AbstractMap.SimpleEntry;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.*;

import static java.lang.Math.max;
import static java.lang.Math.min;

public class VideoServiceImpl implements VideoService {
    public static VideoRecordService VRS;

    public static boolean checkVideoPublic(Timestamp PublicTime) {
        Date date = new Date(String.valueOf(PublicTime));
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        if (System.currentTimeMillis() < calendar.getTimeInMillis()) return false;
        return true;
    }

    public boolean checkreq(AuthInfo auth, PostVideoReq req) throws SQLException {
        if (!checkVideoPublic(req.getPublicTime())) return false;
        if (req.getDuration() < 10) return false;
        if ((req.getTitle() == null) || (req.getTitle().length() == 0)) return false;
        if (VRS.findRepeat(auth.getMid(), req.getTitle()).isPresent()) return false;
        return true;
    }

    public boolean Viewable(long mid, String bv) throws SQLException {
        boolean pub, own;
        UserRecord ur = UserServiceImpl.URS.findById(mid).get();
        pub = checkVideoPublic(VRS.findBybv(bv).get().getPublicTime());
        own = ((ur.getIdentity() == UserRecord.Identity.SUPERUSER) || (VRS.findBybv(bv).get().getOwnerMid() == mid));
        return pub || own;
    }

    public String MakeBV(long id) {
        final long xor = 177451812;
        final long add = 87283 * 100000 + 48608;
        String dict = new String("0123456789aAbBcCdDeEfFgGhHiIjJkKlLmMnNoOpPqQrRsStTuUvVwWxXyYzZ");
        long mod = dict.length();
        String bv = new String("BV");
        id = (id ^ xor) + add;
        while (id > 0) {
            bv = bv + dict.charAt((int) (id % mod));
            id /= mod;
        }
        return bv;
    }

    public long getRelevance(String now, String key) {
        String s = new String(now);
        long tot = 0;
        while (s.indexOf(key) != -1) {
            tot++;
            s = s.substring(s.indexOf(key) + key.length());
        }
        return tot;
    }

    @Override
    public String postVideo(AuthInfo auth, PostVideoReq req) throws SQLException {
        String bv = new String();
        VideoRecord VR = new VideoRecord();
        if (!UserServiceImpl.checkAuth(auth)) return null;
        if (!checkreq(auth, req)) return null;
        bv = MakeBV(VRS.VideoAmount());
        VR.setBv(bv);
        VR.setDuration(req.getDuration());
        VR.setOwnerMid(auth.getMid());
        VR.setDescription(req.getDescription());
        VR.setPublicTime(req.getPublicTime());
        VR.setTitle(req.getTitle());
        VR.setCommitTime((Timestamp) new Date(System.currentTimeMillis()));
        VR.setOwnerName(UserServiceImpl.URS.findById(auth.getMid()).get().getName());
        VRS.saveVR(VR.getBv(), VR.getDuration(), VR.getOwnerMid(), VR.getDescription(), VR.getPublicTime(), VR.getTitle(), VR.getCommitTime(), VR.getOwnerName());
        return bv;
    }

    @Override
    public boolean deleteVideo(AuthInfo auth, String bv) throws SQLException {
        if (!UserServiceImpl.checkAuth(auth)) return false;
        if (!VRS.findBybv(bv).isPresent()) return false;
        if ((VRS.findBybv(bv).get().getOwnerMid() != auth.getMid()) && (UserServiceImpl.URS.findById(auth.getMid()).get().getIdentity() != UserRecord.Identity.SUPERUSER))
            return false;
        try {
            VRS.deleteVideo(bv, auth.getMid());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    @Override
    public boolean updateVideoInfo(AuthInfo auth, String bv, PostVideoReq req) throws SQLException {
        if (!checkreq(auth, req)) return false;
        if (!UserServiceImpl.checkAuth(auth)) return false;
        if (!VRS.findBybv(bv).isPresent()) return false;
        VideoRecord VR = VRS.findBybv(bv).get();
        if (VR.getOwnerMid() != auth.getMid()) return false;
        if (VR.getDuration() != req.getDuration()) return false;
        if ((req.getTitle().equals(VR.getTitle())) && (req.getDescription().equals(VR.getDescription())) && (req.getPublicTime().equals(VR.getPublicTime())))
            return false;
        VRS.UpdateVideoInfo(req.getTitle(), req.getDescription(), req.getPublicTime(), bv);
        return true;
    }

    @Override
    public List<String> searchVideo(AuthInfo auth, String keywords, int pageSize, int pageNum) throws SQLException {
        Map<VideoRecord, Long> Videomap = new HashMap<>();
        List<String> search = new ArrayList<>();
        if (!UserServiceImpl.checkAuth(auth)) return null;
        if ((keywords == null) || (keywords.length() == 0)) return null;
        if ((pageNum <= 0) || (pageSize <= 0)) return null;
        String[] keys = keywords.split(" ");
        for (String key : keys) {
            long tot;
            List<VideoRecord> video_contain_key;
            Optional<List<VideoRecord>> fBK = VRS.findByKeyword(key);
            if (fBK.isPresent()) {
                video_contain_key = fBK.get();
                for (VideoRecord vr : video_contain_key) {
                    if (Videomap.containsKey(vr)) {
                        tot = Videomap.get(vr);
                    } else tot = 0;
                    tot += getRelevance(vr.getBv(), key);
                    tot += getRelevance(vr.getTitle(), key);
                    tot += getRelevance(vr.getDescription(), key);
                    if (Viewable(auth.getMid(), vr.getBv())) Videomap.put(vr, tot);
                }
            }
        }
        List<Map.Entry<VideoRecord, Long>> VideoList = new ArrayList<>(Videomap.entrySet());
        Collections.sort(VideoList, new Comparator<Map.Entry<VideoRecord, Long>>() {
            @Override
            public int compare(Map.Entry<VideoRecord, Long> o1, Map.Entry<VideoRecord, Long> o2) {
                if (o1.getValue() > o2.getValue()) return 1;
                if (o1.getValue() < o2.getValue()) return -1;
                if (o1.getKey().getViewerMids().length > o2.getKey().getViewerMids().length) return 1;
                else return -1;
            }
        });
        long len = VideoList.size();
        if (len < (pageNum - 1) * pageSize)
            return search;
        for (int i = (pageNum - 1) * pageSize; i < min(len, pageNum * pageSize); i++) {
            search.add(VideoList.get(i).getKey().getBv());
        }
        return search;
    }

    @Override
    public double getAverageViewRate(String bv) throws SQLException {
        if (!VRS.findBybv(bv).isPresent()) return -1;
        if (VRS.GetTotalView(bv).get() == 0) return -1;
        return VRS.ReturnAvgViewTime(bv);
    }

    @Override
    public Set<Integer> getHotspot(String bv) throws SQLException {
        Set<Integer> s = null;
        List<DanmuRecord> LDR = new ArrayList<>();
        long now = -1, tot = 0, ansd = 0, anst = 0;
        List<SimpleEntry<Long, Long>> time = new ArrayList<>();
        if (!VRS.findBybv(bv).isPresent()) return s;
        if (!DanmuServiceImpl.DRS.findBybv(bv).isPresent()) return s;
        LDR = DanmuServiceImpl.DRS.findBybv(bv).get();
        int f = (int) Math.floor(VRS.findBybv(bv).get().getDuration() / 10);
        long num[] = new long[f + 5];
        for (DanmuRecord d : LDR) {
            long t = (long) Math.floor(d.getTime());
            num[(int) t / 10]++;
        }
        for (int i = 0; i <= f; i++) {
            ansd = max(num[i], ansd);
        }
        for (int i = 0; i <= f; i++) {
            if (num[i] == ansd) s.add(i);
        }
        return s;
    }

    @Override
    public boolean reviewVideo(AuthInfo auth, String bv) throws SQLException {
        if (!UserServiceImpl.checkAuth(auth)) return false;
        if (UserServiceImpl.URS.findById(auth.getMid()).get().getIdentity() != UserRecord.Identity.SUPERUSER)
            return false;
        if (!VRS.findBybv(bv).isPresent()) return false;
        VideoRecord vr = VRS.findBybv(bv).get();
        if (auth.getMid() == vr.getOwnerMid()) return false;
        if (vr.getCommitTime() != null) return false;
        VRS.ReviewVideo(new Timestamp(System.currentTimeMillis()), auth.getMid(), bv);
        return true;
    }

    @Override
    public boolean coinVideo(AuthInfo auth, String bv) throws SQLException {
        if (!UserServiceImpl.checkAuth(auth)) return false;
        if (!VRS.findBybv(bv).isPresent()) return false;
        if (UserServiceImpl.URS.findById(auth.getMid()).get().getCoin() == 0) return false;
        if (VRS.findCoin(auth.getMid(), bv).isPresent()) return false;
        if (VRS.findBybv(bv).get().getOwnerMid() == auth.getMid()) return false;
        if (!Viewable(auth.getMid(), bv)) return false;
        VRS.coinVideo(auth.getMid(), bv);
        return true;
    }

    @Override
    public boolean likeVideo(AuthInfo auth, String bv) throws SQLException {
        if (!UserServiceImpl.checkAuth(auth)) return false;
        if (!VRS.findBybv(bv).isPresent()) return false;
        if (VRS.findBybv(bv).get().getOwnerMid() == auth.getMid()) return false;
        if (!Viewable(auth.getMid(), bv)) return false;
        if (VRS.findLike(auth.getMid(), bv).isPresent()) VRS.dislikeVideo(auth.getMid(), bv);
        else VRS.likeVideo(auth.getMid(), bv);
        return true;
    }

    @Override
    public boolean collectVideo(AuthInfo auth, String bv) throws SQLException {
        if (!UserServiceImpl.checkAuth(auth)) return false;
        if (!VRS.findBybv(bv).isPresent()) return false;
        if (VRS.findBybv(bv).get().getOwnerMid() == auth.getMid()) return false;
        if (!Viewable(auth.getMid(), bv)) return false;
        if (VRS.findFavorite(auth.getMid(), bv).isPresent()) VRS.discollectVideo(auth.getMid(), bv);
        else VRS.collectVideo(auth.getMid(), bv);
        return true;
    }
}

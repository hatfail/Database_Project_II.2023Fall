package io.sustc.service.impl;

import io.sustc.DataBaseConfig.DatabaseConfig;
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
    public static DatabaseConfig DBC = new DatabaseConfig();
    public static VideoRecordService VRS;

    static {
        try {
            VRS = new VideoRecordService(DBC) {
                public long VideoAmount() throws SQLException {
                    return super.VideoAmount();
                }
            };
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean checkVideoPublic(Timestamp PublicTime) {
        Date date = new Date(String.valueOf(PublicTime));
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        if (System.currentTimeMillis() < calendar.getTimeInMillis()) return false;
        return true;
    }

    public boolean checkreq(AuthInfo auth, PostVideoReq req) {
        if (!checkVideoPublic(req.getPublicTime())) return false;
        if (req.getDuration() < 10) return false;
        if ((req.getTitle() == null) || (req.getTitle().length() == 0)) return false;
        try {
            if (VRS.findRepeat(auth.getMid(), req.getTitle()).isPresent()) return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    public boolean Viewable(long mid, String bv) {
        boolean pub, own;
        UserRecord ur = null;
        try {
            ur = UserServiceImpl.URS.findById(mid).get();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            pub = checkVideoPublic(VRS.findBybv(bv).get().getPublicTime());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            own = ((ur.getIdentity() == UserRecord.Identity.SUPERUSER) || (VRS.findBybv(bv).get().getOwnerMid() == mid));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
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
    public String postVideo(AuthInfo auth, PostVideoReq req) {
        String bv = new String();
        VideoRecord VR = new VideoRecord();
        if (!UserServiceImpl.checkAuth(auth)) return null;
        if (!checkreq(auth, req)) return null;
        try {
            bv = MakeBV(VRS.VideoAmount());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        VR.setBv(bv);
        VR.setDuration(req.getDuration());
        VR.setOwnerMid(auth.getMid());
        VR.setDescription(req.getDescription());
        VR.setPublicTime(req.getPublicTime());
        VR.setTitle(req.getTitle());
        VR.setCommitTime((Timestamp) new Date(System.currentTimeMillis()));
        try {
            VR.setOwnerName(UserServiceImpl.URS.findById(auth.getMid()).get().getName());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            VRS.saveVR(VR.getBv(), VR.getDuration(), VR.getOwnerMid(), VR.getDescription(), VR.getPublicTime(), VR.getTitle(), VR.getCommitTime(), VR.getOwnerName());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return bv;
    }

    @Override
    public boolean deleteVideo(AuthInfo auth, String bv) {
        if (!UserServiceImpl.checkAuth(auth)) return false;
        try {
            if (!VRS.findBybv(bv).isPresent()) return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            if ((VRS.findBybv(bv).get().getOwnerMid() != auth.getMid()) && (UserServiceImpl.URS.findById(auth.getMid()).get().getIdentity() != UserRecord.Identity.SUPERUSER))
                return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            VRS.deleteVideo(bv, auth.getMid());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    @Override
    public boolean updateVideoInfo(AuthInfo auth, String bv, PostVideoReq req) {
        if (!checkreq(auth, req)) return false;
        if (!UserServiceImpl.checkAuth(auth)) return false;
        try {
            if (!VRS.findBybv(bv).isPresent()) return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        VideoRecord VR = null;
        try {
            VR = VRS.findBybv(bv).get();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (VR.getOwnerMid() != auth.getMid()) return false;
        if (VR.getDuration() != req.getDuration()) return false;
        if ((req.getTitle().equals(VR.getTitle())) && (req.getDescription().equals(VR.getDescription())) && (req.getPublicTime().equals(VR.getPublicTime())))
            return false;
        try {
            VRS.UpdateVideoInfo(req.getTitle(), req.getDescription(), req.getPublicTime(), bv);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    @Override
    public List<String> searchVideo(AuthInfo auth, String keywords, int pageSize, int pageNum) {
        Map<VideoRecord, Long> Videomap = new HashMap<>();
        List<String> search = new ArrayList<>();
        if (!UserServiceImpl.checkAuth(auth)) return null;
        if ((keywords == null) || (keywords.length() == 0)) return null;
        if ((pageNum <= 0) || (pageSize <= 0)) return null;
        String[] keys = keywords.split(" ");
        for (String key : keys) {
            long tot;
            List<VideoRecord> video_contain_key;
            Optional<List<VideoRecord>> fBK = null;
            try {
                fBK = VRS.findByKeyword(key);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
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
    public double getAverageViewRate(String bv) {
        try {
            if (!VRS.findBybv(bv).isPresent()) return -1;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            if (VRS.GetTotalView(bv).get() == 0) return -1;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            return VRS.ReturnAvgViewTime(bv);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Set<Integer> getHotspot(String bv) {
        Set<Integer> s = null;
        List<DanmuRecord> LDR = new ArrayList<>();
        long now = -1, tot = 0, ansd = 0, anst = 0;
        List<SimpleEntry<Long, Long>> time = new ArrayList<>();
        try {
            if (!VRS.findBybv(bv).isPresent()) return s;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            if (!DanmuServiceImpl.DRS.findBybv(bv).isPresent()) return s;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            LDR = DanmuServiceImpl.DRS.findBybv(bv).get();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        int f = 0;
        try {
            f = (int) Math.floor(VRS.findBybv(bv).get().getDuration() / 10);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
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
    public boolean reviewVideo(AuthInfo auth, String bv) {
        if (!UserServiceImpl.checkAuth(auth)) return false;
        try {
            if (UserServiceImpl.URS.findById(auth.getMid()).get().getIdentity() != UserRecord.Identity.SUPERUSER)
                return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            if (!VRS.findBybv(bv).isPresent()) return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        VideoRecord vr = null;
        try {
            vr = VRS.findBybv(bv).get();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (auth.getMid() == vr.getOwnerMid()) return false;
        if (vr.getCommitTime() != null) return false;
        try {
            VRS.ReviewVideo(new Timestamp(System.currentTimeMillis()), auth.getMid(), bv);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    @Override
    public boolean coinVideo(AuthInfo auth, String bv) {
        if (!UserServiceImpl.checkAuth(auth)) return false;
        try {
            if (!VRS.findBybv(bv).isPresent()) return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            if (UserServiceImpl.URS.findById(auth.getMid()).get().getCoin() == 0) return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            if (VRS.findCoin(auth.getMid(), bv).isPresent()) return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            if (VRS.findBybv(bv).get().getOwnerMid() == auth.getMid()) return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (!Viewable(auth.getMid(), bv)) return false;
        try {
            VRS.coinVideo(auth.getMid(), bv);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    @Override
    public boolean likeVideo(AuthInfo auth, String bv) {
        if (!UserServiceImpl.checkAuth(auth)) return false;
        try {
            if (!VRS.findBybv(bv).isPresent()) return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            if (VRS.findBybv(bv).get().getOwnerMid() == auth.getMid()) return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (!Viewable(auth.getMid(), bv)) return false;
        try {
            if (VRS.findLike(auth.getMid(), bv).isPresent()) VRS.dislikeVideo(auth.getMid(), bv);
            else VRS.likeVideo(auth.getMid(), bv);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    @Override
    public boolean collectVideo(AuthInfo auth, String bv) {
        if (!UserServiceImpl.checkAuth(auth)) return false;
        try {
            if (!VRS.findBybv(bv).isPresent()) return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            if (VRS.findBybv(bv).get().getOwnerMid() == auth.getMid()) return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (!Viewable(auth.getMid(), bv)) return false;
        try {
            if (VRS.findFavorite(auth.getMid(), bv).isPresent()) VRS.discollectVideo(auth.getMid(), bv);
            else VRS.collectVideo(auth.getMid(), bv);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return true;
    }
}

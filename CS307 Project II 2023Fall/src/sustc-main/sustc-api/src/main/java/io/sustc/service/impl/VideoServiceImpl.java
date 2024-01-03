package io.sustc.service.impl;

import io.sustc.Recordservice.VideoRecordService;
import io.sustc.dto.*;
import io.sustc.service.VideoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.AbstractMap.SimpleEntry;
import java.util.*;

import static io.sustc.service.impl.UserServiceImpl.fillMid;
import static java.lang.Math.max;
import static java.lang.Math.min;

@Service
@Slf4j
public class VideoServiceImpl implements VideoService {
    public static VideoRecordService VRS;

    static {
        VRS = new VideoRecordService() {
            @Override
            public long VideoAmount() throws SQLException {
                return super.VideoAmount();
            }
        };
    }

//    private BufferedWriter output;
//
//    {
//        try {
//            output = new BufferedWriter(new OutputStreamWriter(new FileOutputStream("Output_for_queries.txt")));
//        } catch (FileNotFoundException e) {
//            throw new RuntimeException(e);
//        }
//    }

    public static boolean checkVideoPublic(Timestamp PublicTime) {
        Date date = new Date(PublicTime.getTime());
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        if (date.before(new Date())) return true;
        return false;
    }

    public boolean checkreq(AuthInfo auth, PostVideoReq req) {
        if (req.getPublicTime() == null) return false;
        if (!checkVideoPublic(req.getPublicTime())) return false;
        if (req.getDuration() < 10 && req.getDuration()>0) return false;
        //if ((req.getTitle() == null) || (req.getTitle().isEmpty())) return false;
        try {
            if (VRS.findRepeat(auth.getMid(), req.getTitle()).isPresent()) return false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    public boolean Viewable(long mid, String bv) {
        boolean pub, own, rev;
        UserRecord ur = null;
        try {
            ur = UserServiceImpl.URS.findById(mid).get();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            pub = checkVideoPublic(VRS.findBybv(bv).get().getPublicTime());
            rev = (VRS.findBybv(bv).get().getReviewTime() == null);
            if (rev) pub = false;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            own = ((ur.getIdentity() == UserRecord.Identity.SUPERUSER) || (VRS.findBybv(bv).get().getOwnerMid() == mid));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return (own) || (pub);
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
        s = s.toLowerCase();
        key = key.toLowerCase();
        long tot = 0;
        while (s.contains(key)) {
            tot++;
            s = s.substring(s.indexOf(key) + key.length());
        }
        return tot;
    }

    @Override
    public String postVideo(AuthInfo auth, PostVideoReq req) {
        String bv = new String();
        VideoRecord VR = new VideoRecord();
        if (!UserServiceImpl.checkAuth(auth)) {
            System.out.println("fail to post a new video : user information is invalid\n");
            return null;
        }
        if ((auth.getMid()!=0)&&(auth.getPassword()==null)) {
            return null;
        }
        auth = fillMid(auth);
        if (!checkreq(auth, req) || req.getDuration() == 0 || (req.getDescription() == null)) {
            System.out.println("fail to post a new video : request information is invalid\n");
            return null;
        }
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
        Instant currentInstant = Instant.now();
        // 将Instant对象转换为Timestamp对象
        Timestamp currentTimestamp = Timestamp.from(currentInstant);
        VR.setCommitTime(currentTimestamp);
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
//        try {
//            output.write("successfully post a new video, the bv sequence of this new video is " + bv + "\n");
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
        return bv;
    }

    @Override
    public boolean deleteVideo(AuthInfo auth, String bv) {
        if (!UserServiceImpl.checkAuth(auth)) {
            System.out.println("fail to delete video " + bv + " : user information is invalid\n");
            return false;
        }
        if ((auth.getMid()!=0)&&(auth.getPassword()==null)) {
            return false;
        }
        auth = fillMid(auth);
        System.out.println(auth.getMid());
        try {
            if (!VRS.findBybv(bv).isPresent()) {
                System.out.println("fail to delete video " + bv + " : cannot find a video related to " + bv + "\n");
                return false;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            if ((VRS.findBybv(bv).get().getOwnerMid() != auth.getMid()) && (UserServiceImpl.URS.findById(auth.getMid()).get().getIdentity() != UserRecord.Identity.SUPERUSER)) {
                System.out.println("fail to delete video " + bv + " : user is neither the owner of this video nor a superuser\n");
                return false;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            VideoServiceImpl.VRS.DeleteCoin(bv);
            VideoServiceImpl.VRS.DeleteLike(bv);
            VideoServiceImpl.VRS.DeleteView(bv);
            VideoServiceImpl.VRS.DeleteFavorite(bv);
            DanmuServiceImpl.DRS.Delete_danmuBybv(bv);
            VRS.deleteVideo(bv);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
//        try {
//            output.write("successfully delete video" + bv + "\n");
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
        return true;
    }

    @Override
    public boolean updateVideoInfo(AuthInfo auth, String bv, PostVideoReq req) {
        if (!checkreq(auth, req)) {
            System.out.println("fail to update video " + bv + " : request information is invalid\n");
            return false;
        }
        if ((auth.getMid()!=0)&&(auth.getPassword()==null)) {
            return false;
        }
        if (!UserServiceImpl.checkAuth(auth)) {
            System.out.println("fail to update video " + bv + " : user information is invalid\n");
            return false;
        }
        auth = fillMid(auth);
        try {
            if (!VRS.findBybv(bv).isPresent()) {
                System.out.println("fail to update video" + bv + " : cannot find a video related to " + bv + "\n");
                return false;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        VideoRecord VR = null;
        try {
            VR = VRS.findBybv(bv).get();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (VR.getOwnerMid() != auth.getMid()) {
            System.out.println("fail to update video " + bv + " : user is not the owner of this video\n");
            return false;
        }
        if ((VR.getDuration() != req.getDuration())&&(VR.getDuration()>0)) {
            System.out.println("fail to update video " + bv + " : the duration of new video is not the same as that in present video");
            return false;
        }
        if ((req.getTitle().equals(VR.getTitle())) && (req.getDescription().equals(VR.getDescription())) && (req.getPublicTime().equals(VR.getPublicTime()))) {
            System.out.println("fail to update video " + bv + " : bbbasic information(title, description, public time) in new video are the same as those in the present video");
            return false;
        }
        try {
            Instant currentInstant = Instant.now();
            // 将Instant对象转换为Timestamp对象
            Timestamp currentTimestamp = Timestamp.from(currentInstant);
            VRS.UpdateVideoInfo(req.getTitle(), req.getDescription(), req.getPublicTime(), currentTimestamp, bv);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        System.out.println("successfully update new information for video" + bv);
        return true;
    }

    @Override
    public List<String> searchVideo(AuthInfo auth, String keywords, int pageSize, int pageNum) {
        Map<List<String>, Long> Videomap = new HashMap<>();
        List<String> search = new ArrayList<>();
        if (!UserServiceImpl.checkAuth(auth)) {
            System.out.println("fail to search videos : user information is invalid");
            return null;
        }
        auth = fillMid(auth);
        if ((keywords == null) || (keywords.isEmpty())) {
            System.out.println("fail to search videos : keyword is null or empty");
            return null;
        }
        if ((pageNum <= 0) || (pageSize <= 0)) {
            System.out.println("fail to search videos : pageNum or PageSize is not a positive number");
            return null;
        }
        List<List<String>> fBK = null;
        try {
            fBK = VRS.GetAllVideos();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        String[] keys = keywords.split(" ");
        for (List<String> vrr : fBK) {
            if (!Viewable(auth.getMid(),vrr.get(0))) continue;
            long tot = 0;
            for (String key : keys) {
                tot += getRelevance(vrr.get(1), key);
                tot += getRelevance(vrr.get(2), key);
                tot += getRelevance(vrr.get(3), key);
            }
            if (Viewable(auth.getMid(), vrr.get(0)) && tot > 0) Videomap.put(vrr, tot);
        }
        List<Map.Entry<List<String>, Long>> VideoList = new ArrayList<>(Videomap.entrySet());
        if (VideoList.size() > 0) {
            VideoList.sort(new Comparator<Map.Entry<List<String>, Long>>() {
                @Override
                public int compare(Map.Entry<List<String>, Long> o1, Map.Entry<List<String>, Long> o2) {
                    if (o1.getValue() > o2.getValue()) return -1;
                    if (o1.getValue() < o2.getValue()) return 1;
                    long v1 = 0, v2 = 0;
                    try {
                        v1 = VRS.GetTotalView(o1.getKey().get(0)).get();
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    try {
                        v2 = VRS.GetTotalView(o2.getKey().get(0)).get();
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    return Long.compare(v2, v1);
                }
            });
        }
//        try {
//            output.write("successfully search videos for user\n");
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
        long len = VideoList.size();
        System.out.println(len);
        if (len < (pageNum - 1) * pageSize)
            return search;
        System.out.println(pageNum+" "+pageSize);
        for (int i = (pageNum - 1) * pageSize; i < min(len, pageNum * pageSize); i++) {
            search.add(VideoList.get(i).getKey().get(0));
//            System.out.println(VideoList.get(i).getValue());
//            try {
//                System.out.println(VRS.GetTotalView(VideoList.get(i).getKey().get(0)).get());
//            } catch (SQLException e) {
//                throw new RuntimeException(e);
//            };
//            try {
//                output.write(VideoList.get(i).getKey().get(0) + "\n");
//            } catch (IOException e) {
//                throw new RuntimeException(e);
//            }
        }
        return search;
    }

    @Override
    public double getAverageViewRate(String bv) {
        try {
            if (!VRS.findBybv(bv).isPresent()) {
//                System.out.println("failed to get Average View Rate: cannot find video related to " + bv);
                return -1;
            }
        } catch (SQLException e) {
        }
        try {
            if (VRS.GetTotalView(bv).get() == 0) {
//                System.out.println("failed to get Average View Rate: the total view of video " + bv + " is 0");
                return -1;
            }
        } catch (SQLException e) {
        }
        try {
            double ret = VRS.ReturnAvgViewTime(bv);
            double time = VRS.findBybv(bv).get().getDuration();
//            output.write("Successfully get Average View Rate :" + ret / time + "\n");
            return ret / time;
        } catch (SQLException /*| IOException*/ e) {

        }
        return -1;
    }

    @Override
    public Set<Integer> getHotspot(String bv) {
        Set<Integer> s = new HashSet<>();
        List<DanmuRecord> LDR = new ArrayList<>();
        long now = -1, tot = 0, ansd = 0, anst = 0;
        List<SimpleEntry<Long, Long>> time = new ArrayList<>();
        try {
            if (!VRS.findBybv(bv).isPresent()) {
//                System.out.println("fail to get hotspot : not finding relevant video from bv " + bv);
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            if (!DanmuServiceImpl.DRS.findBybv(bv).isPresent()) {
//                System.out.println("fail to get hotspot : there is no danmu in this video.");
                return null;
            }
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
        if (ansd == 0) {
//            System.out.println("fail to get hotspot : there is no danmu in this video.");
            return null;
        }
//        try {
//            output.write("Successfully get the hotspot point.\n");
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
        for (int i = 0; i <= f; i++) {
            if (num[i] == ansd) {
                s.add(i);
//                try {
//                    output.write(i * 10 + "\n");
//                } catch (IOException e) {
//                    throw new RuntimeException(e);
//                }
            }
        }
        return s;
    }

    @Override
    public boolean reviewVideo(AuthInfo auth, String bv) {
        if (!UserServiceImpl.checkAuth(auth)) {
//            System.out.println("fail to review video " + bv + " : user is invalid");
            return false;
        }
        if ((auth.getMid()!=0)&&(auth.getPassword()==null)) {
            return false;
        }
        auth = fillMid(auth);
        try {
            if (UserServiceImpl.URS.findById(auth.getMid()).get().getIdentity() != UserRecord.Identity.SUPERUSER) {
//                System.out.println("fail to review video " + bv + " : user is not a superuser");
                return false;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            if (!VRS.findBybv(bv).isPresent()) {
//                System.out.println("fail to review video " + bv + " : there is no video related to " + bv);
                return false;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        VideoRecord vr = null;
        try {
            vr = VRS.findBybv(bv).get();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (auth.getMid() == vr.getOwnerMid()) {
//            System.out.println("fail to review video " + bv + " : user is the owner of this video.");
            return false;
        }
        try {
            if (UserServiceImpl.URS.findById(auth.getMid()).get().getIdentity() != UserRecord.Identity.SUPERUSER) {
//                System.out.println("fail to review video " + bv + " : user is not a superuser");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (vr.getReviewTime() != null) {
//            System.out.println("fail to review video " + bv + " : this video has been reviewed");
            return false;
        }
        try {
            VRS.ReviewVideo(new Timestamp(System.currentTimeMillis()), auth.getMid(), bv);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
//        try {
//            output.write("Successfully review video " + bv + "\n");
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
        return true;
    }

    @Override
    public boolean coinVideo(AuthInfo auth, String bv) {
        if (!UserServiceImpl.checkAuth(auth)) {
//            System.out.println("fail to coin video " + bv + " : user is invalid");
            return false;
        }
        if ((auth.getMid()!=0)&&(auth.getPassword()==null)) {
            return false;
        }
        auth = fillMid(auth);
        try {
            if (!VRS.findBybv(bv).isPresent()) {
//                System.out.println("fail yo coin video " + bv + " : cannot find a video related to " + bv);
                return false;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            if (UserServiceImpl.URS.findById(auth.getMid()).get().getCoin() == 0) {
//                System.out.println("fail to coin video " + bv + " : user does not have enough coin");
                return false;
            }
        } catch (SQLException e) {
            System.out.println(auth.getMid());
            throw new RuntimeException(e);
        }
        try {
            if (VRS.findCoin(auth.getMid(), bv).isPresent()) {
//                System.out.println("fail to coin video" + bv + " : user has coined this video");
                return false;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            if (VRS.findBybv(bv).get().getOwnerMid() == auth.getMid()) {
//                System.out.println("failed to coin video " + bv + " : user is the owner of this video");
                return false;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (!Viewable(auth.getMid(), bv)) {
//            System.out.println("failed to coin video" + bv + " : user cannot view this video");
            return false;
        }
        try {
            VRS.coinVideo(auth.getMid(), bv);
            UserServiceImpl.URS.CoinVideo(auth.getMid());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
//        try {
//            output.write("successfully coin video" + bv + "\n");
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
        return true;
    }

    @Override
    public boolean likeVideo(AuthInfo auth, String bv) {
        System.out.println(auth.getMid());
        if (!UserServiceImpl.checkAuth(auth)) {
//            System.out.println("fail to like video " + bv + " : user information is invalid");
            return false;
        }
        if ((auth.getMid()!=0)&&(auth.getPassword()==null)) {
            return false;
        }
        auth = fillMid(auth);
        try {
            if (!VRS.findBybv(bv).isPresent()) {
//                System.out.println("fail to like video " + bv + " : cannot find video related to " + bv);
                return false;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            if (VRS.findBybv(bv).get().getOwnerMid() == auth.getMid()) {
//                System.out.println("fail to like video " + bv + " : user is the owner of the video");
                return false;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (!Viewable(auth.getMid(), bv)) {
//            System.out.println("fail to like video " + bv + " : user cannot view this video");
            return false;
        }
        try {
            if (VRS.findLike(auth.getMid(), bv).isPresent()) {
//                output.write("successfully dislike video " + bv + "\n");
                VRS.dislikeVideo(auth.getMid(), bv);
                return false;
            } else {
//                output.write("successfully like video " + bv + "\n");
                VRS.likeVideo(auth.getMid(), bv);
                return true;
            }
        } catch (SQLException /*| IOException*/ e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean collectVideo(AuthInfo auth, String bv) {
        if (!UserServiceImpl.checkAuth(auth)) {
//            System.out.println("fail to collect video " + bv + " : user information is invalid");
            return false;
        }
        if ((auth.getMid()!=0)&&(auth.getPassword()==null)) {
            return false;
        }
        auth = fillMid(auth);
        try {
            if (!VRS.findBybv(bv).isPresent()) {
//                System.out.println("fail to collect video " + bv + " : cannot find a video related to " + bv);
                return false;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            if (VRS.findBybv(bv).get().getOwnerMid() == auth.getMid()) {
//                System.out.println("fail to collect video " + bv + " : user is the owner of this video");
                return false;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (!Viewable(auth.getMid(), bv)) {
//            System.out.println("fail to collect video " + bv + " : user cannot view this video");
            return false;
        }
        try {
            if (VRS.findFavorite(auth.getMid(), bv).isPresent()) {
//                output.write("successfully discollect video " + bv + "\n");
                VRS.discollectVideo(auth.getMid(), bv);
                return false;
            } else {
//                output.write("successfully collect video " + bv + "\n");
                VRS.collectVideo(auth.getMid(), bv);
                return true;
            }
        } catch (SQLException /*| IOException*/ e) {
            throw new RuntimeException(e);
        }
    }
}

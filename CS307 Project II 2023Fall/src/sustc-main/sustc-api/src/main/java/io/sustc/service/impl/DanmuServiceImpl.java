package io.sustc.service.impl;

import io.sustc.Recordservice.DanmuRecordService;
import io.sustc.dto.AuthInfo;
import io.sustc.dto.VideoRecord;
import io.sustc.service.DanmuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static io.sustc.service.impl.UserServiceImpl.checkAuth;
import static io.sustc.service.impl.UserServiceImpl.fillMid;
import static io.sustc.service.impl.VideoServiceImpl.checkVideoPublic;
import static java.lang.Math.abs;

@Service
@Slf4j
public class DanmuServiceImpl implements DanmuService {
//    private BufferedWriter output;
//
//    {
//        try {
//            output = new BufferedWriter(new OutputStreamWriter(new FileOutputStream("Output_for_queries.txt")));
//        } catch (FileNotFoundException e) {
//            throw new RuntimeException(e);
//        }
//    }
    public static long GetValidid() {
        long id = 0;
        SecureRandom SR = new SecureRandom();
        while (true) {
            id = abs(SR.nextLong() % 999999999 + 1);
            try {
                if (!DRS.findByid(id).isPresent()) return id;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }
    public static DanmuRecordService DRS;

    static {
        DRS = new DanmuRecordService() {
            @Override
            public void saves(String bv, long mid, float time, Timestamp pt, String content, long id) throws SQLException {
                super.saves(bv, mid, time, pt, content, id);
            }
        };
    }

    @Override
    public long sendDanmu(AuthInfo auth, String bv, String content, float time) {
        if (auth.getMid()!=0 && (auth.getPassword()==null)) return -1;
        Optional<VideoRecord> v = null;
        try {
            v = VideoServiceImpl.VRS.findBybv(bv);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (!v.isPresent()) {
//            System.out.println("fail to send danmu : there is no video related to " + bv);
            return -1;
        }
        VideoRecord vr = v.get();
        if ((content == null) || (content.length() == 0)) {
//            System.out.println("fail to send danmu : content is null or empty");
            return -1;
        }
        if (!checkVideoPublic(vr.getPublicTime())) {
//            System.out.println("fail to send danmu : video related to bv " + bv + " is not public");
            return -1;
        }
        if (!checkAuth(auth)) {
//            System.out.println("fail to send danmu : user information is invalid");
            return -1;
        }
        auth =fillMid(auth);
        Instant currentInstant = Instant.now();
        Timestamp currentTimestamp = Timestamp.from(currentInstant);
        long id = 0;
        id = GetValidid();
        try {
            DRS.saves(bv, auth.getMid(), time, currentTimestamp, content, id);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
//        try {
//            output.write("successfully send danmu, the id of tis danmu is " + id + "\n");
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
        return id;
    }

    @Override
    public List<Long> displayDanmu(String bv, float timeStart, float timeEnd, boolean filter) {
        Optional<VideoRecord> v = null;
        try {
            v = VideoServiceImpl.VRS.findBybv(bv);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (!v.isPresent()) {
//            System.out.println("fail to display danmu : there is no video related to " + bv);
            return null;
        }
        VideoRecord vr = v.get();
        if ((timeStart < 0) || (timeStart > vr.getDuration()) || (timeEnd < 0) || (timeEnd > vr.getDuration()) || (timeStart > timeEnd)) {
//            System.out.println("fail to display danmu : timeStart or timeEnd is invalid (<=0 or over the duration of this video");
            return null;
        }
        if (!checkVideoPublic(vr.getPublicTime())) {
//            System.out.println("fail to display danmu : the video is not public");
            return null;
        }
//        try {
//            output.write("successfully display danmu from startpoint " + timeStart + " to endpoint " + timeEnd + " as a list below\n");
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
        if (filter) {
            Optional<List<Long>> op = null;
            try {
                op = DRS.displayDanmuTrue(bv, timeStart, timeEnd);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            if (!op.isPresent()) return op.get();
            else {
                List<Long> danmu = op.get();
//                for (long id : danmu) {
//                    try {
//                        output.write(id + "\n");
//                    } catch (IOException e) {
//                        throw new RuntimeException(e);
//                    }
//                }
                return danmu;
            }
        } else {
            Optional<List<Long>> op = null;
            try {
                op = DRS.displayDanmuTrue(bv, timeStart, timeEnd);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            if (!op.isPresent()) return null;
            else {
                List<Long> danmu = op.get();
//                for (long id : danmu) {
//                    try {
//                        output.write(id + "\n");
//                    } catch (IOException e) {
//                        throw new RuntimeException(e);
//                    }
//                }
                return danmu;
            }
        }
    }

    @Override
    public boolean likeDanmu(AuthInfo auth, long id) {
        try {
            if (!DRS.findByid(id).isPresent()) {
//                System.out.println("fail to like danmu : there is no danmu related to id = " + id);
                return false;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (!checkAuth(auth)) {
//            System.out.println("fail to like danmu : user information is invalid");
            return false;
        }
        auth =fillMid(auth);
        try {
            if (!DRS.checkifExistLike(auth.getMid(), id).isPresent()) {
//                output.write("successfully like danmu (id = " + id + ")\n");
               DRS.likedanmu(auth.getMid(), id);
                return true;
            }
            else {
//                output.write("successfully dislike danmu (id = " + id + ")\n");
                DRS.dislikedanmu(auth.getMid(), id);
                return false;
            }
        } catch (SQLException /*| IOException*/ e) {
            throw new RuntimeException(e);
        }
    }
}

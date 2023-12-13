package io.sustc.service.impl;

import io.sustc.Recordservice.DanmuRecordService;
import io.sustc.dto.AuthInfo;
import io.sustc.dto.VideoRecord;
import io.sustc.service.DanmuService;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static io.sustc.service.impl.UserServiceImpl.checkAuth;
import static io.sustc.service.impl.VideoServiceImpl.checkVideoPublic;

public class DanmuServiceImpl implements DanmuService {
    public static DanmuRecordService DRS;

    @Override
    public long sendDanmu(AuthInfo auth, String bv, String content, float time) throws SQLException {
        Optional<VideoRecord> v = VideoServiceImpl.VRS.findBybv(bv);
        if (!v.isPresent()) return -1;
        VideoRecord vr = v.get();
        if ((content == null) || (content.length() == 0)) return -1;
        if (!checkVideoPublic(vr.getPublicTime())) return -1;
        if (!checkAuth(auth)) return -1;
        Date date = new Date(System.currentTimeMillis());
        Long id = DRS.findAmount();
        DRS.saves(bv, auth.getMid(), time, (Timestamp) date, content, id);
        return id;
    }

    @Override
    public List<Long> displayDanmu(String bv, float timeStart, float timeEnd, boolean filter) throws SQLException {
        Optional<VideoRecord> v = VideoServiceImpl.VRS.findBybv(bv);
        if (!v.isPresent()) return null;
        VideoRecord vr = v.get();
        if ((timeStart < 0) || (timeStart > vr.getDuration()) || (timeEnd < 0) || (timeEnd > vr.getDuration()) || (timeStart > timeEnd))
            return null;
        if (!checkVideoPublic(vr.getPublicTime())) return null;
        if (filter) {
            Optional<List<Long>> op = DRS.displayDanmuTrue(bv, timeStart, timeEnd);
            if (!op.isPresent()) return null;
            else return op.get();
        } else {
            Optional<List<Long>> op = DRS.displayDanmuFalse(bv, timeStart, timeEnd);
            if (!op.isPresent()) return null;
            else return op.get();
        }
    }

    @Override
    public boolean likeDanmu(AuthInfo auth, long id) throws SQLException {
        if (!DRS.findByid(id).isPresent()) return false;
        if (!checkAuth(auth)) return false;
        if (!DRS.checkifExistLike(auth.getMid(), id).isPresent()) DRS.likedanmu(auth.getMid(), id);
        else DRS.dislikedanmu(auth.getMid(), id);
        return true;
    }
}

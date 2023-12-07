package io.sustc.service.impl;

import io.sustc.dto.AuthInfo;
import io.sustc.dto.DanmuRecord;
import io.sustc.service.DanmuService;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DanmuServiceImpl implements DanmuService {
    public static List<DanmuRecord> DanmmuList = new ArrayList<>();
    @Override
    public long sendDanmu(AuthInfo auth, String bv, String content, float time) {
        DanmuRecord DR = new DanmuRecord();
        boolean exauth = false,exbv = false;
        if (!VideoServiceImpl.bvs.contains(bv)) return -1;
        if (!exbv) return -1;
        if (!UserServiceImpl.checkAuth()) return -1;
        if ((content == null)||(content.length()==0)) return -1;
        if (!UserServiceImpl.view.contains(bv)) return -1;
        DR.setBv(bv);
        DR.setMid(auth.getMid());
        DR.setTime(time);
        DR.setContent(content);
        Date date = new Date();
        Timestamp t = new Timestamp(date.getTime());
        DR.setPostTime(t);
        DanmmuList.add(DR);
        return DanmmuList.size();
    }

    @Override
    public List<Long> displayDanmu(String bv, float timeStart, float timeEnd, boolean filter) {
        return null;
    }

    @Override
    public boolean likeDanmu(AuthInfo auth, long id) {
        return false;
    }
}

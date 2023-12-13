package io.sustc.service.impl;

import io.sustc.Recordservice.UserRecordService;
import io.sustc.dto.AuthInfo;
import io.sustc.dto.RegisterUserReq;
import io.sustc.dto.UserInfoResp;
import io.sustc.dto.UserRecord;
import io.sustc.service.UserService;

import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Optional;

public class UserServiceImpl implements UserService {
    public static UserRecordService URS;
    public static boolean checkAuth(AuthInfo auth) throws SQLException {
        Optional<UserRecord> URm = URS.findById(auth.getMid());
        Optional<UserRecord> URq = null;
        if (auth.getQq() != null) URq = URS.findByqq(auth.getQq());
        Optional<UserRecord> URw = null;
        if (auth.getWechat() != null) URw = URS.findBywechat(auth.getWechat());
        if ((!URq.isPresent()) && (!URq.isPresent()) && (URq.get().getMid() != URw.get().getMid())) return false;
        if ((!URq.isPresent()) && (!URw.isPresent()) && (!URm.isPresent())) return false;
        return true;
    }
    @Override
    public long register(RegisterUserReq req) throws SQLException {
        UserRecord UR = new UserRecord();
        String pattern = "MM月dd日";
        SimpleDateFormat SDF = new SimpleDateFormat(pattern);
        long id = URS.GetTotalUsers();
        AuthInfo ai = new AuthInfo();
        if ((req.getPassword()==null)||(req.getPassword().length()==0)||(req.getName()==null)||(req.getName().length()==0)||(req.getSex()==null)) return -1;
        if ((URS.findByqq(req.getQq()).isPresent())||(URS.findBywechat(req.getWechat()).isPresent())||(URS.findByname(req.getName()).isPresent())) return -1;
        try {
            SDF.parse(req.getBirthday());
        } catch (ParseException e) {
            return -1;
        }
        UR.setBirthday(req.getBirthday());
        UR.setMid(id);
        UR.setCoin(0);
        UR.setName(req.getName());
        UR.setQq(req.getQq());
        UR.setWechat(req.getWechat());
        UR.setPassword(req.getPassword());
        UR.setSign(req.getSign());
        UR.setLevel((short) 0);
        UR.setIdentity(UserRecord.Identity.valueOf("USER"));
        URS.saveUR(UR.getMid(),UR.getName(),UR.getSex(),UR.getBirthday(),UR.getLevel(),UR.getSign(),UR.getCoin(),UR.getIdentity(),UR.getPassword(),UR.getQq(),UR.getWechat());
        return id;
    }

    @Override
    public boolean deleteAccount(AuthInfo auth, long mid) throws SQLException {
        if (!checkAuth(auth)) return false;
        Optional<UserRecord> opURm = URS.findById(mid);
        UserRecord URm = new UserRecord();
        Optional<UserRecord> opURa = URS.findByqq(auth.getQq());
        UserRecord URa = new UserRecord();
        if (opURm.isPresent()) URm = opURm.get();
        if (opURa.isPresent()) URa = opURa.get();
        if ((URa.getMid()!=mid)&&(URa.getIdentity()== UserRecord.Identity.USER)) return false;
        if ((URa.getIdentity()== UserRecord.Identity.SUPERUSER) && ((!opURm.isPresent()) || ((opURm.isPresent())&&((URa.getMid()!=mid)||(URm.getIdentity()== UserRecord.Identity.SUPERUSER))))) return false;
        URS.UserDelete(mid);
        return true;
    }

    @Override
    public boolean follow(AuthInfo auth, long followeeMid) throws SQLException {
        if (!checkAuth(auth)) return false;
        if (!URS.findById(followeeMid).isPresent()) return false;
        if (URS.FindFollowing(auth.getMid(), followeeMid).isPresent()) URS.DisFollowing(auth.getMid(), followeeMid);
        else URS.Following(auth.getMid(), followeeMid);
        return true;
    }

    @Override
    public UserInfoResp getUserInfo(long mid) throws SQLException {
        Optional<UserRecord> UR = URS.findById(mid);
        if (UR.isPresent()) return null;
        else {
            UserInfoResp UIR = new UserInfoResp();
            UIR.setMid(mid);
            Optional<long[]> opL;
            Optional<String[]> opS;
            opL = URS.Getfollowee(mid);
            if (opL.isPresent()) UIR.setFollower(opL.get());
            else UIR.setFollower(null);
            opL = URS.Getfollower(mid);
            if (opL.isPresent()) UIR.setFollowing(opL.get());
            else UIR.setFollowing(null);
            opS = URS.GetCollect(mid);
            if (opS.isPresent()) UIR.setCollected(opS.get());
            else UIR.setCollected(null);
            opS = URS.GetLike(mid);
            if (opS.isPresent()) UIR.setLiked(opS.get());
            else UIR.setLiked(null);
            opS = URS.GetPost(mid);
            if (opS.isPresent()) UIR.setPosted(opS.get());
            else UIR.setPosted(null);
            opS = URS.GetWatch(mid);
            if (opS.isPresent()) UIR.setWatched(opS.get());
            else UIR.setWatched(null);
            UIR.setCoin(UR.get().getCoin());
            return UIR;
        }
    }
}

package io.sustc.service.impl;

import io.sustc.Recordservice.UserRecordService;
import io.sustc.dto.AuthInfo;
import io.sustc.dto.RegisterUserReq;
import io.sustc.dto.UserInfoResp;
import io.sustc.dto.UserRecord;
import io.sustc.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Optional;

import static java.lang.Math.abs;

@Service
@Slf4j
public class UserServiceImpl implements UserService {
    public static UserRecordService URS;

    static {
        URS = new UserRecordService() {
            @Override
            public void saveUR(long mid, String name, String sex, short level, String sign, long coin, UserRecord.Identity id, String pas, String qq, String wechat) throws SQLException, SQLException {
                super.saveUR(mid, name, sex, level, sign, coin, id, pas, qq, wechat);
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

    public static long GetValidMid() {
        long id = 0;
        SecureRandom SR = new SecureRandom();
        while (true) {
            id = abs(SR.nextLong() % 999999999 + 1);
            try {
                if (!URS.findById(id).isPresent()) return id;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static AuthInfo fillMid(AuthInfo auth) {
        if (auth.getMid() == 0) {
            if (auth.getQq() != null) {
                try {
                    auth.setMid(UserServiceImpl.URS.findByqq(auth.getQq()).get().getMid());
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            } else {
                try {
                    auth.setMid(UserServiceImpl.URS.findBywechat(auth.getWechat()).get().getMid());
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return auth;
    }

    public static boolean checkAuth(AuthInfo auth) {
        boolean q = false, w = false;
        if ((auth.getMid()!=0)&&(auth.getPassword()==null)) {
            return false;
        }
        Optional<UserRecord> URm = null;
//        System.out.println(auth.getMid());
//        System.out.println(auth.getPassword());
//        System.out.println(auth.getQq());
//        System.out.println(auth.getWechat());
        if (auth.getMid() != 0) {
            try {
                URm = URS.findById(auth.getMid());
                if (URm.isPresent()) {
//                    System.out.println(URm.get().getPassword());
                    if (auth.getPassword() == null) return false;
                    else return URm.get().getPassword().equals(auth.getPassword());
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        Optional<UserRecord> URq = null;
        if (auth.getQq() != null) {
            try {
                q = true;
                URq = URS.findByqq(auth.getQq());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        Optional<UserRecord> URw = null;
        if (auth.getWechat() != null) {
            try {
                w = true;
                URw = URS.findBywechat(auth.getWechat());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        UserRecord urm = null, urq = null, urw = null;
        if (URq != null && URq.isPresent()) urq = URq.get();
        if (URw != null && URw.isPresent()) urw = URw.get();
        if ((urq == null) && (urw == null)) return false;
        if (((urq == null)&&(urw != null))||((urq != null) && (urw == null))) return true;
        return urq.getMid() == urw.getMid();
    }

    @Override
    public long register(RegisterUserReq req) {
        UserRecord UR = new UserRecord();
        String pattern = "M月d日";
        SimpleDateFormat SDF = new SimpleDateFormat(pattern);
        SDF.setLenient(false);
        long id = 0;
        AuthInfo ai = new AuthInfo();
        if (req.getPassword() == null) {
//            System.out.println("fail to register a new user : password is null or empty");
            return -1;
        }
        if (req.getName() == null) {
//            System.out.println("fail to register a new user : name is null or empty");
            return -1;
        }
        if (req.getSex() == null) {
//            System.out.println("fail to register a new user : sex is null");
            return -1;
        }
        try {
            if ((URS.findByqq(req.getQq()).isPresent()) || (URS.findBywechat(req.getWechat()).isPresent()) || (URS.findByname(req.getName()).isPresent())) {
//                System.out.println("fail to register a new user : qq or whechat or name is exist");
                return -1;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (req.getBirthday() != null) {
            try {
                SDF.parse(req.getBirthday());
            } catch (ParseException e) {
//                System.out.println("fail to register a new user : birthday is invalid");
                return -1;
            }
        }
        id = GetValidMid();
//        try {
//            output.write("successfully register a new user, the mid of the new registered user is " + id + "\n");
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
        try {
            URS.saveUR(id, req.getName(), String.valueOf(req.getSex()), (short) 0, req.getSign(), 0, UserRecord.Identity.USER, req.getPassword(), req.getQq(), req.getWechat());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return id;
    }

    @Override
    public boolean deleteAccount(AuthInfo auth, long mid) {
        if (!checkAuth(auth)) {
//            System.out.println("fail to delete a user : user information is invalid");
            return false;
        }
        if ((auth.getMid()!=0)&&(auth.getPassword()==null)) {
            return false;
        }
        try {
            if (!URS.findById(mid).isPresent()) {
//                System.out.println("fail to delete a user : cannot find a user related to mid " + mid);
                return false;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        auth = fillMid(auth);
        Optional<UserRecord> opURm = null;
        try {
            opURm = URS.findById(mid);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        UserRecord URm = new UserRecord();
        Optional<UserRecord> opURa = null;
        try {
            opURa = URS.findByqq(auth.getQq());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        UserRecord URa = new UserRecord();
        if (opURm.isPresent()) URm = opURm.get();
        if (opURa.isPresent()) URa = opURa.get();
        if ((URa.getMid() != mid) && (URa.getIdentity() == UserRecord.Identity.USER)) {
//            System.out.println("fail to delete user (mid = " + mid + ") : current user is not a superuser");
            return false;
        }
        if ((URa.getIdentity() == UserRecord.Identity.SUPERUSER) && ((!opURm.isPresent()) || ((opURm.isPresent()) && ((URa.getMid() != mid) || (URm.getIdentity() == UserRecord.Identity.SUPERUSER))))) {
//            System.out.println("fail to delete user (mid = " + mid + ") : mid is invalid or the user (mid =  " + mid + ") is a superuser");
            return false;
        }
        try {
            URS.DeleteCoin(mid);
            URS.Deletefavorite(mid);
            URS.DeleteFollowing(mid);
            URS.DeleteLike(mid);
            URS.DeleteView(mid);
            DanmuServiceImpl.DRS.Delete_danmuByMid(mid);
            List<String> bvs = URS.FindBvByOwner(mid).get();
            for (String video : bvs) {
                VideoServiceImpl.VRS.DeleteCoin(video);
                VideoServiceImpl.VRS.DeleteLike(video);
                VideoServiceImpl.VRS.DeleteView(video);
                VideoServiceImpl.VRS.DeleteFavorite(video);
                DanmuServiceImpl.DRS.Delete_danmuBybv(video);
                VideoServiceImpl.VRS.deleteVideo(video);
            }
            URS.UserDelete(mid);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
//        try {
//            output.write("successfully delete user (mid = " + mid + ")\n");
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
        return true;
    }

    @Override
    public boolean follow(AuthInfo auth, long followeeMid) {
        if (!checkAuth(auth)) {
//            System.out.println("fail to follow user (mid = " + auth.getMid() + ") : user information is invalid");
            return false;
        }
        if ((auth.getMid()!=0)&&(auth.getPassword()==null)) {
            return false;
        }
        auth = fillMid(auth);
        try {
            if (!URS.findById(followeeMid).isPresent()) {
//                System.out.println("fail to follow user (mid = " + auth.getMid() + ") : there is no user related to mid " + followeeMid);
                return false;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            if (URS.FindFollowing(auth.getMid(), followeeMid).isPresent()) {
//                output.write("successfully disfollowing user (mid = " + auth.getMid() + ")\n");
                URS.DisFollowing(auth.getMid(), followeeMid);
                return false;
            } else {
//                output.write("successfully following user (mid = " + auth.getMid() + ")\n");
                URS.Following(auth.getMid(), followeeMid);
                return true;
            }
        } catch (SQLException /*| IOException*/ e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public UserInfoResp getUserInfo(long mid) {
        Optional<UserRecord> UR = null;
        try {
            UR = URS.findById(mid);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        System.out.println(UR.isPresent());
        if (UR.isPresent()) {
//            System.out.println("fail to get user (mid = " + mid + ")'s information : there is no user related to mid " + mid);
            return null;
        } else {
            UserInfoResp UIR = new UserInfoResp();
            UIR.setMid(mid);
            Optional<long[]> opL;
            Optional<String[]> opS;
            try {
                opL = URS.Getfollowee(mid);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            System.out.println(opL.isPresent());
            if (opL.isPresent()) UIR.setFollower(opL.get());
            try {
                opL = URS.Getfollower(mid);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            System.out.println(opL.isPresent());
            if (opL.isPresent()) UIR.setFollowing(opL.get());
            try {
                opS = URS.GetCollect(mid);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            System.out.println(opS.isPresent());
            if (opS.isPresent()) UIR.setCollected(opS.get());
            try {
                opS = URS.GetLike(mid);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            System.out.println(opS.isPresent());
            if (opS.isPresent()) UIR.setLiked(opS.get());
            try {
                opS = URS.GetPost(mid);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            System.out.println(opS.isPresent());
            if (opS.isPresent()) UIR.setPosted(opS.get());
            try {
                opS = URS.GetWatch(mid);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            System.out.println(opS.isPresent());
            if (opS.isPresent()) UIR.setWatched(opS.get());
            try {
                UR = URS.findById(mid);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            UIR.setCoin(UR.get().getCoin());
//            try {
//                output.write("successfully get user (mid = " + mid + ")'s information:");
//                output.write("mid : " + UIR.getMid());
//                output.write("coin : " + UIR.getCoin());
//            } catch (IOException e) {
//                throw new RuntimeException(e);
//            }
            return UIR;
        }
    }

}

package io.sustc.service.impl;

import io.sustc.DataBaseConfig.DatabaseConfig;
import io.sustc.Recordservice.UserRecordService;
import io.sustc.dto.AuthInfo;
import io.sustc.dto.RegisterUserReq;
import io.sustc.dto.UserInfoResp;
import io.sustc.dto.UserRecord;
import io.sustc.service.UserService;
import org.springframework.stereotype.Service;

import java.io.*;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {
    public static DatabaseConfig DBC = new DatabaseConfig();
    public static UserRecordService URS;
    private BufferedWriter output;

    {
        try {
            output = new BufferedWriter(new OutputStreamWriter(new FileOutputStream("Output_for_queries.txt")));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
    
    static {
        try {
            URS = new UserRecordService(DBC) {
                @Override
                public void saveUR(long mid, String name, String sex, String bir, short level, String sign, long coin, UserRecord.Identity id, String pas, String qq, String wechat) throws SQLException, SQLException {
                    super.saveUR(mid, name, sex, bir, level, sign, coin, id, pas, qq, wechat);
                }
            };
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean checkAuth(AuthInfo auth) {
        Optional<UserRecord> URm = null;
        try {
            URm = URS.findById(auth.getMid());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        Optional<UserRecord> URq = null;
        if (auth.getQq() != null) {
            try {
                URq = URS.findByqq(auth.getQq());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        Optional<UserRecord> URw = null;
        if (auth.getWechat() != null) {
            try {
                URw = URS.findBywechat(auth.getWechat());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        UserRecord urm = null,urq = null,urw = null;
        if (URm.isPresent()) {
            urm = URm.get();
            return urm.getPassword().equals(auth.getPassword());
        }
        if (URq.isPresent()) urq = URq.get();
        if (URw.isPresent()) urw = URw.get();
        if ((!URq.isPresent())&&(!URw.isPresent())) return false;
        if (((!URq.isPresent())&&(URw.isPresent()))||((URq.isPresent())&&(!URw.isPresent()))) return true;
        return urq.getMid() == urw.getMid();
    }
    @Override
    public long register(RegisterUserReq req) {
        UserRecord UR = new UserRecord();
        String pattern = "MM月dd日";
        SimpleDateFormat SDF = new SimpleDateFormat(pattern);
        long id = 0;
        try {
            id = URS.GetTotalUsers();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        AuthInfo ai = new AuthInfo();
        if ((req.getPassword() == null) || (req.getPassword().length() == 0)) {
            System.out.println("fail to register a new user : password is null or empty");
            return -1;
        }
        if ((req.getName() == null) || (req.getName().length() == 0)){
            System.out.println("fail to register a new user : name is null or empty");
        }
        if (req.getSex() == null) {
            System.out.println("fail to register a new user : sex is null");
            return -1;
        }
        try {
            if ((URS.findByqq(req.getQq()).isPresent()) || (URS.findBywechat(req.getWechat()).isPresent()) || (URS.findByname(req.getName()).isPresent())) {
                System.out.println("fail to register a new user : qq or whechat or name is exist");
                return -1;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            SDF.parse(req.getBirthday());
        } catch (ParseException e) {
            System.out.println("fail to register a new user : birthday is invalid");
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
        try {
            URS.saveUR(UR.getMid(), UR.getName(), UR.getSex(), UR.getBirthday(), UR.getLevel(), UR.getSign(), UR.getCoin(), UR.getIdentity(), UR.getPassword(), UR.getQq(), UR.getWechat());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            output.write("successfully register a new user, the mid of the new registered user is " + id + "\n");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return id;
    }

    @Override
    public boolean deleteAccount(AuthInfo auth, long mid) {
        if (!checkAuth(auth)) {
            System.out.println("fail to delete a user : user information is invalid");
            return false;
        }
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
            System.out.println("fail to delete user (mid = " + mid + ") : current user is not a superuser");
            return false;
        }
        if ((URa.getIdentity() == UserRecord.Identity.SUPERUSER) && ((!opURm.isPresent()) || ((opURm.isPresent()) && ((URa.getMid() != mid) || (URm.getIdentity() == UserRecord.Identity.SUPERUSER))))) {
            System.out.println("fail to delete user (mid = " + mid + ") : mid is invalid or the user (mid =  " + mid +  ") is a superuser");
            return false;
        }
        try {
            URS.UserDelete(mid);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            output.write("successfully delete user (mid = " + mid + ")\n");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    @Override
    public boolean follow(AuthInfo auth, long followeeMid) {
        if (!checkAuth(auth)) {
            System.out.println("fail to follow user (mid = " + auth.getMid() + ") : user information is invalid");
            return false;
        }
        try {
            if (!URS.findById(followeeMid).isPresent()) {
                System.out.println("fail to follow user (mid = " + auth.getMid() + ") : there is no user related to mid " + followeeMid);
                return false;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            if (URS.FindFollowing(auth.getMid(), followeeMid).isPresent()) {
                output.write("successfully disfollowing user (mid = " + auth.getMid() + ")\n");
                URS.DisFollowing(auth.getMid(), followeeMid);
            }
            else {
                output.write("successfully following user (mid = " + auth.getMid() + ")\n");
                URS.Following(auth.getMid(), followeeMid);
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    @Override
    public UserInfoResp getUserInfo(long mid) {
        Optional<UserRecord> UR = null;
        try {
            UR = URS.findById(mid);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (UR.isPresent()) {
            System.out.println("fail to get user (mid = " + mid + ")'s information : there is no user related to mid " + mid);
            return null;
        }
        else {
            UserInfoResp UIR = new UserInfoResp();
            UIR.setMid(mid);
            Optional<long[]> opL;
            Optional<String[]> opS;
            try {
                opL = URS.Getfollowee(mid);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            if (opL.isPresent()) UIR.setFollower(opL.get());
            else UIR.setFollower(null);
            try {
                opL = URS.Getfollower(mid);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            if (opL.isPresent()) UIR.setFollowing(opL.get());
            else UIR.setFollowing(null);
            try {
                opS = URS.GetCollect(mid);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            if (opS.isPresent()) UIR.setCollected(opS.get());
            else UIR.setCollected(null);
            try {
                opS = URS.GetLike(mid);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            if (opS.isPresent()) UIR.setLiked(opS.get());
            else UIR.setLiked(null);
            try {
                opS = URS.GetPost(mid);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            if (opS.isPresent()) UIR.setPosted(opS.get());
            else UIR.setPosted(null);
            try {
                opS = URS.GetWatch(mid);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            if (opS.isPresent()) UIR.setWatched(opS.get());
            else UIR.setWatched(null);
            UIR.setCoin(UR.get().getCoin());
            try {
                output.write("successfully get user (mid = " + mid + ")'s information:");
                output.write("mid : " + UIR.getMid());
                output.write("coin : " + UIR.getCoin());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return UIR;
        }
    }
}

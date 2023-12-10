package io.sustc.service.impl;

import JPA.service.UserRecordService;
import io.sustc.dto.AuthInfo;
import io.sustc.dto.RegisterUserReq;
import io.sustc.dto.UserInfoResp;
import io.sustc.dto.UserRecord;
import io.sustc.service.UserService;

import java.util.Optional;

public class UserServiceImpl implements UserService {
    public static UserRecordService URS;
    public static boolean checkAuth(AuthInfo auth) {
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
    public long register(RegisterUserReq req) {
        return 0;
    }

    @Override
    public boolean deleteAccount(AuthInfo auth, long mid) {
        return false;
    }

    @Override
    public boolean follow(AuthInfo auth, long followeeMid) {
        return false;
    }

    @Override
    public UserInfoResp getUserInfo(long mid) {
        return null;
    }
}

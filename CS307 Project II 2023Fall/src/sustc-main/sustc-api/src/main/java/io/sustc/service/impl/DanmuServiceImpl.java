package io.sustc.service.impl;

import io.sustc.DataBaseConfig.DatabaseConfig;
import io.sustc.Recordservice.DanmuRecordService;
import io.sustc.dto.AuthInfo;
import io.sustc.dto.VideoRecord;
import io.sustc.service.DanmuService;
import org.springframework.stereotype.Service;

import java.io.*;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static io.sustc.service.impl.UserServiceImpl.checkAuth;
import static io.sustc.service.impl.VideoServiceImpl.checkVideoPublic;

@Service
public class DanmuServiceImpl implements DanmuService {
    public static DatabaseConfig DBC = new DatabaseConfig();
    private BufferedWriter output;

    {
        try {
            output = new BufferedWriter(new OutputStreamWriter(new FileOutputStream("Output_for_queries.txt")));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public static DanmuRecordService DRS;
    static {
        try {
            DRS = new DanmuRecordService(DBC) {
                public void saves(String bv, long mid, float time, Timestamp pt, String content, long id) throws SQLException {
                    super.saves(bv, mid, time, pt, content, id);
                }
            };
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public long sendDanmu(AuthInfo auth, String bv, String content, float time) {
        Optional<VideoRecord> v = null;
        try {
            v = VideoServiceImpl.VRS.findBybv(bv);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (!v.isPresent()) {
            try {
                output.write("fail to send danmu : there is no video related to " + bv + "\n");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return -1;
        }
        VideoRecord vr = v.get();
        if ((content == null) || (content.length() == 0)) {
            try {
                output.write("fail to send danmu : content is null or empty\n");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return -1;
        }
        if (!checkVideoPublic(vr.getPublicTime())) {
            try {
                output.write("fail to send danmu : video related to bv " + bv + " is not public\n");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return -1;
        }
        if (!checkAuth(auth)) {
            try {
                output.write("fail to send danmu : user information is invalid\n");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return -1;
        }
        Date date = new Date(System.currentTimeMillis());
        long id = 0;
        try {
            id = DRS.findAmount();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            DRS.saves(bv, auth.getMid(), time, (Timestamp) date, content, id);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            output.write("successfully send danmu, the id of tis danmu is " + id + "\n");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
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
            try {
                output.write("fail to display danmu : there is no video related to " + bv + "\n");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return null;
        }
        VideoRecord vr = v.get();
        if ((timeStart < 0) || (timeStart > vr.getDuration()) || (timeEnd < 0) || (timeEnd > vr.getDuration()) || (timeStart > timeEnd)) {
            try {
                output.write("fail to display danmu : timeStart or timeEnd is invalid (<=0 or over the duration of this video\n");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return null;
        }
        if (!checkVideoPublic(vr.getPublicTime())) {
            try {
                output.write("fail to display danmu : the video is not public\n");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return null;
        }
        try {
            output.write("successfully display danmu from startpoint " + timeStart + " to endpoint " + timeEnd + " as a list below\n");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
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
                for (long id : danmu) {
                    try {
                        output.write(id + "\n");
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
                return danmu;
            }
        } else {
            Optional<List<Long>> op = null;
            try {
                op = DRS.displayDanmuFalse(bv, timeStart, timeEnd);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            if (!op.isPresent()) return null;
            else {
                List<Long> danmu = op.get();
                for (long id : danmu) {
                    try {
                        output.write(id + "\n");
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
                return danmu;
            }
        }
    }

    @Override
    public boolean likeDanmu(AuthInfo auth, long id) {
        try {
            if (!DRS.findByid(id).isPresent()) {
                try {
                    output.write("fail to like danmu : there is no danmu related to id = " + id + "\n");
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                return false;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        if (!checkAuth(auth)) {
            try {
                output.write("fail to like danmu : user information is invalid\n");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return false;
        }
        try {
            if (!DRS.checkifExistLike(auth.getMid(), id).isPresent()) {
                try {
                    output.write("successfully like danmu (id = " + id + ")\n");
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                DRS.likedanmu(auth.getMid(), id);
            }
            else {
                try {
                    output.write("successfully dislike danmu (id = " + id + ")\n");
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                DRS.dislikedanmu(auth.getMid(), id);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return true;
    }
}

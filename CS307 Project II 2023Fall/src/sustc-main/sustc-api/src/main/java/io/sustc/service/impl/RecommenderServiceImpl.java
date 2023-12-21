package io.sustc.service.impl;

import io.sustc.Recordservice.VideoRecordService;
import io.sustc.dto.AuthInfo;
import io.sustc.dto.UserRecord;
import io.sustc.dto.VideoRecord;
import io.sustc.service.RecommenderService;
import org.springframework.stereotype.Service;

import java.io.*;
import java.sql.SQLException;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static java.lang.Math.max;

@Service
public class RecommenderServiceImpl implements RecommenderService {
    public static VideoRecordService VRS;
    private BufferedWriter output;

    {
        try {
            output = new BufferedWriter(new OutputStreamWriter(new FileOutputStream("Output_for_queries.txt")));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
    @Override
    public List<String> recommendNextVideo(String bv) {
        List<String> rec = new ArrayList<>();
        List<String> bvs = new ArrayList<>();
        List<SimpleEntry<String, Long>> Rec = new ArrayList<>();
        try {
            if (!VRS.findBybv(bv).isPresent()) {
                System.out.println("fail to recommend next video : there is no video related to " + bv);
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try {
            bvs = VRS.GetAllVideos();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        for (String s : bvs) {
            if (s.equals(bv)) continue;
            long similar = 0;
            try {
                similar = VRS.findRecommend(bv, s).get();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            Rec.add(new SimpleEntry<>(s, similar));
        }
        Collections.sort(Rec, new Comparator<SimpleEntry<String, Long>>() {
            @Override
            public int compare(SimpleEntry<String, Long> o1, SimpleEntry<String, Long> o2) {
                return (int) (o1.getValue() - o2.getValue());
            }
        });
        try {
            output.write("successfully recommend next videos as the list below:\n");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        for (int i = 0; i < max(5, Rec.size()); i++) {
            try {
                output.write(Rec.get(i).getKey() + "\b");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            rec.add(Rec.get(i).getKey());
        }
        return rec;
    }

    @Override
    public List<String> generalRecommendations(int pageSize, int pageNum) {
        if ((pageNum <= 0) || (pageSize <= 0)) {
            System.out.println("fail to get list of general recommendations : pageNum or pageSize is not a positive integer");
            return null;
        }
        List<String> bvs = null;
        try {
            bvs = VRS.GetAllVideos();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        List<SimpleEntry<String, Double>> popularity = new ArrayList<>();
        List<String> ret = new ArrayList<>();
        for (String s : bvs) {
            long view, like, coin, fav, danmu;
            double viewtime, dur;
            double pop, vrate, lrate, crate, frate, drate;
            try {
                view = VRS.GetTotalView(s).get();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            try {
                like = VRS.GetTotalLike(s).get();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            try {
                coin = VRS.GetTotalCoin(s).get();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            try {
                fav = VRS.GetTotalFavorite(s).get();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            try {
                danmu = VRS.GetTotalDanmu(s).get();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            try {
                viewtime = VRS.GetViewTime(s).get();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            try {
                dur = VRS.findBybv(s).get().getDuration();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            vrate = max(1.0 * viewtime / dur, 1.0);
            lrate = max(1.0 * like / view, 1.0);
            crate = max(1.0 * coin / view, 1.0);
            frate = max(1.0 * fav / view, 1.0);
            drate = max(1.0 * danmu / view, 1.0);
            pop = vrate + lrate + crate + frate + drate;
            popularity.add(new SimpleEntry<>(s, pop));
        }
        popularity.sort(new Comparator<SimpleEntry<String, Double>>() {
            @Override
            public int compare(SimpleEntry<String, Double> o1, SimpleEntry<String, Double> o2) {
                return (int) (o1.getValue() - o2.getValue());
            }
        });
        try {
            output.write("successfully get general recommendations as list below:\n");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        long len = popularity.size();
        if (len < (pageNum - 1) * pageSize)
            return ret;
        for (int i = (pageNum - 1) * pageSize; i < Math.min(len, pageNum * pageSize); i++) {
            try {
                output.write(popularity.get(i).getKey() + "\n");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            ret.add(popularity.get(i).getKey());
        }
        return ret;
    }

    @Override
    public List<String> recommendVideosForUser(AuthInfo auth, int pageSize, int pageNum) {
        if (!UserServiceImpl.checkAuth(auth)) {
            System.out.println("fail to recommend videos for this user: user information is invalid");
            return null;
        }
        if ((pageNum <= 0) || (pageSize <= 0)) {
            System.out.println("fail to recommend videos for this user : pageNum or pageSize is not a positive number");
            return null;
        }
        List<String> ret = new ArrayList<>();
        List<SimpleEntry<String, Long>> RecommendList = new ArrayList<>();
        List<String> videolist = new ArrayList<>();
        List<Long> view = new ArrayList<>();
        List<SimpleEntry<Long, Long>> friendsSQL = new ArrayList<>();
        List<Long> friends = new ArrayList<>();
        try {
            friendsSQL = UserServiceImpl.URS.GetFriends(auth.getMid()).get();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        for (SimpleEntry<Long, Long> pll : friendsSQL) {
            if (pll.getKey() == auth.getMid()) friends.add(pll.getValue());
            else friends.add(pll.getKey());
        }
        try {
            videolist = VRS.GetAllVideos();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        for (String video : videolist) {
            try {
                if (!VRS.findView(video, auth.getMid())) {
                    long tot = 0;
                    for (long fr : friends) {
                        if (VRS.findView(video, fr)) tot++;
                    }
                    RecommendList.add(new SimpleEntry<>(video, tot));
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        Collections.sort(RecommendList, new Comparator<SimpleEntry<String, Long>>() {
            @Override
            public int compare(SimpleEntry<String, Long> o1, SimpleEntry<String, Long> o2) {
                if (o1.getValue() > o2.getValue()) return 1;
                if (o1.getValue() < o2.getValue()) return -1;
                VideoRecord vr1;
                UserRecord ur1;
                try {
                    vr1 = VRS.findBybv(o1.getKey()).get();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                try {
                    ur1 = UserServiceImpl.URS.findById(o1.getValue()).get();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                VideoRecord vr2;
                UserRecord ur2;
                try {
                    vr2 = VRS.findBybv(o2.getKey()).get();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                try {
                    ur2 = UserServiceImpl.URS.findById(o2.getValue()).get();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                if (ur1.getLevel() > ur2.getLevel()) return 1;
                if (ur1.getLevel() < ur2.getLevel()) return -1;
                if (vr1.getPublicTime().after(vr2.getPublicTime())) return 1;
                return -1;
            }
        });
        try {
            output.write("successfully recommend videos for current user as a list below\n");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        long len = RecommendList.size();
        if (len < ((pageNum - 1) * pageSize)) return ret;
        for (int i = (pageNum - 1) * pageSize; i < Math.min(pageNum * pageSize, len); i++) {
            try {
                output.write(RecommendList.get(i).getKey() + "\n");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            ret.add(RecommendList.get(i).getKey());
        }
        return ret;
    }

    @Override
    public List<Long> recommendFriends(AuthInfo auth, int pageSize, int pageNum) {
        if (!UserServiceImpl.checkAuth(auth)) {
            System.out.println("fail to recommend friends to current user : user information is invalid");
            return null;
        }
        if ((pageNum <= 0) || (pageSize <= 0)) {
            System.out.println("fail to recommend friends to current user : pageNum or pageSize is not a positive integer");
            return null;
        }
        List<Long> ret = new ArrayList<>();
        List<Long> Users = null;
        try {
            Users = UserServiceImpl.URS.GetallUsers().get();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        List<Long> Friendpotential = new ArrayList<>();
        List<Long> Following = new ArrayList<>();
        List<SimpleEntry<Long, Long>> CheckFriends = new ArrayList<>();
        try {
            if (UserServiceImpl.URS.Getfollower(auth.getMid()).isPresent())
                Following = UserServiceImpl.URS.GetfollowerList(auth.getMid()).get();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        for (long user : Users) {
            try {
                if ((UserServiceImpl.URS.FindFollowing(user, auth.getMid()).isPresent()) || (UserServiceImpl.URS.FindFollowing(auth.getMid(), user).isPresent()))
                    continue;
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            long tot = 0;
            for (long foll : Following) {
                try {
                    if (UserServiceImpl.URS.FindFollowing(foll, user).isPresent()) tot++;
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
            CheckFriends.add(new SimpleEntry<>(user, tot));
        }
        Collections.sort(CheckFriends, new Comparator<SimpleEntry<Long, Long>>() {
            @Override
            public int compare(SimpleEntry<Long, Long> o1, SimpleEntry<Long, Long> o2) {
                if (o1.getValue() > o2.getValue()) return 1;
                if (o1.getValue() < o2.getValue()) return -1;
                try {
                    if (UserServiceImpl.URS.findById(o1.getKey()).get().getLevel() > UserServiceImpl.URS.findById(o2.getKey()).get().getLevel())
                        return 1;
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
                return -1;
            }
        });
        try {
            output.write("successfully recommend friends for current user as a list below\n");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        long len = CheckFriends.size();
        if (len < ((pageNum - 1) * pageSize)) return ret;
        for (int i = (pageNum - 1) * pageSize; i < Math.min(pageNum * pageSize, len); i++) {
            try {
                output.write(CheckFriends.get(i).getKey() + "\n");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            ret.add(CheckFriends.get(i).getKey());
        }
        return ret;
    }
}

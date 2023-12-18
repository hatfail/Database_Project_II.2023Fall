create table if not exists users
(
    mid bigint primary key,
    name varchar (32),
    sex varchar (8),
    birthday varchar (30),
    level int,
    sign varchar (1000),
    identity varchar (10),
    password varchar (30),
    coins int,
    qq varchar (12),
    wechat varchar (25)
);
create table if not exists followers(
    follower bigint,
    mid bigint,
    primary key (follower,mid)
);
create table if not exists videos(
    BV varchar (32) primary key ,
    title varchar (1000) not null,
    owner_mid bigint not null,
    owner_name varchar (32) not null,
    commit_time timestamp not null,
    review_time timestamp not null,
    public_time timestamp not null,
    duration int not null,
    description varchar (2000),
    reviewer varchar (32)
);
create table if not exists like_(
    mid bigint not null ,
    BV varchar (32) not null,
    primary key (mid,BV)
);
create table if not exists coin(
    mid bigint not null ,
    BV varchar (32) not null,
    primary key (mid,BV)
);
create table if not exists favorite(
    mid bigint not null ,
    BV varchar (32) not null,
    primary key (mid,BV)
);
create table if not exists view_(
    mid bigint not null ,
    BV varchar (32) not null,
    time numeric(9,3),
    primary key (mid,BV)
);
create table if not exists danmu(
    id bigint primary key ,
    BV varchar (32) not null,
    mid bigint not null ,
    time numeric (9,3),
    post_time timestamp not null,
    content varchar(1000)
);
create table if not exists like_danmu(
    id bigint,
    mid bigint not null,
    primary key (id,mid)
);

alter table  followers add constraint f_ukey2 foreign key (mid) references users(mid);

alter table  videos add constraint v_ukey foreign key (owner_mid) references users(mid);

alter table  like_ add constraint l_ukey foreign key (mid) references users(mid);

alter table  coin add constraint c_ukey foreign key (mid) references users(mid);

alter table  favorite add constraint fa_ukey foreign key (mid) references users(mid);

alter table  view_ add constraint vi_ukey foreign key (mid) references users(mid);

alter table  like_ add constraint l_vkey foreign key (BV) references videos(BV);

alter table  coin add constraint c_vkey foreign key (BV) references videos(BV);

alter table  favorite add constraint fa_vkey foreign key (BV) references videos(BV);

alter table  view_ add constraint vi_vkey foreign key (BV) references videos(BV);

alter table  danmu add constraint d_ukey foreign key (mid) references users(mid);

alter table  danmu add constraint d_vkey foreign key (BV) references videos(BV);

alter table  like_danmu add constraint l_dkey foreign key (id) references danmu(id);


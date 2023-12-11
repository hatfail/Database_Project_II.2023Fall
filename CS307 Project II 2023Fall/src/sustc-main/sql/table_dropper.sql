drop table if exists users cascade ;

drop table if exists videos cascade ;

drop table if exists danmu cascade ;

drop table if exists like_ cascade ;

drop table if exists coin cascade ;

drop table if exists favorite cascade ;

drop table if exists view_ cascade ;

drop table if exists followers cascade;

drop table if exists like_danmu cascade;

alter table videos drop constraint if exists v_ukey;

alter table like_ drop constraint if exists l_ukey;

alter table coin drop constraint if exists c_ukey;

alter table favorite drop constraint if exists fa_ukey;

alter table view_ drop constraint if exists vi_ukey;

alter table like_ drop constraint if exists l_vkey;

alter table coin drop constraint if exists c_vkey;

alter table favorite drop constraint if exists fa_vkey;

alter table view_ drop constraint if exists vi_vkey;

alter table danmu drop constraint if exists d_ukey;

alter table danmu drop constraint if exists d_vkey;

alter table like_danmu drop constraint if exists l_dkey;

alter table followers drop constraint if exists f_ukey2

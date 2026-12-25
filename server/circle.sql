create schema if not exists musahar;
revoke all on schema musahar from public,anon,authenticated;
create table musahar.rooms(
 code text primary key, seats int not null check(seats in(2,8)), expires bigint not null
);
create table musahar.people(
 room text references musahar.rooms on delete cascade,
 id uuid primary key default gen_random_uuid(), token uuid not null, nickname text not null,
 alarm bigint not null, awake bigint, helper uuid, helped bigint,
 unique(room,token),unique(room,nickname)
);
alter table musahar.rooms enable row level security;
alter table musahar.people enable row level security;
revoke all on all tables in schema musahar from public,anon,authenticated;
create index rooms_expire on musahar.rooms(expires);
create function musahar.exchange(op text, invite text, device uuid, nickname_in text, wake bigint, peer uuid)
returns jsonb language plpgsql security definer set search_path='' as $$
declare
 nowms bigint := floor(extract(epoch from clock_timestamp())*1000);
 r musahar.rooms;
 me musahar.people;
 other musahar.people;
 cap int;
 keycode text := upper(trim(invite));
begin
 if device is null or op is null then raise exception 'invalid';end if;
 if op in ('pair','group','join') then
  if nickname_in is null or char_length(trim(nickname_in)) not between 1 and 24 or nickname_in ~ '[[:cntrl:]]'
    or wake is null or wake<nowms-60000 or wake>nowms+93600000 then raise exception 'invalid_input';end if;
  if op in ('pair','group') then
   delete from musahar.rooms where expires<=nowms;
   keycode:=upper(substr(replace(gen_random_uuid()::text,'-',''),1,12));
   cap:=case when op='pair' then 2 else 8 end;
   insert into musahar.rooms values(keycode,cap,nowms+108000000);
  end if;
 end if;
 if op='sync' then
  select * into r from musahar.rooms where code=keycode and expires>nowms;
 else
  select * into r from musahar.rooms where code=keycode and expires>nowms for update;
 end if;
 if r.code is null then raise exception 'invalid_code';end if;
 select * into me from musahar.people where room=keycode and token=device;
 if op in ('join','pair','group') and me.id is null then
  if wake>r.expires-600000 then raise exception 'invalid_input';end if;
  if (select count(*) from musahar.people where room=keycode)>=r.seats then raise exception 'room_full';end if;
  if exists(select 1 from musahar.people where room=keycode and nickname=trim(nickname_in)) then raise exception 'name_used';end if;
  insert into musahar.people(room,token,nickname,alarm) values(keycode,device,trim(nickname_in),wake) returning * into me;
 end if;
 if me.id is null then raise exception 'not_member';end if;
 if op='leave' then
  update musahar.people set helper=null,helped=null where room=keycode and helper=me.id;
  delete from musahar.people where id=me.id;
  delete from musahar.rooms where code=keycode and not exists(select 1 from musahar.people where room=keycode);
  return '{"left":true}'::jsonb;
 elsif op='confirm' then
  update musahar.people set awake=coalesce(awake,nowms),helper=null,helped=null where id=me.id;
 elsif op='reschedule' then
  if wake is null or wake<nowms-3600000 or wake>least(r.expires-600000,nowms+93600000) then raise exception 'invalid_input';end if;
  update musahar.people set alarm=wake,awake=null,helper=null,helped=null where id=me.id and alarm<>wake;
 elsif op='nudge' then
  select * into other from musahar.people where room=keycode and id=peer;
  if me.awake is null or other.id is null or other.id=me.id or other.awake is not null
    or other.alarm+300000>nowms or other.alarm+3600000<nowms then raise exception 'not_due';end if;
  if other.helped>nowms-180000 then raise exception 'already_sent';end if;
  update musahar.people set helper=me.id,helped=nowms where id=peer;
 elsif op not in ('pair','group','join','sync') then raise exception 'unknown';end if;
 return jsonb_build_object('room',keycode,'seats',r.seats,'expires',r.expires,'now',nowms,'self',me.id,
  'members',(select jsonb_agg(jsonb_build_object('id',id,'name',nickname,'alarm',alarm,'awake',awake,'helper',helper,'helped',helped) order by awake nulls last,alarm,id)
   from musahar.people where room=keycode));
end $$;
revoke all on function musahar.exchange from public;
grant usage on schema musahar to anon;
grant execute on function musahar.exchange to anon;
create function public.musahar_circle(op text, invite text, device uuid, nickname_in text, wake bigint, peer uuid)
returns jsonb language sql security invoker set search_path='' as $$
 select musahar.exchange(op,invite,device,nickname_in,wake,peer)
$$;
revoke all on function public.musahar_circle from public,authenticated;
grant execute on function public.musahar_circle to anon;

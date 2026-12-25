create table public.sahar_daily_v1 (
 slot smallint primary key check(slot between 0 and 999),
 message_id smallint not null unique check(message_id between 0 and 999),
 reflection text check(char_length(reflection) between 12 and 330),
 published boolean not null default true
);
alter table public.sahar_daily_v1 enable row level security;
revoke all on public.sahar_daily_v1 from public, anon, authenticated;
grant select on public.sahar_daily_v1 to anon, authenticated;
create policy daily_published on public.sahar_daily_v1 for select to anon, authenticated using (published);
insert into public.sahar_daily_v1(slot,message_id) select i,i from generate_series(0,999) i;
update public.sahar_daily_v1 set reflection='حين تجد وقتًا لتقرأ، توقّف عند معنى واحد وخذه معك إلى يومك. قد تبدأ به كلمة طيبة أو مصالحة تأخّرت.' where slot=5;
update public.sahar_daily_v1 set reflection='فكّر في شخصٍ يسّر الله لك الخير على يديه. اكتب له اليوم كلمة شكر، واذكره في دعائك.' where slot=33;

create table public.sahar_messages_v301(
 id bigint generated always as identity primary key,
 kind text not null check(kind in ('Q','F','C','A','S','T','H','R','W','D')),
 source text not null default '',
 author text not null default '',
 body text not null default '',
 published boolean not null default false,
 check (length(body)<=1600 and length(source)<=350 and length(author)<=180),
 check ((kind='Q' and body='') or (kind<>'Q' and btrim(body)<>'')),
 check ((source||author||body) !~ '[[:cntrl:]]')
);
create unique index sahar_unique_msg301 on public.sahar_messages_v301
 ((case when kind='Q' then 'Q:'||source||':'||author else regexp_replace(translate(body,'أإآٱى','ااااي'),'[^ء-غف-ي0-9٠-٩]','','g') end)) where published;
alter table public.sahar_messages_v301 enable row level security;
revoke all on public.sahar_messages_v301 from public,anon,authenticated;
grant select on public.sahar_messages_v301 to anon,authenticated;
grant all on public.sahar_messages_v301 to service_role;
create policy sahar_read301 on public.sahar_messages_v301 for select to anon,authenticated using (published);
create function public.sahar_catalog_301() returns jsonb language sql stable security invoker set search_path='' as $$
select jsonb_build_object('count',count(*),'rows',jsonb_agg(kind||chr(9)||source||chr(9)||author||chr(9)||body order by id))
from public.sahar_messages_v301 where published;
$$;
revoke all on function public.sahar_catalog_301() from public;
grant execute on function public.sahar_catalog_301() to anon,authenticated,service_role;

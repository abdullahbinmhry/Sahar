import {PGlite} from '@electric-sql/pglite'
import {randomUUID} from 'node:crypto'
import assert from 'node:assert/strict'
import fs from 'node:fs'
const db=new PGlite()
await db.exec('create role anon; create role authenticated;')
await db.exec(fs.readFileSync(new URL('./circle.sql',import.meta.url),'utf8'))
await db.exec('set role anon')
let alarm=Date.now()+120000
let a=randomUUID(),b=randomUUID(),c=randomUUID()
async function rpc(op,code,device,name='A',wake=alarm,peer=null){
 const r=await db.query('select public.musahar_circle($1,$2,$3,$4,$5,$6) as state',[op,code,device,name,wake,peer])
 return r.rows[0].state
}
for(let mode of ['pair','group']){
 const room=await rpc(mode,'',a),id=room.room
 assert(!JSON.stringify(room).includes(a))
 const user=await rpc('join',id,b,'B')
 assert.equal(user.members.length,2)
 await assert.rejects(rpc('sync',id,c),/not_member/)
 await assert.rejects(db.query('select * from musahar.people'))
 if(mode=='pair')await assert.rejects(rpc('join',id,c,'C'),/room_full/)
 else {await rpc('join',id,c,'C');await rpc('confirm',id,c)}
 await rpc('confirm',id,a)
 await assert.rejects(rpc('nudge',id,a,'A',alarm,user.self),/not_due/)
 await db.exec('reset role')
 await db.query('update musahar.people set alarm=$1 where id=$2',[Date.now()-310000,user.self])
 await db.exec('set role anon')
 await rpc('nudge',id,a,'A',alarm,user.self)
 assert.equal((await rpc('sync',id,b)).members.find(m=>m.id==user.self).helper,room.self)
 await assert.rejects(rpc('nudge',id,mode=='pair'?a:c,'A',alarm,user.self),/already_sent/)
 await rpc('confirm',id,b)
 assert((await rpc('sync',id,a)).members.every(m=>m.awake&&!m.helper))
 await rpc('leave',id,b)
 await assert.rejects(rpc('sync',id,b),/not_member/)
 console.log(mode+' passed')
}
await db.close()

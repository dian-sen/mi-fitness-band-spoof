"""Extract exact packet/wire semantics; vendor disassembly is evidence-only."""
import argparse,importlib.util,json,re,struct,zipfile
from pathlib import Path
p=argparse.ArgumentParser();p.add_argument('--workspace',type=Path,required=True);p.add_argument('--apk',type=Path,required=True);p.add_argument('--evidence',type=Path,required=True);a=p.parse_args()
import dex_tables as dex
scan=dex
rows=[];lines=[]
with zipfile.ZipFile(a.apk) as z:
 for name in ['classes2.dex','classes3.dex']:
  data=z.read(name);s,t,f,m,defs=dex.load(data)
  for cl,sup,anno,fields,methods in defs:
   if cl not in ['Lvxu;','Lcom/xiaomi/fitness/watch/face/install/FaceInstallBleImpl;']:continue
   for idx,code in methods:
    sig=m[idx]
    if not re.search(r'->(M|L|b|j|preInstall)[(]',sig):continue
    inst=list(dex.instructions(data,code));row={'dex':name,'signature':sig,'codeOffset':code,'instructions':[{'offset':off,'opcode':op,'b':b,'operands':args,'resolved':dex.xop(op,args,s,t,f,m)} for off,op,b,args in inst]};rows.append(row)
    lines.append(name+' '+sig+' code_item '+hex(code));lines.extend(scan.fmt(off,op,b,args,(s,t,f,m)) for off,op,b,args in inst)
a.evidence.mkdir(parents=True,exist_ok=True);(a.evidence/'packet-semantics.json').write_text(json.dumps(rows,ensure_ascii=False,indent=2),encoding='utf8');(a.evidence/'packet-semantics.txt').write_text(chr(10).join(lines),encoding='utf8')
checks=[]
def check(label,ok,evidence):
 checks.append({'label':label,'passed':bool(ok),'evidence':evidence})
 if not ok:raise AssertionError(label+': '+str(evidence))
def body(prefix):return next(row for row in rows if row['signature'].startswith(prefix))['instructions']
writer=body('Lvxu;->j(')
check('packet e serializes as field 1 enum',writer[0]['opcode']==0x12 and writer[0]['b']==0x10 and writer[1]['resolved']==('field','Lvxu;->e:I') and writer[2]['resolved'][1].endswith('->W(II)V'),writer[:3])
check('packet f serializes as field 2 uint32',writer[3]['opcode']==0x12 and writer[3]['b']==0x20 and writer[4]['resolved']==('field','Lvxu;->f:I') and writer[5]['resolved'][1].endswith('->p0(II)V'),writer[3:6])
prepared=body('Lcom/xiaomi/fitness/watch/face/install/FaceInstallBleImpl;->preInstall(')
for field in ['e','f']:
 index=next(i for i,x in enumerate(prepared) if x['resolved']==('field','Lvxu;->'+field+':I'))
 put=prepared[index];reg=put['b']&15
 check('prepare sets packet '+field+' = 4',put['opcode']==0x59 and any(x['opcode']==0x12 and x['b']&15==reg and x['b']>>4==4 for x in prepared[max(0,index-3):index]),prepared[max(0,index-3):index+1])
parser=body('Lvxu;->M(')
check('parser constructs vxu, merges bytes with nano parser and casts vxu',any(x['opcode']==0x22 and x['resolved']==('type','Lvxu;') for x in parser) and any(x['resolved']==('call','Luzh;->f(Luzh;[B)Luzh;') for x in parser) and any(x['opcode']==0x1f and x['resolved']==('type','Lvxu;') for x in parser),parser)
merge=body('Lvxu;->L(');byoffset={x['offset']:x for x in merge};switch=next(x for x in merge if x['opcode']==0x2c)
def i32(lo,hi):
 v=lo+(hi<<16);return v-(1<<32) if v>=(1<<31) else v
payload=byoffset[switch['offset']+i32(*switch['operands'])];values=payload['operands'];count=values[0];targets={i32(*values[1+i*2:3+i*2]):switch['offset']+i32(*values[1+count*2+i*2:3+count*2+i*2]) for i in range(count)}
for tag,field in [(8,'e'),(16,'f')]:
 start=targets[tag];window=[x for x in merge if start<=x['offset']<start+16]
 check('wire tag '+str(tag)+' merges into '+field,any(x['opcode']==0x59 and x['resolved']==('field','Lvxu;->'+field+':I') for x in window),window)
result={'passed':True,'assertions':len(checks),'checks':checks,'switchTargets':targets,'methodBodies':len(rows)}
(a.evidence/'packet-semantics-checks.json').write_text(json.dumps(result,ensure_ascii=False,indent=2),encoding='utf8')
print(json.dumps({'passed':True,'assertions':len(checks),'methodBodies':len(rows),'report':str(a.evidence/'packet-semantics-checks.json')}))

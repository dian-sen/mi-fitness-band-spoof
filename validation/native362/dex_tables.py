"""Small read-only DEX tables/instruction parser for reproducible offline contract audits.
Derived from the previously inspected local audit utilities; contains no APK content.
"""
import re
import struct
import sys
import zipfile


def uleb(d, o):
    v = 0
    for n in range(5):
        b = d[o+n]
        v |= (b & 127) << (7*n)
        if not b & 128:
            return v, o+n+1
    raise ValueError(o)


def load(d):
    stn, sto, tyn, tyo, pn, po, fn, fo, mn, mo, cn, co = struct.unpack_from('<12I', d, 56)
    def strs():
        for i in range(stn):
            p = struct.unpack_from('<I', d, sto+4*i)[0]
            _, p = uleb(d,p)
            yield d[p:d.index(0,p)].decode('utf8','replace')
    s=list(strs())
    t=[s[i] for i in struct.unpack_from(f'<{tyn}I',d,tyo)]
    p=[]
    for _, ret, o in struct.iter_unpack('<III', d[po:po+pn*12]):
        args = struct.unpack_from(f'<{struct.unpack_from("<I",d,o)[0]}H',d,o+4) if o else ()
        p.append('('+''.join(t[i] for i in args)+')'+t[ret])
    f=[f'{t[a]}->{s[c]}:{t[b]}' for a,b,c in struct.iter_unpack('<HHI',d[fo:fo+fn*8])]
    m=[f'{t[a]}->{s[c]}{p[b]}' for a,b,c in struct.iter_unpack('<HHI',d[mo:mo+mn*8])]
    defs=[]
    for ci, _, sup, _, _, anno, pos, _ in struct.iter_unpack('<8I',d[co:co+cn*32]):
        methods=[]
        fields=[]
        if pos:
            counts=[]
            for _ in range(4): a,pos=uleb(d,pos);counts.append(a)
            for j,n in enumerate(counts):
                i=0
                for _ in range(n):
                    x,pos=uleb(d,pos);i+=x
                    flags,pos=uleb(d,pos)
                    if j>=2:
                        code,pos=uleb(d,pos);methods.append((i,code))
                    else:
                        fields.append(i)
        defs.append((t[ci],t[sup] if sup<len(t) else '',anno,fields,methods))
    return s,t,f,m,defs


def instructions(d,p):
    if not p: return
    n=struct.unpack_from('<I',d,p+12)[0]
    a=struct.unpack_from(f'<{n}H',d,p+16)
    i=0
    while i<n:
        w=a[i];op=w&255;b=w>>8
        if not op and b in (1,2,3):
            width=4+2*a[i+1] if b==1 else 2+4*a[i+1] if b==2 else 4+(a[i+1]*(a[i+2]+(a[i+3]<<16))+1)//2
        elif op==0x18: width=5
        elif op in (0xfa,0xfb): width=4
        elif op in (3,6,9,0x14,0x17,0x1b,0x24,0x25,0x26,0x2a,0x2b,0x2c,0xfc,0xfd) or 0x6e<=op<=0x72 or 0x74<=op<=0x78: width=3
        elif op in (2,5,8,0x13,0x15,0x16,0x19,0x1a,0x1c,0x1f,0x20,0x22,0x23,0x29,0xfe,0xff) or 0x2d<=op<=0x3d or 0x44<=op<=0x6d or 0x90<=op<=0xaf or 0xd0<=op<=0xe2: width=2
        else: width=1
        yield i,op,b,a[i+1:i+width]
        i+=width


def xop(op,a,s,t,f,m):
    if op==0x1a: return 'str',s[a[0]]
    if op==0x1b: return 'str',s[a[0]+(a[1]<<16)]
    if op in (0x1c,0x1f,0x20,0x22,0x23,0x24,0x25): return 'type',t[a[0]]
    if 0x52<=op<=0x6d: return 'field',f[a[0]]
    if 0x6e<=op<=0x72 or 0x74<=op<=0x78 or op in (0xfa,0xfb): return 'call',m[a[0]]
    return '', ''

NAMES = {
    0x00: 'nop', 0x01:'move',0x02:'move/from16',0x03:'move/16',0x07:'move-object',0x08:'move-object/from16',
    0x09:'move-object/16',0x0a:'move-result',0x0b:'move-result-wide',0x0c:'move-result-object',0x0d:'move-exception',
    0x0e:'return-void',0x0f:'return',0x10:'return-wide',0x11:'return-object',0x12:'const/4',0x13:'const/16',
    0x14:'const',0x1a:'const-string',0x1b:'const-string/jumbo',0x1c:'const-class',0x1d:'monitor-enter',
    0x1e:'monitor-exit',0x1f:'check-cast',0x20:'instance-of',0x21:'array-length',0x22:'new-instance',
    0x23:'new-array',0x24:'filled-new-array',0x25:'filled-new-array/range',0x26:'fill-array-data',
    0x27:'throw',0x28:'goto',0x29:'goto/16',0x2a:'goto/32',0x2b:'packed-switch',0x2c:'sparse-switch',
    0x32:'if-eq',0x33:'if-ne',0x34:'if-lt',0x35:'if-ge',0x36:'if-gt',0x37:'if-le',
    0x38:'if-eqz',0x39:'if-nez',0x3a:'if-ltz',0x3b:'if-gez',0x3c:'if-gtz',0x3d:'if-lez',
    0x44:'aget',0x45:'aget-wide',0x46:'aget-object',0x4b:'aput',0x4c:'aput-wide',0x4d:'aput-object',
    0x52:'iget',0x53:'iget-wide',0x54:'iget-object',0x55:'iget-boolean',0x56:'iget-byte',0x57:'iget-char',
    0x58:'iget-short',0x59:'iput',0x5a:'iput-wide',0x5b:'iput-object',0x5c:'iput-boolean',0x60:'sget',
    0x61:'sget-wide',0x62:'sget-object',0x63:'sget-boolean',0x67:'sput',0x68:'sput-wide',0x69:'sput-object',
    0x6e:'invoke-virtual',0x6f:'invoke-super',0x70:'invoke-direct',0x71:'invoke-static',0x72:'invoke-interface',
    0x74:'invoke-virtual/range',0x75:'invoke-super/range',0x76:'invoke-direct/range',0x77:'invoke-static/range',
    0x78:'invoke-interface/range'
}

def fmt(off,op,b,a,tables):
    kind,val=xop(op,a,*tables)
    name=NAMES.get(op,f'op-{op:02x}')
    regs=''
    if 0x6e<=op<=0x72:
        count=b>>4; g=b&15; word=a[1]
        regs='{'+','.join(f'v{x}' for x in [word&15,(word>>4)&15,(word>>8)&15,(word>>12)&15,g][:count])+'}'
    elif 0x74<=op<=0x78:
        regs='{'+','.join(f'v{x}' for x in range(a[1],a[1]+b))+'}'
    elif op in (0x01,0x07,0x21) or 0x32<=op<=0x37 or 0x52<=op<=0x5f or op in (0x20,0x23):
        regs=f'v{b&15}, v{b>>4}'
    elif op==0x12:
        literal=b>>4; literal=literal-16 if literal>=8 else literal
        regs=f'v{b&15}, #{literal}'
    elif op in (0x0a,0x0b,0x0c,0x0d,0x0f,0x10,0x11,0x1a,0x1b,0x1c,0x22,0x13,0x14,0x27,0x1f) or 0x38<=op<=0x3d or 0x60<=op<=0x6d:
        regs=f'v{b}'
    elif op in (0x02,0x08):
        regs=f'v{b}, v{a[0]}'
    raw=' '.join(f'{x:04x}' for x in [(b<<8)|op,*a])
    return f'  {off:04x} {raw:22s} {name:22s} {regs:24s} {kind} {val}'

import numpy as np, subprocess, os
SR=44100
rng_master=np.random.default_rng(7)
def mtof(m): return 440.0*2**((m-69)/12)
def env_pluck(n,decay): t=np.arange(n)/SR; return np.exp(-t*decay)
def tone(f,n,kind="sine"):
    t=np.arange(n)/SR; ph=2*np.pi*f*t
    if kind=="sine": return np.sin(ph)+0.25*np.sin(2*ph)+0.08*np.sin(3*ph)
    if kind=="tri": return (2/np.pi)*np.arcsin(np.sin(ph))
    if kind=="bell": return np.sin(ph)+0.5*np.sin(2.76*ph)*np.exp(-t*6)+0.3*np.sin(5.4*ph)*np.exp(-t*9)
    return np.sin(ph)
# id, bpm, root midi, progression (chord = semitone offsets), scale, melody kind, drums, duration
MAJ=[0,2,4,7,9]; MIN=[0,3,5,7,10]
P1=[[0,4,7,11],[9,12,16,19],[5,9,12,16],[7,11,14,17]]   # I vi IV V (maj7-ish)
P2=[[0,4,7,11],[5,9,12,16],[2,5,9,12],[7,11,14,17]]
P3=[[9,12,16,19],[5,9,12,16],[0,4,7,11],[7,11,14,17]]
TRACKS=[
 (1, 78,60,P1,MAJ,"bell",True ,36),
 (2, 70,62,P2,MAJ,"sine",False,40),
 (3, 90,65,P1,MAJ,"bell",True ,38),
 (4, 66,57,P3,MIN,"sine",False,34),
 (5, 62,59,P3,MIN,"bell",False,42),
 (6, 84,64,P2,MAJ,"tri" ,False,36),
 (7, 72,60,P1,MAJ,"tri" ,True ,40),
 (8,104,67,P1,MAJ,"bell",True ,32),
 (9, 68,58,P3,MIN,"sine",False,38),
 (10,60,55,P3,MIN,"bell",False,44),
 (11,112,62,P2,MAJ,"bell",True ,34),
 (12,64,60,P2,MAJ,"tri" ,True ,40),
]
def render(tid,bpm,root,prog,scale,mk,drums,dur):
    rng=np.random.default_rng(100+tid)
    N=int(dur*SR); out=np.zeros(N)
    beat=60/bpm; bar=beat*4
    nbars=int(dur/bar)+1
    for b in range(nbars):
        ch=prog[b%len(prog)]; s=int(b*bar*SR); n=int(bar*SR*1.05)
        if s>=N: break
        n=min(n,N-s); t=np.arange(n)/SR
        e=np.minimum(t/0.4,1)*np.exp(-np.maximum(t-bar*0.85,0)*6)  # pad envelope
        pad=sum(tone(mtof(root+c-12),n,"tri") for c in ch)/len(ch)
        out[s:s+n]+=0.30*pad*e
        # bass: on beats 1 and 3
        for k in (0,2):
            bs=s+int(k*beat*SR); 
            if bs>=N: continue
            bn=min(int(beat*1.8*SR),N-bs)
            out[bs:bs+bn]+=0.28*np.sin(2*np.pi*mtof(root+ch[0]-24)*np.arange(bn)/SR)*env_pluck(bn,2.2)
        # melody: eighth notes, random walk on scale
        step=beat/2
        idx=rng.integers(0,len(scale))
        for k in range(8):
            if rng.random()<0.3: continue
            idx=int(np.clip(idx+rng.integers(-2,3),0,len(scale)*2-1))
            deg=scale[idx%len(scale)]+12*(idx//len(scale))
            ms=s+int(k*step*SR)
            if ms>=N: continue
            mn=min(int(step*3.2*SR),N-ms)
            note=tone(mtof(root+12+deg),mn,mk)*env_pluck(mn,3.0 if mk!="tri" else 4.5)
            note*=np.minimum(np.arange(mn)/(0.004*SR),1)
            out[ms:ms+mn]+=0.20*note
        if drums:
            for k in range(4):
                ds=s+int(k*beat*SR)
                if ds>=N: continue
                if k in (0,2):  # soft kick
                    kn=min(int(0.18*SR),N-ds); tt=np.arange(kn)/SR
                    out[ds:ds+kn]+=0.35*np.sin(2*np.pi*(120*np.exp(-tt*25)+45)*tt)*np.exp(-tt*16)
                hs=ds+int(beat/2*SR); hn=min(int(0.05*SR),N-hs)
                if hn>0:
                    nz=rng.standard_normal(hn); nz=np.diff(nz,prepend=0)
                    out[hs:hs+hn]+=0.05*nz*np.exp(-np.arange(hn)/SR*70)
    # echo
    d=int(0.33*SR); echo=np.zeros(N); echo[d:]=out[:-d]*0.32; out=out+echo
    d2=int(0.55*SR); e2=np.zeros(N); e2[d2:]=out[:-d2]*0.18; out=out+e2
    out*=np.minimum(np.arange(N)/(0.05*SR),1)
    out*=np.minimum((N-np.arange(N))/(2.5*SR),1)
    out=out/np.max(np.abs(out))*0.85
    return out
for tr in TRACKS:
    a=render(*tr); pcm=(a*32767).astype("<i2").tobytes()
    wav=f"t{tr[0]:02d}.raw"; open(wav,"wb").write(pcm)
    mp3=f"/home/claude/PinkTune/app/src/main/res/raw/track_{tr[0]:02d}.mp3"
    subprocess.run(["ffmpeg","-y","-loglevel","error","-f","s16le","-ar",str(SR),"-ac","1","-i",wav,"-ac","2","-b:a","96k","-metadata",f"title=PinkTune demo {tr[0]}",mp3],check=True)
    os.remove(wav)
print("done")

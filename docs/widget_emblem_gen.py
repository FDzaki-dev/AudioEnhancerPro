import math,os,re,subprocess
def poly(pts,close=False): return "M"+" L".join(f"{x:.1f},{y:.1f}" for x,y in pts)+(" Z" if close else "")
def circle(x,y,r,n=28): return poly([(x+r*math.cos(i*2*math.pi/n),y+r*math.sin(i*2*math.pi/n)) for i in range(n)],True)
# emblem: (path, tebal garis (0=isi), alpha)
def sp(t,k=1.0): r=2.2*math.exp(0.17*t)*k; return (r*math.cos(t)-4, r*math.sin(t)+1)
T=[i*0.2 for i in range(0,83)]
nautilus=[(poly([sp(t) for t in T]),1.4,1),(poly([sp(t,1) for t in T[-32:]]+[sp(t,.35) for t in T[-32:]][::-1],True),0,.14)]
for i in range(9):
    t=16.4-i*0.72; a=sp(t-6.283); b=sp(t); c=sp(t-.55,.72)
    nautilus.append((f"M{a[0]:.1f},{a[1]:.1f} Q{c[0]:.1f},{c[1]:.1f} {b[0]:.1f},{b[1]:.1f}",.9,.75))
wheel=[(circle(-15,3,13),2,1),(circle(-15,3,8.5),.7,.6),(circle(-15,3,2.6),0,1)]
for i in range(5):
    a=-1.9+i*2*math.pi/5; wheel.append((f"M-15,3 L{-15+12*math.cos(a):.1f},{3+12*math.sin(a):.1f}",1.3,.85))
for i,(y,end) in enumerate([(-12,34),(-6,28),(0,21),(6,13)]):
    wheel.append((f"M-9,{y} C3,{y-3} 17,{y-4} {end},{y-8} C{end-7},{y+1} 9,{y+4} -5,{y+4} Z",0,1-i*.18))
reel=[(circle(-14,0,11),1.4,1),(circle(-14,0,3),1,1),(circle(17,3,7),1.2,.85),(circle(17,3,2),0,.85),
      ("M-14,11 C-6,11 2,4 6,6 C10,9 12,10 17,10",1,.7)]
for i in range(3):
    a=.5+i*2.094; reel.append((circle(-14+6.6*math.cos(a),6.6*math.sin(a),2.3,12),0,.55))
E={"NAUTILUS":nautilus,"WINGED_WHEEL":wheel,"TAPE_REEL":reel}
with open("app/src/main/java/com/audioenhancer/booster/WidgetEmblems.kt","w") as f:
    f.write("package com.audioenhancer.booster\n\n// Dihasilkan docs/widget_emblem_gen.py. Path hanya memakai M, L, C, Q, Z (absolut).\ninternal class EmblemStroke(val path: String, val width: Float, val alpha: Float)\n\ninternal object WidgetEmblems {\n")
    for n,l in E.items():
        f.write(f"    val {n} = listOf(\n"+",\n".join(f'        EmblemStroke("{d}", {w}f, {a:.2f}f)' for d,w,a in l)+"\n    )\n")
    f.write("}\n")
def emb(l,x,y,c,k=1):
    return f'<g transform="translate({x},{y}) scale({k})">'+"".join(f'<path d="{d}" fill="{c if w==0 else "none"}" stroke="{c if w else "none"}" stroke-width="{w}" stroke-linecap="round" opacity="{a}"/>' for d,w,a in l)+'</g>'
if os.path.exists("/home/claude/m/p.py"):
    M="/home/claude/m/"; os.chdir(M); A={};B={}
    exec(open("m.py").read().split('out=[rr')[0],A); exec(open("p.py").read().split('body="";y=18')[0],B)
    body="";y=18
    for name,fn,l,pos,cols,k in [("Obsidian Tide",B["tide"],nautilus,(226,30),("#3E5266","#8FEAF7"),1),("Racing Green",B["racing"],wheel,(206,43),("#5F7A66","#E6C873"),1),("Amber Deck",A["amber"],reel,(222,29),("#6E5A36","#FFB000"),.8)]:
        body+=B["tx"](20,y+12,name,16,"#FFFFFF");y+=24
        for on in (False,True):
            body+=f'<g transform="translate(20,{y})">{fn(on)}{emb(l,*pos,cols[on],k)}</g>';y+=94
        y+=14
    open("w.svg","w").write(f'<svg xmlns="http://www.w3.org/2000/svg" width="1200" height="{y*3}" viewBox="0 0 400 {y}"><defs>{B["defs"]}{A["defs"]}</defs><rect width="400" height="{y}" fill="#111317"/>{body}</svg>')
    subprocess.run(["node","-e","require('sharp')('w.svg').png().toFile('/mnt/user-data/outputs/Boomly_widget_skin_final.png')"],check=True)

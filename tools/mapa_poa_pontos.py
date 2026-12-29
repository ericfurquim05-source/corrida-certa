"""5.259: ponto médio de cada bairro e de cada trecho (por bairro) das ruas que passam em mais de um bairro. Acrescenta as linhas C e X em mapa_poa.tsv."""
import json,sys,collections,re,unicodedata
from shapely.geometry import shape
D,F=sys.argv[1:3]
def norm(s):
    s="".join(c for c in unicodedata.normalize("NFD",s.lower()) if unicodedata.category(c)!="Mn");return re.sub(r"\s+"," ",re.sub(r"[^a-z0-9 ]"," ",s.replace("'",""))).strip()
AL={"cel aparicio borges":"aparicio borges","montserrat":"mont serrat","passo da areia":"passo dareia"}
L=[l for l in open(F,encoding="utf-8").read().split("\n") if l and l[:2] not in("C\t","X\t")]
ID={l.split("\t")[2]:int(l.split("\t")[1]) for l in L if l.startswith("B\t")}
import glob
pol={}
for f in glob.glob(D+"/nsvia/pols_*.geojson"):
    for x in json.load(open(f))["features"]:
        n=norm(x["properties"]["info"]["nome"]);pol[ID[AL.get(n,n)]]=shape(x["geometry"]).buffer(0)
assert len(pol)==94
from shapely.strtree import STRtree
ks=list(pol);T=STRtree([pol[k] for k in ks])
S=collections.defaultdict(lambda:collections.defaultdict(list))
for f in glob.glob(D+"/via/lns_*.geojson"):
    for x in json.load(open(f))["features"]:
        g=shape(x["geometry"]);p=g.interpolate(.5,normalized=True);q=[k for k in T.query(p) if pol[ks[k]].contains(p)];b=ks[int(q[0])] if q else ks[int(T.nearest(p))]
        S[norm(x["properties"]["via"])][b].append((p.y,p.x,g.length))
out=[]
for k in sorted(pol):
    c=pol[k].representative_point();out.append(f"C\t{k}\t{c.y:.4f},{c.x:.4f}")
n=0
for r in sorted(S):
    if len(S[r])<2: continue
    ps=[]
    for b,v in sorted(S[r].items()):
        w=sum(z for _,_,z in v) or 1;ps.append(f"{b},{sum(y*z for y,_,z in v)/w:.4f},{sum(x*z for _,x,z in v)/w:.4f}")
    out.append(f"X\t{r}\t"+";".join(ps));n+=1
open(F,"w",encoding="utf-8").write("\n".join(L+out)+"\n");print(n,"ruas com mais de um bairro")
print([l for l in out if l.startswith("X\tav protasio alves\t")])

#!/usr/bin/env python3
"""5.252: todas as ruas de Porto Alegre com o bairro oficial e a faixa de números (prefeitura/DataPOA, via digital-guard/preservCutGeo-BR2021; limites dos 94 bairros LC 12.112/2016;
hospitais do OpenStreetMap). Gera assets/mapa_poa.tsv.  uso: mapa_poa.py <data/RS/PortoAlegre/_pk0018.01> <osm_escolas_saude_poa.json> <saida>"""
import json, collections, re, sys, unicodedata
from shapely.geometry import shape, Point
from shapely.strtree import STRtree
D, OSM, OUT = sys.argv[1:4]
def norm(s):
    s = "".join(c for c in unicodedata.normalize("NFD", s.lower()) if unicodedata.category(c) != "Mn"); return re.sub(r"\s+", " ", re.sub(r"[^a-z0-9 ]", " ", s.replace("'", ""))).strip()
AL = {"cel aparicio borges": "aparicio borges", "montserrat": "mont serrat", "passo da areia": "passo dareia"}
PERIGO = set("""agronomia;arquipelago;belem velho;boa vista do sul;bom jesus;campo novo;cascata;chapeu do sol;aparicio borges;costa e silva;cristal;extrema;farrapos;gloria;humaita;jardim carvalho;jardim leopoldina;lageado;lami;
lomba do pinheiro;medianeira;morro santana;mario quintana;navegantes;nonoai;parque santa fe;partenon;passo das pedras;pitinga;ponta grossa;restinga;rubem berta;santa rosa de lima;santa tereza;santo antonio;sarandi;serraria;sao caetano;
setimo ceu;teresopolis;vila jardim;vila joao pessoa;vila nova;vila sao jose""".replace("\n", "").split(";"))
bs = []
for f in ("6fe", "6fet", "6fet9"):
    for x in json.load(open(f"{D}/nsvia/pols_{f}.geojson"))["features"]:
        n = norm(x["properties"]["info"]["nome"]); bs.append((AL.get(n, n), shape(x["geometry"]).buffer(0)))
bs.sort(key=lambda b: b[0]); assert len(bs) == 94 and not PERIGO - {b[0] for b in bs}, PERIGO - {b[0] for b in bs}
T = STRtree([p for _, p in bs]); ID = {b[0]: i for i, b in enumerate(bs)}
def onde(pt):
    q = [k for k in T.query(pt) if bs[k][1].contains(pt)]; b = int(q[0]) if q else int(T.nearest(pt)); perto = -1
    if bs[b][0] not in PERIGO:
        d = [(bs[k][1].distance(pt), int(k)) for k in T.query(pt.buffer(0.0015)) if bs[k][0] in PERIGO]
        if d and min(d)[0] < 0.0013: perto = min(d)[1]  # ~130 m de um bairro perigoso
    return b, perto
ruas = collections.defaultdict(list)
for f in ("6fe", "6fes"):
    for x in json.load(open(f"{D}/via/lns_{f}.geojson"))["features"]:
        g = shape(x["geometry"]); p = x["properties"]; i = p.get("info", {}); ns = [i.get(k) or 0 for k in ("nrimpini", "nrparini", "nrimpfin", "nrparfin")]; ns = [n for n in ns if n > 0]
        ruas[norm(p["via"])].append((min(ns) if ns else 0, max(ns) if ns else 0) + onde(g.interpolate(.5, normalized=True)))
with open(OUT, "w") as o:
    for i, (n, _) in enumerate(bs): o.write(f"B\t{i}\t{n}\n")
    tot = 0
    for r in sorted(ruas):
        out = []
        for lo, hi, b, p in sorted(ruas[r]):
            if out and out[-1][2:] == [b, p] and lo > 0 and out[-1][0] > 0: out[-1][1] = max(hi, out[-1][1])
            elif [lo, hi, b, p] not in out: out.append([lo, hi, b, p])
        o.write(f"R\t{r}\t" + ";".join(",".join(map(str, e)) for e in out) + "\n"); tot += 1
    def rua(nome, num):
        c = [e for e in ruas[nome] if e[0] <= num <= e[1]] or sorted(ruas[nome], key=lambda e: abs(e[0] - num))[:1]; assert c, nome; return c[0][2:]
    P = {"shopping iguatemi": ("av joao wallig", 1800), "bourbon country": ("av tulio de rose", 80), "bourbon wallig": ("av assis brasil", 2611), "bourbon ipiranga": ("av ipiranga", 5200), "barra shopping sul": ("av diario de noticias", 300),
         "barrashoppingsul": ("av diario de noticias", 300), "pucrs": ("av ipiranga", 6681), "arena do gremio": ("av padre leopoldo brentano", 110), "beira rio": ("av padre cacique", 891), "shopping total": ("av cristovao colombo", 545),
         "praia de belas shopping": ("av praia de belas", 1181), "shopping praia de belas": ("av praia de belas", 1181), "moinhos shopping": ("r olavo barreto viana", 36)}
    lug = {}
    for n, (r, k) in P.items():
        if r not in ruas: print("sem rua", n, r, [z for z in ruas if r.split()[-1] in z][:6]); continue
        lug[n] = rua(r, k)
    for n, b in {"aeroporto": "anchieta", "salgado filho": "anchieta", "rodoviaria": "centro historico", "mercado publico": "centro historico", "parque da redencao": "farroupilha"}.items(): lug[n] = (ID[b], -1)
    for x in json.load(open(OSM))["elements"]:
        t = x.get("tags", {}); n = norm(t.get("name", "")); c = x.get("center", x)
        if n.startswith("hospital") and len(n) > 12 and "lat" in c: lug.setdefault(n, onde(Point(c["lon"], c["lat"])))
    for n in sorted(lug): o.write(f"P\t{n}\t{lug[n][0]},{lug[n][1]}\n")
print(tot, "ruas;", len(lug), "lugares;", {n: bs[v[0]][0] + (" perto " + bs[v[1]][0] if v[1] >= 0 else "") for n, v in lug.items()})

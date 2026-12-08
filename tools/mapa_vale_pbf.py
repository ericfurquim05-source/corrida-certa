#!/usr/bin/env python3
"""Plano B do mapa: lê o recorte do Vale (vale.osm.pbf, do Geofabrik) e gera o mesmo mapa_vale.tsv (ruas, bairros, lugares, centros)."""
import math, re, sys, unicodedata
import osmium
from shapely.geometry import Point, shape
from shapely import wkb as swkb
CITIES = ["Lajeado", "Estrela", "Arroio do Meio", "Cruzeiro do Sul", "Santa Clara do Sul", "Teutônia", "Colinas", "Forquetinha", "Bom Retiro do Sul", "Venâncio Aires", "Marques de Souza", "Travesseiro", "Capitão", "Westfália", "Imigrante", "Fazenda Vilanova", "Paverama", "Sério", "Canudos do Vale", "Progresso", "Pouso Novo"]
def norm(s):
    s = unicodedata.normalize("NFD", s.lower()); s = "".join(c for c in s if unicodedata.category(c) != "Mn")
    return re.sub(r"\s+", " ", re.sub(r"[^a-z0-9 ]", " ", s)).strip()
def dist(a, b):
    la = math.radians((a[0] + b[0]) / 2); return math.hypot((a[0] - b[0]) * 111.32, (a[1] - b[1]) * 111.32 * math.cos(la))
wkbf = osmium.geom.WKBFactory()
class Areas(osmium.SimpleHandler):
    def __init__(s): super().__init__(); s.cities = {}
    def area(s, a):
        t = a.tags
        if t.get("boundary") == "administrative" and t.get("admin_level") == "8" and t.get("name") in CITIES:
            try: s.cities[t.get("name")] = swkb.loads(wkbf.create_multipolygon(a), hex=True)
            except Exception as e: print("área", t.get("name"), e, file=sys.stderr)
class Feats(osmium.SimpleHandler):
    def __init__(s): super().__init__(); s.streets = []; s.pts = []
    def way(s, w):
        t = w.tags
        if "highway" in t and "name" in t:
            try: g = [(n.lat, n.lon) for n in w.nodes]
            except Exception: return
            names = []
            for k in ("name", "alt_name", "old_name", "short_name", "official_name"):
                for nm in (t.get(k) or "").split(";"):
                    if len(norm(nm)) >= 3: names.append(norm(nm))
            if g and names: s.streets.append((names, g))
        elif ("place" in t or t.get("amenity") in ("university", "college", "hospital", "bus_station", "school") or t.get("shop") in ("supermarket", "mall", "department_store")) and "name" in t:
            try: g = [(n.lat, n.lon) for n in w.nodes]
            except Exception: return
            if g: s.pts.append(("B" if "place" in t else "P", norm(t["name"]), (sum(x for x, _ in g) / len(g), sum(y for _, y in g) / len(g))))
    def node(s, n):
        t = n.tags
        if "name" not in t: return
        if "place" in t: s.pts.append(("B", norm(t["name"]), (n.location.lat, n.location.lon)))
        elif t.get("amenity") in ("university", "college", "hospital", "bus_station", "marketplace", "school") or t.get("shop") in ("supermarket", "mall", "department_store"):
            s.pts.append(("P", norm(t["name"]), (n.location.lat, n.location.lon)))
src = sys.argv[1]
A = Areas(); A.apply_file(src, locations=True)
print("cidades:", sorted(A.cities), file=sys.stderr)
F = Feats(); F.apply_file(src, locations=True)
def city_of(lat, lon):
    p = Point(lon, lat)
    for c, g in A.cities.items():
        if g.contains(p): return c
    return None
lines = []
for c, g in sorted(A.cities.items()):
    ce = g.representative_point() if not g.centroid.within(g) else g.centroid
    lines.append(f"C\t{c}\t{ce.y:.5f},{ce.x:.5f}")
streets = {}
for names, g in F.streets:
    pts = [g[0]]; acc = 0
    for a, b in zip(g, g[1:]):
        acc += dist(a, b)
        if acc >= 0.2: pts.append(b); acc = 0
    if dist(pts[-1], g[-1]) > 0.05: pts.append(g[-1])
    for p in pts:
        c = city_of(*p)
        if not c: continue
        for n in names: streets.setdefault((c, n), []).append(p)
for (c, n), pts in sorted(streets.items()):
    keep = []
    for p in pts:
        if all(dist(p, k) > 0.12 for k in keep): keep.append(p)
    lines.append(f"S\t{c}\t{n}\t" + " ".join(f"{a:.5f},{b:.5f}" for a, b in keep))
for kind, n, p in F.pts:
    c = city_of(*p)
    if c and n: lines.append(f"{kind}\t{c}\t{n}\t{p[0]:.5f},{p[1]:.5f}")
for c in sorted(A.cities): print(c, sum(1 for (cc, _) in streets if cc == c), "ruas", file=sys.stderr)
open(sys.argv[2], "w", encoding="utf-8").write("# mapa do Vale do Taquari (OpenStreetMap, ODbL, Geofabrik) gerado por tools/mapa_vale_pbf.py\n" + "\n".join(lines) + "\n")

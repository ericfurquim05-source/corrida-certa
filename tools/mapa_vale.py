#!/usr/bin/env python3
"""Gera apktool/assets/mapa_vale.tsv: ruas (pontos a cada ~200 m), bairros e centro das cidades do Vale (OpenStreetMap, Overpass)."""
import json, math, re, sys, time, unicodedata, urllib.parse, urllib.request
CITIES = ["Lajeado", "Estrela", "Arroio do Meio", "Cruzeiro do Sul", "Santa Clara do Sul", "Teutônia", "Venâncio Aires", "Colinas", "Forquetinha", "Marques de Souza", "Bom Retiro do Sul"]
EPS = ["https://overpass-api.de/api/interpreter", "https://overpass.kumi.systems/api/interpreter", "https://overpass.private.coffee/api/interpreter"]
def q(body):
    for i in range(6):
        ep = EPS[i % len(EPS)]
        try:
            req = urllib.request.Request(ep, data=urllib.parse.urlencode({"data": body}).encode(), headers={"User-Agent": "corrida-certa-mapa/1.0"})
            return json.load(urllib.request.urlopen(req, timeout=400))
        except Exception as e:
            print("overpass falhou", ep, e, file=sys.stderr); time.sleep(20)
    raise SystemExit("overpass indisponível")
def norm(s):
    s = unicodedata.normalize("NFD", s.lower()); s = "".join(c for c in s if unicodedata.category(c) != "Mn")
    return re.sub(r"\s+", " ", re.sub(r"[^a-z0-9 ]", " ", s)).strip()
def dist(a, b):
    la = math.radians((a[0] + b[0]) / 2); return math.hypot((a[0] - b[0]) * 111.32, (a[1] - b[1]) * 111.32 * math.cos(la))
def sample(geom, step=0.2):
    pts = [(g["lat"], g["lon"]) for g in geom]; out = [pts[0]]; acc = 0
    for a, b in zip(pts, pts[1:]):
        d = dist(a, b); acc += d
        if acc >= step: out.append(b); acc = 0
    if dist(out[-1], pts[-1]) > 0.05: out.append(pts[-1])
    return out
lines = []
for city in CITIES:
    area = f'area["ISO3166-2"="BR-RS"]->.rs; rel(area.rs)["boundary"="administrative"]["admin_level"="8"]["name"="{city}"]->.c; .c map_to_area->.a;'
    d = q(f'[out:json][timeout:300]; {area} .c out center tags; way(area.a)["highway"]["name"]; out tags geom;')
    streets = {}
    for e in d["elements"]:
        if e["type"] == "relation" and "center" in e: lines.append(f'C\t{city}\t{e["center"]["lat"]:.5f},{e["center"]["lon"]:.5f}')
        if e["type"] != "way" or "geometry" not in e: continue
        t = e.get("tags", {})
        for k in ("name", "alt_name", "old_name", "short_name", "official_name"):
            for nm in (t.get(k) or "").split(";"):
                n = norm(nm)
                if len(n) >= 3: streets.setdefault(n, []).extend(sample(e["geometry"]))
    for n, pts in sorted(streets.items()):
        keep = []
        for p in pts:
            if all(dist(p, k) > 0.12 for k in keep): keep.append(p)
        lines.append(f'S\t{city}\t{n}\t' + " ".join(f"{a:.5f},{b:.5f}" for a, b in keep))
    b = q(f'[out:json][timeout:300]; {area} (node(area.a)["place"~"^(suburb|neighbourhood|quarter|village|hamlet|locality|isolated_dwelling)$"]; way(area.a)["place"~"^(suburb|neighbourhood|quarter|village)$"]; rel(area.a)["place"~"^(suburb|neighbourhood|quarter|village)$"]; rel(area.a)["boundary"="administrative"]["admin_level"~"^(9|10)$"]; node(area.a)["name"]["amenity"~"^(university|college|hospital|bus_station|marketplace)$"]; way(area.a)["name"]["amenity"~"^(university|college|hospital|bus_station)$"]; node(area.a)["name"]["shop"~"^(supermarket|mall|department_store)$"]; way(area.a)["name"]["shop"~"^(supermarket|mall|department_store)$"];); out center tags;')
    for e in b["elements"]:
        t = e.get("tags", {}); nm = norm(t.get("name", ""))
        c = (e["lat"], e["lon"]) if e["type"] == "node" else (e["center"]["lat"], e["center"]["lon"]) if "center" in e else None
        if not nm or c is None: continue
        kind = "B" if ("place" in t or t.get("boundary") == "administrative") else "P"
        lines.append(f'{kind}\t{city}\t{nm}\t{c[0]:.5f},{c[1]:.5f}')
    print(city, len(streets), "ruas", file=sys.stderr); time.sleep(5)
open(sys.argv[1], "w", encoding="utf-8").write("# mapa do Vale do Taquari (OpenStreetMap, ODbL) gerado por tools/mapa_vale.py\n" + "\n".join(lines) + "\n")

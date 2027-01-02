"""5.237: version.json que o app le para se atualizar sozinho (Updater.java). Uso: version_json.py "titulo do commit"."""
import hashlib, json, os, re, sys
y = open("apktool/apktool.yml", encoding="utf-8").read()
code = int(re.search(r"versionCode: '?(\d+)", y).group(1)); name = re.search(r"versionName: '?([\d.]+)", y).group(1)
notes = re.sub(r"^[\d.]+:\s*", "", sys.argv[1] if len(sys.argv) > 1 else "")[:300]
apk = "out/CorridaCerta_Rota77.apk"; extra = {}
if os.path.exists(apk): b = open(apk, "rb").read(); extra = {"size": len(b), "sha256": hashlib.sha256(b).hexdigest()}  # 5.246
if extra and os.path.isdir("/tmp/pub"):  # 5.292: o pedaço vai junto na mesma branch; se der erro, o app baixa o inteiro
    try:
        from pedaco import gera
        g = gera(apk); open("/tmp/pub/CorridaCerta_Rota77.ccp", "wb").write(g)
        extra["patch"] = {"url": "https://raw.githubusercontent.com/ericfurquim05-source/corrida-certa/apk-rota77/CorridaCerta_Rota77.ccp?v=%d" % code, "size": len(g), "sha256": hashlib.sha256(g).hexdigest()}
    except Exception as e: print("pedaço: %s" % e, file=sys.stderr)
print(json.dumps({"versionCode": code, "versionName": name, "url": "https://raw.githubusercontent.com/ericfurquim05-source/corrida-certa/apk-rota77/CorridaCerta_Rota77.apk?v=%d" % code, "notes": notes, **extra}, ensure_ascii=False))

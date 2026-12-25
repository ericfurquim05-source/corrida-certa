"""5.237: version.json que o app le para se atualizar sozinho (Updater.java). Uso: version_json.py "titulo do commit"."""
import json, re, sys
y = open("apktool/apktool.yml", encoding="utf-8").read()
code = int(re.search(r"versionCode: '?(\d+)", y).group(1)); name = re.search(r"versionName: '?([\d.]+)", y).group(1)
notes = re.sub(r"^[\d.]+:\s*", "", sys.argv[1] if len(sys.argv) > 1 else "")[:300]
print(json.dumps({"versionCode": code, "versionName": name, "url": "https://raw.githubusercontent.com/ericfurquim05-source/corrida-certa/apk-rota77/CorridaCerta_Rota77.apk?v=%d" % code, "notes": notes}, ensure_ascii=False))

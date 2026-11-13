from pathlib import Path
import subprocess,zipfile,shutil
root=Path('work/v419'); tools=Path('work/tools')
def run(args):
 p=subprocess.run(args,capture_output=True,text=True)
 print((p.stdout+p.stderr)[-3000:])
 if p.returncode: raise RuntimeError('Build failed')
classes=[]
for name in ['Rota77Dashboard','FareColors','DashboardData','OfferTags','TagOffer99','TagPanel99','Receipt99Reader','Shot99']:
 classes += [p for p in (root/'build419/br/com/corridacerta').glob(name+'*.class') if p.stem==name or p.stem.startswith(name+'$')]

(root/'dex419').mkdir(exist_ok=True)
run(['java','-cp',str(tools/'r8.jar'),'com.android.tools.r8.D8','--min-api','26','--lib',str(tools/'android.jar'),'--classpath',str(root/'build419'),'--output',str(root/'dex419')]+[str(x) for x in classes])
with zipfile.ZipFile('deliverables/CorridaCerta_Rota77_teste.apk') as old,zipfile.ZipFile(root/'helper419.apk','w') as z:
 z.writestr('AndroidManifest.xml',old.read('AndroidManifest.xml'));z.write(root/'dex419/classes.dex','classes.dex')
run(['java','-jar',str(tools/'apktool.jar'),'d','-r','-f',str(root/'helper419.apk'),'-o',str(root/'helper419-decoded')])
dest=root/'apktool/smali/br/com/corridacerta'
for name in ['Rota77Dashboard','FareColors','DashboardData','OfferTags','TagOffer99','TagPanel99','Receipt99Reader','Shot99']:
 for p in dest.glob(name+'*.smali'):
  if p.stem==name or p.stem.startswith(name+'$'):p.unlink()
 for p in (root/'helper419-decoded/smali/br/com/corridacerta').glob(name+'*.smali'):
  if p.stem==name or p.stem.startswith(name+'$'):shutil.copy2(p,dest/p.name)
p=root/'apktool/apktool.yml';s=p.read_text().replace('versionCode: 47','versionCode: 48').replace('versionName: 4.18','versionName: 4.19');p.write_text(s)
run(['java','-jar',str(tools/'apktool.jar'),'b',str(root/'apktool'),'-o',str(root/'v419.apk')])
password=(root/'signing/senha.txt').read_text().strip()
p=subprocess.run(['java','-jar',str(tools/'signer.jar'),'--apks',str(root/'v419.apk'),'--out',str(root/'signed419'),'--ks',str(root/'signing/corridacerta-rota77.p12'),'--ksAlias','corridacerta-rota77','--ksPass',password,'--ksKeyPass',password],capture_output=True,text=True)
print((p.stdout+p.stderr).replace(password,'[REDACTED]')[-3500:]);assert p.returncode==0
run(['java','-jar',str(tools/'apktool.jar'),'d','-f',str(root/'signed419/v419-aligned-signed.apk'),'-o',str(root/'verify419')])

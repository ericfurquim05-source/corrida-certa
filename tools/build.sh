#!/usr/bin/env bash
# Compila o Corrida Certa (base apktool/smali + classes Java listadas em java-classes.txt), testa, assina e confere.
set -euo pipefail
cd "$(dirname "$0")/.."
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
[ -n "$SDK" ] || { echo "ANDROID_HOME não definido"; exit 1; }
AJ="$SDK/platforms/android-34/android.jar"
[ -f "$AJ" ] || AJ="$(ls "$SDK"/platforms/android-*/android.jar | sort -V | tail -1)"
BT="$(ls -d "$SDK"/build-tools/* | sort -V | tail -1)"
APKTOOL_VERSION=2.12.1
JSON_VERSION=20240303
echo "android.jar: $AJ"; echo "build-tools: $BT"
rm -rf out && mkdir -p out/classes out/dex out/tools out/testlib out/tests

curl -fsSL -o out/tools/apktool.jar "https://github.com/iBotPeaches/Apktool/releases/download/v${APKTOOL_VERSION}/apktool_${APKTOOL_VERSION}.jar"
# org.json real só para os testes na JVM (no aparelho o Android já traz a sua)
if ! curl -fsSL -o out/tools/json.jar "https://repo1.maven.org/maven2/org/json/json/${JSON_VERSION}/json-${JSON_VERSION}.jar"; then
  echo "Maven Central indisponível; compilando org.json do código-fonte oficial"
  git clone -q --depth 1 --branch "${JSON_VERSION}" https://github.com/stleary/JSON-java out/tools/json-src
  mkdir -p out/tools/json-classes && javac -nowarn -d out/tools/json-classes out/tools/json-src/src/main/java/org/json/*.java
  (cd out/tools/json-classes && zip -qr ../json.jar .)
fi

# 5.283: detector próprio do "comando" (Vosk, Apache 2.0): biblioteca e modelo pequeno de português, conferidos pela soma
pega() { curl -fsSL --retry 3 -o "$1" "$2"; echo "$3  $1" | sha256sum -c -; }
pega out/tools/vosk.aar https://repo1.maven.org/maven2/com/alphacephei/vosk-android/0.3.47/vosk-android-0.3.47.aar e3b82bb877753569f5e5f007807e4bc6165c34ba04e772d1df93552af0d27ffa
pega out/tools/jna.aar https://repo1.maven.org/maven2/net/java/dev/jna/jna/5.13.0/jna-5.13.0.aar 3a03daf5a7212201c3a9b44f734dfc9babb3addcb5cbfa639f9f535e887925c0
pega out/tools/modelo.zip https://alphacephei.com/vosk/models/vosk-model-small-pt-0.3.zip 6e1ce909032e1afa7a88e68a3d628ecafff302bdf195befab308826c395e93b7
for l in vosk jna; do unzip -qo out/tools/$l.aar 'jni/arm64-v8a/*' 'jni/armeabi-v7a/*' classes.jar -d out/tools/$l; mv out/tools/$l/classes.jar out/tools/$l.jar; for b in arm64-v8a armeabi-v7a; do cp out/tools/$l/jni/$b/*.so apktool/lib/$b/; done; done
rm -rf apktool/assets/vosk-pt-0.3 && unzip -q out/tools/modelo.zip -d out/tools && mv out/tools/vosk-model-small-pt-0.3 apktool/assets/vosk-pt-0.3
V="out/tools/vosk.jar:out/tools/jna.jar"

echo "== 1. Compila o Java (stubs e compile-only servem só para compilar; nunca entram no APK)"
javac -source 8 -target 8 -encoding UTF-8 -nowarn -Xlint:-options -cp "$AJ:$V" -d out/classes $(find src stubs compile-only -name '*.java')

echo "== 2. Testes de lógica (JVM, com org.json real)"
javac -encoding UTF-8 -nowarn -cp "out/tools/json.jar:$AJ:$V" -d out/testlib $(find src stubs -name '*.java')
TESTS="Fix420Test Home420Test RotaLegsTest Receipt99Test Receipt99CacheTest Rota77LedgerTest Rota77RecoveryTest Rota77ProductionTest Rota77DailyUpdateTest Rota77FinanceTest Rota77PeriodsTest EarningsSummaryTest Import418Test Rota77Nov11Test TimeBandsTest Rota77ManualAreaTest"
for t in $TESTS; do
  javac -encoding UTF-8 -nowarn -cp "out/tools/json.jar:out/testlib:$AJ:$V" -d out/tests "tests/$t.java"
  java -cp "out/tools/json.jar:out/testlib:out/tests:$AJ:$V" "$t"
done
# 5.111 (Eric, 05/12: "preciso que não aconteça erro"): TODOS os testes e simulações são obrigatórios. Se um falhar, não sai APK.
FAILED=""
for f in tests/*.java; do t="$(basename "$f" .java)"; case " $TESTS " in *" $t "*) continue;; esac
  if javac -encoding UTF-8 -nowarn -cp "out/tools/json.jar:out/testlib:$AJ:$V" -d out/tests "$f" && java -Dfile.encoding=UTF-8 -cp "out/tools/json.jar:out/testlib:out/tests:$AJ:$V" "$t" >out/tests/$t.log 2>&1; then echo "ok $t: $(tail -1 out/tests/$t.log)"; else echo "FALHOU $t:"; tail -30 out/tests/$t.log; FAILED="$FAILED $t"; fi
done
if [ -n "$FAILED" ]; then echo "== TESTES FALHARAM:$FAILED — APK NÃO GERADO"; exit 1; fi

echo "== 3. Converte as classes Java do app (java-classes.txt) em dex"
CLASSES=()
while read -r name; do [ -n "$name" ] || continue
  for f in out/classes/br/com/corridacerta/"$name".class out/classes/br/com/corridacerta/"$name"\$*.class; do [ -f "$f" ] && CLASSES+=("$f"); done
  if ls apktool/smali/br/com/corridacerta/"$name".smali >/dev/null 2>&1; then echo "ERRO: $name existe em smali e em Java"; exit 1; fi
done < java-classes.txt
"$BT/d8" --min-api 26 --lib "$AJ" --classpath out/classes --output out/dex "${CLASSES[@]}" out/tools/vosk.jar out/tools/jna.jar

echo "== 4. Monta o APK a partir da base smali e acrescenta o dex das classes Java"
java -jar out/tools/apktool.jar b apktool -o out/unsigned.apk
cp out/dex/classes.dex out/classes2.dex
(cd out && zip -q unsigned.apk classes2.dex)

echo "== 5. Alinha, assina com a chave do app e confere"
"$BT/zipalign" -p -f 4 out/unsigned.apk out/aligned.apk
"$BT/apksigner" sign --ks signing/corridacerta-rota77.p12 --ks-type PKCS12 --ks-key-alias corridacerta-rota77 --ks-pass file:signing/senha.txt --out out/CorridaCerta_Rota77.apk out/aligned.apk
"$BT/apksigner" verify --print-certs out/CorridaCerta_Rota77.apk | grep -i "SHA-256" | tee out/cert.txt
grep -qi "d72819494dbce759f99e9c63be285d08495aa567e12f38f18474c62371e41022" out/cert.txt || { echo "ERRO: assinatura diferente da chave do app"; exit 1; }
"$BT/aapt2" dump badging out/CorridaCerta_Rota77.apk | grep -E "^package:" | tee out/badging.txt
unzip -l out/CorridaCerta_Rota77.apk | grep -E "classes[0-9]*\.dex"
ls -la out/CorridaCerta_Rota77.apk

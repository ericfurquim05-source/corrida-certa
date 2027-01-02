"""5.292: gera o pedaço da atualização (Pedaco.java): tudo que muda a cada versão, e a lista do que o celular copia do app instalado. Uso: pedaco.py novo.apk saida.ccp"""
import gzip, struct, sys, zipfile
# Muda em toda versão: vai inteiro. Arquivo pequeno (menos de 200 bytes) também, sai mais barato que o nome.
def muda(i): return i.filename in ("classes2.dex", "AndroidManifest.xml") or i.filename.startswith("META-INF/") or i.compress_size < 200
def gera(apk):
    b = open(apk, "rb").read(); out = [struct.pack(">I", 0x43435031)]; pos = 0
    def lit(a, z):
        if z > a: out.append(struct.pack(">BI", 0, z - a)); out.append(b[a:z])
    for i in sorted(zipfile.ZipFile(apk).infolist(), key=lambda x: x.header_offset):
        if muda(i): continue
        n, e = struct.unpack("<HH", b[i.header_offset + 26:i.header_offset + 30]); s = i.header_offset + 30 + n + e; nome = i.filename.encode()
        lit(pos, s); out.append(struct.pack(">BH", 1, len(nome)) + nome + struct.pack(">II", i.CRC, i.compress_size)); pos = s + i.compress_size
    lit(pos, len(b)); out.append(b"\x02"); return gzip.compress(b"".join(out), 9, mtime=0)
if __name__ == "__main__": open(sys.argv[2], "wb").write(gera(sys.argv[1]))

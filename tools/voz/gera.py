"""Gera falas em português (3 vozes) com barulho de carro para o teste do Ouvido."""
import glob,subprocess,random,numpy as np,soundfile as sf,os
from scipy.signal import resample_poly
HZ=16000; random.seed(7); np.random.seed(7); os.makedirs('w',exist_ok=True)
pos=['fase um','fase dois','fase três','cortar a internet','cortar internet','religar a internet','quanto fiz hoje','ler mensagens','ligar noventa e nove','desligar rota','gravar','aceitar corrida','recusar corrida','pode aceitar','pode recusar','aceitar rota','']
livre=['mandar mensagem para a Karina dizendo que estou chegando','abrir o uber','ir para a rua Bento Gonçalves','socorro']
nomes=[('a','esposa'),('a','mãe'),('o','pai'),('a','irmã'),('a','sogra'),('a','Karina'),('o','João'),('o','Marcos'),('o','amor'),('a','FORA Sandra'),('o','FORA Wellington'),('o','FORA Rodrigo'),('a','FORA Patrícia')]
caudas=['',', tô chegando em dez minutos',' dizendo que já tô indo pra casa',' que hoje eu vou me atrasar um pouco, pode jantar sem mim']
neg=[l.strip() for l in open('tools/voz/conversas.txt') if l.strip()]
def tts(v,t):
    subprocess.run(['python','-m','piper','-m',v,'-f','x.wav','--length-scale',str(random.choice([0.9,1.0,1.15]))],input=t.encode(),check=True,capture_output=True)
    a,h=sf.read('x.wav',dtype='float32'); a=resample_poly(a,HZ,h) if h!=HZ else a; return a/(np.sqrt(np.mean(a**2))+1e-9)*0.06
def carro(n):
    f=np.fft.rfft(np.random.randn(n)); k=np.fft.rfftfreq(n,1/HZ); x=np.fft.irfft(f/np.maximum(k,60)**0.8,n); return x/np.sqrt(np.mean(x**2))
n=0; m=open('w/lista.txt','w')
for v in sorted(glob.glob('*.onnx')):
    for tipo,L in (('POS',pos),('LIVRE',livre),('NEG',neg),('NOME',[a+'#'+x+'#'+c for a,x in nomes for c in caudas]),('SO',[a+'#'+x+'#' for a,x in nomes])):
        for t in L:
            q=t.split('#') if '#' in t else None; verbo=random.choice(['mandar','enviar'])
            f=(('comando, '+verbo+' mensagem para '+q[0]+' ' if tipo=='NOME' else random.choice(['',q[0]+' ','para '+q[0]+' ']))+q[1].replace('FORA ','')+q[2]) if q else t if tipo=='NEG' else 'comando, '+t if t else 'comando'; partes=[tts(v,f)]
            if tipo=='POS' and t: partes.append(np.concatenate([tts(v,'comando'),np.zeros(int(HZ*random.choice([0.5,1.0,1.8]))),tts(v,t)]))  # com pausa no meio, como ele fala
            for pi,a0 in enumerate(partes):
                for snr in (40,10,4):
                    a=np.concatenate([np.zeros(HZ*2),a0,np.zeros(HZ*3)]); a=a+carro(len(a))*0.06*10**(-snr/20); (np.clip(a,-1,1)*32767).astype('<i2').tofile('w/%d.pcm'%n); m.write('%d|%s|%s|%d|%d|%s\n'%(n,tipo,v[6:12],snr,pi,t)); n+=1

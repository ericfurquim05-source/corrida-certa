package br.com.corridacerta;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 5.172 (Eric, 10/12 00:07, vídeo das "Áreas de corridas" da Gentilly): áreas desenhadas no mapa com o dedo.
 * Vale onde a corrida TERMINA (destino). Verde = aceita com a regra mais baixa (a da volta pro centro, R$1,60/km, no pico também).
 * Rosa = local da lista (R$2,80 por km rodado e R$10; nunca X só pelo lugar, igual aos bairros desde a 5.170). Rosa por cima de verde: vale a rosa.
 * O destino vira ponto pelo mapa de ruas do app (sem internet); sem achar a rua, a área não decide nada e vale a regra normal.
 */
public final class Areas {
    private Areas() {}
    public static final String PREF = "areas_json", PREF_ON = "areas_on";
    public static final String VERDE = "verde", ROSA = "rosa";

    public static final class Area { public String type = VERDE, name = ""; public double[][] pts = new double[0][]; }

    // ---------- puras (testadas) ----------
    public static List<Area> parse(String json) {
        List<Area> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(json == null || json.trim().isEmpty() ? "[]" : json);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.optJSONObject(i); if (o == null) continue; JSONArray p = o.optJSONArray("p"); if (p == null || p.length() < 3) continue;
                Area ar = new Area(); ar.type = ROSA.equals(o.optString("t")) ? ROSA : VERDE; ar.name = o.optString("n", ar.type);
                ar.pts = new double[p.length()][];
                for (int k = 0; k < p.length(); k++) { JSONArray q = p.optJSONArray(k); ar.pts[k] = new double[]{q.optDouble(0), q.optDouble(1)}; }
                out.add(ar);
            }
        } catch (Throwable ignored) { }
        return out;
    }
    /** Ponto dentro do polígono (pts = {lat, lon}), pelo método do raio. */
    public static boolean inside(double[][] pts, double lat, double lon) {
        boolean in = false;
        for (int i = 0, j = pts.length - 1; i < pts.length; j = i++) {
            double yi = pts[i][0], xi = pts[i][1], yj = pts[j][0], xj = pts[j][1];
            if (((yi > lat) != (yj > lat)) && (lon < (xj - xi) * (lat - yi) / (yj - yi) + xi)) in = !in;
        }
        return in;
    }
    /** A área onde cai o ponto: rosa vence verde; null = fora de todas. */
    public static Area at(List<Area> areas, double lat, double lon) {
        Area green = null;
        for (Area a : areas) if (inside(a.pts, lat, lon)) { if (ROSA.equals(a.type)) return a; if (green == null) green = a; }
        return green;
    }
    public static String summary(List<Area> areas) { int v = 0, r = 0; for (Area a : areas) if (ROSA.equals(a.type)) r++; else v++; return v + (v == 1 ? " verde" : " verdes") + " e " + r + (r == 1 ? " rosa" : " rosas"); }

    // ---------- no celular ----------
    public static volatile List<Area> sim; // testes
    private static volatile List<Area> cache; private static volatile String cacheJson;
    public static List<Area> load(Context c) {
        if (c == null) c = CopilotService.instance;
        if (c == null) return sim != null ? sim : new ArrayList<>();
        try {
            android.content.SharedPreferences p = Store.prefs(c);
            if (!p.getBoolean(PREF_ON, true)) return new ArrayList<>();
            String js = p.getString(PREF, "[]");
            if (!js.equals(cacheJson)) { cache = parse(js); cacheJson = js; }
            return cache;
        } catch (Throwable t) { return new ArrayList<>(); }
    }
    /** Ponto do destino pelo mapa de ruas (sem internet), ou null. */
    public static double[] destPoint(String raw) {
        try {
            Context c = CopilotService.instance; if (c != null) Mapa.ensure(c);
            String here = Geo.live() ? Mapa.cityNear(Geo.lat, Geo.lon) : null; if (here == null) here = "Lajeado";
            Geo.Trip t = Geo.parse(raw); double[] p = null;
            if (t != null && !t.dest.isEmpty()) p = Mapa.point(t.dest, here);
            if (p == null) { List<String> ad = Mapa.addresses(raw); if (ad.size() >= 2) p = Mapa.point(ad.get(ad.size() - 1), here); }
            return p != null && (p.length < 3 || p[2] <= 2.0) ? p : null;
        } catch (Throwable t) { return null; }
    }
    /** Área do destino da corrida, ou null. */
    public static Area destArea(String raw) {
        List<Area> as = load(null); if (as.isEmpty() || raw == null) return null;
        double[] p = destPoint(raw); return p == null ? null : at(as, p[0], p[1]);
    }
    /** Para a lista (Alertas.blockReason): "Área rosa: nome" ou null. */
    public static String pinkReason(String raw) { Area a = destArea(raw); return a != null && ROSA.equals(a.type) ? "Área rosa: " + a.name : null; }
    /** Para a regra da volta (VoltaCentro.applies): "área verde: nome" ou null. */
    public static String greenReason(String raw) { Area a = destArea(raw); return a != null && VERDE.equals(a.type) ? "área verde: " + a.name : null; }

    // ---------- tela do mapa ----------
    public static void open(final Activity act, final Runnable onClose) {
        try {
            final Dialog d = new Dialog(act, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
            final WebView w = new WebView(act);
            WebSettings s = w.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true);
            w.setWebViewClient(new WebViewClient());
            final android.content.SharedPreferences p = Store.prefs(act);
            w.addJavascriptInterface(new Object() {
                @JavascriptInterface public String load() { return p.getString(PREF, "[]"); }
                @JavascriptInterface public String zonas() { return Zonas.json(act); } // 5.175: o que o app aprendeu sozinho
                @JavascriptInterface public String dest() { return Destino.json(act); } // 5.191: destino definido
                @JavascriptInterface public void setDest(double lat, double lon) { Destino.set(act, lat, lon); }
                @JavascriptInterface public void destOff() { Destino.off(act, "desligado no mapa"); }
                @JavascriptInterface public void save(String js) { p.edit().putString(PREF, js == null ? "[]" : js).apply(); try { Trail.log(act.getFilesDir(), "areas", "áreas salvas: " + summary(parse(js))); } catch (Throwable ignored) { } }
                @JavascriptInterface public void close() { act.runOnUiThread(() -> { try { d.dismiss(); } catch (Throwable ignored) { } if (onClose != null) onClose.run(); }); }
            }, "Android");
            double lat = Geo.live() ? Geo.lat : VoltaCentro.CENTRO_LAT, lon = Geo.live() ? Geo.lon : VoltaCentro.CENTRO_LON;
            w.loadDataWithBaseURL("https://corridacerta.app/", html(lat, lon), "text/html", "UTF-8", null);
            d.setContentView(w); d.setOnDismissListener(x -> { try { w.destroy(); } catch (Throwable ignored) { } });
            d.show();
        } catch (Throwable t) { android.widget.Toast.makeText(act, "Não abriu o mapa: " + t, android.widget.Toast.LENGTH_LONG).show(); }
    }

    static String html(double lat, double lon) {
        return "<!doctype html><html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no'>"
            + "<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/leaflet.min.css'>"
            + "<script src='https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/leaflet.min.js'></script>"
            + "<style>html,body{margin:0;height:100%;background:#0b1322;font-family:sans-serif;color:#f1f5f9}#m{position:absolute;top:56px;bottom:184px;left:0;right:0}"
            + "#top{position:absolute;top:0;left:0;right:0;height:56px;display:flex;align-items:center;padding:0 14px;background:#0b1322;box-sizing:border-box}"
            + "#top b{font-size:18px;flex:1}#hint{position:absolute;top:56px;left:0;right:0;z-index:999;background:rgba(11,19,34,.88);font-size:13px;padding:8px 14px;color:#fde68a}"
            + "#bar{position:absolute;bottom:0;left:0;right:0;height:184px;background:#0b1322;display:grid;grid-template-columns:1fr 1fr;gap:8px;padding:10px;box-sizing:border-box}"
            + "button{border:0;border-radius:14px;font-size:16px;font-weight:bold;padding:0 8px;color:#0b1322}.v{background:#4ade80}.r{background:#f9a8d4}.g{background:#1b2a45;color:#f1f5f9}.d{background:#60a5fa;grid-column:1/3}.on{outline:3px solid #facc15}"
            + "#ok{background:#facc15;color:#0b1322;border:0;border-radius:12px;font-weight:bold;font-size:15px;padding:8px 14px}</style></head><body>"
            + "<div id='top'><b>Áreas no mapa</b><button id='ok'>Pronto</button></div><div id='m'></div><div id='hint'></div>"
            + "<div id='bar'><button class='v' id='bv'>✏ Desenhar verde</button><button class='r' id='br'>✏ Desenhar rosa</button>"
            + "<button class='g' id='bd'>🗑 Apagar uma</button><button class='g' id='bc'>Limpar tudo</button><button class='d' id='bdst'>📍 Destino definido</button></div>"
            + "<script>(function(){"
            + "var A=[];try{A=JSON.parse(Android.load())||[]}catch(e){A=[]}"
            + "var H=document.getElementById('hint');function hint(t){H.textContent=t}"
            + "var base='Verde: termina ali, aceita a partir de R$1,60/km. Rosa: termina ali, só com R$2,80/km e R$10. Vale o destino da corrida.';hint(base);"
            + "document.getElementById('ok').onclick=function(){try{Android.save(JSON.stringify(A))}catch(e){}Android.close()};"
            + "if(!window.L){hint('Sem internet para carregar o mapa. Tente de novo com internet.');return;}"
            + "var map=L.map('m',{zoomControl:false}).setView([" + String.format(Locale.ROOT, "%.6f,%.6f", lat, lon) + "],14);"
            + "L.tileLayer('https://{s}.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}{r}.png',{subdomains:'abcd',maxZoom:19,attribution:'© OpenStreetMap © CARTO'}).addTo(map);"
            + "var G=L.layerGroup().addTo(map),mode='',del=false,clr=0;"
            + "try{var Z=JSON.parse(Android.zonas())||[];Z.forEach(function(z){if(z.k==0)return;L.rectangle([[z.b[0],z.b[1]],[z.b[2],z.b[3]]],{color:z.k<0?'#f97316':'#22d3ee',weight:1,fillOpacity:.18,dashArray:'4',interactive:false}).addTo(map).bindTooltip((z.k<0?'Zona seca: ':'Zona boa: ')+z.r+' ofertas/h ('+z.m+' min)')});"
            + "if(Z.length)base+=' Quadrados laranja = zona seca, azul = zona boa (o app aprendeu sozinho).';hint(base)}catch(e){}"
            + "function col(t){return t=='rosa'?'#ec4899':'#16a34a'}"
            + "function draw(){G.clearLayers();A.forEach(function(a,i){var pg=L.polygon(a.p,{color:col(a.t),weight:2,fillOpacity:.32}).addTo(G);pg.bindTooltip(a.n,{permanent:false});"
            + "pg.on('click',function(){if(!del)return;A.splice(i,1);save();draw();del=false;setMode('');hint('Área apagada. '+base)})})}"
            + "function save(){try{Android.save(JSON.stringify(A))}catch(e){}}"
            + "function setMode(m){mode=m;document.getElementById('bv').className='v'+(m=='verde'?' on':'');document.getElementById('br').className='r'+(m=='rosa'?' on':'');"
            + "if(m){map.dragging.disable();hint('Desenhe com o dedo em volta da área '+m+'. Solte para fechar.')}else{map.dragging.enable()}}"
            + "document.getElementById('bv').onclick=function(){del=false;setMode(mode=='verde'?'':'verde');if(!mode)hint(base)};"
            + "document.getElementById('br').onclick=function(){del=false;setMode(mode=='rosa'?'':'rosa');if(!mode)hint(base)};"
            + "document.getElementById('bd').onclick=function(){setMode('');del=!del;hint(del?'Toque na área que quer apagar.':base)};"
            + "var bc=document.getElementById('bc');bc.onclick=function(){setMode('');if(clr&&Date.now()-clr<4000){A=[];save();draw();clr=0;bc.textContent='Limpar tudo';hint('Todas as áreas apagadas.')}else{clr=Date.now();bc.textContent='Toque de novo';hint('Toque de novo em \"Limpar tudo\" para apagar todas as áreas.');setTimeout(function(){bc.textContent='Limpar tudo'},4000)}};"
            + "var el=map.getContainer(),pts=[],line=null;"
            + "function ll(t){var r=el.getBoundingClientRect();return map.containerPointToLatLng(L.point(t.clientX-r.left,t.clientY-r.top))}"
            + "el.addEventListener('touchstart',function(e){if(!mode||e.touches.length>1)return;e.preventDefault();pts=[ll(e.touches[0])];line=L.polyline(pts,{color:col(mode),weight:3}).addTo(map)},{passive:false});"
            + "el.addEventListener('touchmove',function(e){if(!mode||!line)return;e.preventDefault();var p=ll(e.touches[0]);var q=pts[pts.length-1];"
            + "if(map.latLngToContainerPoint(p).distanceTo(map.latLngToContainerPoint(q))>6){pts.push(p);line.setLatLngs(pts)}},{passive:false});"
            + "el.addEventListener('touchend',function(e){if(!mode||!line)return;e.preventDefault();map.removeLayer(line);line=null;"
            + "if(pts.length>=3){var n=A.filter(function(a){return a.t==mode}).length+1;A.push({t:mode,n:(mode=='rosa'?'Rosa ':'Verde ')+n,p:pts.map(function(x){return[+x.lat.toFixed(6),+x.lng.toFixed(6)]})});save();draw();hint('Área '+mode+' salva. '+base)}"
            + "else hint('Desenho muito pequeno. Tente de novo.');setMode('')},{passive:false});"
            + "var D={on:false};try{D=JSON.parse(Android.dest())||{on:false}}catch(e){}var dm=null,pick=false,bd2=document.getElementById('bdst');"
            + "function dshow(){if(dm){map.removeLayer(dm);dm=null}if(D.lat!=null){dm=L.circleMarker([D.lat,D.lon],{radius:11,color:'#1d4ed8',weight:3,fillColor:'#60a5fa',fillOpacity:D.on?.9:.3}).addTo(map).bindTooltip(D.on?'Destino definido (ligado)':'Destino (desligado)')}"
            + "bd2.textContent=pick?'Toque no mapa onde quer chegar':D.on?'📍 Destino ligado • toque p/ desligar':'📍 Destino definido'}"
            + "bd2.onclick=function(){setMode('');del=false;if(D.on){try{Android.destOff()}catch(e){}D.on=false;pick=false;hint('Destino desligado. '+base)}else{pick=!pick;hint(pick?'Toque no mapa no ponto onde quer chegar (casa, eletroposto, centro). Corrida que não leva pra lá só com R$2,80/km.':base)}dshow()};"
            + "map.on('click',function(e){if(!pick)return;pick=false;D={on:true,lat:+e.latlng.lat.toFixed(6),lon:+e.latlng.lng.toFixed(6)};try{Android.setDest(D.lat,D.lon)}catch(x){}dshow();hint('Destino ligado: na 99 e no Rota, corrida que não chega perto daqui só com R$2,80/km. Desliga sozinho ao chegar.')});"
            + "dshow();"
            + "draw();"
            + "})();</script></body></html>";
    }
}

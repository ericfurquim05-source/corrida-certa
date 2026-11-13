import br.com.corridacerta.*;import java.nio.file.*;import org.json.*;
public class Rota77Nov11Test{
 public static void main(String[] args)throws Exception{
  java.io.File d=Files.createTempDirectory("nov11").toFile();Rota77Ledger l=new Rota77Ledger(d);
  String old=l.observe("789318775","original offer",1794388140000L,1040,0);
  l.importRequestedNov11();JSONArray rows=l.snapshot().getJSONArray("offers");if(rows.length()!=3)throw new AssertionError("duplicate order");long total=0;for(int i=0;i<3;i++)total+=rows.getJSONObject(i).optLong("paid_cents");if(total!=4370)throw new AssertionError("total");
  if(!rows.getJSONObject(0).getString("id").equals(old))throw new AssertionError("identity");
  l=new Rota77Ledger(d);l.importRequestedNov11();if(l.snapshot().getJSONArray("offers").length()!=3)throw new AssertionError("restart duplicated");
  if(!l.snapshot().optBoolean("import_eric_morning_20261111_v47"))throw new AssertionError("marker");
  if(Rota77Policy.areaRateAllowed(2.20) || Rota77Policy.areaRateAllowed(Double.NaN) || !Rota77Policy.areaRateAllowed(2.21))throw new AssertionError("area boundary");
  System.out.println("6 Nov11 import checks passed");
 }
}

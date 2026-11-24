import br.com.corridacerta.*;
/** 4.40: conta do "Meu carro e meta" bate com a do app de referência (prints do motorista, 17/11). */
public class CarPlan440Test {
    static int n; static void ok(boolean b,String m){n++;if(!b)throw new AssertionError(m);}
    static boolean near(double a,double b,double t){return Math.abs(a-b)<=t;}
    public static void main(String[] a){
        CarPlan p=new CarPlan();
        p.type="alugado";p.period="dia";p.costCents=21000;p.rentDays=26;p.energy="eletrico";
        p.kmPerDay=330;p.workMask=0x7f;p.hoursPerDay=14;p.goalCents=500000;p.appFeeCents=0;p.minAcceptCents=100;
        p.priceCents=169;p.consumption=169/22.1446; // R$ 0,2214/km como no print
        ok(near(p.kmMonth(),10002,1),"km/mês 10.002");
        ok(near(p.rentMonthly(),5460,0.01),"aluguel 5.460");
        ok(near(p.fuelMonthly(),2214.93,1),"recarga 2.214,93");
        ok(near(p.costsMonthly(),7674.93,1),"custos 7.674,93");
        ok(near(p.costPerKm(),0.77,0.005),"custo 0,77/km");
        ok(p.greenCents()==127,"aceite acima de 1,27: "+p.greenCents());
        ok(near(p.dailyGoal(),418.18,0.5),"meta diária 418,18");
        ok(near(p.revenueMonthly()/p.hoursMonth(),29.87,0.05),"ganho/hora 29,87");
        ok(near(p.costsMonthly()/p.hoursMonth(),18.09,0.05),"custo/hora 18,09");
        ok(p.yellowCents()==77,"amarelo a partir de 0,77: "+p.yellowCents());
        ok(near(p.monthlyProfit(1.70),17003.4-7674.93,2),"sobra com 1,70");
        // folga no domingo: menos km, custo por km sobe
        p.workMask=0x3f; ok(p.daysPerWeek()==6 && p.costPerKm()>0.77,"6 dias");
        // diária de 30 dias e mensalidade do Rota entram nos custos
        p.workMask=0x7f;p.rentDays=30;p.appFeeCents=15000; ok(near(p.costsMonthly(),6300+150+2214.93,1),"30 diárias + mensalidade");
        ok(p.problem()==null,"plano válido"); p.workMask=0; ok(p.problem()!=null,"sem dias");
        // 4.41: mínimo que o motorista aceita, gasto diário com comida e recargas do elétrico
        p.workMask=0x7f;p.minAcceptCents=150; ok(p.greenCents()==150,"verde nunca abaixo de 1,50: "+p.greenCents());
        double before=p.costsMonthly(); p.dailyCostCents=4000; ok(near(p.costsMonthly()-before,40*7*4.33,0.5),"comida R$40 por dia trabalhado");
        p.rangeKm=290;p.rangeMarginPct=20;p.chargeMinutes=40;p.kmPerDay=330; ok(near(p.usableRange(),232,0.01),"232 km por carga");
        ok(near(p.chargesPerDay(),330/232.0,0.001) && near(p.chargeMinutesPerDay(),330/232.0*40,0.01),"recargas por dia");
        p.energy="gasolina"; ok(Double.isNaN(p.chargesPerDay()),"sem recarga na gasolina");
        FareColors.set(127,77); ok(FareColors.band(1.27,false)==2 && FareColors.band(1.26,false)==1 && FareColors.band(0.76,false)==0,"semáforo aplicado");
        FareColors.set(181,151);
        // 4.45: negociação nunca pede menos que o mínimo (R$1,70/km), mesmo com aceite a partir de R$1,50
        RotaNegociaPolicy.acceptRateCents=150;RotaNegociaPolicy.negotiateMinCents=170;
        ok(RotaNegociaPolicy.target(new java.math.BigDecimal("8.0"),false,902,150)==1680,"8 km pede R$16,80 (5.15: proposta do Rota nunca abaixo de R$2,10/km)");
        RotaNegociaPolicy.negotiateMinCents=0; ok(RotaNegociaPolicy.target(new java.math.BigDecimal("8.0"),false,902,150)==1680,"sem mínimo ainda pede R$2,10/km (5.15)");
        RotaNegociaPolicy.acceptRateCents=180;
        // 4.47: carro gravado e lido de volta (lista de carros)
        CarPlan q=new CarPlan();q.name="Mobi";q.costCents=101160;q.period="semana";q.consumption=11.5;q.priceCents=589;q.kmPerDay=210;q.workMask=0x3f;q.minAcceptCents=170;q.rangeKm=0;
        CarPlan r=CarPlan.fromJson(q.toJson(),15000);
        ok(r.name.equals("Mobi") && r.costCents==101160 && "semana".equals(r.period) && r.workMask==0x3f && r.minAcceptCents==170 && r.appFeeCents==15000,"ida e volta");
        ok(near(r.costPerKm(),q.costPerKm()+150/q.kmMonth(),0.0001),"mesma conta (com mensalidade)");
        System.out.println(n+" car plan checks passed");
    }
}

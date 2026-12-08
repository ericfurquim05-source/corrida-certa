.class public final Lbr/com/corridacerta/Rota77Dashboard;
.super Landroid/app/Activity;
.source "Rota77Dashboard.java"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lbr/com/corridacerta/Rota77Dashboard$Action;,
        Lbr/com/corridacerta/Rota77Dashboard$AmountAction;,
        Lbr/com/corridacerta/Rota77Dashboard$BarChart;,
        Lbr/com/corridacerta/Rota77Dashboard$DateAction;
    }
.end annotation


# static fields
.field private static final BG:I = -0xf5f5f4

.field private static final CARD:I = -0xeaeae8

.field private static final GREEN:I = -0x2b50c9

.field private static final HERO:I = -0xe4e8f2

.field private static final INK:I = -0xb0f1a

.field private static final MUTED:I = -0x626774

.field private static final RED:I = -0x78e8f

.field private static final SOFT:I = -0xe1e1dd


# instance fields
.field private anchor:Ljava/lang/String;

.field private book:Lbr/com/corridacerta/Rota77Finance;

.field private final calc:Ljava/util/concurrent/ExecutorService;

.field private final drafts:Ljava/util/Map;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "[",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private editing:Z

.field private from:Ljava/lang/String;

.field private volatile generation:I

.field private final handler:Landroid/os/Handler;

.field private lastSummaryMs:J

.field private ledger:Lbr/com/corridacerta/Rota77Ledger;

.field private limit:I

.field private mode:Ljava/lang/String;

.field private odoDay:Ljava/lang/String;

.field private page:Landroid/widget/LinearLayout;

.field private platform:I

.field private rideTab:I

.field private tab:I

.field private to:Ljava/lang/String;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 4
    invoke-direct {p0}, Landroid/app/Activity;-><init>()V

    .line 6
    const/16 v0, 0x1e

    iput v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->limit:I

    .line 7
    const-string v0, "today"

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->mode:Ljava/lang/String;

    new-instance v0, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v1

    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->handler:Landroid/os/Handler;

    invoke-static {}, Ljava/util/concurrent/Executors;->newSingleThreadExecutor()Ljava/util/concurrent/ExecutorService;

    move-result-object v0

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->calc:Ljava/util/concurrent/ExecutorService;

    new-instance v0, Ljava/util/HashMap;

    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->drafts:Ljava/util/Map;

    .line 4
    return-void
.end method

.method static synthetic access$0(Lbr/com/corridacerta/Rota77Dashboard;J)Ljava/lang/String;
    .locals 0

    .line 15
    invoke-direct {p0, p1, p2}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method static synthetic access$1(Lbr/com/corridacerta/Rota77Dashboard;F)I
    .locals 0

    .line 15
    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result p0

    return p0
.end method

.method private action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V
    .locals 5

    .line 21
    const v0, -0x2b50c9

    const/4 v1, 0x1

    const/16 v2, 0xf

    invoke-direct {p0, p2, v2, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object p2

    const/16 v0, 0x11

    invoke-virtual {p2, v0}, Landroid/widget/TextView;->setGravity(I)V

    const/high16 v0, 0x42400000    # 48.0f

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v0

    invoke-virtual {p2, v0}, Landroid/widget/TextView;->setMinHeight(I)V

    const/high16 v0, 0x41400000    # 12.0f

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v1

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v2

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v3

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v4

    invoke-virtual {p2, v1, v2, v3, v4}, Landroid/widget/TextView;->setPadding(IIII)V

    const v1, -0xe1e1dd

    const/16 v2, 0xe

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->shape(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v1

    invoke-virtual {p2, v1}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v2, -0x1

    const/4 v3, -0x2

    invoke-direct {v1, v2, v3}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v0

    iput v0, v1, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    invoke-virtual {p1, p2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    new-instance p1, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda39;

    invoke-direct {p1, p0, p3}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda39;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    invoke-virtual {p2, p1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    return-void
.end method

.method private amount(Ljava/lang/String;JLbr/com/corridacerta/Rota77Dashboard$AmountAction;)V
    .locals 3

    .line 100
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->form()Landroid/widget/LinearLayout;

    move-result-object v0

    long-to-double p2, p2

    const-wide/high16 v1, 0x4059000000000000L    # 100.0

    div-double/2addr p2, v1

    invoke-direct {p0, p2, p3}, Lbr/com/corridacerta/Rota77Dashboard;->num(D)Ljava/lang/String;

    move-result-object p2

    invoke-direct {p0, v0, p1, p2}, Lbr/com/corridacerta/Rota77Dashboard;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object p2

    new-instance p3, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda0;

    invoke-direct {p3, p0, p4, p2}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda0;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Lbr/com/corridacerta/Rota77Dashboard$AmountAction;Landroid/widget/EditText;)V

    invoke-direct {p0, p1, v0, p3}, Lbr/com/corridacerta/Rota77Dashboard;->formDialog(Ljava/lang/String;Landroid/widget/LinearLayout;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    return-void
.end method

.method private bandLabel(I)Ljava/lang/String;
    .locals 2

    .line 87
    sget-object v0, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    mul-int/lit8 v1, p1, 0x3

    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    add-int/lit8 p1, p1, 0x1

    mul-int/lit8 p1, p1, 0x3

    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p1

    filled-new-array {v1, p1}, [Ljava/lang/Object;

    move-result-object p1

    const-string v1, "%02dh \u2013 %02dh"

    invoke-static {v0, v1, p1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p1

    return-object p1
.end method

.method private card()Landroid/widget/LinearLayout;
    .locals 5

    .line 19
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->column()Landroid/widget/LinearLayout;

    move-result-object v0

    const/high16 v1, 0x41a00000    # 20.0f

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v2

    const/high16 v3, 0x41900000    # 18.0f

    invoke-direct {p0, v3}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v4

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v1

    invoke-direct {p0, v3}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v3

    invoke-virtual {v0, v2, v4, v1, v3}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    const/16 v1, 0x16

    const v2, -0xeaeae8

    invoke-direct {p0, v2, v1}, Lbr/com/corridacerta/Rota77Dashboard;->shape(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v3, -0x2

    invoke-direct {v1, v2, v3}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/high16 v2, 0x41600000    # 14.0f

    invoke-direct {p0, v2}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v2

    iput v2, v1, Landroid/widget/LinearLayout$LayoutParams;->bottomMargin:I

    iget-object v2, p0, Lbr/com/corridacerta/Rota77Dashboard;->page:Landroid/widget/LinearLayout;

    invoke-virtual {v2, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-object v0
.end method

.method private cash(D)Ljava/lang/String;
    .locals 2

    .line 69
    invoke-static {p1, p2}, Ljava/lang/Double;->isFinite(D)Z

    move-result v0

    if-eqz v0, :cond_0

    const-wide/high16 v0, 0x4059000000000000L    # 100.0

    mul-double/2addr p1, v0

    invoke-static {p1, p2}, Ljava/lang/Math;->round(D)J

    move-result-wide p1

    invoke-direct {p0, p1, p2}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object p1

    goto :goto_0

    :cond_0
    const-string p1, "\u2014"

    :goto_0
    return-object p1
.end method

.method private cents(Landroid/widget/EditText;)J
    .locals 2

    .line 98
    invoke-virtual {p1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Lbr/com/corridacerta/Rota77App;->parseAmount(Ljava/lang/String;)J

    move-result-wide v0

    return-wide v0
.end method

.method private chooseIncome(Ljava/lang/String;)V
    .locals 4

    .line 75
    new-instance v0, Landroid/app/AlertDialog$Builder;

    invoke-direct {v0, p0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "Ganhos \u2022 "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->date(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    const-string v1, "Uber"

    const-string v2, "Rota e fechamento completo"

    const-string v3, "99"

    filled-new-array {v3, v1, v2}, [Ljava/lang/String;

    move-result-object v1

    new-instance v2, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda63;

    invoke-direct {v2, p0, p1}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda63;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Ljava/lang/String;)V

    invoke-virtual {v0, v1, v2}, Landroid/app/AlertDialog$Builder;->setItems([Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    invoke-virtual {p1}, Landroid/app/AlertDialog$Builder;->show()Landroid/app/AlertDialog;

    return-void
.end method

.method private column()Landroid/widget/LinearLayout;
    .locals 2

    .line 18
    new-instance v0, Landroid/widget/LinearLayout;

    invoke-direct {v0, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v1, 0x1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setOrientation(I)V

    return-object v0
.end method

.method private date(Ljava/lang/String;)Ljava/lang/String;
    .locals 4

    .line 15
    new-instance v0, Ljava/lang/StringBuilder;

    const/16 v1, 0x8

    const/16 v2, 0xa

    invoke-virtual {p1, v1, v2}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v1, "/"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const/4 v2, 0x5

    const/4 v3, 0x7

    invoke-virtual {p1, v2, v3}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const/4 v1, 0x0

    const/4 v2, 0x4

    invoke-virtual {p1, v1, v2}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    return-object p1
.end method

.method private decimal(Landroid/widget/EditText;)D
    .locals 4

    .line 98
    invoke-virtual {p1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    const/16 v0, 0x2c

    const/16 v1, 0x2e

    invoke-virtual {p1, v0, v1}, Ljava/lang/String;->replace(CC)Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    move-result-wide v0

    invoke-static {v0, v1}, Ljava/lang/Double;->isFinite(D)Z

    move-result p1

    if-eqz p1, :cond_0

    const-wide/16 v2, 0x0

    cmpg-double p1, v0, v2

    if-ltz p1, :cond_0

    return-wide v0

    :cond_0
    new-instance p1, Ljava/lang/IllegalArgumentException;

    const-string v0, "Informe um valor v\u00e1lido."

    invoke-direct {p1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw p1
.end method

.method private details(Lorg/json/JSONObject;)V
    .locals 6

    .line 88
    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "Receitas\nRota: "

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v1, "rota_cents"

    invoke-virtual {p1, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "\n99: "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "other99_cents"

    invoke-virtual {p1, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "\nUber: "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "uber_cents"

    invoke-virtual {p1, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v2

    invoke-direct {p0, v2, v3}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v2, "\nOutras: "

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v2, "other_income_cents"

    invoke-virtual {p1, v2}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v2

    invoke-virtual {p1, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v4

    sub-long/2addr v2, v4

    invoke-direct {p0, v2, v3}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "\n\nCustos\nGasolina: "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "fuel_cents"

    invoke-virtual {p1, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "\nAluguel: "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "rent_cents"

    invoke-virtual {p1, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "\nMensalidade: "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "fee_cents"

    invoke-virtual {p1, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "\nExtras: "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "extra_cents"

    invoke-virtual {p1, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v0, "\n\nAluguel rateado pelos dias corridos, inclusive folgas. Combust\u00edvel estimado pelos km registrados. Gasolina e aluguel n\u00e3o devem ser repetidos nos extras."

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->message(Ljava/lang/String;)V

    return-void
.end method

.method private dp(F)I
    .locals 1

    .line 15
    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Dashboard;->getResources()Landroid/content/res/Resources;

    move-result-object v0

    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v0

    iget v0, v0, Landroid/util/DisplayMetrics;->density:F

    mul-float/2addr p1, v0

    invoke-static {p1}, Ljava/lang/Math;->round(F)I

    move-result p1

    return p1
.end method

.method private editCosts()V
    .locals 10

    .line 102
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->today()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Lbr/com/corridacerta/Rota77Finance;->profile(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v6

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->form()Landroid/widget/LinearLayout;

    move-result-object v0

    const-string v1, "weekly_cents"

    invoke-virtual {v6, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    long-to-double v1, v1

    const-wide/high16 v3, 0x4059000000000000L    # 100.0

    div-double/2addr v1, v3

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->num(D)Ljava/lang/String;

    move-result-object v1

    const-string v2, "Aluguel por semana"

    invoke-direct {p0, v0, v2, v1}, Lbr/com/corridacerta/Rota77Dashboard;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v1

    const-string v2, "tank_cents"

    invoke-virtual {v6, v2}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v7

    long-to-double v7, v7

    div-double/2addr v7, v3

    invoke-direct {p0, v7, v8}, Lbr/com/corridacerta/Rota77Dashboard;->num(D)Ljava/lang/String;

    move-result-object v2

    const-string v5, "Valor do tanque"

    invoke-direct {p0, v0, v5, v2}, Lbr/com/corridacerta/Rota77Dashboard;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v5

    const-string v2, "tank_km"

    invoke-virtual {v6, v2}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v7

    invoke-direct {p0, v7, v8}, Lbr/com/corridacerta/Rota77Dashboard;->num(D)Ljava/lang/String;

    move-result-object v2

    const-string v7, "Quantos km esse tanque rende"

    invoke-direct {p0, v0, v7, v2}, Lbr/com/corridacerta/Rota77Dashboard;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v7

    const-string v2, "monthly_cents"

    invoke-virtual {v6, v2}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v8

    long-to-double v8, v8

    div-double/2addr v8, v3

    invoke-direct {p0, v8, v9}, Lbr/com/corridacerta/Rota77Dashboard;->num(D)Ljava/lang/String;

    move-result-object v2

    const-string v3, "Mensalidade do Rota"

    invoke-direct {p0, v0, v3, v2}, Lbr/com/corridacerta/Rota77Dashboard;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v8

    const-string v2, "Os novos custos valem a partir de hoje. Fechamentos anteriores ficam preservados."

    invoke-direct {p0, v0, v2}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    new-instance v9, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda48;

    move-object v2, v9

    move-object v3, p0

    move-object v4, v1

    invoke-direct/range {v2 .. v8}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda48;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Landroid/widget/EditText;Landroid/widget/EditText;Lorg/json/JSONObject;Landroid/widget/EditText;Landroid/widget/EditText;)V

    const-string v1, "Custos do carro"

    invoke-direct {p0, v1, v0, v9}, Lbr/com/corridacerta/Rota77Dashboard;->formDialog(Ljava/lang/String;Landroid/widget/LinearLayout;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    return-void
.end method

.method private editDay(Ljava/lang/String;)V
    .locals 15

    .line 101
    move-object v9, p0

    move-object/from16 v4, p1

    iget-object v0, v9, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    invoke-virtual {v0, v4}, Lbr/com/corridacerta/Rota77Finance;->covering(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v0

    if-eqz v0, :cond_0

    const-string v0, "Esse dia faz parte de um fechamento agrupado. Edite em Ajustes \u2192 Fechamentos anteriores."

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77Dashboard;->message(Ljava/lang/String;)V

    return-void

    :cond_0
    iget-object v0, v9, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    iget-object v1, v9, Lbr/com/corridacerta/Rota77Dashboard;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-virtual {v0, v4, v1}, Lbr/com/corridacerta/Rota77Finance;->day(Ljava/lang/String;Lbr/com/corridacerta/Rota77Ledger;)Lorg/json/JSONObject;

    move-result-object v0

    iget-object v1, v9, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    invoke-virtual {v1, v4}, Lbr/com/corridacerta/Rota77Finance;->odometer(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v1

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->form()Landroid/widget/LinearLayout;

    move-result-object v10

    const-string v2, "rota_cents"

    invoke-virtual {v0, v2}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v2

    long-to-double v2, v2

    const-wide/high16 v5, 0x4059000000000000L    # 100.0

    div-double/2addr v2, v5

    invoke-direct {p0, v2, v3}, Lbr/com/corridacerta/Rota77Dashboard;->num(D)Ljava/lang/String;

    move-result-object v2

    const-string v3, "Recebido no Rota"

    invoke-direct {p0, v10, v3, v2}, Lbr/com/corridacerta/Rota77Dashboard;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v7

    const-string v2, "other99_cents"

    invoke-virtual {v0, v2}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v2

    long-to-double v2, v2

    div-double/2addr v2, v5

    invoke-direct {p0, v2, v3}, Lbr/com/corridacerta/Rota77Dashboard;->num(D)Ljava/lang/String;

    move-result-object v2

    const-string v3, "Recebido na 99"

    invoke-direct {p0, v10, v3, v2}, Lbr/com/corridacerta/Rota77Dashboard;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v8

    const-string v2, "other_income_cents"

    invoke-virtual {v0, v2}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v2

    const-string v11, "uber_cents"

    invoke-virtual {v0, v11}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v11

    sub-long/2addr v2, v11

    long-to-double v2, v2

    div-double/2addr v2, v5

    invoke-direct {p0, v2, v3}, Lbr/com/corridacerta/Rota77Dashboard;->num(D)Ljava/lang/String;

    move-result-object v2

    const-string v3, "Outros ganhos"

    invoke-direct {p0, v10, v3, v2}, Lbr/com/corridacerta/Rota77Dashboard;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v11

    const-string v2, "start"

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v3

    const-string v12, ""

    if-eqz v3, :cond_1

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v2

    invoke-static {v2, v3}, Lbr/com/corridacerta/OdometerInput;->format(D)Ljava/lang/String;

    move-result-object v2

    goto :goto_0

    :cond_1
    move-object v2, v12

    :goto_0
    const-string v3, "Od\u00f4metro inicial"

    invoke-direct {p0, v10, v3, v2}, Lbr/com/corridacerta/Rota77Dashboard;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v2

    const-string v3, "end"

    invoke-virtual {v1, v3}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v13

    if-eqz v13, :cond_2

    invoke-virtual {v1, v3}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v12

    invoke-static {v12, v13}, Lbr/com/corridacerta/OdometerInput;->format(D)Ljava/lang/String;

    move-result-object v12

    :cond_2
    const-string v1, "Od\u00f4metro final"

    invoke-direct {p0, v10, v1, v12}, Lbr/com/corridacerta/Rota77Dashboard;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v3

    const-string v1, "extra_cents"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v0

    long-to-double v0, v0

    div-double/2addr v0, v5

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->num(D)Ljava/lang/String;

    move-result-object v0

    const-string v1, "Outros gastos"

    invoke-direct {p0, v10, v1, v0}, Lbr/com/corridacerta/Rota77Dashboard;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v12

    const-string v0, "Os valores substituem o total desse dia."

    invoke-direct {p0, v10, v0}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "Conferir "

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/Rota77Dashboard;->date(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v13

    new-instance v14, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda14;

    move-object v0, v14

    move-object v1, p0

    move-object/from16 v4, p1

    move-object v5, v7

    move-object v6, v8

    move-object v7, v11

    move-object v8, v12

    invoke-direct/range {v0 .. v8}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda14;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Landroid/widget/EditText;Landroid/widget/EditText;Ljava/lang/String;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;)V

    invoke-direct {p0, v13, v10, v14}, Lbr/com/corridacerta/Rota77Dashboard;->formDialog(Ljava/lang/String;Landroid/widget/LinearLayout;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    return-void
.end method

.method private editPlatform(Ljava/lang/String;I)V
    .locals 10

    .line 76
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    invoke-virtual {v0, p1}, Lbr/com/corridacerta/Rota77Finance;->covering(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v0

    if-eqz v0, :cond_0

    const-string p1, "Esse dia pertence a um fechamento agrupado. Edite em Ajustes \u2192 Fechamentos anteriores."

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->message(Ljava/lang/String;)V

    return-void

    :cond_0
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    invoke-virtual {v0}, Lbr/com/corridacerta/Rota77Finance;->snapshot()Lorg/json/JSONObject;

    move-result-object v0

    const-string v1, "start_day"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {p1, v0}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v0

    if-gez v0, :cond_1

    const-string p1, "Esse dia \u00e9 anterior ao in\u00edcio do seu controle."

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->message(Ljava/lang/String;)V

    return-void

    :cond_1
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-virtual {v0, p1, v1}, Lbr/com/corridacerta/Rota77Finance;->day(Ljava/lang/String;Lbr/com/corridacerta/Rota77Ledger;)Lorg/json/JSONObject;

    move-result-object v0

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->form()Landroid/widget/LinearLayout;

    move-result-object v1

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "Total recebido na "

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v3, "99"

    const-string v4, "Uber"

    const/4 v5, 0x2

    if-ne p2, v5, :cond_2

    move-object v6, v3

    goto :goto_0

    :cond_2
    move-object v6, v4

    :goto_0
    invoke-virtual {v2, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    if-ne p2, v5, :cond_3

    const-string v6, "other99_cents"

    goto :goto_1

    :cond_3
    const-string v6, "uber_cents"

    :goto_1
    invoke-virtual {v0, v6}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v6

    long-to-double v6, v6

    const-wide/high16 v8, 0x4059000000000000L    # 100.0

    div-double/2addr v6, v8

    invoke-direct {p0, v6, v7}, Lbr/com/corridacerta/Rota77Dashboard;->num(D)Ljava/lang/String;

    move-result-object v0

    invoke-direct {p0, v1, v2, v0}, Lbr/com/corridacerta/Rota77Dashboard;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v0

    if-ne p2, v5, :cond_4

    const-string v2, "Substitui o total da 99 at\u00e9 agora. Corridas finalizadas depois entram automaticamente."

    goto :goto_2

    :cond_4
    const-string v2, "Total manual do Uber neste dia. N\u00e3o altera seus ganhos da 99 ou do Rota."

    :goto_2
    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    new-instance v2, Ljava/lang/StringBuilder;

    if-ne p2, v5, :cond_5

    goto :goto_3

    :cond_5
    move-object v3, v4

    :goto_3
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v3

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v3, " \u2022 "

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->date(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    new-instance v3, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda3;

    invoke-direct {v3, p0, v0, p2, p1}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda3;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Landroid/widget/EditText;ILjava/lang/String;)V

    invoke-direct {p0, v2, v1, v3}, Lbr/com/corridacerta/Rota77Dashboard;->formDialog(Ljava/lang/String;Landroid/widget/LinearLayout;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    return-void
.end method

.method private editWorkTime(Ljava/lang/String;)V
    .locals 7

    .line 71
    new-instance v0, Lbr/com/corridacerta/WorkTime;

    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Dashboard;->getFilesDir()Ljava/io/File;

    move-result-object v1

    invoke-direct {v0, v1}, Lbr/com/corridacerta/WorkTime;-><init>(Ljava/io/File;)V

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v1

    invoke-virtual {v0, p1, v1, v2}, Lbr/com/corridacerta/WorkTime;->elapsed(Ljava/lang/String;J)J

    move-result-wide v0

    const-wide/32 v2, 0xea60

    div-long/2addr v0, v2

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->form()Landroid/widget/LinearLayout;

    move-result-object v2

    const-wide/16 v3, 0x3c

    div-long v5, v0, v3

    invoke-static {v5, v6}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    move-result-object v5

    const-string v6, "Horas"

    invoke-direct {p0, v2, v6, v5}, Lbr/com/corridacerta/Rota77Dashboard;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v5

    rem-long/2addr v0, v3

    invoke-static {v0, v1}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    move-result-object v0

    const-string v1, "Minutos"

    invoke-direct {p0, v2, v1, v0}, Lbr/com/corridacerta/Rota77Dashboard;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v0

    const/4 v1, 0x2

    invoke-virtual {v5, v1}, Landroid/widget/EditText;->setInputType(I)V

    invoke-virtual {v0, v1}, Landroid/widget/EditText;->setInputType(I)V

    const-string v1, "Inclua tempo esperando corridas e desconte pausas. Salvar substitui o tempo deste dia e pausa o cron\u00f4metro desse dia."

    invoke-direct {p0, v2, v1}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v3, "Tempo \u2022 "

    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->date(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    new-instance v3, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda55;

    invoke-direct {v3, p0, p1, v5, v0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda55;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Ljava/lang/String;Landroid/widget/EditText;Landroid/widget/EditText;)V

    invoke-direct {p0, v1, v2, v3}, Lbr/com/corridacerta/Rota77Dashboard;->formDialog(Ljava/lang/String;Landroid/widget/LinearLayout;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    return-void
.end method

.method private fatal(Ljava/lang/Exception;)V
    .locals 5

    .line 24
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->column()Landroid/widget/LinearLayout;

    move-result-object v0

    const/high16 v1, 0x41c00000    # 24.0f

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v2

    const/high16 v3, 0x42100000    # 36.0f

    invoke-direct {p0, v3}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v3

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v4

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v1

    invoke-virtual {v0, v2, v3, v4, v1}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    const v1, -0xf5f5f4

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setBackgroundColor(I)V

    const-string v1, "Seus registros est\u00e3o preservados"

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->title(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    invoke-virtual {p1}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object p1

    invoke-direct {p0, v0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    invoke-virtual {p0, v0}, Lbr/com/corridacerta/Rota77Dashboard;->setContentView(Landroid/view/View;)V

    return-void
.end method

.method private field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;
    .locals 4

    .line 97
    const/4 v0, 0x0

    const/16 v1, 0xe

    const v2, -0xb0f1a

    invoke-direct {p0, p2, v1, v2, v0}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object p2

    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    new-instance p2, Landroid/widget/EditText;

    invoke-direct {p2, p0}, Landroid/widget/EditText;-><init>(Landroid/content/Context;)V

    invoke-virtual {p2, v2}, Landroid/widget/EditText;->setTextColor(I)V

    const v0, -0x626774

    invoke-virtual {p2, v0}, Landroid/widget/EditText;->setHintTextColor(I)V

    const v0, -0xf5f5f4

    const/16 v1, 0xc

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->shape(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v0

    invoke-virtual {p2, v0}, Landroid/widget/EditText;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/high16 v0, 0x41400000    # 12.0f

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v1

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v2

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v3

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v0

    invoke-virtual {p2, v1, v2, v3, v0}, Landroid/widget/EditText;->setPadding(IIII)V

    const/16 v0, 0x2002

    invoke-virtual {p2, v0}, Landroid/widget/EditText;->setInputType(I)V

    invoke-virtual {p2, p3}, Landroid/widget/EditText;->setText(Ljava/lang/CharSequence;)V

    const/4 p3, 0x1

    invoke-virtual {p2, p3}, Landroid/widget/EditText;->setSelectAllOnFocus(Z)V

    const/high16 p3, 0x42400000    # 48.0f

    invoke-direct {p0, p3}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result p3

    invoke-virtual {p2, p3}, Landroid/widget/EditText;->setMinHeight(I)V

    new-instance p3, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v0, -0x1

    const/4 v1, -0x2

    invoke-direct {p3, v0, v1}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {p1, p2, p3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-object p2
.end method

.method private filters()V
    .locals 15

    .line 34
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->row()Landroid/widget/LinearLayout;

    move-result-object v0

    const-string v1, "month"

    const-string v2, "custom"

    const-string v3, "today"

    const-string v4, "week"

    filled-new-array {v3, v4, v1, v2}, [Ljava/lang/String;

    move-result-object v1

    const-string v2, "M\u00eas"

    const-string v3, "Per\u00edodo"

    const-string v4, "Hoje"

    const-string v5, "Semana"

    filled-new-array {v4, v5, v2, v3}, [Ljava/lang/String;

    move-result-object v2

    const/4 v3, 0x0

    move v4, v3

    :goto_0
    const/4 v5, 0x4

    const/4 v6, -0x2

    const v7, -0x626774

    const/16 v8, 0xc

    const/high16 v9, 0x3f800000    # 1.0f

    const/high16 v10, 0x42400000    # 48.0f

    const v11, -0x2b50c9

    const/16 v12, 0x11

    if-lt v4, v5, :cond_2

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->page:Landroid/widget/LinearLayout;

    invoke-virtual {v1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 35
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->row()Landroid/widget/LinearLayout;

    move-result-object v0

    const-string v1, "\u2039"

    const/16 v2, 0x1c

    const/4 v4, 0x1

    invoke-direct {p0, v1, v2, v11, v4}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v1

    new-instance v5, Ljava/lang/StringBuilder;

    iget-object v13, p0, Lbr/com/corridacerta/Rota77Dashboard;->from:Ljava/lang/String;

    invoke-direct {p0, v13}, Lbr/com/corridacerta/Rota77Dashboard;->date(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v13

    invoke-static {v13}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v13

    invoke-direct {v5, v13}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v13, "  \u2014  "

    invoke-virtual {v5, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    iget-object v13, p0, Lbr/com/corridacerta/Rota77Dashboard;->to:Ljava/lang/String;

    invoke-direct {p0, v13}, Lbr/com/corridacerta/Rota77Dashboard;->date(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v13

    invoke-virtual {v5, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    invoke-direct {p0, v5, v8, v7, v3}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v5

    const-string v7, "\u203a"

    invoke-direct {p0, v7, v2, v11, v4}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v2

    invoke-virtual {v1, v12}, Landroid/widget/TextView;->setGravity(I)V

    invoke-virtual {v2, v12}, Landroid/widget/TextView;->setGravity(I)V

    invoke-virtual {v5, v12}, Landroid/widget/TextView;->setGravity(I)V

    new-instance v7, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {p0, v10}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v8

    const/high16 v11, 0x42500000    # 52.0f

    invoke-direct {p0, v11}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v12

    invoke-direct {v7, v8, v12}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v0, v1, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    new-instance v7, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v7, v3, v6, v9}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v0, v5, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    new-instance v5, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {p0, v10}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v6

    invoke-direct {p0, v11}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v7

    invoke-direct {v5, v6, v7}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v0, v2, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    iget-object v5, p0, Lbr/com/corridacerta/Rota77Dashboard;->page:Landroid/widget/LinearLayout;

    invoke-virtual {v5, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    new-instance v0, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda57;

    invoke-direct {v0, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda57;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->to:Ljava/lang/String;

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->today()Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v0, v5}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v0

    if-gez v0, :cond_0

    move v3, v4

    :cond_0
    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setEnabled(Z)V

    invoke-virtual {v2}, Landroid/widget/TextView;->isEnabled()Z

    move-result v0

    if-eqz v0, :cond_1

    goto :goto_1

    :cond_1
    const/high16 v9, 0x3e800000    # 0.25f

    :goto_1
    invoke-virtual {v2, v9}, Landroid/widget/TextView;->setAlpha(F)V

    new-instance v0, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda58;

    invoke-direct {v0, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda58;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    invoke-virtual {v2, v0}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    const-string v0, "Per\u00edodo anterior"

    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setContentDescription(Ljava/lang/CharSequence;)V

    const-string v0, "Pr\u00f3ximo per\u00edodo"

    invoke-virtual {v2, v0}, Landroid/widget/TextView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 36
    return-void

    .line 34
    :cond_2
    aget-object v5, v1, v4

    aget-object v13, v2, v4

    iget-object v14, p0, Lbr/com/corridacerta/Rota77Dashboard;->mode:Ljava/lang/String;

    invoke-virtual {v5, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v14

    if-eqz v14, :cond_3

    move v7, v11

    :cond_3
    iget-object v11, p0, Lbr/com/corridacerta/Rota77Dashboard;->mode:Ljava/lang/String;

    invoke-virtual {v5, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v11

    const/16 v14, 0xd

    invoke-direct {p0, v13, v14, v7, v11}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v7

    invoke-direct {p0, v10}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v10

    invoke-virtual {v7, v10}, Landroid/widget/TextView;->setMinHeight(I)V

    invoke-virtual {v7, v12}, Landroid/widget/TextView;->setGravity(I)V

    iget-object v10, p0, Lbr/com/corridacerta/Rota77Dashboard;->mode:Ljava/lang/String;

    invoke-virtual {v5, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v10

    if-eqz v10, :cond_4

    const v10, -0xe1e1dd

    goto :goto_2

    :cond_4
    const v10, -0xeaeae8

    :goto_2
    invoke-direct {p0, v10, v8}, Lbr/com/corridacerta/Rota77Dashboard;->shape(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v8

    invoke-virtual {v7, v8}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    new-instance v8, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v8, v3, v6, v9}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    const/high16 v6, 0x40000000    # 2.0f

    invoke-direct {p0, v6}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v9

    invoke-direct {p0, v6}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v6

    invoke-virtual {v8, v9, v3, v6, v3}, Landroid/widget/LinearLayout$LayoutParams;->setMargins(IIII)V

    invoke-virtual {v0, v7, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    new-instance v6, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda56;

    invoke-direct {v6, p0, v5}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda56;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Ljava/lang/String;)V

    invoke-virtual {v7, v6}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    add-int/lit8 v4, v4, 0x1

    goto/16 :goto_0
.end method

.method private form()Landroid/widget/LinearLayout;
    .locals 5

    .line 98
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->column()Landroid/widget/LinearLayout;

    move-result-object v0

    const v1, -0xeaeae8

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setBackgroundColor(I)V

    const/high16 v1, 0x41a00000    # 20.0f

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v2

    const/high16 v3, 0x41400000    # 12.0f

    invoke-direct {p0, v3}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v3

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v1

    const/high16 v4, 0x41800000    # 16.0f

    invoke-direct {p0, v4}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v4

    invoke-virtual {v0, v2, v3, v1, v4}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    return-object v0
.end method

.method private formDialog(Ljava/lang/String;Landroid/widget/LinearLayout;Lbr/com/corridacerta/Rota77Dashboard$Action;)V
    .locals 1

    .line 99
    const/4 v0, 0x1

    iput-boolean v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->editing:Z

    new-instance v0, Landroid/widget/ScrollView;

    invoke-direct {v0, p0}, Landroid/widget/ScrollView;-><init>(Landroid/content/Context;)V

    invoke-virtual {v0, p2}, Landroid/widget/ScrollView;->addView(Landroid/view/View;)V

    new-instance p2, Landroid/app/AlertDialog$Builder;

    invoke-direct {p2, p0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    invoke-virtual {p2, p1}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    invoke-virtual {p1, v0}, Landroid/app/AlertDialog$Builder;->setView(Landroid/view/View;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    const-string p2, "Voltar"

    const/4 v0, 0x0

    invoke-virtual {p1, p2, v0}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    const-string p2, "Salvar"

    invoke-virtual {p1, p2, v0}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    invoke-virtual {p1}, Landroid/app/AlertDialog$Builder;->create()Landroid/app/AlertDialog;

    move-result-object p1

    new-instance p2, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda12;

    invoke-direct {p2, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda12;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    invoke-virtual {p1, p2}, Landroid/app/AlertDialog;->setOnDismissListener(Landroid/content/DialogInterface$OnDismissListener;)V

    new-instance p2, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda13;

    invoke-direct {p2, p0, p1, p3}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda13;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Landroid/app/AlertDialog;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    invoke-virtual {p1, p2}, Landroid/app/AlertDialog;->setOnShowListener(Landroid/content/DialogInterface$OnShowListener;)V

    invoke-virtual {p1}, Landroid/app/AlertDialog;->show()V

    return-void
.end method

.method private gains()V
    .locals 31

    move-object/from16 v0, p0

    move-object/from16 v1, p0

    .line 42
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->filters()V

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->platforms()V

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->sync99Card()V

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->reportCard()V

    .line 43
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->card()Landroid/widget/LinearLayout;

    move-result-object v2

    const v3, -0xe4e8f2

    const/16 v4, 0x18

    invoke-direct {v0, v3, v4}, Lbr/com/corridacerta/Rota77Dashboard;->shape(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    new-instance v3, Ljava/lang/StringBuilder;

    const-string v4, "GANHOS \u2022 "

    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->platformName()Ljava/lang/String;

    move-result-object v4

    sget-object v5, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    invoke-virtual {v4, v5}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    const/16 v4, 0xb

    const v5, -0x56382f

    const/4 v6, 0x1

    invoke-direct {v0, v3, v4, v5, v6}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/16 v3, 0x26

    const/4 v4, -0x1

    const-string v5, "\u2026"

    invoke-direct {v0, v5, v3, v4, v6}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v3

    move-object v11, v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const-string v3, "Carregando o per\u00edodo"

    const/16 v4, 0xc

    const v7, -0x3b2923

    const/4 v8, 0x0

    invoke-direct {v0, v3, v4, v7, v8}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v3

    move-object v12, v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->column()Landroid/widget/LinearLayout;

    move-result-object v3

    move-object v13, v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 44
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->card()Landroid/widget/LinearLayout;

    move-result-object v2

    move-object/from16 v21, v2

    const-string v3, "Seu resultado"

    const/16 v7, 0xe

    const v9, -0x626774

    invoke-direct {v0, v3, v7, v9, v8}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v3

    move-object v14, v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/16 v3, 0x1e

    const v7, -0x2b50c9

    invoke-direct {v0, v5, v3, v7, v6}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v3

    move-object v15, v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const-string v3, ""

    invoke-direct {v0, v3, v4, v9, v8}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v3

    move-object/from16 v16, v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->row()Landroid/widget/LinearLayout;

    move-result-object v3

    move-object/from16 v17, v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->row()Landroid/widget/LinearLayout;

    move-result-object v3

    move-object/from16 v18, v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->row()Landroid/widget/LinearLayout;

    move-result-object v3

    move-object/from16 v19, v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->row()Landroid/widget/LinearLayout;

    move-result-object v3

    move-object/from16 v20, v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 45
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->card()Landroid/widget/LinearLayout;

    move-result-object v2

    const-string v3, "Ganhos de hoje"

    invoke-direct {v0, v2, v3}, Lbr/com/corridacerta/Rota77Dashboard;->title(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    const-string v3, "Digite o total do dia, n\u00e3o apenas a \u00faltima corrida."

    invoke-direct {v0, v2, v3}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->row()Landroid/widget/LinearLayout;

    move-result-object v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    new-instance v4, Lbr/com/corridacerta/RotaTotalAction;

    invoke-direct {v4, v0}, Lbr/com/corridacerta/RotaTotalAction;-><init>(Landroid/app/Activity;)V

    const-string v10, "Editar Rota"

    invoke-direct {v0, v3, v10, v4}, Lbr/com/corridacerta/Rota77Dashboard;->smallAction(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    new-instance v4, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda4;

    invoke-direct {v4, v0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda4;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string v10, "Editar 99"

    invoke-direct {v0, v3, v10, v4}, Lbr/com/corridacerta/Rota77Dashboard;->smallAction(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    new-instance v4, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda5;

    invoke-direct {v4, v0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda5;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string v10, "Editar Uber"

    invoke-direct {v0, v3, v10, v4}, Lbr/com/corridacerta/Rota77Dashboard;->smallAction(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    new-instance v3, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda6;

    invoke-direct {v3, v0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda6;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string v4, "Editar outro dia"

    invoke-direct {v0, v2, v4, v3}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    .line 46
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->odometerCard()V

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->workTimeCard()V

    .line 47
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->card()Landroid/widget/LinearLayout;

    move-result-object v2

    move-object/from16 v23, v2

    const-string v3, "Melhores hor\u00e1rios"

    invoke-direct {v0, v2, v3}, Lbr/com/corridacerta/Rota77Dashboard;->title(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    const/16 v3, 0x15

    invoke-direct {v0, v5, v3, v7, v6}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v3

    move-object/from16 v22, v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const-string v3, "Faixas de 3 horas \u2022 pelas corridas registradas"

    invoke-direct {v0, v2, v3}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    .line 48
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->card()Landroid/widget/LinearLayout;

    move-result-object v2

    move-object/from16 v24, v2

    const-string v3, "\u00daltimas finalizadas"

    invoke-direct {v0, v2, v3}, Lbr/com/corridacerta/Rota77Dashboard;->title(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    const-string v3, "Carregando\u2026"

    const/16 v4, 0xd

    invoke-direct {v0, v3, v4, v9, v8}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v3

    move-object/from16 v25, v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 49
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->card()Landroid/widget/LinearLayout;

    move-result-object v2

    move-object/from16 v26, v2

    new-instance v3, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda7;

    invoke-direct {v3, v0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda7;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string v4, "Receitas e despesas"

    invoke-direct {v0, v2, v4, v3}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    new-instance v3, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda8;

    invoke-direct {v3, v0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda8;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string v4, "Atualizar ganhos"

    invoke-direct {v0, v2, v4, v3}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    .line 50
    iget v2, v0, Lbr/com/corridacerta/Rota77Dashboard;->generation:I

    iget v7, v0, Lbr/com/corridacerta/Rota77Dashboard;->platform:I

    iget-object v4, v0, Lbr/com/corridacerta/Rota77Dashboard;->from:Ljava/lang/String;

    iget-object v5, v0, Lbr/com/corridacerta/Rota77Dashboard;->to:Ljava/lang/String;

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->today()Ljava/lang/String;

    move-result-object v6

    iget-object v3, v0, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    iget-object v8, v0, Lbr/com/corridacerta/Rota77Dashboard;->page:Landroid/widget/LinearLayout;

    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    move-result-wide v9

    .line 51
    move-object/from16 v27, v1

    iget-object v1, v0, Lbr/com/corridacerta/Rota77Dashboard;->calc:Ljava/util/concurrent/ExecutorService;

    move-object/from16 v28, v1

    new-instance v1, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda9;

    move-object v0, v1

    move-object/from16 v30, v1

    move-object/from16 v1, v27

    move-object/from16 v29, v28

    invoke-direct/range {v0 .. v26}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda9;-><init>(Lbr/com/corridacerta/Rota77Dashboard;ILbr/com/corridacerta/Rota77Finance;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ILandroid/widget/LinearLayout;JLandroid/widget/TextView;Landroid/widget/TextView;Landroid/widget/LinearLayout;Landroid/widget/TextView;Landroid/widget/TextView;Landroid/widget/TextView;Landroid/widget/LinearLayout;Landroid/widget/LinearLayout;Landroid/widget/LinearLayout;Landroid/widget/LinearLayout;Landroid/widget/LinearLayout;Landroid/widget/TextView;Landroid/widget/LinearLayout;Landroid/widget/LinearLayout;Landroid/widget/TextView;Landroid/widget/LinearLayout;)V

    move-object/from16 v0, v29

    move-object/from16 v1, v30

    invoke-interface {v0, v1}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 66
    return-void
.end method

.method private help()V
    .locals 3

    .line 96
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->card()Landroid/widget/LinearLayout;

    move-result-object v0

    const-string v1, "Ajuda \u2022 vers\u00e3o 4.98"

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->title(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "99: "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-static {}, Lbr/com/corridacerta/Receipt99Reader;->status()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    sget-object v1, Lbr/com/corridacerta/CopilotService;->instance:Lbr/com/corridacerta/CopilotService;

    if-nez v1, :cond_0

    const-string v1, "Acessibilidade desconectada"

    goto :goto_0

    :cond_0
    invoke-static {}, Lbr/com/corridacerta/Rota77Acceptor;->status()Ljava/lang/String;

    move-result-object v1

    :goto_0
    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    new-instance v1, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda59;

    invoke-direct {v1, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda59;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string v2, "Conectar acessibilidade"

    invoke-direct {p0, v0, v2, v1}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    new-instance v1, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda60;

    invoke-direct {v1, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda60;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string v2, "Compartilhar diagn\u00f3stico"

    invoke-direct {p0, v0, v2, v1}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    new-instance v1, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda61;

    invoke-direct {v1, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda61;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string v2, "Voltar"

    invoke-direct {p0, v0, v2, v1}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    return-void
.end method

.method private hoursDialog(Lorg/json/JSONArray;)V
    .locals 10

    .line 86
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const/4 v1, -0x1

    const-wide/16 v2, 0x0

    const/4 v4, 0x0

    move v5, v4

    :goto_0
    const/16 v6, 0x8

    const-string v7, "income_cents"

    if-lt v5, v6, :cond_3

    if-ltz v1, :cond_0

    const-string v2, "Mais ganhos: "

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->bandLabel(I)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "\n\n"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    :cond_0
    :goto_1
    if-lt v4, v6, :cond_1

    const-string p1, "\nPelo hor\u00e1rio de in\u00edcio das corridas registradas. N\u00e3o mede tempo de espera."

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->message(Ljava/lang/String;)V

    return-void

    :cond_1
    invoke-virtual {p1, v4}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "rides"

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v2

    invoke-direct {p0, v4}, Lbr/com/corridacerta/Rota77Dashboard;->bandLabel(I)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v5, "   "

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    if-nez v2, :cond_2

    const-string v1, "Sem registros"

    goto :goto_2

    :cond_2
    new-instance v5, Ljava/lang/StringBuilder;

    invoke-virtual {v1, v7}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v8

    invoke-direct {p0, v8, v9}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v8

    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v8

    invoke-direct {v5, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v8, " \u2022 "

    invoke-virtual {v5, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v5

    const-string v8, " corrida(s) \u2022 m\u00e9dia "

    invoke-virtual {v5, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-virtual {v1, v7}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v8

    long-to-double v8, v8

    int-to-double v1, v2

    div-double/2addr v8, v1

    invoke-static {v8, v9}, Ljava/lang/Math;->round(D)J

    move-result-wide v1

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    :goto_2
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "\n"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    add-int/lit8 v4, v4, 0x1

    goto :goto_1

    :cond_3
    invoke-virtual {p1, v5}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v6

    invoke-virtual {v6, v7}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v8

    cmp-long v6, v8, v2

    if-lez v6, :cond_4

    invoke-virtual {p1, v5}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v1

    invoke-virtual {v1, v7}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    move-wide v2, v1

    move v1, v5

    :cond_4
    add-int/lit8 v5, v5, 0x1

    goto/16 :goto_0
.end method

.method private item(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V
    .locals 5

    .line 22
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->row()Landroid/widget/LinearLayout;

    move-result-object v0

    const/16 v1, 0xe

    const v2, -0x626774

    const/4 v3, 0x0

    invoke-direct {p0, p2, v1, v2, v3}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object p2

    const v1, -0xb0f1a

    const/4 v2, 0x1

    const/16 v4, 0x10

    invoke-direct {p0, p3, v4, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object p3

    const v1, 0x800005

    invoke-virtual {p3, v1}, Landroid/widget/TextView;->setGravity(I)V

    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v2, -0x2

    const/high16 v4, 0x3f800000    # 1.0f

    invoke-direct {v1, v3, v2, v4}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v0, p2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    invoke-virtual {v0, p3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-virtual {p1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-void
.end method

.method static synthetic lambda$10(Lbr/com/corridacerta/Rota77Dashboard$DateAction;Landroid/widget/DatePicker;III)V
    .locals 0

    .line 39
    sget-object p1, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p2

    add-int/lit8 p3, p3, 0x1

    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p3

    invoke-static {p4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p4

    filled-new-array {p2, p3, p4}, [Ljava/lang/Object;

    move-result-object p2

    const-string p3, "%04d-%02d-%02d"

    invoke-static {p1, p3, p2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p1

    invoke-interface {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard$DateAction;->run(Ljava/lang/String;)V

    return-void
.end method

.method private message(Ljava/lang/String;)V
    .locals 2

    .line 23
    new-instance v0, Landroid/app/AlertDialog$Builder;

    invoke-direct {v0, p0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    if-nez p1, :cond_0

    const-string p1, "N\u00e3o foi poss\u00edvel concluir."

    :cond_0
    invoke-virtual {v0, p1}, Landroid/app/AlertDialog$Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    const-string v0, "Fechar"

    const/4 v1, 0x0

    invoke-virtual {p1, v0, v1}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    invoke-virtual {p1}, Landroid/app/AlertDialog$Builder;->show()Landroid/app/AlertDialog;

    return-void
.end method

.method private money(J)Ljava/lang/String;
    .locals 0

    .line 15
    invoke-static {p1, p2}, Lbr/com/corridacerta/Rota77App;->money(J)Ljava/lang/String;

    move-result-object p1

    return-object p1
.end method

.method private move(I)V
    .locals 4

    .line 38
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->mode:Ljava/lang/String;

    const-string v1, "custom"

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_0

    const-string p1, "Toque em Per\u00edodo para escolher outras datas."

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->message(Ljava/lang/String;)V

    return-void

    :cond_0
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v0

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->from:Ljava/lang/String;

    invoke-static {v1}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    move-result-wide v1

    invoke-virtual {v0, v1, v2}, Ljava/util/Calendar;->setTimeInMillis(J)V

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->mode:Ljava/lang/String;

    const-string v2, "month"

    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_1

    const/4 v1, 0x2

    goto :goto_0

    :cond_1
    const/4 v1, 0x5

    :goto_0
    iget-object v2, p0, Lbr/com/corridacerta/Rota77Dashboard;->mode:Ljava/lang/String;

    const-string v3, "week"

    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :cond_2

    const/4 v2, 0x7

    goto :goto_1

    :cond_2
    const/4 v2, 0x1

    :goto_1
    mul-int/2addr p1, v2

    invoke-virtual {v0, v1, p1}, Ljava/util/Calendar;->add(II)V

    invoke-virtual {v0}, Ljava/util/Calendar;->getTimeInMillis()J

    move-result-wide v0

    invoke-static {v0, v1}, Lbr/com/corridacerta/Rota77Ledger;->day(J)Ljava/lang/String;

    move-result-object p1

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->today()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {p1, v0}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v0

    if-lez v0, :cond_3

    return-void

    :cond_3
    iput-object p1, p0, Lbr/com/corridacerta/Rota77Dashboard;->anchor:Ljava/lang/String;

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->selectWindow()V

    return-void
.end method

.method private note(Landroid/widget/LinearLayout;Ljava/lang/String;)V
    .locals 3

    .line 20
    const v0, -0x626774

    const/4 v1, 0x0

    const/16 v2, 0xd

    invoke-direct {p0, p2, v2, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object p2

    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-void
.end method

.method private noteLight(Landroid/widget/LinearLayout;Ljava/lang/String;)V
    .locals 3

    .line 72
    const v0, -0x56382f

    const/4 v1, 0x0

    const/16 v2, 0xb

    invoke-direct {p0, p2, v2, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object p2

    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-void
.end method

.method private num(D)Ljava/lang/String;
    .locals 1

    .line 15
    invoke-static {p1, p2}, Ljava/lang/Double;->isFinite(D)Z

    move-result v0

    if-eqz v0, :cond_0

    const-string v0, "pt-BR"

    invoke-static {v0}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    move-result-object v0

    invoke-static {p1, p2}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object p1

    filled-new-array {p1}, [Ljava/lang/Object;

    move-result-object p1

    const-string p2, "%.2f"

    invoke-static {v0, p2, p1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p1

    goto :goto_0

    :cond_0
    const-string p1, "\u2014"

    :goto_0
    return-object p1
.end method

.method private odometerCard()V
    .locals 16

    .line 80
    move-object/from16 v0, p0

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->card()Landroid/widget/LinearLayout;

    move-result-object v1

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->row()Landroid/widget/LinearLayout;

    move-result-object v2

    const-string v3, "Od\u00f4metro do dia"

    const/16 v4, 0x12

    const v5, -0xb0f1a

    const/4 v6, 0x1

    invoke-direct {v0, v3, v4, v5, v6}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v3

    new-instance v4, Ljava/lang/StringBuilder;

    iget-object v5, v0, Lbr/com/corridacerta/Rota77Dashboard;->odoDay:Ljava/lang/String;

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->today()Ljava/lang/String;

    move-result-object v7

    invoke-virtual {v5, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v5

    if-eqz v5, :cond_0

    const-string v5, "Hoje"

    goto :goto_0

    :cond_0
    iget-object v5, v0, Lbr/com/corridacerta/Rota77Dashboard;->odoDay:Ljava/lang/String;

    invoke-direct {v0, v5}, Lbr/com/corridacerta/Rota77Dashboard;->date(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    :goto_0
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v5

    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v5, "  \u203a"

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    const/16 v5, 0xd

    const v7, -0x2b50c9

    invoke-direct {v0, v4, v5, v7, v6}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v4

    new-instance v5, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v8, 0x0

    const/4 v9, -0x2

    const/high16 v10, 0x3f800000    # 1.0f

    invoke-direct {v5, v8, v9, v10}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v2, v3, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const/high16 v3, 0x42400000    # 48.0f

    invoke-direct {v0, v3}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v3

    invoke-virtual {v4, v3}, Landroid/widget/TextView;->setMinHeight(I)V

    const/16 v3, 0x11

    invoke-virtual {v4, v3}, Landroid/widget/TextView;->setGravity(I)V

    invoke-virtual {v2, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    new-instance v3, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda19;

    invoke-direct {v3, v0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda19;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    invoke-virtual {v4, v3}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 81
    iget-object v2, v0, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    iget-object v3, v0, Lbr/com/corridacerta/Rota77Dashboard;->odoDay:Ljava/lang/String;

    invoke-virtual {v2, v3}, Lbr/com/corridacerta/Rota77Finance;->odometer(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v2

    iget-object v3, v0, Lbr/com/corridacerta/Rota77Dashboard;->drafts:Ljava/util/Map;

    iget-object v4, v0, Lbr/com/corridacerta/Rota77Dashboard;->odoDay:Ljava/lang/String;

    invoke-interface {v3, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, [Ljava/lang/String;

    const-string v4, ""

    if-eqz v3, :cond_1

    aget-object v5, v3, v8

    goto :goto_1

    :cond_1
    const-string v5, "start"

    invoke-virtual {v2, v5}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v11

    if-eqz v11, :cond_2

    invoke-virtual {v2, v5}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v11

    invoke-static {v11, v12}, Lbr/com/corridacerta/OdometerInput;->format(D)Ljava/lang/String;

    move-result-object v5

    goto :goto_1

    :cond_2
    move-object v5, v4

    :goto_1
    if-eqz v3, :cond_3

    aget-object v3, v3, v6

    goto :goto_2

    :cond_3
    const-string v3, "end"

    invoke-virtual {v2, v3}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v11

    if-eqz v11, :cond_4

    invoke-virtual {v2, v3}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v11

    invoke-static {v11, v12}, Lbr/com/corridacerta/OdometerInput;->format(D)Ljava/lang/String;

    move-result-object v3

    goto :goto_2

    :cond_4
    move-object v3, v4

    .line 82
    :goto_2
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->row()Landroid/widget/LinearLayout;

    move-result-object v11

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->column()Landroid/widget/LinearLayout;

    move-result-object v12

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->column()Landroid/widget/LinearLayout;

    move-result-object v13

    new-instance v14, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v14, v8, v9, v10}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    const/high16 v15, 0x40c00000    # 6.0f

    invoke-direct {v0, v15}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v7

    iput v7, v14, Landroid/widget/LinearLayout$LayoutParams;->rightMargin:I

    invoke-virtual {v11, v12, v14}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    new-instance v7, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v7, v8, v9, v10}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-direct {v0, v15}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v8

    iput v8, v7, Landroid/widget/LinearLayout$LayoutParams;->leftMargin:I

    invoke-virtual {v11, v13, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const-string v7, "Inicial"

    invoke-direct {v0, v12, v7, v5}, Lbr/com/corridacerta/Rota77Dashboard;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v5

    const-string v7, "Final"

    invoke-direct {v0, v13, v7, v3}, Lbr/com/corridacerta/Rota77Dashboard;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v3

    const/high16 v7, 0x41b80000    # 23.0f

    invoke-virtual {v5, v7}, Landroid/widget/EditText;->setTextSize(F)V

    invoke-virtual {v3, v7}, Landroid/widget/EditText;->setTextSize(F)V

    const-string v7, "Ex.: 10853"

    invoke-virtual {v5, v7}, Landroid/widget/EditText;->setHint(Ljava/lang/CharSequence;)V

    const-string v7, "Ao encerrar"

    invoke-virtual {v3, v7}, Landroid/widget/EditText;->setHint(Ljava/lang/CharSequence;)V

    invoke-virtual {v5, v6}, Landroid/widget/EditText;->setSingleLine(Z)V

    invoke-virtual {v3, v6}, Landroid/widget/EditText;->setSingleLine(Z)V

    const/4 v7, 0x5

    invoke-virtual {v5, v7}, Landroid/widget/EditText;->setImeOptions(I)V

    const/4 v7, 0x6

    invoke-virtual {v3, v7}, Landroid/widget/EditText;->setImeOptions(I)V

    invoke-virtual {v1, v11}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/16 v7, 0xe

    const v8, -0x2b50c9

    invoke-direct {v0, v4, v7, v8, v6}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v4

    invoke-virtual {v1, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 83
    new-instance v6, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda20;

    invoke-direct {v6, v0, v5, v3, v4}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda20;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/TextView;)V

    .line 84
    new-instance v4, Lbr/com/corridacerta/Rota77Dashboard$1;

    invoke-direct {v4, v0, v6}, Lbr/com/corridacerta/Rota77Dashboard$1;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Ljava/lang/Runnable;)V

    invoke-virtual {v5, v4}, Landroid/widget/EditText;->addTextChangedListener(Landroid/text/TextWatcher;)V

    invoke-virtual {v3, v4}, Landroid/widget/EditText;->addTextChangedListener(Landroid/text/TextWatcher;)V

    invoke-interface {v6}, Ljava/lang/Runnable;->run()V

    new-instance v4, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda21;

    invoke-direct {v4, v0, v5, v3, v2}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda21;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Landroid/widget/EditText;Landroid/widget/EditText;Lorg/json/JSONObject;)V

    const-string v2, "Salvar od\u00f4metro"

    invoke-direct {v0, v1, v2, v4}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    .line 85
    return-void
.end method

.method private pick(Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$DateAction;)V
    .locals 10

    .line 39
    const/4 v0, 0x1

    iput-boolean v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->editing:Z

    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v1

    invoke-static {p1}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    move-result-wide v2

    invoke-virtual {v1, v2, v3}, Ljava/util/Calendar;->setTimeInMillis(J)V

    new-instance p1, Landroid/app/DatePickerDialog;

    new-instance v6, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda64;

    invoke-direct {v6, p2}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda64;-><init>(Lbr/com/corridacerta/Rota77Dashboard$DateAction;)V

    invoke-virtual {v1, v0}, Ljava/util/Calendar;->get(I)I

    move-result v7

    const/4 p2, 0x2

    invoke-virtual {v1, p2}, Ljava/util/Calendar;->get(I)I

    move-result v8

    const/4 p2, 0x5

    invoke-virtual {v1, p2}, Ljava/util/Calendar;->get(I)I

    move-result v9

    move-object v4, p1

    move-object v5, p0

    invoke-direct/range {v4 .. v9}, Landroid/app/DatePickerDialog;-><init>(Landroid/content/Context;Landroid/app/DatePickerDialog$OnDateSetListener;III)V

    invoke-virtual {p1}, Landroid/app/DatePickerDialog;->getDatePicker()Landroid/widget/DatePicker;

    move-result-object p2

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    invoke-virtual {p2, v0, v1}, Landroid/widget/DatePicker;->setMaxDate(J)V

    new-instance p2, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda65;

    invoke-direct {p2, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda65;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    invoke-virtual {p1, p2}, Landroid/app/DatePickerDialog;->setOnDismissListener(Landroid/content/DialogInterface$OnDismissListener;)V

    invoke-virtual {p1}, Landroid/app/DatePickerDialog;->show()V

    return-void
.end method

.method private platformName()Ljava/lang/String;
    .locals 4

    .line 41
    const-string v0, "99"

    const-string v1, "Uber"

    const-string v2, "Todos os apps"

    const-string v3, "Rota77"

    filled-new-array {v2, v3, v0, v1}, [Ljava/lang/String;

    move-result-object v0

    iget v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->platform:I

    aget-object v0, v0, v1

    return-object v0
.end method

.method private platforms()V
    .locals 9

    .line 40
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->row()Landroid/widget/LinearLayout;

    move-result-object v0

    const-string v1, "99"

    const-string v2, "Uber"

    const-string v3, "Todos"

    const-string v4, "Rota77"

    filled-new-array {v3, v4, v1, v2}, [Ljava/lang/String;

    move-result-object v1

    const/4 v2, 0x0

    move v3, v2

    :goto_0
    const/4 v4, 0x4

    if-lt v3, v4, :cond_0

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->page:Landroid/widget/LinearLayout;

    invoke-virtual {v1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-void

    :cond_0
    aget-object v4, v1, v3

    iget v5, p0, Lbr/com/corridacerta/Rota77Dashboard;->platform:I

    const/4 v6, -0x1

    if-ne v5, v3, :cond_1

    move v5, v6

    goto :goto_1

    :cond_1
    const v5, -0xb0f1a

    :goto_1
    const/16 v7, 0xd

    const/4 v8, 0x1

    invoke-direct {p0, v4, v7, v5, v8}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v4

    const/16 v5, 0x11

    invoke-virtual {v4, v5}, Landroid/widget/TextView;->setGravity(I)V

    const/high16 v5, 0x42380000    # 46.0f

    invoke-direct {p0, v5}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v5

    invoke-virtual {v4, v5}, Landroid/widget/TextView;->setMinHeight(I)V

    iget v5, p0, Lbr/com/corridacerta/Rota77Dashboard;->platform:I

    if-ne v5, v3, :cond_2

    const v6, -0xe4e8f2

    :cond_2
    const/16 v5, 0x17

    invoke-direct {p0, v6, v5}, Lbr/com/corridacerta/Rota77Dashboard;->shape(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v5

    invoke-virtual {v4, v5}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    new-instance v5, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v6, -0x2

    const/high16 v7, 0x3f800000    # 1.0f

    invoke-direct {v5, v2, v6, v7}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    const/high16 v6, 0x40400000    # 3.0f

    invoke-direct {p0, v6}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v7

    invoke-direct {p0, v6}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v6

    const/high16 v8, 0x41800000    # 16.0f

    invoke-direct {p0, v8}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v8

    invoke-virtual {v5, v7, v2, v6, v8}, Landroid/widget/LinearLayout$LayoutParams;->setMargins(IIII)V

    invoke-virtual {v0, v4, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    new-instance v5, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda24;

    invoke-direct {v5, p0, v3}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda24;-><init>(Lbr/com/corridacerta/Rota77Dashboard;I)V

    invoke-virtual {v4, v5}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    add-int/lit8 v3, v3, 0x1

    goto :goto_0
.end method

.method private render()V
    .locals 16

    .line 25
    move-object/from16 v1, p0

    :try_start_0
    iget v0, v1, Lbr/com/corridacerta/Rota77Dashboard;->generation:I

    const/4 v2, 0x1

    add-int/2addr v0, v2

    iput v0, v1, Lbr/com/corridacerta/Rota77Dashboard;->generation:I

    .line 26
    new-instance v0, Lbr/com/corridacerta/Rota77Finance;

    invoke-virtual/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->getFilesDir()Ljava/io/File;

    move-result-object v4

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v5

    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Rota77App;->fee(Landroid/content/Context;)J

    move-result-wide v7

    move-object v3, v0

    invoke-direct/range {v3 .. v8}, Lbr/com/corridacerta/Rota77Finance;-><init>(Ljava/io/File;JJ)V

    iput-object v0, v1, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    .line 27
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->column()Landroid/widget/LinearLayout;

    move-result-object v0

    const v3, -0xf5f5f4

    invoke-virtual {v0, v3}, Landroid/widget/LinearLayout;->setBackgroundColor(I)V

    const/high16 v3, 0x41900000    # 18.0f

    invoke-direct {v1, v3}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v4

    const/high16 v5, 0x41200000    # 10.0f

    invoke-direct {v1, v5}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v6

    invoke-direct {v1, v3}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v7

    const/4 v8, 0x0

    invoke-virtual {v0, v4, v6, v7, v8}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 28
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->row()Landroid/widget/LinearLayout;

    move-result-object v4

    const-string v6, "Corrida Certa"

    const/16 v7, 0x15

    const v9, -0xb0f1a

    invoke-direct {v1, v6, v7, v9, v2}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v6

    new-instance v7, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v9, -0x2

    const/high16 v10, 0x3f800000    # 1.0f

    invoke-direct {v7, v8, v9, v10}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v4, v6, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Rota77App;->automatic(Landroid/content/Context;)Z

    move-result v6

    sget-object v7, Lbr/com/corridacerta/CopilotService;->instance:Lbr/com/corridacerta/CopilotService;

    if-eqz v7, :cond_0

    move v7, v2

    goto :goto_0

    :cond_0
    move v7, v8

    :goto_0
    if-nez v7, :cond_1

    const-string v11, "CONECTAR"

    goto :goto_1

    :cond_1
    if-eqz v6, :cond_2

    const-string v11, "\u25cf AUTO"

    goto :goto_1

    :cond_2
    const-string v11, "\u2161 PAUSA"

    :goto_1
    if-eqz v6, :cond_3

    if-eqz v7, :cond_3

    const v6, -0x2b50c9

    goto :goto_2

    :cond_3
    const v6, -0x626774

    :goto_2
    const/16 v14, 0xb

    invoke-direct {v1, v11, v14, v6, v2}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v6

    const/16 v11, 0x11

    invoke-virtual {v6, v11}, Landroid/widget/TextView;->setGravity(I)V

    invoke-direct {v1, v5}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v14

    const/high16 v15, 0x41600000    # 14.0f

    invoke-direct {v1, v15}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v12

    invoke-direct {v1, v5}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v13

    invoke-direct {v1, v15}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v15

    invoke-virtual {v6, v14, v12, v13, v15}, Landroid/widget/TextView;->setPadding(IIII)V

    const/16 v12, 0x12

    const v13, -0xe1e1dd

    invoke-direct {v1, v13, v12}, Lbr/com/corridacerta/Rota77Dashboard;->shape(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v12

    invoke-virtual {v6, v12}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    invoke-virtual {v4, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    new-instance v12, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda66;

    invoke-direct {v12, v1, v7}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda66;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Z)V

    invoke-virtual {v6, v12}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    invoke-virtual {v0, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 29
    new-instance v4, Landroid/widget/ScrollView;

    invoke-direct {v4, v1}, Landroid/widget/ScrollView;-><init>(Landroid/content/Context;)V

    invoke-virtual {v4, v2}, Landroid/widget/ScrollView;->setFillViewport(Z)V

    const/high16 v6, 0x20000

    invoke-virtual {v4, v6}, Landroid/widget/ScrollView;->setDescendantFocusability(I)V

    invoke-virtual {v4, v2}, Landroid/widget/ScrollView;->setFocusableInTouchMode(Z)V

    invoke-virtual {v4, v8}, Landroid/widget/ScrollView;->setClipToPadding(Z)V

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->column()Landroid/widget/LinearLayout;

    move-result-object v6

    iput-object v6, v1, Lbr/com/corridacerta/Rota77Dashboard;->page:Landroid/widget/LinearLayout;

    iget-object v6, v1, Lbr/com/corridacerta/Rota77Dashboard;->page:Landroid/widget/LinearLayout;

    invoke-direct {v1, v3}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v3

    const/high16 v7, 0x41b00000    # 22.0f

    invoke-direct {v1, v7}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v7

    invoke-virtual {v6, v8, v3, v8, v7}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    iget-object v3, v1, Lbr/com/corridacerta/Rota77Dashboard;->page:Landroid/widget/LinearLayout;

    invoke-virtual {v4, v3}, Landroid/widget/ScrollView;->addView(Landroid/view/View;)V

    new-instance v3, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v6, -0x1

    invoke-direct {v3, v6, v8, v10}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v0, v4, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 30
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->row()Landroid/widget/LinearLayout;

    move-result-object v3

    const/high16 v4, 0x41000000    # 8.0f

    invoke-direct {v1, v4}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v4

    invoke-direct {v1, v5}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v5

    invoke-virtual {v3, v8, v4, v8, v5}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    const/4 v4, 0x3

    new-array v5, v4, [Ljava/lang/String;

    const-string v6, "Ganhos"

    aput-object v6, v5, v8

    const-string v6, "Corridas"

    aput-object v6, v5, v2

    const-string v6, "Ajustes"

    const/4 v7, 0x2

    aput-object v6, v5, v7

    move v6, v8

    :goto_3
    if-lt v6, v4, :cond_8

    invoke-virtual {v0, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-virtual {v1, v0}, Lbr/com/corridacerta/Rota77Dashboard;->setContentView(Landroid/view/View;)V

    .line 31
    iget v0, v1, Lbr/com/corridacerta/Rota77Dashboard;->tab:I

    if-nez v0, :cond_4

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->gains()V

    goto/16 :goto_6

    :cond_4
    iget v0, v1, Lbr/com/corridacerta/Rota77Dashboard;->tab:I

    if-ne v0, v2, :cond_5

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->rides()V

    goto/16 :goto_6

    :cond_5
    iget v0, v1, Lbr/com/corridacerta/Rota77Dashboard;->tab:I

    if-ne v0, v7, :cond_6

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->settings()V

    goto/16 :goto_6

    :cond_6
    iget v0, v1, Lbr/com/corridacerta/Rota77Dashboard;->tab:I

    if-ne v0, v4, :cond_7

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->help()V

    goto :goto_6

    :cond_7
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->card()Landroid/widget/LinearLayout;

    move-result-object v0

    const-string v2, "Voltar aos ganhos"

    new-instance v3, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda68;

    invoke-direct {v3, v1}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda68;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    invoke-direct {v1, v0, v2, v3}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    new-instance v0, Lbr/com/corridacerta/Rota77FinancePanel;

    iget-object v2, v1, Lbr/com/corridacerta/Rota77Dashboard;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-direct {v0, v1, v2}, Lbr/com/corridacerta/Rota77FinancePanel;-><init>(Landroid/app/Activity;Lbr/com/corridacerta/Rota77Ledger;)V

    iget-object v2, v1, Lbr/com/corridacerta/Rota77Dashboard;->page:Landroid/widget/LinearLayout;

    new-instance v3, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda69;

    invoke-direct {v3, v1}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda69;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    invoke-virtual {v0, v2, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->show(Landroid/widget/LinearLayout;Ljava/lang/Runnable;)V

    .line 32
    goto :goto_6

    .line 30
    :cond_8
    aget-object v12, v5, v6

    iget v14, v1, Lbr/com/corridacerta/Rota77Dashboard;->tab:I

    if-ne v14, v6, :cond_9

    const v14, -0x2b50c9

    goto :goto_4

    :cond_9
    const v14, -0x626774

    :goto_4
    iget v15, v1, Lbr/com/corridacerta/Rota77Dashboard;->tab:I

    if-ne v15, v6, :cond_a

    move v15, v2

    goto :goto_5

    :cond_a
    move v15, v8

    :goto_5
    const/16 v2, 0xe

    invoke-direct {v1, v12, v2, v14, v15}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v2

    invoke-virtual {v2, v11}, Landroid/widget/TextView;->setGravity(I)V

    const/high16 v12, 0x42480000    # 50.0f

    invoke-direct {v1, v12}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v12

    invoke-virtual {v2, v12}, Landroid/widget/TextView;->setMinHeight(I)V

    iget v12, v1, Lbr/com/corridacerta/Rota77Dashboard;->tab:I

    if-ne v12, v6, :cond_b

    const/16 v12, 0x10

    invoke-direct {v1, v13, v12}, Lbr/com/corridacerta/Rota77Dashboard;->shape(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v12

    invoke-virtual {v2, v12}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    :cond_b
    new-instance v12, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v12, v8, v9, v10}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v3, v2, v12}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    new-instance v12, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda67;

    invoke-direct {v12, v1, v6}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda67;-><init>(Lbr/com/corridacerta/Rota77Dashboard;I)V

    invoke-virtual {v2, v12}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    add-int/lit8 v6, v6, 0x1

    const/4 v2, 0x1

    goto/16 :goto_3

    .line 32
    :catch_0
    move-exception v0

    invoke-direct {v1, v0}, Lbr/com/corridacerta/Rota77Dashboard;->fatal(Ljava/lang/Exception;)V

    :goto_6
    return-void
.end method

.method private reportCard()V
    .locals 5

    .line 68
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    invoke-virtual {v0}, Lbr/com/corridacerta/Rota77Finance;->periods()Lorg/json/JSONArray;

    move-result-object v0

    const/4 v1, 0x0

    const/4 v2, 0x0

    :goto_0
    invoke-virtual {v0}, Lorg/json/JSONArray;->length()I

    move-result v3

    if-lt v2, v3, :cond_2

    if-eqz v1, :cond_1

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->from:Ljava/lang/String;

    const-string v2, "2026-11-12"

    invoke-virtual {v0, v2}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v0

    if-gtz v0, :cond_1

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->to:Ljava/lang/String;

    const-string v2, "2026-11-05"

    invoke-virtual {v0, v2}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v0

    if-gez v0, :cond_0

    goto :goto_1

    :cond_0
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->card()Landroid/widget/LinearLayout;

    move-result-object v0

    const-string v2, "Conferido at\u00e9 12/11"

    invoke-direct {p0, v0, v2}, Lbr/com/corridacerta/Rota77Dashboard;->title(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    const-string v2, "report_rota99_cents"

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v2

    invoke-direct {p0, v2, v3}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v2

    const-string v3, "Rota77 + 99"

    invoke-direct {p0, v0, v3, v2}, Lbr/com/corridacerta/Rota77Dashboard;->item(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    const-string v2, "Od\u00f4metro"

    const-string v3, "9.450 \u2192 11.190"

    invoke-direct {p0, v0, v2, v3}, Lbr/com/corridacerta/Rota77Dashboard;->item(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    const-string v2, "1.740 km \u2022 4 tanques estimados em R$219 cada."

    invoke-direct {p0, v0, v2}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    new-instance v2, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda16;

    invoke-direct {v2, p0, v1}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda16;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Lorg/json/JSONObject;)V

    const-string v1, "Ver custos desse fechamento"

    invoke-direct {p0, v0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    :cond_1
    :goto_1
    return-void

    :cond_2
    invoke-virtual {v0, v2}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v3

    const-string v4, "id"

    invoke-virtual {v3, v4}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    const-string v4, "eric-confirmed-20261112"

    invoke-virtual {v4, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_3

    invoke-virtual {v0, v2}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v1

    :cond_3
    add-int/lit8 v2, v2, 0x1

    goto :goto_0
.end method

.method private rideDetails(Lorg/json/JSONObject;)V
    .locals 3

    .line 91
    new-instance v0, Landroid/app/AlertDialog$Builder;

    invoke-direct {v0, p0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "Corrida "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v2, "order"

    invoke-virtual {p1, v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "reason"

    invoke-virtual {p1, v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v2

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v2, "\n\n"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "fingerprint"

    invoke-virtual {p1, v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/app/AlertDialog$Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    const-string v1, "Fechar"

    const/4 v2, 0x0

    invoke-virtual {v0, v1, v2}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    new-instance v1, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda15;

    invoke-direct {v1, p0, p1}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda15;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Lorg/json/JSONObject;)V

    const-string p1, "Conferir recebido"

    invoke-virtual {v0, p1, v1}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    invoke-virtual {p1}, Landroid/app/AlertDialog$Builder;->show()Landroid/app/AlertDialog;

    return-void
.end method

.method private rideTile(Landroid/widget/LinearLayout;Lorg/json/JSONObject;)V
    .locals 10

    .line 90
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->column()Landroid/widget/LinearLayout;

    move-result-object v0

    const/high16 v1, 0x41400000    # 12.0f

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v1

    const/high16 v2, 0x41600000    # 14.0f

    invoke-direct {p0, v2}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v2

    const/4 v3, 0x0

    invoke-virtual {v0, v3, v1, v3, v2}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    invoke-virtual {p1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-static {p2}, Lbr/com/corridacerta/DashboardData;->end(Lorg/json/JSONObject;)J

    move-result-wide v1

    const-wide/16 v3, 0x0

    cmp-long p1, v1, v3

    const-string v5, "first_seen"

    if-gtz p1, :cond_0

    invoke-virtual {p2, v5}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    :cond_0
    const-string p1, "platform"

    invoke-virtual {p2, p1}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v6

    const-string v7, "99"

    invoke-virtual {v7, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v6

    if-eqz v6, :cond_1

    goto :goto_0

    :cond_1
    const-string v6, "uber"

    invoke-virtual {p2, p1}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v6, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-eqz p1, :cond_2

    const-string v7, "Uber"

    goto :goto_0

    :cond_2
    const-string v7, "Rota77"

    :goto_0
    new-instance p1, Ljava/text/SimpleDateFormat;

    const-string v6, "HH:mm"

    sget-object v8, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    invoke-direct {p1, v6, v8}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    new-instance v6, Ljava/util/Date;

    invoke-virtual {p2, v5, v1, v2}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;J)J

    move-result-wide v8

    invoke-direct {v6, v8, v9}, Ljava/util/Date;-><init>(J)V

    invoke-virtual {p1, v6}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object p1

    new-instance v5, Ljava/lang/StringBuilder;

    invoke-static {v7}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v6

    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v6, "  \u2022  "

    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-virtual {v5, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p2}, Lbr/com/corridacerta/DashboardData;->fare(Lorg/json/JSONObject;)J

    move-result-wide v5

    invoke-direct {p0, v5, v6}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v5

    invoke-direct {p0, v0, p1, v5}, Lbr/com/corridacerta/Rota77Dashboard;->item(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    invoke-static {p2}, Lbr/com/corridacerta/DashboardData;->totalKm(Lorg/json/JSONObject;)D

    move-result-wide v5

    invoke-static {v5, v6}, Ljava/lang/Double;->isFinite(D)Z

    move-result p1

    if-eqz p1, :cond_3

    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p0, v5, v6}, Lbr/com/corridacerta/Rota77Dashboard;->num(D)Ljava/lang/String;

    move-result-object v7

    invoke-static {v7}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v7

    invoke-direct {p1, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v7, " km  \u2022  "

    invoke-virtual {p1, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-static {p2}, Lbr/com/corridacerta/DashboardData;->fare(Lorg/json/JSONObject;)J

    move-result-wide v7

    long-to-double v7, v7

    div-double/2addr v7, v5

    invoke-static {v7, v8}, Ljava/lang/Math;->round(D)J

    move-result-wide v7

    invoke-direct {p0, v7, v8}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v7

    invoke-virtual {p1, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v7, "/km"

    invoke-virtual {p1, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    goto :goto_1

    :cond_3
    const-string p1, "Dist\u00e2ncia n\u00e3o identificada"

    :goto_1
    const/16 v7, 0xf

    invoke-static {p2}, Lbr/com/corridacerta/DashboardData;->color(Lorg/json/JSONObject;)I

    move-result v8

    const/4 v9, 0x1

    invoke-direct {p0, p1, v7, v8, v9}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object p1

    invoke-virtual {v0, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    new-instance p1, Ljava/lang/StringBuilder;

    invoke-static {v1, v2}, Lbr/com/corridacerta/Rota77Ledger;->day(J)Ljava/lang/String;

    move-result-object v1

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->date(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    invoke-direct {p1, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v1, " \u2022 "

    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-static {p2}, Lbr/com/corridacerta/DashboardData;->end(Lorg/json/JSONObject;)J

    move-result-wide v1

    cmp-long v1, v1, v3

    if-lez v1, :cond_5

    const-string v1, "paid_cents"

    invoke-virtual {p2, v1}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_4

    const-string v1, "Recebido"

    goto :goto_2

    :cond_4
    const-string v1, "Finalizada \u00b7 valor estimado"

    goto :goto_2

    :cond_5
    const-string v1, "Pendente"

    :goto_2
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-direct {p0, v0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    invoke-static {v5, v6}, Ljava/lang/Double;->isFinite(D)Z

    move-result p1

    if-eqz p1, :cond_6

    const-string p1, "Busca + viagem \u2022 dist\u00e2ncia estimada da oferta"

    invoke-direct {p0, v0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    :cond_6
    const/16 p1, 0xd

    const v1, -0x2b50c9

    const-string v2, "Ver detalhes  \u203a"

    invoke-direct {p0, v2, p1, v1, v9}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object p1

    const/high16 v1, 0x42300000    # 44.0f

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v1

    invoke-virtual {p1, v1}, Landroid/widget/TextView;->setMinHeight(I)V

    invoke-virtual {v0, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    new-instance p1, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda23;

    invoke-direct {p1, p0, p2}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda23;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Lorg/json/JSONObject;)V

    invoke-virtual {v0, p1}, Landroid/widget/LinearLayout;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    new-instance p1, Landroid/view/View;

    invoke-direct {p1, p0}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    const p2, -0x171210

    invoke-virtual {p1, p2}, Landroid/view/View;->setBackgroundColor(I)V

    new-instance p2, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v1, 0x3f800000    # 1.0f

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v1

    const/4 v2, -0x1

    invoke-direct {p2, v2, v1}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v0, p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-void
.end method

.method private rides()V
    .locals 10

    .line 89
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->filters()V

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->platforms()V

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->card()Landroid/widget/LinearLayout;

    move-result-object v7

    const-string v0, "Minhas corridas"

    invoke-direct {p0, v7, v0}, Lbr/com/corridacerta/Rota77Dashboard;->title(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->row()Landroid/widget/LinearLayout;

    move-result-object v0

    const-string v1, "Aceitas"

    const-string v2, "Propostas"

    const-string v3, "Finalizadas"

    filled-new-array {v3, v1, v2}, [Ljava/lang/String;

    move-result-object v1

    const/4 v2, 0x0

    move v3, v2

    :goto_0
    const/4 v4, 0x3

    const/4 v5, 0x1

    if-lt v3, v4, :cond_2

    invoke-virtual {v7, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    iget v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->rideTab:I

    if-nez v0, :cond_0

    const-string v0, "S\u00f3 corridas finalizadas. Totais manuais ficam em Ganhos."

    goto :goto_1

    :cond_0
    iget v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->rideTab:I

    if-ne v0, v5, :cond_1

    const-string v0, "Confirmadas, ainda sem finaliza\u00e7\u00e3o."

    goto :goto_1

    :cond_1
    const-string v0, "Aguardando confirma\u00e7\u00e3o; n\u00e3o entram nos ganhos."

    :goto_1
    invoke-direct {p0, v7, v0}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    iget v2, p0, Lbr/com/corridacerta/Rota77Dashboard;->generation:I

    iget v3, p0, Lbr/com/corridacerta/Rota77Dashboard;->platform:I

    iget v4, p0, Lbr/com/corridacerta/Rota77Dashboard;->rideTab:I

    iget-object v5, p0, Lbr/com/corridacerta/Rota77Dashboard;->from:Ljava/lang/String;

    iget-object v6, p0, Lbr/com/corridacerta/Rota77Dashboard;->to:Ljava/lang/String;

    iget-object v8, p0, Lbr/com/corridacerta/Rota77Dashboard;->calc:Ljava/util/concurrent/ExecutorService;

    new-instance v9, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda11;

    move-object v0, v9

    move-object v1, p0

    invoke-direct/range {v0 .. v7}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda11;-><init>(Lbr/com/corridacerta/Rota77Dashboard;IIILjava/lang/String;Ljava/lang/String;Landroid/widget/LinearLayout;)V

    invoke-interface {v8, v9}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    return-void

    :cond_2
    aget-object v4, v1, v3

    iget v6, p0, Lbr/com/corridacerta/Rota77Dashboard;->rideTab:I

    if-ne v6, v3, :cond_3

    const v6, -0x2b50c9

    goto :goto_2

    :cond_3
    const v6, -0x626774

    :goto_2
    iget v8, p0, Lbr/com/corridacerta/Rota77Dashboard;->rideTab:I

    if-ne v8, v3, :cond_4

    goto :goto_3

    :cond_4
    move v5, v2

    :goto_3
    const/16 v8, 0xc

    invoke-direct {p0, v4, v8, v6, v5}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v4

    const/16 v5, 0x11

    invoke-virtual {v4, v5}, Landroid/widget/TextView;->setGravity(I)V

    const/high16 v5, 0x42400000    # 48.0f

    invoke-direct {p0, v5}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v5

    invoke-virtual {v4, v5}, Landroid/widget/TextView;->setMinHeight(I)V

    iget v5, p0, Lbr/com/corridacerta/Rota77Dashboard;->rideTab:I

    if-ne v5, v3, :cond_5

    const v5, -0xe1e1dd

    invoke-direct {p0, v5, v8}, Lbr/com/corridacerta/Rota77Dashboard;->shape(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v5

    invoke-virtual {v4, v5}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    :cond_5
    new-instance v5, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v6, -0x2

    const/high16 v8, 0x3f800000    # 1.0f

    invoke-direct {v5, v2, v6, v8}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v0, v4, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    new-instance v5, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda10;

    invoke-direct {v5, p0, v3}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda10;-><init>(Lbr/com/corridacerta/Rota77Dashboard;I)V

    invoke-virtual {v4, v5}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    add-int/lit8 v3, v3, 0x1

    goto :goto_0
.end method

.method private row()Landroid/widget/LinearLayout;
    .locals 2

    .line 18
    new-instance v0, Landroid/widget/LinearLayout;

    invoke-direct {v0, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/16 v1, 0x10

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setGravity(I)V

    return-object v0
.end method

.method private selectWindow()V
    .locals 3

    .line 37
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->mode:Ljava/lang/String;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->anchor:Ljava/lang/String;

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->today()Ljava/lang/String;

    move-result-object v2

    invoke-static {v0, v1, v2}, Lbr/com/corridacerta/EarningsSummary;->window(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[Ljava/lang/String;

    move-result-object v0

    const/4 v1, 0x0

    aget-object v1, v0, v1

    iput-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->from:Ljava/lang/String;

    const/4 v1, 0x1

    aget-object v0, v0, v1

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->to:Ljava/lang/String;

    const/16 v0, 0x1e

    iput v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->limit:I

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method private settings()V
    .locals 5

    .line 92
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->card()Landroid/widget/LinearLayout;

    move-result-object v0

    const-string v1, "Autom\u00e1tico do Rota"

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->title(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    const-string v1, "Cores por km: vermelho abaixo de R$1,50 \u2022 amarelo R$1,50\u20131,89 \u2022 verde R$1,90\u20131,99 \u2022 azul a partir de R$2,00. As cores n\u00e3o alteram o aceite autom\u00e1tico."

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->rule(Landroid/content/Context;)Ljava/lang/String;

    move-result-object v1

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    const-string v1, "Negocia abaixo de R$1,90/km: proposta de pelo menos R$2,00/km, somando busca + viagem. M\u00ednimo de R$10. Bairros especiais acima de R$2,20/km."

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->automatic(Landroid/content/Context;)Z

    move-result v1

    if-eqz v1, :cond_0

    const-string v1, "Pausar autom\u00e1tico"

    goto :goto_0

    :cond_0
    const-string v1, "Ligar autom\u00e1tico"

    :goto_0
    new-instance v2, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda40;

    invoke-direct {v2, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda40;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    invoke-direct {p0, v0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "Valor m\u00ednimo: "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->minimum(Landroid/content/Context;)J

    move-result-wide v2

    invoke-direct {p0, v2, v3}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    new-instance v2, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda41;

    invoke-direct {v2, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda41;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    invoke-direct {p0, v0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "Taxa m\u00ednima: "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->rateMinimum(Landroid/content/Context;)J

    move-result-wide v2

    invoke-direct {p0, v2, v3}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "/km"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    new-instance v2, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda42;

    invoke-direct {v2, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda42;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    invoke-direct {p0, v0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    .line 93
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->card()Landroid/widget/LinearLayout;

    move-result-object v0

    const-string v1, "Custos do carro"

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->title(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->today()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Lbr/com/corridacerta/Rota77Finance;->profile(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "weekly_cents"

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v2

    invoke-direct {p0, v2, v3}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v2

    const-string v3, "Aluguel semanal"

    invoke-direct {p0, v0, v3, v2}, Lbr/com/corridacerta/Rota77Dashboard;->item(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "tank_cents"

    invoke-virtual {v1, v3}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v3

    invoke-direct {p0, v3, v4}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v3

    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v3

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v3, " / "

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, "tank_km"

    invoke-virtual {v1, v3}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v3

    invoke-direct {p0, v3, v4}, Lbr/com/corridacerta/Rota77Dashboard;->num(D)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, " km"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    const-string v2, "Tanque / autonomia"

    invoke-direct {p0, v0, v2, v1}, Lbr/com/corridacerta/Rota77Dashboard;->item(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    new-instance v1, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda43;

    invoke-direct {v1, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda43;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string v2, "Editar custos"

    invoke-direct {p0, v0, v2, v1}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    .line 94
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->card()Landroid/widget/LinearLayout;

    move-result-object v0

    const-string v1, "Registro da 99"

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->title(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    const-string v1, "Leitura passiva da avalia\u00e7\u00e3o e de Seus ganhos. Busca + viagem s\u00e3o estimativas da oferta; faltando dist\u00e2ncia, fica sem R$/km. Valores conferidos por dia substituem os registros anteriores; corridas posteriores entram automaticamente."

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    invoke-static {}, Lbr/com/corridacerta/Receipt99Reader;->status()Ljava/lang/String;

    move-result-object v1

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    const-string v1, "Abra Seus ganhos \u2192 Di\u00e1rios na 99. Se a data n\u00e3o estiver vis\u00edvel, confirme em Ganhos no Corrida Certa. Leitura funciona com o aceite em pausa."

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    const-string v1, "Uber: edi\u00e7\u00e3o manual do total di\u00e1rio em Ganhos \u2192 Editar Uber."

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->card()Landroid/widget/LinearLayout;

    move-result-object v0

    const-string v1, "Mais op\u00e7\u00f5es"

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->title(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    new-instance v1, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda44;

    invoke-direct {v1, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda44;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string v2, "Fechamentos anteriores e exporta\u00e7\u00e3o"

    invoke-direct {p0, v0, v2, v1}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    new-instance v1, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda45;

    invoke-direct {v1, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda45;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string v2, "Ajuda e diagn\u00f3stico \u2022 4.98"

    invoke-direct {p0, v0, v2, v1}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "Campainha: "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v2

    const-string v3, "rota77AcceptSound"

    const/4 v4, 0x1

    invoke-interface {v2, v3, v4}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v2

    if-eqz v2, :cond_1

    const-string v2, "ligada"

    goto :goto_1

    :cond_1
    const-string v2, "desligada"

    :goto_1
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    new-instance v2, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda46;

    invoke-direct {v2, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda46;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    invoke-direct {p0, v0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    .line 95
    return-void
.end method

.method private shape(II)Landroid/graphics/drawable/GradientDrawable;
    .locals 1

    .line 16
    new-instance v0, Landroid/graphics/drawable/GradientDrawable;

    invoke-direct {v0}, Landroid/graphics/drawable/GradientDrawable;-><init>()V

    invoke-virtual {v0, p1}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    int-to-float p1, p2

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result p1

    int-to-float p1, p1

    invoke-virtual {v0, p1}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V

    return-object v0
.end method

.method private smallAction(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V
    .locals 5

    .line 74
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->column()Landroid/widget/LinearLayout;

    move-result-object v0

    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v2, -0x2

    const/high16 v3, 0x3f800000    # 1.0f

    const/4 v4, 0x0

    invoke-direct {v1, v4, v2, v3}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    const/high16 v2, 0x40400000    # 3.0f

    invoke-direct {p0, v2}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v3

    invoke-direct {p0, v2}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v2

    invoke-virtual {v1, v3, v4, v2, v4}, Landroid/widget/LinearLayout$LayoutParams;->setMargins(IIII)V

    invoke-virtual {p1, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    invoke-direct {p0, v0, p2, p3}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    return-void
.end method

.method private stat(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V
    .locals 5

    .line 73
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->column()Landroid/widget/LinearLayout;

    move-result-object v0

    const/high16 v1, 0x41600000    # 14.0f

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v1

    const/high16 v2, 0x41000000    # 8.0f

    invoke-direct {p0, v2}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v2

    const/4 v3, 0x0

    invoke-virtual {v0, v3, v1, v2, v3}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    const/16 v1, 0xa

    const v2, -0x626774

    const/4 v4, 0x1

    invoke-direct {p0, p2, v1, v2, v4}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object p2

    invoke-virtual {v0, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/16 p2, 0x14

    const v1, -0xb0f1a

    invoke-direct {p0, p3, p2, v1, v4}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object p2

    invoke-virtual {v0, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    new-instance p2, Landroid/widget/LinearLayout$LayoutParams;

    const/4 p3, -0x2

    const/high16 v1, 0x3f800000    # 1.0f

    invoke-direct {p2, v3, p3, v1}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {p1, v0, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-void
.end method

.method private sync99Card()V
    .locals 5

    .line 67
    new-instance v0, Lbr/com/corridacerta/Receipt99;

    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Dashboard;->getFilesDir()Ljava/io/File;

    move-result-object v1

    invoke-direct {v0, v1}, Lbr/com/corridacerta/Receipt99;-><init>(Ljava/io/File;)V

    invoke-virtual {v0}, Lbr/com/corridacerta/Receipt99;->snapshot()Lorg/json/JSONObject;

    move-result-object v0

    const-string v1, "pending_earnings"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v0

    if-nez v0, :cond_0

    return-void

    :cond_0
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->card()Landroid/widget/LinearLayout;

    move-result-object v1

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "99 \u2022 total lido: "

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v3, "cents"

    invoke-virtual {v0, v3}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v3

    invoke-direct {p0, v3, v4}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->title(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    const-string v2, "A data ou o per\u00edodo n\u00e3o ficaram claros na tela da 99. Escolha o dia para confirmar este total."

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    new-instance v2, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda38;

    invoke-direct {v2, p0, v0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda38;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Lorg/json/JSONObject;)V

    const-string v0, "Confirmar a data desse total"

    invoke-direct {p0, v1, v0, v2}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    return-void
.end method

.method private text(Ljava/lang/String;IIZ)Landroid/widget/TextView;
    .locals 1

    .line 17
    new-instance v0, Landroid/widget/TextView;

    invoke-direct {v0, p0}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V

    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    invoke-virtual {v0, p3}, Landroid/widget/TextView;->setTextColor(I)V

    int-to-float p1, p2

    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setTextSize(F)V

    if-eqz p4, :cond_0

    const-string p1, "sans-serif-medium"

    goto :goto_0

    :cond_0
    const-string p1, "sans-serif"

    :goto_0
    invoke-static {p1, p4}, Landroid/graphics/Typeface;->create(Ljava/lang/String;I)Landroid/graphics/Typeface;

    move-result-object p1

    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;)V

    const-string p1, "tnum"

    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setFontFeatureSettings(Ljava/lang/String;)V

    const/high16 p1, 0x40800000    # 4.0f

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result p2

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result p1

    const/4 p3, 0x0

    invoke-virtual {v0, p3, p2, p3, p1}, Landroid/widget/TextView;->setPadding(IIII)V

    return-object v0
.end method

.method private title(Landroid/widget/LinearLayout;Ljava/lang/String;)V
    .locals 3

    .line 20
    const v0, -0xb0f1a

    const/4 v1, 0x1

    const/16 v2, 0x12

    invoke-direct {p0, p2, v2, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object p2

    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-void
.end method

.method private today()Ljava/lang/String;
    .locals 2

    .line 15
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    invoke-static {v0, v1}, Lbr/com/corridacerta/Rota77Ledger;->day(J)Ljava/lang/String;

    move-result-object v0

    return-object v0
.end method

.method private workTimeCard()V
    .locals 8

    .line 70
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    new-instance v2, Lbr/com/corridacerta/WorkTime;

    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Dashboard;->getFilesDir()Ljava/io/File;

    move-result-object v3

    invoke-direct {v2, v3}, Lbr/com/corridacerta/WorkTime;-><init>(Ljava/io/File;)V

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->card()Landroid/widget/LinearLayout;

    move-result-object v3

    const-string v4, "Tempo trabalhado hoje"

    invoke-direct {p0, v3, v4}, Lbr/com/corridacerta/Rota77Dashboard;->title(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->today()Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v2, v4, v0, v1}, Lbr/com/corridacerta/WorkTime;->elapsed(Ljava/lang/String;J)J

    move-result-wide v4

    invoke-static {v4, v5}, Lbr/com/corridacerta/WorkTime;->duration(J)Ljava/lang/String;

    move-result-object v4

    const v5, -0xb0f1a

    const/4 v6, 0x1

    const/16 v7, 0x19

    invoke-direct {p0, v4, v7, v5, v6}, Lbr/com/corridacerta/Rota77Dashboard;->text(Ljava/lang/String;IIZ)Landroid/widget/TextView;

    move-result-object v4

    invoke-virtual {v3, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-virtual {v2, v0, v1}, Lbr/com/corridacerta/WorkTime;->running(J)Z

    move-result v4

    if-eqz v4, :cond_0

    const-string v4, "Contando trabalho + espera. Pause nas folgas."

    goto :goto_0

    :cond_0
    const-string v4, "Cron\u00f4metro pausado. Voc\u00ea tamb\u00e9m pode informar o total."

    :goto_0
    invoke-direct {p0, v3, v4}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->row()Landroid/widget/LinearLayout;

    move-result-object v4

    invoke-virtual {v3, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-virtual {v2, v0, v1}, Lbr/com/corridacerta/WorkTime;->running(J)Z

    move-result v0

    if-eqz v0, :cond_1

    const-string v0, "Pausar tempo"

    goto :goto_1

    :cond_1
    const-string v0, "Iniciar tempo"

    :goto_1
    new-instance v1, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda36;

    invoke-direct {v1, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda36;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    invoke-direct {p0, v4, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->smallAction(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    new-instance v0, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda37;

    invoke-direct {v0, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda37;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string v1, "Editar horas"

    invoke-direct {p0, v4, v1, v0}, Lbr/com/corridacerta/Rota77Dashboard;->smallAction(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    const-string v0, "Continua com a tela fechada; encerra \u00e0 meia-noite. Atualize os ganhos para rever as m\u00e9dias."

    invoke-direct {p0, v3, v0}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    return-void
.end method


# virtual methods
.method synthetic lambda$0$br-com-corridacerta-Rota77Dashboard(Lbr/com/corridacerta/Rota77Dashboard$Action;Landroid/view/View;)V
    .locals 0

    .line 21
    :try_start_0
    invoke-interface {p1}, Lbr/com/corridacerta/Rota77Dashboard$Action;->run()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception p1

    invoke-virtual {p1}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object p1

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->message(Ljava/lang/String;)V

    :goto_0
    return-void
.end method

.method synthetic lambda$1$br-com-corridacerta-Rota77Dashboard(ZLandroid/view/View;)V
    .locals 0

    .line 28
    if-nez p1, :cond_0

    new-instance p1, Landroid/content/Intent;

    const-string p2, "android.settings.ACCESSIBILITY_SETTINGS"

    invoke-direct {p1, p2}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    invoke-virtual {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->startActivity(Landroid/content/Intent;)V

    goto :goto_0

    :cond_0
    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->toggle(Landroid/content/Context;)V

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    :goto_0
    return-void
.end method

.method synthetic lambda$11$br-com-corridacerta-Rota77Dashboard(Landroid/content/DialogInterface;)V
    .locals 0

    .line 39
    const/4 p1, 0x0

    iput-boolean p1, p0, Lbr/com/corridacerta/Rota77Dashboard;->editing:Z

    return-void
.end method

.method synthetic lambda$12$br-com-corridacerta-Rota77Dashboard(ILandroid/view/View;)V
    .locals 0

    .line 40
    iput p1, p0, Lbr/com/corridacerta/Rota77Dashboard;->platform:I

    const/16 p1, 0x1e

    iput p1, p0, Lbr/com/corridacerta/Rota77Dashboard;->limit:I

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$13$br-com-corridacerta-Rota77Dashboard()V
    .locals 2

    .line 45
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->today()Ljava/lang/String;

    move-result-object v0

    const/4 v1, 0x2

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->editPlatform(Ljava/lang/String;I)V

    return-void
.end method

.method synthetic lambda$14$br-com-corridacerta-Rota77Dashboard()V
    .locals 2

    .line 45
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->today()Ljava/lang/String;

    move-result-object v0

    const/4 v1, 0x3

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->editPlatform(Ljava/lang/String;I)V

    return-void
.end method

.method synthetic lambda$15$br-com-corridacerta-Rota77Dashboard()V
    .locals 2

    .line 45
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->today()Ljava/lang/String;

    move-result-object v0

    new-instance v1, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda49;

    invoke-direct {v1, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda49;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->pick(Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$DateAction;)V

    return-void
.end method

.method synthetic lambda$16$br-com-corridacerta-Rota77Dashboard(Ljava/lang/String;)V
    .locals 0

    .line 45
    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->chooseIncome(Ljava/lang/String;)V

    return-void
.end method

.method synthetic lambda$17$br-com-corridacerta-Rota77Dashboard()V
    .locals 1

    .line 49
    const-string v0, "Aguarde o carregamento do per\u00edodo."

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77Dashboard;->message(Ljava/lang/String;)V

    return-void
.end method

.method synthetic lambda$18$br-com-corridacerta-Rota77Dashboard()V
    .locals 0

    .line 49
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$19$br-com-corridacerta-Rota77Dashboard(ILbr/com/corridacerta/Rota77Finance;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ILandroid/widget/LinearLayout;JLandroid/widget/TextView;Landroid/widget/TextView;Landroid/widget/LinearLayout;Landroid/widget/TextView;Landroid/widget/TextView;Landroid/widget/TextView;Landroid/widget/LinearLayout;Landroid/widget/LinearLayout;Landroid/widget/LinearLayout;Landroid/widget/LinearLayout;Landroid/widget/LinearLayout;Landroid/widget/TextView;Landroid/widget/LinearLayout;Landroid/widget/LinearLayout;Landroid/widget/TextView;Landroid/widget/LinearLayout;)V
    .locals 30

    .line 51
    move-object/from16 v15, p0

    move/from16 v14, p1

    move-object/from16 v0, p3

    move-object/from16 v1, p4

    move/from16 v8, p6

    iget v2, v15, Lbr/com/corridacerta/Rota77Dashboard;->generation:I

    if-eq v14, v2, :cond_0

    return-void

    :cond_0
    :try_start_0
    iget-object v2, v15, Lbr/com/corridacerta/Rota77Dashboard;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    move-object/from16 v3, p2

    move-object/from16 v4, p5

    invoke-static {v3, v2, v0, v1, v4}, Lbr/com/corridacerta/EarningsSummary;->range(Lbr/com/corridacerta/Rota77Finance;Lbr/com/corridacerta/Rota77Ledger;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v7

    new-instance v2, Lbr/com/corridacerta/WorkTime;

    invoke-virtual/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->getFilesDir()Ljava/io/File;

    move-result-object v3

    invoke-direct {v2, v3}, Lbr/com/corridacerta/WorkTime;-><init>(Ljava/io/File;)V

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v3

    invoke-virtual {v2, v7, v3, v4}, Lbr/com/corridacerta/WorkTime;->range(Lorg/json/JSONObject;J)Lorg/json/JSONObject;

    move-result-object v18

    invoke-virtual/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->getFilesDir()Ljava/io/File;

    move-result-object v2

    iget-object v3, v15, Lbr/com/corridacerta/Rota77Dashboard;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-virtual {v3}, Lbr/com/corridacerta/Rota77Ledger;->snapshot()Lorg/json/JSONObject;

    move-result-object v3

    invoke-static {v2, v3}, Lbr/com/corridacerta/Receipt99;->merge(Ljava/io/File;Lorg/json/JSONObject;)Lorg/json/JSONObject;

    move-result-object v2

    const/4 v3, 0x0

    invoke-static {v2, v8, v3, v0, v1}, Lbr/com/corridacerta/DashboardData;->rides(Lorg/json/JSONObject;IILjava/lang/String;Ljava/lang/String;)Lorg/json/JSONArray;

    move-result-object v11

    invoke-static {v2, v8}, Lbr/com/corridacerta/DashboardData;->filtered(Lorg/json/JSONObject;I)Lorg/json/JSONObject;

    move-result-object v2

    invoke-static {v2, v0, v1}, Lbr/com/corridacerta/EarningsSummary;->timeBands(Lorg/json/JSONObject;Ljava/lang/String;Ljava/lang/String;)Lorg/json/JSONArray;

    move-result-object v23

    invoke-static {v7, v8}, Lbr/com/corridacerta/DashboardData;->chart(Lorg/json/JSONObject;I)Lorg/json/JSONArray;

    move-result-object v13

    .line 52
    iget-object v0, v15, Lbr/com/corridacerta/Rota77Dashboard;->handler:Landroid/os/Handler;

    new-instance v12, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda53;

    move-object v1, v12

    move-object/from16 v2, p0

    move/from16 v3, p1

    move-object/from16 v4, p7

    move-wide/from16 v5, p8

    move/from16 v8, p6

    move-object/from16 v9, p10

    move-object/from16 v10, p11

    move-object/from16 v29, v12

    move-object/from16 v12, p12

    move-object/from16 v14, p13

    move-object/from16 v15, p14

    move-object/from16 v16, p15

    move-object/from16 v17, p16

    move-object/from16 v19, p17

    move-object/from16 v20, p18

    move-object/from16 v21, p19

    move-object/from16 v22, p20

    move-object/from16 v24, p21

    move-object/from16 v25, p22

    move-object/from16 v26, p23

    move-object/from16 v27, p24

    move-object/from16 v28, p25

    invoke-direct/range {v1 .. v28}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda53;-><init>(Lbr/com/corridacerta/Rota77Dashboard;ILandroid/widget/LinearLayout;JLorg/json/JSONObject;ILandroid/widget/TextView;Landroid/widget/TextView;Lorg/json/JSONArray;Landroid/widget/LinearLayout;Lorg/json/JSONArray;Landroid/widget/TextView;Landroid/widget/TextView;Landroid/widget/TextView;Landroid/widget/LinearLayout;Lorg/json/JSONObject;Landroid/widget/LinearLayout;Landroid/widget/LinearLayout;Landroid/widget/LinearLayout;Landroid/widget/LinearLayout;Lorg/json/JSONArray;Landroid/widget/TextView;Landroid/widget/LinearLayout;Landroid/widget/LinearLayout;Landroid/widget/TextView;Landroid/widget/LinearLayout;)V

    move-object/from16 v1, v29

    invoke-virtual {v0, v1}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 65
    move-object/from16 v1, p0

    goto :goto_0

    :catch_0
    move-exception v0

    move-object/from16 v1, p0

    iget-object v0, v1, Lbr/com/corridacerta/Rota77Dashboard;->handler:Landroid/os/Handler;

    new-instance v2, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda54;

    move/from16 v3, p1

    move-object/from16 v4, p10

    move-object/from16 v5, p11

    invoke-direct {v2, v1, v3, v4, v5}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda54;-><init>(Lbr/com/corridacerta/Rota77Dashboard;ILandroid/widget/TextView;Landroid/widget/TextView;)V

    invoke-virtual {v0, v2}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    :goto_0
    return-void
.end method

.method synthetic lambda$2$br-com-corridacerta-Rota77Dashboard(ILandroid/view/View;)V
    .locals 0

    .line 30
    iput p1, p0, Lbr/com/corridacerta/Rota77Dashboard;->tab:I

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$20$br-com-corridacerta-Rota77Dashboard(ILandroid/widget/LinearLayout;JLorg/json/JSONObject;ILandroid/widget/TextView;Landroid/widget/TextView;Lorg/json/JSONArray;Landroid/widget/LinearLayout;Lorg/json/JSONArray;Landroid/widget/TextView;Landroid/widget/TextView;Landroid/widget/TextView;Landroid/widget/LinearLayout;Lorg/json/JSONObject;Landroid/widget/LinearLayout;Landroid/widget/LinearLayout;Landroid/widget/LinearLayout;Landroid/widget/LinearLayout;Lorg/json/JSONArray;Landroid/widget/TextView;Landroid/widget/LinearLayout;Landroid/widget/LinearLayout;Landroid/widget/TextView;Landroid/widget/LinearLayout;)V
    .locals 19

    .line 52
    move-object/from16 v0, p0

    move-object/from16 v1, p5

    move/from16 v2, p6

    move-object/from16 v3, p10

    move-object/from16 v4, p13

    move-object/from16 v5, p15

    move-object/from16 v6, p16

    move-object/from16 v7, p17

    move-object/from16 v8, p18

    move-object/from16 v9, p19

    move-object/from16 v10, p20

    move-object/from16 v11, p21

    move-object/from16 v12, p23

    move-object/from16 v13, p24

    move-object/from16 v14, p26

    iget v15, v0, Lbr/com/corridacerta/Rota77Dashboard;->generation:I

    move/from16 v14, p1

    if-ne v14, v15, :cond_16

    invoke-virtual/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard;->isFinishing()Z

    move-result v14

    if-nez v14, :cond_16

    iget-object v14, v0, Lbr/com/corridacerta/Rota77Dashboard;->page:Landroid/widget/LinearLayout;

    move-object/from16 v15, p2

    if-eq v14, v15, :cond_0

    goto/16 :goto_d

    :cond_0
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    move-result-wide v14

    sub-long v14, v14, p3

    iput-wide v14, v0, Lbr/com/corridacerta/Rota77Dashboard;->lastSummaryMs:J

    const-string v14, "missing_km"

    invoke-virtual {v1, v14}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v14

    const-string v15, "cut_periods"

    const/16 v16, 0x0

    if-gtz v14, :cond_1

    invoke-virtual {v1, v15}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v14

    if-gtz v14, :cond_1

    move/from16 v14, v16

    goto :goto_0

    :cond_1
    const/4 v14, 0x1

    :goto_0
    move/from16 p2, v14

    invoke-static/range {p5 .. p6}, Lbr/com/corridacerta/DashboardData;->revenue(Lorg/json/JSONObject;I)J

    move-result-wide v13

    invoke-direct {v0, v13, v14}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v13

    move-object/from16 v14, p7

    invoke-virtual {v14, v13}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    new-instance v13, Ljava/lang/StringBuilder;

    invoke-virtual/range {p9 .. p9}, Lorg/json/JSONArray;->length()I

    move-result v14

    invoke-static {v14}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    move-result-object v14

    invoke-direct {v13, v14}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v14, " corridas registradas \u2022 inclui totais manuais"

    invoke-virtual {v13, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v13

    invoke-virtual {v13}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v13

    move-object/from16 v14, p8

    invoke-virtual {v14, v13}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 53
    const-string v13, " corridas informadas no painel"

    if-eqz v2, :cond_3

    const/4 v14, 0x2

    if-ne v2, v14, :cond_2

    goto :goto_1

    :cond_2
    move-object/from16 p3, v15

    goto :goto_2

    :cond_3
    :goto_1
    const-string v14, "reported99_rides"

    invoke-virtual {v1, v14}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v17

    if-lez v17, :cond_4

    move-object/from16 p3, v15

    new-instance v15, Ljava/lang/StringBuilder;

    const-string v12, "99: "

    invoke-direct {v15, v12}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v14}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v12

    invoke-virtual {v15, v12}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v12

    invoke-virtual {v12, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v12

    invoke-virtual {v12}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v12

    invoke-direct {v0, v3, v12}, Lbr/com/corridacerta/Rota77Dashboard;->noteLight(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    goto :goto_2

    :cond_4
    move-object/from16 p3, v15

    :goto_2
    if-eqz v2, :cond_5

    const/4 v12, 0x1

    if-ne v2, v12, :cond_6

    :cond_5
    const-string v12, "reported_rota_rides"

    invoke-virtual {v1, v12}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v14

    if-lez v14, :cond_6

    new-instance v14, Ljava/lang/StringBuilder;

    const-string v15, "Rota77: "

    invoke-direct {v14, v15}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v12}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v12

    invoke-virtual {v14, v12}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v12

    invoke-virtual {v12, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v12

    invoke-virtual {v12}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v12

    invoke-direct {v0, v3, v12}, Lbr/com/corridacerta/Rota77Dashboard;->noteLight(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    :cond_6
    new-instance v12, Lbr/com/corridacerta/Rota77Dashboard$BarChart;

    move-object/from16 v13, p11

    invoke-direct {v12, v0, v13}, Lbr/com/corridacerta/Rota77Dashboard$BarChart;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Lorg/json/JSONArray;)V

    new-instance v14, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v15, 0x43040000    # 132.0f

    invoke-direct {v0, v15}, Lbr/com/corridacerta/Rota77Dashboard;->dp(F)I

    move-result v15

    const/4 v13, -0x1

    invoke-direct {v14, v13, v15}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v3, v12, v14}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const-string v12, "Ganhos por dia / grupo de dias"

    invoke-direct {v0, v3, v12}, Lbr/com/corridacerta/Rota77Dashboard;->noteLight(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    invoke-virtual/range {p11 .. p11}, Lorg/json/JSONArray;->length()I

    move-result v12

    if-nez v12, :cond_7

    const-string v12, "Ainda n\u00e3o h\u00e1 ganhos neste per\u00edodo."

    invoke-direct {v0, v3, v12}, Lbr/com/corridacerta/Rota77Dashboard;->noteLight(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    .line 54
    :cond_7
    const-string v3, "LUCRO ESTIMADO \u2022 TODOS OS APPS"

    move-object/from16 v12, p12

    invoke-virtual {v12, v3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    invoke-static/range {p5 .. p5}, Lbr/com/corridacerta/PerformanceMetrics;->profit(Lorg/json/JSONObject;)D

    move-result-wide v14

    invoke-direct {v0, v14, v15}, Lbr/com/corridacerta/Rota77Dashboard;->cash(D)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v4, v3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    invoke-static {v14, v15}, Ljava/lang/Double;->isFinite(D)Z

    move-result v3

    if-eqz v3, :cond_8

    const-wide/16 v17, 0x0

    cmpg-double v3, v14, v17

    if-gez v3, :cond_8

    const v3, -0x78e8f

    goto :goto_3

    :cond_8
    const v3, -0x2b50c9

    :goto_3
    invoke-virtual {v4, v3}, Landroid/widget/TextView;->setTextColor(I)V

    if-eqz p2, :cond_9

    const-string v3, "Faltam km: complete o od\u00f4metro para calcular o lucro."

    goto :goto_4

    :cond_9
    const-string v3, "Ganhos menos gasolina, aluguel, mensalidade e extras."

    :goto_4
    move-object/from16 v4, p14

    invoke-virtual {v4, v3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 55
    invoke-static {v1, v6}, Lbr/com/corridacerta/PerformanceMetrics;->perHour(Lorg/json/JSONObject;Lorg/json/JSONObject;)D

    move-result-wide v3

    invoke-direct {v0, v3, v4}, Lbr/com/corridacerta/Rota77Dashboard;->cash(D)Ljava/lang/String;

    move-result-object v3

    const-string v4, "GANHO / HORA"

    invoke-direct {v0, v5, v4, v3}, Lbr/com/corridacerta/Rota77Dashboard;->stat(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    invoke-static/range {p5 .. p5}, Lbr/com/corridacerta/PerformanceMetrics;->perKm(Lorg/json/JSONObject;)D

    move-result-wide v3

    invoke-direct {v0, v3, v4}, Lbr/com/corridacerta/Rota77Dashboard;->cash(D)Ljava/lang/String;

    move-result-object v3

    const-string v4, "GANHO / KM"

    invoke-direct {v0, v5, v4, v3}, Lbr/com/corridacerta/Rota77Dashboard;->stat(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    .line 56
    invoke-static/range {p5 .. p5}, Lbr/com/corridacerta/PerformanceMetrics;->perDay(Lorg/json/JSONObject;)D

    move-result-wide v3

    invoke-direct {v0, v3, v4}, Lbr/com/corridacerta/Rota77Dashboard;->cash(D)Ljava/lang/String;

    move-result-object v3

    const-string v4, "GANHO / DIA"

    invoke-direct {v0, v7, v4, v3}, Lbr/com/corridacerta/Rota77Dashboard;->stat(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    const-string v3, "elapsed_ms"

    invoke-virtual {v6, v3}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v4

    invoke-static {v4, v5}, Lbr/com/corridacerta/WorkTime;->duration(J)Ljava/lang/String;

    move-result-object v4

    const-string v5, "HORAS REGISTRADAS"

    invoke-direct {v0, v7, v5, v4}, Lbr/com/corridacerta/Rota77Dashboard;->stat(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    .line 57
    invoke-static/range {p5 .. p5}, Lbr/com/corridacerta/PerformanceMetrics;->margin(Lorg/json/JSONObject;)D

    move-result-wide v4

    invoke-static/range {p5 .. p5}, Lbr/com/corridacerta/PerformanceMetrics;->factor(Lorg/json/JSONObject;)D

    move-result-wide v14

    invoke-static {v4, v5}, Ljava/lang/Double;->isFinite(D)Z

    move-result v7

    const-string v12, "\u2014"

    if-eqz v7, :cond_a

    new-instance v7, Ljava/lang/StringBuilder;

    invoke-direct {v0, v4, v5}, Lbr/com/corridacerta/Rota77Dashboard;->num(D)Ljava/lang/String;

    move-result-object v4

    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v4

    invoke-direct {v7, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v4, "%"

    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    goto :goto_5

    :cond_a
    move-object v4, v12

    :goto_5
    const-string v5, "MARGEM DE LUCRO"

    invoke-direct {v0, v8, v5, v4}, Lbr/com/corridacerta/Rota77Dashboard;->stat(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    invoke-static {v14, v15}, Ljava/lang/Double;->isFinite(D)Z

    move-result v4

    if-eqz v4, :cond_b

    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v0, v14, v15}, Lbr/com/corridacerta/Rota77Dashboard;->num(D)Ljava/lang/String;

    move-result-object v5

    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v5

    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v5, "\u00d7"

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    goto :goto_6

    :cond_b
    move-object v4, v12

    :goto_6
    const-string v5, "GANHOS \u00f7 CUSTOS"

    invoke-direct {v0, v8, v5, v4}, Lbr/com/corridacerta/Rota77Dashboard;->stat(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    .line 58
    invoke-static/range {p5 .. p5}, Lbr/com/corridacerta/EarningsSummary;->carPerKm(Lorg/json/JSONObject;)D

    move-result-wide v4

    const-string v7, "km"

    invoke-virtual {v1, v7}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v7

    invoke-direct {v0, v7, v8}, Lbr/com/corridacerta/Rota77Dashboard;->num(D)Ljava/lang/String;

    move-result-object v7

    const-string v8, "KM RODADOS"

    invoke-direct {v0, v9, v8, v7}, Lbr/com/corridacerta/Rota77Dashboard;->stat(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    invoke-static {v4, v5}, Ljava/lang/Double;->isFinite(D)Z

    move-result v7

    if-eqz v7, :cond_c

    const-wide/high16 v7, 0x4059000000000000L    # 100.0

    mul-double/2addr v4, v7

    invoke-static {v4, v5}, Ljava/lang/Math;->round(D)J

    move-result-wide v4

    invoke-direct {v0, v4, v5}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v12

    :cond_c
    const-string v4, "CUSTO / KM"

    invoke-direct {v0, v9, v4, v12}, Lbr/com/corridacerta/Rota77Dashboard;->stat(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    .line 59
    new-instance v4, Ljava/lang/StringBuilder;

    const-string v5, "M\u00e9dias de todos os apps juntos. Por dia: "

    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v5, "days"

    invoke-virtual {v1, v5}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v5

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v4

    const-string v5, " dias do per\u00edodo, incluindo folgas. Por km: od\u00f4metro, incluindo busca e deslocamento vazio."

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    invoke-direct {v0, v10, v4}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    .line 60
    const-string v4, "missing_time"

    invoke-virtual {v6, v4}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v4

    const-wide/16 v7, 0x0

    if-gtz v4, :cond_e

    invoke-virtual {v6, v3}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v3

    cmp-long v3, v3, v7

    if-nez v3, :cond_d

    goto :goto_7

    :cond_d
    const-string v3, "Por hora: ganhos \u00f7 tempo trabalhado informado ou cronometrado, incluindo espera."

    invoke-direct {v0, v10, v3}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    goto :goto_8

    :cond_e
    :goto_7
    const-string v3, "Informe as horas trabalhadas para calcular o ganho por hora."

    invoke-direct {v0, v10, v3}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    new-instance v3, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda25;

    invoke-direct {v3, v0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda25;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string v4, "Informar horas"

    invoke-direct {v0, v10, v4, v3}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    .line 61
    :goto_8
    new-instance v3, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda26;

    invoke-direct {v3, v0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda26;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string v4, "Entender lucro e m\u00e9dias"

    invoke-direct {v0, v10, v4, v3}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    .line 62
    move/from16 v3, v16

    :goto_9
    const/16 v4, 0x8

    if-lt v3, v4, :cond_14

    if-gez v13, :cond_f

    const-string v3, "Sem corridas com hor\u00e1rio"

    goto :goto_a

    :cond_f
    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v0, v13}, Lbr/com/corridacerta/Rota77Dashboard;->bandLabel(I)Ljava/lang/String;

    move-result-object v4

    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v4

    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v4, "  \u2022  "

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-direct {v0, v7, v8}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    :goto_a
    move-object/from16 v4, p22

    invoke-virtual {v4, v3}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    new-instance v3, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda27;

    invoke-direct {v3, v0, v11}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda27;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Lorg/json/JSONArray;)V

    const-string v4, "Ver as 8 faixas de hor\u00e1rio"

    move-object/from16 v5, p23

    invoke-direct {v0, v5, v4, v3}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    const/4 v6, 0x3

    if-ne v2, v6, :cond_10

    const-string v2, "Totais manuais do Uber n\u00e3o informam hor\u00e1rio de corrida."

    invoke-direct {v0, v5, v2}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    .line 63
    :cond_10
    invoke-virtual/range {p24 .. p25}, Landroid/widget/LinearLayout;->removeView(Landroid/view/View;)V

    invoke-virtual/range {p9 .. p9}, Lorg/json/JSONArray;->length()I

    move-result v2

    if-nez v2, :cond_11

    const-string v2, "Nenhuma corrida finalizada registrada. Totais manuais aparecem nos ganhos."

    move-object/from16 v9, p24

    invoke-direct {v0, v9, v2}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    goto :goto_b

    :cond_11
    move-object/from16 v9, p24

    :goto_b
    move/from16 v2, v16

    :goto_c
    invoke-virtual/range {p9 .. p9}, Lorg/json/JSONArray;->length()I

    move-result v3

    invoke-static {v6, v3}, Ljava/lang/Math;->min(II)I

    move-result v3

    if-lt v2, v3, :cond_13

    new-instance v2, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda28;

    invoke-direct {v2, v0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda28;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string v3, "Ver todas as corridas"

    invoke-direct {v0, v9, v3, v2}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    .line 64
    invoke-virtual/range {p26 .. p26}, Landroid/widget/LinearLayout;->removeAllViews()V

    new-instance v2, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda29;

    invoke-direct {v2, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda29;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Lorg/json/JSONObject;)V

    const-string v3, "Receitas e despesas"

    move-object/from16 v10, p26

    invoke-direct {v0, v10, v3, v2}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    new-instance v2, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda30;

    invoke-direct {v2, v0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda30;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string v3, "Conferir valores de um dia"

    invoke-direct {v0, v10, v3, v2}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    new-instance v2, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda31;

    invoke-direct {v2, v0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda31;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string v3, "Atualizar ganhos"

    invoke-direct {v0, v10, v3, v2}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    move-object/from16 v12, p3

    invoke-virtual {v1, v12}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v1

    if-lez v1, :cond_12

    const-string v1, "O per\u00edodo corta um fechamento agrupado; esses valores n\u00e3o foram distribu\u00eddos entre os dias."

    invoke-direct {v0, v10, v1}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    .line 65
    :cond_12
    return-void

    .line 63
    :cond_13
    move-object/from16 v12, p3

    move-object/from16 v10, p26

    move-object/from16 v14, p9

    invoke-virtual {v14, v2}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v3

    invoke-direct {v0, v9, v3}, Lbr/com/corridacerta/Rota77Dashboard;->rideTile(Landroid/widget/LinearLayout;Lorg/json/JSONObject;)V

    add-int/lit8 v2, v2, 0x1

    goto :goto_c

    .line 62
    :cond_14
    move-object/from16 v12, p3

    move-object/from16 v14, p9

    move-object/from16 v4, p22

    move-object/from16 v5, p23

    move-object/from16 v9, p24

    move-object/from16 v10, p26

    invoke-virtual {v11, v3}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v6

    const-string v15, "income_cents"

    invoke-virtual {v6, v15}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v17

    cmp-long v6, v17, v7

    if-lez v6, :cond_15

    invoke-virtual {v11, v3}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v6

    invoke-virtual {v6, v15}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v6

    move v13, v3

    move-wide v7, v6

    :cond_15
    add-int/lit8 v3, v3, 0x1

    move-object/from16 p3, v12

    goto/16 :goto_9

    .line 52
    :cond_16
    :goto_d
    return-void
.end method

.method synthetic lambda$21$br-com-corridacerta-Rota77Dashboard()V
    .locals 2

    .line 60
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->to:Ljava/lang/String;

    new-instance v1, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda52;

    invoke-direct {v1, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda52;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->pick(Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$DateAction;)V

    return-void
.end method

.method synthetic lambda$22$br-com-corridacerta-Rota77Dashboard(Ljava/lang/String;)V
    .locals 0

    .line 60
    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->editWorkTime(Ljava/lang/String;)V

    return-void
.end method

.method synthetic lambda$23$br-com-corridacerta-Rota77Dashboard()V
    .locals 1

    .line 61
    const-string v0, "Ganho por hora = ganhos \u00f7 horas trabalhadas.\nGanho por km = ganhos \u00f7 km do od\u00f4metro.\nGanho por dia = ganhos \u00f7 dias do per\u00edodo, incluindo folgas.\n\nLucro estimado = ganhos \u2212 todos os custos cadastrados.\nMargem = lucro \u00f7 ganhos \u00d7 100.\nFator ganhos/custos = ganhos \u00f7 custos. 1,00\u00d7 \u00e9 empate; acima de 1,00\u00d7 sobra dinheiro; abaixo de 1,00\u00d7 h\u00e1 preju\u00edzo.\n\nHoras e km s\u00e3o do carro, sem divis\u00e3o por aplicativo. Valores podem mudar com corridas ou despesas ainda n\u00e3o registradas."

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77Dashboard;->message(Ljava/lang/String;)V

    return-void
.end method

.method synthetic lambda$24$br-com-corridacerta-Rota77Dashboard(Lorg/json/JSONArray;)V
    .locals 0

    .line 62
    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->hoursDialog(Lorg/json/JSONArray;)V

    return-void
.end method

.method synthetic lambda$25$br-com-corridacerta-Rota77Dashboard()V
    .locals 1

    .line 63
    const/4 v0, 0x1

    iput v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->tab:I

    const/4 v0, 0x0

    iput v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->rideTab:I

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$26$br-com-corridacerta-Rota77Dashboard(Lorg/json/JSONObject;)V
    .locals 0

    .line 64
    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->details(Lorg/json/JSONObject;)V

    return-void
.end method

.method synthetic lambda$27$br-com-corridacerta-Rota77Dashboard()V
    .locals 2

    .line 64
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->to:Ljava/lang/String;

    new-instance v1, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda34;

    invoke-direct {v1, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda34;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->pick(Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$DateAction;)V

    return-void
.end method

.method synthetic lambda$28$br-com-corridacerta-Rota77Dashboard(Ljava/lang/String;)V
    .locals 0

    .line 64
    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->editDay(Ljava/lang/String;)V

    return-void
.end method

.method synthetic lambda$29$br-com-corridacerta-Rota77Dashboard()V
    .locals 0

    .line 64
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$3$br-com-corridacerta-Rota77Dashboard()V
    .locals 1

    .line 31
    const/4 v0, 0x0

    iput v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->tab:I

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$30$br-com-corridacerta-Rota77Dashboard(ILandroid/widget/TextView;Landroid/widget/TextView;)V
    .locals 1

    .line 65
    iget v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->generation:I

    if-ne p1, v0, :cond_1

    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Dashboard;->isFinishing()Z

    move-result p1

    if-eqz p1, :cond_0

    goto :goto_0

    :cond_0
    const-string p1, "Sem leitura"

    invoke-virtual {p2, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const-string p1, "Toque em Atualizar ganhos para tentar de novo."

    invoke-virtual {p3, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    :cond_1
    :goto_0
    return-void
.end method

.method synthetic lambda$31$br-com-corridacerta-Rota77Dashboard(Lorg/json/JSONObject;)V
    .locals 2

    .line 67
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->today()Ljava/lang/String;

    move-result-object v0

    new-instance v1, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda22;

    invoke-direct {v1, p0, p1}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda22;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Lorg/json/JSONObject;)V

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->pick(Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$DateAction;)V

    return-void
.end method

.method synthetic lambda$32$br-com-corridacerta-Rota77Dashboard(Lorg/json/JSONObject;Ljava/lang/String;)V
    .locals 3

    .line 67
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    invoke-virtual {v0, p2}, Lbr/com/corridacerta/Rota77Finance;->covering(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v0

    if-eqz v0, :cond_0

    const-string p1, "Esse dia pertence a um fechamento agrupado."

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->message(Ljava/lang/String;)V

    return-void

    :cond_0
    new-instance v0, Lbr/com/corridacerta/Receipt99;

    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Dashboard;->getFilesDir()Ljava/io/File;

    move-result-object v1

    invoke-direct {v0, v1}, Lbr/com/corridacerta/Receipt99;-><init>(Ljava/io/File;)V

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v1

    invoke-virtual {v0, p2, p1, v1, v2}, Lbr/com/corridacerta/Receipt99;->confirmScreen(Ljava/lang/String;Lorg/json/JSONObject;J)V

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$33$br-com-corridacerta-Rota77Dashboard(Lorg/json/JSONObject;)V
    .locals 3

    .line 68
    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "05 a 12/11, conforme per\u00edodo do fechamento anterior.\n\nRota77: R$767,35\n99: R$1.573,11\nOutras receitas antigas preservadas: "

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v1, "other_income_cents"

    invoke-virtual {p1, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "\n\nGasolina estimada: R$876,00\nPrimeira semana: R$550,00\nSemana atual: R$1.020,00; at\u00e9 12/11 apropriados "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "rent_accrued_current_cents"

    invoke-virtual {p1, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "; restante "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "rent_remaining_cents"

    invoke-virtual {p1, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->money(J)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v0, ".\n\nO restante do aluguel entra nos dias 13\u201315/11. Hist\u00f3rico de corridas e lan\u00e7amentos di\u00e1rios anteriores preservados. Use Ajustes para corrigir esse fechamento."

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->message(Ljava/lang/String;)V

    return-void
.end method

.method synthetic lambda$34$br-com-corridacerta-Rota77Dashboard()V
    .locals 4

    .line 70
    new-instance v0, Lbr/com/corridacerta/WorkTime;

    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Dashboard;->getFilesDir()Ljava/io/File;

    move-result-object v1

    invoke-direct {v0, v1}, Lbr/com/corridacerta/WorkTime;-><init>(Ljava/io/File;)V

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v1

    invoke-virtual {v0, v1, v2}, Lbr/com/corridacerta/WorkTime;->running(J)Z

    move-result v3

    if-eqz v3, :cond_0

    invoke-virtual {v0, v1, v2}, Lbr/com/corridacerta/WorkTime;->pause(J)V

    goto :goto_0

    :cond_0
    invoke-virtual {v0, v1, v2}, Lbr/com/corridacerta/WorkTime;->start(J)V

    :goto_0
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$35$br-com-corridacerta-Rota77Dashboard()V
    .locals 2

    .line 70
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->today()Ljava/lang/String;

    move-result-object v0

    new-instance v1, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda17;

    invoke-direct {v1, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda17;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->pick(Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$DateAction;)V

    return-void
.end method

.method synthetic lambda$36$br-com-corridacerta-Rota77Dashboard(Ljava/lang/String;)V
    .locals 0

    .line 70
    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->editWorkTime(Ljava/lang/String;)V

    return-void
.end method

.method synthetic lambda$37$br-com-corridacerta-Rota77Dashboard(Ljava/lang/String;Landroid/widget/EditText;Landroid/widget/EditText;)V
    .locals 6

    .line 71
    new-instance v0, Lbr/com/corridacerta/WorkTime;

    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Dashboard;->getFilesDir()Ljava/io/File;

    move-result-object v1

    invoke-direct {v0, v1}, Lbr/com/corridacerta/WorkTime;-><init>(Ljava/io/File;)V

    invoke-virtual {p2}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object p2

    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p3}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object p3

    invoke-virtual {p3}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p3

    invoke-static {p2, p3}, Lbr/com/corridacerta/WorkTime;->minutes(Ljava/lang/String;Ljava/lang/String;)J

    move-result-wide v2

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v4

    move-object v1, p1

    invoke-virtual/range {v0 .. v5}, Lbr/com/corridacerta/WorkTime;->set(Ljava/lang/String;JJ)V

    return-void
.end method

.method synthetic lambda$38$br-com-corridacerta-Rota77Dashboard(Ljava/lang/String;Landroid/content/DialogInterface;I)V
    .locals 0

    .line 75
    const/4 p2, 0x2

    if-ge p3, p2, :cond_1

    if-nez p3, :cond_0

    goto :goto_0

    :cond_0
    const/4 p2, 0x3

    :goto_0
    invoke-direct {p0, p1, p2}, Lbr/com/corridacerta/Rota77Dashboard;->editPlatform(Ljava/lang/String;I)V

    goto :goto_1

    :cond_1
    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->editDay(Ljava/lang/String;)V

    :goto_1
    return-void
.end method

.method synthetic lambda$39$br-com-corridacerta-Rota77Dashboard(Landroid/widget/EditText;ILjava/lang/String;)V
    .locals 6

    .line 76
    new-instance v0, Lbr/com/corridacerta/Receipt99;

    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Dashboard;->getFilesDir()Ljava/io/File;

    move-result-object v1

    invoke-direct {v0, v1}, Lbr/com/corridacerta/Receipt99;-><init>(Ljava/io/File;)V

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->cents(Landroid/widget/EditText;)J

    move-result-wide v2

    const/4 p1, 0x2

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v4

    move-object v1, p3

    if-ne p2, p1, :cond_0

    invoke-virtual/range {v0 .. v5}, Lbr/com/corridacerta/Receipt99;->dailyTotal(Ljava/lang/String;JJ)V

    goto :goto_0

    :cond_0
    invoke-virtual/range {v0 .. v5}, Lbr/com/corridacerta/Receipt99;->uberTotal(Ljava/lang/String;JJ)V

    :goto_0
    const-string p1, "Ganho salvo"

    const/4 p2, 0x0

    invoke-static {p0, p1, p2}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p1

    invoke-virtual {p1}, Landroid/widget/Toast;->show()V

    return-void
.end method

.method synthetic lambda$4$br-com-corridacerta-Rota77Dashboard()V
    .locals 0

    .line 31
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$40$br-com-corridacerta-Rota77Dashboard(Landroid/view/View;)V
    .locals 1

    .line 80
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Dashboard;->odoDay:Ljava/lang/String;

    new-instance v0, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda51;

    invoke-direct {v0, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda51;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    invoke-direct {p0, p1, v0}, Lbr/com/corridacerta/Rota77Dashboard;->pick(Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$DateAction;)V

    return-void
.end method

.method synthetic lambda$41$br-com-corridacerta-Rota77Dashboard(Ljava/lang/String;)V
    .locals 0

    .line 80
    iput-object p1, p0, Lbr/com/corridacerta/Rota77Dashboard;->odoDay:Ljava/lang/String;

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$42$br-com-corridacerta-Rota77Dashboard(Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/TextView;)V
    .locals 4

    .line 83
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->drafts:Ljava/util/Map;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->odoDay:Ljava/lang/String;

    invoke-virtual {p1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {p2}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v3

    filled-new-array {v2, v3}, [Ljava/lang/String;

    move-result-object v2

    invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :try_start_0
    invoke-virtual {p1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Lbr/com/corridacerta/OdometerInput;->parse(Ljava/lang/String;)D

    move-result-wide v0

    invoke-virtual {p2}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object p2

    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p2

    invoke-static {p2, v0, v1}, Lbr/com/corridacerta/OdometerInput;->end(Ljava/lang/String;D)D

    move-result-wide v2

    invoke-static {v2, v3}, Ljava/lang/Double;->isNaN(D)Z

    move-result p2

    if-eqz p2, :cond_0

    const-string p2, "Final pode ficar em branco at\u00e9 encerrar o dia."

    goto :goto_0

    :cond_0
    new-instance p2, Ljava/lang/StringBuilder;

    sub-double/2addr v2, v0

    invoke-direct {p0, v2, v3}, Lbr/com/corridacerta/Rota77Dashboard;->num(D)Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v0

    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v0, " km rodados"

    invoke-virtual {p2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p2

    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    :goto_0
    invoke-virtual {p3, p2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const p2, -0xf788a4

    invoke-virtual {p3, p2}, Landroid/widget/TextView;->setTextColor(I)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_2

    :catch_0
    move-exception p2

    invoke-virtual {p1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object p1

    invoke-interface {p1}, Landroid/text/Editable;->length()I

    move-result p1

    if-nez p1, :cond_1

    const-string p1, "Digite o inicial e o final do painel do carro."

    goto :goto_1

    :cond_1
    invoke-virtual {p2}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object p1

    :goto_1
    invoke-virtual {p3, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const p1, -0x9c8b86

    invoke-virtual {p3, p1}, Landroid/widget/TextView;->setTextColor(I)V

    :goto_2
    return-void
.end method

.method synthetic lambda$43$br-com-corridacerta-Rota77Dashboard(Landroid/widget/EditText;Landroid/widget/EditText;Lorg/json/JSONObject;)V
    .locals 10

    .line 84
    invoke-virtual {p1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Lbr/com/corridacerta/OdometerInput;->parse(Ljava/lang/String;)D

    move-result-wide v6

    invoke-virtual {p2}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p1, v6, v7}, Lbr/com/corridacerta/OdometerInput;->end(Ljava/lang/String;D)D

    move-result-wide v8

    invoke-static {v8, v9}, Ljava/lang/Double;->isNaN(D)Z

    move-result p1

    if-eqz p1, :cond_1

    const-string p1, "end"

    invoke-virtual {p3, p1}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result p1

    if-nez p1, :cond_0

    goto :goto_0

    :cond_0
    new-instance p1, Ljava/lang/IllegalArgumentException;

    const-string p2, "Informe o final para atualizar este dia."

    invoke-direct {p1, p2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw p1

    :cond_1
    :goto_0
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    iget-object p3, p0, Lbr/com/corridacerta/Rota77Dashboard;->odoDay:Ljava/lang/String;

    invoke-virtual {p1, p3}, Lbr/com/corridacerta/Rota77Finance;->covering(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object p1

    if-nez p1, :cond_3

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->odoDay:Ljava/lang/String;

    move-wide v2, v6

    move-wide v4, v8

    invoke-virtual/range {v0 .. v5}, Lbr/com/corridacerta/Rota77Finance;->odometer(Ljava/lang/String;DD)V

    iget-object p1, p0, Lbr/com/corridacerta/Rota77Dashboard;->drafts:Ljava/util/Map;

    iget-object p3, p0, Lbr/com/corridacerta/Rota77Dashboard;->odoDay:Ljava/lang/String;

    invoke-interface {p1, p3}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    const-string p1, "input_method"

    invoke-virtual {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Landroid/view/inputmethod/InputMethodManager;

    invoke-virtual {p2}, Landroid/widget/EditText;->getWindowToken()Landroid/os/IBinder;

    move-result-object p2

    const/4 p3, 0x0

    invoke-virtual {p1, p2, p3}, Landroid/view/inputmethod/InputMethodManager;->hideSoftInputFromWindow(Landroid/os/IBinder;I)Z

    invoke-static {v8, v9}, Ljava/lang/Double;->isNaN(D)Z

    move-result p1

    if-eqz p1, :cond_2

    const-string p1, "Inicial salvo"

    goto :goto_1

    :cond_2
    new-instance p1, Ljava/lang/StringBuilder;

    const-string p2, "Od\u00f4metro salvo \u2022 "

    invoke-direct {p1, p2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    sub-double/2addr v8, v6

    invoke-direct {p0, v8, v9}, Lbr/com/corridacerta/Rota77Dashboard;->num(D)Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string p2, " km"

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    :goto_1
    invoke-static {p0, p1, p3}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p1

    invoke-virtual {p1}, Landroid/widget/Toast;->show()V

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void

    :cond_3
    new-instance p1, Ljava/lang/IllegalArgumentException;

    const-string p2, "Esse dia j\u00e1 pertence a um fechamento agrupado."

    invoke-direct {p1, p2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw p1
.end method

.method synthetic lambda$44$br-com-corridacerta-Rota77Dashboard(ILandroid/view/View;)V
    .locals 0

    .line 89
    iput p1, p0, Lbr/com/corridacerta/Rota77Dashboard;->rideTab:I

    const/16 p1, 0x1e

    iput p1, p0, Lbr/com/corridacerta/Rota77Dashboard;->limit:I

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$45$br-com-corridacerta-Rota77Dashboard(IIILjava/lang/String;Ljava/lang/String;Landroid/widget/LinearLayout;)V
    .locals 7

    .line 89
    iget v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->generation:I

    if-eq p1, v0, :cond_0

    return-void

    :cond_0
    :try_start_0
    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Dashboard;->getFilesDir()Ljava/io/File;

    move-result-object v0

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-virtual {v1}, Lbr/com/corridacerta/Rota77Ledger;->snapshot()Lorg/json/JSONObject;

    move-result-object v1

    invoke-static {v0, v1}, Lbr/com/corridacerta/Receipt99;->merge(Ljava/io/File;Lorg/json/JSONObject;)Lorg/json/JSONObject;

    move-result-object v0

    invoke-static {v0, p2, p3, p4, p5}, Lbr/com/corridacerta/DashboardData;->rides(Lorg/json/JSONObject;IILjava/lang/String;Ljava/lang/String;)Lorg/json/JSONArray;

    move-result-object v4

    iget-object p3, p0, Lbr/com/corridacerta/Rota77Dashboard;->handler:Landroid/os/Handler;

    new-instance p4, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda32;

    move-object v1, p4

    move-object v2, p0

    move v3, p1

    move-object v5, p6

    move v6, p2

    invoke-direct/range {v1 .. v6}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda32;-><init>(Lbr/com/corridacerta/Rota77Dashboard;ILorg/json/JSONArray;Landroid/widget/LinearLayout;I)V

    invoke-virtual {p3, p4}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception p2

    iget-object p2, p0, Lbr/com/corridacerta/Rota77Dashboard;->handler:Landroid/os/Handler;

    new-instance p3, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda33;

    invoke-direct {p3, p0, p1, p6}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda33;-><init>(Lbr/com/corridacerta/Rota77Dashboard;ILandroid/widget/LinearLayout;)V

    invoke-virtual {p2, p3}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    :goto_0
    return-void
.end method

.method synthetic lambda$46$br-com-corridacerta-Rota77Dashboard(ILorg/json/JSONArray;Landroid/widget/LinearLayout;I)V
    .locals 1

    .line 89
    iget v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->generation:I

    if-ne p1, v0, :cond_5

    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Dashboard;->isFinishing()Z

    move-result p1

    if-eqz p1, :cond_0

    goto :goto_2

    :cond_0
    invoke-virtual {p2}, Lorg/json/JSONArray;->length()I

    move-result p1

    if-nez p1, :cond_2

    const/4 p1, 0x3

    if-ne p4, p1, :cond_1

    const-string p1, "Uber: por enquanto, registre o total em Ganhos \u2192 Editar Uber."

    goto :goto_0

    :cond_1
    const-string p1, "Nenhuma corrida nesta sele\u00e7\u00e3o."

    :goto_0
    invoke-direct {p0, p3, p1}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    :cond_2
    const/4 p1, 0x0

    :goto_1
    iget p3, p0, Lbr/com/corridacerta/Rota77Dashboard;->limit:I

    invoke-virtual {p2}, Lorg/json/JSONArray;->length()I

    move-result p4

    invoke-static {p3, p4}, Ljava/lang/Math;->min(II)I

    move-result p3

    if-lt p1, p3, :cond_4

    invoke-virtual {p2}, Lorg/json/JSONArray;->length()I

    move-result p1

    iget p2, p0, Lbr/com/corridacerta/Rota77Dashboard;->limit:I

    if-le p1, p2, :cond_3

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->card()Landroid/widget/LinearLayout;

    move-result-object p1

    new-instance p2, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda2;

    invoke-direct {p2, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda2;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string p3, "Mostrar mais corridas"

    invoke-direct {p0, p1, p3, p2}, Lbr/com/corridacerta/Rota77Dashboard;->action(Landroid/widget/LinearLayout;Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$Action;)V

    :cond_3
    return-void

    :cond_4
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->card()Landroid/widget/LinearLayout;

    move-result-object p3

    invoke-virtual {p2, p1}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object p4

    invoke-direct {p0, p3, p4}, Lbr/com/corridacerta/Rota77Dashboard;->rideTile(Landroid/widget/LinearLayout;Lorg/json/JSONObject;)V

    add-int/lit8 p1, p1, 0x1

    goto :goto_1

    :cond_5
    :goto_2
    return-void
.end method

.method synthetic lambda$47$br-com-corridacerta-Rota77Dashboard()V
    .locals 1

    .line 89
    iget v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->limit:I

    add-int/lit8 v0, v0, 0x1e

    iput v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->limit:I

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$48$br-com-corridacerta-Rota77Dashboard(ILandroid/widget/LinearLayout;)V
    .locals 1

    .line 89
    iget v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->generation:I

    if-ne p1, v0, :cond_0

    const-string p1, "N\u00e3o foi poss\u00edvel carregar as corridas."

    invoke-direct {p0, p2, p1}, Lbr/com/corridacerta/Rota77Dashboard;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    :cond_0
    return-void
.end method

.method synthetic lambda$49$br-com-corridacerta-Rota77Dashboard(Lorg/json/JSONObject;Landroid/view/View;)V
    .locals 0

    .line 90
    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->rideDetails(Lorg/json/JSONObject;)V

    return-void
.end method

.method synthetic lambda$5$br-com-corridacerta-Rota77Dashboard(Ljava/lang/String;Landroid/view/View;)V
    .locals 0

    .line 34
    const-string p2, "custom"

    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p2

    if-eqz p2, :cond_0

    iget-object p1, p0, Lbr/com/corridacerta/Rota77Dashboard;->from:Ljava/lang/String;

    new-instance p2, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda62;

    invoke-direct {p2, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda62;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    invoke-direct {p0, p1, p2}, Lbr/com/corridacerta/Rota77Dashboard;->pick(Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$DateAction;)V

    goto :goto_0

    :cond_0
    iput-object p1, p0, Lbr/com/corridacerta/Rota77Dashboard;->mode:Ljava/lang/String;

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->today()Ljava/lang/String;

    move-result-object p1

    iput-object p1, p0, Lbr/com/corridacerta/Rota77Dashboard;->anchor:Ljava/lang/String;

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->selectWindow()V

    :goto_0
    return-void
.end method

.method synthetic lambda$50$br-com-corridacerta-Rota77Dashboard(Lorg/json/JSONObject;Landroid/content/DialogInterface;I)V
    .locals 2

    .line 91
    const-string p2, "price_cents"

    const-wide/16 v0, 0x0

    invoke-virtual {p1, p2, v0, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;J)J

    move-result-wide p2

    const-string v0, "proposed_cents"

    invoke-virtual {p1, v0, p2, p3}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;J)J

    move-result-wide p2

    const-string v0, "paid_cents"

    invoke-virtual {p1, v0, p2, p3}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;J)J

    move-result-wide p2

    new-instance v0, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda1;

    invoke-direct {v0, p0, p1}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda1;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Lorg/json/JSONObject;)V

    const-string p1, "Valor recebido"

    invoke-direct {p0, p1, p2, p3, v0}, Lbr/com/corridacerta/Rota77Dashboard;->amount(Ljava/lang/String;JLbr/com/corridacerta/Rota77Dashboard$AmountAction;)V

    return-void
.end method

.method synthetic lambda$51$br-com-corridacerta-Rota77Dashboard(Lorg/json/JSONObject;J)V
    .locals 7

    .line 91
    const-string v0, "platform"

    invoke-virtual {p1, v0}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    const-string v1, "99"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    const-string v1, "id"

    if-eqz v0, :cond_0

    new-instance v0, Lbr/com/corridacerta/Receipt99;

    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Dashboard;->getFilesDir()Ljava/io/File;

    move-result-object v2

    invoke-direct {v0, v2}, Lbr/com/corridacerta/Receipt99;-><init>(Ljava/io/File;)V

    invoke-virtual {p1, v1}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v0, p1, p2, p3}, Lbr/com/corridacerta/Receipt99;->correct(Ljava/lang/String;J)V

    goto :goto_0

    :cond_0
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-virtual {p1, v1}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v5

    move-object v1, v0

    move-wide v3, p2

    invoke-virtual/range {v1 .. v6}, Lbr/com/corridacerta/Rota77Ledger;->completed(Ljava/lang/String;JJ)V

    :goto_0
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$52$br-com-corridacerta-Rota77Dashboard()V
    .locals 0

    .line 92
    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->toggle(Landroid/content/Context;)V

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$53$br-com-corridacerta-Rota77Dashboard()V
    .locals 4

    .line 92
    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->minimum(Landroid/content/Context;)J

    move-result-wide v0

    new-instance v2, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda35;

    invoke-direct {v2, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda35;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string v3, "Valor m\u00ednimo"

    invoke-direct {p0, v3, v0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->amount(Ljava/lang/String;JLbr/com/corridacerta/Rota77Dashboard$AmountAction;)V

    return-void
.end method

.method synthetic lambda$54$br-com-corridacerta-Rota77Dashboard(J)V
    .locals 2

    .line 92
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "rota77MinFareCents"

    invoke-interface {v0, v1, p1, p2}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$55$br-com-corridacerta-Rota77Dashboard()V
    .locals 4

    .line 92
    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->rateMinimum(Landroid/content/Context;)J

    move-result-wide v0

    new-instance v2, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda50;

    invoke-direct {v2, p0}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda50;-><init>(Lbr/com/corridacerta/Rota77Dashboard;)V

    const-string v3, "Taxa m\u00ednima por km"

    invoke-direct {p0, v3, v0, v1, v2}, Lbr/com/corridacerta/Rota77Dashboard;->amount(Ljava/lang/String;JLbr/com/corridacerta/Rota77Dashboard$AmountAction;)V

    return-void
.end method

.method synthetic lambda$56$br-com-corridacerta-Rota77Dashboard(J)V
    .locals 2

    .line 92
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "rota77RateMinCents"

    invoke-interface {v0, v1, p1, p2}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$57$br-com-corridacerta-Rota77Dashboard()V
    .locals 0

    .line 93
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->editCosts()V

    return-void
.end method

.method synthetic lambda$58$br-com-corridacerta-Rota77Dashboard()V
    .locals 1

    .line 94
    const/4 v0, 0x4

    iput v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->tab:I

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$59$br-com-corridacerta-Rota77Dashboard()V
    .locals 1

    .line 94
    const/4 v0, 0x3

    iput v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->tab:I

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$6$br-com-corridacerta-Rota77Dashboard(Ljava/lang/String;)V
    .locals 2

    .line 34
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->to:Ljava/lang/String;

    invoke-virtual {v0, p1}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v0

    if-gez v0, :cond_0

    move-object v0, p1

    goto :goto_0

    :cond_0
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->to:Ljava/lang/String;

    :goto_0
    new-instance v1, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda18;

    invoke-direct {v1, p0, p1}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda18;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Ljava/lang/String;)V

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->pick(Ljava/lang/String;Lbr/com/corridacerta/Rota77Dashboard$DateAction;)V

    return-void
.end method

.method synthetic lambda$60$br-com-corridacerta-Rota77Dashboard()V
    .locals 4

    .line 94
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v1

    const-string v2, "rota77AcceptSound"

    const/4 v3, 0x1

    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v1

    xor-int/2addr v1, v3

    invoke-interface {v0, v2, v1}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$61$br-com-corridacerta-Rota77Dashboard()V
    .locals 2

    .line 96
    new-instance v0, Landroid/content/Intent;

    const-string v1, "android.settings.ACCESSIBILITY_SETTINGS"

    invoke-direct {v0, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    invoke-virtual {p0, v0}, Lbr/com/corridacerta/Rota77Dashboard;->startActivity(Landroid/content/Intent;)V

    return-void
.end method

.method synthetic lambda$62$br-com-corridacerta-Rota77Dashboard()V
    .locals 0

    # 4.21: relatório em arquivo (compartilhar / salvar / copiar resumo) em vez de JSON inteiro no Intent
    invoke-static {p0}, Lbr/com/corridacerta/Diag;->open(Landroid/app/Activity;)V

    return-void
.end method

.method synthetic lambda$63$br-com-corridacerta-Rota77Dashboard()V
    .locals 1

    .line 96
    const/4 v0, 0x2

    iput v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->tab:I

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$64$br-com-corridacerta-Rota77Dashboard(Landroid/content/DialogInterface;)V
    .locals 0

    .line 99
    const/4 p1, 0x0

    iput-boolean p1, p0, Lbr/com/corridacerta/Rota77Dashboard;->editing:Z

    return-void
.end method

.method synthetic lambda$65$br-com-corridacerta-Rota77Dashboard(Landroid/app/AlertDialog;Lbr/com/corridacerta/Rota77Dashboard$Action;Landroid/content/DialogInterface;)V
    .locals 1

    .line 99
    const/4 p3, -0x1

    invoke-virtual {p1, p3}, Landroid/app/AlertDialog;->getButton(I)Landroid/widget/Button;

    move-result-object p3

    new-instance v0, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda47;

    invoke-direct {v0, p0, p2, p1}, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda47;-><init>(Lbr/com/corridacerta/Rota77Dashboard;Lbr/com/corridacerta/Rota77Dashboard$Action;Landroid/app/AlertDialog;)V

    invoke-virtual {p3, v0}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    return-void
.end method

.method synthetic lambda$66$br-com-corridacerta-Rota77Dashboard(Lbr/com/corridacerta/Rota77Dashboard$Action;Landroid/app/AlertDialog;Landroid/view/View;)V
    .locals 0

    .line 99
    :try_start_0
    invoke-interface {p1}, Lbr/com/corridacerta/Rota77Dashboard$Action;->run()V

    invoke-virtual {p2}, Landroid/app/AlertDialog;->dismiss()V

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception p1

    invoke-virtual {p1}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object p1

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->message(Ljava/lang/String;)V

    :goto_0
    return-void
.end method

.method synthetic lambda$67$br-com-corridacerta-Rota77Dashboard(Lbr/com/corridacerta/Rota77Dashboard$AmountAction;Landroid/widget/EditText;)V
    .locals 2

    .line 100
    invoke-direct {p0, p2}, Lbr/com/corridacerta/Rota77Dashboard;->cents(Landroid/widget/EditText;)J

    move-result-wide v0

    invoke-interface {p1, v0, v1}, Lbr/com/corridacerta/Rota77Dashboard$AmountAction;->run(J)V

    return-void
.end method

.method synthetic lambda$68$br-com-corridacerta-Rota77Dashboard(Landroid/widget/EditText;Landroid/widget/EditText;Ljava/lang/String;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;)V
    .locals 20

    .line 101
    move-object/from16 v0, p0

    invoke-virtual/range {p1 .. p1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Lbr/com/corridacerta/OdometerInput;->parse(Ljava/lang/String;)D

    move-result-wide v4

    invoke-virtual/range {p2 .. p2}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-static {v1, v4, v5}, Lbr/com/corridacerta/OdometerInput;->end(Ljava/lang/String;D)D

    move-result-wide v6

    invoke-static {v6, v7}, Ljava/lang/Double;->isNaN(D)Z

    move-result v1

    if-nez v1, :cond_0

    iget-object v8, v0, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    move-object/from16 v1, p4

    invoke-direct {v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->cents(Landroid/widget/EditText;)J

    move-result-wide v10

    move-object/from16 v1, p5

    invoke-direct {v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->cents(Landroid/widget/EditText;)J

    move-result-wide v12

    move-object/from16 v1, p6

    invoke-direct {v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->cents(Landroid/widget/EditText;)J

    move-result-wide v14

    sub-double v16, v6, v4

    move-object/from16 v1, p7

    invoke-direct {v0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->cents(Landroid/widget/EditText;)J

    move-result-wide v18

    move-object/from16 v9, p3

    invoke-virtual/range {v8 .. v19}, Lbr/com/corridacerta/Rota77Finance;->record(Ljava/lang/String;JJJDJ)V

    iget-object v2, v0, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    move-object/from16 v3, p3

    invoke-virtual/range {v2 .. v7}, Lbr/com/corridacerta/Rota77Finance;->odometer(Ljava/lang/String;DD)V

    iget-object v1, v0, Lbr/com/corridacerta/Rota77Dashboard;->drafts:Ljava/util/Map;

    move-object/from16 v2, p3

    invoke-interface {v1, v2}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    return-void

    :cond_0
    new-instance v1, Ljava/lang/IllegalArgumentException;

    const-string v2, "Preencha o final para fechar os valores do dia."

    invoke-direct {v1, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v1
.end method

.method synthetic lambda$69$br-com-corridacerta-Rota77Dashboard(Landroid/widget/EditText;Landroid/widget/EditText;Lorg/json/JSONObject;Landroid/widget/EditText;Landroid/widget/EditText;)V
    .locals 15

    .line 102
    move-object v0, p0

    move-object/from16 v1, p5

    iget-object v2, v0, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->today()Ljava/lang/String;

    move-result-object v3

    iget-object v4, v0, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    invoke-virtual {v4}, Lbr/com/corridacerta/Rota77Finance;->snapshot()Lorg/json/JSONObject;

    move-result-object v4

    const-string v5, "start_day"

    invoke-virtual {v4, v5}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/Rota77Dashboard;->cents(Landroid/widget/EditText;)J

    move-result-wide v5

    move-object/from16 v7, p2

    invoke-direct {p0, v7}, Lbr/com/corridacerta/Rota77Dashboard;->cents(Landroid/widget/EditText;)J

    move-result-wide v7

    const-string v9, "tank_litres"

    move-object/from16 v10, p3

    invoke-virtual {v10, v9}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v9

    move-object/from16 v11, p4

    invoke-direct {p0, v11}, Lbr/com/corridacerta/Rota77Dashboard;->decimal(Landroid/widget/EditText;)D

    move-result-wide v11

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->cents(Landroid/widget/EditText;)J

    move-result-wide v13

    invoke-virtual/range {v2 .. v14}, Lbr/com/corridacerta/Rota77Finance;->configure(Ljava/lang/String;Ljava/lang/String;JJDDJ)V

    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v2

    invoke-interface {v2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v2

    const-string v3, "rota77MonthlyFeeCents"

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Rota77Dashboard;->cents(Landroid/widget/EditText;)J

    move-result-wide v4

    invoke-interface {v2, v3, v4, v5}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    invoke-interface {v1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method synthetic lambda$7$br-com-corridacerta-Rota77Dashboard(Ljava/lang/String;Ljava/lang/String;)V
    .locals 1

    .line 34
    invoke-virtual {p2, p1}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v0

    if-gez v0, :cond_0

    const-string p1, "A data final deve vir depois da inicial."

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->message(Ljava/lang/String;)V

    return-void

    :cond_0
    const-string v0, "custom"

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->mode:Ljava/lang/String;

    iput-object p1, p0, Lbr/com/corridacerta/Rota77Dashboard;->from:Ljava/lang/String;

    iput-object p2, p0, Lbr/com/corridacerta/Rota77Dashboard;->to:Ljava/lang/String;

    const/16 p1, 0x1e

    iput p1, p0, Lbr/com/corridacerta/Rota77Dashboard;->limit:I

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    return-void
.end method

.method synthetic lambda$8$br-com-corridacerta-Rota77Dashboard(Landroid/view/View;)V
    .locals 0

    .line 35
    const/4 p1, -0x1

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->move(I)V

    return-void
.end method

.method synthetic lambda$9$br-com-corridacerta-Rota77Dashboard(Landroid/view/View;)V
    .locals 0

    .line 35
    const/4 p1, 0x1

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->move(I)V

    return-void
.end method

.method public onCreate(Landroid/os/Bundle;)V
    .locals 7

    .line 10
    invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V

    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Dashboard;->getWindow()Landroid/view/Window;

    move-result-object v0

    const v1, -0xf5f5f4

    invoke-virtual {v0, v1}, Landroid/view/Window;->setStatusBarColor(I)V

    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Dashboard;->getWindow()Landroid/view/Window;

    move-result-object v0

    const v1, -0xf0f0ee

    invoke-virtual {v0, v1}, Landroid/view/Window;->setNavigationBarColor(I)V

    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Dashboard;->getWindow()Landroid/view/Window;

    move-result-object v0

    invoke-virtual {v0}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object v0

    const/4 v1, 0x0

    invoke-virtual {v0, v1}, Landroid/view/View;->setSystemUiVisibility(I)V

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->today()Ljava/lang/String;

    move-result-object v0

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->anchor:Ljava/lang/String;

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->mode:Ljava/lang/String;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->anchor:Ljava/lang/String;

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->today()Ljava/lang/String;

    move-result-object v2

    invoke-static {v0, v1, v2}, Lbr/com/corridacerta/EarningsSummary;->window(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[Ljava/lang/String;

    move-result-object v0

    const/4 v1, 0x0

    aget-object v2, v0, v1

    iput-object v2, p0, Lbr/com/corridacerta/Rota77Dashboard;->from:Ljava/lang/String;

    const/4 v2, 0x1

    aget-object v0, v0, v2

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->to:Ljava/lang/String;

    if-eqz p1, :cond_0

    const-string v0, "mode"

    const-string v2, "month"

    invoke-virtual {p1, v0, v2}, Landroid/os/Bundle;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->mode:Ljava/lang/String;

    const-string v0, "anchor"

    iget-object v2, p0, Lbr/com/corridacerta/Rota77Dashboard;->anchor:Ljava/lang/String;

    invoke-virtual {p1, v0, v2}, Landroid/os/Bundle;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->anchor:Ljava/lang/String;

    const-string v0, "from"

    iget-object v2, p0, Lbr/com/corridacerta/Rota77Dashboard;->from:Ljava/lang/String;

    invoke-virtual {p1, v0, v2}, Landroid/os/Bundle;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->from:Ljava/lang/String;

    const-string v0, "to"

    iget-object v2, p0, Lbr/com/corridacerta/Rota77Dashboard;->to:Ljava/lang/String;

    invoke-virtual {p1, v0, v2}, Landroid/os/Bundle;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->to:Ljava/lang/String;

    const-string v0, "tab"

    invoke-virtual {p1, v0, v1}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    move-result v0

    iput v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->tab:I

    const-string v0, "platform"

    invoke-virtual {p1, v0, v1}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    move-result v0

    iput v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->platform:I

    :cond_0
    :try_start_0
    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->ledger(Landroid/content/Context;)Lbr/com/corridacerta/Rota77Ledger;

    move-result-object v0

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    new-instance v0, Lbr/com/corridacerta/Rota77Finance;

    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Dashboard;->getFilesDir()Ljava/io/File;

    move-result-object v2

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v3

    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->fee(Landroid/content/Context;)J

    move-result-wide v5

    move-object v1, v0

    invoke-direct/range {v1 .. v6}, Lbr/com/corridacerta/Rota77Finance;-><init>(Ljava/io/File;JJ)V

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->today()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Lbr/com/corridacerta/Rota77Finance;->importRequestedWeek(Ljava/lang/String;)V

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->book:Lbr/com/corridacerta/Rota77Finance;

    invoke-virtual {v0}, Lbr/com/corridacerta/Rota77Finance;->importEricNovember13()V

    new-instance v0, Lbr/com/corridacerta/Receipt99;

    invoke-virtual {p0}, Lbr/com/corridacerta/Rota77Dashboard;->getFilesDir()Ljava/io/File;

    move-result-object v1

    invoke-direct {v0, v1}, Lbr/com/corridacerta/Receipt99;-><init>(Ljava/io/File;)V

    invoke-virtual {v0}, Lbr/com/corridacerta/Receipt99;->importPrint13()V

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->today()Ljava/lang/String;

    move-result-object v0

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->odoDay:Ljava/lang/String;

    if-eqz p1, :cond_1

    const-string v0, "odoDay"

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->odoDay:Ljava/lang/String;

    invoke-virtual {p1, v0, v1}, Landroid/os/Bundle;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->odoDay:Ljava/lang/String;

    const-string v0, "draftStart"

    invoke-virtual {p1, v0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    const-string v1, "draftEnd"

    invoke-virtual {p1, v1}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    if-eqz v0, :cond_1

    if-eqz p1, :cond_1

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->drafts:Ljava/util/Map;

    iget-object v2, p0, Lbr/com/corridacerta/Rota77Dashboard;->odoDay:Ljava/lang/String;

    filled-new-array {v0, p1}, [Ljava/lang/String;

    move-result-object p1

    invoke-interface {v1, v2, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception p1

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard;->fatal(Ljava/lang/Exception;)V

    :cond_1
    :goto_0
    return-void
.end method

.method protected onDestroy()V
    .locals 1

    .line 13
    iget v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->generation:I

    add-int/lit8 v0, v0, 0x1

    iput v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->generation:I

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->calc:Ljava/util/concurrent/ExecutorService;

    invoke-interface {v0}, Ljava/util/concurrent/ExecutorService;->shutdownNow()Ljava/util/List;

    invoke-super {p0}, Landroid/app/Activity;->onDestroy()V

    return-void
.end method

.method protected onPause()V
    .locals 1

    .line 12
    iget v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->generation:I

    add-int/lit8 v0, v0, 0x1

    iput v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->generation:I

    invoke-super {p0}, Landroid/app/Activity;->onPause()V

    return-void
.end method

.method protected onResume()V
    .locals 1

    .line 11
    invoke-super {p0}, Landroid/app/Activity;->onResume()V

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    if-eqz v0, :cond_0

    iget-boolean v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->editing:Z

    if-nez v0, :cond_0

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Dashboard;->render()V

    :cond_0
    return-void
.end method

.method protected onSaveInstanceState(Landroid/os/Bundle;)V
    .locals 3

    .line 14
    const-string v0, "mode"

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->mode:Ljava/lang/String;

    invoke-virtual {p1, v0, v1}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    const-string v0, "anchor"

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->anchor:Ljava/lang/String;

    invoke-virtual {p1, v0, v1}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    const-string v0, "from"

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->from:Ljava/lang/String;

    invoke-virtual {p1, v0, v1}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    const-string v0, "to"

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->to:Ljava/lang/String;

    invoke-virtual {p1, v0, v1}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    const-string v0, "tab"

    iget v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->tab:I

    invoke-virtual {p1, v0, v1}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    const-string v0, "platform"

    iget v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->platform:I

    invoke-virtual {p1, v0, v1}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    const-string v0, "odoDay"

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->odoDay:Ljava/lang/String;

    invoke-virtual {p1, v0, v1}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard;->drafts:Ljava/util/Map;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Dashboard;->odoDay:Ljava/lang/String;

    invoke-interface {v0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, [Ljava/lang/String;

    if-eqz v0, :cond_0

    const/4 v1, 0x0

    aget-object v1, v0, v1

    const-string v2, "draftStart"

    invoke-virtual {p1, v2, v1}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    const/4 v1, 0x1

    aget-object v0, v0, v1

    const-string v1, "draftEnd"

    invoke-virtual {p1, v1, v0}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    :cond_0
    invoke-super {p0, p1}, Landroid/app/Activity;->onSaveInstanceState(Landroid/os/Bundle;)V

    return-void
.end method

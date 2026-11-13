.class public Lbr/com/corridacerta/MainActivity;
.super Landroid/app/Activity;
.source "MainActivity.java"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lbr/com/corridacerta/MainActivity$IntCb;
    }
.end annotation


# static fields
.field static final BG:I = -0xf5f4f3

.field static final BR:Ljava/util/Locale;

.field static final DIM:I = -0xa39d94

.field static final GREEN:I = -0xdd3aa2

.field static final LINE:I = -0xd5d1cb

.field static final MUTED:I = -0x756f66

.field static final RED:I = -0x10bbbc

.field static final REQ_CSV:I = 0x2a

.field static final SURF:I = -0xeae8e5

.field static final SURF2:I = -0xe1deda

.field static final TEXT:I = -0xb0a09

.field static final YELLOW:I = -0x533eb


# instance fields
.field private anaPeriod:I

.field private final checks:Ljava/util/Map;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Landroid/widget/CheckBox;",
            ">;"
        }
    .end annotation
.end field

.field private content:Landroid/widget/FrameLayout;

.field private final fields:Ljava/util/Map;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Landroid/widget/EditText;",
            ">;"
        }
    .end annotation
.end field

.field private heavy:Landroid/graphics/Typeface;

.field private histPeriod:I

.field private medium:Landroid/graphics/Typeface;

.field private final navItems:Ljava/util/List;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/List<",
            "Landroid/widget/TextView;",
            ">;"
        }
    .end annotation
.end field

.field private pendingCsv:Ljava/lang/String;

.field private platFilter:Ljava/lang/String;

.field private statusFilter:I

.field private tab:I


# direct methods
.method public static synthetic $r8$lambda$0z9TqElfdz9juWMgd-bNQNM0bTQ(Lbr/com/corridacerta/MainActivity;Landroid/widget/EditText;DLandroid/content/DialogInterface;I)V
    .locals 0

    invoke-direct/range {p0 .. p5}, Lbr/com/corridacerta/MainActivity;->lambda$askWeekKm$5(Landroid/widget/EditText;DLandroid/content/DialogInterface;I)V

    return-void
.end method

.method public static synthetic $r8$lambda$13N00xxgy5jeNcn5vPetu64qC0I(Lbr/com/corridacerta/MainActivity;Landroid/view/View;)V
    .locals 0

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->lambda$buildSettings$21(Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$2DA8d6JKkgq7Ki7KnnuTvhHYgjA(Lbr/com/corridacerta/MainActivity;Landroid/widget/CompoundButton;Z)V
    .locals 0

    invoke-direct {p0, p1, p2}, Lbr/com/corridacerta/MainActivity;->lambda$buildSettings$20(Landroid/widget/CompoundButton;Z)V

    return-void
.end method

.method public static synthetic $r8$lambda$3wBkAkOoweOmiTSI0EImgTaNujA(Lbr/com/corridacerta/MainActivity;DLandroid/view/View;)V
    .locals 0

    invoke-direct {p0, p1, p2, p3}, Lbr/com/corridacerta/MainActivity;->lambda$buildToday$2(DLandroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$6Fejio5HAx8uj3LXSn89oAvAXcY(Lbr/com/corridacerta/MainActivity;Landroid/content/DialogInterface;I)V
    .locals 0

    invoke-direct {p0, p1, p2}, Lbr/com/corridacerta/MainActivity;->lambda$buildHistory$11(Landroid/content/DialogInterface;I)V

    return-void
.end method

.method public static synthetic $r8$lambda$9ZwX7ZrUji8M5JyKFm6gNv8fe3w(Lbr/com/corridacerta/MainActivity;Landroid/view/View;)V
    .locals 0

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->lambda$buildToday$4(Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$AgeY_rsN2IHPr8ykmCuvODIoUGo(Lbr/com/corridacerta/MainActivity;Landroid/view/View;)V
    .locals 0

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->lambda$buildSettings$22(Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$FBPpXlGPipwAK13QjJO2Mwawz_A(Lbr/com/corridacerta/MainActivity;Landroid/view/View;)V
    .locals 0

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->lambda$buildSetupCard$6(Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$FQ4eP5uxzbiCyBaLeu0JUhcbHL4(Lbr/com/corridacerta/MainActivity;ILandroid/view/View;)V
    .locals 0

    invoke-direct {p0, p1, p2}, Lbr/com/corridacerta/MainActivity;->lambda$onCreate$0(ILandroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$F_tqkAV2TdE_KNXYdBrkpTGq4Hc(Lbr/com/corridacerta/MainActivity;Landroid/content/DialogInterface;I)V
    .locals 0

    invoke-direct {p0, p1, p2}, Lbr/com/corridacerta/MainActivity;->lambda$buildSettings$23(Landroid/content/DialogInterface;I)V

    return-void
.end method

.method public static synthetic $r8$lambda$L4Iieo4SEN2YpfUgL4J5L5Gik2M(Lbr/com/corridacerta/MainActivity;I)V
    .locals 0

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->lambda$buildHistory$13(I)V

    return-void
.end method

.method public static synthetic $r8$lambda$P77HjHeywcPCSz7U84dQJRFKT5Q(Lbr/com/corridacerta/MainActivity;[Ljava/lang/String;I)V
    .locals 0

    invoke-direct {p0, p1, p2}, Lbr/com/corridacerta/MainActivity;->lambda$buildAnalysis$9([Ljava/lang/String;I)V

    return-void
.end method

.method public static synthetic $r8$lambda$R7y38fojqjvm0I50-HhS0mHpRQc(Lbr/com/corridacerta/MainActivity;Landroid/view/View;)V
    .locals 0

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->lambda$buildSetupCard$7(Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$Rg7H-MRfR9JeuFLys5qGnzP56yE(Lbr/com/corridacerta/MainActivity;Ljava/lang/String;Landroid/content/DialogInterface;I)V
    .locals 0

    invoke-direct {p0, p1, p2, p3}, Lbr/com/corridacerta/MainActivity;->lambda$showDiagnostics$26(Ljava/lang/String;Landroid/content/DialogInterface;I)V

    return-void
.end method

.method public static synthetic $r8$lambda$YA2bqKnJunrhJM0AgdAMsFJPDdw(Lbr/com/corridacerta/MainActivity;Landroid/view/View;)V
    .locals 0

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->lambda$buildHistory$12(Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$__BgWE1T2xWIzyGliTHU6sNAHpM(Lbr/com/corridacerta/MainActivity;Landroid/view/View;)V
    .locals 0

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->lambda$buildToday$3(Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$_oPWI4N_olnPcwwLiwCGUP58BaQ(Lbr/com/corridacerta/MainActivity;Landroid/view/View;)V
    .locals 0

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->lambda$buildToday$1(Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$aX_A1g6MnY0Aiqtcc80HGoRNpJg(Lbr/com/corridacerta/MainActivity;I)V
    .locals 0

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->lambda$buildHistory$15(I)V

    return-void
.end method

.method public static synthetic $r8$lambda$fgmGrRdXWWJD9q7wzxHdAFN6FI8(Lbr/com/corridacerta/MainActivity;Landroid/view/View;)V
    .locals 0

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->lambda$buildSettings$18(Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$jVZSJifqHqjJyNsdRpEGO_bc8qk(Lbr/com/corridacerta/MainActivity;Ljava/lang/String;Landroid/content/DialogInterface;I)V
    .locals 0

    invoke-direct {p0, p1, p2, p3}, Lbr/com/corridacerta/MainActivity;->lambda$showDiagnostics$25(Ljava/lang/String;Landroid/content/DialogInterface;I)V

    return-void
.end method

.method public static synthetic $r8$lambda$lgRItE-7-RRIIMp-H17ETe8VfkY(Lbr/com/corridacerta/MainActivity;Landroid/view/View;)V
    .locals 0

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->lambda$buildHistory$10(Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$nnKwHAE1FJ_YQD6o7LczECd1Uf0(Lbr/com/corridacerta/MainActivity;Lbr/com/corridacerta/core/Offer;Landroid/view/View;)V
    .locals 0

    invoke-direct {p0, p1, p2}, Lbr/com/corridacerta/MainActivity;->lambda$offerCard$16(Lbr/com/corridacerta/core/Offer;Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$o2a0Z3pCmaEwBnFO8Bidjx5K4bo(Lbr/com/corridacerta/MainActivity;[Ljava/lang/String;I)V
    .locals 0

    invoke-direct {p0, p1, p2}, Lbr/com/corridacerta/MainActivity;->lambda$buildHistory$14([Ljava/lang/String;I)V

    return-void
.end method

.method public static synthetic $r8$lambda$spMwbAmxT-I300X9foK4tesT4JA(Lbr/com/corridacerta/MainActivity;I)V
    .locals 0

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->lambda$buildAnalysis$8(I)V

    return-void
.end method

.method public static synthetic $r8$lambda$wBepzlYeySakhLHPPcomaLEwutE(Lbr/com/corridacerta/MainActivity;Landroid/view/View;)V
    .locals 0

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->lambda$buildSettings$24(Landroid/view/View;)V

    return-void
.end method

.method public static synthetic $r8$lambda$z1jfGVGWiJp8ZwDfx0QwqduvY48(Lbr/com/corridacerta/MainActivity;Lbr/com/corridacerta/core/Offer;Landroid/view/View;)V
    .locals 0

    invoke-direct {p0, p1, p2}, Lbr/com/corridacerta/MainActivity;->lambda$offerCard$17(Lbr/com/corridacerta/core/Offer;Landroid/view/View;)V

    return-void
.end method

.method static constructor <clinit>()V
    .locals 1

    .line 53
    const-string v0, "pt-BR"

    invoke-static {v0}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/MainActivity;->BR:Ljava/util/Locale;

    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 46
    invoke-direct {p0}, Landroid/app/Activity;-><init>()V

    .line 57
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lbr/com/corridacerta/MainActivity;->navItems:Ljava/util/List;

    const/4 v0, 0x0

    .line 58
    iput v0, p0, Lbr/com/corridacerta/MainActivity;->tab:I

    const/4 v1, 0x1

    .line 61
    iput v1, p0, Lbr/com/corridacerta/MainActivity;->histPeriod:I

    const/4 v1, 0x2

    .line 62
    iput v1, p0, Lbr/com/corridacerta/MainActivity;->anaPeriod:I

    .line 63
    const-string v1, "all"

    iput-object v1, p0, Lbr/com/corridacerta/MainActivity;->platFilter:Ljava/lang/String;

    .line 64
    iput v0, p0, Lbr/com/corridacerta/MainActivity;->statusFilter:I

    .line 67
    new-instance v0, Ljava/util/HashMap;

    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    iput-object v0, p0, Lbr/com/corridacerta/MainActivity;->fields:Ljava/util/Map;

    .line 68
    new-instance v0, Ljava/util/HashMap;

    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    iput-object v0, p0, Lbr/com/corridacerta/MainActivity;->checks:Ljava/util/Map;

    return-void
.end method

.method private askWeekKm(D)V
    .locals 6

    const/4 v0, 0x0

    .line 363
    invoke-static {p1, p2, v0}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v1

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->numberInput(Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v1

    .line 364
    new-instance v2, Landroid/widget/LinearLayout;

    invoke-direct {v2, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v3, 0x1

    .line 365
    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->setOrientation(I)V

    const/high16 v3, 0x41a00000    # 20.0f

    .line 366
    invoke-direct {p0, v3}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v4

    const/high16 v5, 0x41000000    # 8.0f

    invoke-direct {p0, v5}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v5

    invoke-direct {p0, v3}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v3

    invoke-virtual {v2, v4, v5, v3, v0}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 367
    invoke-virtual {v2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 368
    new-instance v0, Landroid/app/AlertDialog$Builder;

    invoke-direct {v0, p0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    const-string v3, "Km rodados desde segunda"

    .line 369
    invoke-virtual {v0, v3}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    const-string v3, "Pelo painel: km de agora menos o km de segunda de manh\u00e3."

    .line 370
    invoke-virtual {v0, v3}, Landroid/app/AlertDialog$Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    .line 371
    invoke-virtual {v0, v2}, Landroid/app/AlertDialog$Builder;->setView(Landroid/view/View;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    new-instance v2, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda17;

    invoke-direct {v2, p0, v1, p1, p2}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda17;-><init>(Lbr/com/corridacerta/MainActivity;Landroid/widget/EditText;D)V

    .line 372
    const-string p1, "Salvar"

    invoke-virtual {v0, p1, v2}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    const-string p2, "Cancelar"

    const/4 v0, 0x0

    .line 382
    invoke-virtual {p1, p2, v0}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    invoke-virtual {p1}, Landroid/app/AlertDialog$Builder;->show()Landroid/app/AlertDialog;

    return-void
.end method

.method private buildAnalysis(Landroid/widget/LinearLayout;)V
    .locals 37

    move-object/from16 v7, p0

    move-object/from16 v8, p1

    .line 431
    iget-object v0, v7, Lbr/com/corridacerta/MainActivity;->heavy:Landroid/graphics/Typeface;

    const-string v1, "An\u00e1lise"

    const/high16 v2, 0x41f00000    # 30.0f

    const v9, -0xb0a09

    invoke-direct {v7, v1, v2, v9, v0}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v8, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 432
    const-string v0, "Quando vale mais a pena rodar, com base nas ofertas que voc\u00ea recebeu"

    const/high16 v10, 0x41500000    # 13.0f

    const v11, -0x756f66

    const/4 v12, 0x0

    invoke-direct {v7, v0, v10, v11, v12}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v8, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/16 v0, 0xe

    .line 433
    invoke-direct {v7, v8, v0}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    const/4 v13, 0x3

    .line 435
    new-array v0, v13, [Ljava/lang/String;

    const-string v1, "7 dias"

    const/4 v14, 0x0

    aput-object v1, v0, v14

    const-string v1, "30 dias"

    const/4 v15, 0x1

    aput-object v1, v0, v15

    const-string v1, "Tudo"

    const/4 v5, 0x2

    aput-object v1, v0, v5

    iget v1, v7, Lbr/com/corridacerta/MainActivity;->anaPeriod:I

    sub-int/2addr v1, v15

    new-instance v2, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda6;

    invoke-direct {v2, v7}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda6;-><init>(Lbr/com/corridacerta/MainActivity;)V

    invoke-direct {v7, v0, v1, v2}, Lbr/com/corridacerta/MainActivity;->chips([Ljava/lang/String;ILbr/com/corridacerta/MainActivity$IntCb;)Landroid/view/View;

    move-result-object v0

    invoke-virtual {v8, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/4 v6, 0x5

    .line 436
    new-array v0, v6, [Ljava/lang/String;

    const-string v1, "all"

    aput-object v1, v0, v14

    const-string v1, "uber"

    aput-object v1, v0, v15

    const-string v1, "99"

    aput-object v1, v0, v5

    const-string v1, "indrive"

    aput-object v1, v0, v13
    const/4 v1, 0x4
    const-string v2, "rota77"
    aput-object v2, v0, v1

    move v1, v14

    move v2, v1

    :goto_0
    if-ge v1, v6, :cond_1

    .line 438
    aget-object v3, v0, v1

    iget-object v4, v7, Lbr/com/corridacerta/MainActivity;->platFilter:Ljava/lang/String;

    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_0

    move v2, v1

    :cond_0
    add-int/lit8 v1, v1, 0x1

    goto :goto_0

    .line 439
    :cond_1
    new-array v1, v6, [Ljava/lang/String;

    const-string v3, "Todos"

    aput-object v3, v1, v14

    const-string v3, "Uber"

    aput-object v3, v1, v15

    const-string v3, "99"

    aput-object v3, v1, v5

    const-string v3, "inDrive"

    aput-object v3, v1, v13
    const/4 v3, 0x4
    const-string v4, "Rota 77"
    aput-object v4, v1, v3

    new-instance v3, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda7;

    invoke-direct {v3, v7, v0}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda7;-><init>(Lbr/com/corridacerta/MainActivity;[Ljava/lang/String;)V

    invoke-direct {v7, v1, v2, v3}, Lbr/com/corridacerta/MainActivity;->chips([Ljava/lang/String;ILbr/com/corridacerta/MainActivity$IntCb;)Landroid/view/View;

    move-result-object v0

    invoke-virtual {v8, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/16 v0, 0x8

    .line 440
    invoke-direct {v7, v8, v0}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    .line 442
    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Store;->rules(Landroid/content/Context;)Lbr/com/corridacerta/core/Analyzer$Rules;

    move-result-object v3

    .line 443
    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Store;->history(Landroid/content/Context;)Ljava/util/List;

    move-result-object v0

    iget v1, v7, Lbr/com/corridacerta/MainActivity;->anaPeriod:I

    iget-object v2, v7, Lbr/com/corridacerta/MainActivity;->platFilter:Ljava/lang/String;

    invoke-static {v0, v1, v2, v14}, Lbr/com/corridacerta/MainActivity;->filter(Ljava/util/List;ILjava/lang/String;I)Ljava/util/List;

    move-result-object v4

    .line 444
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    move-result v0

    const/4 v1, 0x6

    if-eqz v0, :cond_2

    .line 445
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v0

    const/high16 v2, 0x41880000    # 17.0f

    .line 446
    iget-object v3, v7, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const-string v4, "Sem dados ainda"

    invoke-direct {v7, v4, v2, v9, v3}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v2

    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 447
    invoke-direct {v7, v0, v1}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    .line 448
    const-string v1, "Cada oferta que tocar no Uber, na 99, no inDrive ou no Rota 77 vira um dado aqui. Depois de alguns dias rodando, esta tela mostra seus melhores hor\u00e1rios, dias e plataformas."

    invoke-direct {v7, v1, v10, v11, v12}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-void

    .line 453
    :cond_2
    invoke-static {v4, v3}, Lbr/com/corridacerta/core/Insights;->total(Ljava/util/List;Lbr/com/corridacerta/core/Analyzer$Rules;)Lbr/com/corridacerta/core/Insights$Bucket;

    move-result-object v2

    .line 454
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 455
    new-instance v15, Landroid/widget/LinearLayout;

    invoke-direct {v15, v7}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 456
    iget v1, v2, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    invoke-static {v1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    move-result-object v1

    const-string v10, "ofertas"

    invoke-direct {v7, v1, v10, v9}, Lbr/com/corridacerta/MainActivity;->kpi(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v1

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v6

    invoke-virtual {v15, v1, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 457
    new-instance v1, Ljava/lang/StringBuilder;

    const-string v6, "R$ "

    invoke-direct {v1, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    move-object/from16 v20, v10

    invoke-virtual {v2}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v9

    invoke-static {v9, v10, v5}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v9

    invoke-virtual {v1, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v9

    invoke-virtual {v2}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v21

    move-object/from16 v23, v6

    iget-wide v5, v3, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    iget-wide v10, v3, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    move-object v1, v0

    move-object/from16 v0, p0

    move-object v13, v1

    move-object/from16 v24, v2

    move-wide/from16 v1, v21

    move-object v12, v3

    move-object/from16 v26, v4

    move-wide v3, v5

    move-object/from16 v14, v23

    const/4 v8, 0x2

    move-wide v5, v10

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->levelColor(DDD)I

    move-result v0

    const-string v1, "R$/km m\u00e9dio"

    invoke-direct {v7, v9, v1, v0}, Lbr/com/corridacerta/MainActivity;->kpi(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v0

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v15, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 458
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0, v14}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual/range {v24 .. v24}, Lbr/com/corridacerta/core/Insights$Bucket;->rsHour()D

    move-result-wide v1

    const/4 v3, 0x0

    invoke-static {v1, v2, v3}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v9

    invoke-virtual/range {v24 .. v24}, Lbr/com/corridacerta/core/Insights$Bucket;->rsHour()D

    move-result-wide v1

    iget-wide v3, v12, Lbr/com/corridacerta/core/Analyzer$Rules;->hourGreen:D

    iget-wide v5, v12, Lbr/com/corridacerta/core/Analyzer$Rules;->hourYellow:D

    move-object/from16 v0, p0

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->levelColor(DDD)I

    move-result v0

    const-string v1, "R$/hora m\u00e9dio"

    invoke-direct {v7, v9, v1, v0}, Lbr/com/corridacerta/MainActivity;->kpi(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v0

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v15, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 459
    invoke-virtual {v13, v15}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/16 v0, 0xe

    .line 460
    invoke-direct {v7, v13, v0}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    move-object/from16 v0, v24

    .line 461
    iget v1, v0, Lbr/com/corridacerta/core/Insights$Bucket;->green:I

    iget v2, v0, Lbr/com/corridacerta/core/Insights$Bucket;->yellow:I

    iget v3, v0, Lbr/com/corridacerta/core/Insights$Bucket;->red:I

    invoke-direct {v7, v1, v2, v3}, Lbr/com/corridacerta/MainActivity;->verdictBar(III)Landroid/view/View;

    move-result-object v1

    invoke-virtual {v13, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/16 v1, 0x8

    .line 462
    invoke-direct {v7, v13, v1}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    .line 463
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v0}, Lbr/com/corridacerta/core/Insights$Bucket;->greenPct()D

    move-result-wide v2

    const-wide/high16 v9, 0x4059000000000000L    # 100.0

    mul-double/2addr v2, v9

    invoke-static {v2, v3}, Ljava/lang/Math;->round(D)J

    move-result-wide v2

    invoke-virtual {v1, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "% das ofertas foram boas  \u00b7  voc\u00ea aceitou "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    iget v0, v0, Lbr/com/corridacerta/core/Insights$Bucket;->accepted:I

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    const/high16 v11, 0x41400000    # 12.0f

    const v1, -0x756f66

    const/4 v2, 0x0

    invoke-direct {v7, v0, v11, v1, v2}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v13, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    move-object/from16 v13, v26

    .line 466
    invoke-static {v13, v12}, Lbr/com/corridacerta/core/Insights;->byHour(Ljava/util/List;Lbr/com/corridacerta/core/Analyzer$Rules;)[Lbr/com/corridacerta/core/Insights$Bucket;

    move-result-object v15

    const/4 v0, 0x3

    .line 467
    invoke-static {v15, v0, v0}, Lbr/com/corridacerta/core/Insights;->bestWindows([Lbr/com/corridacerta/core/Insights$Bucket;II)Ljava/util/List;

    move-result-object v5

    .line 468
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v6

    .line 469
    const-string v0, "Seus melhores hor\u00e1rios"

    invoke-direct {v7, v0}, Lbr/com/corridacerta/MainActivity;->cardTitle(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v6, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 470
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    move-result v0

    const/16 v3, 0x11

    const/16 v4, 0x10

    const/high16 v1, 0x41000000    # 8.0f

    if-eqz v0, :cond_3

    .line 471
    const-string v0, "Ainda faltam dados: cada faixa de 2 horas precisa de pelo menos 3 ofertas."

    const/high16 v2, 0x41500000    # 13.0f

    const v5, -0x756f66

    const/4 v8, 0x0

    invoke-direct {v7, v0, v2, v5, v8}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v6, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    goto/16 :goto_4

    :cond_3
    const/4 v0, 0x0

    .line 473
    :goto_1
    invoke-interface {v5}, Ljava/util/List;->size()I

    move-result v2

    if-ge v0, v2, :cond_6

    .line 474
    invoke-interface {v5, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lbr/com/corridacerta/core/Insights$Window;

    .line 475
    new-instance v8, Landroid/widget/LinearLayout;

    invoke-direct {v8, v7}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 476
    invoke-virtual {v8, v4}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 477
    invoke-direct {v7, v1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v4

    invoke-direct {v7, v1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v11

    const/4 v1, 0x0

    invoke-virtual {v8, v1, v4, v1, v11}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    add-int/lit8 v11, v0, 0x1

    .line 478
    invoke-static {v11}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    move-result-object v1

    if-nez v0, :cond_4

    const/high16 v4, -0x1000000

    goto :goto_2

    :cond_4
    const v4, -0xb0a09

    :goto_2
    iget-object v9, v7, Lbr/com/corridacerta/MainActivity;->heavy:Landroid/graphics/Typeface;

    const/high16 v10, 0x41700000    # 15.0f

    invoke-direct {v7, v1, v10, v4, v9}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    .line 479
    invoke-virtual {v1, v3}, Landroid/widget/TextView;->setGravity(I)V

    if-nez v0, :cond_5

    const v0, -0xdd3aa2

    goto :goto_3

    :cond_5
    const v0, -0xe1deda

    :goto_3
    const/16 v4, 0x12

    .line 480
    invoke-direct {v7, v0, v4}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v0

    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 481
    new-instance v0, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v4, 0x42080000    # 34.0f

    invoke-direct {v7, v4}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v4

    const/high16 v9, 0x42080000    # 34.0f

    invoke-direct {v7, v9}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v9

    invoke-direct {v0, v4, v9}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v8, v1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 482
    new-instance v0, Landroid/widget/LinearLayout;

    invoke-direct {v0, v7}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v1, 0x1

    .line 483
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setOrientation(I)V

    const/high16 v1, 0x41600000    # 14.0f

    .line 484
    invoke-direct {v7, v1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v1

    const/4 v4, 0x0

    invoke-virtual {v0, v1, v4, v4, v4}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 485
    invoke-virtual {v2}, Lbr/com/corridacerta/core/Insights$Window;->label()Ljava/lang/String;

    move-result-object v1

    const/high16 v9, 0x41900000    # 18.0f

    iget-object v10, v7, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const v3, -0xb0a09

    invoke-direct {v7, v1, v9, v3, v10}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 486
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1, v14}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-object v3, v2, Lbr/com/corridacerta/core/Insights$Window;->stats:Lbr/com/corridacerta/core/Insights$Bucket;

    invoke-virtual {v3}, Lbr/com/corridacerta/core/Insights$Bucket;->rsHour()D

    move-result-wide v9

    invoke-static {v9, v10, v4}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v3, "/h  \u00b7  "

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    iget-object v3, v2, Lbr/com/corridacerta/core/Insights$Window;->stats:Lbr/com/corridacerta/core/Insights$Bucket;

    iget v3, v3, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v3, " ofertas  \u00b7  "

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    iget-object v3, v2, Lbr/com/corridacerta/core/Insights$Window;->stats:Lbr/com/corridacerta/core/Insights$Bucket;

    .line 487
    invoke-virtual {v3}, Lbr/com/corridacerta/core/Insights$Bucket;->greenPct()D

    move-result-wide v3

    const-wide/high16 v9, 0x4059000000000000L    # 100.0

    mul-double/2addr v3, v9

    invoke-static {v3, v4}, Ljava/lang/Math;->round(D)J

    move-result-wide v3

    invoke-virtual {v1, v3, v4}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v3, "% boas"

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    const/high16 v3, 0x41400000    # 12.0f

    const v4, -0x756f66

    const/4 v9, 0x0

    .line 486
    invoke-direct {v7, v1, v3, v4, v9}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 488
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v8, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 489
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0, v14}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-object v1, v2, Lbr/com/corridacerta/core/Insights$Window;->stats:Lbr/com/corridacerta/core/Insights$Bucket;

    invoke-virtual {v1}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v3

    const/4 v1, 0x2

    invoke-static {v3, v4, v1}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v9

    iget-object v0, v2, Lbr/com/corridacerta/core/Insights$Window;->stats:Lbr/com/corridacerta/core/Insights$Bucket;

    .line 490
    invoke-virtual {v0}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v1

    iget-wide v3, v12, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    move-object/from16 v28, v5

    move-object v10, v6

    iget-wide v5, v12, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    move-object/from16 v0, p0

    move-object/from16 v29, v10

    const/high16 v10, 0x41000000    # 8.0f

    const/16 v10, 0x11

    move-object/from16 v19, v28

    move-object/from16 v10, v29

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->levelColor(DDD)I

    move-result v0

    iget-object v1, v7, Lbr/com/corridacerta/MainActivity;->heavy:Landroid/graphics/Typeface;

    const/high16 v2, 0x41800000    # 16.0f

    .line 489
    invoke-direct {v7, v9, v2, v0, v1}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v8, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 491
    invoke-virtual {v10, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    move-object v6, v10

    move v0, v11

    move-object/from16 v5, v19

    const/high16 v1, 0x41000000    # 8.0f

    const/16 v3, 0x11

    const/16 v4, 0x10

    const-wide/high16 v9, 0x4059000000000000L    # 100.0

    const/high16 v11, 0x41400000    # 12.0f

    goto/16 :goto_1

    .line 496
    :cond_6
    :goto_4
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 497
    const-string v1, "R$/km por hora do dia"

    invoke-direct {v7, v1}, Lbr/com/corridacerta/MainActivity;->cardTitle(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 498
    const-string v1, "Cor de cada hora pela m\u00e9dia das ofertas recebidas nela"

    const v8, -0xa39d94

    const/high16 v2, 0x41400000    # 12.0f

    const/4 v3, 0x0

    invoke-direct {v7, v1, v2, v8, v3}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/16 v1, 0xa

    .line 499
    invoke-direct {v7, v0, v1}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    const/4 v1, 0x0

    :goto_5
    const/4 v3, 0x4

    if-ge v1, v3, :cond_d

    .line 501
    new-instance v4, Landroid/widget/LinearLayout;

    invoke-direct {v4, v7}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v5, 0x0

    const/4 v6, 0x6

    :goto_6
    if-ge v5, v6, :cond_c

    mul-int/lit8 v19, v1, 0x6

    add-int v6, v19, v5

    .line 504
    aget-object v8, v15, v6

    .line 505
    iget v3, v8, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    if-lez v3, :cond_7

    invoke-virtual {v8}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v30

    iget-wide v2, v12, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    iget-wide v9, v12, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    move-wide/from16 v32, v2

    move-wide/from16 v34, v9

    invoke-static/range {v30 .. v35}, Lbr/com/corridacerta/core/Analyzer;->level(DDD)I

    move-result v2

    goto :goto_7

    :cond_7
    const/4 v2, -0x1

    .line 506
    :goto_7
    iget v3, v8, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    if-lez v3, :cond_8

    invoke-static {v2}, Lbr/com/corridacerta/Overlay;->color(I)I

    move-result v2

    goto :goto_8

    :cond_8
    const v2, -0xa39d94

    .line 507
    :goto_8
    new-instance v3, Landroid/widget/LinearLayout;

    invoke-direct {v3, v7}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v9, 0x1

    .line 508
    invoke-virtual {v3, v9}, Landroid/widget/LinearLayout;->setOrientation(I)V

    const/16 v9, 0x11

    .line 509
    invoke-virtual {v3, v9}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 510
    iget v10, v8, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    if-lez v10, :cond_9

    const v10, 0xffffff

    and-int/2addr v10, v2

    const/high16 v26, 0x2e000000

    or-int v10, v10, v26

    goto :goto_9

    :cond_9
    const v10, -0xe1deda

    :goto_9
    const/16 v9, 0xa

    invoke-direct {v7, v10, v9}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v9

    invoke-virtual {v3, v9}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/high16 v9, 0x41000000    # 8.0f

    .line 511
    invoke-direct {v7, v9}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v10

    invoke-direct {v7, v9}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v11

    const/4 v9, 0x0

    invoke-virtual {v3, v9, v10, v9, v11}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 512
    new-instance v9, Ljava/lang/StringBuilder;

    invoke-direct {v9}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v9, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v6

    const-string v9, "h"

    invoke-virtual {v6, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v6

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v6

    const/high16 v9, 0x41200000    # 10.0f

    const v10, -0x756f66

    const/4 v11, 0x0

    invoke-direct {v7, v6, v9, v10, v11}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v6

    invoke-virtual {v3, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 513
    iget v6, v8, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    if-lez v6, :cond_a

    invoke-virtual {v8}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v9

    const/4 v6, 0x2

    invoke-static {v9, v10, v6}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v9

    goto :goto_a

    :cond_a
    const-string v9, "\u2013"

    :goto_a
    iget v6, v8, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    if-lez v6, :cond_b

    goto :goto_b

    :cond_b
    const v2, -0xa39d94

    :goto_b
    iget-object v6, v7, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const/high16 v8, 0x41500000    # 13.0f

    invoke-direct {v7, v9, v8, v2, v6}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v2

    invoke-virtual {v3, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 514
    new-instance v2, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v6, -0x2

    const/high16 v8, 0x3f800000    # 1.0f

    const/4 v9, 0x0

    invoke-direct {v2, v9, v6, v8}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    const/high16 v6, 0x40400000    # 3.0f

    .line 515
    invoke-direct {v7, v6}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v8

    invoke-direct {v7, v6}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v9

    invoke-direct {v7, v6}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v10

    invoke-direct {v7, v6}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v11

    invoke-virtual {v2, v8, v9, v10, v11}, Landroid/widget/LinearLayout$LayoutParams;->setMargins(IIII)V

    .line 516
    invoke-virtual {v4, v3, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    add-int/lit8 v5, v5, 0x1

    const/4 v3, 0x4

    const/4 v6, 0x6

    const v8, -0xa39d94

    goto/16 :goto_6

    .line 518
    :cond_c
    invoke-virtual {v0, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    add-int/lit8 v1, v1, 0x1

    const v8, -0xa39d94

    goto/16 :goto_5

    .line 522
    :cond_d
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 523
    const-string v1, "Quantidade de ofertas por hora"

    invoke-direct {v7, v1}, Lbr/com/corridacerta/MainActivity;->cardTitle(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 525
    array-length v1, v15

    const/4 v2, 0x1

    const/4 v3, 0x0

    :goto_c
    if-ge v3, v1, :cond_e

    aget-object v4, v15, v3

    iget v4, v4, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    invoke-static {v2, v4}, Ljava/lang/Math;->max(II)I

    move-result v2

    add-int/lit8 v3, v3, 0x1

    goto :goto_c

    .line 526
    :cond_e
    new-instance v1, Landroid/widget/LinearLayout;

    invoke-direct {v1, v7}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/16 v3, 0x50

    .line 527
    invoke-virtual {v1, v3}, Landroid/widget/LinearLayout;->setGravity(I)V

    const/4 v3, 0x0

    :goto_d
    const/16 v4, 0x18

    if-ge v3, v4, :cond_12

    .line 529
    new-instance v4, Landroid/view/View;

    invoke-direct {v4, v7}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    .line 530
    aget-object v5, v15, v3

    iget v5, v5, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    if-nez v5, :cond_f

    const/high16 v5, 0x40400000    # 3.0f

    invoke-direct {v7, v5}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v6

    goto :goto_e

    :cond_f
    const/high16 v5, 0x40400000    # 3.0f

    const/high16 v6, 0x40800000    # 4.0f

    invoke-direct {v7, v6}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v6

    const/high16 v8, 0x42a00000    # 80.0f

    invoke-direct {v7, v8}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v8

    aget-object v9, v15, v3

    iget v9, v9, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    mul-int/2addr v8, v9

    div-int/2addr v8, v2

    invoke-static {v6, v8}, Ljava/lang/Math;->max(II)I

    move-result v6

    .line 531
    :goto_e
    aget-object v8, v15, v3

    iget v8, v8, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    if-nez v8, :cond_10

    const v8, -0xd5d1cb

    :goto_f
    const/4 v9, 0x3

    goto :goto_10

    :cond_10
    aget-object v8, v15, v3

    iget v8, v8, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    if-ne v8, v2, :cond_11

    const v8, -0xdd3aa2

    goto :goto_f

    :cond_11
    const v8, -0xc4709d

    goto :goto_f

    :goto_10
    invoke-direct {v7, v8, v9}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v8

    invoke-virtual {v4, v8}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 532
    new-instance v8, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v9, 0x3f800000    # 1.0f

    const/4 v10, 0x0

    invoke-direct {v8, v10, v6, v9}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    .line 533
    invoke-direct {v7, v9}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v6

    invoke-direct {v7, v9}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v11

    invoke-virtual {v8, v6, v10, v11, v10}, Landroid/widget/LinearLayout$LayoutParams;->setMargins(IIII)V

    .line 534
    invoke-virtual {v1, v4, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    add-int/lit8 v3, v3, 0x1

    goto :goto_d

    .line 536
    :cond_12
    new-instance v2, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v3, 0x42a80000    # 84.0f

    invoke-direct {v7, v3}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v3

    const/4 v4, -0x1

    invoke-direct {v2, v4, v3}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v0, v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 537
    new-instance v1, Landroid/widget/LinearLayout;

    invoke-direct {v1, v7}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v2, 0x5

    .line 538
    new-array v3, v2, [Ljava/lang/String;

    const-string v4, "0h"

    const/4 v5, 0x0

    aput-object v4, v3, v5

    const-string v4, "6h"

    const/4 v5, 0x1

    aput-object v4, v3, v5

    const-string v4, "12h"

    const/4 v5, 0x2

    aput-object v4, v3, v5

    const-string v4, "18h"

    const/4 v5, 0x3

    aput-object v4, v3, v5

    const-string v4, "23h"

    const/4 v5, 0x4

    aput-object v4, v3, v5

    const/4 v4, 0x0

    :goto_11
    if-ge v4, v2, :cond_15

    aget-object v5, v3, v4

    const/high16 v6, 0x41200000    # 10.0f

    const v8, -0xa39d94

    const/4 v9, 0x0

    .line 539
    invoke-direct {v7, v5, v6, v8, v9}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v6

    .line 540
    const-string v8, "0h"

    invoke-virtual {v5, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v8

    if-eqz v8, :cond_13

    const v5, 0x800003

    goto :goto_12

    :cond_13
    const-string v8, "23h"

    invoke-virtual {v5, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v5

    if-eqz v5, :cond_14

    const v5, 0x800005

    goto :goto_12

    :cond_14
    const/16 v5, 0x11

    :goto_12
    invoke-virtual {v6, v5}, Landroid/widget/TextView;->setGravity(I)V

    .line 541
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v5

    invoke-virtual {v1, v6, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    add-int/lit8 v4, v4, 0x1

    goto :goto_11

    .line 543
    :cond_15
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 546
    invoke-static {v13, v12}, Lbr/com/corridacerta/core/Insights;->byWeekday(Ljava/util/List;Lbr/com/corridacerta/core/Analyzer$Rules;)[Lbr/com/corridacerta/core/Insights$Bucket;

    move-result-object v8

    .line 547
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v9

    .line 548
    const-string v0, "Dias da semana"

    invoke-direct {v7, v0}, Lbr/com/corridacerta/MainActivity;->cardTitle(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v9, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/4 v0, 0x7

    .line 549
    new-array v10, v0, [Ljava/lang/String;

    const-string v0, "Seg"

    const/4 v1, 0x0

    aput-object v0, v10, v1

    const-string v0, "Ter"

    const/4 v1, 0x1

    aput-object v0, v10, v1

    const-string v0, "Qua"

    const/4 v1, 0x2

    aput-object v0, v10, v1

    const-string v0, "Qui"

    const/4 v1, 0x3

    aput-object v0, v10, v1

    const-string v0, "Sex"

    const/4 v1, 0x4

    aput-object v0, v10, v1

    const/4 v0, 0x5

    const-string v1, "S\u00e1b"

    aput-object v1, v10, v0

    const-string v0, "Dom"

    const/4 v1, 0x6

    aput-object v0, v10, v1

    .line 551
    array-length v0, v8

    const-wide v1, 0x3f847ae147ae147bL    # 0.01

    move-wide v5, v1

    const/4 v1, 0x0

    :goto_13
    if-ge v1, v0, :cond_17

    aget-object v2, v8, v1

    iget v3, v2, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    if-lez v3, :cond_16

    invoke-virtual {v2}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v2

    invoke-static {v5, v6, v2, v3}, Ljava/lang/Math;->max(DD)D

    move-result-wide v2

    move-wide v5, v2

    :cond_16
    add-int/lit8 v1, v1, 0x1

    goto :goto_13

    :cond_17
    const/4 v11, 0x0

    :goto_14
    const/4 v0, 0x7

    if-ge v11, v0, :cond_1c

    .line 553
    aget-object v15, v8, v11

    .line 554
    new-instance v3, Landroid/widget/LinearLayout;

    invoke-direct {v3, v7}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/16 v4, 0x10

    .line 555
    invoke-virtual {v3, v4}, Landroid/widget/LinearLayout;->setGravity(I)V

    const/high16 v0, 0x40a00000    # 5.0f

    .line 556
    invoke-direct {v7, v0}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v0

    const/high16 v1, 0x40a00000    # 5.0f

    invoke-direct {v7, v1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v1

    const/4 v2, 0x0

    invoke-virtual {v3, v2, v0, v2, v1}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 557
    aget-object v0, v10, v11

    iget-object v1, v7, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const v2, -0xb0a09

    const/high16 v4, 0x41500000    # 13.0f

    invoke-direct {v7, v0, v4, v2, v1}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v2, 0x42280000    # 42.0f

    invoke-direct {v7, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    const/4 v4, -0x2

    invoke-direct {v1, v2, v4}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v3, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 558
    new-instance v4, Landroid/widget/LinearLayout;

    invoke-direct {v4, v7}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const v0, -0xe1deda

    const/4 v1, 0x6

    .line 559
    invoke-direct {v7, v0, v1}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v0

    invoke-virtual {v4, v0}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 560
    iget v0, v15, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    if-lez v0, :cond_18

    .line 561
    new-instance v2, Landroid/view/View;

    invoke-direct {v2, v7}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    .line 562
    invoke-virtual {v15}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v16

    move-object/from16 v25, v3

    move-object/from16 v26, v4

    iget-wide v3, v12, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    move-wide/from16 v31, v5

    iget-wide v5, v12, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    move-object/from16 v0, p0

    move/from16 v28, v1

    move-object/from16 v27, v8

    move-object v8, v2

    move-wide/from16 v1, v16

    move-object/from16 v16, v10

    move-object/from16 v17, v12

    move-object/from16 v10, v25

    move-object/from16 v12, v26

    move-wide/from16 v25, v31

    move/from16 v36, v28

    move-object/from16 v28, v13

    move/from16 v13, v36

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->levelColor(DDD)I

    move-result v0

    invoke-direct {v7, v0, v13}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v0

    invoke-virtual {v8, v0}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 563
    invoke-virtual {v15}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v0

    div-double v0, v0, v25

    const-wide v2, 0x3fa47ae147ae147bL    # 0.04

    invoke-static {v2, v3, v0, v1}, Ljava/lang/Math;->max(DD)D

    move-result-wide v0

    double-to-float v0, v0

    .line 564
    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v2, -0x1

    const/4 v3, 0x0

    invoke-direct {v1, v3, v2, v0}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v12, v8, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 565
    new-instance v1, Landroid/view/View;

    invoke-direct {v1, v7}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    new-instance v4, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v5, 0x3f800000    # 1.0f

    sub-float v0, v5, v0

    invoke-direct {v4, v3, v2, v0}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v12, v1, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    goto :goto_15

    :cond_18
    move-wide/from16 v25, v5

    move-object/from16 v27, v8

    move-object/from16 v16, v10

    move-object/from16 v17, v12

    move-object/from16 v28, v13

    const/4 v2, -0x1

    const/high16 v5, 0x3f800000    # 1.0f

    move v13, v1

    move-object v10, v3

    move-object v12, v4

    const/4 v3, 0x0

    .line 567
    :goto_15
    new-instance v0, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v1, 0x41400000    # 12.0f

    invoke-direct {v7, v1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v4

    invoke-direct {v0, v3, v4, v5}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v10, v12, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 568
    iget v0, v15, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    if-lez v0, :cond_19

    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0, v14}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v15}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v3

    const/4 v1, 0x2

    invoke-static {v3, v4, v1}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    goto :goto_16

    :cond_19
    const-string v0, "\u2013"

    :goto_16
    iget v1, v15, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    if-lez v1, :cond_1a

    const v1, -0xb0a09

    goto :goto_17

    :cond_1a
    const v1, -0xa39d94

    :goto_17
    iget-object v3, v7, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const/high16 v4, 0x41500000    # 13.0f

    invoke-direct {v7, v0, v4, v1, v3}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    const v1, 0x800005

    .line 569
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setGravity(I)V

    .line 570
    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v3, 0x428c0000    # 70.0f

    invoke-direct {v7, v3}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v3

    const/4 v6, -0x2

    invoke-direct {v1, v3, v6}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v10, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 571
    iget v0, v15, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    if-lez v0, :cond_1b

    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    iget v1, v15, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, ""

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    goto :goto_18

    :cond_1b
    const-string v0, ""

    :goto_18
    const/high16 v1, 0x41300000    # 11.0f

    const v3, -0xa39d94

    const/4 v6, 0x0

    invoke-direct {v7, v0, v1, v3, v6}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    const v1, 0x800005

    .line 572
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setGravity(I)V

    .line 573
    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v3, 0x41f00000    # 30.0f

    invoke-direct {v7, v3}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v3

    const/4 v6, -0x2

    invoke-direct {v1, v3, v6}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v10, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 574
    invoke-virtual {v9, v10}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    add-int/lit8 v11, v11, 0x1

    move-object/from16 v10, v16

    move-object/from16 v12, v17

    move-wide/from16 v5, v25

    move-object/from16 v8, v27

    move-object/from16 v13, v28

    goto/16 :goto_14

    :cond_1c
    move-object v8, v12

    move-object v10, v13

    const/4 v13, 0x6

    .line 578
    invoke-static {v10, v8}, Lbr/com/corridacerta/core/Insights;->byCategory(Ljava/util/List;Lbr/com/corridacerta/core/Analyzer$Rules;)Ljava/util/Map;

    move-result-object v0

    .line 579
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    move-result v1

    if-nez v1, :cond_1d

    .line 580
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v9

    .line 581
    const-string v1, "Por categoria"

    invoke-direct {v7, v1}, Lbr/com/corridacerta/MainActivity;->cardTitle(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v9, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 582
    const-string v1, "Quanto cada tipo de corrida paga de verdade (ex.: UberX \u00d7 Comfort)"

    const/high16 v2, 0x41400000    # 12.0f

    const v3, -0xa39d94

    const/4 v4, 0x0

    invoke-direct {v7, v1, v2, v3, v4}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v9, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 583
    invoke-direct {v7, v9, v13}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    .line 584
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object v0

    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v11

    :goto_19
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-eqz v0, :cond_1d

    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/util/Map$Entry;

    .line 585
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v1

    move-object v12, v1

    check-cast v12, Lbr/com/corridacerta/core/Insights$Bucket;

    .line 586
    new-instance v13, Landroid/widget/LinearLayout;

    invoke-direct {v13, v7}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/16 v15, 0x10

    .line 587
    invoke-virtual {v13, v15}, Landroid/widget/LinearLayout;->setGravity(I)V

    const/high16 v1, 0x41000000    # 8.0f

    .line 588
    invoke-direct {v7, v1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    invoke-direct {v7, v1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v3

    const/4 v1, 0x0

    invoke-virtual {v13, v1, v2, v1, v3}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 589
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/String;

    const/high16 v2, 0x41600000    # 14.0f

    iget-object v3, v7, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const v4, -0xb0a09

    invoke-direct {v7, v0, v2, v4, v3}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    new-instance v2, Landroid/widget/LinearLayout$LayoutParams;

    const v3, 0x3fb33333    # 1.4f

    const/4 v4, -0x2

    invoke-direct {v2, v1, v4, v3}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v13, v0, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 590
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0, v14}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v12}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v1

    const/4 v3, 0x2

    invoke-static {v1, v2, v3}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v12}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v1

    iget-wide v3, v8, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    move-object/from16 v16, v5

    iget-wide v5, v8, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    move-object/from16 v0, p0

    move-object/from16 v15, v16

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->levelColor(DDD)I

    move-result v0

    const-string v1, "por km"

    invoke-direct {v7, v15, v1, v0}, Lbr/com/corridacerta/MainActivity;->kpiSmall(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v0

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v13, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 591
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0, v14}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v12}, Lbr/com/corridacerta/core/Insights$Bucket;->rsHour()D

    move-result-wide v1

    const/4 v3, 0x0

    invoke-static {v1, v2, v3}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v15

    invoke-virtual {v12}, Lbr/com/corridacerta/core/Insights$Bucket;->rsHour()D

    move-result-wide v1

    iget-wide v3, v8, Lbr/com/corridacerta/core/Analyzer$Rules;->hourGreen:D

    iget-wide v5, v8, Lbr/com/corridacerta/core/Analyzer$Rules;->hourYellow:D

    move-object/from16 v0, p0

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->levelColor(DDD)I

    move-result v0

    const-string v1, "por hora"

    invoke-direct {v7, v15, v1, v0}, Lbr/com/corridacerta/MainActivity;->kpiSmall(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v0

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v13, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 592
    iget v0, v12, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    invoke-static {v0}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    move-result-object v0

    move-object/from16 v12, v20

    const v1, -0x756f66

    invoke-direct {v7, v0, v12, v1}, Lbr/com/corridacerta/MainActivity;->kpiSmall(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v0

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v13, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 593
    invoke-virtual {v9, v13}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    goto/16 :goto_19

    :cond_1d
    move-object/from16 v12, v20

    .line 598
    const-string v0, "all"

    iget-object v1, v7, Lbr/com/corridacerta/MainActivity;->platFilter:Ljava/lang/String;

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_1f

    .line 599
    invoke-static {v10, v8}, Lbr/com/corridacerta/core/Insights;->byPlatform(Ljava/util/List;Lbr/com/corridacerta/core/Analyzer$Rules;)Ljava/util/Map;

    move-result-object v0

    .line 600
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v9

    .line 601
    const-string v1, "Uber \u00d7 99 \u00d7 inDrive \u00d7 Rota 77"

    invoke-direct {v7, v1}, Lbr/com/corridacerta/MainActivity;->cardTitle(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v9, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 602
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object v0

    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v10

    :goto_1a
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-eqz v0, :cond_1f

    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/util/Map$Entry;

    .line 603
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v1

    move-object v11, v1

    check-cast v11, Lbr/com/corridacerta/core/Insights$Bucket;

    .line 604
    iget v1, v11, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    if-nez v1, :cond_1e

    goto :goto_1a

    .line 605
    :cond_1e
    new-instance v13, Landroid/widget/LinearLayout;

    invoke-direct {v13, v7}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/16 v15, 0x10

    .line 606
    invoke-virtual {v13, v15}, Landroid/widget/LinearLayout;->setGravity(I)V

    const/high16 v5, 0x41000000    # 8.0f

    .line 607
    invoke-direct {v7, v5}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v1

    invoke-direct {v7, v5}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    const/4 v3, 0x0

    invoke-virtual {v13, v3, v1, v3, v2}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 608
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/String;

    invoke-direct {v7, v0}, Lbr/com/corridacerta/MainActivity;->platformBadge(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v0

    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v2, 0x42880000    # 68.0f

    invoke-direct {v7, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    const/4 v6, -0x2

    invoke-direct {v1, v2, v6}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v13, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 609
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0, v14}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v11}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v1

    const/4 v3, 0x2

    invoke-static {v1, v2, v3}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v11}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v1

    move-object/from16 p1, v4

    iget-wide v3, v8, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    iget-wide v5, v8, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    move-object/from16 v0, p0

    move-object/from16 v15, p1

    const/16 v16, 0x2

    const/16 v17, -0x2

    const/high16 v18, 0x41000000    # 8.0f

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->levelColor(DDD)I

    move-result v0

    const-string v1, "por km"

    invoke-direct {v7, v15, v1, v0}, Lbr/com/corridacerta/MainActivity;->kpiSmall(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v0

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v13, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 610
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0, v14}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v11}, Lbr/com/corridacerta/core/Insights$Bucket;->rsHour()D

    move-result-wide v1

    const/4 v15, 0x0

    invoke-static {v1, v2, v15}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v11}, Lbr/com/corridacerta/core/Insights$Bucket;->rsHour()D

    move-result-wide v1

    iget-wide v3, v8, Lbr/com/corridacerta/core/Analyzer$Rules;->hourGreen:D

    move-object/from16 p1, v5

    iget-wide v5, v8, Lbr/com/corridacerta/core/Analyzer$Rules;->hourYellow:D

    move-object/from16 v0, p0

    move-object/from16 v15, p1

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->levelColor(DDD)I

    move-result v0

    const-string v1, "por hora"

    invoke-direct {v7, v15, v1, v0}, Lbr/com/corridacerta/MainActivity;->kpiSmall(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v0

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v13, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 611
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v11}, Lbr/com/corridacerta/core/Insights$Bucket;->greenPct()D

    move-result-wide v1

    const-wide/high16 v3, 0x4059000000000000L    # 100.0

    mul-double/2addr v1, v3

    invoke-static {v1, v2}, Ljava/lang/Math;->round(D)J

    move-result-wide v1

    invoke-virtual {v0, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "%"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    const-string v1, "boas"

    const v2, -0xb0a09

    invoke-direct {v7, v0, v1, v2}, Lbr/com/corridacerta/MainActivity;->kpiSmall(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v0

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v13, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 612
    iget v0, v11, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    invoke-static {v0}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    move-result-object v0

    const v1, -0x756f66

    invoke-direct {v7, v0, v12, v1}, Lbr/com/corridacerta/MainActivity;->kpiSmall(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v0

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v5

    invoke-virtual {v13, v0, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 613
    invoke-virtual {v9, v13}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    goto/16 :goto_1a

    :cond_1f
    return-void
.end method

.method private buildHistory(Landroid/widget/LinearLayout;)V
    .locals 17

    move-object/from16 v7, p0

    move-object/from16 v8, p1

    .line 622
    new-instance v0, Landroid/widget/LinearLayout;

    invoke-direct {v0, v7}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/16 v1, 0x10

    .line 623
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 624
    iget-object v1, v7, Lbr/com/corridacerta/MainActivity;->heavy:Landroid/graphics/Typeface;

    const-string v2, "Hist\u00f3rico"

    const/high16 v3, 0x41f00000    # 30.0f

    const v4, -0xb0a09

    invoke-direct {v7, v2, v3, v4, v1}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-virtual {v0, v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 625
    const-string v1, "Exportar"

    invoke-direct {v7, v1}, Lbr/com/corridacerta/MainActivity;->smallButton(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v1

    .line 626
    new-instance v2, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda0;

    invoke-direct {v2, v7}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda0;-><init>(Lbr/com/corridacerta/MainActivity;)V

    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 627
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 628
    const-string v1, "Limpar"

    invoke-direct {v7, v1}, Lbr/com/corridacerta/MainActivity;->smallButton(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v1

    .line 629
    new-instance v2, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda11;

    invoke-direct {v2, v7}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda11;-><init>(Lbr/com/corridacerta/MainActivity;)V

    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 633
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 634
    invoke-virtual {v8, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/16 v0, 0xc

    .line 635
    invoke-direct {v7, v8, v0}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    .line 637
    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Store;->history(Landroid/content/Context;)Ljava/util/List;

    move-result-object v0

    const/4 v1, 0x4

    .line 638
    new-array v2, v1, [Ljava/lang/String;

    const-string v3, "Hoje"

    const/4 v9, 0x0

    aput-object v3, v2, v9

    const-string v3, "7 dias"

    const/4 v5, 0x1

    aput-object v3, v2, v5

    const-string v3, "30 dias"

    const/4 v10, 0x2

    aput-object v3, v2, v10

    const-string v3, "Tudo"

    const/4 v6, 0x3

    aput-object v3, v2, v6

    iget v3, v7, Lbr/com/corridacerta/MainActivity;->histPeriod:I

    new-instance v11, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda20;

    invoke-direct {v11, v7}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda20;-><init>(Lbr/com/corridacerta/MainActivity;)V

    invoke-direct {v7, v2, v3, v11}, Lbr/com/corridacerta/MainActivity;->chips([Ljava/lang/String;ILbr/com/corridacerta/MainActivity$IntCb;)Landroid/view/View;

    move-result-object v2

    invoke-virtual {v8, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 639
    const/4 v1, 0x5
    new-array v2, v1, [Ljava/lang/String;

    const-string v3, "all"

    aput-object v3, v2, v9

    const-string v3, "uber"

    aput-object v3, v2, v5

    const-string v3, "99"

    aput-object v3, v2, v10

    const-string v11, "indrive"

    aput-object v11, v2, v6
    const/4 v11, 0x4
    const-string v12, "rota77"
    aput-object v12, v2, v11

    move v11, v9

    move v12, v11

    :goto_0
    if-ge v11, v1, :cond_1

    .line 641
    aget-object v13, v2, v11

    iget-object v14, v7, Lbr/com/corridacerta/MainActivity;->platFilter:Ljava/lang/String;

    invoke-virtual {v13, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v13

    if-eqz v13, :cond_0

    move v12, v11

    :cond_0
    add-int/lit8 v11, v11, 0x1

    goto :goto_0

    .line 642
    :cond_1
    new-array v1, v1, [Ljava/lang/String;

    const-string v11, "Todos"

    aput-object v11, v1, v9

    const-string v11, "Uber"

    aput-object v11, v1, v5

    aput-object v3, v1, v10

    const-string v3, "inDrive"

    aput-object v3, v1, v6
    const/4 v3, 0x4
    const-string v11, "Rota 77"
    aput-object v11, v1, v3

    new-instance v3, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda21;

    invoke-direct {v3, v7, v2}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda21;-><init>(Lbr/com/corridacerta/MainActivity;[Ljava/lang/String;)V

    invoke-direct {v7, v1, v12, v3}, Lbr/com/corridacerta/MainActivity;->chips([Ljava/lang/String;ILbr/com/corridacerta/MainActivity$IntCb;)Landroid/view/View;

    move-result-object v1

    invoke-virtual {v8, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 643
    iget v1, v7, Lbr/com/corridacerta/MainActivity;->histPeriod:I

    iget-object v2, v7, Lbr/com/corridacerta/MainActivity;->platFilter:Ljava/lang/String;

    invoke-static {v0, v1, v2, v9}, Lbr/com/corridacerta/MainActivity;->filter(Ljava/util/List;ILjava/lang/String;I)Ljava/util/List;

    move-result-object v1

    .line 645
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v2

    move v3, v9

    :cond_2
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v11

    if-eqz v11, :cond_3

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Lbr/com/corridacerta/core/Offer;

    iget-boolean v11, v11, Lbr/com/corridacerta/core/Offer;->accepted:Z

    if-eqz v11, :cond_2

    add-int/lit8 v3, v3, 0x1

    goto :goto_1

    .line 646
    :cond_3
    new-array v2, v6, [Ljava/lang/String;

    new-instance v6, Ljava/lang/StringBuilder;

    const-string v11, "Todas "

    invoke-direct {v6, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-interface {v1}, Ljava/util/List;->size()I

    move-result v11

    invoke-virtual {v6, v11}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v6

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v6

    aput-object v6, v2, v9

    new-instance v6, Ljava/lang/StringBuilder;

    const-string v11, "Aceitas "

    invoke-direct {v6, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v6

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v6

    aput-object v6, v2, v5

    new-instance v5, Ljava/lang/StringBuilder;

    const-string v6, "Recusadas "

    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-interface {v1}, Ljava/util/List;->size()I

    move-result v1

    sub-int/2addr v1, v3

    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    aput-object v1, v2, v10

    iget v1, v7, Lbr/com/corridacerta/MainActivity;->statusFilter:I

    new-instance v3, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda22;

    invoke-direct {v3, v7}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda22;-><init>(Lbr/com/corridacerta/MainActivity;)V

    invoke-direct {v7, v2, v1, v3}, Lbr/com/corridacerta/MainActivity;->chips([Ljava/lang/String;ILbr/com/corridacerta/MainActivity$IntCb;)Landroid/view/View;

    move-result-object v1

    invoke-virtual {v8, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/4 v1, 0x6

    .line 648
    invoke-direct {v7, v8, v1}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    .line 650
    iget v1, v7, Lbr/com/corridacerta/MainActivity;->histPeriod:I

    iget-object v2, v7, Lbr/com/corridacerta/MainActivity;->platFilter:Ljava/lang/String;

    iget v3, v7, Lbr/com/corridacerta/MainActivity;->statusFilter:I

    invoke-static {v0, v1, v2, v3}, Lbr/com/corridacerta/MainActivity;->filter(Ljava/util/List;ILjava/lang/String;I)Ljava/util/List;

    move-result-object v11

    .line 651
    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Store;->rules(Landroid/content/Context;)Lbr/com/corridacerta/core/Analyzer$Rules;

    move-result-object v12

    .line 652
    invoke-interface {v11}, Ljava/util/List;->isEmpty()Z

    move-result v0

    const v13, -0x756f66

    const/high16 v14, 0x41600000    # 14.0f

    if-eqz v0, :cond_4

    .line 653
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 654
    const-string v1, "Nenhuma oferta neste filtro."

    const/4 v2, 0x0

    invoke-direct {v7, v1, v14, v13, v2}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-void

    .line 658
    :cond_4
    invoke-static {v11, v12}, Lbr/com/corridacerta/core/Insights;->total(Ljava/util/List;Lbr/com/corridacerta/core/Analyzer$Rules;)Lbr/com/corridacerta/core/Insights$Bucket;

    move-result-object v15

    .line 659
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v5

    .line 660
    new-instance v0, Landroid/widget/LinearLayout;

    invoke-direct {v0, v7}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 661
    new-instance v1, Ljava/lang/StringBuilder;

    const-string v6, "R$ "

    invoke-direct {v1, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-wide v2, v15, Lbr/com/corridacerta/core/Insights$Bucket;->price:D

    invoke-static {v2, v3}, Lbr/com/corridacerta/core/Analyzer;->money(D)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    const-string v2, "total das ofertas"

    invoke-direct {v7, v1, v2, v4}, Lbr/com/corridacerta/MainActivity;->kpi(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v1

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-virtual {v0, v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 662
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v15}, Lbr/com/corridacerta/core/Insights$Bucket;->avgPrice()D

    move-result-wide v2

    invoke-static {v2, v3}, Lbr/com/corridacerta/core/Analyzer;->money(D)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    const-string v2, "por corrida"

    invoke-direct {v7, v1, v2, v4}, Lbr/com/corridacerta/MainActivity;->kpi(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v1

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-virtual {v0, v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 663
    invoke-virtual {v5, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/16 v0, 0xa

    .line 664
    invoke-direct {v7, v5, v0}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    .line 665
    new-instance v3, Landroid/widget/LinearLayout;

    invoke-direct {v3, v7}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 666
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v15}, Lbr/com/corridacerta/core/Insights$Bucket;->rsHour()D

    move-result-wide v1

    invoke-static {v1, v2, v9}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v15}, Lbr/com/corridacerta/core/Insights$Bucket;->rsHour()D

    move-result-wide v1

    iget-wide v13, v12, Lbr/com/corridacerta/core/Analyzer$Rules;->hourGreen:D

    iget-wide v9, v12, Lbr/com/corridacerta/core/Analyzer$Rules;->hourYellow:D

    move-object/from16 v0, p0

    move-object v8, v3

    move-object/from16 v16, v11

    move-object v11, v4

    move-wide v3, v13

    move-object v13, v5

    move-object v14, v6

    move-wide v5, v9

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->levelColor(DDD)I

    move-result v0

    const-string v1, "por hora"

    invoke-direct {v7, v11, v1, v0}, Lbr/com/corridacerta/MainActivity;->kpi(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v0

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v8, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 667
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0, v14}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v15}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v1

    const/4 v3, 0x2

    invoke-static {v1, v2, v3}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v9

    invoke-virtual {v15}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v1

    iget-wide v3, v12, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    iget-wide v5, v12, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    move-object/from16 v0, p0

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->levelColor(DDD)I

    move-result v0

    const-string v1, "por km"

    invoke-direct {v7, v9, v1, v0}, Lbr/com/corridacerta/MainActivity;->kpi(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v0

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v8, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 668
    invoke-virtual {v13, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 670
    new-instance v0, Ljava/text/SimpleDateFormat;

    const-string v1, "EEEE, d MMM"

    sget-object v2, Lbr/com/corridacerta/MainActivity;->BR:Ljava/util/Locale;

    invoke-direct {v0, v1, v2}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    .line 671
    new-instance v1, Ljava/text/SimpleDateFormat;

    const-string v2, "HH:mm"

    sget-object v3, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    invoke-direct {v1, v2, v3}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    .line 674
    invoke-interface/range {v16 .. v16}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v2

    const-string v3, ""

    const/4 v4, 0x0

    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v5

    if-eqz v5, :cond_7

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Lbr/com/corridacerta/core/Offer;

    add-int/lit8 v6, v4, 0x1

    const/16 v8, 0x12c

    if-lt v4, v8, :cond_5

    goto :goto_4

    .line 676
    :cond_5
    new-instance v4, Ljava/util/Date;

    iget-wide v8, v5, Lbr/com/corridacerta/core/Offer;->id:J

    invoke-direct {v4, v8, v9}, Ljava/util/Date;-><init>(J)V

    invoke-virtual {v0, v4}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v4

    invoke-static {v4}, Lbr/com/corridacerta/MainActivity;->cap(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    .line 677
    invoke-virtual {v4, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v8

    if-nez v8, :cond_6

    const/high16 v3, 0x41500000    # 13.0f

    .line 679
    iget-object v8, v7, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const v9, -0x756f66

    invoke-direct {v7, v4, v3, v9, v8}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v3

    const/high16 v8, 0x40800000    # 4.0f

    .line 680
    invoke-direct {v7, v8}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v10

    const/high16 v11, 0x41600000    # 14.0f

    invoke-direct {v7, v11}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v13

    invoke-direct {v7, v8}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v8

    const/4 v14, 0x0

    invoke-virtual {v3, v10, v13, v14, v8}, Landroid/widget/TextView;->setPadding(IIII)V

    move-object/from16 v8, p1

    .line 681
    invoke-virtual {v8, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    move-object v3, v4

    goto :goto_3

    :cond_6
    move-object/from16 v8, p1

    const v9, -0x756f66

    const/high16 v11, 0x41600000    # 14.0f

    const/4 v14, 0x0

    .line 683
    :goto_3
    invoke-static {v5, v12}, Lbr/com/corridacerta/core/Analyzer;->analyze(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Rules;)Lbr/com/corridacerta/core/Analyzer$Result;

    move-result-object v4

    invoke-direct {v7, v5, v4, v1}, Lbr/com/corridacerta/MainActivity;->offerCard(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;Ljava/text/SimpleDateFormat;)Landroid/view/View;

    move-result-object v4

    invoke-virtual {v8, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    move v4, v6

    goto :goto_2

    :cond_7
    :goto_4
    return-void
.end method

.method private buildSettings(Landroid/widget/LinearLayout;)V
    .locals 23

    move-object/from16 v9, p0

    move-object/from16 v10, p1

    .line 803
    iget-object v0, v9, Lbr/com/corridacerta/MainActivity;->fields:Ljava/util/Map;

    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 804
    iget-object v0, v9, Lbr/com/corridacerta/MainActivity;->checks:Ljava/util/Map;

    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 805
    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Store;->baseRules(Landroid/content/Context;)Lbr/com/corridacerta/core/Analyzer$Rules;

    move-result-object v11

    .line 806
    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v12

    const v0, -0xb0a09

    .line 808
    iget-object v1, v9, Lbr/com/corridacerta/MainActivity;->heavy:Landroid/graphics/Typeface;

    const-string v2, "Ajustes"

    const/high16 v3, 0x41f00000    # 30.0f

    invoke-direct {v9, v2, v3, v0, v1}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v10, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 809
    const-string v0, "Defina o que \u00e9 uma corrida boa para voc\u00ea"

    const/high16 v13, 0x41500000    # 13.0f

    const v14, -0x756f66

    const/4 v15, 0x0

    invoke-direct {v9, v0, v13, v14, v15}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v10, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/16 v0, 0xe

    .line 810
    invoke-direct {v9, v10, v0}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    .line 812
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v7

    .line 813
    const-string v0, "Sem\u00e1foro"

    invoke-direct {v9, v0}, Lbr/com/corridacerta/MainActivity;->cardTitle(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v7, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 814
    const-string v0, "O amarelo \u00e9 o m\u00ednimo para aceitar. Com \"S\u00f3 verde e vermelho\" ligado, acima do m\u00ednimo o cart\u00e3o fica verde."

    const/high16 v8, 0x41400000    # 12.0f

    const v6, -0xa39d94

    invoke-direct {v9, v0, v8, v6, v15}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v7, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 815
    const-string v0, "binary"

    iget-boolean v1, v11, Lbr/com/corridacerta/core/Analyzer$Rules;->binary:Z

    const-string v2, "S\u00f3 verde e vermelho (mais r\u00e1pido de ver)"

    invoke-direct {v9, v7, v2, v0, v1}, Lbr/com/corridacerta/MainActivity;->check(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 816
    iget-wide v4, v11, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    const-string v16, "kmYellow"

    iget-wide v2, v11, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    const-string v17, "R$ por km"

    const-string v18, "kmGreen"

    move-object/from16 v0, p0

    move-object v1, v7

    move-wide/from16 v19, v2

    move-object/from16 v2, v17

    move-object/from16 v3, v18

    move v14, v6

    move-object/from16 v6, v16

    move-object/from16 v16, v7

    move v13, v8

    move-wide/from16 v7, v19

    invoke-direct/range {v0 .. v8}, Lbr/com/corridacerta/MainActivity;->pair(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;D)V

    .line 817
    iget-wide v4, v11, Lbr/com/corridacerta/core/Analyzer$Rules;->hourGreen:D

    const-string v6, "hourYellow"

    iget-wide v7, v11, Lbr/com/corridacerta/core/Analyzer$Rules;->hourYellow:D

    const-string v2, "R$ por hora"

    const-string v3, "hourGreen"

    move-object/from16 v1, v16

    invoke-direct/range {v0 .. v8}, Lbr/com/corridacerta/MainActivity;->pair(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;D)V

    .line 818
    iget-wide v4, v11, Lbr/com/corridacerta/core/Analyzer$Rules;->ratingGreen:D

    const-string v6, "ratingYellow"

    iget-wide v7, v11, Lbr/com/corridacerta/core/Analyzer$Rules;->ratingYellow:D

    const-string v2, "Nota do passageiro"

    const-string v3, "ratingGreen"

    invoke-direct/range {v0 .. v8}, Lbr/com/corridacerta/MainActivity;->pair(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;D)V

    .line 820
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v7

    .line 821
    const-string v0, "Limites"

    invoke-direct {v9, v0}, Lbr/com/corridacerta/MainActivity;->cardTitle(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v7, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 822
    iget-wide v4, v11, Lbr/com/corridacerta/core/Analyzer$Rules;->minPrice:D

    const-string v6, "Abaixo disso fica vermelho"

    const-string v2, "Valor m\u00ednimo da corrida (R$)"

    const-string v3, "minPrice"

    move-object/from16 v0, p0

    move-object v1, v7

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;)V

    .line 823
    iget-wide v4, v11, Lbr/com/corridacerta/core/Analyzer$Rules;->smallRidePrice:D

    const-string v6, "0 desliga a regra"

    const-string v2, "Corrida pequena: at\u00e9 (R$)"

    const-string v3, "smallRidePrice"

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;)V

    .line 824
    iget-wide v4, v11, Lbr/com/corridacerta/core/Analyzer$Rules;->smallRideMinKm:D

    const-string v6, "Ex.: R$ 6,50 s\u00f3 fica verde com R$ 1,80/km ou mais"

    const-string v2, "Corrida pequena s\u00f3 vale com (R$/km)"

    const-string v3, "smallRideMinKm"

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;)V

    .line 825
    iget-wide v4, v11, Lbr/com/corridacerta/core/Analyzer$Rules;->bigRidePrice:D

    const-string v6, "0 desliga a regra"

    const-string v2, "Corrida maior: a partir de (R$)"

    const-string v3, "bigRidePrice"

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;)V

    .line 826
    iget-wide v4, v11, Lbr/com/corridacerta/core/Analyzer$Rules;->bigRideMinKm:D

    const-string v6, "Ex.: R$ 15 a R$ 1,50/km fica verde"

    const-string v2, "Corrida maior aceita a partir de (R$/km)"

    const-string v3, "bigRideMinKm"

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;)V

    .line 827
    iget-wide v4, v11, Lbr/com/corridacerta/core/Analyzer$Rules;->maxPickupKm:D

    const-string v6, "Mais longe fica vermelho \u00b7 0 desliga"

    const-string v2, "Busca m\u00e1xima (km)"

    const-string v3, "maxPickupKm"

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;)V

    .line 828
    iget-wide v4, v11, Lbr/com/corridacerta/core/Analyzer$Rules;->maxTripKm:D

    const-string v6, "Mais longa fica amarelo \u00b7 0 desliga"

    const-string v2, "Viagem m\u00e1xima (km)"

    const-string v3, "maxTripKm"

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;)V

    .line 829
    const-string v0, "stopIsYellow"

    iget-boolean v1, v11, Lbr/com/corridacerta/core/Analyzer$Rules;->stopIsYellow:Z

    const-string v2, "Corrida com parada fica amarela"

    invoke-direct {v9, v7, v2, v0, v1}, Lbr/com/corridacerta/MainActivity;->check(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 830
    const-string v0, "newPaxIsYellow"

    iget-boolean v1, v11, Lbr/com/corridacerta/core/Analyzer$Rules;->newPaxIsYellow:Z

    const-string v2, "Passageiro novo fica amarelo"

    invoke-direct {v9, v7, v2, v0, v1}, Lbr/com/corridacerta/MainActivity;->check(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 831
    const-string v0, "cashIsYellow"

    iget-boolean v1, v11, Lbr/com/corridacerta/core/Analyzer$Rules;->cashIsYellow:Z

    const-string v2, "Pagamento em dinheiro fica amarelo"

    invoke-direct {v9, v7, v2, v0, v1}, Lbr/com/corridacerta/MainActivity;->check(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 833
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v7

    .line 834
    const-string v0, "Custo do carro"

    invoke-direct {v9, v0}, Lbr/com/corridacerta/MainActivity;->cardTitle(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v7, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 835
    const-string v0, "Usado no lucro de cada corrida (desconta tamb\u00e9m os km da busca)."

    invoke-direct {v9, v0, v13, v14, v15}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v7, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 836
    iget-wide v4, v11, Lbr/com/corridacerta/core/Analyzer$Rules;->costPerKm:D

    const-string v6, "Gasolina (e desgaste). O aluguel j\u00e1 entra na meta do dia"

    const-string v2, "Custo por km da corrida (R$)"

    const-string v3, "costPerKm"

    move-object/from16 v0, p0

    move-object v1, v7

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;)V

    .line 837
    const-string v0, "fuelPrice"

    const v1, 0x40cfae14    # 6.49f

    invoke-interface {v12, v0, v1}, Landroid/content/SharedPreferences;->getFloat(Ljava/lang/String;F)F

    move-result v0

    float-to-double v4, v0

    const-string v6, "Etanol compensa se custar at\u00e9 70% da gasolina"

    const-string v2, "Combust\u00edvel (R$/litro)"

    const-string v3, "fuelPrice"

    move-object/from16 v0, p0

    move-object v1, v7

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;)V

    .line 838
    const-string v0, "kmPerL"

    const/high16 v1, 0x41500000    # 13.0f

    invoke-interface {v12, v0, v1}, Landroid/content/SharedPreferences;->getFloat(Ljava/lang/String;F)F

    move-result v0

    float-to-double v4, v0

    const/4 v6, 0x0

    const-string v2, "Consumo (km/litro)"

    const-string v3, "kmPerL"

    move-object/from16 v0, p0

    move-object v1, v7

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;)V

    .line 839
    const-string v0, "rentWeek"

    const/high16 v1, 0x447a0000    # 1000.0f

    invoke-interface {v12, v0, v1}, Landroid/content/SharedPreferences;->getFloat(Ljava/lang/String;F)F

    move-result v0

    float-to-double v4, v0

    const-string v6, "Usado para sugerir a meta do dia"

    const-string v2, "Aluguel por semana (R$)"

    const-string v3, "rentWeek"

    move-object/from16 v0, p0

    move-object v1, v7

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;)V

    .line 840
    const-string v0, "franchiseKm"

    const/16 v1, 0x5dc

    invoke-interface {v12, v0, v1}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    int-to-double v4, v0

    const-string v6, "0 = km livre"

    const-string v2, "Franquia de km por semana"

    const-string v3, "franchiseKm"

    move-object/from16 v0, p0

    move-object v1, v7

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;)V

    .line 841
    const-string v0, "excessPerKm"

    const/high16 v1, 0x3f400000    # 0.75f

    invoke-interface {v12, v0, v1}, Landroid/content/SharedPreferences;->getFloat(Ljava/lang/String;F)F

    move-result v0

    float-to-double v4, v0

    const/4 v6, 0x0

    const-string v2, "Valor do km excedente (R$)"

    const-string v3, "excessPerKm"

    move-object/from16 v0, p0

    move-object v1, v7

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;)V

    .line 842
    const-string v0, "minAfterFranchise"

    const v1, 0x3fe66666    # 1.8f

    invoke-interface {v12, v0, v1}, Landroid/content/SharedPreferences;->getFloat(Ljava/lang/String;F)F

    move-result v0

    float-to-double v4, v0

    const-string v6, "Passou da franquia, o sem\u00e1foro fica mais exigente"

    const-string v2, "R$/km m\u00ednimo depois da franquia"

    const-string v3, "minAfterFranchise"

    move-object/from16 v0, p0

    move-object v1, v7

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;)V

    .line 843
    const-string v0, "otherPerKm"

    const/4 v1, 0x0

    invoke-interface {v12, v0, v1}, Landroid/content/SharedPreferences;->getFloat(Ljava/lang/String;F)F

    move-result v0

    float-to-double v4, v0

    const-string v6, "Lavagem, pneus, etc. 0 se a locadora cobre"

    const-string v2, "Outros custos por km (R$)"

    const-string v3, "otherPerKm"

    move-object/from16 v0, p0

    move-object v1, v7

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;)V

    .line 844
    const-string v0, "Calcular custo por km"

    invoke-direct {v9, v0}, Lbr/com/corridacerta/MainActivity;->secondaryButton(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v0

    .line 845
    new-instance v1, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda23;

    invoke-direct {v1, v9}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda23;-><init>(Lbr/com/corridacerta/MainActivity;)V

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 852
    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v8, 0x42380000    # 46.0f

    invoke-direct {v9, v8}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    const/4 v11, -0x1

    invoke-direct {v1, v11, v2}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    .line 853
    invoke-direct {v9, v13}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    iput v2, v1, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    .line 854
    invoke-virtual {v7, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 856
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v7

    .line 857
    const-string v0, "Meta da semana"

    invoke-direct {v9, v0}, Lbr/com/corridacerta/MainActivity;->cardTitle(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v7, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 858
    const-string v0, "Corridas Uber aceitas de segunda a domingo (ex.: desconto da Zarp com 80 corridas)."

    invoke-direct {v9, v0, v13, v14, v15}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v7, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 859
    const-string v0, "dailyGoal"

    const/16 v1, 0x190

    invoke-interface {v12, v0, v1}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    int-to-double v4, v0

    const-string v6, "Aparece na tela Hoje \u00b7 0 desliga"

    const-string v2, "Meta de faturamento por dia (R$)"

    const-string v3, "dailyGoal"

    move-object/from16 v0, p0

    move-object v1, v7

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;)V

    .line 860
    const-string v0, "weeklyGoal"

    const/4 v6, 0x0

    invoke-interface {v12, v0, v6}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    int-to-double v4, v0

    const-string v16, "S\u00f3 se a locadora der desconto por corridas \u00b7 0 desliga"

    const-string v2, "Meta de corridas Uber por semana"

    const-string v3, "weeklyGoal"

    move-object/from16 v0, p0

    move v7, v6

    move-object/from16 v6, v16

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;)V

    .line 862
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v1

    .line 863
    const-string v0, "Apps e avisos"

    invoke-direct {v9, v0}, Lbr/com/corridacerta/MainActivity;->cardTitle(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 864
    const-string v6, "uber"

    invoke-static {v9, v6}, Lbr/com/corridacerta/Store;->platformEnabled(Landroid/content/Context;Ljava/lang/String;)Z

    move-result v0

    const-string v2, "Ler Uber Driver"

    const-string v3, "on_uber"

    invoke-direct {v9, v1, v2, v3, v0}, Lbr/com/corridacerta/MainActivity;->check(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Z)V

    const-string v4, "99"

    .line 866
    const-string v5, "indrive"

    invoke-static {v9, v5}, Lbr/com/corridacerta/Store;->platformEnabled(Landroid/content/Context;Ljava/lang/String;)Z

    move-result v0

    const-string v2, "Ler inDrive"

    const-string v3, "on_indrive"

    invoke-direct {v9, v1, v2, v3, v0}, Lbr/com/corridacerta/MainActivity;->check(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Z)V

    const-string v0, "rota77"
    invoke-static {v9, v0}, Lbr/com/corridacerta/Store;->platformEnabled(Landroid/content/Context;Ljava/lang/String;)Z
    move-result v0
    const-string v2, "Ler Rota 77 Motorista"
    const-string v3, "on_rota77"
    invoke-direct {v9, v1, v2, v3, v0}, Lbr/com/corridacerta/MainActivity;->check(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 867
    const-string v0, "bubble"

    const/4 v3, 0x1

    invoke-interface {v12, v0, v3}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v2

    const-string v11, "Bolinha indicadora quando o app de corrida est\u00e1 aberto"

    invoke-direct {v9, v1, v11, v0, v2}, Lbr/com/corridacerta/MainActivity;->check(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 868
    const-string v0, "vibrate"

    invoke-interface {v12, v0, v3}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v2

    const-string v11, "Vibrar quando chegar oferta (1 toque = aceita, 2 longos = recusa)"

    invoke-direct {v9, v1, v11, v0, v2}, Lbr/com/corridacerta/MainActivity;->check(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 869
    const-string v0, "voice"

    invoke-interface {v12, v0, v7}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v2

    const-string v11, "Falar o resultado em voz alta"

    invoke-direct {v9, v1, v11, v0, v2}, Lbr/com/corridacerta/MainActivity;->check(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 870
    const-string v0, "autoHideSec"

    const/16 v2, 0x1e

    invoke-interface {v12, v0, v2}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    int-to-double v7, v0

    const-string v20, "0 = s\u00f3 quando a oferta sumir"

    const-string v2, "Fechar o cart\u00e3o depois de (segundos)"

    const-string v21, "autoHideSec"

    move-object/from16 v0, p0

    move v11, v3

    move-object/from16 v3, v21

    move-object v11, v4

    move-object/from16 v22, v5

    move-wide v4, v7

    move-object v7, v6

    move-object/from16 v6, v20

    invoke-direct/range {v0 .. v6}, Lbr/com/corridacerta/MainActivity;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;)V

    .line 872
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v1

    .line 873
    const-string v0, "Aceite automático Rota 77"

    invoke-direct {v9, v0}, Lbr/com/corridacerta/MainActivity;->cardTitle(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 874
    const-string v0, "Rota 77: aceite exige valor E taxa mínimos do painel. Negocia abaixo de R$1,90/km: proposta de pelo menos R$2,00/km, somando busca e viagem; mínimo R$10. Bairros especiais: acima de R$2,20/km. Automação 99 removida."

    const v2, -0x533eb

    invoke-direct {v9, v0, v13, v2, v15}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const-string v0, "autoAcceptRota77"
    const/4 v2, 0x0
    invoke-interface {v12, v0, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
    move-result v3
    const-string v2, "Rota 77: automático (mínimo no novo painel)"
    invoke-direct {v9, v1, v2, v0, v3}, Lbr/com/corridacerta/MainActivity;->check(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Z)V
    invoke-static {v9}, Lbr/com/corridacerta/Rota77Acceptor;->summaryButton(Landroid/content/Context;)Landroid/view/View;
    move-result-object v0
    invoke-virtual {v1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 890
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v0

    .line 891
    const-string v1, "Avan\u00e7ado"

    invoke-direct {v9, v1}, Lbr/com/corridacerta/MainActivity;->cardTitle(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 892
    const-string v1, "Se um app de corrida mudar o nome do pacote, corrija aqui."

    invoke-direct {v9, v1, v13, v14, v15}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 893
    const-string v1, "pkg_uber"

    invoke-static {v9, v7}, Lbr/com/corridacerta/Store;->pkgFor(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    const-string v3, "Pacote do Uber"

    invoke-direct {v9, v0, v3, v1, v2}, Lbr/com/corridacerta/MainActivity;->textField(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 895
    const-string v1, "pkg_indrive"

    move-object/from16 v2, v22

    invoke-static {v9, v2}, Lbr/com/corridacerta/Store;->pkgFor(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    const-string v3, "Pacote do inDrive"

    invoke-direct {v9, v0, v3, v1, v2}, Lbr/com/corridacerta/MainActivity;->textField(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    const-string v1, "pkg_rota77"
    const-string v2, "rota77"
    invoke-static {v9, v2}, Lbr/com/corridacerta/Store;->pkgFor(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;
    move-result-object v2
    const-string v3, "Pacote do Rota 77 Motorista"
    invoke-direct {v9, v0, v3, v1, v2}, Lbr/com/corridacerta/MainActivity;->textField(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 896
    const-string v1, "ocr"

    const/4 v2, 0x1

    invoke-interface {v12, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v2

    const-string v3, "Ler pela imagem da tela quando o app esconder o texto (OCR)"

    invoke-direct {v9, v0, v3, v1, v2}, Lbr/com/corridacerta/MainActivity;->check(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 897
    const-string v1, "diag"

    const/4 v2, 0x0

    invoke-interface {v12, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v3

    const-string v2, "Modo diagn\u00f3stico"

    invoke-direct {v9, v0, v2, v1, v3}, Lbr/com/corridacerta/MainActivity;->check(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 898
    const-string v1, "Ver diagn\u00f3stico"

    invoke-direct {v9, v1}, Lbr/com/corridacerta/MainActivity;->secondaryButton(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v1

    .line 899
    new-instance v2, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda25;

    invoke-direct {v2, v9}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda25;-><init>(Lbr/com/corridacerta/MainActivity;)V

    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 900
    new-instance v2, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v3, 0x42380000    # 46.0f

    invoke-direct {v9, v3}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v3

    const/4 v4, -0x1

    invoke-direct {v2, v4, v3}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/high16 v3, 0x41200000    # 10.0f

    .line 901
    invoke-direct {v9, v3}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v3

    iput v3, v2, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    .line 902
    invoke-virtual {v0, v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 904
    const-string v0, "Salvar ajustes"

    invoke-direct {v9, v0}, Lbr/com/corridacerta/MainActivity;->primaryButton(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v0

    .line 905
    new-instance v1, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda26;

    invoke-direct {v1, v9}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda26;-><init>(Lbr/com/corridacerta/MainActivity;)V

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 906
    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v2, 0x42500000    # 52.0f

    invoke-direct {v9, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    const/4 v3, -0x1

    invoke-direct {v1, v3, v2}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/high16 v2, 0x40c00000    # 6.0f

    .line 907
    invoke-direct {v9, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    iput v2, v1, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    .line 908
    invoke-virtual {v10, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 909
    const-string v0, "Restaurar padr\u00f5es"

    iget-object v1, v9, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const/high16 v2, 0x41500000    # 13.0f

    const v3, -0x756f66

    invoke-direct {v9, v0, v2, v3, v1}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    const/16 v1, 0x11

    .line 910
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setGravity(I)V

    const/high16 v1, 0x41800000    # 16.0f

    .line 911
    invoke-direct {v9, v1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v1

    const/high16 v2, 0x41000000    # 8.0f

    invoke-direct {v9, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    const/4 v3, 0x0

    invoke-virtual {v0, v3, v1, v3, v2}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 912
    new-instance v1, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda27;

    invoke-direct {v1, v9}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda27;-><init>(Lbr/com/corridacerta/MainActivity;)V

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 916
    invoke-virtual {v10, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-void
.end method

.method private buildSetupCard(Landroid/widget/LinearLayout;)V
    .locals 5

    .line 386
    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object p1

    const v0, -0xeae8e5

    const/16 v1, 0x14

    .line 387
    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v0

    const/high16 v1, 0x3f800000    # 1.0f

    .line 388
    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v1

    const v2, -0x533eb

    invoke-virtual {v0, v1, v2}, Landroid/graphics/drawable/GradientDrawable;->setStroke(II)V

    .line 389
    invoke-virtual {p1, v0}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const v0, -0xb0a09

    .line 390
    iget-object v1, p0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const-string v2, "Falta ativar a leitura de tela"

    const/high16 v3, 0x41880000    # 17.0f

    invoke-direct {p0, v2, v3, v0, v1}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {p1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/4 v0, 0x6

    .line 391
    invoke-direct {p0, p1, v0}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    .line 392
    const-string v1, "Configura\u00e7\u00f5es \u2192 Acessibilidade \u2192 Aplicativos instalados \u2192 Corrida Certa \u2192 Ativar."

    const/high16 v2, 0x41500000    # 13.0f

    const v3, -0x756f66

    const/4 v4, 0x0

    invoke-direct {p0, v1, v2, v3, v4}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {p1, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 393
    invoke-direct {p0, p1, v0}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    const/high16 v0, 0x41400000    # 12.0f

    const v1, -0xa39d94

    .line 394
    const-string v2, "Se aparecer \"Acesso negado\" ou \"configura\u00e7\u00f5es restritas\": abra Configura\u00e7\u00f5es \u2192 Aplicativos \u2192 Corrida Certa \u2192 \u22ee (canto de cima) \u2192 Permitir configura\u00e7\u00f5es restritas. Depois ative de novo."

    invoke-direct {p0, v2, v0, v1, v4}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {p1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 396
    const-string v0, "Abrir Acessibilidade"

    invoke-direct {p0, v0}, Lbr/com/corridacerta/MainActivity;->primaryButton(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v0

    .line 397
    new-instance v1, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda18;

    invoke-direct {v1, p0}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda18;-><init>(Lbr/com/corridacerta/MainActivity;)V

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 398
    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v2, 0x42400000    # 48.0f

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    const/4 v3, -0x1

    invoke-direct {v1, v3, v2}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/high16 v2, 0x41600000    # 14.0f

    .line 399
    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    iput v2, v1, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    .line 400
    invoke-virtual {p1, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 401
    const-string v0, "Abrir informa\u00e7\u00f5es do app"

    invoke-direct {p0, v0}, Lbr/com/corridacerta/MainActivity;->secondaryButton(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v0

    .line 402
    new-instance v1, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda19;

    invoke-direct {v1, p0}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda19;-><init>(Lbr/com/corridacerta/MainActivity;)V

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 404
    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v2, 0x42380000    # 46.0f

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    invoke-direct {v1, v3, v2}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/high16 v2, 0x41000000    # 8.0f

    .line 405
    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    iput v2, v1, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    .line 406
    invoke-virtual {p1, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-void
.end method

.method private buildToday(Landroid/widget/LinearLayout;)V
    .locals 34

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    .line 137
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->isServiceOn()Z

    move-result v2

    .line 138
    new-instance v3, Ljava/text/SimpleDateFormat;

    const-string v4, "EEEE, d \'de\' MMMM"

    sget-object v5, Lbr/com/corridacerta/MainActivity;->BR:Ljava/util/Locale;

    invoke-direct {v3, v4, v5}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    new-instance v4, Ljava/util/Date;

    invoke-direct {v4}, Ljava/util/Date;-><init>()V

    invoke-virtual {v3, v4}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v3

    .line 140
    new-instance v4, Landroid/widget/LinearLayout;

    invoke-direct {v4, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/16 v5, 0x10

    .line 141
    invoke-virtual {v4, v5}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 142
    new-instance v6, Landroid/widget/LinearLayout;

    invoke-direct {v6, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v7, 0x1

    .line 143
    invoke-virtual {v6, v7}, Landroid/widget/LinearLayout;->setOrientation(I)V

    .line 144
    invoke-static {v3}, Lbr/com/corridacerta/MainActivity;->cap(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    const/high16 v8, 0x41500000    # 13.0f

    const v9, -0x756f66

    const/4 v10, 0x0

    invoke-direct {v0, v3, v8, v9, v10}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v3

    invoke-virtual {v6, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 145
    iget-object v3, v0, Lbr/com/corridacerta/MainActivity;->heavy:Landroid/graphics/Typeface;

    const-string v11, "Hoje"

    const/high16 v12, 0x41f00000    # 30.0f

    const v13, -0xb0a09

    invoke-direct {v0, v11, v12, v13, v3}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v3

    invoke-virtual {v6, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 146
    new-instance v3, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v11, 0x0

    const/4 v12, -0x2

    const/high16 v14, 0x3f800000    # 1.0f

    invoke-direct {v3, v11, v12, v14}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v4, v6, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    if-eqz v2, :cond_0

    .line 147
    const-string v3, "\u25cf Ativo"

    goto :goto_0

    :cond_0
    const-string v3, "\u25cf Desligado"

    :goto_0
    if-eqz v2, :cond_1

    const v15, -0xdd3aa2

    goto :goto_1

    :cond_1
    const v15, -0x10bbbc

    :goto_1
    invoke-direct {v0, v3, v15}, Lbr/com/corridacerta/MainActivity;->pill(Ljava/lang/String;I)Landroid/widget/TextView;

    move-result-object v3

    .line 148
    new-instance v15, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda1;

    invoke-direct {v15, v0}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda1;-><init>(Lbr/com/corridacerta/MainActivity;)V

    invoke-virtual {v3, v15}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 149
    invoke-virtual {v4, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 150
    invoke-virtual {v1, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/16 v3, 0x12

    .line 151
    invoke-direct {v0, v1, v3}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    if-nez v2, :cond_2

    .line 153
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->buildSetupCard(Landroid/widget/LinearLayout;)V

    .line 155
    :cond_2
    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Store;->rules(Landroid/content/Context;)Lbr/com/corridacerta/core/Analyzer$Rules;

    move-result-object v3

    .line 156
    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Store;->history(Landroid/content/Context;)Ljava/util/List;

    move-result-object v4

    .line 157
    const-string v15, "all"

    invoke-static {v4, v11, v15, v11}, Lbr/com/corridacerta/MainActivity;->filter(Ljava/util/List;ILjava/lang/String;I)Ljava/util/List;

    move-result-object v15

    .line 158
    const-string v6, "all"

    invoke-static {v4, v11, v6, v7}, Lbr/com/corridacerta/MainActivity;->filter(Ljava/util/List;ILjava/lang/String;I)Ljava/util/List;

    move-result-object v6

    .line 160
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v17

    const-wide/16 v11, 0x0

    const-wide/16 v20, 0x0

    const-wide/16 v22, 0x0

    const-wide/16 v24, 0x0

    :goto_2
    invoke-interface/range {v17 .. v17}, Ljava/util/Iterator;->hasNext()Z

    move-result v26

    if-eqz v26, :cond_3

    invoke-interface/range {v17 .. v17}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v26

    move-object/from16 v9, v26

    check-cast v9, Lbr/com/corridacerta/core/Offer;

    move-object/from16 v27, v15

    .line 161
    iget-wide v14, v9, Lbr/com/corridacerta/core/Offer;->price:D

    add-double/2addr v11, v14

    .line 162
    invoke-virtual {v9}, Lbr/com/corridacerta/core/Offer;->totalKm()D

    move-result-wide v14

    add-double v22, v22, v14

    .line 163
    invoke-virtual {v9}, Lbr/com/corridacerta/core/Offer;->totalMin()D

    move-result-wide v14

    add-double v20, v20, v14

    .line 164
    invoke-static {v9, v3}, Lbr/com/corridacerta/core/Analyzer;->analyze(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Rules;)Lbr/com/corridacerta/core/Analyzer$Result;

    move-result-object v9

    iget-wide v14, v9, Lbr/com/corridacerta/core/Analyzer$Result;->profit:D

    add-double v24, v24, v14

    move-object/from16 v15, v27

    const v9, -0x756f66

    const/high16 v14, 0x3f800000    # 1.0f

    goto :goto_2

    :cond_3
    move-object/from16 v27, v15

    .line 168
    new-instance v9, Landroid/widget/LinearLayout;

    invoke-direct {v9, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 169
    invoke-virtual {v9, v7}, Landroid/widget/LinearLayout;->setOrientation(I)V

    .line 170
    new-instance v14, Landroid/graphics/drawable/GradientDrawable;

    sget-object v15, Landroid/graphics/drawable/GradientDrawable$Orientation;->TL_BR:Landroid/graphics/drawable/GradientDrawable$Orientation;

    const v5, -0xedcadc

    const v10, -0xeae8e5

    filled-new-array {v5, v10}, [I

    move-result-object v5

    invoke-direct {v14, v15, v5}, Landroid/graphics/drawable/GradientDrawable;-><init>(Landroid/graphics/drawable/GradientDrawable$Orientation;[I)V

    const/high16 v5, 0x41c00000    # 24.0f

    .line 171
    invoke-direct {v0, v5}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v5

    int-to-float v5, v5

    invoke-virtual {v14, v5}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V

    .line 172
    invoke-virtual {v9, v14}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/high16 v5, 0x41a00000    # 20.0f

    .line 173
    invoke-direct {v0, v5}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v10

    invoke-direct {v0, v5}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v14

    invoke-direct {v0, v5}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v15

    const/high16 v5, 0x41900000    # 18.0f

    invoke-direct {v0, v5}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v5

    invoke-virtual {v9, v10, v14, v15, v5}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    const v5, -0x483b44

    .line 174
    iget-object v10, v0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const-string v14, "Ofertas aceitas (estimativa)"

    invoke-direct {v0, v14, v8, v5, v10}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v5

    invoke-virtual {v9, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 175
    new-instance v5, Ljava/lang/StringBuilder;

    const-string v10, "R$ "

    invoke-direct {v5, v10}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-static {v11, v12}, Lbr/com/corridacerta/core/Analyzer;->money(D)Ljava/lang/String;

    move-result-object v14

    invoke-virtual {v5, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    const/high16 v14, 0x42200000    # 40.0f

    iget-object v15, v0, Lbr/com/corridacerta/MainActivity;->heavy:Landroid/graphics/Typeface;

    invoke-direct {v0, v5, v14, v13, v15}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v5

    invoke-virtual {v9, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 176
    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    invoke-interface {v6}, Ljava/util/List;->size()I

    move-result v14

    invoke-virtual {v5, v14}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-interface {v6}, Ljava/util/List;->size()I

    move-result v14

    if-ne v14, v7, :cond_4

    const-string v14, " corrida aceita"

    goto :goto_3

    :cond_4
    const-string v14, " corridas aceitas"

    :goto_3
    invoke-virtual {v5, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    const-string v14, "  \u00b7  "

    invoke-virtual {v5, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    .line 177
    invoke-interface/range {v27 .. v27}, Ljava/util/List;->size()I

    move-result v14

    invoke-virtual {v5, v14}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-interface/range {v27 .. v27}, Ljava/util/List;->size()I

    move-result v14

    if-ne v14, v7, :cond_5

    const-string v14, " oferta lida"

    goto :goto_4

    :cond_5
    const-string v14, " ofertas lidas"

    :goto_4
    invoke-virtual {v5, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    const v14, -0x483b44

    const/4 v15, 0x0

    .line 176
    invoke-direct {v0, v5, v8, v14, v15}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v5

    invoke-virtual {v9, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/16 v5, 0x10

    .line 178
    invoke-direct {v0, v9, v5}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    .line 179
    new-instance v5, Landroid/widget/LinearLayout;

    invoke-direct {v5, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const-wide/16 v14, 0x0

    cmpl-double v28, v20, v14

    .line 180
    const-string v14, "\u2013"

    if-lez v28, :cond_6

    new-instance v15, Ljava/lang/StringBuilder;

    invoke-direct {v15, v10}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-wide/high16 v28, 0x404e000000000000L    # 60.0

    div-double v20, v20, v28

    div-double v7, v11, v20

    const/4 v13, 0x0

    invoke-static {v7, v8, v13}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v7

    invoke-virtual {v15, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v7

    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v7

    goto :goto_5

    :cond_6
    move-object v7, v14

    :goto_5
    const-string v8, "por hora"

    const v13, -0xb0a09

    invoke-direct {v0, v7, v8, v13}, Lbr/com/corridacerta/MainActivity;->kpi(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v7

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v8

    invoke-virtual {v5, v7, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const-wide/16 v7, 0x0

    cmpl-double v13, v22, v7

    const/4 v7, 0x2

    if-lez v13, :cond_7

    .line 181
    new-instance v8, Ljava/lang/StringBuilder;

    invoke-direct {v8, v10}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    move-object v15, v14

    div-double v13, v11, v22

    invoke-static {v13, v14, v7}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v13

    invoke-virtual {v8, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v8

    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v8

    goto :goto_6

    :cond_7
    move-object v15, v14

    move-object v8, v15

    :goto_6
    const-string v13, "por km"

    const v14, -0xb0a09

    invoke-direct {v0, v8, v13, v14}, Lbr/com/corridacerta/MainActivity;->kpi(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v8

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v13

    invoke-virtual {v5, v8, v13}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 182
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    move-result v8

    if-eqz v8, :cond_8

    move-object v8, v15

    goto :goto_7

    :cond_8
    new-instance v8, Ljava/lang/StringBuilder;

    invoke-direct {v8, v10}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-static/range {v24 .. v25}, Lbr/com/corridacerta/core/Analyzer;->money(D)Ljava/lang/String;

    move-result-object v13

    invoke-virtual {v8, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v8

    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v8

    :goto_7
    const-string v13, "lucro"

    const v14, -0xdd3aa2

    invoke-direct {v0, v8, v13, v14}, Lbr/com/corridacerta/MainActivity;->kpi(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v8

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v13

    invoke-virtual {v5, v8, v13}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 183
    invoke-virtual {v9, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 184
    new-instance v5, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v8, -0x2

    const/4 v13, -0x1

    invoke-direct {v5, v13, v8}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/high16 v8, 0x41600000    # 14.0f

    .line 185
    invoke-direct {v0, v8}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v8

    iput v8, v5, Landroid/widget/LinearLayout$LayoutParams;->bottomMargin:I

    .line 186
    invoke-virtual {v1, v9, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 189
    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v5

    const-string v8, "dailyGoal"

    const/16 v9, 0x190

    invoke-interface {v5, v8, v9}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v5

    const/high16 v7, 0x41700000    # 15.0f

    if-lez v5, :cond_d

    .line 191
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v8

    .line 192
    new-instance v13, Landroid/widget/LinearLayout;

    invoke-direct {v13, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/16 v14, 0x10

    .line 193
    invoke-virtual {v13, v14}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 194
    const-string v14, "Meta do dia"

    iget-object v9, v0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const v1, -0xb0a09

    invoke-direct {v0, v14, v7, v1, v9}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v9

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v13, v9, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 195
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1, v10}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const/4 v9, 0x0

    invoke-static {v11, v12, v9}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v14

    invoke-virtual {v1, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v9, " / "

    invoke-virtual {v1, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    move-object v14, v8

    int-to-double v7, v5

    cmpl-double v5, v11, v7

    move-object/from16 v31, v14

    if-ltz v5, :cond_9

    const v9, -0xdd3aa2

    goto :goto_8

    :cond_9
    const v9, -0xb0a09

    :goto_8
    iget-object v14, v0, Lbr/com/corridacerta/MainActivity;->heavy:Landroid/graphics/Typeface;

    move-object/from16 v32, v15

    const/high16 v15, 0x41700000    # 15.0f

    invoke-direct {v0, v1, v15, v9, v14}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v13, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    move-object/from16 v1, v31

    .line 196
    invoke-virtual {v1, v13}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/16 v13, 0xa

    .line 197
    invoke-direct {v0, v1, v13}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    .line 198
    new-instance v13, Landroid/widget/LinearLayout;

    invoke-direct {v13, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const v14, -0xe1deda

    const/4 v15, 0x6

    .line 199
    invoke-direct {v0, v14, v15}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v14

    invoke-virtual {v13, v14}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const-wide/high16 v14, 0x3ff0000000000000L    # 1.0

    move-object/from16 v30, v10

    div-double v9, v11, v7

    .line 200
    invoke-static {v14, v15, v9, v10}, Ljava/lang/Math;->min(DD)D

    move-result-wide v9

    double-to-float v9, v9

    const/4 v10, 0x0

    cmpl-float v10, v9, v10

    if-lez v10, :cond_b

    .line 202
    new-instance v10, Landroid/view/View;

    invoke-direct {v10, v0}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    if-ltz v5, :cond_a

    const v14, -0xdd3aa2

    goto :goto_9

    :cond_a
    const v14, -0x533eb

    :goto_9
    const/4 v15, 0x6

    .line 203
    invoke-direct {v0, v14, v15}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v14

    invoke-virtual {v10, v14}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 204
    new-instance v14, Landroid/widget/LinearLayout$LayoutParams;

    move-object/from16 v33, v4

    const/4 v4, 0x0

    const/4 v15, -0x1

    invoke-direct {v14, v4, v15, v9}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v13, v10, v14}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    goto :goto_a

    :cond_b
    move-object/from16 v33, v4

    const/4 v4, 0x0

    const/4 v15, -0x1

    .line 206
    :goto_a
    new-instance v10, Landroid/view/View;

    invoke-direct {v10, v0}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    new-instance v14, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v18, 0x3f800000    # 1.0f

    sub-float v9, v18, v9

    invoke-direct {v14, v4, v15, v9}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v13, v10, v14}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 207
    new-instance v4, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v9, 0x41400000    # 12.0f

    invoke-direct {v0, v9}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v10

    invoke-direct {v4, v15, v10}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v1, v13, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const/16 v4, 0x8

    .line 208
    invoke-direct {v0, v1, v4}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    if-ltz v5, :cond_c

    .line 209
    const-string v4, "Meta batida! O que vier agora \u00e9 extra."

    goto :goto_b

    .line 210
    :cond_c
    new-instance v4, Ljava/lang/StringBuilder;

    const-string v5, "Faltam R$ "

    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    sub-double/2addr v7, v11

    const/4 v5, 0x0

    invoke-static {v7, v8, v5}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v7

    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    const-string v5, " para a meta de hoje"

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    :goto_b
    const/high16 v5, 0x41400000    # 12.0f

    const v7, -0x756f66

    const/4 v8, 0x0

    .line 209
    invoke-direct {v0, v4, v5, v7, v8}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v4

    invoke-virtual {v1, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    goto :goto_c

    :cond_d
    move-object/from16 v33, v4

    move-object/from16 v30, v10

    move-object/from16 v32, v15

    :goto_c
    move-object/from16 v1, v27

    .line 214
    invoke-static {v1, v3}, Lbr/com/corridacerta/core/Insights;->total(Ljava/util/List;Lbr/com/corridacerta/core/Analyzer$Rules;)Lbr/com/corridacerta/core/Insights$Bucket;

    move-result-object v1

    .line 215
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v4

    .line 216
    const-string v5, "Qualidade das ofertas de hoje"

    invoke-direct {v0, v5}, Lbr/com/corridacerta/MainActivity;->cardTitle(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v5

    invoke-virtual {v4, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 217
    iget v5, v1, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    if-nez v5, :cond_f

    if-eqz v2, :cond_e

    .line 218
    const-string v1, "Nenhuma oferta ainda. Abra o Uber ou a 99 e fique online: cada oferta que tocar entra aqui."

    goto :goto_d

    .line 219
    :cond_e
    const-string v1, "Ative a leitura de tela para come\u00e7ar a contar."

    :goto_d
    const/high16 v2, 0x41500000    # 13.0f

    const v5, -0x756f66

    const/4 v7, 0x0

    .line 218
    invoke-direct {v0, v1, v2, v5, v7}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v4, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const v5, -0x10bbbc

    const v7, -0x533eb

    goto/16 :goto_e

    .line 221
    :cond_f
    iget v2, v1, Lbr/com/corridacerta/core/Insights$Bucket;->green:I

    iget v5, v1, Lbr/com/corridacerta/core/Insights$Bucket;->yellow:I

    iget v7, v1, Lbr/com/corridacerta/core/Insights$Bucket;->red:I

    invoke-direct {v0, v2, v5, v7}, Lbr/com/corridacerta/MainActivity;->verdictBar(III)Landroid/view/View;

    move-result-object v2

    invoke-virtual {v4, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/16 v2, 0xa

    .line 222
    invoke-direct {v0, v4, v2}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    .line 223
    new-instance v2, Landroid/widget/LinearLayout;

    invoke-direct {v2, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 224
    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    iget v7, v1, Lbr/com/corridacerta/core/Insights$Bucket;->green:I

    invoke-virtual {v5, v7}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v5

    const-string v7, " boas"

    invoke-virtual {v5, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    const v7, -0xdd3aa2

    invoke-direct {v0, v7, v5}, Lbr/com/corridacerta/MainActivity;->legend(ILjava/lang/String;)Landroid/view/View;

    move-result-object v5

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v7

    invoke-virtual {v2, v5, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 225
    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    iget v7, v1, Lbr/com/corridacerta/core/Insights$Bucket;->yellow:I

    invoke-virtual {v5, v7}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v5

    const-string v7, " m\u00e9dias"

    invoke-virtual {v5, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    const v7, -0x533eb

    invoke-direct {v0, v7, v5}, Lbr/com/corridacerta/MainActivity;->legend(ILjava/lang/String;)Landroid/view/View;

    move-result-object v5

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v8

    invoke-virtual {v2, v5, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 226
    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    iget v1, v1, Lbr/com/corridacerta/core/Insights$Bucket;->red:I

    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v5, " ruins"

    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    const v5, -0x10bbbc

    invoke-direct {v0, v5, v1}, Lbr/com/corridacerta/MainActivity;->legend(ILjava/lang/String;)Landroid/view/View;

    move-result-object v1

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v8

    invoke-virtual {v2, v1, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 227
    invoke-virtual {v4, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 231
    :goto_e
    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v1

    const-string v2, "franchiseKm"

    const/16 v4, 0x5dc

    invoke-interface {v1, v2, v4}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v1

    const/4 v2, 0x7

    if-lez v1, :cond_18

    .line 233
    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Store;->weekKm(Landroid/content/Context;)D

    move-result-wide v10

    .line 235
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v4

    const-wide/16 v14, 0x0

    :goto_f
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v6

    if-eqz v6, :cond_10

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Lbr/com/corridacerta/core/Offer;

    invoke-virtual {v6}, Lbr/com/corridacerta/core/Offer;->totalKm()D

    move-result-wide v8

    add-double/2addr v14, v8

    goto :goto_f

    :cond_10
    const-wide v8, 0x3ff2666666666666L    # 1.15

    mul-double/2addr v14, v8

    .line 237
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v4

    invoke-virtual {v4, v2}, Ljava/util/Calendar;->get(I)I

    move-result v4

    add-int/lit8 v4, v4, 0x5

    rem-int/2addr v4, v2

    rsub-int/lit8 v4, v4, 0x7

    sub-double v8, v10, v14

    int-to-double v12, v1

    sub-double v8, v12, v8

    int-to-double v5, v4

    div-double/2addr v8, v5

    const-wide/16 v4, 0x0

    .line 240
    invoke-static {v4, v5, v8, v9}, Ljava/lang/Math;->max(DD)D

    move-result-wide v4

    cmpl-double v6, v10, v12

    if-ltz v6, :cond_11

    const/4 v6, 0x1

    goto :goto_10

    :cond_11
    const/4 v6, 0x0

    .line 242
    :goto_10
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v8

    .line 243
    new-instance v9, Landroid/widget/LinearLayout;

    invoke-direct {v9, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/16 v7, 0x10

    .line 244
    invoke-virtual {v9, v7}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 245
    const-string v7, "Km da semana (franquia)"

    iget-object v2, v0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    move-object/from16 v27, v3

    move-object/from16 v19, v9

    const v3, -0xb0a09

    const/high16 v9, 0x41700000    # 15.0f

    invoke-direct {v0, v7, v9, v3, v2}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v2

    move-object/from16 v3, v19

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v7

    invoke-virtual {v3, v2, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 246
    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const/4 v7, 0x0

    invoke-static {v10, v11, v7}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v9

    invoke-virtual {v2, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v7, " / "

    invoke-virtual {v2, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, " km"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    if-eqz v6, :cond_12

    const v2, -0x10bbbc

    goto :goto_11

    :cond_12
    const v2, -0xb0a09

    :goto_11
    iget-object v7, v0, Lbr/com/corridacerta/MainActivity;->heavy:Landroid/graphics/Typeface;

    const/high16 v9, 0x41700000    # 15.0f

    invoke-direct {v0, v1, v9, v2, v7}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v3, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 247
    invoke-virtual {v8, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/16 v1, 0xa

    .line 248
    invoke-direct {v0, v8, v1}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    .line 249
    new-instance v1, Landroid/widget/LinearLayout;

    invoke-direct {v1, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const v2, -0xe1deda

    const/4 v3, 0x6

    .line 250
    invoke-direct {v0, v2, v3}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v2

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const-wide/high16 v2, 0x3ff0000000000000L    # 1.0

    div-double v12, v10, v12

    .line 251
    invoke-static {v2, v3, v12, v13}, Ljava/lang/Math;->min(DD)D

    move-result-wide v2

    double-to-float v2, v2

    const/4 v3, 0x0

    cmpl-float v3, v2, v3

    if-lez v3, :cond_15

    .line 253
    new-instance v3, Landroid/view/View;

    invoke-direct {v3, v0}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    if-eqz v6, :cond_13

    const v7, -0x10bbbc

    :goto_12
    const/4 v12, 0x6

    goto :goto_13

    :cond_13
    const v7, 0x3f59999a    # 0.85f

    cmpl-float v7, v2, v7

    if-lez v7, :cond_14

    const v7, -0x533eb

    goto :goto_12

    :cond_14
    const v7, -0xdd3aa2

    goto :goto_12

    .line 254
    :goto_13
    invoke-direct {v0, v7, v12}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v7

    invoke-virtual {v3, v7}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 255
    new-instance v7, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v12, -0x1

    const/4 v13, 0x0

    invoke-direct {v7, v13, v12, v2}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v1, v3, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    goto :goto_14

    :cond_15
    const/4 v12, -0x1

    const/4 v13, 0x0

    .line 257
    :goto_14
    new-instance v3, Landroid/view/View;

    invoke-direct {v3, v0}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    new-instance v7, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v18, 0x3f800000    # 1.0f

    sub-float v2, v18, v2

    invoke-direct {v7, v13, v12, v2}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v1, v3, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 258
    new-instance v2, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v3, 0x41400000    # 12.0f

    invoke-direct {v0, v3}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v7

    invoke-direct {v2, v12, v7}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v8, v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const/16 v1, 0x8

    .line 259
    invoke-direct {v0, v8, v1}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    if-eqz v6, :cond_16

    .line 261
    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "Passou da franquia: cada km agora custa mais R$ "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v2

    const-string v3, "excessPerKm"

    const/high16 v4, 0x3f400000    # 0.75f

    invoke-interface {v2, v3, v4}, Landroid/content/SharedPreferences;->getFloat(Ljava/lang/String;F)F

    move-result v2

    float-to-double v2, v2

    const/4 v4, 0x2

    invoke-static {v2, v3, v4}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, ". S\u00f3 aceite corridas muito boas."

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    goto :goto_15

    .line 262
    :cond_16
    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "Hoje: "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const/4 v2, 0x0

    invoke-static {v14, v15, v2}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v3, " km de "

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-static {v4, v5, v2}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, " km do dia  \u00b7  renova na segunda"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    :goto_15
    const/high16 v2, 0x41400000    # 12.0f

    const/4 v3, 0x0

    if-eqz v6, :cond_17

    const v6, -0x10bbbc

    goto :goto_16

    :cond_17
    const v6, -0x756f66

    .line 260
    :goto_16
    invoke-direct {v0, v1, v2, v6, v3}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v8, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/high16 v1, 0x41300000    # 11.0f

    const v4, -0xa39d94

    .line 264
    const-string v5, "Estimativa pelas corridas aceitas + 15%. Confira no painel do carro."

    invoke-direct {v0, v5, v1, v4, v3}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v8, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 265
    const-string v1, "Corrigir pelo painel do carro"

    iget-object v3, v0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const v4, -0xdd3aa2

    invoke-direct {v0, v1, v2, v4, v3}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    const/high16 v2, 0x41200000    # 10.0f

    .line 266
    invoke-direct {v0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    const/4 v3, 0x0

    invoke-virtual {v1, v3, v2, v3, v3}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 267
    new-instance v2, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda2;

    invoke-direct {v2, v0, v10, v11}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda2;-><init>(Lbr/com/corridacerta/MainActivity;D)V

    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 268
    invoke-virtual {v8, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    goto :goto_17

    :cond_18
    move-object/from16 v27, v3

    const/4 v3, 0x0

    .line 272
    :goto_17
    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v1

    const-string v2, "weeklyGoal"

    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v1

    if-lez v1, :cond_20

    .line 274
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v2

    const/4 v4, 0x2

    .line 275
    invoke-virtual {v2, v4}, Ljava/util/Calendar;->setFirstDayOfWeek(I)V

    const/16 v5, 0xb

    .line 276
    invoke-virtual {v2, v5, v3}, Ljava/util/Calendar;->set(II)V

    const/16 v5, 0xc

    .line 277
    invoke-virtual {v2, v5, v3}, Ljava/util/Calendar;->set(II)V

    const/16 v5, 0xd

    .line 278
    invoke-virtual {v2, v5, v3}, Ljava/util/Calendar;->set(II)V

    const/16 v5, 0xe

    .line 279
    invoke-virtual {v2, v5, v3}, Ljava/util/Calendar;->set(II)V

    const/4 v3, 0x7

    .line 280
    :goto_18
    invoke-virtual {v2, v3}, Ljava/util/Calendar;->get(I)I

    move-result v5

    if-eq v5, v4, :cond_19

    const/4 v3, 0x5

    const/4 v4, -0x1

    invoke-virtual {v2, v3, v4}, Ljava/util/Calendar;->add(II)V

    const/4 v3, 0x7

    const/4 v4, 0x2

    goto :goto_18

    .line 282
    :cond_19
    invoke-interface/range {v33 .. v33}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v3

    const/4 v4, 0x0

    :cond_1a
    :goto_19
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    move-result v5

    if-eqz v5, :cond_1b

    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Lbr/com/corridacerta/core/Offer;

    iget-boolean v6, v5, Lbr/com/corridacerta/core/Offer;->accepted:Z

    if-eqz v6, :cond_1a

    const-string v6, "uber"

    iget-object v7, v5, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;

    invoke-virtual {v6, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v6

    if-eqz v6, :cond_1a

    iget-wide v5, v5, Lbr/com/corridacerta/core/Offer;->id:J

    invoke-virtual {v2}, Ljava/util/Calendar;->getTimeInMillis()J

    move-result-wide v7

    cmp-long v5, v5, v7

    if-ltz v5, :cond_1a

    add-int/lit8 v4, v4, 0x1

    goto :goto_19

    .line 283
    :cond_1b
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v2

    const/4 v3, 0x7

    invoke-virtual {v2, v3}, Ljava/util/Calendar;->get(I)I

    move-result v2

    add-int/lit8 v2, v2, 0x5

    rem-int/2addr v2, v3

    const/4 v3, 0x1

    add-int/2addr v2, v3

    rsub-int/lit8 v2, v2, 0x8

    .line 284
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v3

    .line 285
    new-instance v5, Landroid/widget/LinearLayout;

    invoke-direct {v5, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/16 v6, 0x10

    .line 286
    invoke-virtual {v5, v6}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 287
    const-string v6, "Meta da semana \u00b7 Uber"

    iget-object v7, v0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const/high16 v8, 0x41700000    # 15.0f

    const v10, -0xb0a09

    invoke-direct {v0, v6, v8, v10, v7}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v6

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v7

    invoke-virtual {v5, v6, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 288
    new-instance v6, Ljava/lang/StringBuilder;

    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v6

    const-string v7, " / "

    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v6

    invoke-virtual {v6, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v6

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v6

    if-lt v4, v1, :cond_1c

    const v13, -0xdd3aa2

    goto :goto_1a

    :cond_1c
    move v13, v10

    :goto_1a
    iget-object v7, v0, Lbr/com/corridacerta/MainActivity;->heavy:Landroid/graphics/Typeface;

    const/high16 v8, 0x41700000    # 15.0f

    invoke-direct {v0, v6, v8, v13, v7}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v6

    invoke-virtual {v5, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 289
    invoke-virtual {v3, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/16 v5, 0xa

    .line 290
    invoke-direct {v0, v3, v5}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    .line 291
    new-instance v5, Landroid/widget/LinearLayout;

    invoke-direct {v5, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const v6, -0xe1deda

    const/4 v7, 0x6

    .line 292
    invoke-direct {v0, v6, v7}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v6

    invoke-virtual {v5, v6}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    int-to-float v6, v4

    int-to-float v7, v1

    div-float/2addr v6, v7

    const/high16 v7, 0x3f800000    # 1.0f

    .line 293
    invoke-static {v7, v6}, Ljava/lang/Math;->min(FF)F

    move-result v6

    const/4 v7, 0x0

    cmpl-float v7, v6, v7

    if-lez v7, :cond_1e

    .line 295
    new-instance v7, Landroid/view/View;

    invoke-direct {v7, v0}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    if-lt v4, v1, :cond_1d

    const v8, -0xdd3aa2

    goto :goto_1b

    :cond_1d
    const v8, -0x533eb

    :goto_1b
    const/4 v9, 0x6

    .line 296
    invoke-direct {v0, v8, v9}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v8

    invoke-virtual {v7, v8}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 297
    new-instance v8, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v9, -0x1

    const/4 v10, 0x0

    invoke-direct {v8, v10, v9, v6}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v5, v7, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    goto :goto_1c

    :cond_1e
    const/4 v9, -0x1

    const/4 v10, 0x0

    .line 299
    :goto_1c
    new-instance v7, Landroid/view/View;

    invoke-direct {v7, v0}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    new-instance v8, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v11, 0x3f800000    # 1.0f

    sub-float v14, v11, v6

    invoke-direct {v8, v10, v9, v14}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v5, v7, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 300
    new-instance v6, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v7, 0x41400000    # 12.0f

    invoke-direct {v0, v7}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v8

    invoke-direct {v6, v9, v8}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v3, v5, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const/16 v5, 0x8

    .line 301
    invoke-direct {v0, v3, v5}, Lbr/com/corridacerta/MainActivity;->space(Landroid/widget/LinearLayout;I)V

    sub-int/2addr v1, v4

    .line 302
    invoke-static {v10, v1}, Ljava/lang/Math;->max(II)I

    move-result v1

    if-nez v1, :cond_1f

    .line 303
    const-string v1, "Meta batida! Desconto garantido nesta semana."

    goto :goto_1d

    .line 304
    :cond_1f
    new-instance v4, Ljava/lang/StringBuilder;

    const-string v5, "Faltam "

    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v4

    const-string v5, " corridas \u00b7 uns "

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    int-to-double v5, v1

    int-to-double v1, v2

    div-double/2addr v5, v1

    invoke-static {v5, v6}, Ljava/lang/Math;->ceil(D)D

    move-result-wide v1

    double-to-int v1, v1

    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, " por dia at\u00e9 domingo"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    :goto_1d
    const/high16 v2, 0x41400000    # 12.0f

    const v4, -0x756f66

    const/4 v5, 0x0

    .line 303
    invoke-direct {v0, v1, v2, v4, v5}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v3, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 309
    :cond_20
    const-string v1, "all"

    move-object/from16 v2, v33

    const/4 v3, 0x2

    const/4 v4, 0x0

    invoke-static {v2, v3, v1, v4}, Lbr/com/corridacerta/MainActivity;->filter(Ljava/util/List;ILjava/lang/String;I)Ljava/util/List;

    move-result-object v1

    move-object/from16 v2, v27

    .line 310
    invoke-static {v1, v2}, Lbr/com/corridacerta/core/Insights;->byHour(Ljava/util/List;Lbr/com/corridacerta/core/Analyzer$Rules;)[Lbr/com/corridacerta/core/Insights$Bucket;

    move-result-object v1

    .line 311
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v3

    const/16 v4, 0xb

    invoke-virtual {v3, v4}, Ljava/util/Calendar;->get(I)I

    move-result v3

    .line 312
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v4

    .line 313
    const-string v5, "Seu hor\u00e1rio"

    invoke-direct {v0, v5}, Lbr/com/corridacerta/MainActivity;->cardTitle(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v5

    invoke-virtual {v4, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 314
    aget-object v5, v1, v3

    .line 315
    new-instance v6, Landroid/widget/LinearLayout;

    invoke-direct {v6, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/16 v7, 0x10

    .line 316
    invoke-virtual {v6, v7}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 317
    new-instance v7, Landroid/widget/LinearLayout;

    invoke-direct {v7, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v8, 0x1

    .line 318
    invoke-virtual {v7, v8}, Landroid/widget/LinearLayout;->setOrientation(I)V

    .line 319
    new-instance v8, Ljava/lang/StringBuilder;

    const-string v9, "Agora \u00b7 "

    invoke-direct {v8, v9}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v8, "h"

    invoke-virtual {v3, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    const/high16 v8, 0x41400000    # 12.0f

    const v9, -0x756f66

    const/4 v10, 0x0

    invoke-direct {v0, v3, v8, v9, v10}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v3

    invoke-virtual {v7, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 320
    invoke-virtual {v5}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v11

    iget-wide v13, v2, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    iget-wide v2, v2, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    move-wide v15, v2

    invoke-static/range {v11 .. v16}, Lbr/com/corridacerta/core/Analyzer;->level(DDD)I

    move-result v2

    .line 321
    iget v3, v5, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    const/4 v8, 0x3

    if-lt v3, v8, :cond_21

    new-instance v3, Ljava/lang/StringBuilder;

    move-object/from16 v8, v30

    invoke-direct {v3, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v5}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v9

    const/4 v11, 0x2

    invoke-static {v9, v10, v11}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v9

    invoke-virtual {v3, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v9, "/km"

    invoke-virtual {v3, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    goto :goto_1e

    :cond_21
    move-object/from16 v8, v30

    const-string v3, "Poucos dados"

    .line 322
    :goto_1e
    iget v9, v5, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    const/4 v10, 0x3

    if-lt v9, v10, :cond_22

    invoke-static {v2}, Lbr/com/corridacerta/Overlay;->color(I)I

    move-result v2

    goto :goto_1f

    :cond_22
    const v2, -0x756f66

    :goto_1f
    iget-object v9, v0, Lbr/com/corridacerta/MainActivity;->heavy:Landroid/graphics/Typeface;

    const/high16 v10, 0x41a00000    # 20.0f

    .line 321
    invoke-direct {v0, v3, v10, v2, v9}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v2

    invoke-virtual {v7, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 323
    iget v2, v5, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    const/4 v3, 0x3

    if-lt v2, v3, :cond_23

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "m\u00e9dia de "

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget v3, v5, Lbr/com/corridacerta/core/Insights$Bucket;->n:I

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, " ofertas nesse hor\u00e1rio"

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    goto :goto_20

    :cond_23
    const-string v2, "precisa de 3+ ofertas nesse hor\u00e1rio"

    :goto_20
    const/high16 v3, 0x41300000    # 11.0f

    const v5, -0xa39d94

    const/4 v9, 0x0

    invoke-direct {v0, v2, v3, v5, v9}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v2

    invoke-virtual {v7, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 324
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v2

    invoke-virtual {v6, v7, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const/4 v2, 0x3

    const/4 v3, 0x1

    .line 325
    invoke-static {v1, v2, v3}, Lbr/com/corridacerta/core/Insights;->bestWindows([Lbr/com/corridacerta/core/Insights$Bucket;II)Ljava/util/List;

    move-result-object v1

    .line 326
    new-instance v2, Landroid/widget/LinearLayout;

    invoke-direct {v2, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 327
    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->setOrientation(I)V

    .line 328
    const-string v3, "Melhor faixa"

    const/high16 v5, 0x41400000    # 12.0f

    const v7, -0x756f66

    invoke-direct {v0, v3, v5, v7, v9}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 329
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    move-result v3

    if-eqz v3, :cond_24

    .line 330
    iget-object v1, v0, Lbr/com/corridacerta/MainActivity;->heavy:Landroid/graphics/Typeface;

    move-object/from16 v3, v32

    const/high16 v5, 0x41a00000    # 20.0f

    invoke-direct {v0, v3, v5, v7, v1}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/high16 v1, 0x41300000    # 11.0f

    const v3, -0xa39d94

    .line 331
    const-string v5, "aparece depois de alguns dias"

    invoke-direct {v0, v5, v1, v3, v9}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    goto :goto_21

    :cond_24
    const/4 v3, 0x0

    .line 333
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Lbr/com/corridacerta/core/Insights$Window;

    .line 334
    invoke-virtual {v1}, Lbr/com/corridacerta/core/Insights$Window;->label()Ljava/lang/String;

    move-result-object v3

    iget-object v5, v0, Lbr/com/corridacerta/MainActivity;->heavy:Landroid/graphics/Typeface;

    const/high16 v7, 0x41a00000    # 20.0f

    const v9, -0xdd3aa2

    invoke-direct {v0, v3, v7, v9, v5}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v3

    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 335
    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-object v1, v1, Lbr/com/corridacerta/core/Insights$Window;->stats:Lbr/com/corridacerta/core/Insights$Bucket;

    invoke-virtual {v1}, Lbr/com/corridacerta/core/Insights$Bucket;->rsKm()D

    move-result-wide v7

    const/4 v1, 0x2

    invoke-static {v7, v8, v1}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v3, "/km em m\u00e9dia"

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    const/high16 v3, 0x41300000    # 11.0f

    const v5, -0xa39d94

    const/4 v7, 0x0

    invoke-direct {v0, v1, v3, v5, v7}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 337
    :goto_21
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v1

    invoke-virtual {v6, v2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 338
    invoke-virtual {v4, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 339
    const-string v1, "Ver an\u00e1lise completa  \u2192"

    iget-object v2, v0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const v3, -0xdd3aa2

    const/high16 v5, 0x41500000    # 13.0f

    invoke-direct {v0, v1, v5, v3, v2}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    const/high16 v2, 0x41600000    # 14.0f

    .line 340
    invoke-direct {v0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    const/4 v3, 0x0

    invoke-virtual {v1, v3, v2, v3, v3}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 341
    new-instance v2, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda3;

    invoke-direct {v2, v0}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda3;-><init>(Lbr/com/corridacerta/MainActivity;)V

    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 342
    invoke-virtual {v4, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 345
    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/MainActivity;->card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;

    move-result-object v1

    .line 346
    const-string v2, "Como funciona"

    invoke-direct {v0, v2}, Lbr/com/corridacerta/MainActivity;->cardTitle(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v2

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 347
    const-string v2, "1"

    const-string v3, "Deixe o Corrida Certa ativo e abra o Uber, a 99, o inDrive ou o Rota 77 normalmente."

    invoke-direct {v0, v1, v2, v3}, Lbr/com/corridacerta/MainActivity;->howStep(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    .line 348
    const-string v2, "2"

    const-string v3, "Uma bolinha verde aparece no canto da tela: \u00e9 o sinal de que ele est\u00e1 vigiando."

    invoke-direct {v0, v1, v2, v3}, Lbr/com/corridacerta/MainActivity;->howStep(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    .line 349
    const-string v2, "3"

    const-string v3, "Quando tocar uma oferta, o cart\u00e3o aparece por cima com R$/km, R$/hora, nota e a cor: verde aceitar, amarelo analisar, vermelho recusar."

    invoke-direct {v0, v1, v2, v3}, Lbr/com/corridacerta/MainActivity;->howStep(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    .line 350
    const-string v2, "4"

    const-string v3, "Fora do momento da oferta n\u00e3o aparece nada. Ele s\u00f3 l\u00ea, nunca aceita nem recusa por voc\u00ea."

    invoke-direct {v0, v1, v2, v3}, Lbr/com/corridacerta/MainActivity;->howStep(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    .line 351
    const-string v2, "Ver um cart\u00e3o de exemplo"

    invoke-direct {v0, v2}, Lbr/com/corridacerta/MainActivity;->primaryButton(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v2

    .line 352
    new-instance v3, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda4;

    invoke-direct {v3, v0}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda4;-><init>(Lbr/com/corridacerta/MainActivity;)V

    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 356
    new-instance v3, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v4, 0x42480000    # 50.0f

    invoke-direct {v0, v4}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v4

    const/4 v5, -0x1

    invoke-direct {v3, v5, v4}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/high16 v4, 0x41600000    # 14.0f

    .line 357
    invoke-direct {v0, v4}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v4

    iput v4, v3, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    .line 358
    invoke-virtual {v1, v2, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-void
.end method

.method private static cap(Ljava/lang/String;)Ljava/lang/String;
    .locals 4

    .line 1047
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_0

    goto :goto_0

    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const/4 v1, 0x0

    const/4 v2, 0x1

    invoke-virtual {p0, v1, v2}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v1

    sget-object v3, Lbr/com/corridacerta/MainActivity;->BR:Ljava/util/Locale;

    invoke-virtual {v1, v3}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {p0, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    :goto_0
    return-object p0
.end method

.method private card(Landroid/widget/LinearLayout;)Landroid/widget/LinearLayout;
    .locals 5

    .line 1079
    new-instance v0, Landroid/widget/LinearLayout;

    invoke-direct {v0, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v1, 0x1

    .line 1080
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setOrientation(I)V

    const v1, -0xeae8e5

    const/16 v2, 0x14

    .line 1081
    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/high16 v1, 0x41900000    # 18.0f

    .line 1082
    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    const/high16 v3, 0x41800000    # 16.0f

    invoke-direct {p0, v3}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v3

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v4

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v1

    invoke-virtual {v0, v2, v3, v4, v1}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 1083
    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v2, -0x1

    const/4 v3, -0x2

    invoke-direct {v1, v2, v3}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/high16 v2, 0x41600000    # 14.0f

    .line 1084
    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    iput v2, v1, Landroid/widget/LinearLayout$LayoutParams;->bottomMargin:I

    .line 1085
    invoke-virtual {p1, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-object v0
.end method

.method private cardTitle(Ljava/lang/String;)Landroid/widget/TextView;
    .locals 3

    const v0, -0xb0a09

    .line 1090
    iget-object v1, p0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const/high16 v2, 0x41700000    # 15.0f

    invoke-direct {p0, p1, v2, v0, v1}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object p1

    const/high16 v0, 0x41200000    # 10.0f

    .line 1091
    invoke-direct {p0, v0}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v0

    const/4 v1, 0x0

    invoke-virtual {p1, v1, v1, v1, v0}, Landroid/widget/TextView;->setPadding(IIII)V

    return-object p1
.end method

.method private check(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Z)V
    .locals 3

    .line 1274
    new-instance v0, Landroid/widget/CheckBox;

    invoke-direct {v0, p0}, Landroid/widget/CheckBox;-><init>(Landroid/content/Context;)V

    .line 1275
    invoke-virtual {v0, p2}, Landroid/widget/CheckBox;->setText(Ljava/lang/CharSequence;)V

    const p2, -0x2c2823

    .line 1276
    invoke-virtual {v0, p2}, Landroid/widget/CheckBox;->setTextColor(I)V

    const/high16 p2, 0x41600000    # 14.0f

    .line 1277
    invoke-virtual {v0, p2}, Landroid/widget/CheckBox;->setTextSize(F)V

    .line 1278
    invoke-virtual {v0, p4}, Landroid/widget/CheckBox;->setChecked(Z)V

    const/high16 p2, 0x40800000    # 4.0f

    .line 1279
    invoke-direct {p0, p2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result p2

    const/high16 p4, 0x41000000    # 8.0f

    invoke-direct {p0, p4}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v1

    const/4 v2, 0x0

    invoke-direct {p0, p4}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result p4

    invoke-virtual {v0, p2, v1, v2, p4}, Landroid/widget/CheckBox;->setPadding(IIII)V

    .line 1280
    invoke-virtual {p1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 1281
    iget-object p1, p0, Lbr/com/corridacerta/MainActivity;->checks:Ljava/util/Map;

    invoke-interface {p1, p3, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    return-void
.end method

.method private chips([Ljava/lang/String;ILbr/com/corridacerta/MainActivity$IntCb;)Landroid/view/View;
    .locals 10

    .line 1183
    new-instance v0, Landroid/widget/HorizontalScrollView;

    invoke-direct {v0, p0}, Landroid/widget/HorizontalScrollView;-><init>(Landroid/content/Context;)V

    const/4 v1, 0x0

    .line 1184
    invoke-virtual {v0, v1}, Landroid/widget/HorizontalScrollView;->setHorizontalScrollBarEnabled(Z)V

    .line 1185
    new-instance v2, Landroid/widget/LinearLayout;

    invoke-direct {v2, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/high16 v3, 0x40800000    # 4.0f

    .line 1186
    invoke-direct {p0, v3}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v4

    invoke-direct {p0, v3}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v3

    invoke-virtual {v2, v1, v4, v1, v3}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    move v3, v1

    .line 1187
    :goto_0
    array-length v4, p1

    if-ge v3, v4, :cond_3

    if-ne v3, p2, :cond_0

    const/4 v4, 0x1

    goto :goto_1

    :cond_0
    move v4, v1

    .line 1190
    :goto_1
    aget-object v5, p1, v3

    if-eqz v4, :cond_1

    const/high16 v6, -0x1000000

    goto :goto_2

    :cond_1
    const v6, -0x36322d

    :goto_2
    iget-object v7, p0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const/high16 v8, 0x41500000    # 13.0f

    invoke-direct {p0, v5, v8, v6, v7}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v5

    if-eqz v4, :cond_2

    const v4, -0xb0a09

    goto :goto_3

    :cond_2
    const v4, -0xeae8e5

    :goto_3
    const/16 v6, 0x12

    .line 1191
    invoke-direct {p0, v4, v6}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v4

    invoke-virtual {v5, v4}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/high16 v4, 0x41800000    # 16.0f

    .line 1192
    invoke-direct {p0, v4}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v6

    const/high16 v7, 0x41000000    # 8.0f

    invoke-direct {p0, v7}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v8

    invoke-direct {p0, v4}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v4

    invoke-direct {p0, v7}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v9

    invoke-virtual {v5, v6, v8, v4, v9}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 1193
    new-instance v4, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda8;

    invoke-direct {v4, p3, v3}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda8;-><init>(Lbr/com/corridacerta/MainActivity$IntCb;I)V

    invoke-virtual {v5, v4}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 1194
    new-instance v4, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v6, -0x2

    invoke-direct {v4, v6, v6}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    .line 1195
    invoke-direct {p0, v7}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v6

    iput v6, v4, Landroid/widget/LinearLayout$LayoutParams;->rightMargin:I

    .line 1196
    invoke-virtual {v2, v5, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    add-int/lit8 v3, v3, 0x1

    goto :goto_0

    .line 1198
    :cond_3
    invoke-virtual {v0, v2}, Landroid/widget/HorizontalScrollView;->addView(Landroid/view/View;)V

    return-object v0
.end method

.method private dp(F)I
    .locals 1

    .line 1043
    invoke-virtual {p0}, Lbr/com/corridacerta/MainActivity;->getResources()Landroid/content/res/Resources;

    move-result-object v0

    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v0

    iget v0, v0, Landroid/util/DisplayMetrics;->density:F

    mul-float/2addr p1, v0

    invoke-static {p1}, Ljava/lang/Math;->round(F)I

    move-result p1

    return p1
.end method

.method private exportCsv()V
    .locals 5

    .line 775
    invoke-static {p0}, Lbr/com/corridacerta/Store;->history(Landroid/content/Context;)Ljava/util/List;

    move-result-object v0

    iget v1, p0, Lbr/com/corridacerta/MainActivity;->histPeriod:I

    iget-object v2, p0, Lbr/com/corridacerta/MainActivity;->platFilter:Ljava/lang/String;

    iget v3, p0, Lbr/com/corridacerta/MainActivity;->statusFilter:I

    invoke-static {v0, v1, v2, v3}, Lbr/com/corridacerta/MainActivity;->filter(Ljava/util/List;ILjava/lang/String;I)Ljava/util/List;

    move-result-object v0

    .line 776
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    move-result v1

    if-eqz v1, :cond_0

    const-string v0, "Nada para exportar neste filtro."

    invoke-direct {p0, v0}, Lbr/com/corridacerta/MainActivity;->toast(Ljava/lang/String;)V

    return-void

    .line 777
    :cond_0
    invoke-static {p0, v0}, Lbr/com/corridacerta/Store;->toCsv(Landroid/content/Context;Ljava/util/List;)Ljava/lang/String;

    move-result-object v0

    iput-object v0, p0, Lbr/com/corridacerta/MainActivity;->pendingCsv:Ljava/lang/String;

    .line 778
    new-instance v0, Landroid/content/Intent;

    const-string v1, "android.intent.action.CREATE_DOCUMENT"

    invoke-direct {v0, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 779
    const-string v1, "android.intent.category.OPENABLE"

    invoke-virtual {v0, v1}, Landroid/content/Intent;->addCategory(Ljava/lang/String;)Landroid/content/Intent;

    .line 780
    const-string v1, "text/csv"

    invoke-virtual {v0, v1}, Landroid/content/Intent;->setType(Ljava/lang/String;)Landroid/content/Intent;

    .line 781
    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "corridas-"

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    new-instance v2, Ljava/text/SimpleDateFormat;

    const-string v3, "yyyy-MM-dd"

    sget-object v4, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    invoke-direct {v2, v3, v4}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    new-instance v3, Ljava/util/Date;

    invoke-direct {v3}, Ljava/util/Date;-><init>()V

    invoke-virtual {v2, v3}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, ".csv"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    const-string v2, "android.intent.extra.TITLE"

    invoke-virtual {v0, v2, v1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    const/16 v1, 0x2a

    .line 782
    invoke-virtual {p0, v0, v1}, Lbr/com/corridacerta/MainActivity;->startActivityForResult(Landroid/content/Intent;I)V

    return-void
.end method

.method private field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;)V
    .locals 2

    const/16 v0, 0xe

    .line 1227
    invoke-direct {p0, p1, p2, v0}, Lbr/com/corridacerta/MainActivity;->label(Landroid/widget/LinearLayout;Ljava/lang/String;I)V

    .line 1228
    invoke-static {p4, p5}, Ljava/lang/Math;->rint(D)D

    move-result-wide v0

    cmpl-double p2, p4, v0

    if-nez p2, :cond_0

    const-string p2, "costPerKm"

    invoke-virtual {p3, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p2

    if-nez p2, :cond_0

    double-to-long p4, p4

    invoke-static {p4, p5}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    move-result-object p2

    goto :goto_0

    :cond_0
    const/4 p2, 0x2

    invoke-static {p4, p5, p2}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object p2

    .line 1229
    :goto_0
    invoke-direct {p0, p2}, Lbr/com/corridacerta/MainActivity;->numberInput(Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object p2

    .line 1230
    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    if-eqz p6, :cond_1

    const p4, -0xa39d94

    const/4 p5, 0x0

    const/high16 v0, 0x41300000    # 11.0f

    .line 1232
    invoke-direct {p0, p6, v0, p4, p5}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object p4

    const/high16 p5, 0x40000000    # 2.0f

    .line 1233
    invoke-direct {p0, p5}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result p5

    const/high16 p6, 0x40800000    # 4.0f

    invoke-direct {p0, p6}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result p6

    const/4 v0, 0x0

    invoke-virtual {p4, p5, p6, v0, v0}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 1234
    invoke-virtual {p1, p4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 1236
    :cond_1
    iget-object p1, p0, Lbr/com/corridacerta/MainActivity;->fields:Ljava/util/Map;

    invoke-interface {p1, p3, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    return-void
.end method

.method static filter(Ljava/util/List;ILjava/lang/String;I)Ljava/util/List;
    .locals 7
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/List<",
            "Lbr/com/corridacerta/core/Offer;",
            ">;I",
            "Ljava/lang/String;",
            "I)",
            "Ljava/util/List<",
            "Lbr/com/corridacerta/core/Offer;",
            ">;"
        }
    .end annotation

    .line 753
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v0

    const/16 v1, 0xb

    const/4 v2, 0x0

    .line 754
    invoke-virtual {v0, v1, v2}, Ljava/util/Calendar;->set(II)V

    const/16 v1, 0xc

    .line 755
    invoke-virtual {v0, v1, v2}, Ljava/util/Calendar;->set(II)V

    const/16 v1, 0xd

    .line 756
    invoke-virtual {v0, v1, v2}, Ljava/util/Calendar;->set(II)V

    const/16 v1, 0xe

    .line 757
    invoke-virtual {v0, v1, v2}, Ljava/util/Calendar;->set(II)V

    const/4 v1, 0x2

    const/4 v2, 0x1

    if-nez p1, :cond_0

    .line 759
    invoke-virtual {v0}, Ljava/util/Calendar;->getTimeInMillis()J

    move-result-wide v3

    goto :goto_0

    :cond_0
    const/4 v3, 0x5

    if-ne p1, v2, :cond_1

    const/4 p1, -0x6

    .line 760
    invoke-virtual {v0, v3, p1}, Ljava/util/Calendar;->add(II)V

    invoke-virtual {v0}, Ljava/util/Calendar;->getTimeInMillis()J

    move-result-wide v3

    goto :goto_0

    :cond_1
    if-ne p1, v1, :cond_2

    const/16 p1, -0x1d

    .line 761
    invoke-virtual {v0, v3, p1}, Ljava/util/Calendar;->add(II)V

    invoke-virtual {v0}, Ljava/util/Calendar;->getTimeInMillis()J

    move-result-wide v3

    goto :goto_0

    :cond_2
    const-wide/16 v3, 0x0

    .line 763
    :goto_0
    new-instance p1, Ljava/util/ArrayList;

    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 764
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p0

    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-eqz v0, :cond_7

    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lbr/com/corridacerta/core/Offer;

    .line 765
    iget-wide v5, v0, Lbr/com/corridacerta/core/Offer;->id:J

    cmp-long v5, v5, v3

    if-gez v5, :cond_3

    goto :goto_1

    .line 766
    :cond_3
    const-string v5, "all"

    invoke-virtual {v5, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v5

    if-nez v5, :cond_4

    iget-object v5, v0, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;

    invoke-virtual {p2, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v5

    if-nez v5, :cond_4

    goto :goto_1

    :cond_4
    if-ne p3, v2, :cond_5

    .line 767
    iget-boolean v5, v0, Lbr/com/corridacerta/core/Offer;->accepted:Z

    if-nez v5, :cond_5

    goto :goto_1

    :cond_5
    if-ne p3, v1, :cond_6

    .line 768
    iget-boolean v5, v0, Lbr/com/corridacerta/core/Offer;->accepted:Z

    if-eqz v5, :cond_6

    goto :goto_1

    .line 769
    :cond_6
    invoke-interface {p1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_1

    :cond_7
    return-object p1
.end method

.method private howStep(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V
    .locals 6

    .line 410
    new-instance v0, Landroid/widget/LinearLayout;

    invoke-direct {v0, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/high16 v1, 0x40c00000    # 6.0f

    .line 411
    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v1

    const/4 v3, 0x0

    invoke-virtual {v0, v3, v2, v3, v1}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    const v1, -0xdd3aa2

    .line 412
    iget-object v2, p0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const/high16 v4, 0x41400000    # 12.0f

    invoke-direct {p0, p2, v4, v1, v2}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object p2

    const/16 v1, 0x11

    .line 413
    invoke-virtual {p2, v1}, Landroid/widget/TextView;->setGravity(I)V

    const v1, 0x2622c55e

    const/16 v2, 0xc

    .line 414
    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v1

    invoke-virtual {p2, v1}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 415
    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v2, 0x41c00000    # 24.0f

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v5

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    invoke-direct {v1, v5, v2}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v0, p2, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const p2, -0x2c2823

    const/4 v1, 0x0

    const/high16 v2, 0x41500000    # 13.0f

    .line 416
    invoke-direct {p0, p3, v2, p2, v1}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object p2

    .line 417
    invoke-direct {p0, v4}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result p3

    const/high16 v1, 0x40000000    # 2.0f

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v1

    invoke-virtual {p2, p3, v1, v3, v3}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 418
    invoke-direct {p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object p3

    invoke-virtual {v0, p2, p3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 419
    invoke-virtual {p1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-void
.end method

.method private input(Ljava/lang/String;)Landroid/widget/EditText;
    .locals 4

    .line 1203
    new-instance v0, Landroid/widget/EditText;

    invoke-direct {v0, p0}, Landroid/widget/EditText;-><init>(Landroid/content/Context;)V

    .line 1204
    invoke-virtual {v0, p1}, Landroid/widget/EditText;->setText(Ljava/lang/CharSequence;)V

    const p1, -0xb0a09

    .line 1205
    invoke-virtual {v0, p1}, Landroid/widget/EditText;->setTextColor(I)V

    const/high16 p1, 0x41700000    # 15.0f

    .line 1206
    invoke-virtual {v0, p1}, Landroid/widget/EditText;->setTextSize(F)V

    const/4 p1, 0x1

    .line 1207
    invoke-virtual {v0, p1}, Landroid/widget/EditText;->setSingleLine(Z)V

    const p1, -0xe1deda

    const/16 v1, 0xc

    .line 1208
    invoke-direct {p0, p1, v1}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object p1

    invoke-virtual {v0, p1}, Landroid/widget/EditText;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/high16 p1, 0x41600000    # 14.0f

    .line 1209
    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v1

    const/high16 v2, 0x41200000    # 10.0f

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v3

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result p1

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    invoke-virtual {v0, v1, v3, p1, v2}, Landroid/widget/EditText;->setPadding(IIII)V

    return-object v0
.end method

.method private isServiceOn()Z
    .locals 3

    .line 423
    invoke-virtual {p0}, Lbr/com/corridacerta/MainActivity;->getContentResolver()Landroid/content/ContentResolver;

    move-result-object v0

    const-string v1, "enabled_accessibility_services"

    invoke-static {v0, v1}, Landroid/provider/Settings$Secure;->getString(Landroid/content/ContentResolver;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    if-eqz v0, :cond_0

    .line 424
    sget-object v1, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    invoke-virtual {v0, v1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v0

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {p0}, Lbr/com/corridacerta/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "/"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    sget-object v2, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    invoke-virtual {v1, v2}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0

    if-eqz v0, :cond_0

    const/4 v0, 0x1

    goto :goto_0

    :cond_0
    const/4 v0, 0x0

    :goto_0
    return v0
.end method

.method private kpi(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;
    .locals 3

    .line 1131
    new-instance v0, Landroid/widget/LinearLayout;

    invoke-direct {v0, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v1, 0x1

    .line 1132
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setOrientation(I)V

    const/high16 v1, 0x41980000    # 19.0f

    .line 1133
    iget-object v2, p0, Lbr/com/corridacerta/MainActivity;->heavy:Landroid/graphics/Typeface;

    invoke-direct {p0, p1, v1, p3, v2}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object p1

    invoke-virtual {v0, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const p1, -0x756f66

    const/4 p3, 0x0

    const/high16 v1, 0x41300000    # 11.0f

    .line 1134
    invoke-direct {p0, p2, v1, p1, p3}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object p1

    invoke-virtual {v0, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-object v0
.end method

.method private kpiSmall(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;
    .locals 3

    .line 1139
    new-instance v0, Landroid/widget/LinearLayout;

    invoke-direct {v0, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v1, 0x1

    .line 1140
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setOrientation(I)V

    const/high16 v1, 0x41600000    # 14.0f

    .line 1141
    iget-object v2, p0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    invoke-direct {p0, p1, v1, p3, v2}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object p1

    invoke-virtual {v0, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const p1, -0xa39d94

    const/4 p3, 0x0

    const/high16 v1, 0x41200000    # 10.0f

    .line 1142
    invoke-direct {p0, p2, v1, p1, p3}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object p1

    invoke-virtual {v0, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-object v0
.end method

.method private label(Landroid/widget/LinearLayout;Ljava/lang/String;I)V
    .locals 3

    const v0, -0x756f66

    .line 1221
    iget-object v1, p0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const/high16 v2, 0x41400000    # 12.0f

    invoke-direct {p0, p2, v2, v0, v1}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object p2

    int-to-float p3, p3

    .line 1222
    invoke-direct {p0, p3}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result p3

    const/high16 v0, 0x40c00000    # 6.0f

    invoke-direct {p0, v0}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v0

    const/4 v1, 0x0

    invoke-virtual {p2, v1, p3, v1, v0}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 1223
    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-void
.end method

.method private synthetic lambda$askWeekKm$5(Landroid/widget/EditText;DLandroid/content/DialogInterface;I)V
    .locals 6

    .line 373
    invoke-virtual {p1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Lbr/com/corridacerta/core/OfferParser;->num(Ljava/lang/String;)Ljava/lang/Double;

    move-result-object p1

    if-nez p1, :cond_0

    return-void

    .line 375
    :cond_0
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p4

    .line 376
    invoke-static {}, Lbr/com/corridacerta/Store;->weekStart()J

    move-result-wide v0

    const-wide/16 v2, 0x0

    .line 377
    const-string p5, "kmAdjWeek"

    invoke-interface {p4, p5, v2, v3}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    move-result-wide v2

    cmp-long v2, v2, v0

    const-string v3, "kmAdj"

    if-nez v2, :cond_1

    const/4 v2, 0x0

    invoke-interface {p4, v3, v2}, Landroid/content/SharedPreferences;->getFloat(Ljava/lang/String;F)F

    move-result v2

    float-to-double v4, v2

    goto :goto_0

    :cond_1
    const-wide/16 v4, 0x0

    :goto_0
    sub-double/2addr p2, v4

    .line 379
    invoke-interface {p4}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object p4

    invoke-interface {p4, p5, v0, v1}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    move-result-object p4

    invoke-virtual {p1}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v0

    sub-double/2addr v0, p2

    double-to-float p1, v0

    invoke-interface {p4, v3, p1}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    const/4 p1, 0x0

    .line 380
    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->showTab(I)V

    return-void
.end method

.method private synthetic lambda$buildAnalysis$8(I)V
    .locals 1

    const/4 v0, 0x1

    add-int/2addr p1, v0

    .line 435
    iput p1, p0, Lbr/com/corridacerta/MainActivity;->anaPeriod:I

    invoke-direct {p0, v0}, Lbr/com/corridacerta/MainActivity;->showTab(I)V

    return-void
.end method

.method private synthetic lambda$buildAnalysis$9([Ljava/lang/String;I)V
    .locals 0

    .line 439
    aget-object p1, p1, p2

    iput-object p1, p0, Lbr/com/corridacerta/MainActivity;->platFilter:Ljava/lang/String;

    const/4 p1, 0x1

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->showTab(I)V

    return-void
.end method

.method private synthetic lambda$buildHistory$10(Landroid/view/View;)V
    .locals 0

    .line 626
    invoke-direct {p0}, Lbr/com/corridacerta/MainActivity;->exportCsv()V

    return-void
.end method

.method private synthetic lambda$buildHistory$11(Landroid/content/DialogInterface;I)V
    .locals 0

    .line 631
    invoke-static {p0}, Lbr/com/corridacerta/Store;->clear(Landroid/content/Context;)V

    const/4 p1, 0x2

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->showTab(I)V

    return-void
.end method

.method private synthetic lambda$buildHistory$12(Landroid/view/View;)V
    .locals 2

    .line 629
    new-instance p1, Landroid/app/AlertDialog$Builder;

    invoke-direct {p1, p0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    const-string v0, "Apagar todo o hist\u00f3rico?"

    .line 630
    invoke-virtual {p1, v0}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    new-instance v0, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda5;

    invoke-direct {v0, p0}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda5;-><init>(Lbr/com/corridacerta/MainActivity;)V

    .line 631
    const-string v1, "Apagar"

    invoke-virtual {p1, v1, v0}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    const-string v0, "Cancelar"

    const/4 v1, 0x0

    .line 632
    invoke-virtual {p1, v0, v1}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    invoke-virtual {p1}, Landroid/app/AlertDialog$Builder;->show()Landroid/app/AlertDialog;

    return-void
.end method

.method private synthetic lambda$buildHistory$13(I)V
    .locals 0

    .line 638
    iput p1, p0, Lbr/com/corridacerta/MainActivity;->histPeriod:I

    const/4 p1, 0x2

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->showTab(I)V

    return-void
.end method

.method private synthetic lambda$buildHistory$14([Ljava/lang/String;I)V
    .locals 0

    .line 642
    aget-object p1, p1, p2

    iput-object p1, p0, Lbr/com/corridacerta/MainActivity;->platFilter:Ljava/lang/String;

    const/4 p1, 0x2

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->showTab(I)V

    return-void
.end method

.method private synthetic lambda$buildHistory$15(I)V
    .locals 0

    .line 647
    iput p1, p0, Lbr/com/corridacerta/MainActivity;->statusFilter:I

    const/4 p1, 0x2

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->showTab(I)V

    return-void
.end method

.method private synthetic lambda$buildSettings$18(Landroid/view/View;)V
    .locals 8

    .line 846
    const-string p1, "fuelPrice"

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v0

    const-string p1, "kmPerL"

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v2

    const-string p1, "otherPerKm"

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v4

    const-wide/16 v6, 0x0

    cmpg-double p1, v2, v6

    if-gtz p1, :cond_0

    .line 847
    const-string p1, "Informe o consumo em km/litro."

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->toast(Ljava/lang/String;)V

    return-void

    :cond_0
    div-double/2addr v0, v2

    add-double/2addr v0, v4

    .line 849
    iget-object p1, p0, Lbr/com/corridacerta/MainActivity;->fields:Ljava/util/Map;

    const-string v2, "costPerKm"

    invoke-interface {p1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Landroid/widget/EditText;

    const/4 v2, 0x2

    invoke-static {v0, v1, v2}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {p1, v3}, Landroid/widget/EditText;->setText(Ljava/lang/CharSequence;)V

    .line 850
    new-instance p1, Ljava/lang/StringBuilder;

    const-string v3, "R$ "

    invoke-direct {p1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-static {v0, v1, v2}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v0, " por km. Toque em Salvar."

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->toast(Ljava/lang/String;)V

    return-void
.end method

.method static synthetic lambda$buildSettings$19(Landroid/widget/CompoundButton;Landroid/content/DialogInterface;I)V
    .locals 0

    const/4 p1, 0x0

    .line 885
    invoke-virtual {p0, p1}, Landroid/widget/CompoundButton;->setChecked(Z)V

    return-void
.end method

.method private synthetic lambda$buildSettings$20(Landroid/widget/CompoundButton;Z)V
    .locals 2

    if-nez p2, :cond_0

    return-void

    .line 880
    :cond_0
    new-instance p2, Landroid/app/AlertDialog$Builder;

    invoke-direct {p2, p0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    const-string v0, "Ligar aceite autom\u00e1tico?"

    .line 881
    invoke-virtual {p2, v0}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object p2

    const-string v0, "A 99 pode bloquear contas que usam aceite autom\u00e1tico. O app s\u00f3 aceita corridas VERDES da 99 acima do R$/km que voc\u00ea definir. Deseja ligar mesmo assim?"

    .line 882
    invoke-virtual {p2, v0}, Landroid/app/AlertDialog$Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object p2

    const-string v0, "Ligar"

    const/4 v1, 0x0

    .line 884
    invoke-virtual {p2, v0, v1}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p2

    new-instance v0, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda12;

    invoke-direct {v0, p1}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda12;-><init>(Landroid/widget/CompoundButton;)V

    .line 885
    const-string p1, "Cancelar"

    invoke-virtual {p2, p1, v0}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    .line 886
    invoke-virtual {p1}, Landroid/app/AlertDialog$Builder;->show()Landroid/app/AlertDialog;

    return-void
.end method

.method private synthetic lambda$buildSettings$21(Landroid/view/View;)V
    .locals 0

    .line 899
    invoke-direct {p0}, Lbr/com/corridacerta/MainActivity;->showDiagnostics()V

    return-void
.end method

.method private synthetic lambda$buildSettings$22(Landroid/view/View;)V
    .locals 0

    .line 905
    invoke-direct {p0}, Lbr/com/corridacerta/MainActivity;->saveSettings()V

    return-void
.end method

.method private synthetic lambda$buildSettings$23(Landroid/content/DialogInterface;I)V
    .locals 0

    .line 914
    new-instance p1, Lbr/com/corridacerta/core/Analyzer$Rules;

    invoke-direct {p1}, Lbr/com/corridacerta/core/Analyzer$Rules;-><init>()V

    invoke-static {p0, p1}, Lbr/com/corridacerta/Store;->saveRules(Landroid/content/Context;Lbr/com/corridacerta/core/Analyzer$Rules;)V

    const/4 p1, 0x3

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->showTab(I)V

    return-void
.end method

.method private synthetic lambda$buildSettings$24(Landroid/view/View;)V
    .locals 2

    .line 912
    new-instance p1, Landroid/app/AlertDialog$Builder;

    invoke-direct {p1, p0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    const-string v0, "Voltar aos valores padr\u00e3o do sem\u00e1foro?"

    .line 913
    invoke-virtual {p1, v0}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    new-instance v0, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda15;

    invoke-direct {v0, p0}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda15;-><init>(Lbr/com/corridacerta/MainActivity;)V

    .line 914
    const-string v1, "Restaurar"

    invoke-virtual {p1, v1, v0}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    const-string v0, "Cancelar"

    const/4 v1, 0x0

    .line 915
    invoke-virtual {p1, v0, v1}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    invoke-virtual {p1}, Landroid/app/AlertDialog$Builder;->show()Landroid/app/AlertDialog;

    return-void
.end method

.method private synthetic lambda$buildSetupCard$6(Landroid/view/View;)V
    .locals 1

    .line 397
    new-instance p1, Landroid/content/Intent;

    const-string v0, "android.settings.ACCESSIBILITY_SETTINGS"

    invoke-direct {p1, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    invoke-virtual {p0, p1}, Lbr/com/corridacerta/MainActivity;->startActivity(Landroid/content/Intent;)V

    return-void
.end method

.method private synthetic lambda$buildSetupCard$7(Landroid/view/View;)V
    .locals 2

    .line 402
    new-instance p1, Landroid/content/Intent;

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "package:"

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 403
    invoke-virtual {p0}, Lbr/com/corridacerta/MainActivity;->getPackageName()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v0

    const-string v1, "android.settings.APPLICATION_DETAILS_SETTINGS"

    invoke-direct {p1, v1, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    .line 402
    invoke-virtual {p0, p1}, Lbr/com/corridacerta/MainActivity;->startActivity(Landroid/content/Intent;)V

    return-void
.end method

.method private synthetic lambda$buildToday$1(Landroid/view/View;)V
    .locals 1

    .line 148
    new-instance p1, Landroid/content/Intent;

    const-string v0, "android.settings.ACCESSIBILITY_SETTINGS"

    invoke-direct {p1, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    invoke-virtual {p0, p1}, Lbr/com/corridacerta/MainActivity;->startActivity(Landroid/content/Intent;)V

    return-void
.end method

.method private synthetic lambda$buildToday$2(DLandroid/view/View;)V
    .locals 0

    .line 267
    invoke-direct {p0, p1, p2}, Lbr/com/corridacerta/MainActivity;->askWeekKm(D)V

    return-void
.end method

.method private synthetic lambda$buildToday$3(Landroid/view/View;)V
    .locals 0

    const/4 p1, 0x1

    .line 341
    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->showTab(I)V

    return-void
.end method

.method private synthetic lambda$buildToday$4(Landroid/view/View;)V
    .locals 0

    .line 353
    sget-object p1, Lbr/com/corridacerta/CopilotService;->instance:Lbr/com/corridacerta/CopilotService;

    if-eqz p1, :cond_0

    sget-object p1, Lbr/com/corridacerta/CopilotService;->instance:Lbr/com/corridacerta/CopilotService;

    invoke-virtual {p1}, Lbr/com/corridacerta/CopilotService;->showTest()V

    goto :goto_0

    .line 354
    :cond_0
    const-string p1, "Ative a leitura de tela primeiro."

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->toast(Ljava/lang/String;)V

    :goto_0
    return-void
.end method

.method static synthetic lambda$chips$27(Lbr/com/corridacerta/MainActivity$IntCb;ILandroid/view/View;)V
    .locals 0

    .line 1193
    invoke-interface {p0, p1}, Lbr/com/corridacerta/MainActivity$IntCb;->on(I)V

    return-void
.end method

.method private synthetic lambda$offerCard$16(Lbr/com/corridacerta/core/Offer;Landroid/view/View;)V
    .locals 0

    .line 743
    iget-boolean p2, p1, Lbr/com/corridacerta/core/Offer;->accepted:Z

    xor-int/lit8 p2, p2, 0x1

    iput-boolean p2, p1, Lbr/com/corridacerta/core/Offer;->accepted:Z

    invoke-static {p0}, Lbr/com/corridacerta/Store;->save(Landroid/content/Context;)V

    const/4 p1, 0x2

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->showTab(I)V

    return-void
.end method

.method private synthetic lambda$offerCard$17(Lbr/com/corridacerta/core/Offer;Landroid/view/View;)V
    .locals 0

    .line 746
    iget-wide p1, p1, Lbr/com/corridacerta/core/Offer;->id:J

    invoke-static {p0, p1, p2}, Lbr/com/corridacerta/Store;->remove(Landroid/content/Context;J)V

    const/4 p1, 0x2

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->showTab(I)V

    return-void
.end method

.method private synthetic lambda$onCreate$0(ILandroid/view/View;)V
    .locals 0

    .line 95
    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->showTab(I)V

    return-void
.end method

.method private synthetic lambda$showDiagnostics$25(Ljava/lang/String;Landroid/content/DialogInterface;I)V
    .locals 0

    .line 1019
    const-string p2, "clipboard"

    invoke-virtual {p0, p2}, Lbr/com/corridacerta/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object p2

    check-cast p2, Landroid/content/ClipboardManager;

    .line 1020
    const-string p3, "diagnostico"

    invoke-static {p3, p1}, Landroid/content/ClipData;->newPlainText(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Landroid/content/ClipData;

    move-result-object p1

    invoke-virtual {p2, p1}, Landroid/content/ClipboardManager;->setPrimaryClip(Landroid/content/ClipData;)V

    .line 1021
    const-string p1, "Copiado."

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->toast(Ljava/lang/String;)V

    return-void
.end method

.method private synthetic lambda$showDiagnostics$26(Ljava/lang/String;Landroid/content/DialogInterface;I)V
    .locals 0

    .line 1024
    new-instance p2, Landroid/content/Intent;

    const-string p3, "android.intent.action.SEND"

    invoke-direct {p2, p3}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 1025
    const-string p3, "text/plain"

    invoke-virtual {p2, p3}, Landroid/content/Intent;->setType(Ljava/lang/String;)Landroid/content/Intent;

    .line 1026
    const-string p3, "android.intent.extra.TEXT"

    invoke-virtual {p2, p3, p1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 1027
    const-string p1, "Enviar diagn\u00f3stico"

    invoke-static {p2, p1}, Landroid/content/Intent;->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;

    move-result-object p1

    invoke-virtual {p0, p1}, Lbr/com/corridacerta/MainActivity;->startActivity(Landroid/content/Intent;)V

    return-void
.end method

.method private legend(ILjava/lang/String;)Landroid/view/View;
    .locals 4

    .line 1103
    new-instance v0, Landroid/widget/LinearLayout;

    invoke-direct {v0, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/16 v1, 0x10

    .line 1104
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 1105
    new-instance v1, Landroid/view/View;

    invoke-direct {v1, p0}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    const/4 v2, 0x5

    .line 1106
    invoke-direct {p0, p1, v2}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object p1

    invoke-virtual {v1, p1}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 1107
    new-instance p1, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v2, 0x41200000    # 10.0f

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v3

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    invoke-direct {p1, v3, v2}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v0, v1, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 1108
    new-instance p1, Ljava/lang/StringBuilder;

    const-string v1, "  "

    invoke-direct {p1, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const p2, -0x756f66

    const/4 v1, 0x0

    const/high16 v2, 0x41400000    # 12.0f

    invoke-direct {p0, p1, v2, p2, v1}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object p1

    .line 1109
    invoke-virtual {v0, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-object v0
.end method

.method private levelColor(DDD)I
    .locals 0

    .line 1075
    invoke-static/range {p1 .. p6}, Lbr/com/corridacerta/core/Analyzer;->level(DDD)I

    move-result p1

    invoke-static {p1}, Lbr/com/corridacerta/Overlay;->color(I)I

    move-result p1

    return p1
.end method

.method private numberInput(Ljava/lang/String;)Landroid/widget/EditText;
    .locals 1

    .line 1214
    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->input(Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object p1

    const/16 v0, 0x2002

    .line 1215
    invoke-virtual {p1, v0}, Landroid/widget/EditText;->setInputType(I)V

    .line 1216
    const-string v0, "0123456789.,"

    invoke-static {v0}, Landroid/text/method/DigitsKeyListener;->getInstance(Ljava/lang/String;)Landroid/text/method/DigitsKeyListener;

    move-result-object v0

    invoke-virtual {p1, v0}, Landroid/widget/EditText;->setKeyListener(Landroid/text/method/KeyListener;)V

    return-object p1
.end method

.method private offerCard(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;Ljava/text/SimpleDateFormat;)Landroid/view/View;
    .locals 18

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v2, p2

    .line 688
    new-instance v3, Landroid/widget/LinearLayout;

    invoke-direct {v3, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const v4, -0xeae8e5

    const/16 v5, 0x12

    .line 689
    invoke-direct {v0, v4, v5}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v4

    invoke-virtual {v3, v4}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 690
    new-instance v4, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v5, -0x2

    const/4 v6, -0x1

    invoke-direct {v4, v6, v5}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/high16 v5, 0x41000000    # 8.0f

    .line 691
    invoke-direct {v0, v5}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v7

    iput v7, v4, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    .line 692
    invoke-virtual {v3, v4}, Landroid/widget/LinearLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 694
    new-instance v4, Landroid/view/View;

    invoke-direct {v4, v0}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    .line 695
    iget v7, v2, Lbr/com/corridacerta/core/Analyzer$Result;->verdict:I

    invoke-static {v7}, Lbr/com/corridacerta/Overlay;->color(I)I

    move-result v7

    const/4 v8, 0x3

    invoke-direct {v0, v7, v8}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v7

    invoke-virtual {v4, v7}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 696
    new-instance v7, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v8, 0x40800000    # 4.0f

    invoke-direct {v0, v8}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v9

    invoke-direct {v7, v9, v6}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    .line 697
    invoke-direct {v0, v5}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v6

    const/high16 v9, 0x41600000    # 14.0f

    invoke-direct {v0, v9}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v10

    invoke-direct {v0, v9}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v11

    const/4 v12, 0x0

    invoke-virtual {v7, v6, v10, v12, v11}, Landroid/widget/LinearLayout$LayoutParams;->setMargins(IIII)V

    .line 698
    invoke-virtual {v3, v4, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 700
    new-instance v4, Landroid/widget/LinearLayout;

    invoke-direct {v4, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v6, 0x1

    .line 701
    invoke-virtual {v4, v6}, Landroid/widget/LinearLayout;->setOrientation(I)V

    .line 702
    invoke-direct {v0, v9}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v7

    invoke-direct {v0, v9}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v9

    const/high16 v10, 0x41800000    # 16.0f

    invoke-direct {v0, v10}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v10

    const/high16 v11, 0x41400000    # 12.0f

    invoke-direct {v0, v11}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v13

    invoke-virtual {v4, v7, v9, v10, v13}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 703
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v7

    invoke-virtual {v3, v4, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 705
    new-instance v7, Landroid/widget/LinearLayout;

    invoke-direct {v7, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/16 v9, 0x10

    .line 706
    invoke-virtual {v7, v9}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 707
    iget-object v10, v1, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;

    invoke-direct {v0, v10}, Lbr/com/corridacerta/MainActivity;->platformBadge(Ljava/lang/String;)Landroid/widget/TextView;

    move-result-object v10

    invoke-virtual {v7, v10}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 708
    new-instance v10, Ljava/lang/StringBuilder;

    const-string v13, "  "

    invoke-direct {v10, v13}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-object v13, v1, Lbr/com/corridacerta/core/Offer;->category:Ljava/lang/String;

    const-string v14, " \u00b7 "

    if-eqz v13, :cond_0

    new-instance v13, Ljava/lang/StringBuilder;

    invoke-direct {v13}, Ljava/lang/StringBuilder;-><init>()V

    iget-object v15, v1, Lbr/com/corridacerta/core/Offer;->category:Ljava/lang/String;

    invoke-virtual {v13, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v13

    invoke-virtual {v13, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v13

    invoke-virtual {v13}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v13

    goto :goto_0

    :cond_0
    const-string v13, ""

    :goto_0
    invoke-virtual {v10, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v10

    invoke-virtual/range {p1 .. p1}, Lbr/com/corridacerta/core/Offer;->totalKm()D

    move-result-wide v12

    invoke-static {v12, v13, v6}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v6

    invoke-virtual {v10, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v6

    const-string v10, " km \u00b7 "

    invoke-virtual {v6, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v6

    .line 709
    invoke-virtual/range {p1 .. p1}, Lbr/com/corridacerta/core/Offer;->totalMin()D

    move-result-wide v12

    invoke-static {v12, v13}, Lbr/com/corridacerta/core/Analyzer;->duration(D)Ljava/lang/String;

    move-result-object v10

    invoke-virtual {v6, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v6

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v6

    const v10, -0x756f66

    const/4 v12, 0x0

    .line 708
    invoke-direct {v0, v6, v11, v10, v12}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v6

    .line 710
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v13

    invoke-virtual {v7, v6, v13}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 711
    new-instance v6, Ljava/util/Date;

    iget-wide v8, v1, Lbr/com/corridacerta/core/Offer;->id:J

    invoke-direct {v6, v8, v9}, Ljava/util/Date;-><init>(J)V

    move-object/from16 v8, p3

    invoke-virtual {v8, v6}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v6

    invoke-direct {v0, v6, v11, v10, v12}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v6

    invoke-virtual {v7, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 712
    invoke-virtual {v4, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 714
    new-instance v6, Landroid/widget/LinearLayout;

    invoke-direct {v6, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/16 v7, 0x10

    .line 715
    invoke-virtual {v6, v7}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 716
    invoke-direct {v0, v5}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v7

    invoke-direct {v0, v5}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v8

    const/4 v9, 0x0

    invoke-virtual {v6, v9, v7, v9, v8}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 717
    new-instance v7, Ljava/lang/StringBuilder;

    const-string v8, "R$ "

    invoke-direct {v7, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    move-object v9, v14

    iget-wide v13, v1, Lbr/com/corridacerta/core/Offer;->price:D

    invoke-static {v13, v14}, Lbr/com/corridacerta/core/Analyzer;->money(D)Ljava/lang/String;

    move-result-object v13

    invoke-virtual {v7, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v7

    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v7

    const v13, -0xb0a09

    iget-object v14, v0, Lbr/com/corridacerta/MainActivity;->heavy:Landroid/graphics/Typeface;

    const/high16 v10, 0x41c00000    # 24.0f

    invoke-direct {v0, v7, v10, v13, v14}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v7

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v10

    invoke-virtual {v6, v7, v10}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 718
    invoke-virtual/range {p2 .. p2}, Lbr/com/corridacerta/core/Analyzer$Result;->verdictLabel()Ljava/lang/String;

    move-result-object v7

    iget v10, v2, Lbr/com/corridacerta/core/Analyzer$Result;->verdict:I

    invoke-static {v10}, Lbr/com/corridacerta/Overlay;->color(I)I

    move-result v10

    invoke-direct {v0, v7, v10}, Lbr/com/corridacerta/MainActivity;->pill(Ljava/lang/String;I)Landroid/widget/TextView;

    move-result-object v7

    .line 719
    invoke-virtual {v6, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 720
    invoke-virtual {v4, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 722
    new-instance v6, Landroid/widget/LinearLayout;

    invoke-direct {v6, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 723
    new-instance v7, Ljava/lang/StringBuilder;

    invoke-direct {v7, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-wide v13, v2, Lbr/com/corridacerta/core/Analyzer$Result;->rsKm:D

    const/4 v10, 0x2

    invoke-static {v13, v14, v10}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v13

    invoke-virtual {v7, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v7

    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v7

    iget v13, v2, Lbr/com/corridacerta/core/Analyzer$Result;->levelKm:I

    invoke-static {v13}, Lbr/com/corridacerta/Overlay;->color(I)I

    move-result v13

    const-string v14, "por km"

    invoke-direct {v0, v7, v14, v13}, Lbr/com/corridacerta/MainActivity;->kpiSmall(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v7

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v13

    invoke-virtual {v6, v7, v13}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 724
    new-instance v7, Ljava/lang/StringBuilder;

    invoke-direct {v7, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-wide v13, v2, Lbr/com/corridacerta/core/Analyzer$Result;->rsHour:D

    const/4 v15, 0x0

    invoke-static {v13, v14, v15}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v13

    invoke-virtual {v7, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v7

    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v7

    iget v13, v2, Lbr/com/corridacerta/core/Analyzer$Result;->levelHour:I

    invoke-static {v13}, Lbr/com/corridacerta/Overlay;->color(I)I

    move-result v13

    const-string v14, "por hora"

    invoke-direct {v0, v7, v14, v13}, Lbr/com/corridacerta/MainActivity;->kpiSmall(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v7

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v13

    invoke-virtual {v6, v7, v13}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 725
    iget-wide v13, v1, Lbr/com/corridacerta/core/Offer;->rating:D

    invoke-static {v13, v14}, Ljava/lang/Double;->isNaN(D)Z

    move-result v7

    if-eqz v7, :cond_1

    const-string v7, "\u2013"

    goto :goto_1

    :cond_1
    new-instance v7, Ljava/lang/StringBuilder;

    const-string v13, "\u2605 "

    invoke-direct {v7, v13}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-wide v13, v1, Lbr/com/corridacerta/core/Offer;->rating:D

    invoke-static {v13, v14, v10}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v10

    invoke-virtual {v7, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v7

    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v7

    :goto_1
    iget v10, v2, Lbr/com/corridacerta/core/Analyzer$Result;->levelRating:I

    invoke-static {v10}, Lbr/com/corridacerta/Overlay;->color(I)I

    move-result v10

    const-string v13, "nota"

    invoke-direct {v0, v7, v13, v10}, Lbr/com/corridacerta/MainActivity;->kpiSmall(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v7

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v10

    invoke-virtual {v6, v7, v10}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 726
    new-instance v7, Ljava/lang/StringBuilder;

    invoke-direct {v7, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-wide v13, v2, Lbr/com/corridacerta/core/Analyzer$Result;->profit:D

    invoke-static {v13, v14}, Lbr/com/corridacerta/core/Analyzer;->money(D)Ljava/lang/String;

    move-result-object v8

    invoke-virtual {v7, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v7

    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v7

    new-instance v8, Ljava/lang/StringBuilder;

    const-string v10, "lucro "

    invoke-direct {v8, v10}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-wide v13, v2, Lbr/com/corridacerta/core/Analyzer$Result;->profitPct:D

    const-wide/high16 v16, 0x4059000000000000L    # 100.0

    mul-double v13, v13, v16

    invoke-static {v13, v14}, Ljava/lang/Math;->round(D)J

    move-result-wide v13

    invoke-virtual {v8, v13, v14}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v8

    const-string v10, "%"

    invoke-virtual {v8, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v8

    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v8

    const v10, -0xdd3aa2

    invoke-direct {v0, v7, v8, v10}, Lbr/com/corridacerta/MainActivity;->kpiSmall(Ljava/lang/String;Ljava/lang/String;I)Landroid/view/View;

    move-result-object v7

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v8

    invoke-virtual {v6, v7, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 727
    invoke-virtual {v4, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/4 v6, 0x0

    .line 729
    :goto_2
    iget-object v7, v1, Lbr/com/corridacerta/core/Offer;->addresses:Ljava/util/List;

    invoke-interface {v7}, Ljava/util/List;->size()I

    move-result v7

    const/high16 v8, 0x41200000    # 10.0f

    if-ge v6, v7, :cond_4

    .line 730
    new-instance v7, Ljava/lang/StringBuilder;

    invoke-direct {v7}, Ljava/lang/StringBuilder;-><init>()V

    if-nez v6, :cond_2

    const-string v13, "\u25cb  "

    goto :goto_3

    :cond_2
    const-string v13, "\u25cf  "

    :goto_3
    invoke-virtual {v7, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v7

    iget-object v13, v1, Lbr/com/corridacerta/core/Offer;->addresses:Ljava/util/List;

    invoke-interface {v13, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v13

    check-cast v13, Ljava/lang/String;

    invoke-virtual {v7, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v7

    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v7

    const v13, -0x36322d

    invoke-direct {v0, v7, v11, v13, v12}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v7

    if-nez v6, :cond_3

    goto :goto_4

    :cond_3
    const/high16 v8, 0x40800000    # 4.0f

    .line 731
    :goto_4
    invoke-direct {v0, v8}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v8

    const/4 v13, 0x0

    invoke-virtual {v7, v13, v8, v13, v13}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 732
    invoke-virtual {v4, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    add-int/lit8 v6, v6, 0x1

    goto :goto_2

    .line 734
    :cond_4
    iget-object v6, v2, Lbr/com/corridacerta/core/Analyzer$Result;->reasons:Ljava/util/List;

    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    move-result v6

    if-nez v6, :cond_5

    .line 735
    new-instance v6, Ljava/lang/StringBuilder;

    const-string v7, "\u26a0  "

    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-object v2, v2, Lbr/com/corridacerta/core/Analyzer$Result;->reasons:Ljava/util/List;

    invoke-static {v9, v2}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v6, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    const v6, -0x533eb

    invoke-direct {v0, v2, v11, v6, v12}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v2

    .line 736
    invoke-direct {v0, v5}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v5

    const/4 v6, 0x0

    invoke-virtual {v2, v6, v5, v6, v6}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 737
    invoke-virtual {v4, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    goto :goto_5

    :cond_5
    const/4 v6, 0x0

    .line 740
    :goto_5
    new-instance v2, Landroid/widget/LinearLayout;

    invoke-direct {v2, v0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 741
    invoke-direct {v0, v8}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v5

    invoke-virtual {v2, v6, v5, v6, v6}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 742
    iget-boolean v5, v1, Lbr/com/corridacerta/core/Offer;->accepted:Z

    if-eqz v5, :cond_6

    const-string v5, "\u2713 Aceita"

    goto :goto_6

    :cond_6
    const-string v5, "Marcar como aceita"

    :goto_6
    iget-boolean v6, v1, Lbr/com/corridacerta/core/Offer;->accepted:Z

    if-eqz v6, :cond_7

    goto :goto_7

    :cond_7
    const v10, -0x756f66

    :goto_7
    iget-object v6, v0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    invoke-direct {v0, v5, v11, v10, v6}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v5

    .line 743
    new-instance v6, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda13;

    invoke-direct {v6, v0, v1}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda13;-><init>(Lbr/com/corridacerta/MainActivity;Lbr/com/corridacerta/core/Offer;)V

    invoke-virtual {v5, v6}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 744
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v6

    invoke-virtual {v2, v5, v6}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const v5, -0xa39d94

    .line 745
    iget-object v6, v0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const-string v7, "Apagar"

    invoke-direct {v0, v7, v11, v5, v6}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v5

    .line 746
    new-instance v6, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda14;

    invoke-direct {v6, v0, v1}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda14;-><init>(Lbr/com/corridacerta/MainActivity;Lbr/com/corridacerta/core/Offer;)V

    invoke-virtual {v5, v6}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 747
    invoke-virtual {v2, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 748
    invoke-virtual {v4, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-object v3
.end method

.method private pair(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;DLjava/lang/String;D)V
    .locals 15

    move-object v0, p0

    move-object/from16 v1, p1

    const/16 v2, 0x10

    move-object/from16 v3, p2

    .line 1248
    invoke-direct {p0, v1, v3, v2}, Lbr/com/corridacerta/MainActivity;->label(Landroid/widget/LinearLayout;Ljava/lang/String;I)V

    .line 1249
    new-instance v2, Landroid/widget/LinearLayout;

    invoke-direct {v2, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 1250
    new-instance v3, Landroid/widget/LinearLayout;

    invoke-direct {v3, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v4, 0x1

    .line 1251
    invoke-virtual {v3, v4}, Landroid/widget/LinearLayout;->setOrientation(I)V

    .line 1252
    const-string v5, "\u25cf Verde a partir de"

    const/high16 v6, 0x41300000    # 11.0f

    const v7, -0xdd3aa2

    const/4 v8, 0x0

    invoke-direct {p0, v5, v6, v7, v8}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v5

    invoke-virtual {v3, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/4 v5, 0x2

    move-wide/from16 v9, p4

    .line 1253
    invoke-static {v9, v10, v5}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v7

    invoke-direct {p0, v7}, Lbr/com/corridacerta/MainActivity;->numberInput(Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v7

    .line 1254
    new-instance v9, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v10, -0x1

    const/4 v11, -0x2

    invoke-direct {v9, v10, v11}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/high16 v12, 0x40800000    # 4.0f

    .line 1255
    invoke-direct {p0, v12}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v13

    iput v13, v9, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    .line 1256
    invoke-virtual {v3, v7, v9}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 1257
    new-instance v9, Landroid/widget/LinearLayout;

    invoke-direct {v9, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 1258
    invoke-virtual {v9, v4}, Landroid/widget/LinearLayout;->setOrientation(I)V

    .line 1259
    const-string v4, "\u25cf Amarelo a partir de"

    const v13, -0x533eb

    invoke-direct {p0, v4, v6, v13, v8}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v4

    invoke-virtual {v9, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    move-wide/from16 v13, p7

    .line 1260
    invoke-static {v13, v14, v5}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v4

    invoke-direct {p0, v4}, Lbr/com/corridacerta/MainActivity;->numberInput(Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v4

    .line 1261
    new-instance v5, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v5, v10, v11}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    .line 1262
    invoke-direct {p0, v12}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v6

    iput v6, v5, Landroid/widget/LinearLayout$LayoutParams;->topMargin:I

    .line 1263
    invoke-virtual {v9, v4, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 1264
    new-instance v5, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v6, 0x0

    const/high16 v8, 0x3f800000    # 1.0f

    invoke-direct {v5, v6, v11, v8}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    const/high16 v6, 0x41200000    # 10.0f

    .line 1265
    invoke-direct {p0, v6}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v6

    iput v6, v5, Landroid/widget/LinearLayout$LayoutParams;->rightMargin:I

    .line 1266
    invoke-virtual {v2, v3, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 1267
    invoke-direct {p0}, Lbr/com/corridacerta/MainActivity;->weight()Landroid/widget/LinearLayout$LayoutParams;

    move-result-object v3

    invoke-virtual {v2, v9, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 1268
    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 1269
    iget-object v1, v0, Lbr/com/corridacerta/MainActivity;->fields:Ljava/util/Map;

    move-object/from16 v2, p3

    invoke-interface {v1, v2, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1270
    iget-object v1, v0, Lbr/com/corridacerta/MainActivity;->fields:Ljava/util/Map;

    move-object/from16 v2, p6

    invoke-interface {v1, v2, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    return-void
.end method

.method private pill(Ljava/lang/String;I)Landroid/widget/TextView;
    .locals 3

    .line 1096
    iget-object v0, p0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const/high16 v1, 0x41400000    # 12.0f

    invoke-direct {p0, p1, v1, p2, v0}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object p1

    const v0, 0xffffff

    and-int/2addr p2, v0

    const/high16 v0, 0x26000000

    or-int/2addr p2, v0

    const/16 v0, 0x14

    .line 1097
    invoke-direct {p0, p2, v0}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object p2

    invoke-virtual {p1, p2}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 1098
    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result p2

    const/high16 v0, 0x40c00000    # 6.0f

    invoke-direct {p0, v0}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v1

    invoke-direct {p0, v0}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v0

    invoke-virtual {p1, p2, v2, v1, v0}, Landroid/widget/TextView;->setPadding(IIII)V

    return-object p1
.end method

.method private platformBadge(Ljava/lang/String;)Landroid/widget/TextView;
    .locals 4

    .line 1147
    const-string v0, "uber"

    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    const-string v2, "99"

    if-eqz v1, :cond_0

    const-string v1, "Uber"

    goto :goto_0

    :cond_0
    invoke-virtual {v2, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_1

    move-object v1, v2

    goto :goto_0

    :cond_1
    const-string v1, "rota77"
    invoke-virtual {v1, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-eqz v1, :not_rota_badge
    const-string v1, "Rota 77"
    goto :goto_0
    :not_rota_badge
    const-string v1, "inDrive"

    .line 1148
    :goto_0
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_2

    const/4 p1, -0x1

    goto :goto_1

    :cond_2
    invoke-virtual {v2, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-eqz p1, :cond_3

    const/16 p1, -0x3000

    goto :goto_1

    :cond_3
    const p1, -0x4a19e3

    :goto_1
    const/high16 v0, -0x1000000

    .line 1149
    iget-object v2, p0, Lbr/com/corridacerta/MainActivity;->heavy:Landroid/graphics/Typeface;

    const/high16 v3, 0x41300000    # 11.0f

    invoke-direct {p0, v1, v3, v0, v2}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v0

    const/16 v1, 0x11

    .line 1150
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setGravity(I)V

    const/16 v1, 0x8

    .line 1151
    invoke-direct {p0, p1, v1}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object p1

    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/high16 p1, 0x41000000    # 8.0f

    .line 1152
    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v1

    const/high16 v2, 0x40400000    # 3.0f

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v3

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result p1

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    invoke-virtual {v0, v1, v3, p1, v2}, Landroid/widget/TextView;->setPadding(IIII)V

    return-object v0
.end method

.method private primaryButton(Ljava/lang/String;)Landroid/widget/TextView;
    .locals 3

    const/high16 v0, -0x1000000

    .line 1157
    iget-object v1, p0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const/high16 v2, 0x41700000    # 15.0f

    invoke-direct {p0, p1, v2, v0, v1}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object p1

    const/16 v0, 0x11

    .line 1158
    invoke-virtual {p1, v0}, Landroid/widget/TextView;->setGravity(I)V

    const v0, -0xdd3aa2

    const/16 v1, 0xe

    .line 1159
    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v0

    invoke-virtual {p1, v0}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    return-object p1
.end method

.method private rounded(II)Landroid/graphics/drawable/GradientDrawable;
    .locals 1

    .line 1068
    new-instance v0, Landroid/graphics/drawable/GradientDrawable;

    invoke-direct {v0}, Landroid/graphics/drawable/GradientDrawable;-><init>()V

    .line 1069
    invoke-virtual {v0, p1}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    int-to-float p1, p2

    .line 1070
    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result p1

    int-to-float p1, p1

    invoke-virtual {v0, p1}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V

    return-object v0
.end method

.method private saveSettings()V
    .locals 9

    .line 920
    new-instance v0, Lbr/com/corridacerta/core/Analyzer$Rules;

    invoke-direct {v0}, Lbr/com/corridacerta/core/Analyzer$Rules;-><init>()V

    .line 921
    const-string v1, "kmGreen"

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    .line 922
    const-string v1, "kmYellow"

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    .line 923
    const-string v1, "hourGreen"

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->hourGreen:D

    .line 924
    const-string v1, "hourYellow"

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->hourYellow:D

    .line 925
    const-string v1, "ratingGreen"

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->ratingGreen:D

    .line 926
    const-string v1, "ratingYellow"

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->ratingYellow:D

    .line 927
    const-string v1, "minPrice"

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->minPrice:D

    .line 928
    const-string v1, "maxPickupKm"

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->maxPickupKm:D

    .line 929
    const-string v1, "maxTripKm"

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->maxTripKm:D

    .line 930
    const-string v1, "costPerKm"

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->costPerKm:D

    .line 931
    const-string v1, "smallRidePrice"

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->smallRidePrice:D

    .line 932
    const-string v1, "smallRideMinKm"

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->smallRideMinKm:D

    .line 933
    const-string v1, "bigRidePrice"

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->bigRidePrice:D

    .line 934
    const-string v1, "bigRideMinKm"

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->bigRideMinKm:D

    .line 935
    iget-object v1, p0, Lbr/com/corridacerta/MainActivity;->checks:Ljava/util/Map;

    const-string v2, "stopIsYellow"

    invoke-interface {v1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Landroid/widget/CheckBox;

    invoke-virtual {v1}, Landroid/widget/CheckBox;->isChecked()Z

    move-result v1

    iput-boolean v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->stopIsYellow:Z

    .line 936
    iget-object v1, p0, Lbr/com/corridacerta/MainActivity;->checks:Ljava/util/Map;

    const-string v2, "newPaxIsYellow"

    invoke-interface {v1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Landroid/widget/CheckBox;

    invoke-virtual {v1}, Landroid/widget/CheckBox;->isChecked()Z

    move-result v1

    iput-boolean v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->newPaxIsYellow:Z

    .line 937
    iget-object v1, p0, Lbr/com/corridacerta/MainActivity;->checks:Ljava/util/Map;

    const-string v2, "cashIsYellow"

    invoke-interface {v1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Landroid/widget/CheckBox;

    invoke-virtual {v1}, Landroid/widget/CheckBox;->isChecked()Z

    move-result v1

    iput-boolean v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->cashIsYellow:Z

    .line 938
    iget-object v1, p0, Lbr/com/corridacerta/MainActivity;->checks:Ljava/util/Map;

    const-string v2, "binary"

    invoke-interface {v1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Landroid/widget/CheckBox;

    invoke-virtual {v1}, Landroid/widget/CheckBox;->isChecked()Z

    move-result v1

    iput-boolean v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->binary:Z

    .line 939
    iget-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    iget-wide v3, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    cmpl-double v1, v1, v3

    if-gtz v1, :cond_3

    iget-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->hourYellow:D

    iget-wide v3, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->hourGreen:D

    cmpl-double v1, v1, v3

    if-gtz v1, :cond_3

    iget-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->ratingYellow:D

    iget-wide v3, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->ratingGreen:D

    cmpl-double v1, v1, v3

    if-lez v1, :cond_0

    goto/16 :goto_1

    .line 943
    :cond_0
    invoke-static {p0, v0}, Lbr/com/corridacerta/Store;->saveRules(Landroid/content/Context;Lbr/com/corridacerta/core/Analyzer$Rules;)V

    .line 944
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    .line 945
    const-string v1, "fuelPrice"

    invoke-direct {p0, v1}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v2

    double-to-float v2, v2

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    .line 946
    const-string v2, "kmPerL"

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v3

    double-to-float v3, v3

    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    .line 947
    const-string v2, "otherPerKm"

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v3

    double-to-float v3, v3

    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    .line 948
    const-string v2, "rentWeek"

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v3

    double-to-float v3, v3

    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    .line 949
    const-string v2, "franchiseKm"

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v3

    invoke-static {v3, v4}, Ljava/lang/Math;->round(D)J

    move-result-wide v3

    long-to-int v3, v3

    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    .line 950
    const-string v2, "excessPerKm"

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v3

    double-to-float v3, v3

    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    .line 951
    const-string v2, "minAfterFranchise"

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v3

    double-to-float v3, v3

    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    .line 952
    const-string v2, "weeklyGoal"

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v3

    invoke-static {v3, v4}, Ljava/lang/Math;->round(D)J

    move-result-wide v3

    long-to-int v3, v3

    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    .line 953
    const-string v2, "autoHideSec"

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v3

    invoke-static {v3, v4}, Ljava/lang/Math;->round(D)J

    move-result-wide v3

    long-to-int v3, v3

    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    iget-object v2, p0, Lbr/com/corridacerta/MainActivity;->checks:Ljava/util/Map;

    .line 954
    const-string v3, "voice"

    invoke-interface {v2, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Landroid/widget/CheckBox;

    invoke-virtual {v2}, Landroid/widget/CheckBox;->isChecked()Z

    move-result v2

    invoke-interface {v1, v3, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    iget-object v2, p0, Lbr/com/corridacerta/MainActivity;->checks:Ljava/util/Map;

    .line 955
    const-string v3, "vibrate"

    invoke-interface {v2, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Landroid/widget/CheckBox;

    invoke-virtual {v2}, Landroid/widget/CheckBox;->isChecked()Z

    move-result v2

    invoke-interface {v1, v3, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    .line 956
    const-string v2, "dailyGoal"

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v3

    invoke-static {v3, v4}, Ljava/lang/Math;->round(D)J

    move-result-wide v3

    long-to-int v3, v3

    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    iget-object v2, p0, Lbr/com/corridacerta/MainActivity;->checks:Ljava/util/Map;

    .line 957
    const-string v3, "bubble"

    invoke-interface {v2, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Landroid/widget/CheckBox;

    invoke-virtual {v2}, Landroid/widget/CheckBox;->isChecked()Z

    move-result v2

    invoke-interface {v1, v3, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    iget-object v2, p0, Lbr/com/corridacerta/MainActivity;->checks:Ljava/util/Map;

    .line 958
    const-string v3, "diag"

    invoke-interface {v2, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Landroid/widget/CheckBox;

    invoke-virtual {v2}, Landroid/widget/CheckBox;->isChecked()Z

    move-result v2

    invoke-interface {v1, v3, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    iget-object v2, p0, Lbr/com/corridacerta/MainActivity;->checks:Ljava/util/Map;

    .line 959
    const-string v3, "ocr"

    invoke-interface {v2, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Landroid/widget/CheckBox;

    invoke-virtual {v2}, Landroid/widget/CheckBox;->isChecked()Z

    move-result v2

    invoke-interface {v1, v3, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    iget-object v2, p0, Lbr/com/corridacerta/MainActivity;->checks:Ljava/util/Map;

    .line 960
    const-string v3, "autoAccept"

    invoke-interface {v2, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Landroid/widget/CheckBox;

    invoke-virtual {v2}, Landroid/widget/CheckBox;->isChecked()Z

    move-result v2

    invoke-interface {v1, v3, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object v1

    .line 961
    const-string v2, "autoAcceptKm"

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->val(Ljava/lang/String;)D

    move-result-wide v3

    double-to-float v3, v3

    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    const/4 v1, 0x4

    .line 962
    new-array v2, v1, [Ljava/lang/String;

    const-string v3, "uber"

    const/4 v4, 0x0

    aput-object v3, v2, v4

    const-string v3, "99"

    const/4 v5, 0x1

    aput-object v3, v2, v5

    const/4 v3, 0x2

    const-string v5, "indrive"

    aput-object v5, v2, v3

    const/4 v3, 0x3
    const-string v5, "rota77"
    aput-object v5, v2, v3
    :goto_0
    if-ge v4, v1, :cond_2

    aget-object v3, v2, v4

    .line 963
    new-instance v5, Ljava/lang/StringBuilder;

    const-string v6, "on_"

    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    iget-object v7, p0, Lbr/com/corridacerta/MainActivity;->checks:Ljava/util/Map;

    new-instance v8, Ljava/lang/StringBuilder;

    invoke-direct {v8, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v6

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v6

    invoke-interface {v7, v6}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Landroid/widget/CheckBox;

    invoke-virtual {v6}, Landroid/widget/CheckBox;->isChecked()Z

    move-result v6

    invoke-interface {v0, v5, v6}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    .line 964
    iget-object v5, p0, Lbr/com/corridacerta/MainActivity;->fields:Ljava/util/Map;

    new-instance v6, Ljava/lang/StringBuilder;

    const-string v7, "pkg_"

    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v6

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v6

    invoke-interface {v5, v6}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Landroid/widget/EditText;

    invoke-virtual {v5}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v5

    .line 965
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    move-result v6

    if-nez v6, :cond_1

    new-instance v6, Ljava/lang/StringBuilder;

    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-interface {v0, v3, v5}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    :cond_1
    add-int/lit8 v4, v4, 0x1

    goto :goto_0

    .line 967
    :cond_2
    const-string v1, "autoAcceptRota77"
    iget-object v2, p0, Lbr/com/corridacerta/MainActivity;->checks:Ljava/util/Map;
    invoke-interface {v2, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v2
    check-cast v2, Landroid/widget/CheckBox;
    invoke-virtual {v2}, Landroid/widget/CheckBox;->isChecked()Z
    move-result v2
    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;
    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 968
    const-string v0, "Ajustes salvos."

    invoke-direct {p0, v0}, Lbr/com/corridacerta/MainActivity;->toast(Ljava/lang/String;)V

    return-void

    .line 940
    :cond_3
    :goto_1
    const-string v0, "O valor do amarelo n\u00e3o pode ser maior que o do verde."

    invoke-direct {p0, v0}, Lbr/com/corridacerta/MainActivity;->toast(Ljava/lang/String;)V

    return-void
.end method

.method private secondaryButton(Ljava/lang/String;)Landroid/widget/TextView;
    .locals 3

    const v0, -0xb0a09

    .line 1164
    iget-object v1, p0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const/high16 v2, 0x41600000    # 14.0f

    invoke-direct {p0, p1, v2, v0, v1}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object p1

    const/16 v0, 0x11

    .line 1165
    invoke-virtual {p1, v0}, Landroid/widget/TextView;->setGravity(I)V

    const v0, -0xe1deda

    const/16 v1, 0xe

    .line 1166
    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v0

    invoke-virtual {p1, v0}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    return-object p1
.end method

.method private showDiagnostics()V
    .locals 9

    .line 972
    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "Servi\u00e7o: "

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 973
    sget-object v1, Lbr/com/corridacerta/CopilotService;->instance:Lbr/com/corridacerta/CopilotService;

    if-eqz v1, :cond_0

    const-string v1, "rodando"

    goto :goto_0

    :cond_0
    const-string v1, "parado \u2014 ative em Acessibilidade"

    :goto_0
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "\nLeituras de tela: "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 974
    sget-wide v1, Lbr/com/corridacerta/CopilotService;->scans:J

    invoke-virtual {v0, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "  \u00b7  ofertas reconhecidas: "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    sget-wide v2, Lbr/com/corridacerta/CopilotService;->offersSeen:J

    invoke-virtual {v1, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "\n"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 975
    sget-wide v1, Lbr/com/corridacerta/CopilotService;->lastScanTime:J

    const-wide/16 v3, 0x0

    cmp-long v1, v1, v3

    if-lez v1, :cond_1

    const-string v1, "\u00daltima leitura: h\u00e1 "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    .line 976
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v2

    sget-wide v4, Lbr/com/corridacerta/CopilotService;->lastScanTime:J

    sub-long/2addr v2, v4

    const-wide/16 v4, 0x3e8

    div-long/2addr v2, v4

    invoke-virtual {v1, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, " s\n"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 977
    :cond_1
    const-string v1, "\nApps vistos recentemente:\n"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 979
    sget-object v1, Lbr/com/corridacerta/CopilotService;->recentPackages:Ljava/util/LinkedHashSet;

    monitor-enter v1

    .line 980
    :try_start_0
    sget-object v2, Lbr/com/corridacerta/CopilotService;->recentPackages:Ljava/util/LinkedHashSet;

    invoke-virtual {v2}, Ljava/util/LinkedHashSet;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    const/16 v4, 0xa

    if-eqz v3, :cond_3

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ljava/lang/String;

    .line 981
    invoke-static {p0, v3}, Lbr/com/corridacerta/Store;->platformFor(Landroid/content/Context;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v5

    .line 982
    const-string v6, "\u2022 "

    invoke-virtual {v0, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v6

    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    if-eqz v5, :cond_2

    new-instance v6, Ljava/lang/StringBuilder;

    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    const-string v7, "  \u2190 "

    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v6

    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    goto :goto_2

    :cond_2
    const-string v5, ""

    :goto_2
    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    goto :goto_1

    .line 984
    :cond_3
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 985
    const-string v1, "Acionamentos autom\u00e1ticos: "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    sget-wide v2, Lbr/com/corridacerta/CopilotService;->autoAccepted:J

    invoke-virtual {v1, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v1

    .line 986
    sget-object v2, Lbr/com/corridacerta/CopilotService;->lastAutoAccept:Ljava/lang/String;

    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-eqz v2, :cond_4

    const-string v2, ""

    goto :goto_3

    :cond_4
    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "  (\u00faltimo "

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    sget-object v3, Lbr/com/corridacerta/CopilotService;->lastAutoAccept:Ljava/lang/String;

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, ")"

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    :goto_3
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "\nOfertas pelo texto: "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 987
    sget-wide v1, Lbr/com/corridacerta/CopilotService;->a11yOffers:J

    invoke-virtual {v0, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "  \u00b7  pela imagem: "

    .line 988
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    sget-wide v2, Lbr/com/corridacerta/CopilotService;->ocrOffers:J

    invoke-virtual {v1, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "  \u00b7  leituras de imagem: "

    .line 989
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    sget-wide v2, Lbr/com/corridacerta/CopilotService;->ocrRuns:J

    invoke-virtual {v1, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "\n"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 990
    sget-object v1, Lbr/com/corridacerta/CopilotService;->lastOcrError:Ljava/lang/String;

    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v1

    if-nez v1, :cond_5

    const-string v1, "Erro imagem: "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    sget-object v2, Lbr/com/corridacerta/CopilotService;->lastOcrError:Ljava/lang/String;

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "\n"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 991
    :cond_5
    const-string v1, "Janelas: "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    sget-object v2, Lbr/com/corridacerta/CopilotService;->lastWindows:Ljava/lang/String;

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "\nTexto da \u00faltima oferta reconhecida:\n"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 993
    sget-object v1, Lbr/com/corridacerta/CopilotService;->lastOfferRaw:Ljava/lang/String;

    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v1

    if-eqz v1, :cond_6

    const-string v1, "(nenhuma)"

    goto :goto_4

    :cond_6
    sget-object v1, Lbr/com/corridacerta/CopilotService;->lastOfferRaw:Ljava/lang/String;

    :goto_4
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "\n\n\u00daltima tela com \"Aceitar\" (texto):\n"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 995
    sget-object v1, Lbr/com/corridacerta/CopilotService;->lastOfferScreen:Ljava/lang/String;

    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v1

    if-eqz v1, :cond_7

    const-string v1, "(nenhuma)"

    goto :goto_5

    :cond_7
    sget-object v1, Lbr/com/corridacerta/CopilotService;->lastOfferScreen:Ljava/lang/String;

    :goto_5
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "\n\n\u00daltima leitura por imagem:\n"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 996
    sget-object v1, Lbr/com/corridacerta/CopilotService;->lastOcrText:Ljava/lang/String;

    .line 997
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    const/4 v3, 0x0

    if-eqz v2, :cond_8

    const-string v1, "(nenhuma)"

    goto :goto_6

    :cond_8
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    move-result v2

    const/16 v5, 0x4b0

    if-le v2, v5, :cond_9

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v1, v3, v5}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "\u2026"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    :cond_9
    :goto_6
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, "\n\n\u00daltimo texto lido com R$:\n"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 999
    sget-object v1, Lbr/com/corridacerta/CopilotService;->lastCapture:Ljava/lang/String;

    .line 1000
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-eqz v2, :cond_a

    const-string v2, "(nada ainda \u2014 abra o Uber ou a 99 e espere uma oferta)"

    goto :goto_7

    :cond_a
    move-object v2, v1

    :goto_7
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1001
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    const/4 v5, 0x0

    const/4 v6, 0x1

    if-nez v2, :cond_d

    .line 1002
    invoke-virtual {v1, v4}, Ljava/lang/String;->indexOf(I)I

    move-result v2

    const/16 v4, 0x5d

    .line 1003
    invoke-virtual {v1, v4}, Ljava/lang/String;->indexOf(I)I

    move-result v4

    invoke-static {v6, v4}, Ljava/lang/Math;->max(II)I

    move-result v4

    invoke-virtual {v1, v6, v4}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v4

    if-lez v2, :cond_b

    add-int/2addr v2, v6

    .line 1004
    invoke-virtual {v1, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    move-result-object v1

    const-string v2, "\n"

    invoke-virtual {v1, v2}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    move-result-object v1

    invoke-static {v4, v1}, Lbr/com/corridacerta/core/OfferParser;->parse(Ljava/lang/String;Ljava/util/List;)Lbr/com/corridacerta/core/Offer;

    move-result-object v1

    goto :goto_8

    :cond_b
    move-object v1, v5

    .line 1005
    :goto_8
    const-string v2, "\n\nResultado: "

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    if-nez v1, :cond_c

    const-string v1, "n\u00e3o reconhecido como oferta"

    goto :goto_9

    .line 1007
    :cond_c
    new-instance v4, Ljava/lang/StringBuilder;

    const-string v7, "R$ "

    invoke-direct {v4, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-wide v7, v1, Lbr/com/corridacerta/core/Offer;->price:D

    .line 1006
    invoke-static {v7, v8}, Lbr/com/corridacerta/core/Analyzer;->money(D)Ljava/lang/String;

    move-result-object v7

    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    const-string v7, " \u00b7 busca "

    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    iget-wide v7, v1, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    invoke-static {v7, v8, v6}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v7

    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    const-string v7, " km/"

    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    iget-wide v7, v1, Lbr/com/corridacerta/core/Offer;->pickupMin:D

    invoke-static {v7, v8, v3}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v7

    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    const-string v7, " min \u00b7 viagem "

    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    iget-wide v7, v1, Lbr/com/corridacerta/core/Offer;->tripKm:D

    .line 1007
    invoke-static {v7, v8, v6}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v7

    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    const-string v7, " km/"

    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    iget-wide v7, v1, Lbr/com/corridacerta/core/Offer;->tripMin:D

    invoke-static {v7, v8, v3}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v4, " min \u00b7 nota "

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    iget-wide v7, v1, Lbr/com/corridacerta/core/Offer;->rating:D

    const/4 v1, 0x2

    invoke-static {v7, v8, v1}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    .line 1005
    :goto_9
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1009
    :cond_d
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    const v1, -0xb0a09

    const/high16 v2, 0x41400000    # 12.0f

    .line 1010
    invoke-direct {p0, v0, v2, v1, v5}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v1

    .line 1011
    invoke-virtual {v1, v6}, Landroid/widget/TextView;->setTextIsSelectable(Z)V

    const/high16 v3, 0x41a00000    # 20.0f

    .line 1012
    invoke-direct {p0, v3}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v4

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v6

    invoke-direct {p0, v3}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v3

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v2

    invoke-virtual {v1, v4, v6, v3, v2}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 1013
    new-instance v2, Landroid/widget/ScrollView;

    invoke-direct {v2, p0}, Landroid/widget/ScrollView;-><init>(Landroid/content/Context;)V

    .line 1014
    invoke-virtual {v2, v1}, Landroid/widget/ScrollView;->addView(Landroid/view/View;)V

    .line 1015
    new-instance v1, Landroid/app/AlertDialog$Builder;

    invoke-direct {v1, p0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    const-string v3, "Diagn\u00f3stico"

    .line 1016
    invoke-virtual {v1, v3}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v1

    .line 1017
    invoke-virtual {v1, v2}, Landroid/app/AlertDialog$Builder;->setView(Landroid/view/View;)Landroid/app/AlertDialog$Builder;

    move-result-object v1

    const-string v2, "Copiar"

    new-instance v3, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda9;

    invoke-direct {v3, p0, v0}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda9;-><init>(Lbr/com/corridacerta/MainActivity;Ljava/lang/String;)V

    .line 1018
    invoke-virtual {v1, v2, v3}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object v1

    const-string v2, "Enviar"

    new-instance v3, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda10;

    invoke-direct {v3, p0, v0}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda10;-><init>(Lbr/com/corridacerta/MainActivity;Ljava/lang/String;)V

    .line 1023
    invoke-virtual {v1, v2, v3}, Landroid/app/AlertDialog$Builder;->setNeutralButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    const-string v1, "Fechar"

    .line 1029
    invoke-virtual {v0, v1, v5}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    invoke-virtual {v0}, Landroid/app/AlertDialog$Builder;->show()Landroid/app/AlertDialog;

    return-void

    :catchall_0
    move-exception v0

    .line 984
    :try_start_1
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    throw v0
.end method

.method private showTab(I)V
    .locals 7

    .line 113
    iput p1, p0, Lbr/com/corridacerta/MainActivity;->tab:I

    const/4 v0, 0x0

    move v1, v0

    .line 114
    :goto_0
    iget-object v2, p0, Lbr/com/corridacerta/MainActivity;->navItems:Ljava/util/List;

    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v2

    if-ge v1, v2, :cond_2

    .line 115
    iget-object v2, p0, Lbr/com/corridacerta/MainActivity;->navItems:Ljava/util/List;

    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Landroid/widget/TextView;

    if-ne v1, p1, :cond_0

    const v3, -0xdd3aa2

    goto :goto_1

    :cond_0
    const v3, -0x756f66

    .line 116
    :goto_1
    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setTextColor(I)V

    if-ne v1, p1, :cond_1

    const v3, 0x1a22c55e

    const/16 v4, 0xe

    .line 117
    invoke-direct {p0, v3, v4}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v3

    goto :goto_2

    :cond_1
    const/4 v3, 0x0

    :goto_2
    invoke-virtual {v2, v3}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    add-int/lit8 v1, v1, 0x1

    goto :goto_0

    .line 119
    :cond_2
    iget-object v1, p0, Lbr/com/corridacerta/MainActivity;->content:Landroid/widget/FrameLayout;

    invoke-virtual {v1}, Landroid/widget/FrameLayout;->removeAllViews()V

    .line 120
    new-instance v1, Landroid/widget/ScrollView;

    invoke-direct {v1, p0}, Landroid/widget/ScrollView;-><init>(Landroid/content/Context;)V

    .line 121
    invoke-virtual {v1, v0}, Landroid/widget/ScrollView;->setVerticalScrollBarEnabled(Z)V

    .line 122
    new-instance v0, Landroid/widget/LinearLayout;

    invoke-direct {v0, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v2, 0x1

    .line 123
    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->setOrientation(I)V

    const/high16 v3, 0x41900000    # 18.0f

    .line 124
    invoke-direct {p0, v3}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v4

    const/high16 v5, 0x41b00000    # 22.0f

    invoke-direct {p0, v5}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v5

    invoke-direct {p0, v3}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v3

    const/high16 v6, 0x41e00000    # 28.0f

    invoke-direct {p0, v6}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v6

    invoke-virtual {v0, v4, v5, v3, v6}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 125
    invoke-virtual {v1, v0}, Landroid/widget/ScrollView;->addView(Landroid/view/View;)V

    .line 126
    iget-object v3, p0, Lbr/com/corridacerta/MainActivity;->content:Landroid/widget/FrameLayout;

    invoke-virtual {v3, v1}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    if-nez p1, :cond_3

    .line 127
    invoke-direct {p0, v0}, Lbr/com/corridacerta/MainActivity;->buildToday(Landroid/widget/LinearLayout;)V

    goto :goto_3

    :cond_3
    if-ne p1, v2, :cond_4

    .line 128
    invoke-direct {p0, v0}, Lbr/com/corridacerta/MainActivity;->buildAnalysis(Landroid/widget/LinearLayout;)V

    goto :goto_3

    :cond_4
    const/4 v1, 0x2

    if-ne p1, v1, :cond_5

    .line 129
    invoke-direct {p0, v0}, Lbr/com/corridacerta/MainActivity;->buildHistory(Landroid/widget/LinearLayout;)V

    goto :goto_3

    .line 130
    :cond_5
    invoke-direct {p0, v0}, Lbr/com/corridacerta/MainActivity;->buildSettings(Landroid/widget/LinearLayout;)V

    :goto_3
    return-void
.end method

.method private smallButton(Ljava/lang/String;)Landroid/widget/TextView;
    .locals 5

    const v0, -0xb0a09

    .line 1171
    iget-object v1, p0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const/high16 v2, 0x41500000    # 13.0f

    invoke-direct {p0, p1, v2, v0, v1}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object p1

    const v0, -0xe1deda

    const/16 v1, 0xc

    .line 1172
    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v0

    invoke-virtual {p1, v0}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    const/high16 v0, 0x41600000    # 14.0f

    .line 1173
    invoke-direct {p0, v0}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v1

    const/high16 v2, 0x41000000    # 8.0f

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v3

    invoke-direct {p0, v0}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v0

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v4

    invoke-virtual {p1, v1, v3, v0, v4}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 1174
    new-instance v0, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v1, -0x2

    invoke-direct {v0, v1, v1}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    .line 1175
    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v1

    iput v1, v0, Landroid/widget/LinearLayout$LayoutParams;->leftMargin:I

    .line 1176
    invoke-virtual {p1, v0}, Landroid/widget/TextView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    return-object p1
.end method

.method private space(Landroid/widget/LinearLayout;I)V
    .locals 3

    .line 1064
    new-instance v0, Landroid/view/View;

    invoke-direct {v0, p0}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    int-to-float p2, p2

    invoke-direct {p0, p2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result p2

    const/4 v2, 0x1

    invoke-direct {v1, v2, p2}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {p1, v0, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-void
.end method

.method private textField(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
    .locals 1

    const/16 v0, 0xe

    .line 1240
    invoke-direct {p0, p1, p2, v0}, Lbr/com/corridacerta/MainActivity;->label(Landroid/widget/LinearLayout;Ljava/lang/String;I)V

    .line 1241
    invoke-direct {p0, p4}, Lbr/com/corridacerta/MainActivity;->input(Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object p2

    const p4, 0x80001

    .line 1242
    invoke-virtual {p2, p4}, Landroid/widget/EditText;->setInputType(I)V

    .line 1243
    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 1244
    iget-object p1, p0, Lbr/com/corridacerta/MainActivity;->fields:Ljava/util/Map;

    invoke-interface {p1, p3, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    return-void
.end method

.method private toast(Ljava/lang/String;)V
    .locals 1

    const/4 v0, 0x0

    .line 1285
    invoke-static {p0, p1, v0}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object p1

    invoke-virtual {p1}, Landroid/widget/Toast;->show()V

    return-void
.end method

.method private tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;
    .locals 1

    .line 1055
    new-instance v0, Landroid/widget/TextView;

    invoke-direct {v0, p0}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V

    .line 1056
    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 1057
    invoke-virtual {v0, p2}, Landroid/widget/TextView;->setTextSize(F)V

    .line 1058
    invoke-virtual {v0, p3}, Landroid/widget/TextView;->setTextColor(I)V

    if-eqz p4, :cond_0

    .line 1059
    invoke-virtual {v0, p4}, Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;)V

    :cond_0
    return-object v0
.end method

.method private val(Ljava/lang/String;)D
    .locals 2

    .line 1033
    iget-object v0, p0, Lbr/com/corridacerta/MainActivity;->fields:Ljava/util/Map;

    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Landroid/widget/EditText;

    const-wide/16 v0, 0x0

    if-nez p1, :cond_0

    return-wide v0

    .line 1035
    :cond_0
    invoke-virtual {p1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Lbr/com/corridacerta/core/OfferParser;->num(Ljava/lang/String;)Ljava/lang/Double;

    move-result-object p1

    if-nez p1, :cond_1

    goto :goto_0

    .line 1036
    :cond_1
    invoke-virtual {p1}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v0

    :goto_0
    return-wide v0
.end method

.method private verdictBar(III)Landroid/view/View;
    .locals 9

    .line 1114
    new-instance v0, Landroid/widget/LinearLayout;

    invoke-direct {v0, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const v1, -0xe1deda

    const/4 v2, 0x6

    .line 1115
    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    add-int v1, p1, p2

    add-int/2addr v1, p3

    const/4 v3, 0x1

    .line 1116
    invoke-static {v3, v1}, Ljava/lang/Math;->max(II)I

    move-result v1

    const v4, -0xdd3aa2

    .line 1117
    filled-new-array {p1, v4}, [I

    move-result-object p1

    const v4, -0x533eb

    filled-new-array {p2, v4}, [I

    move-result-object p2

    const v4, -0x10bbbc

    filled-new-array {p3, v4}, [I

    move-result-object p3

    filled-new-array {p1, p2, p3}, [[I

    move-result-object p1

    const/4 p2, 0x0

    move p3, p2

    :goto_0
    const/4 v4, -0x1

    const/4 v5, 0x3

    if-ge p3, v5, :cond_1

    .line 1118
    aget-object v5, p1, p3

    .line 1119
    aget v6, v5, p2

    if-nez v6, :cond_0

    goto :goto_1

    .line 1120
    :cond_0
    new-instance v6, Landroid/view/View;

    invoke-direct {v6, p0}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    .line 1121
    aget v7, v5, v3

    invoke-direct {p0, v7, v2}, Lbr/com/corridacerta/MainActivity;->rounded(II)Landroid/graphics/drawable/GradientDrawable;

    move-result-object v7

    invoke-virtual {v6, v7}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 1122
    new-instance v7, Landroid/widget/LinearLayout$LayoutParams;

    aget v5, v5, p2

    int-to-float v5, v5

    int-to-float v8, v1

    div-float/2addr v5, v8

    invoke-direct {v7, p2, v4, v5}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    const/high16 v4, 0x3f800000    # 1.0f

    .line 1123
    invoke-direct {p0, v4}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v5

    invoke-direct {p0, v4}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v4

    invoke-virtual {v7, v5, p2, v4, p2}, Landroid/widget/LinearLayout$LayoutParams;->setMargins(IIII)V

    .line 1124
    invoke-virtual {v0, v6, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    :goto_1
    add-int/lit8 p3, p3, 0x1

    goto :goto_0

    .line 1126
    :cond_1
    new-instance p1, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 p2, 0x41400000    # 12.0f

    invoke-direct {p0, p2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result p2

    invoke-direct {p1, v4, p2}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {v0, p1}, Landroid/widget/LinearLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    return-object v0
.end method

.method private weight()Landroid/widget/LinearLayout$LayoutParams;
    .locals 4

    .line 1051
    new-instance v0, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v1, -0x2

    const/high16 v2, 0x3f800000    # 1.0f

    const/4 v3, 0x0

    invoke-direct {v0, v3, v1, v2}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    return-object v0
.end method


# virtual methods
.method protected onActivityResult(IILandroid/content/Intent;)V
    .locals 1

    .line 787
    invoke-super {p0, p1, p2, p3}, Landroid/app/Activity;->onActivityResult(IILandroid/content/Intent;)V

    const/16 v0, 0x2a

    if-ne p1, v0, :cond_3

    const/4 p1, -0x1

    if-ne p2, p1, :cond_3

    if-eqz p3, :cond_3

    .line 788
    invoke-virtual {p3}, Landroid/content/Intent;->getData()Landroid/net/Uri;

    move-result-object p1

    if-eqz p1, :cond_3

    iget-object p1, p0, Lbr/com/corridacerta/MainActivity;->pendingCsv:Ljava/lang/String;

    if-eqz p1, :cond_3

    .line 789
    :try_start_0
    invoke-virtual {p0}, Lbr/com/corridacerta/MainActivity;->getContentResolver()Landroid/content/ContentResolver;

    move-result-object p1

    invoke-virtual {p3}, Landroid/content/Intent;->getData()Landroid/net/Uri;

    move-result-object p2

    invoke-virtual {p1, p2}, Landroid/content/ContentResolver;->openOutputStream(Landroid/net/Uri;)Ljava/io/OutputStream;

    move-result-object p1
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    if-eqz p1, :cond_0

    .line 790
    :try_start_1
    iget-object p2, p0, Lbr/com/corridacerta/MainActivity;->pendingCsv:Ljava/lang/String;

    sget-object p3, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-virtual {p2, p3}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    move-result-object p2

    invoke-virtual {p1, p2}, Ljava/io/OutputStream;->write([B)V

    .line 791
    :cond_0
    const-string p2, "Planilha salva."

    invoke-direct {p0, p2}, Lbr/com/corridacerta/MainActivity;->toast(Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    if-eqz p1, :cond_2

    .line 792
    :try_start_2
    invoke-virtual {p1}, Ljava/io/OutputStream;->close()V
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0

    goto :goto_1

    :catchall_0
    move-exception p2

    if-eqz p1, :cond_1

    .line 789
    :try_start_3
    invoke-virtual {p1}, Ljava/io/OutputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    goto :goto_0

    :catchall_1
    move-exception p1

    :try_start_4
    invoke-virtual {p2, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :cond_1
    :goto_0
    throw p2
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0

    :catch_0
    move-exception p1

    .line 793
    new-instance p2, Ljava/lang/StringBuilder;

    const-string p3, "N\u00e3o consegui salvar: "

    invoke-direct {p2, p3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p1}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-direct {p0, p1}, Lbr/com/corridacerta/MainActivity;->toast(Ljava/lang/String;)V

    :cond_2
    :goto_1
    const/4 p1, 0x0

    .line 795
    iput-object p1, p0, Lbr/com/corridacerta/MainActivity;->pendingCsv:Ljava/lang/String;

    :cond_3
    return-void
.end method

.method protected onCreate(Landroid/os/Bundle;)V
    .locals 14

    .line 72
    invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V
    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->redirectLauncher(Landroid/app/Activity;)Z
    move-result v0
    if-eqz v0, :legacy_activity_requested
    return-void
    :legacy_activity_requested


    .line 73
    const-string p1, "sans-serif-medium"

    const/4 v0, 0x0

    invoke-static {p1, v0}, Landroid/graphics/Typeface;->create(Ljava/lang/String;I)Landroid/graphics/Typeface;

    move-result-object p1

    iput-object p1, p0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    .line 74
    const-string p1, "sans-serif-black"

    invoke-static {p1, v0}, Landroid/graphics/Typeface;->create(Ljava/lang/String;I)Landroid/graphics/Typeface;

    move-result-object p1

    iput-object p1, p0, Lbr/com/corridacerta/MainActivity;->heavy:Landroid/graphics/Typeface;

    .line 75
    invoke-virtual {p0}, Lbr/com/corridacerta/MainActivity;->getWindow()Landroid/view/Window;

    move-result-object p1

    const v1, -0xf5f4f3

    invoke-virtual {p1, v1}, Landroid/view/Window;->setStatusBarColor(I)V

    .line 76
    invoke-virtual {p0}, Lbr/com/corridacerta/MainActivity;->getWindow()Landroid/view/Window;

    move-result-object p1

    const v2, -0xeae8e5

    invoke-virtual {p1, v2}, Landroid/view/Window;->setNavigationBarColor(I)V

    .line 78
    new-instance p1, Landroid/widget/LinearLayout;

    invoke-direct {p1, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v3, 0x1

    .line 79
    invoke-virtual {p1, v3}, Landroid/widget/LinearLayout;->setOrientation(I)V

    .line 80
    invoke-virtual {p1, v1}, Landroid/widget/LinearLayout;->setBackgroundColor(I)V

    .line 82
    new-instance v1, Landroid/widget/FrameLayout;

    invoke-direct {v1, p0}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    iput-object v1, p0, Lbr/com/corridacerta/MainActivity;->content:Landroid/widget/FrameLayout;

    .line 83
    new-instance v4, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v5, -0x1

    const/high16 v6, 0x3f800000    # 1.0f

    invoke-direct {v4, v5, v0, v6}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {p1, v1, v4}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 85
    new-instance v1, Landroid/widget/LinearLayout;

    invoke-direct {v1, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 86
    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->setBackgroundColor(I)V

    const/high16 v2, 0x41000000    # 8.0f

    .line 87
    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v4

    const/high16 v7, 0x40c00000    # 6.0f

    invoke-direct {p0, v7}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v8

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v9

    invoke-direct {p0, v7}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v7

    invoke-virtual {v1, v4, v8, v9, v7}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    const/4 v4, 0x4

    .line 88
    new-array v7, v4, [[Ljava/lang/String;

    const/4 v8, 0x2

    new-array v9, v8, [Ljava/lang/String;

    const-string v10, "\u25c9"

    aput-object v10, v9, v0

    const-string v10, "Hoje"

    aput-object v10, v9, v3

    aput-object v9, v7, v0

    new-array v9, v8, [Ljava/lang/String;

    const-string v10, "\u25a6"

    aput-object v10, v9, v0

    const-string v10, "An\u00e1lise"

    aput-object v10, v9, v3

    aput-object v9, v7, v3

    new-array v9, v8, [Ljava/lang/String;

    const-string v10, "\u2630"

    aput-object v10, v9, v0

    const-string v10, "Hist\u00f3rico"

    aput-object v10, v9, v3

    aput-object v9, v7, v8

    new-array v8, v8, [Ljava/lang/String;

    const-string v9, "\u2699"

    aput-object v9, v8, v0

    const-string v9, "Ajustes"

    aput-object v9, v8, v3

    const/4 v9, 0x3

    aput-object v8, v7, v9

    move v8, v0

    :goto_0
    const/4 v9, -0x2

    if-ge v8, v4, :cond_0

    .line 91
    new-instance v10, Ljava/lang/StringBuilder;

    invoke-direct {v10}, Ljava/lang/StringBuilder;-><init>()V

    aget-object v11, v7, v8

    aget-object v11, v11, v0

    invoke-virtual {v10, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v10

    const-string v11, "\n"

    invoke-virtual {v10, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v10

    aget-object v11, v7, v8

    aget-object v11, v11, v3

    invoke-virtual {v10, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v10

    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v10

    const v11, -0x756f66

    iget-object v12, p0, Lbr/com/corridacerta/MainActivity;->medium:Landroid/graphics/Typeface;

    const/high16 v13, 0x41400000    # 12.0f

    invoke-direct {p0, v10, v13, v11, v12}, Lbr/com/corridacerta/MainActivity;->tv(Ljava/lang/String;FILandroid/graphics/Typeface;)Landroid/widget/TextView;

    move-result-object v10

    const/16 v11, 0x11

    .line 92
    invoke-virtual {v10, v11}, Landroid/widget/TextView;->setGravity(I)V

    const/high16 v11, 0x40000000    # 2.0f

    .line 93
    invoke-direct {p0, v11}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v11

    int-to-float v11, v11

    invoke-virtual {v10, v11, v6}, Landroid/widget/TextView;->setLineSpacing(FF)V

    .line 94
    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v11

    invoke-direct {p0, v2}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v12

    invoke-virtual {v10, v0, v11, v0, v12}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 95
    new-instance v11, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda16;

    invoke-direct {v11, p0, v8}, Lbr/com/corridacerta/MainActivity$$ExternalSyntheticLambda16;-><init>(Lbr/com/corridacerta/MainActivity;I)V

    invoke-virtual {v10, v11}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 96
    iget-object v11, p0, Lbr/com/corridacerta/MainActivity;->navItems:Ljava/util/List;

    invoke-interface {v11, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 97
    new-instance v11, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v11, v0, v9, v6}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    const/high16 v9, 0x40800000    # 4.0f

    .line 98
    invoke-direct {p0, v9}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v12

    iput v12, v11, Landroid/widget/LinearLayout$LayoutParams;->leftMargin:I

    .line 99
    invoke-direct {p0, v9}, Lbr/com/corridacerta/MainActivity;->dp(F)I

    move-result v9

    iput v9, v11, Landroid/widget/LinearLayout$LayoutParams;->rightMargin:I

    .line 100
    invoke-virtual {v1, v10, v11}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    add-int/lit8 v8, v8, 0x1

    goto :goto_0

    .line 102
    :cond_0
    new-instance v0, Landroid/widget/LinearLayout$LayoutParams;

    invoke-direct {v0, v5, v9}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {p1, v1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 103
    invoke-virtual {p0, p1}, Lbr/com/corridacerta/MainActivity;->setContentView(Landroid/view/View;)V

    return-void
.end method

.method protected onResume()V
    .locals 1

    .line 108
    invoke-super {p0}, Landroid/app/Activity;->onResume()V

    .line 109
    iget v0, p0, Lbr/com/corridacerta/MainActivity;->tab:I

    invoke-direct {p0, v0}, Lbr/com/corridacerta/MainActivity;->showTab(I)V

    return-void
.end method

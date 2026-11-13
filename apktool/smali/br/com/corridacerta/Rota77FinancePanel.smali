.class public final Lbr/com/corridacerta/Rota77FinancePanel;
.super Ljava/lang/Object;
.source "Rota77FinancePanel.java"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lbr/com/corridacerta/Rota77FinancePanel$DateAction;
    }
.end annotation


# static fields
.field private static final GREEN:I = -0x9c194b

.field private static final MUTED:I = -0x655446

.field private static final TEXT:I = -0xc0805


# instance fields
.field private final a:Landroid/app/Activity;

.field private final book:Lbr/com/corridacerta/Rota77Finance;

.field private final ledger:Lbr/com/corridacerta/Rota77Ledger;

.field private page:Landroid/widget/LinearLayout;

.field private refresh:Ljava/lang/Runnable;

.field private selected:Ljava/lang/String;


# direct methods
.method public constructor <init>(Landroid/app/Activity;Lbr/com/corridacerta/Rota77Ledger;)V
    .locals 6

    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    iput-object p2, p0, Lbr/com/corridacerta/Rota77FinancePanel;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    invoke-static {v0, v1}, Lbr/com/corridacerta/Rota77Ledger;->day(J)Ljava/lang/String;

    move-result-object p2

    iput-object p2, p0, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    new-instance p2, Lbr/com/corridacerta/Rota77Finance;

    invoke-virtual {p1}, Landroid/app/Activity;->getFilesDir()Ljava/io/File;

    move-result-object v1

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v2

    invoke-static {p1}, Lbr/com/corridacerta/Rota77App;->fee(Landroid/content/Context;)J

    move-result-wide v4

    move-object v0, p2

    invoke-direct/range {v0 .. v5}, Lbr/com/corridacerta/Rota77Finance;-><init>(Ljava/io/File;JJ)V

    iput-object p2, p0, Lbr/com/corridacerta/Rota77FinancePanel;->book:Lbr/com/corridacerta/Rota77Finance;

    iget-object p1, p0, Lbr/com/corridacerta/Rota77FinancePanel;->book:Lbr/com/corridacerta/Rota77Finance;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    invoke-static {v0, v1}, Lbr/com/corridacerta/Rota77Ledger;->day(J)Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p1, p2}, Lbr/com/corridacerta/Rota77Finance;->importRequestedWeek(Ljava/lang/String;)V

    return-void
.end method

.method private amount(J)Ljava/lang/String;
    .locals 3

    .line 36
    sget-object v0, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    long-to-double p1, p1

    const-wide/high16 v1, 0x4059000000000000L    # 100.0

    div-double/2addr p1, v1

    invoke-static {p1, p2}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object p1

    filled-new-array {p1}, [Ljava/lang/Object;

    move-result-object p1

    const-string p2, "%.2f"

    invoke-static {v0, p2, p1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p1

    const/16 p2, 0x2e

    const/16 v0, 0x2c

    invoke-virtual {p1, p2, v0}, Ljava/lang/String;->replace(CC)Ljava/lang/String;

    move-result-object p1

    return-object p1
.end method

.method private bg()Landroid/graphics/drawable/GradientDrawable;
    .locals 2

    .line 9
    new-instance v0, Landroid/graphics/drawable/GradientDrawable;

    invoke-direct {v0}, Landroid/graphics/drawable/GradientDrawable;-><init>()V

    const v1, -0xeae1d8

    invoke-virtual {v0, v1}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    const/16 v1, 0x14

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result v1

    int-to-float v1, v1

    invoke-virtual {v0, v1}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V

    return-object v0
.end method

.method private button(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/Runnable;)V
    .locals 4

    .line 13
    const/16 v0, 0xf

    const v1, -0x9c194b

    invoke-direct {p0, p2, v0, v1}, Lbr/com/corridacerta/Rota77FinancePanel;->text(Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object p2

    const/16 v0, 0x11

    invoke-virtual {p2, v0}, Landroid/widget/TextView;->setGravity(I)V

    const/16 v0, 0x30

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result v0

    invoke-virtual {p2, v0}, Landroid/widget/TextView;->setMinHeight(I)V

    const/16 v0, 0x8

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result v1

    const/16 v2, 0xc

    invoke-direct {p0, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result v3

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result v0

    invoke-direct {p0, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result v2

    invoke-virtual {p2, v1, v3, v0, v2}, Landroid/widget/TextView;->setPadding(IIII)V

    new-instance v0, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v1, -0x1

    const/4 v2, -0x2

    invoke-direct {v0, v1, v2}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {p1, p2, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    new-instance p1, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda23;

    invoke-direct {p1, p0, p3}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda23;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;Ljava/lang/Runnable;)V

    invoke-virtual {p2, p1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    return-void
.end method

.method private card(Ljava/lang/String;)Landroid/widget/LinearLayout;
    .locals 6

    .line 10
    new-instance v0, Landroid/widget/LinearLayout;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-direct {v0, v1}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v1, 0x1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setOrientation(I)V

    const/16 v2, 0x12

    invoke-direct {p0, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result v3

    const/16 v4, 0x10

    invoke-direct {p0, v4}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result v5

    invoke-direct {p0, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result v2

    invoke-direct {p0, v4}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result v4

    invoke-virtual {v0, v3, v5, v2, v4}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77FinancePanel;->bg()Landroid/graphics/drawable/GradientDrawable;

    move-result-object v2

    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    new-instance v2, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v3, -0x1

    const/4 v4, -0x2

    invoke-direct {v2, v3, v4}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/16 v3, 0xc

    invoke-direct {p0, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result v3

    iput v3, v2, Landroid/widget/LinearLayout$LayoutParams;->bottomMargin:I

    iget-object v3, p0, Lbr/com/corridacerta/Rota77FinancePanel;->page:Landroid/widget/LinearLayout;

    invoke-virtual {v3, v0, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    const/16 v2, 0x11

    const v3, -0xc0805

    invoke-direct {p0, p1, v2, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->text(Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object p1

    const/4 v2, 0x0

    invoke-virtual {p1, v2, v1}, Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;I)V

    invoke-virtual {v0, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-object v0
.end method

.method private decimal(Landroid/widget/EditText;)D
    .locals 2

    .line 37
    invoke-virtual {p1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object p1

    const/16 v0, 0x2c

    const/16 v1, 0x2e

    invoke-virtual {p1, v0, v1}, Ljava/lang/String;->replace(CC)Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    move-result-wide v0

    invoke-static {v0, v1}, Lbr/com/corridacerta/Rota77Ledger;->validKm(D)Z

    move-result p1

    if-eqz p1, :cond_0

    return-wide v0

    :cond_0
    new-instance p1, Ljava/lang/IllegalArgumentException;

    const-string v0, "Confere a quilometragem ou consumo"

    invoke-direct {p1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw p1
.end method

.method private dp(I)I
    .locals 1

    .line 7
    int-to-float p1, p1

    iget-object v0, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-virtual {v0}, Landroid/app/Activity;->getResources()Landroid/content/res/Resources;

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
    .locals 12

    .line 40
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    invoke-static {v0, v1}, Lbr/com/corridacerta/Rota77Ledger;->day(J)Ljava/lang/String;

    move-result-object v6

    iget-object v0, p0, Lbr/com/corridacerta/Rota77FinancePanel;->book:Lbr/com/corridacerta/Rota77Finance;

    invoke-virtual {v0, v6}, Lbr/com/corridacerta/Rota77Finance;->profile(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v0

    new-instance v1, Landroid/widget/LinearLayout;

    iget-object v2, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-direct {v1, v2}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v2, 0x1

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->setOrientation(I)V

    const v2, -0x80504

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->setBackgroundColor(I)V

    const/16 v2, 0x10

    invoke-direct {p0, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result v3

    invoke-direct {p0, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result v2

    const/4 v4, 0x0

    invoke-virtual {v1, v3, v4, v2, v4}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    const-string v2, "weekly_cents"

    invoke-virtual {v0, v2}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v2

    invoke-direct {p0, v2, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->amount(J)Ljava/lang/String;

    move-result-object v2

    const-string v3, "Aluguel por semana"

    invoke-direct {p0, v1, v3, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v8

    const-string v2, "tank_cents"

    invoke-virtual {v0, v2}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v2

    invoke-direct {p0, v2, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->amount(J)Ljava/lang/String;

    move-result-object v2

    const-string v3, "Valor pago no tanque"

    invoke-direct {p0, v1, v3, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v9

    const-string v2, "tank_litres"

    invoke-virtual {v0, v2}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v2

    invoke-direct {p0, v2, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->num(D)Ljava/lang/String;

    move-result-object v2

    const-string v3, "Litros desse abastecimento"

    invoke-direct {p0, v1, v3, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v10

    const-string v2, "tank_km"

    invoke-virtual {v0, v2}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v2

    invoke-direct {p0, v2, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->num(D)Ljava/lang/String;

    move-result-object v2

    const-string v3, "Km feitos com esse abastecimento"

    invoke-direct {p0, v1, v3, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v11

    const-string v2, "monthly_cents"

    invoke-virtual {v0, v2}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v2

    invoke-direct {p0, v2, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->amount(J)Ljava/lang/String;

    move-result-object v0

    const-string v2, "Mensalidade do Rota"

    invoke-direct {p0, v1, v2, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v5

    iget-object v0, p0, Lbr/com/corridacerta/Rota77FinancePanel;->book:Lbr/com/corridacerta/Rota77Finance;

    invoke-virtual {v0}, Lbr/com/corridacerta/Rota77Finance;->snapshot()Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "start_day"

    invoke-virtual {v0, v2}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    filled-new-array {v0}, [Ljava/lang/String;

    move-result-object v7

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v2, "In\u00edcio do aluguel: "

    invoke-direct {v0, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    aget-object v2, v7, v4

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v2, " \u2022 tocar para mudar"

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    const/16 v2, 0xf

    const v3, -0xff99bc

    invoke-direct {p0, v0, v2, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->text(Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v0

    invoke-virtual {v1, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    new-instance v2, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda1;

    invoke-direct {v2, p0, v7, v0}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda1;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;[Ljava/lang/String;Landroid/widget/TextView;)V

    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    new-instance v0, Landroid/widget/ScrollView;

    iget-object v2, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-direct {v0, v2}, Landroid/widget/ScrollView;-><init>(Landroid/content/Context;)V

    invoke-virtual {v0, v1}, Landroid/widget/ScrollView;->addView(Landroid/view/View;)V

    new-instance v1, Landroid/app/AlertDialog$Builder;

    iget-object v2, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-direct {v1, v2}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    const-string v2, "Custos do carro"

    invoke-virtual {v1, v2}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v1

    const-string v2, "Valores iniciais da nossa conversa. Confere a data de in\u00edcio. Fechamentos salvos mant\u00eam os custos usados."

    invoke-virtual {v1, v2}, Landroid/app/AlertDialog$Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v1

    invoke-virtual {v1, v0}, Landroid/app/AlertDialog$Builder;->setView(Landroid/view/View;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    const-string v1, "Voltar"

    const/4 v2, 0x0

    invoke-virtual {v0, v1, v2}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    const-string v1, "Salvar custos"

    invoke-virtual {v0, v1, v2}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    invoke-virtual {v0}, Landroid/app/AlertDialog$Builder;->create()Landroid/app/AlertDialog;

    move-result-object v0

    new-instance v1, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda2;

    move-object v2, v1

    move-object v3, p0

    move-object v4, v0

    invoke-direct/range {v2 .. v11}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda2;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;Landroid/app/AlertDialog;Landroid/widget/EditText;Ljava/lang/String;[Ljava/lang/String;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;)V

    invoke-virtual {v0, v1}, Landroid/app/AlertDialog;->setOnShowListener(Landroid/content/DialogInterface$OnShowListener;)V

    invoke-virtual {v0}, Landroid/app/AlertDialog;->show()V

    return-void
.end method

.method private editDay(Lorg/json/JSONObject;)V
    .locals 13

    .line 38
    new-instance v0, Landroid/widget/LinearLayout;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-direct {v0, v1}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v1, 0x1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setOrientation(I)V

    const v1, -0x80504

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setBackgroundColor(I)V

    const/16 v1, 0x10

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result v2

    const/4 v3, 0x0

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result v1

    invoke-virtual {v0, v2, v3, v1, v3}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    const-string v1, "rota_cents"

    invoke-virtual {p1, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->amount(J)Ljava/lang/String;

    move-result-object v1

    const-string v2, "Rota \u2014 total recebido no dia (confere a sugest\u00e3o)"

    invoke-direct {p0, v0, v2, v1}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v8

    const-string v1, "other99_cents"

    invoke-virtual {p1, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->amount(J)Ljava/lang/String;

    move-result-object v1

    const-string v2, "99 \u2014 total recebido no dia"

    invoke-direct {p0, v0, v2, v1}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v9

    invoke-static {p1}, Lbr/com/corridacerta/DashboardData;->otherIncome(Lorg/json/JSONObject;)J

    move-result-wide v1

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->amount(J)Ljava/lang/String;

    move-result-object v1

    const-string v2, "Outras receitas (0 se nenhuma)"

    invoke-direct {p0, v0, v2, v1}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v10

    iget-object v1, p0, Lbr/com/corridacerta/Rota77FinancePanel;->book:Lbr/com/corridacerta/Rota77Finance;

    iget-object v2, p0, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    invoke-virtual {v1, v2}, Lbr/com/corridacerta/Rota77Finance;->odometer(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "start"

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v3

    const-string v4, ""

    if-eqz v3, :cond_0

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v2

    invoke-direct {p0, v2, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->num(D)Ljava/lang/String;

    move-result-object v2

    goto :goto_0

    :cond_0
    move-object v2, v4

    :goto_0
    const-string v3, "Hod\u00f4metro inicial do dia"

    invoke-direct {p0, v0, v3, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v6

    const-string v2, "end"

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v3

    if-eqz v3, :cond_1

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v1

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->num(D)Ljava/lang/String;

    move-result-object v1

    goto :goto_1

    :cond_1
    move-object v1, v4

    :goto_1
    const-string v2, "Hod\u00f4metro final do dia"

    invoke-direct {p0, v0, v2, v1}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v7

    const-string v1, "saved"

    invoke-virtual {p1, v1}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_2

    const-string v1, "km"

    invoke-virtual {p1, v1}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v1

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->num(D)Ljava/lang/String;

    move-result-object v4

    :cond_2
    const-string v1, "Alternativa: s\u00f3 total de km (use se os dois hod\u00f4metros estiverem vazios)"

    invoke-direct {p0, v0, v1, v4}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v11

    const-string v1, "extra_cents"

    invoke-virtual {p1, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    invoke-direct {p0, v1, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->amount(J)Ljava/lang/String;

    move-result-object p1

    const-string v1, "Outras despesas (sem gasolina, aluguel ou Rota)"

    invoke-direct {p0, v0, v1, p1}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v12

    new-instance p1, Landroid/widget/ScrollView;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-direct {p1, v1}, Landroid/widget/ScrollView;-><init>(Landroid/content/Context;)V

    invoke-virtual {p1, v0}, Landroid/widget/ScrollView;->addView(Landroid/view/View;)V

    new-instance v0, Landroid/app/AlertDialog$Builder;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-direct {v0, v1}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "Conferir "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-object v2, p0, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    const-string v1, "Salvar substitui os totais deste dia; n\u00e3o soma novamente."

    invoke-virtual {v0, v1}, Landroid/app/AlertDialog$Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    invoke-virtual {v0, p1}, Landroid/app/AlertDialog$Builder;->setView(Landroid/view/View;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    const-string v0, "Voltar"

    const/4 v1, 0x0

    invoke-virtual {p1, v0, v1}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    const-string v0, "Salvar fechamento"

    invoke-virtual {p1, v0, v1}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    invoke-virtual {p1}, Landroid/app/AlertDialog$Builder;->create()Landroid/app/AlertDialog;

    move-result-object p1

    new-instance v0, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda14;

    move-object v3, v0

    move-object v4, p0

    move-object v5, p1

    invoke-direct/range {v3 .. v12}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda14;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;Landroid/app/AlertDialog;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;)V

    invoke-virtual {p1, v0}, Landroid/app/AlertDialog;->setOnShowListener(Landroid/content/DialogInterface$OnShowListener;)V

    invoke-virtual {p1}, Landroid/app/AlertDialog;->show()V

    return-void
.end method

.method private editOdometer()V
    .locals 6

    .line 39
    iget-object v0, p0, Lbr/com/corridacerta/Rota77FinancePanel;->book:Lbr/com/corridacerta/Rota77Finance;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    invoke-virtual {v0, v1}, Lbr/com/corridacerta/Rota77Finance;->odometer(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v0

    new-instance v1, Landroid/widget/LinearLayout;

    iget-object v2, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-direct {v1, v2}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v2, 0x1

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->setOrientation(I)V

    const/16 v2, 0x10

    invoke-direct {p0, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result v3

    const/4 v4, 0x0

    invoke-direct {p0, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result v2

    invoke-virtual {v1, v3, v4, v2, v4}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    const-string v2, "start"

    invoke-virtual {v0, v2}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v3

    const-string v4, ""

    if-eqz v3, :cond_0

    invoke-virtual {v0, v2}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v2

    invoke-direct {p0, v2, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->num(D)Ljava/lang/String;

    move-result-object v2

    goto :goto_0

    :cond_0
    move-object v2, v4

    :goto_0
    const-string v3, "Hod\u00f4metro inicial"

    invoke-direct {p0, v1, v3, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v2

    const-string v3, "end"

    invoke-virtual {v0, v3}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v5

    if-eqz v5, :cond_1

    invoke-virtual {v0, v3}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v3

    invoke-direct {p0, v3, v4}, Lbr/com/corridacerta/Rota77FinancePanel;->num(D)Ljava/lang/String;

    move-result-object v4

    :cond_1
    const-string v0, "Hod\u00f4metro final (pode deixar vazio ao iniciar)"

    invoke-direct {p0, v1, v0, v4}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v0

    new-instance v3, Landroid/app/AlertDialog$Builder;

    iget-object v4, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-direct {v3, v4}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    new-instance v4, Ljava/lang/StringBuilder;

    const-string v5, "Hod\u00f4metro \u2022 "

    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-object v5, p0, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v3, v4}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v3

    const-string v4, "Km do dia = final \u2212 inicial. Todos os deslocamentos juntos. Se o dia j\u00e1 foi fechado, recalcula os km e custos."

    invoke-virtual {v3, v4}, Landroid/app/AlertDialog$Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v3

    invoke-virtual {v3, v1}, Landroid/app/AlertDialog$Builder;->setView(Landroid/view/View;)Landroid/app/AlertDialog$Builder;

    move-result-object v1

    const-string v3, "Voltar"

    const/4 v4, 0x0

    invoke-virtual {v1, v3, v4}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object v1

    const-string v3, "Salvar"

    invoke-virtual {v1, v3, v4}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object v1

    invoke-virtual {v1}, Landroid/app/AlertDialog$Builder;->create()Landroid/app/AlertDialog;

    move-result-object v1

    new-instance v3, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda3;

    invoke-direct {v3, p0, v1, v2, v0}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda3;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;Landroid/app/AlertDialog;Landroid/widget/EditText;Landroid/widget/EditText;)V

    invoke-virtual {v1, v3}, Landroid/app/AlertDialog;->setOnShowListener(Landroid/content/DialogInterface$OnShowListener;)V

    invoke-virtual {v1}, Landroid/app/AlertDialog;->show()V

    return-void
.end method

.method private editPeriod(Lorg/json/JSONObject;)V
    .locals 17

    .line 32
    move-object/from16 v13, p0

    move-object/from16 v0, p1

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v1

    invoke-static {v1, v2}, Lbr/com/corridacerta/Rota77Ledger;->day(J)Ljava/lang/String;

    move-result-object v4

    if-nez v0, :cond_0

    invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;

    move-result-object v1

    invoke-virtual {v1}, Ljava/util/UUID;->toString()Ljava/lang/String;

    move-result-object v1

    goto :goto_0

    :cond_0
    const-string v1, "id"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    :goto_0
    move-object v5, v1

    const/4 v1, 0x2

    new-array v3, v1, [Ljava/lang/String;

    if-nez v0, :cond_1

    iget-object v1, v13, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    goto :goto_1

    :cond_1
    const-string v1, "start"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    :goto_1
    const/4 v2, 0x0

    aput-object v1, v3, v2

    if-nez v0, :cond_2

    iget-object v1, v13, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    goto :goto_2

    :cond_2
    const-string v1, "end"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    :goto_2
    const/4 v6, 0x1

    aput-object v1, v3, v6

    new-instance v1, Landroid/widget/LinearLayout;

    iget-object v7, v13, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-direct {v1, v7}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    invoke-virtual {v1, v6}, Landroid/widget/LinearLayout;->setOrientation(I)V

    const v7, -0x80504

    invoke-virtual {v1, v7}, Landroid/widget/LinearLayout;->setBackgroundColor(I)V

    const/16 v7, 0x10

    invoke-direct {v13, v7}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result v8

    invoke-direct {v13, v7}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result v7

    invoke-virtual {v1, v8, v2, v7, v2}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    new-instance v7, Ljava/lang/StringBuilder;

    const-string v8, "De: "

    invoke-direct {v7, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    aget-object v8, v3, v2

    invoke-virtual {v7, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v7

    const-string v8, " \u2022 tocar para alterar"

    invoke-virtual {v7, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v7

    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v7

    const/16 v9, 0xf

    const v10, -0xff99bc

    invoke-direct {v13, v7, v9, v10}, Lbr/com/corridacerta/Rota77FinancePanel;->text(Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v7

    new-instance v11, Ljava/lang/StringBuilder;

    const-string v12, "At\u00e9: "

    invoke-direct {v11, v12}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    aget-object v12, v3, v6

    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v11

    invoke-virtual {v11, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v8

    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v8

    invoke-direct {v13, v8, v9, v10}, Lbr/com/corridacerta/Rota77FinancePanel;->text(Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v8

    invoke-virtual {v1, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-virtual {v1, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    new-instance v9, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda26;

    invoke-direct {v9, v13, v3, v7}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda26;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;[Ljava/lang/String;Landroid/widget/TextView;)V

    invoke-virtual {v7, v9}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    new-instance v7, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda27;

    invoke-direct {v7, v13, v3, v8}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda27;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;[Ljava/lang/String;Landroid/widget/TextView;)V

    invoke-virtual {v8, v7}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    const-wide/16 v7, 0x0

    if-nez v0, :cond_3

    move-wide v9, v7

    goto :goto_3

    :cond_3
    const-string v9, "rota_cents"

    invoke-virtual {v0, v9}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v9

    :goto_3
    invoke-direct {v13, v9, v10}, Lbr/com/corridacerta/Rota77FinancePanel;->amount(J)Ljava/lang/String;

    move-result-object v9

    const-string v10, "Rota \u2014 total do per\u00edodo"

    invoke-direct {v13, v1, v10, v9}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v9

    if-nez v0, :cond_4

    move-wide v10, v7

    goto :goto_4

    :cond_4
    const-string v10, "other99_cents"

    invoke-virtual {v0, v10}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v10

    :goto_4
    invoke-direct {v13, v10, v11}, Lbr/com/corridacerta/Rota77FinancePanel;->amount(J)Ljava/lang/String;

    move-result-object v10

    const-string v11, "99 \u2014 total do per\u00edodo"

    invoke-direct {v13, v1, v11, v10}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v10

    if-nez v0, :cond_5

    move-wide v11, v7

    goto :goto_5

    :cond_5
    const-string v11, "other_income_cents"

    invoke-virtual {v0, v11}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v11

    :goto_5
    invoke-direct {v13, v11, v12}, Lbr/com/corridacerta/Rota77FinancePanel;->amount(J)Ljava/lang/String;

    move-result-object v11

    const-string v12, "Uber \u2014 total do per\u00edodo"

    invoke-direct {v13, v1, v12, v11}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v11

    if-nez v0, :cond_6

    goto :goto_6

    :cond_6
    const-string v7, "fuel_cents"

    invoke-virtual {v0, v7}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v7

    :goto_6
    invoke-direct {v13, v7, v8}, Lbr/com/corridacerta/Rota77FinancePanel;->amount(J)Ljava/lang/String;

    move-result-object v7

    const-string v8, "Gasolina consumida no per\u00edodo (n\u00e3o repetir em outro per\u00edodo)"

    invoke-direct {v13, v1, v8, v7}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v12

    if-nez v0, :cond_7

    iget-object v7, v13, Lbr/com/corridacerta/Rota77FinancePanel;->book:Lbr/com/corridacerta/Rota77Finance;

    invoke-virtual {v7, v4}, Lbr/com/corridacerta/Rota77Finance;->profile(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v7

    const-string v8, "weekly_cents"

    invoke-virtual {v7, v8}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v7

    goto :goto_7

    :cond_7
    const-string v7, "rent_cents"

    invoke-virtual {v0, v7}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v7

    :goto_7
    invoke-direct {v13, v7, v8}, Lbr/com/corridacerta/Rota77FinancePanel;->amount(J)Ljava/lang/String;

    move-result-object v7

    const-string v8, "Aluguel TOTAL do per\u00edodo \u2014 confere (sugest\u00e3o semanal)"

    invoke-direct {v13, v1, v8, v7}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v14

    if-nez v0, :cond_8

    const-string v7, ""

    goto :goto_8

    :cond_8
    const-string v7, "km"

    invoke-virtual {v0, v7}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v7

    invoke-direct {v13, v7, v8}, Lbr/com/corridacerta/Rota77FinancePanel;->num(D)Ljava/lang/String;

    move-result-object v7

    :goto_8
    const-string v8, "Todos os km do per\u00edodo"

    invoke-direct {v13, v1, v8, v7}, Lbr/com/corridacerta/Rota77FinancePanel;->field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;

    move-result-object v15

    new-instance v8, Landroid/widget/CheckBox;

    iget-object v7, v13, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-direct {v8, v7}, Landroid/widget/CheckBox;-><init>(Landroid/content/Context;)V

    const-string v7, "Km ou gasolina s\u00e3o estimativas"

    invoke-virtual {v8, v7}, Landroid/widget/CheckBox;->setText(Ljava/lang/CharSequence;)V

    const v7, -0xeeeeef

    invoke-virtual {v8, v7}, Landroid/widget/CheckBox;->setTextColor(I)V

    if-eqz v0, :cond_9

    const-string v7, "estimated"

    invoke-virtual {v0, v7}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_9

    goto :goto_9

    :cond_9
    move v2, v6

    :goto_9
    invoke-virtual {v8, v2}, Landroid/widget/CheckBox;->setChecked(Z)V

    invoke-virtual {v1, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    new-instance v0, Landroid/widget/ScrollView;

    iget-object v2, v13, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-direct {v0, v2}, Landroid/widget/ScrollView;-><init>(Landroid/content/Context;)V

    invoke-virtual {v0, v1}, Landroid/widget/ScrollView;->addView(Landroid/view/View;)V

    new-instance v1, Landroid/app/AlertDialog$Builder;

    iget-object v2, v13, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-direct {v1, v2}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    const-string v2, "Fechamento agrupado"

    invoke-virtual {v1, v2}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v1

    const-string v2, "Totais do per\u00edodo, sem distribuir por dia. Dias cobertos n\u00e3o ser\u00e3o somados novamente. Use um m\u00eas por lan\u00e7amento."

    invoke-virtual {v1, v2}, Landroid/app/AlertDialog$Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v1

    invoke-virtual {v1, v0}, Landroid/app/AlertDialog$Builder;->setView(Landroid/view/View;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    const-string v1, "Voltar"

    const/4 v2, 0x0

    invoke-virtual {v0, v1, v2}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    const-string v1, "Salvar per\u00edodo"

    invoke-virtual {v0, v1, v2}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    invoke-virtual {v0}, Landroid/app/AlertDialog$Builder;->create()Landroid/app/AlertDialog;

    move-result-object v7

    new-instance v6, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda28;

    move-object v0, v6

    move-object/from16 v1, p0

    move-object v2, v7

    move-object v13, v6

    move-object v6, v9

    move-object v9, v7

    move-object v7, v10

    move-object/from16 v16, v8

    move-object v8, v11

    move-object v11, v9

    move-object v9, v12

    move-object v10, v14

    move-object v14, v11

    move-object v11, v15

    move-object/from16 v12, v16

    invoke-direct/range {v0 .. v12}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda28;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;Landroid/app/AlertDialog;[Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/CheckBox;)V

    invoke-virtual {v14, v13}, Landroid/app/AlertDialog;->setOnShowListener(Landroid/content/DialogInterface$OnShowListener;)V

    invoke-virtual {v14}, Landroid/app/AlertDialog;->show()V

    return-void
.end method

.method private export(Ljava/lang/String;Ljava/lang/String;)V
    .locals 5

    .line 41
    :try_start_0
    new-instance v0, Ljava/io/File;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-virtual {v1}, Landroid/app/Activity;->getCacheDir()Ljava/io/File;

    move-result-object v1

    const-string v2, "finance_reports"

    invoke-direct {v0, v1, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    invoke-virtual {v0}, Ljava/io/File;->mkdirs()Z

    new-instance v1, Ljava/io/File;

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "CorridaCerta_Financeiro_"

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, ".csv"

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-direct {v1, v0, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    const/4 v0, 0x0

    :try_start_1
    new-instance v2, Ljava/io/FileOutputStream;

    invoke-direct {v2, v1}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    :try_start_2
    iget-object v3, p0, Lbr/com/corridacerta/Rota77FinancePanel;->book:Lbr/com/corridacerta/Rota77Finance;

    iget-object v4, p0, Lbr/com/corridacerta/Rota77FinancePanel;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-virtual {v3, p1, p2, v4}, Lbr/com/corridacerta/Rota77Finance;->csv(Ljava/lang/String;Ljava/lang/String;Lbr/com/corridacerta/Rota77Ledger;)Ljava/lang/String;

    move-result-object p2

    sget-object v3, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-virtual {p2, v3}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    move-result-object p2

    invoke-virtual {v2, p2}, Ljava/io/FileOutputStream;->write([B)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    :try_start_3
    invoke-virtual {v2}, Ljava/io/FileOutputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    :try_start_4
    iget-object p2, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    new-instance v0, Ljava/lang/StringBuilder;

    iget-object v2, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-virtual {v2}, Landroid/app/Activity;->getPackageName()Ljava/lang/String;

    move-result-object v2

    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v2

    invoke-direct {v0, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v2, ".financefiles"

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {p2, v0, v1}, Landroidx/core/content/FileProvider;->getUriForFile(Landroid/content/Context;Ljava/lang/String;Ljava/io/File;)Landroid/net/Uri;

    move-result-object p2

    new-instance v0, Landroid/content/Intent;

    const-string v1, "android.intent.action.SEND"

    invoke-direct {v0, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    const-string v1, "text/csv"

    invoke-virtual {v0, v1}, Landroid/content/Intent;->setType(Ljava/lang/String;)Landroid/content/Intent;

    move-result-object v0

    const-string v1, "android.intent.extra.STREAM"

    invoke-virtual {v0, v1, p2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Landroid/os/Parcelable;)Landroid/content/Intent;

    move-result-object v0

    const-string v1, "android.intent.extra.SUBJECT"

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "Financeiro Corrida Certa "

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v0, v1, p1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    move-result-object p1

    const/4 v0, 0x1

    invoke-virtual {p1, v0}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    move-result-object p1

    const-string v0, "Relat\u00f3rio mensal"

    invoke-static {v0, p2}, Landroid/content/ClipData;->newRawUri(Ljava/lang/CharSequence;Landroid/net/Uri;)Landroid/content/ClipData;

    move-result-object p2

    invoke-virtual {p1, p2}, Landroid/content/Intent;->setClipData(Landroid/content/ClipData;)V

    iget-object p2, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    const-string v0, "Salvar ou compartilhar relat\u00f3rio"

    invoke-static {p1, v0}, Landroid/content/Intent;->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;

    move-result-object p1

    invoke-virtual {p2, p1}, Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0

    goto :goto_0

    :catchall_0
    move-exception p1

    move-object v0, p1

    :try_start_5
    invoke-virtual {v2}, Ljava/io/FileOutputStream;->close()V

    throw v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    :catchall_1
    move-exception p1

    if-eqz v0, :cond_1

    if-eq v0, p1, :cond_0

    :try_start_6
    invoke-virtual {v0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :cond_0
    move-object p1, v0

    :cond_1
    throw p1
    :try_end_6
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_0

    :catch_0
    move-exception p1

    new-instance p2, Ljava/lang/StringBuilder;

    const-string v0, "N\u00e3o foi poss\u00edvel exportar: "

    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p1}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77FinancePanel;->message(Ljava/lang/String;)V

    :goto_0
    return-void
.end method

.method private field(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)Landroid/widget/EditText;
    .locals 2

    .line 35
    const/16 v0, 0xd

    const v1, -0xcccccd

    invoke-direct {p0, p2, v0, v1}, Lbr/com/corridacerta/Rota77FinancePanel;->text(Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object p2

    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    new-instance p2, Landroid/widget/EditText;

    iget-object v0, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-direct {p2, v0}, Landroid/widget/EditText;-><init>(Landroid/content/Context;)V

    const v0, -0xeeeeef

    invoke-virtual {p2, v0}, Landroid/widget/EditText;->setTextColor(I)V

    const/16 v0, 0x2002

    invoke-virtual {p2, v0}, Landroid/widget/EditText;->setInputType(I)V

    invoke-virtual {p2, p3}, Landroid/widget/EditText;->setText(Ljava/lang/CharSequence;)V

    const/4 p3, 0x1

    invoke-virtual {p2, p3}, Landroid/widget/EditText;->setSelectAllOnFocus(Z)V

    new-instance p3, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v0, -0x1

    const/4 v1, -0x2

    invoke-direct {p3, v0, v1}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    invoke-virtual {p1, p2, p3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    return-object p2
.end method

.method static synthetic lambda$17([Ljava/lang/String;Landroid/widget/TextView;Ljava/lang/String;)V
    .locals 1

    .line 32
    const/4 v0, 0x0

    aput-object p2, p0, v0

    new-instance p0, Ljava/lang/StringBuilder;

    const-string v0, "De: "

    invoke-direct {p0, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    return-void
.end method

.method static synthetic lambda$19([Ljava/lang/String;Landroid/widget/TextView;Ljava/lang/String;)V
    .locals 1

    .line 32
    const/4 v0, 0x1

    aput-object p2, p0, v0

    new-instance p0, Ljava/lang/StringBuilder;

    const-string v0, "At\u00e9: "

    invoke-direct {p0, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    return-void
.end method

.method static synthetic lambda$22(Lbr/com/corridacerta/Rota77FinancePanel$DateAction;Landroid/widget/DatePicker;III)V
    .locals 0

    .line 34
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

    invoke-interface {p0, p1}, Lbr/com/corridacerta/Rota77FinancePanel$DateAction;->run(Ljava/lang/String;)V

    return-void
.end method

.method static synthetic lambda$28([Ljava/lang/String;Landroid/widget/TextView;Ljava/lang/String;)V
    .locals 1

    .line 40
    const/4 v0, 0x0

    aput-object p2, p0, v0

    new-instance p0, Ljava/lang/StringBuilder;

    const-string v0, "In\u00edcio do aluguel: "

    invoke-direct {p0, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    return-void
.end method

.method private message(Ljava/lang/String;)V
    .locals 2

    .line 14
    new-instance v0, Landroid/app/AlertDialog$Builder;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-direct {v0, v1}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    invoke-virtual {v0, p1}, Landroid/app/AlertDialog$Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    const-string v0, "Fechar"

    const/4 v1, 0x0

    invoke-virtual {p1, v0, v1}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    invoke-virtual {p1}, Landroid/app/AlertDialog$Builder;->show()Landroid/app/AlertDialog;

    return-void
.end method

.method private metric(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V
    .locals 1

    .line 12
    invoke-direct {p0, p1, p2}, Lbr/com/corridacerta/Rota77FinancePanel;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    const/16 p2, 0x1c

    const v0, -0x9c194b

    invoke-direct {p0, p3, p2, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->text(Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object p2

    const/4 p3, 0x0

    const/4 v0, 0x1

    invoke-virtual {p2, p3, v0}, Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;I)V

    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-void
.end method

.method private money(J)Ljava/lang/String;
    .locals 0

    .line 15
    invoke-static {p1, p2}, Lbr/com/corridacerta/Rota77App;->money(J)Ljava/lang/String;

    move-result-object p1

    return-object p1
.end method

.method private note(Landroid/widget/LinearLayout;Ljava/lang/String;)V
    .locals 2

    .line 11
    const/16 v0, 0xd

    const v1, -0x655446

    invoke-direct {p0, p2, v0, v1}, Lbr/com/corridacerta/Rota77FinancePanel;->text(Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object p2

    invoke-virtual {p1, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-void
.end method

.method private num(D)Ljava/lang/String;
    .locals 1

    .line 16
    invoke-static {p1, p2}, Ljava/lang/Double;->isNaN(D)Z

    move-result v0

    if-nez v0, :cond_1

    invoke-static {p1, p2}, Ljava/lang/Double;->isInfinite(D)Z

    move-result v0

    if-eqz v0, :cond_0

    goto :goto_0

    :cond_0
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

    goto :goto_1

    :cond_1
    :goto_0
    const-string p1, "\u2014"

    :goto_1
    return-object p1
.end method

.method private periodSection(Ljava/lang/String;)V
    .locals 10

    .line 31
    const-string p1, "Sem preencher dia por dia"

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77FinancePanel;->card(Ljava/lang/String;)Landroid/widget/LinearLayout;

    move-result-object p1

    iget-object v0, p0, Lbr/com/corridacerta/Rota77FinancePanel;->book:Lbr/com/corridacerta/Rota77Finance;

    invoke-virtual {v0}, Lbr/com/corridacerta/Rota77Finance;->snapshot()Lorg/json/JSONObject;

    move-result-object v0

    const-string v1, "requested_week_conflict"

    invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_0

    const-string v0, "J\u00e1 existe fechamento entre 5 e 8/11; confere os totais antes de inserir novamente."

    invoke-direct {p0, p1, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    :cond_0
    new-instance v0, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda16;

    invoke-direct {v0, p0}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda16;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;)V

    const-string v1, "Configurar custos atuais"

    invoke-direct {p0, p1, v1, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->button(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/Runnable;)V

    new-instance v0, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda17;

    invoke-direct {v0, p0}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda17;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;)V

    const-string v1, "Adicionar semana ou per\u00edodo"

    invoke-direct {p0, p1, v1, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->button(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/Runnable;)V

    new-instance v0, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda18;

    invoke-direct {v0, p0}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda18;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;)V

    const-string v1, "Escolher m\u00eas do relat\u00f3rio"

    invoke-direct {p0, p1, v1, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->button(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/Runnable;)V

    iget-object p1, p0, Lbr/com/corridacerta/Rota77FinancePanel;->book:Lbr/com/corridacerta/Rota77Finance;

    invoke-virtual {p1}, Lbr/com/corridacerta/Rota77Finance;->periods()Lorg/json/JSONArray;

    move-result-object p1

    invoke-virtual {p1}, Lorg/json/JSONArray;->length()I

    move-result v0

    add-int/lit8 v0, v0, -0x1

    :goto_0
    if-gez v0, :cond_1

    return-void

    :cond_1
    invoke-virtual {p1, v0}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "start"

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    iget-object v4, p0, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    const/4 v5, 0x0

    const/4 v6, 0x7

    invoke-virtual {v4, v5, v6}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v3

    if-nez v3, :cond_2

    goto/16 :goto_2

    :cond_2
    new-instance v3, Ljava/lang/StringBuilder;

    invoke-virtual {v1, v2}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v2

    invoke-direct {v3, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v2, " a "

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, "end"

    invoke-virtual {v1, v3}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-direct {p0, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->card(Ljava/lang/String;)Landroid/widget/LinearLayout;

    move-result-object v2

    const-string v3, "income_cents"

    invoke-virtual {v1, v3}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v4

    invoke-direct {p0, v4, v5}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v4

    const-string v5, "RECEBIDO NO PER\u00cdODO"

    invoke-direct {p0, v2, v5, v4}, Lbr/com/corridacerta/Rota77FinancePanel;->metric(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    new-instance v4, Ljava/lang/StringBuilder;

    const-string v5, "99: "

    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v5, "other99_cents"

    invoke-virtual {v1, v5}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v5

    invoke-direct {p0, v5, v6}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    const-string v5, " \u2022 Uber: "

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    const-string v5, "other_income_cents"

    invoke-virtual {v1, v5}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v5

    invoke-direct {p0, v5, v6}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    const-string v5, " \u2022 Rota: "

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    const-string v5, "rota_cents"

    invoke-virtual {v1, v5}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v5

    invoke-direct {p0, v5, v6}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    invoke-direct {p0, v2, v4}, Lbr/com/corridacerta/Rota77FinancePanel;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    new-instance v4, Ljava/lang/StringBuilder;

    const-string v5, "Km: "

    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v5, "km"

    invoke-virtual {v1, v5}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v6

    invoke-direct {p0, v6, v7}, Lbr/com/corridacerta/Rota77FinancePanel;->num(D)Ljava/lang/String;

    move-result-object v6

    invoke-virtual {v4, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    const-string v6, " \u2022 m\u00e9dia: "

    invoke-virtual {v4, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v1, v3}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v6

    invoke-virtual {v1, v5}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v8

    invoke-static {v6, v7, v8, v9}, Lbr/com/corridacerta/Rota77Ledger;->perKm(JD)D

    move-result-wide v5

    invoke-direct {p0, v5, v6}, Lbr/com/corridacerta/Rota77FinancePanel;->num(D)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v4, " R$/km"

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v4, "estimated"

    invoke-virtual {v1, v4}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_3

    const-string v4, " (estimativa)"

    goto :goto_1

    :cond_3
    const-string v4, ""

    :goto_1
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-direct {p0, v2, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    new-instance v3, Ljava/lang/StringBuilder;

    const-string v4, "Gasolina: "

    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v4, "fuel_cents"

    invoke-virtual {v1, v4}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v4

    invoke-direct {p0, v4, v5}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v4, " \u2022 aluguel total: "

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v4, "rent_cents"

    invoke-virtual {v1, v4}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v4

    invoke-direct {p0, v4, v5}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v4, " \u2022 Rota rateado: "

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v4, "fee_cents"

    invoke-virtual {v1, v4}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v4

    invoke-direct {p0, v4, v5}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-direct {p0, v2, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    const-string v3, "after_fuel_cents"

    invoke-virtual {v1, v3}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v3

    invoke-direct {p0, v3, v4}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v3

    const-string v4, "AP\u00d3S GASOLINA"

    invoke-direct {p0, v2, v4, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->metric(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    const-string v3, "balance_cents"

    invoke-virtual {v1, v3}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v3

    invoke-direct {p0, v3, v4}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v3

    const-string v4, "AP\u00d3S TODOS OS CUSTOS"

    invoke-direct {p0, v2, v4, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->metric(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    const-string v3, "id"

    invoke-virtual {v1, v3}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    const-string v4, "eric-week-2026-11-05"

    invoke-virtual {v4, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_4

    new-instance v3, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda19;

    invoke-direct {v3, p0}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda19;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;)V

    const-string v4, "Ver estimativa dos tr\u00eas tanques"

    invoke-direct {p0, v2, v4, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->button(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/Runnable;)V

    :cond_4
    new-instance v3, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda20;

    invoke-direct {v3, p0, v1}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda20;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;Lorg/json/JSONObject;)V

    const-string v4, "Editar per\u00edodo"

    invoke-direct {p0, v2, v4, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->button(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/Runnable;)V

    new-instance v3, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda21;

    invoke-direct {v3, p0, v1}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda21;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;Lorg/json/JSONObject;)V

    const-string v1, "Remover este per\u00edodo"

    invoke-direct {p0, v2, v1, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->button(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/Runnable;)V

    :goto_2
    add-int/lit8 v0, v0, -0x1

    goto/16 :goto_0
.end method

.method private pickDate(Ljava/lang/String;Lbr/com/corridacerta/Rota77FinancePanel$DateAction;)V
    .locals 9

    .line 34
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v0

    invoke-static {p1}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    move-result-wide v1

    invoke-virtual {v0, v1, v2}, Ljava/util/Calendar;->setTimeInMillis(J)V

    new-instance p1, Landroid/app/DatePickerDialog;

    iget-object v4, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    new-instance v5, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda12;

    invoke-direct {v5, p2}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda12;-><init>(Lbr/com/corridacerta/Rota77FinancePanel$DateAction;)V

    const/4 p2, 0x1

    invoke-virtual {v0, p2}, Ljava/util/Calendar;->get(I)I

    move-result v6

    const/4 p2, 0x2

    invoke-virtual {v0, p2}, Ljava/util/Calendar;->get(I)I

    move-result v7

    const/4 p2, 0x5

    invoke-virtual {v0, p2}, Ljava/util/Calendar;->get(I)I

    move-result v8

    move-object v3, p1

    invoke-direct/range {v3 .. v8}, Landroid/app/DatePickerDialog;-><init>(Landroid/content/Context;Landroid/app/DatePickerDialog$OnDateSetListener;III)V

    invoke-virtual {p1}, Landroid/app/DatePickerDialog;->getDatePicker()Landroid/widget/DatePicker;

    move-result-object p2

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    invoke-virtual {p2, v0, v1}, Landroid/widget/DatePicker;->setMaxDate(J)V

    invoke-virtual {p1}, Landroid/app/DatePickerDialog;->show()V

    return-void
.end method

.method private text(Ljava/lang/String;II)Landroid/widget/TextView;
    .locals 2

    .line 8
    new-instance v0, Landroid/widget/TextView;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-direct {v0, v1}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V

    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    int-to-float p1, p2

    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setTextSize(F)V

    invoke-virtual {v0, p3}, Landroid/widget/TextView;->setTextColor(I)V

    const/4 p1, 0x6

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result p2

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77FinancePanel;->dp(I)I

    move-result p1

    const/4 p3, 0x0

    invoke-virtual {v0, p3, p2, p3, p1}, Landroid/widget/TextView;->setPadding(IIII)V

    return-object v0
.end method


# virtual methods
.method synthetic lambda$0$br-com-corridacerta-Rota77FinancePanel(Ljava/lang/Runnable;Landroid/view/View;)V
    .locals 0

    .line 13
    :try_start_0
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception p1

    invoke-virtual {p1}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object p1

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77FinancePanel;->message(Ljava/lang/String;)V

    :goto_0
    return-void
.end method

.method synthetic lambda$1$br-com-corridacerta-Rota77FinancePanel(Ljava/lang/Runnable;)V
    .locals 2

    .line 18
    iget-object v0, p0, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    new-instance v1, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda25;

    invoke-direct {v1, p0, p1}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda25;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;Ljava/lang/Runnable;)V

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77FinancePanel;->pickDate(Ljava/lang/String;Lbr/com/corridacerta/Rota77FinancePanel$DateAction;)V

    return-void
.end method

.method synthetic lambda$10$br-com-corridacerta-Rota77FinancePanel()V
    .locals 2

    .line 31
    iget-object v0, p0, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    new-instance v1, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda29;

    invoke-direct {v1, p0}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda29;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;)V

    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/Rota77FinancePanel;->pickDate(Ljava/lang/String;Lbr/com/corridacerta/Rota77FinancePanel$DateAction;)V

    return-void
.end method

.method synthetic lambda$11$br-com-corridacerta-Rota77FinancePanel(Ljava/lang/String;)V
    .locals 0

    .line 31
    iput-object p1, p0, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    iget-object p1, p0, Lbr/com/corridacerta/Rota77FinancePanel;->refresh:Ljava/lang/Runnable;

    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    return-void
.end method

.method synthetic lambda$12$br-com-corridacerta-Rota77FinancePanel()V
    .locals 1

    .line 31
    const-string v0, "Tu informou receitas de quinta a domingo e tr\u00eas tanques consumidos at\u00e9 segunda.\n\nRefer\u00eancia: 3 \u00d7 390km = 1.170km. Usando os 150km de segunda que tu informou antes, estimamos 1.020km de quinta a domingo.\n\nDos R$657 dos tr\u00eas tanques (3 \u00d7 R$219), R$572,77 foram atribu\u00eddos ao per\u00edodo e R$84,23 a segunda. O fechamento de segunda ainda precisa ser informado para entrar no relat\u00f3rio.\n\nAluguel anterior: R$600 no per\u00edodo, sem dividir por dia. Esta semana permanece R$1.000/semana nas configura\u00e7\u00f5es.\n\nConfere os km e o combust\u00edvel em Editar per\u00edodo. N\u00e3o repetimos esses totais em cada dia."

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->message(Ljava/lang/String;)V

    return-void
.end method

.method synthetic lambda$13$br-com-corridacerta-Rota77FinancePanel(Lorg/json/JSONObject;)V
    .locals 0

    .line 31
    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77FinancePanel;->editPeriod(Lorg/json/JSONObject;)V

    return-void
.end method

.method synthetic lambda$14$br-com-corridacerta-Rota77FinancePanel(Lorg/json/JSONObject;)V
    .locals 3

    .line 31
    new-instance v0, Landroid/app/AlertDialog$Builder;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-direct {v0, v1}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    const-string v1, "Remover o fechamento agrupado? Lan\u00e7amentos di\u00e1rios antigos, se existirem, voltam a entrar no relat\u00f3rio."

    invoke-virtual {v0, v1}, Landroid/app/AlertDialog$Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    const-string v1, "Voltar"

    const/4 v2, 0x0

    invoke-virtual {v0, v1, v2}, Landroid/app/AlertDialog$Builder;->setNegativeButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object v0

    new-instance v1, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda22;

    invoke-direct {v1, p0, p1}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda22;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;Lorg/json/JSONObject;)V

    const-string p1, "Remover"

    invoke-virtual {v0, p1, v1}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    move-result-object p1

    invoke-virtual {p1}, Landroid/app/AlertDialog$Builder;->show()Landroid/app/AlertDialog;

    return-void
.end method

.method synthetic lambda$15$br-com-corridacerta-Rota77FinancePanel(Lorg/json/JSONObject;Landroid/content/DialogInterface;I)V
    .locals 0

    .line 31
    iget-object p2, p0, Lbr/com/corridacerta/Rota77FinancePanel;->book:Lbr/com/corridacerta/Rota77Finance;

    const-string p3, "id"

    invoke-virtual {p1, p3}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p2, p1}, Lbr/com/corridacerta/Rota77Finance;->removePeriod(Ljava/lang/String;)V

    iget-object p1, p0, Lbr/com/corridacerta/Rota77FinancePanel;->refresh:Ljava/lang/Runnable;

    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    return-void
.end method

.method synthetic lambda$16$br-com-corridacerta-Rota77FinancePanel([Ljava/lang/String;Landroid/widget/TextView;Landroid/view/View;)V
    .locals 1

    .line 32
    const/4 p3, 0x0

    aget-object p3, p1, p3

    new-instance v0, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda24;

    invoke-direct {v0, p1, p2}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda24;-><init>([Ljava/lang/String;Landroid/widget/TextView;)V

    invoke-direct {p0, p3, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->pickDate(Ljava/lang/String;Lbr/com/corridacerta/Rota77FinancePanel$DateAction;)V

    return-void
.end method

.method synthetic lambda$18$br-com-corridacerta-Rota77FinancePanel([Ljava/lang/String;Landroid/widget/TextView;Landroid/view/View;)V
    .locals 1

    .line 32
    const/4 p3, 0x1

    aget-object p3, p1, p3

    new-instance v0, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda0;

    invoke-direct {v0, p1, p2}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda0;-><init>([Ljava/lang/String;Landroid/widget/TextView;)V

    invoke-direct {p0, p3, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->pickDate(Ljava/lang/String;Lbr/com/corridacerta/Rota77FinancePanel$DateAction;)V

    return-void
.end method

.method synthetic lambda$2$br-com-corridacerta-Rota77FinancePanel(Ljava/lang/Runnable;Ljava/lang/String;)V
    .locals 0

    .line 18
    iput-object p2, p0, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    return-void
.end method

.method synthetic lambda$20$br-com-corridacerta-Rota77FinancePanel(Landroid/app/AlertDialog;[Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/CheckBox;Landroid/content/DialogInterface;)V
    .locals 15

    .line 32
    const/4 v0, -0x1

    move-object/from16 v13, p1

    invoke-virtual {v13, v0}, Landroid/app/AlertDialog;->getButton(I)Landroid/widget/Button;

    move-result-object v0

    new-instance v14, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda4;

    move-object v1, v14

    move-object v2, p0

    move-object/from16 v3, p2

    move-object/from16 v4, p3

    move-object/from16 v5, p4

    move-object/from16 v6, p5

    move-object/from16 v7, p6

    move-object/from16 v8, p7

    move-object/from16 v9, p8

    move-object/from16 v10, p9

    move-object/from16 v11, p10

    move-object/from16 v12, p11

    invoke-direct/range {v1 .. v13}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda4;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;[Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/CheckBox;Landroid/app/AlertDialog;)V

    invoke-virtual {v0, v14}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    return-void
.end method

.method synthetic lambda$21$br-com-corridacerta-Rota77FinancePanel([Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/CheckBox;Landroid/app/AlertDialog;Landroid/view/View;)V
    .locals 20

    .line 32
    move-object/from16 v1, p0

    const/4 v0, 0x1

    :try_start_0
    aget-object v2, p1, v0

    move-object/from16 v3, p2

    invoke-virtual {v2, v3}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v2

    if-gtz v2, :cond_0

    iget-object v3, v1, Lbr/com/corridacerta/Rota77FinancePanel;->book:Lbr/com/corridacerta/Rota77Finance;

    const/4 v2, 0x0

    aget-object v5, p1, v2

    aget-object v6, p1, v0

    invoke-virtual/range {p4 .. p4}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-static {v2}, Lbr/com/corridacerta/Rota77App;->parseAmount(Ljava/lang/String;)J

    move-result-wide v7

    invoke-virtual/range {p5 .. p5}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-static {v2}, Lbr/com/corridacerta/Rota77App;->parseAmount(Ljava/lang/String;)J

    move-result-wide v9

    invoke-virtual/range {p6 .. p6}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-static {v2}, Lbr/com/corridacerta/Rota77App;->parseAmount(Ljava/lang/String;)J

    move-result-wide v11

    invoke-virtual/range {p7 .. p7}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-static {v2}, Lbr/com/corridacerta/Rota77App;->parseAmount(Ljava/lang/String;)J

    move-result-wide v13

    invoke-virtual/range {p8 .. p8}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-static {v2}, Lbr/com/corridacerta/Rota77App;->parseAmount(Ljava/lang/String;)J

    move-result-wide v15

    move-object/from16 v2, p9

    invoke-direct {v1, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->decimal(Landroid/widget/EditText;)D

    move-result-wide v17

    invoke-virtual/range {p10 .. p10}, Landroid/widget/CheckBox;->isChecked()Z

    move-result v19

    move-object/from16 v4, p3

    invoke-virtual/range {v3 .. v19}, Lbr/com/corridacerta/Rota77Finance;->putPeriod(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JJJJJDZ)V

    aget-object v0, p1, v0

    iput-object v0, v1, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    invoke-virtual/range {p11 .. p11}, Landroid/app/AlertDialog;->dismiss()V

    iget-object v0, v1, Lbr/com/corridacerta/Rota77FinancePanel;->refresh:Ljava/lang/Runnable;

    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    goto :goto_0

    :cond_0
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v2, "N\u00e3o feche datas futuras"

    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    move-exception v0

    invoke-virtual {v0}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object v0

    invoke-direct {v1, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->message(Ljava/lang/String;)V

    :goto_0
    return-void
.end method

.method synthetic lambda$23$br-com-corridacerta-Rota77FinancePanel(Landroid/app/AlertDialog;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/content/DialogInterface;)V
    .locals 12

    .line 38
    const/4 v0, -0x1

    move-object v10, p1

    invoke-virtual {p1, v0}, Landroid/app/AlertDialog;->getButton(I)Landroid/widget/Button;

    move-result-object v0

    new-instance v11, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda30;

    move-object v1, v11

    move-object v2, p0

    move-object v3, p2

    move-object v4, p3

    move-object/from16 v5, p4

    move-object/from16 v6, p5

    move-object/from16 v7, p6

    move-object/from16 v8, p7

    move-object/from16 v9, p8

    invoke-direct/range {v1 .. v10}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda30;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/app/AlertDialog;)V

    invoke-virtual {v0, v11}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    return-void
.end method

.method synthetic lambda$24$br-com-corridacerta-Rota77FinancePanel(Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/app/AlertDialog;Landroid/view/View;)V
    .locals 18

    .line 38
    move-object/from16 v1, p0

    :try_start_0
    invoke-virtual/range {p1 .. p1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_0

    invoke-virtual/range {p2 .. p2}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_0

    const/4 v0, 0x0

    goto :goto_0

    :cond_0
    const/4 v0, 0x1

    :goto_0
    const-wide/16 v2, 0x0

    if-eqz v0, :cond_1

    invoke-direct/range {p0 .. p1}, Lbr/com/corridacerta/Rota77FinancePanel;->decimal(Landroid/widget/EditText;)D

    move-result-wide v4

    goto :goto_1

    :cond_1
    move-wide v4, v2

    :goto_1
    if-eqz v0, :cond_2

    move-object/from16 v2, p2

    invoke-direct {v1, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->decimal(Landroid/widget/EditText;)D

    move-result-wide v2

    :cond_2
    if-eqz v0, :cond_4

    cmpg-double v6, v2, v4

    if-ltz v6, :cond_3

    goto :goto_2

    :cond_3
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v2, "Hod\u00f4metro final menor que o inicial"

    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    :cond_4
    :goto_2
    iget-object v6, v1, Lbr/com/corridacerta/Rota77FinancePanel;->book:Lbr/com/corridacerta/Rota77Finance;

    iget-object v7, v1, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    invoke-virtual/range {p3 .. p3}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v8

    invoke-virtual {v8}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v8

    invoke-static {v8}, Lbr/com/corridacerta/Rota77App;->parseAmount(Ljava/lang/String;)J

    move-result-wide v8

    invoke-virtual/range {p4 .. p4}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v10

    invoke-virtual {v10}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v10

    invoke-static {v10}, Lbr/com/corridacerta/Rota77App;->parseAmount(Ljava/lang/String;)J

    move-result-wide v10

    invoke-virtual/range {p5 .. p5}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v12

    invoke-virtual {v12}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v12

    invoke-static {v12}, Lbr/com/corridacerta/Rota77App;->parseAmount(Ljava/lang/String;)J

    move-result-wide v12

    if-eqz v0, :cond_5

    sub-double v14, v2, v4

    goto :goto_3

    :cond_5
    move-object/from16 v14, p6

    invoke-direct {v1, v14}, Lbr/com/corridacerta/Rota77FinancePanel;->decimal(Landroid/widget/EditText;)D

    move-result-wide v14

    :goto_3
    invoke-virtual/range {p7 .. p7}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v16

    invoke-virtual/range {v16 .. v16}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v16

    invoke-static/range {v16 .. v16}, Lbr/com/corridacerta/Rota77App;->parseAmount(Ljava/lang/String;)J

    move-result-wide v16

    invoke-virtual/range {v6 .. v17}, Lbr/com/corridacerta/Rota77Finance;->record(Ljava/lang/String;JJJDJ)V

    if-eqz v0, :cond_6

    iget-object v0, v1, Lbr/com/corridacerta/Rota77FinancePanel;->book:Lbr/com/corridacerta/Rota77Finance;

    iget-object v6, v1, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    move-object/from16 p1, v0

    move-object/from16 p2, v6

    move-wide/from16 p3, v4

    move-wide/from16 p5, v2

    invoke-virtual/range {p1 .. p6}, Lbr/com/corridacerta/Rota77Finance;->odometer(Ljava/lang/String;DD)V

    :cond_6
    invoke-virtual/range {p8 .. p8}, Landroid/app/AlertDialog;->dismiss()V

    iget-object v0, v1, Lbr/com/corridacerta/Rota77FinancePanel;->refresh:Ljava/lang/Runnable;

    invoke-interface {v0}, Ljava/lang/Runnable;->run()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_5

    :catch_0
    move-exception v0

    invoke-virtual {v0}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object v2

    if-nez v2, :cond_7

    const-string v0, "Confere os campos"

    goto :goto_4

    :cond_7
    invoke-virtual {v0}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object v0

    :goto_4
    invoke-direct {v1, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->message(Ljava/lang/String;)V

    :goto_5
    return-void
.end method

.method synthetic lambda$25$br-com-corridacerta-Rota77FinancePanel(Landroid/app/AlertDialog;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/content/DialogInterface;)V
    .locals 1

    .line 39
    const/4 p4, -0x1

    invoke-virtual {p1, p4}, Landroid/app/AlertDialog;->getButton(I)Landroid/widget/Button;

    move-result-object p4

    new-instance v0, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda15;

    invoke-direct {v0, p0, p2, p3, p1}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda15;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/app/AlertDialog;)V

    invoke-virtual {p4, v0}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    return-void
.end method

.method synthetic lambda$26$br-com-corridacerta-Rota77FinancePanel(Landroid/widget/EditText;Landroid/widget/EditText;Landroid/app/AlertDialog;Landroid/view/View;)V
    .locals 6

    .line 39
    :try_start_0
    iget-object v0, p0, Lbr/com/corridacerta/Rota77FinancePanel;->book:Lbr/com/corridacerta/Rota77Finance;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77FinancePanel;->decimal(Landroid/widget/EditText;)D

    move-result-wide v2

    invoke-virtual {p2}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    move-result p1

    if-eqz p1, :cond_0

    const-wide/high16 p1, 0x7ff8000000000000L    # Double.NaN

    goto :goto_0

    :cond_0
    invoke-direct {p0, p2}, Lbr/com/corridacerta/Rota77FinancePanel;->decimal(Landroid/widget/EditText;)D

    move-result-wide p1

    :goto_0
    move-wide v4, p1

    invoke-virtual/range {v0 .. v5}, Lbr/com/corridacerta/Rota77Finance;->odometer(Ljava/lang/String;DD)V

    invoke-virtual {p3}, Landroid/app/AlertDialog;->dismiss()V

    iget-object p1, p0, Lbr/com/corridacerta/Rota77FinancePanel;->refresh:Ljava/lang/Runnable;

    invoke-interface {p1}, Ljava/lang/Runnable;->run()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_2

    :catch_0
    move-exception p1

    invoke-virtual {p1}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object p2

    if-nez p2, :cond_1

    const-string p1, "Confere os dois hod\u00f4metros"

    goto :goto_1

    :cond_1
    invoke-virtual {p1}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object p1

    :goto_1
    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77FinancePanel;->message(Ljava/lang/String;)V

    :goto_2
    return-void
.end method

.method synthetic lambda$27$br-com-corridacerta-Rota77FinancePanel([Ljava/lang/String;Landroid/widget/TextView;Landroid/view/View;)V
    .locals 1

    .line 40
    const/4 p3, 0x0

    aget-object p3, p1, p3

    new-instance v0, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda11;

    invoke-direct {v0, p1, p2}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda11;-><init>([Ljava/lang/String;Landroid/widget/TextView;)V

    invoke-direct {p0, p3, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->pickDate(Ljava/lang/String;Lbr/com/corridacerta/Rota77FinancePanel$DateAction;)V

    return-void
.end method

.method synthetic lambda$29$br-com-corridacerta-Rota77FinancePanel(Landroid/app/AlertDialog;Landroid/widget/EditText;Ljava/lang/String;[Ljava/lang/String;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/content/DialogInterface;)V
    .locals 12

    .line 40
    const/4 v0, -0x1

    move-object v10, p1

    invoke-virtual {p1, v0}, Landroid/app/AlertDialog;->getButton(I)Landroid/widget/Button;

    move-result-object v0

    new-instance v11, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda13;

    move-object v1, v11

    move-object v2, p0

    move-object v3, p2

    move-object v4, p3

    move-object/from16 v5, p4

    move-object/from16 v6, p5

    move-object/from16 v7, p6

    move-object/from16 v8, p7

    move-object/from16 v9, p8

    invoke-direct/range {v1 .. v10}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda13;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;Landroid/widget/EditText;Ljava/lang/String;[Ljava/lang/String;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/app/AlertDialog;)V

    invoke-virtual {v0, v11}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    return-void
.end method

.method synthetic lambda$3$br-com-corridacerta-Rota77FinancePanel()V
    .locals 0

    .line 22
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77FinancePanel;->editOdometer()V

    return-void
.end method

.method synthetic lambda$30$br-com-corridacerta-Rota77FinancePanel(Landroid/widget/EditText;Ljava/lang/String;[Ljava/lang/String;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/app/AlertDialog;Landroid/view/View;)V
    .locals 15

    .line 40
    move-object v1, p0

    :try_start_0
    invoke-virtual/range {p1 .. p1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Lbr/com/corridacerta/Rota77App;->parseAmount(Ljava/lang/String;)J

    move-result-wide v13

    iget-object v2, v1, Lbr/com/corridacerta/Rota77FinancePanel;->book:Lbr/com/corridacerta/Rota77Finance;

    const/4 v0, 0x0

    aget-object v4, p3, v0

    invoke-virtual/range {p4 .. p4}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Lbr/com/corridacerta/Rota77App;->parseAmount(Ljava/lang/String;)J

    move-result-wide v5

    invoke-virtual/range {p5 .. p5}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Lbr/com/corridacerta/Rota77App;->parseAmount(Ljava/lang/String;)J

    move-result-wide v7

    move-object/from16 v0, p6

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->decimal(Landroid/widget/EditText;)D

    move-result-wide v9

    move-object/from16 v0, p7

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->decimal(Landroid/widget/EditText;)D

    move-result-wide v11

    move-object/from16 v3, p2

    move-wide/from16 p1, v13

    invoke-virtual/range {v2 .. v14}, Lbr/com/corridacerta/Rota77Finance;->configure(Ljava/lang/String;Ljava/lang/String;JJDDJ)V

    iget-object v0, v1, Lbr/com/corridacerta/Rota77FinancePanel;->a:Landroid/app/Activity;

    invoke-static {v0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v2, "rota77MonthlyFeeCents"

    move-wide/from16 v3, p1

    invoke-interface {v0, v2, v3, v4}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    invoke-virtual/range {p8 .. p8}, Landroid/app/AlertDialog;->dismiss()V

    iget-object v0, v1, Lbr/com/corridacerta/Rota77FinancePanel;->refresh:Ljava/lang/Runnable;

    invoke-interface {v0}, Ljava/lang/Runnable;->run()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception v0

    invoke-virtual {v0}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object v0

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->message(Ljava/lang/String;)V

    :goto_0
    return-void
.end method

.method synthetic lambda$4$br-com-corridacerta-Rota77FinancePanel(Lorg/json/JSONObject;)V
    .locals 0

    .line 23
    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77FinancePanel;->editDay(Lorg/json/JSONObject;)V

    return-void
.end method

.method synthetic lambda$5$br-com-corridacerta-Rota77FinancePanel()V
    .locals 0

    .line 27
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77FinancePanel;->editCosts()V

    return-void
.end method

.method synthetic lambda$6$br-com-corridacerta-Rota77FinancePanel()V
    .locals 1

    .line 27
    const-string v0, "Todos os quil\u00f4metros do hod\u00f4metro entram juntos, incluindo busca e deslocamento vazio.\n\nConta 1: recebido \u00f7 km = m\u00e9dia. Recebido \u2212 gasolina = sobra antes do aluguel.\n\nConta 2: sobra ap\u00f3s gasolina \u2212 aluguel \u2212 Rota \u2212 despesas que tu informar = fechamento. Manuten\u00e7\u00e3o n\u00e3o \u00e9 adicionada automaticamente.\n\nSobra = Rota + 99 + outras receitas \u2212 gasolina estimada \u2212 aluguel rateado \u2212 mensalidade rateada \u2212 outras despesas.\n\nGasolina estimada = km do dia \u00d7 valor do tanque \u00f7 autonomia. N\u00e3o desconte o abastecimento novamente nas outras despesas.\n\nAluguel \u00e9 rateado por 7 dias corridos, mesmo sem trabalhar. Rota \u00e9 rateado pelos dias reais do m\u00eas. N\u00e3o s\u00e3o lan\u00e7amentos de caixa de pagamentos. Custos ficam registrados em cada fechamento; mudan\u00e7as posteriores valem para os pr\u00f3ximos fechamentos.\n\nO relat\u00f3rio come\u00e7a na data inicial configurada. Confira essa data. Dias n\u00e3o preenchidos continuam incompletos."

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->message(Ljava/lang/String;)V

    return-void
.end method

.method synthetic lambda$7$br-com-corridacerta-Rota77FinancePanel(Ljava/lang/String;Ljava/lang/String;)V
    .locals 0

    .line 29
    invoke-direct {p0, p1, p2}, Lbr/com/corridacerta/Rota77FinancePanel;->export(Ljava/lang/String;Ljava/lang/String;)V

    return-void
.end method

.method synthetic lambda$8$br-com-corridacerta-Rota77FinancePanel()V
    .locals 0

    .line 31
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77FinancePanel;->editCosts()V

    return-void
.end method

.method synthetic lambda$9$br-com-corridacerta-Rota77FinancePanel()V
    .locals 1

    .line 31
    const/4 v0, 0x0

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77FinancePanel;->editPeriod(Lorg/json/JSONObject;)V

    return-void
.end method

.method public show(Landroid/widget/LinearLayout;Ljava/lang/Runnable;)V
    .locals 18

    .line 17
    move-object/from16 v0, p0

    move-object/from16 v1, p2

    move-object/from16 v2, p1

    iput-object v2, v0, Lbr/com/corridacerta/Rota77FinancePanel;->page:Landroid/widget/LinearLayout;

    iput-object v1, v0, Lbr/com/corridacerta/Rota77FinancePanel;->refresh:Ljava/lang/Runnable;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v2

    invoke-static {v2, v3}, Lbr/com/corridacerta/Rota77Ledger;->day(J)Ljava/lang/String;

    move-result-object v2

    invoke-direct {v0, v2}, Lbr/com/corridacerta/Rota77FinancePanel;->periodSection(Ljava/lang/String;)V

    iget-object v3, v0, Lbr/com/corridacerta/Rota77FinancePanel;->book:Lbr/com/corridacerta/Rota77Finance;

    iget-object v4, v0, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    invoke-virtual {v3, v4}, Lbr/com/corridacerta/Rota77Finance;->covering(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v3

    iget-object v4, v0, Lbr/com/corridacerta/Rota77FinancePanel;->book:Lbr/com/corridacerta/Rota77Finance;

    iget-object v5, v0, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    iget-object v6, v0, Lbr/com/corridacerta/Rota77FinancePanel;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-virtual {v4, v5, v6}, Lbr/com/corridacerta/Rota77Finance;->day(Ljava/lang/String;Lbr/com/corridacerta/Rota77Ledger;)Lorg/json/JSONObject;

    move-result-object v4

    .line 18
    const-string v5, "balance_cents"

    const/4 v6, 0x7

    const-string v7, "income_cents"

    const-string v8, "Ap\u00f3s gasolina: "

    const-string v9, "km"

    const-string v10, "after_fuel_cents"

    if-nez v3, :cond_a

    new-instance v3, Ljava/lang/StringBuilder;

    const-string v11, "1. Conta do dia \u2022 "

    invoke-direct {v3, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-object v11, v0, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    const/16 v12, 0x8

    const/16 v13, 0xa

    invoke-virtual {v11, v12, v13}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v11

    invoke-virtual {v3, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v11, "/"

    invoke-virtual {v3, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    iget-object v11, v0, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    const/4 v12, 0x5

    invoke-virtual {v11, v12, v6}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v11

    invoke-virtual {v3, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-direct {v0, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->card(Ljava/lang/String;)Landroid/widget/LinearLayout;

    move-result-object v3

    new-instance v11, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda5;

    invoke-direct {v11, v0, v1}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda5;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;Ljava/lang/Runnable;)V

    const-string v1, "Escolher dia ou m\u00eas"

    invoke-direct {v0, v3, v1, v11}, Lbr/com/corridacerta/Rota77FinancePanel;->button(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/Runnable;)V

    const-string v1, "saved"

    invoke-virtual {v4, v1}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_0

    const-string v11, "SOBRA AP\u00d3S GASOLINA"

    goto :goto_0

    :cond_0
    const-string v11, "FECHAMENTO PENDENTE"

    :goto_0
    if-eqz v1, :cond_1

    invoke-virtual {v4, v10}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v12

    invoke-direct {v0, v12, v13}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v12

    goto :goto_1

    :cond_1
    const-string v12, "Conferir dia"

    :goto_1
    invoke-direct {v0, v3, v11, v12}, Lbr/com/corridacerta/Rota77FinancePanel;->metric(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    .line 19
    if-eqz v1, :cond_2

    const-string v11, "Totais salvos ficam fixos; atualiza ap\u00f3s novas corridas. Combust\u00edvel estimado."

    goto :goto_2

    :cond_2
    const-string v11, "Receita Rota estimada pelas finalizadas; falta conferir km, 99 e despesas."

    :goto_2
    invoke-direct {v0, v3, v11}, Lbr/com/corridacerta/Rota77FinancePanel;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    .line 20
    new-instance v11, Ljava/lang/StringBuilder;

    const-string v12, "Receitas: "

    invoke-direct {v11, v12}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v7}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v12

    invoke-direct {v0, v12, v13}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v12

    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v11

    const-string v12, "  \u2022  km totais: "

    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v11

    const-string v12, "km_known"

    invoke-virtual {v4, v12}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v12

    if-eqz v12, :cond_3

    invoke-virtual {v4, v9}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v12

    invoke-direct {v0, v12, v13}, Lbr/com/corridacerta/Rota77FinancePanel;->num(D)Ljava/lang/String;

    move-result-object v12

    goto :goto_3

    :cond_3
    const-string v12, "\u2014"

    :goto_3
    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v11

    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v11

    invoke-direct {v0, v3, v11}, Lbr/com/corridacerta/Rota77FinancePanel;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    .line 21
    if-eqz v1, :cond_4

    new-instance v11, Ljava/lang/StringBuilder;

    const-string v12, "Gasolina consumida: "

    invoke-direct {v11, v12}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v12, "fuel_cents"

    invoke-virtual {v4, v12}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v12

    invoke-direct {v0, v12, v13}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v12

    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v11

    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v11

    invoke-direct {v0, v3, v11}, Lbr/com/corridacerta/Rota77FinancePanel;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    new-instance v11, Ljava/lang/StringBuilder;

    const-string v12, "M\u00e9dia recebida: "

    invoke-direct {v11, v12}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v7}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v12

    invoke-virtual {v4, v9}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v14

    invoke-static {v12, v13, v14, v15}, Lbr/com/corridacerta/Rota77Ledger;->perKm(JD)D

    move-result-wide v12

    invoke-direct {v0, v12, v13}, Lbr/com/corridacerta/Rota77FinancePanel;->num(D)Ljava/lang/String;

    move-result-object v12

    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v11

    const-string v12, " R$/km"

    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v11

    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v11

    invoke-direct {v0, v3, v11}, Lbr/com/corridacerta/Rota77FinancePanel;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    new-instance v11, Ljava/lang/StringBuilder;

    invoke-direct {v11, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v10}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v12

    invoke-virtual {v4, v9}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v14

    invoke-static {v12, v13, v14, v15}, Lbr/com/corridacerta/Rota77Ledger;->perKm(JD)D

    move-result-wide v12

    invoke-direct {v0, v12, v13}, Lbr/com/corridacerta/Rota77FinancePanel;->num(D)Ljava/lang/String;

    move-result-object v12

    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v11

    const-string v12, " R$/km \u2022 antes do aluguel"

    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v11

    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v11

    invoke-direct {v0, v3, v11}, Lbr/com/corridacerta/Rota77FinancePanel;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    .line 22
    :cond_4
    const-string v11, "odometer"

    invoke-virtual {v4, v11}, Lorg/json/JSONObject;->getJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v11

    new-instance v12, Ljava/lang/StringBuilder;

    const-string v13, "Hod\u00f4metro: "

    invoke-direct {v12, v13}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v13, "start"

    invoke-virtual {v11, v13}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v14

    if-eqz v14, :cond_5

    invoke-virtual {v11, v13}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v13

    invoke-direct {v0, v13, v14}, Lbr/com/corridacerta/Rota77FinancePanel;->num(D)Ljava/lang/String;

    move-result-object v13

    goto :goto_4

    :cond_5
    const-string v13, "inicial pendente"

    :goto_4
    invoke-virtual {v12, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v12

    const-string v13, " \u2192 "

    invoke-virtual {v12, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v12

    const-string v13, "end"

    invoke-virtual {v11, v13}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v14

    if-eqz v14, :cond_6

    invoke-virtual {v11, v13}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v13

    invoke-direct {v0, v13, v14}, Lbr/com/corridacerta/Rota77FinancePanel;->num(D)Ljava/lang/String;

    move-result-object v11

    goto :goto_5

    :cond_6
    const-string v11, "final pendente"

    :goto_5
    invoke-virtual {v12, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v11

    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v11

    invoke-direct {v0, v3, v11}, Lbr/com/corridacerta/Rota77FinancePanel;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    new-instance v11, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda6;

    invoke-direct {v11, v0}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda6;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;)V

    const-string v12, "Hod\u00f4metro inicial e final do dia"

    invoke-direct {v0, v3, v12, v11}, Lbr/com/corridacerta/Rota77FinancePanel;->button(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 23
    if-eqz v1, :cond_7

    const-string v11, "Editar receitas e quil\u00f4metros"

    goto :goto_6

    :cond_7
    const-string v11, "Conferir receitas e quil\u00f4metros"

    :goto_6
    new-instance v12, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda7;

    invoke-direct {v12, v0, v4}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda7;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;Lorg/json/JSONObject;)V

    invoke-direct {v0, v3, v11, v12}, Lbr/com/corridacerta/Rota77FinancePanel;->button(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 24
    const-string v3, "2. Aluguel e fechamento"

    invoke-direct {v0, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->card(Ljava/lang/String;)Landroid/widget/LinearLayout;

    move-result-object v3

    if-eqz v1, :cond_8

    invoke-virtual {v4, v5}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v11

    invoke-direct {v0, v11, v12}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v11

    const-string v12, "SOBRA AP\u00d3S TODOS OS CUSTOS"

    invoke-direct {v0, v3, v12, v11}, Lbr/com/corridacerta/Rota77FinancePanel;->metric(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    :cond_8
    new-instance v11, Ljava/lang/StringBuilder;

    const-string v12, "Aluguel: "

    invoke-direct {v11, v12}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v12, "rent_cents"

    invoke-virtual {v4, v12}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v12

    invoke-direct {v0, v12, v13}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v12

    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v11

    const-string v12, "/dia  \u2022  Rota: "

    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v11

    const-string v12, "fee_cents"

    invoke-virtual {v4, v12}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v12

    invoke-direct {v0, v12, v13}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v12

    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v11

    const-string v12, "/dia"

    invoke-virtual {v11, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v11

    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v11

    invoke-direct {v0, v3, v11}, Lbr/com/corridacerta/Rota77FinancePanel;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    const-string v11, "costs"

    invoke-virtual {v4, v11}, Lorg/json/JSONObject;->getJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v11

    new-instance v12, Ljava/lang/StringBuilder;

    const-string v13, "tank_cents"

    invoke-virtual {v11, v13}, Lorg/json/JSONObject;->getLong(Ljava/lang/String;)J

    move-result-wide v14

    long-to-double v14, v14

    const-string v6, "tank_km"

    invoke-virtual {v11, v6}, Lorg/json/JSONObject;->getDouble(Ljava/lang/String;)D

    move-result-wide v16

    div-double v14, v14, v16

    invoke-static {v14, v15}, Ljava/lang/Math;->round(D)J

    move-result-wide v14

    invoke-direct {v0, v14, v15}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v14

    invoke-static {v14}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v14

    invoke-direct {v12, v14}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v14, "/km"

    invoke-virtual {v12, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v12

    invoke-virtual {v12}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v12

    const-string v14, "GASOLINA POR KM"

    invoke-direct {v0, v3, v14, v12}, Lbr/com/corridacerta/Rota77FinancePanel;->metric(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    .line 25
    new-instance v12, Ljava/lang/StringBuilder;

    const-string v14, "Consumo: "

    invoke-direct {v12, v14}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v11, v6}, Lorg/json/JSONObject;->getDouble(Ljava/lang/String;)D

    move-result-wide v14

    const-string v6, "tank_litres"

    invoke-virtual {v11, v6}, Lorg/json/JSONObject;->getDouble(Ljava/lang/String;)D

    move-result-wide v16

    div-double v14, v14, v16

    invoke-direct {v0, v14, v15}, Lbr/com/corridacerta/Rota77FinancePanel;->num(D)Ljava/lang/String;

    move-result-object v14

    invoke-virtual {v12, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v12

    const-string v14, " km/l \u2022 litro: "

    invoke-virtual {v12, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v12

    invoke-virtual {v11, v13}, Lorg/json/JSONObject;->getLong(Ljava/lang/String;)J

    move-result-wide v13

    long-to-double v13, v13

    invoke-virtual {v11, v6}, Lorg/json/JSONObject;->getDouble(Ljava/lang/String;)D

    move-result-wide v15

    div-double/2addr v13, v15

    invoke-static {v13, v14}, Ljava/lang/Math;->round(D)J

    move-result-wide v13

    invoke-direct {v0, v13, v14}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v6

    invoke-virtual {v12, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v6

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v6

    invoke-direct {v0, v3, v6}, Lbr/com/corridacerta/Rota77FinancePanel;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    .line 26
    if-eqz v1, :cond_9

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v10}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v11

    invoke-direct {v0, v11, v12}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v6

    invoke-virtual {v1, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v6, " \u2022 extras informados: "

    invoke-virtual {v1, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v6, "extra_cents"

    invoke-virtual {v4, v6}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v11

    invoke-direct {v0, v11, v12}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v4, "\nO aluguel e o Rota s\u00e3o descontados desta sobra uma \u00fanica vez."

    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v3, v1}, Lbr/com/corridacerta/Rota77FinancePanel;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    .line 27
    :cond_9
    new-instance v1, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda8;

    invoke-direct {v1, v0}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda8;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;)V

    const-string v4, "Configurar aluguel e consumo"

    invoke-direct {v0, v3, v4, v1}, Lbr/com/corridacerta/Rota77FinancePanel;->button(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/Runnable;)V

    new-instance v1, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda9;

    invoke-direct {v1, v0}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda9;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;)V

    const-string v4, "Como esta conta funciona?"

    invoke-direct {v0, v3, v4, v1}, Lbr/com/corridacerta/Rota77FinancePanel;->button(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 29
    :cond_a
    iget-object v1, v0, Lbr/com/corridacerta/Rota77FinancePanel;->selected:Ljava/lang/String;

    const/4 v3, 0x0

    const/4 v4, 0x7

    invoke-virtual {v1, v3, v4}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v1

    iget-object v4, v0, Lbr/com/corridacerta/Rota77FinancePanel;->book:Lbr/com/corridacerta/Rota77Finance;

    iget-object v6, v0, Lbr/com/corridacerta/Rota77FinancePanel;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-virtual {v4, v1, v2, v6}, Lbr/com/corridacerta/Rota77Finance;->month(Ljava/lang/String;Ljava/lang/String;Lbr/com/corridacerta/Rota77Ledger;)Lorg/json/JSONObject;

    move-result-object v4

    new-instance v6, Ljava/lang/StringBuilder;

    const-string v11, "M\u00eas \u2022 "

    invoke-direct {v6, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v6, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v6

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v6

    invoke-direct {v0, v6}, Lbr/com/corridacerta/Rota77FinancePanel;->card(Ljava/lang/String;)Landroid/widget/LinearLayout;

    move-result-object v6

    const-string v11, "missing_days"

    invoke-virtual {v4, v11}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v12

    if-nez v12, :cond_b

    const/4 v3, 0x1

    :cond_b
    if-eqz v3, :cond_c

    const-string v3, "SOBRA ESTIMADA DO PER\u00cdODO"

    goto :goto_7

    :cond_c
    const-string v3, "SALDO PARCIAL \u2022 PEND\u00caNCIAS"

    :goto_7
    invoke-virtual {v4, v5}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v12

    invoke-direct {v0, v12, v13}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v5

    invoke-direct {v0, v6, v3, v5}, Lbr/com/corridacerta/Rota77FinancePanel;->metric(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;)V

    new-instance v3, Ljava/lang/StringBuilder;

    const-string v5, "days"

    invoke-virtual {v4, v5}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v5

    invoke-static {v5}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    move-result-object v5

    invoke-direct {v3, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v5, " dias no per\u00edodo \u2022 "

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v4, v11}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v5

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v5, " sem fechamento \u2022 "

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v5, "estimated_periods"

    invoke-virtual {v4, v5}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v5

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v5, " per\u00edodo(s) estimado(s)"

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-direct {v0, v6, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    new-instance v3, Ljava/lang/StringBuilder;

    const-string v5, "Rota: "

    invoke-direct {v3, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v5, "rota_cents"

    invoke-virtual {v4, v5}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v11

    invoke-direct {v0, v11, v12}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v5, " \u2022 99: "

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v5, "other99_cents"

    invoke-virtual {v4, v5}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v11

    invoke-direct {v0, v11, v12}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v5, " \u2022 Uber/outros: "

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v5, "other_income_cents"

    invoke-virtual {v4, v5}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v11

    invoke-direct {v0, v11, v12}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-direct {v0, v6, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v10}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v10

    invoke-direct {v0, v10, v11}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v5, " (antes dos fixos)\nReceitas: "

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v4, v7}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v7

    invoke-direct {v0, v7, v8}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v5, "\nCustos: "

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v5, "cost_cents"

    invoke-virtual {v4, v5}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v7

    invoke-direct {v0, v7, v8}, Lbr/com/corridacerta/Rota77FinancePanel;->money(J)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const-string v5, "\nKm informados: "

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v4, v9}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v4

    invoke-direct {v0, v4, v5}, Lbr/com/corridacerta/Rota77FinancePanel;->num(D)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-direct {v0, v6, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    const-string v3, "Soma at\u00e9 hoje; dias faltantes podem mudar o saldo."

    invoke-direct {v0, v6, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->note(Landroid/widget/LinearLayout;Ljava/lang/String;)V

    new-instance v3, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda10;

    invoke-direct {v3, v0, v1, v2}, Lbr/com/corridacerta/Rota77FinancePanel$$ExternalSyntheticLambda10;-><init>(Lbr/com/corridacerta/Rota77FinancePanel;Ljava/lang/String;Ljava/lang/String;)V

    const-string v1, "Exportar relat\u00f3rio CSV deste m\u00eas"

    invoke-direct {v0, v6, v1, v3}, Lbr/com/corridacerta/Rota77FinancePanel;->button(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 30
    return-void
.end method

.class public final Lbr/com/corridacerta/TagPanel99;
.super Ljava/lang/Object;
.source "TagPanel99.java"


# static fields
.field private static generation:J

.field private static final main:Landroid/os/Handler;

.field private static manager:Landroid/view/WindowManager;

.field private static newest:J

.field private static owner:Lbr/com/corridacerta/CopilotService;

.field private static view:Landroid/widget/LinearLayout;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 5
    new-instance v0, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v1

    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    sput-object v0, Lbr/com/corridacerta/TagPanel99;->main:Landroid/os/Handler;

    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 4
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method private static dp(Lbr/com/corridacerta/CopilotService;F)I
    .locals 0

    .line 9
    invoke-virtual {p0}, Lbr/com/corridacerta/CopilotService;->getResources()Landroid/content/res/Resources;

    move-result-object p0

    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object p0

    iget p0, p0, Landroid/util/DisplayMetrics;->density:F

    mul-float/2addr p1, p0

    invoke-static {p1}, Ljava/lang/Math;->round(F)I

    move-result p0

    return p0
.end method

.method public static elsewhere(Lbr/com/corridacerta/CopilotService;Ljava/lang/CharSequence;)V
    .locals 1

    .line 7
    if-eqz p1, :cond_0

    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p0}, Lbr/com/corridacerta/CopilotService;->getPackageName()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-eqz p1, :cond_0

    return-void

    :cond_0
    sget-object p1, Lbr/com/corridacerta/TagPanel99;->main:Landroid/os/Handler;

    new-instance v0, Lbr/com/corridacerta/TagPanel99$$ExternalSyntheticLambda3;

    invoke-direct {v0, p0}, Lbr/com/corridacerta/TagPanel99$$ExternalSyntheticLambda3;-><init>(Lbr/com/corridacerta/CopilotService;)V

    invoke-virtual {p1, v0}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    return-void
.end method

.method private static foreground(Lbr/com/corridacerta/CopilotService;)Z
    .locals 2

    .line 6
    const/4 v0, 0x0

    const/4 v1, 0x0

    :try_start_0
    invoke-virtual {p0}, Lbr/com/corridacerta/CopilotService;->getRootInActiveWindow()Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v1

    if-eqz v1, :cond_0

    invoke-virtual {v1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getPackageName()Ljava/lang/CharSequence;

    move-result-object p0

    invoke-static {p0}, Lbr/com/corridacerta/Receipt99Reader;->is99(Ljava/lang/CharSequence;)Z

    move-result p0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    if-eqz p0, :cond_0

    const/4 v0, 0x1

    :cond_0
    if-eqz v1, :cond_1

    invoke-virtual {v1}, Landroid/view/accessibility/AccessibilityNodeInfo;->recycle()V

    :cond_1
    return v0

    :catchall_0
    move-exception p0

    if-eqz v1, :cond_2

    invoke-virtual {v1}, Landroid/view/accessibility/AccessibilityNodeInfo;->recycle()V

    :cond_2
    throw p0

    :catch_0
    move-exception p0

    if-eqz v1, :cond_3

    invoke-virtual {v1}, Landroid/view/accessibility/AccessibilityNodeInfo;->recycle()V

    :cond_3
    return v0
.end method

.method private static hideNow()V
    .locals 4

    .line 16
    sget-wide v0, Lbr/com/corridacerta/TagPanel99;->generation:J

    const-wide/16 v2, 0x1

    add-long/2addr v0, v2

    sput-wide v0, Lbr/com/corridacerta/TagPanel99;->generation:J

    sget-object v0, Lbr/com/corridacerta/TagPanel99;->view:Landroid/widget/LinearLayout;

    if-eqz v0, :cond_0

    sget-object v0, Lbr/com/corridacerta/TagPanel99;->manager:Landroid/view/WindowManager;

    if-eqz v0, :cond_0

    :try_start_0
    sget-object v0, Lbr/com/corridacerta/TagPanel99;->manager:Landroid/view/WindowManager;

    sget-object v1, Lbr/com/corridacerta/TagPanel99;->view:Landroid/widget/LinearLayout;

    invoke-interface {v0, v1}, Landroid/view/WindowManager;->removeView(Landroid/view/View;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception v0

    :cond_0
    :goto_0
    const/4 v0, 0x0

    sput-object v0, Lbr/com/corridacerta/TagPanel99;->view:Landroid/widget/LinearLayout;

    sput-object v0, Lbr/com/corridacerta/TagPanel99;->manager:Landroid/view/WindowManager;

    sput-object v0, Lbr/com/corridacerta/TagPanel99;->owner:Lbr/com/corridacerta/CopilotService;

    return-void
.end method

.method static synthetic lambda$0(Lbr/com/corridacerta/CopilotService;)V
    .locals 2

    .line 7
    invoke-static {p0}, Lbr/com/corridacerta/TagPanel99;->foreground(Lbr/com/corridacerta/CopilotService;)Z

    move-result p0

    if-nez p0, :cond_0

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    sput-wide v0, Lbr/com/corridacerta/TagPanel99;->newest:J

    invoke-static {}, Lbr/com/corridacerta/TagPanel99;->hideNow()V

    :cond_0
    return-void
.end method

.method static synthetic lambda$1(JLbr/com/corridacerta/CopilotService;Lbr/com/corridacerta/core/Offer;Z)V
    .locals 4

    .line 8
    sget-wide v0, Lbr/com/corridacerta/TagPanel99;->newest:J

    cmp-long v0, p0, v0

    if-gez v0, :cond_0

    return-void

    :cond_0
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    sub-long/2addr v0, p0

    const-wide/16 v2, 0xfa0

    cmp-long v0, v0, v2

    if-gtz v0, :cond_4

    invoke-static {p2}, Lbr/com/corridacerta/TagPanel99;->foreground(Lbr/com/corridacerta/CopilotService;)Z

    move-result v0

    if-nez v0, :cond_1

    goto :goto_1

    :cond_1
    if-nez p3, :cond_3

    if-eqz p4, :cond_2

    sput-wide p0, Lbr/com/corridacerta/TagPanel99;->newest:J

    invoke-static {}, Lbr/com/corridacerta/TagPanel99;->hideNow()V

    :cond_2
    return-void

    :cond_3
    sput-wide p0, Lbr/com/corridacerta/TagPanel99;->newest:J

    :try_start_0
    invoke-static {p2, p3}, Lbr/com/corridacerta/TagPanel99;->show(Lbr/com/corridacerta/CopilotService;Lbr/com/corridacerta/core/Offer;)V

    sget-wide p0, Lbr/com/corridacerta/TagPanel99;->generation:J

    const-wide/16 p2, 0x1

    add-long/2addr p0, p2

    sput-wide p0, Lbr/com/corridacerta/TagPanel99;->generation:J

    sget-object p2, Lbr/com/corridacerta/TagPanel99;->main:Landroid/os/Handler;

    new-instance p3, Lbr/com/corridacerta/TagPanel99$$ExternalSyntheticLambda1;

    invoke-direct {p3, p0, p1}, Lbr/com/corridacerta/TagPanel99$$ExternalSyntheticLambda1;-><init>(J)V

    const-wide/16 p0, 0x1770

    invoke-virtual {p2, p3, p0, p1}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception p0

    invoke-static {}, Lbr/com/corridacerta/TagPanel99;->hideNow()V

    const-string p0, "99: painel n\u00e3o p\u00f4de ser exibido"

    invoke-static {p0}, Lbr/com/corridacerta/Receipt99Reader;->failure(Ljava/lang/String;)V

    :goto_0
    return-void

    :cond_4
    :goto_1
    invoke-static {}, Lbr/com/corridacerta/TagPanel99;->hideNow()V

    return-void
.end method

.method static synthetic lambda$2(J)V
    .locals 2

    .line 8
    sget-wide v0, Lbr/com/corridacerta/TagPanel99;->generation:J

    cmp-long p0, p0, v0

    if-nez p0, :cond_0

    invoke-static {}, Lbr/com/corridacerta/TagPanel99;->hideNow()V

    :cond_0
    return-void
.end method

.method static synthetic lambda$3()V
    .locals 0

    .line 15
    invoke-static {}, Lbr/com/corridacerta/TagPanel99;->hideNow()V

    return-void
.end method

.method private static money(D)Ljava/lang/String;
    .locals 1

    .line 11
    const-string v0, "pt-BR"

    invoke-static {v0}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    move-result-object v0

    invoke-static {p0, p1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object p0

    filled-new-array {p0}, [Ljava/lang/Object;

    move-result-object p0

    const-string p1, "R$ %.2f"

    invoke-static {v0, p1, p0}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method public static read(Lbr/com/corridacerta/CopilotService;Ljava/util/List;J)V
    .locals 7
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Lbr/com/corridacerta/CopilotService;",
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;J)V"
        }
    .end annotation

    .line 8
    invoke-static {p1}, Lbr/com/corridacerta/TagOffer99;->parse(Ljava/util/List;)Lbr/com/corridacerta/core/Offer;

    move-result-object v4

    const-string v0, " "

    invoke-static {v0, p1}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Lbr/com/corridacerta/Receipt99;->normalized(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    const-string v0, "seus ganhos"

    invoke-virtual {p1, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0

    if-nez v0, :cond_0

    const-string v0, "confirmar oferta"

    invoke-virtual {p1, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0

    if-nez v0, :cond_0

    const-string v0, "aguardando passageiro"

    invoke-virtual {p1, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0

    if-nez v0, :cond_0

    const-string v0, "passageiro confirmando"

    invoke-virtual {p1, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0

    if-nez v0, :cond_0

    const-string v0, "iniciar corrida"

    invoke-virtual {p1, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0

    if-nez v0, :cond_0

    const-string v0, "finalizar corrida"

    invoke-virtual {p1, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0

    if-nez v0, :cond_0

    const-string v0, "buscando"

    invoke-virtual {p1, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0

    if-nez v0, :cond_0

    const-string v0, "corrida cancelada"

    invoke-virtual {p1, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result p1

    if-nez p1, :cond_0

    const/4 p1, 0x0

    goto :goto_0

    :cond_0
    const/4 p1, 0x1

    :goto_0
    move v5, p1

    sget-object p1, Lbr/com/corridacerta/TagPanel99;->main:Landroid/os/Handler;

    new-instance v6, Lbr/com/corridacerta/TagPanel99$$ExternalSyntheticLambda0;

    move-object v0, v6

    move-wide v1, p2

    move-object v3, p0

    invoke-direct/range {v0 .. v5}, Lbr/com/corridacerta/TagPanel99$$ExternalSyntheticLambda0;-><init>(JLbr/com/corridacerta/CopilotService;Lbr/com/corridacerta/core/Offer;Z)V

    invoke-virtual {p1, v6}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    return-void
.end method

.method private static show(Lbr/com/corridacerta/CopilotService;Lbr/com/corridacerta/core/Offer;)V
    .locals 11

    .line 12
    sget-object v0, Lbr/com/corridacerta/TagPanel99;->owner:Lbr/com/corridacerta/CopilotService;

    if-eq v0, p0, :cond_0

    invoke-static {}, Lbr/com/corridacerta/TagPanel99;->hideNow()V

    sput-object p0, Lbr/com/corridacerta/TagPanel99;->owner:Lbr/com/corridacerta/CopilotService;

    :cond_0
    sget-object v0, Lbr/com/corridacerta/TagPanel99;->view:Landroid/widget/LinearLayout;

    if-nez v0, :cond_1

    const-string v0, "window"

    invoke-virtual {p0, v0}, Lbr/com/corridacerta/CopilotService;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/view/WindowManager;

    sput-object v0, Lbr/com/corridacerta/TagPanel99;->manager:Landroid/view/WindowManager;

    new-instance v0, Landroid/widget/LinearLayout;

    invoke-direct {v0, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    sput-object v0, Lbr/com/corridacerta/TagPanel99;->view:Landroid/widget/LinearLayout;

    sget-object v0, Lbr/com/corridacerta/TagPanel99;->view:Landroid/widget/LinearLayout;

    const/4 v1, 0x1

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setOrientation(I)V

    sget-object v0, Lbr/com/corridacerta/TagPanel99;->view:Landroid/widget/LinearLayout;

    const/high16 v1, 0x41600000    # 14.0f

    invoke-static {p0, v1}, Lbr/com/corridacerta/TagPanel99;->dp(Lbr/com/corridacerta/CopilotService;F)I

    move-result v2

    const/high16 v3, 0x41200000    # 10.0f

    invoke-static {p0, v3}, Lbr/com/corridacerta/TagPanel99;->dp(Lbr/com/corridacerta/CopilotService;F)I

    move-result v4

    invoke-static {p0, v1}, Lbr/com/corridacerta/TagPanel99;->dp(Lbr/com/corridacerta/CopilotService;F)I

    move-result v1

    invoke-static {p0, v3}, Lbr/com/corridacerta/TagPanel99;->dp(Lbr/com/corridacerta/CopilotService;F)I

    move-result v3

    invoke-virtual {v0, v2, v4, v1, v3}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    new-instance v0, Landroid/view/WindowManager$LayoutParams;

    invoke-virtual {p0}, Lbr/com/corridacerta/CopilotService;->getResources()Landroid/content/res/Resources;

    move-result-object v1

    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v1

    iget v1, v1, Landroid/util/DisplayMetrics;->widthPixels:I

    const/high16 v2, 0x41e00000    # 28.0f

    invoke-static {p0, v2}, Lbr/com/corridacerta/TagPanel99;->dp(Lbr/com/corridacerta/CopilotService;F)I

    move-result v2

    sub-int v6, v1, v2

    const/16 v9, 0x18

    const/4 v10, -0x3

    const/4 v7, -0x2

    const/16 v8, 0x7f0

    move-object v5, v0

    invoke-direct/range {v5 .. v10}, Landroid/view/WindowManager$LayoutParams;-><init>(IIIII)V

    const/16 v1, 0x31

    iput v1, v0, Landroid/view/WindowManager$LayoutParams;->gravity:I

    const/high16 v1, 0x429c0000    # 78.0f

    invoke-static {p0, v1}, Lbr/com/corridacerta/TagPanel99;->dp(Lbr/com/corridacerta/CopilotService;F)I

    move-result v1

    iput v1, v0, Landroid/view/WindowManager$LayoutParams;->y:I

    sget-object v1, Lbr/com/corridacerta/TagPanel99;->manager:Landroid/view/WindowManager;

    sget-object v2, Lbr/com/corridacerta/TagPanel99;->view:Landroid/widget/LinearLayout;

    invoke-interface {v1, v2, v0}, Landroid/view/WindowManager;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 13
    :cond_1
    sget-object v0, Lbr/com/corridacerta/TagPanel99;->view:Landroid/widget/LinearLayout;

    invoke-virtual {v0}, Landroid/widget/LinearLayout;->removeAllViews()V

    invoke-static {p1}, Lbr/com/corridacerta/FareColors;->foreground(Lbr/com/corridacerta/core/Offer;)I

    move-result v0

    new-instance v1, Landroid/graphics/drawable/GradientDrawable;

    invoke-direct {v1}, Landroid/graphics/drawable/GradientDrawable;-><init>()V

    invoke-static {p1}, Lbr/com/corridacerta/FareColors;->background(Lbr/com/corridacerta/core/Offer;)I

    move-result v2

    invoke-virtual {v1, v2}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    const/high16 v2, 0x41a00000    # 20.0f

    invoke-static {p0, v2}, Lbr/com/corridacerta/TagPanel99;->dp(Lbr/com/corridacerta/CopilotService;F)I

    move-result v2

    int-to-float v2, v2

    invoke-virtual {v1, v2}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V

    sget-object v2, Lbr/com/corridacerta/TagPanel99;->view:Landroid/widget/LinearLayout;

    invoke-virtual {v2, v1}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 14
    sget-object v1, Lbr/com/corridacerta/TagPanel99;->view:Landroid/widget/LinearLayout;

    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "99 \u2022 "

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-static {p1}, Lbr/com/corridacerta/FareColors;->label(Lbr/com/corridacerta/core/Offer;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0x11

    invoke-static {p0, v2, v3, v0}, Lbr/com/corridacerta/TagPanel99;->text(Lbr/com/corridacerta/CopilotService;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v2

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-static {p1}, Lbr/com/corridacerta/FareColors;->rate(Lbr/com/corridacerta/core/Offer;)D

    move-result-wide v1

    invoke-static {p1}, Lbr/com/corridacerta/TagOffer99;->hourly(Lbr/com/corridacerta/core/Offer;)D

    move-result-wide v3

    sget-object v5, Lbr/com/corridacerta/TagPanel99;->view:Landroid/widget/LinearLayout;

    new-instance v6, Ljava/lang/StringBuilder;

    iget-wide v7, p1, Lbr/com/corridacerta/core/Offer;->price:D

    invoke-static {v7, v8}, Lbr/com/corridacerta/TagPanel99;->money(D)Ljava/lang/String;

    move-result-object v7

    invoke-static {v7}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v7

    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v7, "  \u2022  "

    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v6

    iget-boolean v7, p1, Lbr/com/corridacerta/core/Offer;->partial:Z

    if-nez v7, :cond_2

    invoke-static {v1, v2}, Ljava/lang/Double;->isFinite(D)Z

    move-result v7

    if-eqz v7, :cond_2

    new-instance v7, Ljava/lang/StringBuilder;

    invoke-static {v1, v2}, Lbr/com/corridacerta/TagPanel99;->money(D)Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    invoke-direct {v7, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v1, "/km"

    invoke-virtual {v7, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    goto :goto_0

    :cond_2
    const-string v1, "Km incompletos"

    :goto_0
    invoke-virtual {v6, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    const/16 v2, 0x17

    invoke-static {p0, v1, v2, v0}, Lbr/com/corridacerta/TagPanel99;->text(Lbr/com/corridacerta/CopilotService;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v1

    invoke-virtual {v5, v1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-static {v3, v4}, Ljava/lang/Double;->isFinite(D)Z

    move-result v1

    if-eqz v1, :cond_3

    sget-object v1, Lbr/com/corridacerta/TagPanel99;->view:Landroid/widget/LinearLayout;

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-static {v3, v4}, Lbr/com/corridacerta/TagPanel99;->money(D)Ljava/lang/String;

    move-result-object v3

    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v3

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v3, "/h \u2022 estimativa da oferta"

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    const/16 v3, 0xd

    invoke-static {p0, v2, v3, v0}, Lbr/com/corridacerta/TagPanel99;->text(Lbr/com/corridacerta/CopilotService;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object v2

    invoke-virtual {v1, v2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    :cond_3
    sget-object v1, Lbr/com/corridacerta/TagPanel99;->view:Landroid/widget/LinearLayout;

    invoke-static {v1, p1}, Lbr/com/corridacerta/OfferTags;->add(Landroid/widget/LinearLayout;Lbr/com/corridacerta/core/Offer;)V

    sget-object p1, Lbr/com/corridacerta/TagPanel99;->view:Landroid/widget/LinearLayout;

    const-string v1, "An\u00e1lise visual \u2022 aceite manual na 99"

    const/16 v2, 0xb

    invoke-static {p0, v1, v2, v0}, Lbr/com/corridacerta/TagPanel99;->text(Lbr/com/corridacerta/CopilotService;Ljava/lang/String;II)Landroid/widget/TextView;

    move-result-object p0

    invoke-virtual {p1, p0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-void
.end method

.method public static stop()V
    .locals 2

    .line 15
    sget-object v0, Lbr/com/corridacerta/TagPanel99;->main:Landroid/os/Handler;

    new-instance v1, Lbr/com/corridacerta/TagPanel99$$ExternalSyntheticLambda2;

    invoke-direct {v1}, Lbr/com/corridacerta/TagPanel99$$ExternalSyntheticLambda2;-><init>()V

    invoke-virtual {v0, v1}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    return-void
.end method

.method private static text(Lbr/com/corridacerta/CopilotService;Ljava/lang/String;II)Landroid/widget/TextView;
    .locals 1

    .line 10
    new-instance v0, Landroid/widget/TextView;

    invoke-direct {v0, p0}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V

    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    int-to-float p1, p2

    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setTextSize(F)V

    invoke-virtual {v0, p3}, Landroid/widget/TextView;->setTextColor(I)V

    const/high16 p1, 0x40400000    # 3.0f

    invoke-static {p0, p1}, Lbr/com/corridacerta/TagPanel99;->dp(Lbr/com/corridacerta/CopilotService;F)I

    move-result p2

    invoke-static {p0, p1}, Lbr/com/corridacerta/TagPanel99;->dp(Lbr/com/corridacerta/CopilotService;F)I

    move-result p0

    const/4 p1, 0x0

    invoke-virtual {v0, p1, p2, p1, p0}, Landroid/widget/TextView;->setPadding(IIII)V

    return-object v0
.end method

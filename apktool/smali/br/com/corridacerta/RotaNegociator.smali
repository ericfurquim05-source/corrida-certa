.class public final Lbr/com/corridacerta/RotaNegociator;
.super Ljava/lang/Object;
.source "RotaNegociator.java"


# static fields
.field private static blocked:Z

.field private static key:Ljava/lang/String;

.field private static lastStep:J

.field private static next:J

.field private static order:Ljava/lang/String;

.field private static original:J

.field private static owner:Landroid/accessibilityservice/AccessibilityService;

.field private static phase:I

.field private static previousValue:J

.field private static record:Ljava/lang/String;

.field private static sent:Ljava/lang/String;

.field private static sentAt:J

.field private static status:Ljava/lang/String;

.field private static target:J

.field private static until:J


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 5
    const-string v0, ""

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->record:Ljava/lang/String;

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->order:Ljava/lang/String;

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->key:Ljava/lang/String;

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->sent:Ljava/lang/String;

    const-string v0, "aguardando Negocia 77"

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    const-wide/16 v0, -0x1

    sput-wide v0, Lbr/com/corridacerta/RotaNegociator;->previousValue:J

    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 4
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static blocksAcceptance()Z
    .locals 1

    .line 6
    sget-boolean v0, Lbr/com/corridacerta/RotaNegociator;->blocked:Z

    return v0
.end method

.method private static click(Landroid/view/accessibility/AccessibilityNodeInfo;)Z
    .locals 3

    .line 10
    const/4 v0, 0x0

    move v1, v0

    :goto_0
    const/4 v2, 0x3

    if-ge v1, v2, :cond_2

    if-nez p0, :cond_0

    goto :goto_1

    :cond_0
    invoke-virtual {p0}, Landroid/view/accessibility/AccessibilityNodeInfo;->isVisibleToUser()Z

    move-result v2

    if-eqz v2, :cond_1

    invoke-virtual {p0}, Landroid/view/accessibility/AccessibilityNodeInfo;->isEnabled()Z

    move-result v2

    if-eqz v2, :cond_1

    invoke-virtual {p0}, Landroid/view/accessibility/AccessibilityNodeInfo;->isClickable()Z

    move-result v2

    if-eqz v2, :cond_1

    invoke-virtual {p0}, Landroid/view/accessibility/AccessibilityNodeInfo;->refresh()Z

    move-result v2

    if-eqz v2, :cond_1

    const/16 v0, 0x10

    invoke-virtual {p0, v0}, Landroid/view/accessibility/AccessibilityNodeInfo;->performAction(I)Z

    move-result p0

    return p0

    :cond_1
    add-int/lit8 v1, v1, 0x1

    invoke-virtual {p0}, Landroid/view/accessibility/AccessibilityNodeInfo;->getParent()Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object p0

    goto :goto_0

    :cond_2
    :goto_1
    return v0
.end method

.method private static collect(Landroid/view/accessibility/AccessibilityNodeInfo;Ljava/util/List;[I)V
    .locals 5
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Landroid/view/accessibility/AccessibilityNodeInfo;",
            "Ljava/util/List<",
            "Landroid/view/accessibility/AccessibilityNodeInfo;",
            ">;[I)V"
        }
    .end annotation

    .line 8
    if-eqz p0, :cond_6

    const/4 v0, 0x0

    aget v1, p2, v0

    add-int/lit8 v2, v1, 0x1

    aput v2, p2, v0

    const/16 v2, 0x1f4

    if-le v1, v2, :cond_0

    goto :goto_3

    :cond_0
    invoke-virtual {p0}, Landroid/view/accessibility/AccessibilityNodeInfo;->isVisibleToUser()Z

    move-result v1

    if-eqz v1, :cond_3

    invoke-static {p0}, Lbr/com/corridacerta/RotaNegociator;->label(Landroid/view/accessibility/AccessibilityNodeInfo;)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v1

    if-nez v1, :cond_3

    move v1, v0

    move v2, v1

    :goto_0
    invoke-virtual {p0}, Landroid/view/accessibility/AccessibilityNodeInfo;->getChildCount()I

    move-result v3

    if-lt v1, v3, :cond_1

    if-nez v2, :cond_4

    goto :goto_1

    :cond_1
    invoke-virtual {p0, v1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getChild(I)Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v3

    if-eqz v3, :cond_2

    invoke-virtual {v3}, Landroid/view/accessibility/AccessibilityNodeInfo;->isVisibleToUser()Z

    move-result v4

    if-eqz v4, :cond_2

    invoke-static {v3}, Lbr/com/corridacerta/RotaNegociator;->label(Landroid/view/accessibility/AccessibilityNodeInfo;)Ljava/lang/String;

    move-result-object v3

    invoke-static {p0}, Lbr/com/corridacerta/RotaNegociator;->label(Landroid/view/accessibility/AccessibilityNodeInfo;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_2

    const/4 v2, 0x1

    :cond_2
    add-int/lit8 v1, v1, 0x1

    goto :goto_0

    :cond_3
    invoke-virtual {p0}, Landroid/view/accessibility/AccessibilityNodeInfo;->isVisibleToUser()Z

    move-result v1

    if-eqz v1, :cond_4

    :goto_1
    invoke-interface {p1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_4
    :goto_2
    invoke-virtual {p0}, Landroid/view/accessibility/AccessibilityNodeInfo;->getChildCount()I

    move-result v1

    if-lt v0, v1, :cond_5

    return-void

    :cond_5
    invoke-virtual {p0, v0}, Landroid/view/accessibility/AccessibilityNodeInfo;->getChild(I)Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v1

    invoke-static {v1, p1, p2}, Lbr/com/corridacerta/RotaNegociator;->collect(Landroid/view/accessibility/AccessibilityNodeInfo;Ljava/util/List;[I)V

    add-int/lit8 v0, v0, 0x1

    goto :goto_2

    :cond_6
    :goto_3
    return-void
.end method

.method private static enabled(Lbr/com/corridacerta/CopilotService;)Z
    .locals 1

    .line 11
    invoke-static {p0}, Lbr/com/corridacerta/Busy;->rotaAllowed(Landroid/content/Context;)Z

    move-result v0

    if-eqz v0, :cond_0

    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->automatic(Landroid/content/Context;)Z

    move-result v0

    if-eqz v0, :cond_0

    const-string v0, "rota77"

    invoke-static {p0, v0}, Lbr/com/corridacerta/Store;->platformEnabled(Landroid/content/Context;Ljava/lang/String;)Z

    move-result p0

    if-eqz p0, :cond_0

    const/4 p0, 0x1

    return p0

    :cond_0
    const/4 p0, 0x0

    return p0
.end method

.method private static label(Landroid/view/accessibility/AccessibilityNodeInfo;)Ljava/lang/String;
    .locals 1

    .line 9
    invoke-virtual {p0}, Landroid/view/accessibility/AccessibilityNodeInfo;->getText()Ljava/lang/CharSequence;

    move-result-object v0

    if-eqz v0, :cond_0

    invoke-virtual {p0}, Landroid/view/accessibility/AccessibilityNodeInfo;->getText()Ljava/lang/CharSequence;

    move-result-object v0

    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    move-result v0

    if-lez v0, :cond_0

    invoke-virtual {p0}, Landroid/view/accessibility/AccessibilityNodeInfo;->getText()Ljava/lang/CharSequence;

    move-result-object p0

    goto :goto_0

    :cond_0
    invoke-virtual {p0}, Landroid/view/accessibility/AccessibilityNodeInfo;->getContentDescription()Ljava/lang/CharSequence;

    move-result-object v0

    if-nez v0, :cond_1

    const-string p0, ""

    goto :goto_1

    :cond_1
    invoke-virtual {p0}, Landroid/view/accessibility/AccessibilityNodeInfo;->getContentDescription()Ljava/lang/CharSequence;

    move-result-object p0

    :goto_0
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p0

    :goto_1
    return-object p0
.end method

.method private static norm(Ljava/lang/String;)Ljava/lang/String;
    .locals 0

    .line 7
    invoke-static {p0}, Lbr/com/corridacerta/Rota77Policy;->normalize(Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method private static root(Lbr/com/corridacerta/CopilotService;)Landroid/view/accessibility/AccessibilityNodeInfo;
    .locals 2

    .line 12
    invoke-static {p0}, Lbr/com/corridacerta/Rota77Acceptor;->negotiationRoot(Lbr/com/corridacerta/CopilotService;)Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v0

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Landroid/view/accessibility/AccessibilityNodeInfo;->getPackageName()Ljava/lang/CharSequence;

    move-result-object v1

    invoke-static {p0, v1}, Lbr/com/corridacerta/Store;->platformFor(Landroid/content/Context;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    const-string v1, "rota77"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-eqz p0, :cond_0

    goto :goto_0

    :cond_0
    const/4 v0, 0x0

    :goto_0
    return-object v0
.end method

.method private static run(Lbr/com/corridacerta/CopilotService;)V
    .locals 32

    .line 14
    move-object/from16 v0, p0

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v1

    sget-object v3, Lbr/com/corridacerta/RotaNegociator;->owner:Landroid/accessibilityservice/AccessibilityService;

    const-wide/16 v4, 0x0

    const-wide/16 v6, -0x1

    const/4 v8, 0x0

    if-eq v3, v0, :cond_0

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->owner:Landroid/accessibilityservice/AccessibilityService;

    sput v8, Lbr/com/corridacerta/RotaNegociator;->phase:I

    const-string v3, ""

    sput-object v3, Lbr/com/corridacerta/RotaNegociator;->key:Ljava/lang/String;

    sput-object v3, Lbr/com/corridacerta/RotaNegociator;->sent:Ljava/lang/String;

    sput-wide v4, Lbr/com/corridacerta/RotaNegociator;->next:J

    sput-wide v6, Lbr/com/corridacerta/RotaNegociator;->previousValue:J

    :cond_0
    sget-wide v9, Lbr/com/corridacerta/RotaNegociator;->next:J

    cmp-long v3, v1, v9

    if-gez v3, :cond_1

    return-void

    :cond_1
    const-wide/16 v9, 0xfa

    add-long/2addr v9, v1

    sput-wide v9, Lbr/com/corridacerta/RotaNegociator;->next:J

    .line 15
    sput-boolean v8, Lbr/com/corridacerta/RotaNegociator;->blocked:Z

    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/RotaNegociator;->root(Lbr/com/corridacerta/CopilotService;)Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v3

    if-nez v3, :cond_2

    sput v8, Lbr/com/corridacerta/RotaNegociator;->phase:I

    return-void

    .line 16
    :cond_2
    new-instance v9, Ljava/util/ArrayList;

    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    const/4 v10, 0x1

    new-array v11, v10, [I

    invoke-static {v3, v9, v11}, Lbr/com/corridacerta/RotaNegociator;->collect(Landroid/view/accessibility/AccessibilityNodeInfo;Ljava/util/List;[I)V

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    invoke-interface {v9}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v11

    :goto_0
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    move-result v12

    if-nez v12, :cond_36

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v12

    invoke-static {v12}, Lbr/com/corridacerta/RotaNegociator;->norm(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    .line 17
    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/RotaNegociator;->enabled(Lbr/com/corridacerta/CopilotService;)Z

    move-result v11

    if-nez v11, :cond_3

    sput v8, Lbr/com/corridacerta/RotaNegociator;->phase:I

    const-string v0, "Rota pausado"

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    return-void

    .line 18
    :cond_3
    const-string v11, "sua oferta"

    invoke-virtual {v3, v11}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v11

    const-string v13, "confirmar oferta"

    if-nez v11, :cond_4

    const-string v11, "faca sua oferta"

    invoke-virtual {v3, v11}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v11

    if-nez v11, :cond_4

    const-string v11, "oferta minima"

    invoke-virtual {v3, v11}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v11

    if-eqz v11, :cond_5

    :cond_4
    invoke-virtual {v3, v13}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v11

    if-eqz v11, :cond_5

    move v11, v10

    goto :goto_1

    :cond_5
    move v11, v8

    .line 19
    :goto_1
    if-eqz v11, :cond_27

    sput-boolean v10, Lbr/com/corridacerta/RotaNegociator;->blocked:Z

    sget v11, Lbr/com/corridacerta/RotaNegociator;->phase:I

    if-eqz v11, :cond_26

    sget-wide v15, Lbr/com/corridacerta/RotaNegociator;->until:J

    cmp-long v11, v1, v15

    if-lez v11, :cond_6

    goto/16 :goto_9

    .line 20
    :cond_6
    invoke-static {v12}, Lbr/com/corridacerta/RotaNegociaPolicy;->order(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v11

    sget-object v12, Lbr/com/corridacerta/RotaNegociator;->order:Ljava/lang/String;

    invoke-virtual {v12}, Ljava/lang/String;->isEmpty()Z

    move-result v12

    if-nez v12, :cond_7

    invoke-virtual {v11}, Ljava/lang/String;->isEmpty()Z

    move-result v12

    if-nez v12, :cond_7

    sget-object v12, Lbr/com/corridacerta/RotaNegociator;->order:Ljava/lang/String;

    invoke-virtual {v12, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v11

    if-nez v11, :cond_7

    sput v8, Lbr/com/corridacerta/RotaNegociator;->phase:I

    const-string v0, "Rota: pedido mudou; manual"

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    return-void

    .line 21
    :cond_7
    const-string v11, "(?i)oferta (?:do passageiro|minima).{0,20}?r\\$\\s*(\\d+(?:[.,]\\d{1,2})?)"

    invoke-static {v11}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v11

    invoke-virtual {v11, v3}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v3

    invoke-virtual {v3}, Ljava/util/regex/Matcher;->find()Z

    move-result v11

    if-eqz v11, :cond_25

    invoke-virtual {v3, v10}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v3

    invoke-static {v3}, Lbr/com/corridacerta/RotaNegociaPolicy;->amount(Ljava/lang/String;)J

    move-result-wide v11

    sget-wide v15, Lbr/com/corridacerta/RotaNegociator;->original:J

    cmp-long v3, v11, v15

    if-eqz v3, :cond_8

    goto/16 :goto_8

    .line 22
    :cond_8
    new-instance v3, Landroid/graphics/Rect;

    invoke-direct {v3}, Landroid/graphics/Rect;-><init>()V

    .line 23
    invoke-interface {v9}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v11

    move v14, v8

    const/4 v6, 0x0

    const/4 v12, 0x0

    const/4 v15, 0x0

    :goto_2
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    move-result v7

    if-nez v7, :cond_21

    .line 24
    if-nez v12, :cond_9

    const-string v0, "Rota: confirma\u00e7\u00e3o indispon\u00edvel; manual"

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    return-void

    .line 25
    :cond_9
    const/4 v7, 0x2

    if-eqz v15, :cond_d

    invoke-virtual {v15, v3}, Landroid/view/accessibility/AccessibilityNodeInfo;->getBoundsInScreen(Landroid/graphics/Rect;)V

    invoke-interface {v9}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v9

    const/16 v16, 0x0

    const-wide/16 v19, -0x1

    :goto_3
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    move-result v11

    if-nez v11, :cond_a

    goto :goto_4

    :cond_a
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Landroid/view/accessibility/AccessibilityNodeInfo;

    new-instance v13, Landroid/graphics/Rect;

    invoke-direct {v13}, Landroid/graphics/Rect;-><init>()V

    invoke-virtual {v11, v13}, Landroid/view/accessibility/AccessibilityNodeInfo;->getBoundsInScreen(Landroid/graphics/Rect;)V

    invoke-static {v11}, Lbr/com/corridacerta/RotaNegociator;->label(Landroid/view/accessibility/AccessibilityNodeInfo;)Ljava/lang/String;

    move-result-object v21

    invoke-static/range {v21 .. v21}, Lbr/com/corridacerta/RotaNegociaPolicy;->amount(Ljava/lang/String;)J

    move-result-wide v21

    cmp-long v23, v21, v4

    if-ltz v23, :cond_c

    invoke-virtual {v13}, Landroid/graphics/Rect;->centerX()I

    move-result v4

    iget v5, v3, Landroid/graphics/Rect;->left:I

    if-ge v4, v5, :cond_c

    invoke-virtual {v13}, Landroid/graphics/Rect;->centerY()I

    move-result v4

    invoke-virtual {v3}, Landroid/graphics/Rect;->centerY()I

    move-result v5

    sub-int/2addr v4, v5

    invoke-static {v4}, Ljava/lang/Math;->abs(I)I

    move-result v4

    invoke-virtual {v13}, Landroid/graphics/Rect;->height()I

    move-result v5

    invoke-virtual {v3}, Landroid/graphics/Rect;->height()I

    move-result v13

    invoke-static {v5, v13}, Ljava/lang/Math;->max(II)I

    move-result v5

    div-int/2addr v5, v7

    if-ge v4, v5, :cond_c

    if-eqz v16, :cond_b

    cmp-long v4, v19, v21

    if-eqz v4, :cond_b

    const-string v0, "Rota: valor amb\u00edguo; manual"

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    sput v8, Lbr/com/corridacerta/RotaNegociator;->phase:I

    return-void

    :cond_b
    move-object/from16 v16, v11

    move-wide/from16 v19, v21

    :cond_c
    const-wide/16 v4, 0x0

    goto :goto_3

    :cond_d
    const/16 v16, 0x0

    const-wide/16 v19, -0x1

    .line 26
    :goto_4
    if-ne v14, v10, :cond_e

    if-eqz v6, :cond_e

    invoke-static {v6}, Lbr/com/corridacerta/RotaNegociator;->label(Landroid/view/accessibility/AccessibilityNodeInfo;)Ljava/lang/String;

    move-result-object v3

    invoke-static {v3}, Lbr/com/corridacerta/RotaNegociaPolicy;->amount(Ljava/lang/String;)J

    move-result-wide v19

    move-object/from16 v16, v6

    move-wide/from16 v26, v19

    goto :goto_5

    .line 27
    :cond_e
    move-wide/from16 v26, v19

    :goto_5
    if-eqz v16, :cond_20

    const-wide/16 v3, 0x0

    cmp-long v5, v26, v3

    if-gez v5, :cond_f

    goto/16 :goto_7

    .line 28
    :cond_f
    sget v3, Lbr/com/corridacerta/RotaNegociator;->phase:I

    if-ne v3, v10, :cond_10

    if-ne v14, v10, :cond_10

    if-eqz v6, :cond_10

    new-instance v3, Landroid/os/Bundle;

    invoke-direct {v3}, Landroid/os/Bundle;-><init>()V

    sget-wide v4, Lbr/com/corridacerta/RotaNegociator;->target:J

    invoke-static {v4, v5}, Lbr/com/corridacerta/RotaNegociaPolicy;->input(J)Ljava/lang/String;

    move-result-object v4

    const-string v5, "ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE"

    invoke-virtual {v3, v5, v4}, Landroid/os/Bundle;->putCharSequence(Ljava/lang/String;Ljava/lang/CharSequence;)V

    const/high16 v4, 0x200000

    invoke-virtual {v6, v4, v3}, Landroid/view/accessibility/AccessibilityNodeInfo;->performAction(ILandroid/os/Bundle;)Z

    move-result v3

    if-eqz v3, :cond_10

    sput v7, Lbr/com/corridacerta/RotaNegociator;->phase:I

    sput-wide v1, Lbr/com/corridacerta/RotaNegociator;->lastStep:J

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "Rota: conferindo contraproposta de R$"

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    sget-wide v1, Lbr/com/corridacerta/RotaNegociator;->target:J

    invoke-static {v1, v2}, Lbr/com/corridacerta/RotaNegociaPolicy;->input(J)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    return-void

    .line 29
    :cond_10
    sget v3, Lbr/com/corridacerta/RotaNegociator;->phase:I

    const/4 v4, 0x3

    if-ne v3, v7, :cond_12

    sget-wide v5, Lbr/com/corridacerta/RotaNegociator;->target:J

    cmp-long v3, v26, v5

    if-eqz v3, :cond_12

    sget-wide v5, Lbr/com/corridacerta/RotaNegociator;->lastStep:J

    sub-long v5, v1, v5

    const-wide/16 v13, 0x4b0

    cmp-long v3, v5, v13

    if-gez v3, :cond_11

    return-void

    :cond_11
    sput v4, Lbr/com/corridacerta/RotaNegociator;->phase:I

    const-wide/16 v5, -0x1

    sput-wide v5, Lbr/com/corridacerta/RotaNegociator;->previousValue:J

    .line 30
    :cond_12
    sget v3, Lbr/com/corridacerta/RotaNegociator;->phase:I

    if-ne v3, v10, :cond_13

    sput v4, Lbr/com/corridacerta/RotaNegociator;->phase:I

    .line 31
    :cond_13
    sget v3, Lbr/com/corridacerta/RotaNegociator;->phase:I

    const-wide/16 v5, 0x32

    if-ne v3, v4, :cond_1b

    .line 32
    sget-wide v13, Lbr/com/corridacerta/RotaNegociator;->previousValue:J

    const-wide/16 v19, 0x0

    cmp-long v3, v13, v19

    if-ltz v3, :cond_17

    sget-wide v13, Lbr/com/corridacerta/RotaNegociator;->previousValue:J

    cmp-long v3, v26, v13

    if-nez v3, :cond_15

    sget-wide v3, Lbr/com/corridacerta/RotaNegociator;->lastStep:J

    sub-long/2addr v1, v3

    const-wide/16 v3, 0x5dc

    cmp-long v0, v1, v3

    if-gez v0, :cond_14

    return-void

    :cond_14
    sput v8, Lbr/com/corridacerta/RotaNegociator;->phase:I

    const-string v0, "Rota: bot\u00e3o +0,5 n\u00e3o alterou o valor; manual"

    :goto_6
    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    return-void

    :cond_15
    sget-wide v13, Lbr/com/corridacerta/RotaNegociator;->previousValue:J

    add-long/2addr v13, v5

    cmp-long v3, v26, v13

    if-eqz v3, :cond_16

    sput v8, Lbr/com/corridacerta/RotaNegociator;->phase:I

    const-string v0, "Rota: valor mudou fora do passo previsto; manual"

    goto :goto_6

    :cond_16
    const-wide/16 v13, -0x1

    sput-wide v13, Lbr/com/corridacerta/RotaNegociator;->previousValue:J

    .line 33
    :cond_17
    sget-wide v13, Lbr/com/corridacerta/RotaNegociator;->target:J

    cmp-long v3, v26, v13

    if-gez v3, :cond_1a

    if-nez v15, :cond_18

    sput v8, Lbr/com/corridacerta/RotaNegociator;->phase:I

    const-string v0, "Rota: ajuste de valor indispon\u00edvel; manual"

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    return-void

    :cond_18
    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/RotaNegociator;->enabled(Lbr/com/corridacerta/CopilotService;)Z

    move-result v3

    if-eqz v3, :cond_19

    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/RotaNegociator;->root(Lbr/com/corridacerta/CopilotService;)Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v0

    if-eqz v0, :cond_19

    invoke-static {v15}, Lbr/com/corridacerta/RotaNegociator;->click(Landroid/view/accessibility/AccessibilityNodeInfo;)Z

    move-result v0

    if-eqz v0, :cond_19

    sput-wide v26, Lbr/com/corridacerta/RotaNegociator;->previousValue:J

    sput-wide v1, Lbr/com/corridacerta/RotaNegociator;->lastStep:J

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "Rota: ajustando proposta para R$"

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    sget-wide v1, Lbr/com/corridacerta/RotaNegociator;->target:J

    invoke-static {v1, v2}, Lbr/com/corridacerta/RotaNegociaPolicy;->input(J)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    :cond_19
    return-void

    .line 34
    :cond_1a
    sget-wide v13, Lbr/com/corridacerta/RotaNegociator;->target:J

    add-long/2addr v13, v5

    cmp-long v3, v26, v13

    if-ltz v3, :cond_1b

    sput v8, Lbr/com/corridacerta/RotaNegociator;->phase:I

    const-string v0, "Rota: valor acima do ajuste esperado; manual"

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    return-void

    .line 36
    :cond_1b
    sget v3, Lbr/com/corridacerta/RotaNegociator;->phase:I

    if-ne v3, v7, :cond_1c

    sget-wide v13, Lbr/com/corridacerta/RotaNegociator;->target:J

    cmp-long v3, v26, v13

    if-eqz v3, :cond_1d

    :cond_1c
    sget v3, Lbr/com/corridacerta/RotaNegociator;->phase:I

    if-ne v3, v4, :cond_1f

    sget-wide v3, Lbr/com/corridacerta/RotaNegociator;->target:J

    cmp-long v3, v26, v3

    if-ltz v3, :cond_1f

    sget-wide v3, Lbr/com/corridacerta/RotaNegociator;->target:J

    add-long/2addr v3, v5

    cmp-long v3, v26, v3

    if-gez v3, :cond_1f

    .line 37
    :cond_1d
    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/RotaNegociator;->enabled(Lbr/com/corridacerta/CopilotService;)Z

    move-result v3

    if-eqz v3, :cond_1e

    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/RotaNegociator;->root(Lbr/com/corridacerta/CopilotService;)Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v3

    if-eqz v3, :cond_1e

    invoke-static {v12}, Lbr/com/corridacerta/RotaNegociator;->click(Landroid/view/accessibility/AccessibilityNodeInfo;)Z

    move-result v3

    if-eqz v3, :cond_1e

    sget-object v3, Lbr/com/corridacerta/RotaNegociator;->key:Ljava/lang/String;

    sput-object v3, Lbr/com/corridacerta/RotaNegociator;->sent:Ljava/lang/String;

    sput-wide v1, Lbr/com/corridacerta/RotaNegociator;->sentAt:J

    sput v8, Lbr/com/corridacerta/RotaNegociator;->phase:I

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "Rota: proposta de R$"

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-static/range {v26 .. v27}, Lbr/com/corridacerta/RotaNegociaPolicy;->input(J)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v2, " enviada; aguardando passageiro"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    sput-object v1, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Rota77App;->ledger(Landroid/content/Context;)Lbr/com/corridacerta/Rota77Ledger;

    move-result-object v24

    sget-object v25, Lbr/com/corridacerta/RotaNegociator;->record:Ljava/lang/String;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v28

    invoke-virtual/range {v24 .. v29}, Lbr/com/corridacerta/Rota77Ledger;->proposal(Ljava/lang/String;JJ)V

    sget-object v1, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    invoke-static {v0, v1, v10}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    move-result-object v0

    invoke-virtual {v0}, Landroid/widget/Toast;->show()V

    :cond_1e
    return-void

    .line 39
    :cond_1f
    return-void

    .line 27
    :cond_20
    :goto_7
    const-string v0, "Rota: valor do campo n\u00e3o identificado; manual"

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    return-void

    .line 23
    :cond_21
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Landroid/view/accessibility/AccessibilityNodeInfo;

    invoke-static {v4}, Lbr/com/corridacerta/RotaNegociator;->label(Landroid/view/accessibility/AccessibilityNodeInfo;)Ljava/lang/String;

    move-result-object v5

    invoke-static {v5}, Lbr/com/corridacerta/RotaNegociator;->norm(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v4}, Landroid/view/accessibility/AccessibilityNodeInfo;->isEditable()Z

    move-result v7

    if-eqz v7, :cond_22

    invoke-virtual {v4}, Landroid/view/accessibility/AccessibilityNodeInfo;->isEnabled()Z

    move-result v7

    if-eqz v7, :cond_22

    add-int/lit8 v14, v14, 0x1

    move-object v6, v4

    :cond_22
    invoke-virtual {v5, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v7

    if-eqz v7, :cond_23

    move-object v12, v4

    :cond_23
    const-string v7, "\\+\\s*0[,.]5(?:0)?"

    invoke-virtual {v5, v7}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result v5

    if-eqz v5, :cond_24

    move-object v15, v4

    :cond_24
    const-wide/16 v4, 0x0

    goto/16 :goto_2

    .line 21
    :cond_25
    :goto_8
    sput v8, Lbr/com/corridacerta/RotaNegociator;->phase:I

    const-string v0, "Rota: oferta m\u00ednima mudou; manual"

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    return-void

    .line 19
    :cond_26
    :goto_9
    const-string v0, "Rota: oferta customizada sem v\u00ednculo; manual"

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    return-void

    .line 41
    :cond_27
    sget v4, Lbr/com/corridacerta/RotaNegociator;->phase:I

    if-eqz v4, :cond_29

    sget-wide v4, Lbr/com/corridacerta/RotaNegociator;->until:J

    cmp-long v4, v1, v4

    if-gez v4, :cond_28

    sput-boolean v10, Lbr/com/corridacerta/RotaNegociator;->blocked:Z

    return-void

    :cond_28
    sput v8, Lbr/com/corridacerta/RotaNegociator;->phase:I

    .line 42
    :cond_29
    const-string v4, "negocia"

    invoke-virtual {v3, v4}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v3

    if-nez v3, :cond_2a

    return-void

    .line 43
    :cond_2a
    const-string v3, "(?i)^aceitar por r\\$\\s*(\\d+(?:[.,]\\d{1,2})?)(?:\\s*\\(\\d+\\))?$"

    invoke-static {v3}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v4

    .line 44
    invoke-interface {v9}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v5

    move v3, v8

    const-wide/16 v6, -0x1

    :cond_2b
    :goto_a
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v11

    if-nez v11, :cond_35

    .line 45
    invoke-static {v12}, Lbr/com/corridacerta/RotaNegociaPolicy;->distance(Ljava/lang/String;)Ljava/math/BigDecimal;

    move-result-object v4

    if-ne v3, v10, :cond_34

    const-wide/16 v13, 0x0

    cmp-long v3, v6, v13

    if-ltz v3, :cond_34

    if-nez v4, :cond_2c

    goto/16 :goto_c

    .line 46
    :cond_2c
    # 4.51: oferta com bairro ou mercado da lista de alertas não é negociada sozinha
    invoke-static {v12}, Lbr/com/corridacerta/Alertas;->blocksAuto(Ljava/lang/String;)Z

    move-result v5

    if-eqz v5, :alert_ok_451

    return-void

    :alert_ok_451
    invoke-static {v12}, Lbr/com/corridacerta/Rota77Policy;->manualArea(Ljava/lang/CharSequence;)Z

    move-result v3

    .line 47
    invoke-static {v6, v7, v4, v3}, Lbr/com/corridacerta/RotaNegociaPolicy;->needs(JLjava/math/BigDecimal;Z)Z

    move-result v5

    if-nez v5, :cond_2d

    return-void

    .line 48
    :cond_2d
    sput-boolean v10, Lbr/com/corridacerta/RotaNegociator;->blocked:Z

    .line 49
    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Rota77App;->minimum(Landroid/content/Context;)J

    move-result-wide v26

    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Rota77App;->rateMinimum(Landroid/content/Context;)J

    move-result-wide v28

    move-object/from16 v24, v4

    move/from16 v25, v3

    invoke-static/range {v24 .. v29}, Lbr/com/corridacerta/RotaNegociaPolicy;->target(Ljava/math/BigDecimal;ZJJ)J

    move-result-wide v3

    .line 50
    invoke-static {v12}, Lbr/com/corridacerta/Rota77Policy;->fingerprint(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v5

    sget-object v11, Lbr/com/corridacerta/RotaNegociator;->sent:Ljava/lang/String;

    invoke-virtual {v5, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v11

    if-eqz v11, :cond_2e

    sget-wide v13, Lbr/com/corridacerta/RotaNegociator;->sentAt:J

    sub-long v13, v1, v13

    const-wide/32 v19, 0x1d4c0

    cmp-long v11, v13, v19

    if-gez v11, :cond_2e

    const-string v0, "Rota: proposta j\u00e1 enviada; aguardando passageiro"

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    return-void

    .line 51
    :cond_2e
    nop

    .line 52
    invoke-interface {v9}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v9

    const/4 v14, 0x0

    :cond_2f
    :goto_b
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    move-result v11

    if-nez v11, :cond_32

    .line 53
    if-eq v8, v10, :cond_30

    const-string v0, "Rota: bot\u00e3o Oferta customizada n\u00e3o identificado; manual"

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    return-void

    .line 54
    :cond_30
    sput-object v5, Lbr/com/corridacerta/RotaNegociator;->key:Ljava/lang/String;

    sput-wide v3, Lbr/com/corridacerta/RotaNegociator;->target:J

    sput-wide v6, Lbr/com/corridacerta/RotaNegociator;->original:J

    invoke-static {v12}, Lbr/com/corridacerta/RotaNegociaPolicy;->order(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v3

    sput-object v3, Lbr/com/corridacerta/RotaNegociator;->order:Ljava/lang/String;

    .line 55
    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/RotaNegociator;->enabled(Lbr/com/corridacerta/CopilotService;)Z

    move-result v3

    if-eqz v3, :cond_31

    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/RotaNegociator;->root(Lbr/com/corridacerta/CopilotService;)Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v3

    if-eqz v3, :cond_31

    invoke-static {v14}, Lbr/com/corridacerta/RotaNegociator;->click(Landroid/view/accessibility/AccessibilityNodeInfo;)Z

    move-result v3

    if-eqz v3, :cond_31

    .line 56
    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Rota77App;->ledger(Landroid/content/Context;)Lbr/com/corridacerta/Rota77Ledger;

    move-result-object v24

    sget-object v25, Lbr/com/corridacerta/RotaNegociator;->order:Ljava/lang/String;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v27

    const/16 v31, -0x1

    move-object/from16 v26, v5

    move-wide/from16 v29, v6

    invoke-virtual/range {v24 .. v31}, Lbr/com/corridacerta/Rota77Ledger;->observe(Ljava/lang/String;Ljava/lang/String;JJI)Ljava/lang/String;

    move-result-object v3

    sput-object v3, Lbr/com/corridacerta/RotaNegociator;->record:Ljava/lang/String;

    .line 57
    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Rota77App;->ledger(Landroid/content/Context;)Lbr/com/corridacerta/Rota77Ledger;

    move-result-object v0

    sget-object v3, Lbr/com/corridacerta/RotaNegociator;->record:Ljava/lang/String;

    const-string v4, "negociando proposta; aguardando confirma\u00e7\u00e3o do passageiro"

    invoke-virtual {v0, v3, v4}, Lbr/com/corridacerta/Rota77Ledger;->manual(Ljava/lang/String;Ljava/lang/String;)V

    .line 58
    sput v10, Lbr/com/corridacerta/RotaNegociator;->phase:I

    const-wide/16 v3, 0x3a98

    add-long/2addr v1, v3

    sput-wide v1, Lbr/com/corridacerta/RotaNegociator;->until:J

    const-wide/16 v17, -0x1

    sput-wide v17, Lbr/com/corridacerta/RotaNegociator;->previousValue:J

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "Rota: abrindo proposta de R$"

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    sget-wide v1, Lbr/com/corridacerta/RotaNegociator;->target:J

    invoke-static {v1, v2}, Lbr/com/corridacerta/RotaNegociaPolicy;->input(J)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    .line 60
    :cond_31
    return-void

    .line 52
    :cond_32
    const-wide/16 v17, -0x1

    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Landroid/view/accessibility/AccessibilityNodeInfo;

    invoke-static {v11}, Lbr/com/corridacerta/RotaNegociator;->label(Landroid/view/accessibility/AccessibilityNodeInfo;)Ljava/lang/String;

    move-result-object v13

    invoke-static {v13}, Lbr/com/corridacerta/RotaNegociator;->norm(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v13

    const-string v15, "oferta customizada"

    invoke-virtual {v13, v15}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v15

    if-nez v15, :cond_33

    const-string v15, "fazer oferta"

    invoke-virtual {v13, v15}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v15

    if-nez v15, :cond_33

    const-string v15, "editar oferta"

    invoke-virtual {v13, v15}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v13

    if-eqz v13, :cond_2f

    :cond_33
    add-int/lit8 v8, v8, 0x1

    move-object v14, v11

    goto/16 :goto_b

    .line 45
    :cond_34
    :goto_c
    sput-boolean v10, Lbr/com/corridacerta/RotaNegociator;->blocked:Z

    const-string v0, "Rota: busca, viagem ou valor incompletos; manual"

    sput-object v0, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    return-void

    .line 44
    :cond_35
    const-wide/16 v13, 0x0

    const-wide/16 v17, -0x1

    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Landroid/view/accessibility/AccessibilityNodeInfo;

    invoke-static {v11}, Lbr/com/corridacerta/RotaNegociator;->label(Landroid/view/accessibility/AccessibilityNodeInfo;)Ljava/lang/String;

    move-result-object v11

    invoke-virtual {v11}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v11

    invoke-virtual {v4, v11}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v11

    invoke-virtual {v11}, Ljava/util/regex/Matcher;->matches()Z

    move-result v15

    if-eqz v15, :cond_2b

    invoke-virtual {v11, v10}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v6

    invoke-static {v6}, Lbr/com/corridacerta/RotaNegociaPolicy;->amount(Ljava/lang/String;)J

    move-result-wide v6

    add-int/lit8 v3, v3, 0x1

    goto/16 :goto_a

    .line 16
    :cond_36
    move-wide v13, v4

    move-wide/from16 v17, v6

    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Landroid/view/accessibility/AccessibilityNodeInfo;

    invoke-static {v4}, Lbr/com/corridacerta/RotaNegociator;->label(Landroid/view/accessibility/AccessibilityNodeInfo;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    const/16 v5, 0xa

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-wide v4, v13

    goto/16 :goto_0
.end method

.method public static status()Ljava/lang/String;
    .locals 1

    .line 6
    sget-object v0, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    return-object v0
.end method

.method public static tick(Lbr/com/corridacerta/CopilotService;)V
    .locals 2

    .line 13
    :try_start_0
    invoke-static {p0}, Lbr/com/corridacerta/RotaNegociator;->run(Lbr/com/corridacerta/CopilotService;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception p0

    const/4 v0, 0x0

    sput v0, Lbr/com/corridacerta/RotaNegociator;->phase:I

    const/4 v0, 0x1

    sput-boolean v0, Lbr/com/corridacerta/RotaNegociator;->blocked:Z

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "Rota: conferir manualmente ("

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    move-result-object p0

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    const-string v0, ")"

    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    sput-object p0, Lbr/com/corridacerta/RotaNegociator;->status:Ljava/lang/String;

    :goto_0
    return-void
.end method

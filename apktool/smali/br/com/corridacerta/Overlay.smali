.class public final Lbr/com/corridacerta/Overlay;
.super Ljava/lang/Object;
.source "Overlay.java"


# static fields
.field public static final GREEN:I = -0xdd3aa2

.field public static final GREY:I = -0x635c51

.field public static final RED:I = -0x10bbbc

.field public static final YELLOW:I = -0x533eb


# instance fields
.field private added:Z

.field private blp:Landroid/view/WindowManager$LayoutParams;

.field private bubble:Landroid/widget/TextView;

.field private bubbleAdded:Z

.field private final ctx:Landroid/accessibilityservice/AccessibilityService;

.field private lp:Landroid/view/WindowManager$LayoutParams;

.field private root:Landroid/widget/LinearLayout;

.field private final wm:Landroid/view/WindowManager;


# direct methods
.method static bridge synthetic -$$Nest$fgetblp(Lbr/com/corridacerta/Overlay;)Landroid/view/WindowManager$LayoutParams;
    .locals 0

    iget-object p0, p0, Lbr/com/corridacerta/Overlay;->blp:Landroid/view/WindowManager$LayoutParams;

    return-object p0
.end method

.method static bridge synthetic -$$Nest$fgetbubble(Lbr/com/corridacerta/Overlay;)Landroid/widget/TextView;
    .locals 0

    iget-object p0, p0, Lbr/com/corridacerta/Overlay;->bubble:Landroid/widget/TextView;

    return-object p0
.end method

.method static bridge synthetic -$$Nest$fgetctx(Lbr/com/corridacerta/Overlay;)Landroid/accessibilityservice/AccessibilityService;
    .locals 0

    iget-object p0, p0, Lbr/com/corridacerta/Overlay;->ctx:Landroid/accessibilityservice/AccessibilityService;

    return-object p0
.end method

.method static bridge synthetic -$$Nest$fgetlp(Lbr/com/corridacerta/Overlay;)Landroid/view/WindowManager$LayoutParams;
    .locals 0

    iget-object p0, p0, Lbr/com/corridacerta/Overlay;->lp:Landroid/view/WindowManager$LayoutParams;

    return-object p0
.end method

.method static bridge synthetic -$$Nest$fgetroot(Lbr/com/corridacerta/Overlay;)Landroid/widget/LinearLayout;
    .locals 0

    iget-object p0, p0, Lbr/com/corridacerta/Overlay;->root:Landroid/widget/LinearLayout;

    return-object p0
.end method

.method static bridge synthetic -$$Nest$fgetwm(Lbr/com/corridacerta/Overlay;)Landroid/view/WindowManager;
    .locals 0

    iget-object p0, p0, Lbr/com/corridacerta/Overlay;->wm:Landroid/view/WindowManager;

    return-object p0
.end method

.method static bridge synthetic -$$Nest$mdp(Lbr/com/corridacerta/Overlay;F)I
    .locals 0

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result p0

    return p0
.end method

.method public constructor <init>(Landroid/accessibilityservice/AccessibilityService;)V
    .locals 1

    .line 30
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 31
    iput-object p1, p0, Lbr/com/corridacerta/Overlay;->ctx:Landroid/accessibilityservice/AccessibilityService;

    .line 32
    const-string v0, "window"

    invoke-virtual {p1, v0}, Landroid/accessibilityservice/AccessibilityService;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Landroid/view/WindowManager;

    iput-object p1, p0, Lbr/com/corridacerta/Overlay;->wm:Landroid/view/WindowManager;

    return-void
.end method

.method public static color(I)I
    .locals 1

    const/4 v0, 0x2

    if-ne p0, v0, :cond_0

    const p0, -0xdd3aa2

    goto :goto_0

    :cond_0
    const/4 v0, 0x1

    if-ne p0, v0, :cond_1

    const p0, -0x533eb

    goto :goto_0

    :cond_1
    if-nez p0, :cond_2

    const p0, -0x10bbbc

    goto :goto_0

    :cond_2
    const p0, -0x635c51

    :goto_0
    return p0
.end method

.method private create()V
    .locals 10

    .line 209
    new-instance v0, Landroid/widget/LinearLayout;

    iget-object v1, p0, Lbr/com/corridacerta/Overlay;->ctx:Landroid/accessibilityservice/AccessibilityService;

    invoke-direct {v0, v1}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    iput-object v0, p0, Lbr/com/corridacerta/Overlay;->root:Landroid/widget/LinearLayout;

    const/4 v1, 0x1

    .line 210
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setOrientation(I)V

    .line 211
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->root:Landroid/widget/LinearLayout;

    const/high16 v1, 0x41900000    # 18.0f

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result v2

    const/high16 v3, 0x41400000    # 12.0f

    invoke-direct {p0, v3}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result v4

    invoke-direct {p0, v1}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result v1

    const/high16 v5, 0x41600000    # 14.0f

    invoke-direct {p0, v5}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result v5

    invoke-virtual {v0, v2, v4, v1, v5}, Landroid/widget/LinearLayout;->setPadding(IIII)V

    .line 214
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->ctx:Landroid/accessibilityservice/AccessibilityService;

    invoke-virtual {v0}, Landroid/accessibilityservice/AccessibilityService;->getResources()Landroid/content/res/Resources;

    move-result-object v0

    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v0

    iget v0, v0, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 215
    new-instance v1, Landroid/view/WindowManager$LayoutParams;

    const/high16 v2, 0x41c00000    # 24.0f

    .line 216
    invoke-direct {p0, v2}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result v2

    sub-int v5, v0, v2

    const/16 v8, 0x28

    const/4 v9, -0x3

    const/4 v6, -0x2

    const/16 v7, 0x7f0

    move-object v4, v1

    invoke-direct/range {v4 .. v9}, Landroid/view/WindowManager$LayoutParams;-><init>(IIIII)V

    iput-object v1, p0, Lbr/com/corridacerta/Overlay;->lp:Landroid/view/WindowManager$LayoutParams;

    const v0, 0x800033

    .line 221
    iput v0, v1, Landroid/view/WindowManager$LayoutParams;->gravity:I

    .line 222
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->ctx:Landroid/accessibilityservice/AccessibilityService;

    invoke-virtual {v0}, Landroid/accessibilityservice/AccessibilityService;->getResources()Landroid/content/res/Resources;

    move-result-object v0

    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v0

    iget v0, v0, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 223
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->lp:Landroid/view/WindowManager$LayoutParams;

    iget-object v1, p0, Lbr/com/corridacerta/Overlay;->ctx:Landroid/accessibilityservice/AccessibilityService;

    invoke-static {v1}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v1

    const-string v2, "overlayX2"

    invoke-direct {p0, v3}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result v3

    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v1

    iput v1, v0, Landroid/view/WindowManager$LayoutParams;->x:I

    .line 224
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->lp:Landroid/view/WindowManager$LayoutParams;

    iget-object v1, p0, Lbr/com/corridacerta/Overlay;->ctx:Landroid/accessibilityservice/AccessibilityService;

    invoke-static {v1}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v1

    const/high16 v2, 0x42b40000    # 90.0f

    invoke-direct {p0, v2}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result v2

    const-string v3, "overlayY2"

    invoke-interface {v1, v3, v2}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v1

    iput v1, v0, Landroid/view/WindowManager$LayoutParams;->y:I

    .line 226
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->root:Landroid/widget/LinearLayout;

    new-instance v1, Lbr/com/corridacerta/Overlay$2;

    invoke-direct {v1, p0}, Lbr/com/corridacerta/Overlay$2;-><init>(Lbr/com/corridacerta/Overlay;)V

    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    return-void
.end method

.method private dp(F)I
    .locals 1

    .line 40
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->ctx:Landroid/accessibilityservice/AccessibilityService;

    invoke-virtual {v0}, Landroid/accessibilityservice/AccessibilityService;->getResources()Landroid/content/res/Resources;

    move-result-object v0

    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v0

    iget v0, v0, Landroid/util/DisplayMetrics;->density:F

    mul-float/2addr p1, v0

    invoke-static {p1}, Ljava/lang/Math;->round(F)I

    move-result p1

    return p1
.end method

.method private metric(Ljava/lang/String;Ljava/lang/String;I)Landroid/widget/LinearLayout;
    .locals 5

    .line 178
    new-instance v0, Landroid/widget/LinearLayout;

    iget-object v1, p0, Lbr/com/corridacerta/Overlay;->ctx:Landroid/accessibilityservice/AccessibilityService;

    invoke-direct {v0, v1}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v1, 0x0

    .line 179
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->setOrientation(I)V

    const/16 v2, 0x10

    .line 180
    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->setGravity(I)V

    .line 181
    new-instance v2, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v3, -0x2

    const/high16 v4, 0x3f800000    # 1.0f

    invoke-direct {v2, v1, v3, v4}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 183
    new-instance v2, Landroid/view/View;

    iget-object v3, p0, Lbr/com/corridacerta/Overlay;->ctx:Landroid/accessibilityservice/AccessibilityService;

    invoke-direct {v2, v3}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    .line 184
    invoke-static {p3}, Lbr/com/corridacerta/Overlay;->color(I)I

    move-result p3

    invoke-virtual {v2, p3}, Landroid/view/View;->setBackgroundColor(I)V

    .line 185
    new-instance p3, Landroid/widget/LinearLayout$LayoutParams;

    const/high16 v3, 0x40800000    # 4.0f

    invoke-direct {p0, v3}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result v3

    const/high16 v4, 0x42080000    # 34.0f

    invoke-direct {p0, v4}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result v4

    invoke-direct {p3, v3, v4}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    const/high16 v3, 0x40c00000    # 6.0f

    .line 186
    invoke-direct {p0, v3}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result v3

    iput v3, p3, Landroid/widget/LinearLayout$LayoutParams;->rightMargin:I

    .line 187
    invoke-virtual {v0, v2, p3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 189
    new-instance p3, Landroid/widget/LinearLayout;

    iget-object v2, p0, Lbr/com/corridacerta/Overlay;->ctx:Landroid/accessibilityservice/AccessibilityService;

    invoke-direct {p3, v2}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v2, 0x1

    .line 190
    invoke-virtual {p3, v2}, Landroid/widget/LinearLayout;->setOrientation(I)V

    const/high16 v3, 0x41200000    # 10.0f

    const v4, -0x635c51

    .line 191
    invoke-direct {p0, p1, v3, v4, v1}, Lbr/com/corridacerta/Overlay;->text(Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p1

    invoke-virtual {p3, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    const/high16 p1, 0x41b00000    # 22.0f

    const/4 v1, -0x1

    .line 192
    invoke-direct {p0, p2, p1, v1, v2}, Lbr/com/corridacerta/Overlay;->text(Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p1

    invoke-virtual {p3, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 193
    invoke-virtual {v0, p3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    return-object v0
.end method

.method private text(Ljava/lang/String;FIZ)Landroid/widget/TextView;
    .locals 2

    .line 198
    new-instance v0, Landroid/widget/TextView;

    iget-object v1, p0, Lbr/com/corridacerta/Overlay;->ctx:Landroid/accessibilityservice/AccessibilityService;

    invoke-direct {v0, v1}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V

    .line 199
    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 200
    invoke-virtual {v0, p2}, Landroid/widget/TextView;->setTextSize(F)V

    .line 201
    invoke-virtual {v0, p3}, Landroid/widget/TextView;->setTextColor(I)V

    const/4 p1, 0x0

    .line 202
    invoke-virtual {v0, p1}, Landroid/widget/TextView;->setSingleLine(Z)V

    if-eqz p4, :cond_0

    .line 203
    sget-object p1, Landroid/graphics/Typeface;->DEFAULT:Landroid/graphics/Typeface;

    const/4 p2, 0x1

    invoke-virtual {v0, p1, p2}, Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;I)V

    :cond_0
    return-object v0
.end method


# virtual methods
.method public hide()V
    .locals 2

    .line 99
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->root:Landroid/widget/LinearLayout;

    if-eqz v0, :cond_0

    iget-boolean v1, p0, Lbr/com/corridacerta/Overlay;->added:Z

    if-eqz v1, :cond_0

    const/4 v1, 0x0

    .line 100
    iput-boolean v1, p0, Lbr/com/corridacerta/Overlay;->added:Z

    .line 102
    :try_start_0
    iget-object v1, p0, Lbr/com/corridacerta/Overlay;->wm:Landroid/view/WindowManager;

    invoke-interface {v1, v0}, Landroid/view/WindowManager;->removeView(Landroid/view/View;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    :cond_0
    return-void
.end method

.method public hideBubble()V
    .locals 2

    .line 171
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->bubble:Landroid/widget/TextView;

    if-eqz v0, :cond_0

    iget-boolean v1, p0, Lbr/com/corridacerta/Overlay;->bubbleAdded:Z

    if-eqz v1, :cond_0

    const/4 v1, 0x0

    .line 172
    iput-boolean v1, p0, Lbr/com/corridacerta/Overlay;->bubbleAdded:Z

    .line 173
    :try_start_0
    iget-object v1, p0, Lbr/com/corridacerta/Overlay;->wm:Landroid/view/WindowManager;

    invoke-interface {v1, v0}, Landroid/view/WindowManager;->removeView(Landroid/view/View;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    :cond_0
    return-void
.end method

.method public isBubbleShowing()Z
    .locals 1

    .line 167
    iget-boolean v0, p0, Lbr/com/corridacerta/Overlay;->bubbleAdded:Z

    return v0
.end method

.method public isShowing()Z
    .locals 1

    .line 44
    iget-boolean v0, p0, Lbr/com/corridacerta/Overlay;->added:Z

    return v0
.end method

.method public show(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;)V
    .locals 11

    .line 48
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->root:Landroid/widget/LinearLayout;

    if-nez v0, :cond_0

    invoke-direct {p0}, Lbr/com/corridacerta/Overlay;->create()V

    .line 49
    :cond_0
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->root:Landroid/widget/LinearLayout;

    invoke-virtual {v0}, Landroid/widget/LinearLayout;->removeAllViews()V

    # 4.39: cartão compacto (R$/km, R$/hora, lucro) desenhado em OfferCard.java
    iget-object v1, p0, Lbr/com/corridacerta/Overlay;->ctx:Landroid/accessibilityservice/AccessibilityService;

    invoke-static {v0, v1, p1, p2}, Lbr/com/corridacerta/OfferCard;->fill(Landroid/widget/LinearLayout;Landroid/content/Context;Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;)V

    const/4 v3, 0x1

    goto :cond_9

    invoke-static {p1}, Lbr/com/corridacerta/FareColors;->background(Lbr/com/corridacerta/core/Offer;)I
    move-result v0
    const/4 v1, 0x2
    invoke-static {p1}, Lbr/com/corridacerta/FareColors;->foreground(Lbr/com/corridacerta/core/Offer;)I
    move-result v2
    const/4 v3, 0x1
    const v4, -0x19000001
    .line 55
    :goto_2
    new-instance v5, Landroid/graphics/drawable/GradientDrawable;

    invoke-direct {v5}, Landroid/graphics/drawable/GradientDrawable;-><init>()V

    .line 56
    invoke-virtual {v5, v0}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    const/high16 v0, 0x41b00000    # 22.0f

    .line 57
    invoke-direct {p0, v0}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result v6

    int-to-float v6, v6

    invoke-virtual {v5, v6}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V

    const/high16 v6, 0x40400000    # 3.0f

    .line 58
    invoke-direct {p0, v6}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result v6

    const/high16 v7, 0x66000000

    invoke-virtual {v5, v6, v7}, Landroid/graphics/drawable/GradientDrawable;->setStroke(II)V

    .line 59
    iget-object v6, p0, Lbr/com/corridacerta/Overlay;->root:Landroid/widget/LinearLayout;

    invoke-virtual {v6, v5}, Landroid/widget/LinearLayout;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 62
    new-instance v5, Landroid/widget/LinearLayout;

    iget-object v6, p0, Lbr/com/corridacerta/Overlay;->ctx:Landroid/accessibilityservice/AccessibilityService;

    invoke-direct {v5, v6}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    const/4 v6, 0x0

    .line 63
    invoke-virtual {v5, v6}, Landroid/widget/LinearLayout;->setOrientation(I)V

    const/16 v7, 0x10

    .line 64
    invoke-virtual {v5, v7}, Landroid/widget/LinearLayout;->setGravity(I)V

    invoke-static {p1}, Lbr/com/corridacerta/FareColors;->label(Lbr/com/corridacerta/core/Offer;)Ljava/lang/String;
    move-result-object v7
    const/high16 v8, 0x41c00000    # 24.0f

    .line 66
    invoke-direct {p0, v7, v8, v2, v3}, Lbr/com/corridacerta/Overlay;->text(Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v7

    .line 67
    new-instance v8, Landroid/widget/LinearLayout$LayoutParams;

    const/4 v9, -0x2

    const/high16 v10, 0x3f800000    # 1.0f

    invoke-direct {v8, v6, v9, v10}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    invoke-virtual {v5, v7, v8}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 68
    new-instance v7, Ljava/lang/StringBuilder;

    const-string v8, "R$ "

    invoke-direct {v7, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-wide v9, p1, Lbr/com/corridacerta/core/Offer;->price:D

    invoke-static {v9, v10}, Lbr/com/corridacerta/core/Analyzer;->money(D)Ljava/lang/String;

    move-result-object v9

    invoke-virtual {v7, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v7

    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v7

    invoke-direct {p0, v7, v0, v2, v3}, Lbr/com/corridacerta/Overlay;->text(Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v7

    invoke-virtual {v5, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 69
    iget-object v7, p0, Lbr/com/corridacerta/Overlay;->root:Landroid/widget/LinearLayout;

    invoke-virtual {v7, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    invoke-static {v7, p1}, Lbr/com/corridacerta/OfferTags;->add(Landroid/widget/LinearLayout;Lbr/com/corridacerta/core/Offer;)V

    .line 72
    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-wide v7, p2, Lbr/com/corridacerta/core/Analyzer$Result;->rsKm:D

    invoke-static {v7, v8, v1}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v7

    invoke-virtual {v5, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    const-string v7, "/km   \u00b7   R$ "

    invoke-virtual {v5, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    iget-wide v7, p2, Lbr/com/corridacerta/core/Analyzer$Result;->rsHour:D

    invoke-static {v7, v8, v6}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v7

    invoke-virtual {v5, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    const-string v7, "/h"

    invoke-virtual {v5, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    invoke-direct {p0, v5, v0, v2, v3}, Lbr/com/corridacerta/Overlay;->text(Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object v0

    const/high16 v5, 0x40000000    # 2.0f

    .line 73
    invoke-direct {p0, v5}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result v5

    const/high16 v7, 0x40800000    # 4.0f

    invoke-direct {p0, v7}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result v8

    invoke-virtual {v0, v6, v5, v6, v8}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 74
    iget-object v5, p0, Lbr/com/corridacerta/Overlay;->root:Landroid/widget/LinearLayout;

    invoke-virtual {v5, v0}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 77
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {p1}, Lbr/com/corridacerta/core/Offer;->platformLabel()Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    iget-object v5, p1, Lbr/com/corridacerta/core/Offer;->category:Ljava/lang/String;

    const-string v8, ""

    if-eqz v5, :cond_7

    new-instance v5, Ljava/lang/StringBuilder;

    const-string v9, " "

    invoke-direct {v5, v9}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-object v9, p1, Lbr/com/corridacerta/core/Offer;->category:Ljava/lang/String;

    invoke-virtual {v5, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v5

    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v5

    goto :goto_4

    :cond_7
    move-object v5, v8

    :goto_4
    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v5, "  \u00b7  "

    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    .line 78
    invoke-virtual {p1}, Lbr/com/corridacerta/core/Offer;->totalKm()D

    move-result-wide v9

    invoke-static {v9, v10, v3}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v5, " km  \u00b7  "

    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {p1}, Lbr/com/corridacerta/core/Offer;->totalMin()D

    move-result-wide v9

    invoke-static {v9, v10}, Lbr/com/corridacerta/core/Analyzer;->duration(D)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    .line 79
    iget-wide v9, p1, Lbr/com/corridacerta/core/Offer;->rating:D

    invoke-static {v9, v10}, Ljava/lang/Double;->isNaN(D)Z

    move-result v5

    if-eqz v5, :cond_8

    goto :goto_5

    :cond_8
    new-instance v5, Ljava/lang/StringBuilder;

    const-string v8, "  \u00b7  \u2605 "

    invoke-direct {v5, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    iget-wide v8, p1, Lbr/com/corridacerta/core/Offer;->rating:D

    invoke-static {v8, v9, v1}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v5, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v8

    :goto_5
    invoke-virtual {v0, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v0, "  \u00b7  lucro R$ "

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    iget-wide v0, p2, Lbr/com/corridacerta/core/Analyzer$Result;->profit:D

    .line 80
    invoke-static {v0, v1}, Lbr/com/corridacerta/core/Analyzer;->money(D)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    .line 81
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->root:Landroid/widget/LinearLayout;

    const/high16 v1, 0x41500000    # 13.0f

    invoke-direct {p0, p1, v1, v4, v6}, Lbr/com/corridacerta/Overlay;->text(Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p1

    invoke-virtual {v0, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 83
    iget-object p1, p2, Lbr/com/corridacerta/core/Analyzer$Result;->reasons:Ljava/util/List;

    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    move-result p1

    if-nez p1, :cond_9

    .line 84
    new-instance p1, Ljava/lang/StringBuilder;

    const-string v0, "\u26a0 "

    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v0, " \u00b7 "

    iget-object p2, p2, Lbr/com/corridacerta/core/Analyzer$Result;->reasons:Ljava/util/List;

    invoke-static {v0, p2}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-direct {p0, p1, v1, v2, v3}, Lbr/com/corridacerta/Overlay;->text(Ljava/lang/String;FIZ)Landroid/widget/TextView;

    move-result-object p1

    .line 85
    invoke-direct {p0, v7}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result p2

    invoke-virtual {p1, v6, p2, v6, v6}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 86
    iget-object p2, p0, Lbr/com/corridacerta/Overlay;->root:Landroid/widget/LinearLayout;

    invoke-virtual {p2, p1}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 89
    :cond_9
    iget-boolean p1, p0, Lbr/com/corridacerta/Overlay;->added:Z

    if-nez p1, :cond_a

    .line 91
    :try_start_0
    iget-object p1, p0, Lbr/com/corridacerta/Overlay;->wm:Landroid/view/WindowManager;

    iget-object p2, p0, Lbr/com/corridacerta/Overlay;->root:Landroid/widget/LinearLayout;

    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->lp:Landroid/view/WindowManager$LayoutParams;

    invoke-interface {p1, p2, v0}, Landroid/view/WindowManager;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 92
    iput-boolean v3, p0, Lbr/com/corridacerta/Overlay;->added:Z
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    :cond_a
    return-void
.end method

.method public showBubble()V
    .locals 9

    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->bubble:Landroid/widget/TextView;
    if-eqz v0, :bubble_not_created
    invoke-static {v0}, Lbr/com/corridacerta/BubbleFace;->apply(Landroid/widget/TextView;)V
    :bubble_not_created
    .line 115
    iget-boolean v0, p0, Lbr/com/corridacerta/Overlay;->bubbleAdded:Z

    if-eqz v0, :cond_0

    return-void

    .line 116
    :cond_0
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->bubble:Landroid/widget/TextView;

    const/4 v1, 0x1

    if-nez v0, :cond_1

    .line 117
    new-instance v0, Landroid/widget/TextView;

    iget-object v2, p0, Lbr/com/corridacerta/Overlay;->ctx:Landroid/accessibilityservice/AccessibilityService;

    invoke-direct {v0, v2}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V

    iput-object v0, p0, Lbr/com/corridacerta/Overlay;->bubble:Landroid/widget/TextView;

    .line 118
    const-string v2, "R$"

    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 119
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->bubble:Landroid/widget/TextView;

    const/high16 v2, 0x41400000    # 12.0f

    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setTextSize(F)V

    .line 120
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->bubble:Landroid/widget/TextView;

    const v2, -0xdd3aa2

    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setTextColor(I)V

    .line 121
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->bubble:Landroid/widget/TextView;

    sget-object v3, Landroid/graphics/Typeface;->DEFAULT:Landroid/graphics/Typeface;

    invoke-virtual {v0, v3, v1}, Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;I)V

    .line 122
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->bubble:Landroid/widget/TextView;

    const/16 v3, 0x11

    invoke-virtual {v0, v3}, Landroid/widget/TextView;->setGravity(I)V

    .line 123
    new-instance v0, Landroid/graphics/drawable/GradientDrawable;

    invoke-direct {v0}, Landroid/graphics/drawable/GradientDrawable;-><init>()V

    .line 124
    invoke-virtual {v0, v1}, Landroid/graphics/drawable/GradientDrawable;->setShape(I)V

    const v3, -0x19eeedec

    .line 125
    invoke-virtual {v0, v3}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V

    const/high16 v3, 0x40000000    # 2.0f

    .line 126
    invoke-direct {p0, v3}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result v3

    invoke-virtual {v0, v3, v2}, Landroid/graphics/drawable/GradientDrawable;->setStroke(II)V

    .line 127
    iget-object v2, p0, Lbr/com/corridacerta/Overlay;->bubble:Landroid/widget/TextView;

    invoke-virtual {v2, v0}, Landroid/widget/TextView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 128
    new-instance v0, Landroid/view/WindowManager$LayoutParams;

    iget-object v2, p0, Lbr/com/corridacerta/Overlay;->ctx:Landroid/accessibilityservice/AccessibilityService;

    invoke-static {v2}, Lbr/com/corridacerta/BubbleFace;->sizeDp(Landroid/content/Context;)F

    move-result v2    # 5.159: tamanho da bolinha regulavel

    invoke-direct {p0, v2}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result v4

    invoke-direct {p0, v2}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result v5

    const/16 v7, 0x28

    const/4 v8, -0x3

    const/16 v6, 0x7f0

    move-object v3, v0

    invoke-direct/range {v3 .. v8}, Landroid/view/WindowManager$LayoutParams;-><init>(IIIII)V

    iput-object v0, p0, Lbr/com/corridacerta/Overlay;->blp:Landroid/view/WindowManager$LayoutParams;

    const v2, 0x800035

    .line 132
    iput v2, v0, Landroid/view/WindowManager$LayoutParams;->gravity:I

    .line 133
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->blp:Landroid/view/WindowManager$LayoutParams;

    const/high16 v2, 0x41200000    # 10.0f

    invoke-direct {p0, v2}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result v2

    iput v2, v0, Landroid/view/WindowManager$LayoutParams;->x:I

    .line 134
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->blp:Landroid/view/WindowManager$LayoutParams;

    iget-object v2, p0, Lbr/com/corridacerta/Overlay;->ctx:Landroid/accessibilityservice/AccessibilityService;

    invoke-static {v2}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v2

    const/high16 v3, 0x43820000    # 260.0f

    invoke-direct {p0, v3}, Lbr/com/corridacerta/Overlay;->dp(F)I

    move-result v3

    const-string v4, "bubbleY"

    invoke-interface {v2, v4, v3}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v2

    iput v2, v0, Landroid/view/WindowManager$LayoutParams;->y:I

    .line 135
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->bubble:Landroid/widget/TextView;

    new-instance v2, Lbr/com/corridacerta/Overlay$1;

    invoke-direct {v2, p0}, Lbr/com/corridacerta/Overlay$1;-><init>(Lbr/com/corridacerta/Overlay;)V

    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 160
    :cond_1
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->bubble:Landroid/widget/TextView;
    invoke-static {v0}, Lbr/com/corridacerta/BubbleFace;->apply(Landroid/widget/TextView;)V
    :try_start_0
    iget-object v0, p0, Lbr/com/corridacerta/Overlay;->wm:Landroid/view/WindowManager;

    iget-object v2, p0, Lbr/com/corridacerta/Overlay;->bubble:Landroid/widget/TextView;

    iget-object v3, p0, Lbr/com/corridacerta/Overlay;->blp:Landroid/view/WindowManager$LayoutParams;

    invoke-interface {v0, v2, v3}, Landroid/view/WindowManager;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 161
    iput-boolean v1, p0, Lbr/com/corridacerta/Overlay;->bubbleAdded:Z
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    return-void
.end method

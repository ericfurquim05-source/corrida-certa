.class public Lbr/com/corridacerta/CopilotService;
.super Landroid/accessibilityservice/AccessibilityService;
.source "CopilotService.java"


# static fields
.field private static final ACCEPT_BUTTON:Ljava/util/regex/Pattern;

.field private static final ACCEPT_CLICK:Ljava/util/regex/Pattern;

.field private static final ACCEPT_WINDOW_MS:J = 0x1d4c0L

.field private static final ACCEPT_WORD:Ljava/util/regex/Pattern;

.field private static final HEARTBEAT_MS:J = 0x5dcL

.field private static final HIDE_AFTER_GONE_MS:J = 0x5dcL

.field private static final IN_TRIP:Ljava/util/regex/Pattern;

.field private static final MAX_NODES:I = 0x4b0

.field private static final OCR_CARD_MS:J = 0x2ee0L

.field private static final OCR_IDLE_INTERVAL_MS:J = 0x9c4L

.field private static final OCR_MIN_INTERVAL_MS:J = 0x320L

.field private static final SCAN_INTERVAL_MS:J = 0x12cL

.field public static a11yOffers:J

.field public static autoAccepted:J

.field public static instance:Lbr/com/corridacerta/CopilotService;

.field public static lastAutoAccept:Ljava/lang/String;

.field public static lastCapture:Ljava/lang/String;

.field public static lastOcrError:Ljava/lang/String;

.field public static lastOcrText:Ljava/lang/String;

.field public static lastOfferRaw:Ljava/lang/String;

.field public static lastOfferScreen:Ljava/lang/String;

.field public static lastScanTime:J

.field public static lastWindows:Ljava/lang/String;

.field public static ocrOffers:J

.field public static ocrRuns:J

.field public static offersSeen:J

.field public static final recentPackages:Ljava/util/LinkedHashSet;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/LinkedHashSet<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field public static scans:J


# instance fields
.field private rotaObserving:Z

.field private rotaOfferTapped:Z

.field private rotaLastAttemptAt:J

.field private final autoHide:Ljava/lang/Runnable;

.field private current:Lbr/com/corridacerta/core/Offer;

.field private currentSig:Ljava/lang/String;

.field private final handler:Landroid/os/Handler;

.field private final heartbeat:Ljava/lang/Runnable;

.field private lastOcrAt:J

.field private lastScanAt:J

.field private lastSeenOfferAt:J

.field private lastTreeHash:I

.field private ocrBusy:Z

.field private overlay:Lbr/com/corridacerta/Overlay;

.field private partialSince:J

.field private recognizer:Lcom/google/mlkit/vision/text/TextRecognizer;

.field private scanPending:Z

.field private final scanRunnable:Ljava/lang/Runnable;

.field private shownByOcr:Z

.field private final staleCheck:Ljava/lang/Runnable;

.field private tts:Landroid/speech/tts/TextToSpeech;

.field private ttsReady:Z


# direct methods
.method public static synthetic $r8$lambda$DS4x1920dA3avBdPX8rfY1O9ccw(Lbr/com/corridacerta/CopilotService;I)V
    .locals 0

    invoke-direct {p0, p1}, Lbr/com/corridacerta/CopilotService;->lambda$onServiceConnected$2(I)V

    return-void
.end method

.method public static synthetic $r8$lambda$IvNM1PMOD7YN3Z4UXOd11nI5P6s(Lbr/com/corridacerta/CopilotService;Ljava/lang/String;Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;)V
    .locals 0

    invoke-direct {p0, p1, p2, p3}, Lbr/com/corridacerta/CopilotService;->lambda$maybeAutoAccept$3(Ljava/lang/String;Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;)V

    return-void
.end method

.method public static synthetic $r8$lambda$i4dWWRF725bikJvkPR4vwHiFaUA(Lbr/com/corridacerta/CopilotService;)V
    .locals 0

    invoke-direct {p0}, Lbr/com/corridacerta/CopilotService;->lambda$new$0()V

    return-void
.end method

.method public static synthetic $r8$lambda$sfI-f_O24l7Kbl_nEMva8ivP_sg(Lbr/com/corridacerta/CopilotService;)V
    .locals 0

    invoke-direct {p0}, Lbr/com/corridacerta/CopilotService;->lambda$new$1()V

    return-void
.end method

.method static bridge synthetic -$$Nest$fgethandler(Lbr/com/corridacerta/CopilotService;)Landroid/os/Handler;
    .locals 0

    iget-object p0, p0, Lbr/com/corridacerta/CopilotService;->handler:Landroid/os/Handler;

    return-object p0
.end method

.method static bridge synthetic -$$Nest$fgetlastSeenOfferAt(Lbr/com/corridacerta/CopilotService;)J
    .locals 2

    iget-wide v0, p0, Lbr/com/corridacerta/CopilotService;->lastSeenOfferAt:J

    return-wide v0
.end method

.method static bridge synthetic -$$Nest$fgetoverlay(Lbr/com/corridacerta/CopilotService;)Lbr/com/corridacerta/Overlay;
    .locals 0

    iget-object p0, p0, Lbr/com/corridacerta/CopilotService;->overlay:Lbr/com/corridacerta/Overlay;

    return-object p0
.end method

.method static bridge synthetic -$$Nest$fgetrecognizer(Lbr/com/corridacerta/CopilotService;)Lcom/google/mlkit/vision/text/TextRecognizer;
    .locals 0

    iget-object p0, p0, Lbr/com/corridacerta/CopilotService;->recognizer:Lcom/google/mlkit/vision/text/TextRecognizer;

    return-object p0
.end method

.method static bridge synthetic -$$Nest$fputocrBusy(Lbr/com/corridacerta/CopilotService;Z)V
    .locals 0

    iput-boolean p1, p0, Lbr/com/corridacerta/CopilotService;->ocrBusy:Z

    return-void
.end method

.method static bridge synthetic -$$Nest$monOffer(Lbr/com/corridacerta/CopilotService;Lbr/com/corridacerta/core/Offer;Z)V
    .locals 0

    invoke-direct {p0, p1, p2}, Lbr/com/corridacerta/CopilotService;->onOffer(Lbr/com/corridacerta/core/Offer;Z)V

    return-void
.end method

.method static bridge synthetic -$$Nest$mrequestScan(Lbr/com/corridacerta/CopilotService;)V
    .locals 0

    invoke-direct {p0}, Lbr/com/corridacerta/CopilotService;->requestScan()V

    return-void
.end method

.method static constructor <clinit>()V
    .locals 2

    .line 44
    new-instance v0, Ljava/util/LinkedHashSet;

    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    sput-object v0, Lbr/com/corridacerta/CopilotService;->recentPackages:Ljava/util/LinkedHashSet;

    .line 45
    const-string v0, ""

    sput-object v0, Lbr/com/corridacerta/CopilotService;->lastCapture:Ljava/lang/String;

    .line 47
    sput-object v0, Lbr/com/corridacerta/CopilotService;->lastOfferScreen:Ljava/lang/String;

    sput-object v0, Lbr/com/corridacerta/CopilotService;->lastWindows:Ljava/lang/String;

    sput-object v0, Lbr/com/corridacerta/CopilotService;->lastOcrText:Ljava/lang/String;

    sput-object v0, Lbr/com/corridacerta/CopilotService;->lastOcrError:Ljava/lang/String;

    .line 50
    sput-object v0, Lbr/com/corridacerta/CopilotService;->lastOfferRaw:Ljava/lang/String;

    .line 54
    const-string v1, "(?i)(aceitar|selecionar|toque para aceitar)"

    invoke-static {v1}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v1

    sput-object v1, Lbr/com/corridacerta/CopilotService;->ACCEPT_WORD:Ljava/util/regex/Pattern;

    .line 68
    const-string v1, "(?i)^\\s*(aceitar|selecionar|aceite|confirmar)\\b.*"

    invoke-static {v1}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v1

    sput-object v1, Lbr/com/corridacerta/CopilotService;->ACCEPT_CLICK:Ljava/util/regex/Pattern;

    .line 69
    const-string v1, "(?i)(iniciar viagem|a caminho do|indo at[e\u00e9]|indo buscar|buscar (o )?passageiro|buscando passageiro|cheguei|chegou ao local|aguardando (o )?passageiro|confirmar embarque|embarque do passageiro|iniciar corrida|finalizar (viagem|corrida)|cancelar corrida|ligar para (o )?passageiro|passageiro a bordo)"

    invoke-static {v1}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v1

    sput-object v1, Lbr/com/corridacerta/CopilotService;->IN_TRIP:Ljava/util/regex/Pattern;

    .line 290
    sput-object v0, Lbr/com/corridacerta/CopilotService;->lastAutoAccept:Ljava/lang/String;

    .line 291
    const-string v0, "(?i)^\\s*(aceitar|aceitar corrida|aceitar viagem|aceitar solicita[cç][aã]o|aceitar chamada|aceite|toque para aceitar)\\s*$"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/CopilotService;->ACCEPT_BUTTON:Ljava/util/regex/Pattern;

    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 39
    invoke-direct {p0}, Landroid/accessibilityservice/AccessibilityService;-><init>()V

    .line 71
    new-instance v0, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v1

    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    iput-object v0, p0, Lbr/com/corridacerta/CopilotService;->handler:Landroid/os/Handler;

    .line 77
    const-string v0, ""

    iput-object v0, p0, Lbr/com/corridacerta/CopilotService;->currentSig:Ljava/lang/String;

    .line 83
    new-instance v0, Lbr/com/corridacerta/CopilotService$$ExternalSyntheticLambda2;

    invoke-direct {v0, p0}, Lbr/com/corridacerta/CopilotService$$ExternalSyntheticLambda2;-><init>(Lbr/com/corridacerta/CopilotService;)V

    iput-object v0, p0, Lbr/com/corridacerta/CopilotService;->scanRunnable:Ljava/lang/Runnable;

    .line 91
    new-instance v0, Lbr/com/corridacerta/CopilotService$1;

    invoke-direct {v0, p0}, Lbr/com/corridacerta/CopilotService$1;-><init>(Lbr/com/corridacerta/CopilotService;)V

    iput-object v0, p0, Lbr/com/corridacerta/CopilotService;->heartbeat:Ljava/lang/Runnable;

    .line 107
    new-instance v0, Lbr/com/corridacerta/CopilotService$2;

    invoke-direct {v0, p0}, Lbr/com/corridacerta/CopilotService$2;-><init>(Lbr/com/corridacerta/CopilotService;)V

    iput-object v0, p0, Lbr/com/corridacerta/CopilotService;->staleCheck:Ljava/lang/Runnable;

    .line 115
    new-instance v0, Lbr/com/corridacerta/CopilotService$$ExternalSyntheticLambda3;

    invoke-direct {v0, p0}, Lbr/com/corridacerta/CopilotService$$ExternalSyntheticLambda3;-><init>(Lbr/com/corridacerta/CopilotService;)V

    iput-object v0, p0, Lbr/com/corridacerta/CopilotService;->autoHide:Ljava/lang/Runnable;

    return-void
.end method

.method private clickAccept(Ljava/lang/String;)Z
    .locals 11

    const/4 v0, 0x0

    .line 320
    :try_start_0
    invoke-virtual {p0}, Lbr/com/corridacerta/CopilotService;->getWindows()Ljava/util/List;

    move-result-object v1
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 324
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :cond_0
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_8

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Landroid/view/accessibility/AccessibilityWindowInfo;

    .line 325
    invoke-virtual {v2}, Landroid/view/accessibility/AccessibilityWindowInfo;->getRoot()Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v2

    if-eqz v2, :cond_0

    .line 326
    invoke-virtual {v2}, Landroid/view/accessibility/AccessibilityNodeInfo;->getPackageName()Ljava/lang/CharSequence;

    move-result-object v3

    invoke-static {p0, v3}, Lbr/com/corridacerta/Store;->platformFor(Landroid/content/Context;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {p1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_1

    goto :goto_0

    .line 327
    :cond_1
    const-string v3, "Aceit"

    invoke-virtual {v2, v3}, Landroid/view/accessibility/AccessibilityNodeInfo;->findAccessibilityNodeInfosByText(Ljava/lang/String;)Ljava/util/List;

    move-result-object v2

    if-nez v2, :cond_2

    goto :goto_0

    .line 329
    :cond_2
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :cond_3
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-eqz v3, :cond_0

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Landroid/view/accessibility/AccessibilityNodeInfo;

    .line 330
    invoke-virtual {v3}, Landroid/view/accessibility/AccessibilityNodeInfo;->getText()Ljava/lang/CharSequence;

    move-result-object v4

    if-eqz v4, :cond_4

    invoke-virtual {v3}, Landroid/view/accessibility/AccessibilityNodeInfo;->getText()Ljava/lang/CharSequence;

    move-result-object v4

    goto :goto_2

    :cond_4
    invoke-virtual {v3}, Landroid/view/accessibility/AccessibilityNodeInfo;->getContentDescription()Ljava/lang/CharSequence;

    move-result-object v4

    :goto_2
    if-eqz v4, :cond_3

    .line 331
    sget-object v5, Lbr/com/corridacerta/CopilotService;->ACCEPT_BUTTON:Ljava/util/regex/Pattern;

    invoke-virtual {v5, v4}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v4

    invoke-virtual {v4}, Ljava/util/regex/Matcher;->matches()Z

    move-result v4

    if-eqz v4, :cond_3

    invoke-virtual {v3}, Landroid/view/accessibility/AccessibilityNodeInfo;->isEnabled()Z
    move-result v4
    if-eqz v4, :cond_3

    invoke-virtual {v3}, Landroid/view/accessibility/AccessibilityNodeInfo;->isVisibleToUser()Z

    move-result v4

    if-nez v4, :cond_5

    goto :goto_1

    :cond_5
    move v4, v0

    move-object v5, v3

    :goto_3
    const/4 v6, 0x5

    if-ge v4, v6, :cond_6

    if-eqz v5, :cond_6

    .line 333
    invoke-virtual {v5}, Landroid/view/accessibility/AccessibilityNodeInfo;->isClickable()Z

    move-result v6

    if-nez v6, :cond_6

    invoke-virtual {v5}, Landroid/view/accessibility/AccessibilityNodeInfo;->getParent()Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v5

    add-int/lit8 v4, v4, 0x1

    goto :goto_3

    :cond_6
    if-eqz v5, :cond_7

    const/16 v4, 0x10

    .line 334
    invoke-virtual {v5, v4}, Landroid/view/accessibility/AccessibilityNodeInfo;->performAction(I)Z

    move-result v4

    if-eqz v4, :cond_7

    const/4 p1, 0x1

    return p1

    .line 336
    :cond_7
    new-instance v4, Landroid/graphics/Rect;

    invoke-direct {v4}, Landroid/graphics/Rect;-><init>()V

    .line 337
    invoke-virtual {v3, v4}, Landroid/view/accessibility/AccessibilityNodeInfo;->getBoundsInScreen(Landroid/graphics/Rect;)V

    .line 338
    invoke-virtual {v4}, Landroid/graphics/Rect;->isEmpty()Z

    move-result v3

    if-nez v3, :cond_3

    .line 339
    new-instance v6, Landroid/graphics/Path;

    invoke-direct {v6}, Landroid/graphics/Path;-><init>()V

    .line 340
    invoke-virtual {v4}, Landroid/graphics/Rect;->exactCenterX()F

    move-result p1

    invoke-virtual {v4}, Landroid/graphics/Rect;->exactCenterY()F

    move-result v0

    invoke-virtual {v6, p1, v0}, Landroid/graphics/Path;->moveTo(FF)V

    .line 341
    new-instance p1, Landroid/accessibilityservice/GestureDescription$Builder;

    invoke-direct {p1}, Landroid/accessibilityservice/GestureDescription$Builder;-><init>()V

    new-instance v0, Landroid/accessibilityservice/GestureDescription$StrokeDescription;

    const-wide/16 v7, 0x0

    const-wide/16 v9, 0x3c

    move-object v5, v0

    invoke-direct/range {v5 .. v10}, Landroid/accessibilityservice/GestureDescription$StrokeDescription;-><init>(Landroid/graphics/Path;JJ)V

    .line 342
    invoke-virtual {p1, v0}, Landroid/accessibilityservice/GestureDescription$Builder;->addStroke(Landroid/accessibilityservice/GestureDescription$StrokeDescription;)Landroid/accessibilityservice/GestureDescription$Builder;

    move-result-object p1

    .line 343
    invoke-virtual {p1}, Landroid/accessibilityservice/GestureDescription$Builder;->build()Landroid/accessibilityservice/GestureDescription;

    move-result-object p1

    const/4 v0, 0x0

    .line 344
    invoke-virtual {p0, p1, v0, v0}, Lbr/com/corridacerta/CopilotService;->dispatchGesture(Landroid/accessibilityservice/GestureDescription;Landroid/accessibilityservice/AccessibilityService$GestureResultCallback;Landroid/os/Handler;)Z

    move-result p1

    return p1

    :catch_0
    :cond_8
    return v0
.end method

.method private collect(Landroid/view/accessibility/AccessibilityNodeInfo;Ljava/util/List;[I)V
    .locals 4
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Landroid/view/accessibility/AccessibilityNodeInfo;",
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;[I)V"
        }
    .end annotation

    if-eqz p1, :cond_4

    const/4 v0, 0x0

    .line 437
    aget v1, p3, v0

    add-int/lit8 v2, v1, 0x1

    aput v2, p3, v0

    const/16 v2, 0x4b0

    if-le v1, v2, :cond_0

    goto :goto_1

    .line 438
    :cond_0
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->isVisibleToUser()Z

    move-result v1

    if-eqz v1, :cond_3

    .line 439
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getText()Ljava/lang/CharSequence;

    move-result-object v1

    .line 440
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getContentDescription()Ljava/lang/CharSequence;

    move-result-object v2

    if-eqz v1, :cond_1

    .line 441
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    move-result v3

    if-lez v3, :cond_1

    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-interface {p2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_1
    if-eqz v2, :cond_3

    .line 442
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    move-result v3

    if-lez v3, :cond_3

    if-eqz v1, :cond_2

    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v3, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_3

    :cond_2
    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-interface {p2, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 444
    :cond_3
    :goto_0
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getChildCount()I

    move-result v1

    if-ge v0, v1, :cond_4

    .line 445
    invoke-virtual {p1, v0}, Landroid/view/accessibility/AccessibilityNodeInfo;->getChild(I)Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v1

    invoke-direct {p0, v1, p2, p3}, Lbr/com/corridacerta/CopilotService;->collect(Landroid/view/accessibility/AccessibilityNodeInfo;Ljava/util/List;[I)V

    add-int/lit8 v0, v0, 0x1

    goto :goto_0

    :cond_4
    :goto_1
    return-void
.end method

.method private synthetic lambda$maybeAutoAccept$3(Ljava/lang/String;Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;)V
    .locals 4

    .line 306
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService;->current:Lbr/com/corridacerta/core/Offer;

    if-eqz v0, :cond_2

    invoke-virtual {v0}, Lbr/com/corridacerta/core/Offer;->signature()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-nez p1, :cond_0

    goto :goto_0

    .line 307
    :cond_0
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    iget-wide v2, p0, Lbr/com/corridacerta/CopilotService;->lastSeenOfferAt:J

    sub-long/2addr v0, v2

    const-wide/16 v2, 0x5dc

    cmp-long p1, v0, v2

    if-lez p1, :cond_1

    return-void

    .line 308
    :cond_1
    iget-object p1, p2, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;

    invoke-direct {p0, p1}, Lbr/com/corridacerta/CopilotService;->clickAccept(Ljava/lang/String;)Z

    move-result p1

    if-eqz p1, :cond_2

    .line 309
    sget-wide v0, Lbr/com/corridacerta/CopilotService;->autoAccepted:J

    const-wide/16 v2, 0x1

    add-long/2addr v0, v2

    sput-wide v0, Lbr/com/corridacerta/CopilotService;->autoAccepted:J

    .line 310
    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    new-instance v0, Ljava/text/SimpleDateFormat;

    const-string v1, "HH:mm:ss"

    sget-object v2, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    invoke-direct {v0, v1, v2}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    new-instance v1, Ljava/util/Date;

    invoke-direct {v1}, Ljava/util/Date;-><init>()V

    invoke-virtual {v0, v1}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v0, "  R$ "

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    iget-wide v1, p2, Lbr/com/corridacerta/core/Offer;->price:D

    .line 311
    invoke-static {v1, v2}, Lbr/com/corridacerta/core/Analyzer;->money(D)Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    iget-wide p2, p3, Lbr/com/corridacerta/core/Analyzer$Result;->rsKm:D

    const/4 v0, 0x2

    invoke-static {p2, p3, v0}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string p2, "/km"

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    sput-object p1, Lbr/com/corridacerta/CopilotService;->lastAutoAccept:Ljava/lang/String;

    .line 312
    invoke-direct {p0}, Lbr/com/corridacerta/CopilotService;->markAccepted()V

    :cond_2
    :goto_0
    return-void
.end method

.method private synthetic lambda$new$0()V
    .locals 2

    const/4 v0, 0x0

    .line 84
    iput-boolean v0, p0, Lbr/com/corridacerta/CopilotService;->scanPending:Z

    .line 85
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v0

    iput-wide v0, p0, Lbr/com/corridacerta/CopilotService;->lastScanAt:J

    .line 87
    :try_start_0
    invoke-direct {p0}, Lbr/com/corridacerta/CopilotService;->scan()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    return-void
.end method

.method private synthetic lambda$new$1()V
    .locals 1

    .line 115
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService;->overlay:Lbr/com/corridacerta/Overlay;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Lbr/com/corridacerta/Overlay;->hide()V

    :cond_0
    return-void
.end method

.method private synthetic lambda$onServiceConnected$2(I)V
    .locals 1

    if-nez p1, :cond_0

    .line 129
    iget-object p1, p0, Lbr/com/corridacerta/CopilotService;->tts:Landroid/speech/tts/TextToSpeech;

    const-string v0, "pt-BR"

    invoke-static {v0}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    move-result-object v0

    invoke-virtual {p1, v0}, Landroid/speech/tts/TextToSpeech;->setLanguage(Ljava/util/Locale;)I

    const/4 p1, 0x1

    .line 130
    iput-boolean p1, p0, Lbr/com/corridacerta/CopilotService;->ttsReady:Z

    :cond_0
    return-void
.end method

.method private markAccepted()V
    .locals 4

    .line 450
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService;->current:Lbr/com/corridacerta/core/Offer;

    if-eqz v0, :cond_2

    iget-boolean v0, v0, Lbr/com/corridacerta/core/Offer;->accepted:Z

    if-eqz v0, :cond_0

    goto :goto_0

    .line 451
    :cond_0
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    iget-object v2, p0, Lbr/com/corridacerta/CopilotService;->current:Lbr/com/corridacerta/core/Offer;

    iget-wide v2, v2, Lbr/com/corridacerta/core/Offer;->id:J

    sub-long/2addr v0, v2

    const-wide/32 v2, 0x1d4c0

    cmp-long v0, v0, v2

    if-lez v0, :cond_1

    return-void

    .line 452
    :cond_1
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService;->current:Lbr/com/corridacerta/core/Offer;

    const/4 v1, 0x1

    iput-boolean v1, v0, Lbr/com/corridacerta/core/Offer;->accepted:Z

    .line 453
    invoke-static {p0}, Lbr/com/corridacerta/Store;->save(Landroid/content/Context;)V

    :cond_2
    :goto_0
    return-void
.end method

.method private maybeAutoAccept(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;Z)V
    .locals 4
    # 99 negotiation is handled by its guarded state machine.
    const-string v0, "99"
    iget-object v1, p1, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :not_99_negotiation49
    return-void
    :not_99_negotiation49


    .line 298
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v0

    .line 299
    const-string v1, "autoAccept"

    const/4 v2, 0x0

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v1

    if-eqz v1, :cond_3

    if-eqz p3, :cond_0

    goto :goto_0

    .line 300
    :cond_0
    const-string p3, "99"

    iget-object v1, p1, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;

    invoke-virtual {p3, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p3

    if-nez p3, :cond_1

    return-void

    .line 301
    :cond_1
    const-string p3, "autoAcceptKm"

    const v1, 0x3fd9999a    # 1.7f

    invoke-interface {v0, p3, v1}, Landroid/content/SharedPreferences;->getFloat(Ljava/lang/String;F)F

    move-result p3

    float-to-double v0, p3

    .line 302
    iget p3, p2, Lbr/com/corridacerta/core/Analyzer$Result;->verdict:I

    const/4 v2, 0x2

    if-ne p3, v2, :cond_3

    iget-wide v2, p2, Lbr/com/corridacerta/core/Analyzer$Result;->rsKm:D

    invoke-static {v2, v3}, Ljava/lang/Double;->isNaN(D)Z

    move-result p3

    if-nez p3, :cond_3

    iget-wide v2, p2, Lbr/com/corridacerta/core/Analyzer$Result;->rsKm:D

    cmpg-double p3, v2, v0

    if-gez p3, :cond_2

    goto :goto_0

    .line 303
    :cond_2
    invoke-virtual {p1}, Lbr/com/corridacerta/core/Offer;->signature()Ljava/lang/String;

    move-result-object p3

    .line 304
    invoke-static {}, Ljava/lang/Math;->random()D

    move-result-wide v0

    const-wide v2, 0x4085e00000000000L    # 700.0

    mul-double/2addr v0, v2

    double-to-long v0, v0

    const-wide/16 v2, 0x2bc

    add-long/2addr v0, v2

    .line 305
    iget-object v2, p0, Lbr/com/corridacerta/CopilotService;->handler:Landroid/os/Handler;

    new-instance v3, Lbr/com/corridacerta/CopilotService$$ExternalSyntheticLambda0;

    invoke-direct {v3, p0, p3, p1, p2}, Lbr/com/corridacerta/CopilotService$$ExternalSyntheticLambda0;-><init>(Lbr/com/corridacerta/CopilotService;Ljava/lang/String;Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;)V

    invoke-virtual {v2, v3, v0, v1}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    :cond_3
    :goto_0
    return-void
.end method

.method private maybeOcr(Ljava/lang/String;Z)V
    .locals 7
    # Rota77 owns its screenshot/OCR pipeline; do not capture concurrently.
    const-string v0, "rota77"
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :legacy_ocr_other_platform
    return-void
    :legacy_ocr_other_platform

    invoke-static {p0, p1}, Lbr/com/corridacerta/Rota77Acceptor;->isForegroundPlatform(Lbr/com/corridacerta/CopilotService;Ljava/lang/String;)Z
    move-result v0
    if-nez v0, :capture_foreground
    return-void
    :capture_foreground


    .line 363
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v1, 0x1e

    if-lt v0, v1, :cond_4

    iget-object v0, p0, Lbr/com/corridacerta/CopilotService;->recognizer:Lcom/google/mlkit/vision/text/TextRecognizer;

    if-eqz v0, :cond_4

    iget-boolean v0, p0, Lbr/com/corridacerta/CopilotService;->ocrBusy:Z

    if-eqz v0, :cond_0

    goto :goto_1

    .line 364
    :cond_0
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v0

    const-string v1, "ocr"

    const/4 v2, 0x1

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v0

    if-nez v0, :cond_1

    return-void

    .line 365
    :cond_1
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v0

    if-eqz p2, :cond_2

    const-wide/16 v3, 0x320

    goto :goto_0

    :cond_2
    const-wide/16 v3, 0x9c4

    .line 367
    :goto_0
    iget-wide v5, p0, Lbr/com/corridacerta/CopilotService;->lastOcrAt:J

    sub-long v5, v0, v5

    cmp-long p2, v5, v3

    if-gez p2, :cond_3

    return-void

    .line 368
    :cond_3
    iput-wide v0, p0, Lbr/com/corridacerta/CopilotService;->lastOcrAt:J

    .line 369
    iput-boolean v2, p0, Lbr/com/corridacerta/CopilotService;->ocrBusy:Z

    .line 370
    sget-wide v0, Lbr/com/corridacerta/CopilotService;->ocrRuns:J

    const-wide/16 v2, 0x1

    add-long/2addr v0, v2

    sput-wide v0, Lbr/com/corridacerta/CopilotService;->ocrRuns:J

    const/4 p2, 0x0

    .line 372
    :try_start_0
    invoke-virtual {p0}, Lbr/com/corridacerta/CopilotService;->getMainExecutor()Ljava/util/concurrent/Executor;

    move-result-object v0

    new-instance v1, Lbr/com/corridacerta/CopilotService$3;

    invoke-direct {v1, p0, p1}, Lbr/com/corridacerta/CopilotService$3;-><init>(Lbr/com/corridacerta/CopilotService;Ljava/lang/String;)V

    invoke-virtual {p0, p2, v0, v1}, Lbr/com/corridacerta/CopilotService;->takeScreenshot(ILjava/util/concurrent/Executor;Landroid/accessibilityservice/AccessibilityService$TakeScreenshotCallback;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_1

    :catch_0
    move-exception p1

    .line 431
    iput-boolean p2, p0, Lbr/com/corridacerta/CopilotService;->ocrBusy:Z

    .line 432
    new-instance p2, Ljava/lang/StringBuilder;

    const-string v0, "captura: "

    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    sput-object p1, Lbr/com/corridacerta/CopilotService;->lastOcrError:Ljava/lang/String;

    :cond_4
    :goto_1
    return-void
.end method

.method private noOffer(Z)V
    .locals 3

    const-wide/16 v0, 0x0

    .line 352
    iput-wide v0, p0, Lbr/com/corridacerta/CopilotService;->partialSince:J

    .line 353
    iget-boolean v0, p0, Lbr/com/corridacerta/CopilotService;->shownByOcr:Z

    if-eqz v0, :cond_1

    if-nez p1, :cond_0

    .line 355
    iget-object p1, p0, Lbr/com/corridacerta/CopilotService;->overlay:Lbr/com/corridacerta/Overlay;

    invoke-virtual {p1}, Lbr/com/corridacerta/Overlay;->isShowing()Z

    move-result p1

    if-eqz p1, :cond_0

    iget-object p1, p0, Lbr/com/corridacerta/CopilotService;->overlay:Lbr/com/corridacerta/Overlay;

    invoke-virtual {p1}, Lbr/com/corridacerta/Overlay;->hide()V

    :cond_0
    return-void

    .line 358
    :cond_1
    iget-object p1, p0, Lbr/com/corridacerta/CopilotService;->handler:Landroid/os/Handler;

    iget-object v0, p0, Lbr/com/corridacerta/CopilotService;->staleCheck:Ljava/lang/Runnable;

    invoke-virtual {p1, v0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 359
    iget-object p1, p0, Lbr/com/corridacerta/CopilotService;->handler:Landroid/os/Handler;

    iget-object v0, p0, Lbr/com/corridacerta/CopilotService;->staleCheck:Ljava/lang/Runnable;

    const-wide/16 v1, 0x5dc

    invoke-virtual {p1, v0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    return-void
.end method

.method private onOffer(Lbr/com/corridacerta/core/Offer;Z)V
    .locals 8

    iget-object v0, p1, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;
    invoke-static {p0, v0}, Lbr/com/corridacerta/Rota77Acceptor;->isForegroundPlatform(Lbr/com/corridacerta/CopilotService;Ljava/lang/String;)Z
    move-result v0
    if-nez v0, :live_offer
    return-void
    :live_offer

    invoke-static {p1}, Lbr/com/corridacerta/Rota77App;->cleanOffer(Lbr/com/corridacerta/core/Offer;)V

    .line 259
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    const-string v2, "rota77"
    iget-object v3, p1, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v2
    if-nez v2, :cond_2

    .line 261
    iget-boolean v2, p1, Lbr/com/corridacerta/core/Offer;->partial:Z

    const-wide/16 v3, 0x0

    if-eqz v2, :cond_1

    .line 262
    iget-wide v5, p0, Lbr/com/corridacerta/CopilotService;->partialSince:J

    cmp-long v2, v5, v3

    if-nez v2, :cond_0

    iput-wide v0, p0, Lbr/com/corridacerta/CopilotService;->partialSince:J

    .line 263
    :cond_0
    iget-wide v2, p0, Lbr/com/corridacerta/CopilotService;->partialSince:J

    sub-long v2, v0, v2

    const-wide/16 v4, 0x5dc

    cmp-long v2, v2, v4

    if-gez v2, :cond_2

    return-void

    .line 265
    :cond_1
    iput-wide v3, p0, Lbr/com/corridacerta/CopilotService;->partialSince:J

    .line 267
    :cond_2
    iput-wide v0, p0, Lbr/com/corridacerta/CopilotService;->lastSeenOfferAt:J

    .line 268
    invoke-virtual {p1}, Lbr/com/corridacerta/core/Offer;->signature()Ljava/lang/String;

    move-result-object v2

    .line 269
    iget-object v3, p0, Lbr/com/corridacerta/CopilotService;->current:Lbr/com/corridacerta/core/Offer;

    if-eqz v3, :cond_3

    invoke-virtual {v3}, Lbr/com/corridacerta/core/Offer;->signature()Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_3

    iget-object v3, p0, Lbr/com/corridacerta/CopilotService;->current:Lbr/com/corridacerta/core/Offer;

    iget-wide v3, v3, Lbr/com/corridacerta/core/Offer;->id:J

    sub-long v3, v0, v3

    const-wide/32 v5, 0xea60

    cmp-long v3, v3, v5

    if-gez v3, :cond_3

    return-void

    .line 271
    :cond_3
    invoke-static {p0}, Lbr/com/corridacerta/Store;->rules(Landroid/content/Context;)Lbr/com/corridacerta/core/Analyzer$Rules;

    move-result-object v3

    invoke-static {p1, v3}, Lbr/com/corridacerta/core/Analyzer;->analyze(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Rules;)Lbr/com/corridacerta/core/Analyzer$Result;

    move-result-object v3

    .line 272
    sget-wide v4, Lbr/com/corridacerta/CopilotService;->offersSeen:J

    const-wide/16 v6, 0x1

    add-long/2addr v4, v6

    sput-wide v4, Lbr/com/corridacerta/CopilotService;->offersSeen:J

    .line 273
    iput-object v2, p0, Lbr/com/corridacerta/CopilotService;->currentSig:Ljava/lang/String;

    .line 274
    iput-wide v0, p1, Lbr/com/corridacerta/core/Offer;->id:J

    .line 275
    iput-object p1, p0, Lbr/com/corridacerta/CopilotService;->current:Lbr/com/corridacerta/core/Offer;

    .line 276
    iput-boolean p2, p0, Lbr/com/corridacerta/CopilotService;->shownByOcr:Z

    .line 277
    invoke-static {p0, p1}, Lbr/com/corridacerta/Store;->add(Landroid/content/Context;Lbr/com/corridacerta/core/Offer;)V

    .line 278
    invoke-direct {p0, p1, v3}, Lbr/com/corridacerta/CopilotService;->speak(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;)V

    .line 279
    iget v0, v3, Lbr/com/corridacerta/core/Analyzer$Result;->verdict:I

    invoke-direct {p0, v0}, Lbr/com/corridacerta/CopilotService;->vibrate(I)V

    .line 280
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService;->overlay:Lbr/com/corridacerta/Overlay;

    invoke-virtual {v0, p1, v3}, Lbr/com/corridacerta/Overlay;->show(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;)V

    .line 281
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v0

    const-string v1, "autoHideSec"

    const/16 v2, 0x1e

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    if-eqz p2, :cond_5

    if-lez v0, :cond_4

    int-to-long v0, v0

    goto :goto_0

    :cond_4
    const-wide/16 v0, 0x3e7

    :goto_0
    const-wide/16 v4, 0xc

    .line 282
    invoke-static {v0, v1, v4, v5}, Ljava/lang/Math;->min(JJ)J

    move-result-wide v0

    long-to-int v0, v0

    .line 283
    :cond_5
    iget-object v1, p0, Lbr/com/corridacerta/CopilotService;->handler:Landroid/os/Handler;

    iget-object v2, p0, Lbr/com/corridacerta/CopilotService;->autoHide:Ljava/lang/Runnable;

    invoke-virtual {v1, v2}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    if-lez v0, :cond_6

    .line 284
    iget-object v1, p0, Lbr/com/corridacerta/CopilotService;->handler:Landroid/os/Handler;

    iget-object v2, p0, Lbr/com/corridacerta/CopilotService;->autoHide:Ljava/lang/Runnable;

    int-to-long v4, v0

    const-wide/16 v6, 0x3e8

    mul-long/2addr v4, v6

    invoke-virtual {v1, v2, v4, v5}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 285
    :cond_6
    invoke-direct {p0, p1, v3, p2}, Lbr/com/corridacerta/CopilotService;->maybeAutoAccept(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;Z)V

    return-void
.end method

.method private requestScan()V
    .locals 4

    .line 102
    iget-boolean v0, p0, Lbr/com/corridacerta/CopilotService;->scanPending:Z

    if-eqz v0, :cond_0

    return-void

    :cond_0
    const/4 v0, 0x1

    .line 103
    iput-boolean v0, p0, Lbr/com/corridacerta/CopilotService;->scanPending:Z

    .line 104
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v0

    iget-wide v2, p0, Lbr/com/corridacerta/CopilotService;->lastScanAt:J

    sub-long/2addr v0, v2

    const-wide/16 v2, 0x12c

    sub-long/2addr v2, v0

    const-wide/16 v0, 0x0

    invoke-static {v0, v1, v2, v3}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v0

    .line 105
    iget-object v2, p0, Lbr/com/corridacerta/CopilotService;->handler:Landroid/os/Handler;

    iget-object v3, p0, Lbr/com/corridacerta/CopilotService;->scanRunnable:Ljava/lang/Runnable;

    invoke-virtual {v2, v3, v0, v1}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    return-void
.end method

.method private scan()V
    .locals 17

    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Acceptor;->rideForeground(Lbr/com/corridacerta/CopilotService;)Z
    move-result v0
    if-nez v0, :live_ride_foreground
    move-object/from16 v0, p0
    iget-object v1, v0, Lbr/com/corridacerta/CopilotService;->overlay:Lbr/com/corridacerta/Overlay;
    if-eqz v1, :inactive_return
    invoke-virtual {v1}, Lbr/com/corridacerta/Overlay;->hide()V
    invoke-virtual {v1}, Lbr/com/corridacerta/Overlay;->hideBubble()V
    :inactive_return
    return-void
    :live_ride_foreground
    move-object/from16 v0, p0

    .line 173
    new-instance v1, Ljava/util/LinkedHashMap;

    invoke-direct {v1}, Ljava/util/LinkedHashMap;-><init>()V

    .line 176
    :try_start_0
    invoke-virtual/range {p0 .. p0}, Lbr/com/corridacerta/CopilotService;->getWindows()Ljava/util/List;

    move-result-object v2
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    .line 178
    :catch_0
    new-instance v2, Ljava/util/ArrayList;

    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 180
    :goto_0
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :cond_0
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    const/4 v4, 0x0

    if-eqz v3, :cond_4

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Landroid/view/accessibility/AccessibilityWindowInfo;

    .line 181
    invoke-virtual {v3}, Landroid/view/accessibility/AccessibilityWindowInfo;->getRoot()Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v3

    if-nez v3, :cond_1

    goto :goto_1

    .line 183
    :cond_1
    invoke-virtual {v3}, Landroid/view/accessibility/AccessibilityNodeInfo;->getPackageName()Ljava/lang/CharSequence;

    move-result-object v5

    invoke-static {v0, v5}, Lbr/com/corridacerta/Rota77Acceptor;->currentPlatform(Lbr/com/corridacerta/CopilotService;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v5

    if-eqz v5, :cond_0

    .line 184
    invoke-static {v0, v5}, Lbr/com/corridacerta/Store;->platformEnabled(Landroid/content/Context;Ljava/lang/String;)Z

    move-result v6

    if-nez v6, :cond_2

    goto :goto_1

    .line 185
    :cond_2
    invoke-interface {v1, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, Ljava/util/List;

    if-nez v6, :cond_3

    .line 186
    new-instance v6, Ljava/util/ArrayList;

    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    invoke-interface {v1, v5, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 187
    :cond_3
    filled-new-array {v4}, [I

    move-result-object v4

    invoke-direct {v0, v3, v6, v4}, Lbr/com/corridacerta/CopilotService;->collect(Landroid/view/accessibility/AccessibilityNodeInfo;Ljava/util/List;[I)V

    goto :goto_1

    .line 189
    :cond_4
    invoke-interface {v1}, Ljava/util/Map;->isEmpty()Z

    move-result v2

    if-eqz v2, :cond_5

    .line 190
    invoke-virtual/range {p0 .. p0}, Lbr/com/corridacerta/CopilotService;->getRootInActiveWindow()Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v2

    if-eqz v2, :cond_5

    .line 192
    invoke-virtual {v2}, Landroid/view/accessibility/AccessibilityNodeInfo;->getPackageName()Ljava/lang/CharSequence;

    move-result-object v3

    invoke-static {v0, v3}, Lbr/com/corridacerta/Rota77Acceptor;->currentPlatform(Lbr/com/corridacerta/CopilotService;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v3

    if-eqz v3, :cond_5

    .line 193
    invoke-static {v0, v3}, Lbr/com/corridacerta/Store;->platformEnabled(Landroid/content/Context;Ljava/lang/String;)Z

    move-result v5

    if-eqz v5, :cond_5

    .line 194
    new-instance v5, Ljava/util/ArrayList;

    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 195
    filled-new-array {v4}, [I

    move-result-object v6

    invoke-direct {v0, v2, v5, v6}, Lbr/com/corridacerta/CopilotService;->collect(Landroid/view/accessibility/AccessibilityNodeInfo;Ljava/util/List;[I)V

    .line 196
    invoke-interface {v1, v3, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 202
    :cond_5
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/CopilotService;->maybeRota77AutoAccept()V

    sget-wide v2, Lbr/com/corridacerta/CopilotService;->scans:J

    const-wide/16 v5, 0x1

    add-long/2addr v2, v5

    sput-wide v2, Lbr/com/corridacerta/CopilotService;->scans:J

    .line 203
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v2

    sput-wide v2, Lbr/com/corridacerta/CopilotService;->lastScanTime:J

    .line 204
    invoke-interface {v1}, Ljava/util/Map;->isEmpty()Z

    move-result v2

    const/4 v3, 0x1

    if-nez v2, :cond_6

    invoke-static/range {p0 .. p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v2

    const-string v7, "bubble"

    invoke-interface {v2, v7, v3}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v2

    if-eqz v2, :cond_6

    .line 205
    iget-object v2, v0, Lbr/com/corridacerta/CopilotService;->overlay:Lbr/com/corridacerta/Overlay;

    invoke-virtual {v2}, Lbr/com/corridacerta/Overlay;->isBubbleShowing()Z

    move-result v2

    .line 206
    iget-object v7, v0, Lbr/com/corridacerta/CopilotService;->overlay:Lbr/com/corridacerta/Overlay;

    invoke-virtual {v7}, Lbr/com/corridacerta/Overlay;->showBubble()V

    if-nez v2, :cond_7

    .line 208
    iget-object v2, v0, Lbr/com/corridacerta/CopilotService;->handler:Landroid/os/Handler;

    iget-object v7, v0, Lbr/com/corridacerta/CopilotService;->heartbeat:Ljava/lang/Runnable;

    invoke-virtual {v2, v7}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 209
    iget-object v2, v0, Lbr/com/corridacerta/CopilotService;->handler:Landroid/os/Handler;

    iget-object v7, v0, Lbr/com/corridacerta/CopilotService;->heartbeat:Ljava/lang/Runnable;

    const-wide/16 v8, 0x5dc

    invoke-virtual {v2, v7, v8, v9}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    goto :goto_2

    .line 212
    :cond_6
    iget-object v2, v0, Lbr/com/corridacerta/CopilotService;->overlay:Lbr/com/corridacerta/Overlay;

    invoke-virtual {v2}, Lbr/com/corridacerta/Overlay;->hideBubble()V

    .line 216
    :cond_7
    :goto_2
    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 218
    new-instance v7, Ljava/text/SimpleDateFormat;

    const-string v8, "HH:mm:ss"

    sget-object v9, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    invoke-direct {v7, v8, v9}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    new-instance v8, Ljava/util/Date;

    invoke-direct {v8}, Ljava/util/Date;-><init>()V

    invoke-virtual {v7, v8}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v7

    .line 219
    invoke-interface {v1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object v8

    invoke-interface {v8}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v8

    const/4 v9, 0x0

    const/16 v10, 0x11

    :goto_3
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v11

    if-eqz v11, :cond_c

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Ljava/util/Map$Entry;

    .line 220
    invoke-interface {v9}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v11

    check-cast v11, Ljava/util/List;

    .line 221
    const-string v12, "\n"

    invoke-static {v12, v11}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v13

    mul-int/lit8 v10, v10, 0x1f

    .line 222
    invoke-virtual {v13}, Ljava/lang/String;->hashCode()I

    move-result v14

    add-int/2addr v10, v14

    .line 223
    invoke-interface {v9}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v14

    check-cast v14, Ljava/lang/String;

    invoke-virtual {v2, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v14

    const-string v15, ": "

    invoke-virtual {v14, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v14

    invoke-interface {v11}, Ljava/util/List;->size()I

    move-result v15

    invoke-virtual {v14, v15}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v14

    const-string v15, " textos\n"

    invoke-virtual {v14, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 224
    const-string v14, "R$"

    invoke-virtual {v13, v14}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v14

    const-string v15, "] "

    const-string v3, "["

    if-eqz v14, :cond_8

    new-instance v14, Ljava/lang/StringBuilder;

    invoke-direct {v14, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-interface {v9}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v16

    move-object/from16 v4, v16

    check-cast v4, Ljava/lang/String;

    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    sput-object v4, Lbr/com/corridacerta/CopilotService;->lastCapture:Ljava/lang/String;

    .line 225
    :cond_8
    sget-object v4, Lbr/com/corridacerta/CopilotService;->ACCEPT_WORD:Ljava/util/regex/Pattern;

    invoke-virtual {v4, v13}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v4

    invoke-virtual {v4}, Ljava/util/regex/Matcher;->find()Z

    move-result v4

    if-eqz v4, :cond_9

    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v4, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-interface {v9}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v14

    check-cast v14, Ljava/lang/String;

    invoke-virtual {v4, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    sput-object v4, Lbr/com/corridacerta/CopilotService;->lastOfferScreen:Ljava/lang/String;

    .line 226
    :cond_9
    invoke-interface {v9}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/String;

    invoke-static {v4, v11}, Lbr/com/corridacerta/core/OfferParser;->parse(Ljava/lang/String;Ljava/util/List;)Lbr/com/corridacerta/core/Offer;

    move-result-object v4

    if-eqz v4, :cond_a

    .line 228
    new-instance v8, Ljava/lang/StringBuilder;

    invoke-direct {v8, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-interface {v9}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ljava/lang/String;

    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3, v15}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    sput-object v3, Lbr/com/corridacerta/CopilotService;->lastOfferRaw:Ljava/lang/String;

    move-object v9, v4

    goto :goto_4

    .line 232
    :cond_a
    iget-object v3, v0, Lbr/com/corridacerta/CopilotService;->current:Lbr/com/corridacerta/core/Offer;

    if-eqz v3, :cond_b

    iget-boolean v3, v3, Lbr/com/corridacerta/core/Offer;->accepted:Z

    if-nez v3, :cond_b

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v11

    iget-object v3, v0, Lbr/com/corridacerta/CopilotService;->current:Lbr/com/corridacerta/core/Offer;

    iget-wide v14, v3, Lbr/com/corridacerta/core/Offer;->id:J

    sub-long/2addr v11, v14

    const-wide/32 v14, 0x1d4c0

    cmp-long v3, v11, v14

    if-gez v3, :cond_b

    sget-object v3, Lbr/com/corridacerta/CopilotService;->IN_TRIP:Ljava/util/regex/Pattern;

    .line 233
    invoke-virtual {v3, v13}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v3

    invoke-virtual {v3}, Ljava/util/regex/Matcher;->find()Z

    move-result v3

    if-eqz v3, :cond_b

    .line 234
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/CopilotService;->markAccepted()V

    :cond_b
    move-object v9, v4

    const/4 v3, 0x1

    const/4 v4, 0x0

    goto/16 :goto_3

    .line 237
    :cond_c
    :goto_4
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    sput-object v2, Lbr/com/corridacerta/CopilotService;->lastWindows:Ljava/lang/String;

    if-eqz v9, :cond_d

    .line 240
    sget-wide v1, Lbr/com/corridacerta/CopilotService;->a11yOffers:J

    add-long/2addr v1, v5

    sput-wide v1, Lbr/com/corridacerta/CopilotService;->a11yOffers:J

    const/4 v2, 0x0

    .line 241
    invoke-direct {v0, v9, v2}, Lbr/com/corridacerta/CopilotService;->onOffer(Lbr/com/corridacerta/core/Offer;Z)V

    return-void

    :cond_d
    const/4 v2, 0x0

    .line 245
    invoke-interface {v1}, Ljava/util/Map;->isEmpty()Z

    move-result v3

    const/4 v4, 0x1

    xor-int/2addr v3, v4

    if-eqz v3, :cond_f

    .line 247
    iget-object v5, v0, Lbr/com/corridacerta/CopilotService;->overlay:Lbr/com/corridacerta/Overlay;

    invoke-virtual {v5}, Lbr/com/corridacerta/Overlay;->isShowing()Z

    move-result v5

    if-nez v5, :cond_f

    .line 248
    iget v5, v0, Lbr/com/corridacerta/CopilotService;->lastTreeHash:I

    if-eq v10, v5, :cond_e

    goto :goto_5

    :cond_e
    move v4, v2

    .line 249
    :goto_5
    iput v10, v0, Lbr/com/corridacerta/CopilotService;->lastTreeHash:I

    .line 250
    invoke-interface {v1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    move-result-object v1

    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v1

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/String;

    invoke-direct {v0, v1, v4}, Lbr/com/corridacerta/CopilotService;->maybeOcr(Ljava/lang/String;Z)V

    .line 252
    :cond_f
    invoke-direct {v0, v3}, Lbr/com/corridacerta/CopilotService;->noOffer(Z)V

    return-void
.end method

.method private speak(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;)V
    .locals 4

    .line 469
    iget-boolean p1, p0, Lbr/com/corridacerta/CopilotService;->ttsReady:Z

    if-eqz p1, :cond_1

    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p1

    const-string v0, "voice"

    const/4 v1, 0x0

    invoke-interface {p1, v0, v1}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result p1

    if-nez p1, :cond_0

    goto :goto_0

    .line 470
    :cond_0
    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {p2}, Lbr/com/corridacerta/core/Analyzer$Result;->verdictLabel()Ljava/lang/String;

    move-result-object v0

    const-string v2, "pt-BR"

    invoke-static {v2}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    move-result-object v2

    invoke-virtual {v0, v2}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v0, ". "

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    iget-wide v2, p2, Lbr/com/corridacerta/core/Analyzer$Result;->rsKm:D

    const/4 v0, 0x2

    .line 471
    invoke-static {v2, v3, v0}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v0, " por quil\u00f4metro. "

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    iget-wide v2, p2, Lbr/com/corridacerta/core/Analyzer$Result;->rsHour:D

    .line 472
    invoke-static {v2, v3, v1}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object p2

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string p2, " reais por hora."

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    .line 473
    iget-object p2, p0, Lbr/com/corridacerta/CopilotService;->tts:Landroid/speech/tts/TextToSpeech;

    const/4 v0, 0x0

    const-string v2, "oferta"

    invoke-virtual {p2, p1, v1, v0, v2}, Landroid/speech/tts/TextToSpeech;->speak(Ljava/lang/CharSequence;ILandroid/os/Bundle;Ljava/lang/String;)I

    :cond_1
    :goto_0
    return-void
.end method

.method private vibrate(I)V
    .locals 3

    .line 458
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v0

    const-string v1, "vibrate"

    const/4 v2, 0x1

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v0

    if-nez v0, :cond_0

    return-void

    .line 460
    :cond_0
    :try_start_0
    const-string v0, "vibrator"

    invoke-virtual {p0, v0}, Lbr/com/corridacerta/CopilotService;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/os/Vibrator;

    if-nez v0, :cond_1

    return-void

    :cond_1
    if-nez p1, :cond_2

    const/4 p1, 0x4

    .line 462
    new-array p1, p1, [J

    fill-array-data p1, :array_0

    goto :goto_0

    :cond_2
    const/4 p1, 0x2

    new-array p1, p1, [J

    fill-array-data p1, :array_1

    :goto_0
    const/4 v1, -0x1

    .line 463
    invoke-static {p1, v1}, Landroid/os/VibrationEffect;->createWaveform([JI)Landroid/os/VibrationEffect;

    move-result-object p1

    invoke-virtual {v0, p1}, Landroid/os/Vibrator;->vibrate(Landroid/os/VibrationEffect;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    return-void

    nop

    :array_0
    .array-data 8
        0x0
        0x190
        0x96
        0x190
    .end array-data

    :array_1
    .array-data 8
        0x0
        0x78
    .end array-data
.end method


# virtual methods
.method public onAccessibilityEvent(Landroid/view/accessibility/AccessibilityEvent;)V
    .locals 6

    invoke-static {p0, p1}, Lbr/com/corridacerta/Receipt99Reader;->event(Lbr/com/corridacerta/CopilotService;Landroid/view/accessibility/AccessibilityEvent;)V

    invoke-static {p0, p1}, Lbr/com/corridacerta/Rota77Acceptor;->event(Lbr/com/corridacerta/CopilotService;Landroid/view/accessibility/AccessibilityEvent;)V

    if-nez p1, :cond_0

    return-void

    .line 138
    :cond_0
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityEvent;->getPackageName()Ljava/lang/CharSequence;

    move-result-object v0

    if-eqz v0, :cond_2

    .line 140
    sget-object v1, Lbr/com/corridacerta/CopilotService;->recentPackages:Ljava/util/LinkedHashSet;

    monitor-enter v1

    .line 141
    :try_start_0
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/util/LinkedHashSet;->remove(Ljava/lang/Object;)Z

    .line 142
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/util/LinkedHashSet;->add(Ljava/lang/Object;)Z

    .line 143
    :goto_0
    sget-object v2, Lbr/com/corridacerta/CopilotService;->recentPackages:Ljava/util/LinkedHashSet;

    invoke-virtual {v2}, Ljava/util/LinkedHashSet;->size()I

    move-result v3

    const/16 v4, 0xf

    if-le v3, v4, :cond_1

    invoke-virtual {v2}, Ljava/util/LinkedHashSet;->iterator()Ljava/util/Iterator;

    move-result-object v3

    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    invoke-virtual {v2, v3}, Ljava/util/LinkedHashSet;->remove(Ljava/lang/Object;)Z

    goto :goto_0

    .line 144
    :cond_1
    monitor-exit v1

    goto :goto_1

    :catchall_0
    move-exception p1

    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    throw p1

    .line 146
    :cond_2
    :goto_1
    invoke-static {p0, v0}, Lbr/com/corridacerta/Store;->platformFor(Landroid/content/Context;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v0

    if-eqz v0, :cond_9

    .line 149
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityEvent;->getEventType()I

    move-result v1

    const/4 v2, 0x1

    if-ne v1, v2, :cond_9

    .line 150
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityEvent;->getText()Ljava/util/List;

    move-result-object v1

    if-nez v1, :cond_3

    const-string v1, ""

    goto :goto_2

    :cond_3
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityEvent;->getText()Ljava/util/List;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v1

    const-string v3, "["

    const-string v4, ""

    invoke-virtual {v1, v3, v4}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v1

    const-string v3, "]"

    const-string v4, ""

    invoke-virtual {v1, v3, v4}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v1

    .line 151
    :goto_2
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityEvent;->getContentDescription()Ljava/lang/CharSequence;

    move-result-object v3

    .line 152
    sget-object v4, Lbr/com/corridacerta/CopilotService;->ACCEPT_CLICK:Ljava/util/regex/Pattern;

    invoke-virtual {v4, v1}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v1

    invoke-virtual {v1}, Ljava/util/regex/Matcher;->matches()Z

    move-result v1

    const/4 v5, 0x0

    if-nez v1, :cond_5

    if-eqz v3, :cond_4

    invoke-virtual {v4, v3}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v1

    invoke-virtual {v1}, Ljava/util/regex/Matcher;->matches()Z

    move-result v1

    if-eqz v1, :cond_4

    goto :goto_3

    :cond_4
    move v1, v5

    goto :goto_4

    :cond_5
    :goto_3
    move v1, v2

    :goto_4
    if-nez v1, :cond_8

    .line 155
    :try_start_1
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityEvent;->getSource()Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object p1

    if-eqz p1, :cond_8

    .line 157
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getText()Ljava/lang/CharSequence;

    move-result-object v3

    if-eqz v3, :cond_6

    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getText()Ljava/lang/CharSequence;

    move-result-object p1

    goto :goto_5

    :cond_6
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getContentDescription()Ljava/lang/CharSequence;

    move-result-object p1

    :goto_5
    if-eqz p1, :cond_7

    .line 158
    invoke-virtual {v4, p1}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object p1

    invoke-virtual {p1}, Ljava/util/regex/Matcher;->matches()Z

    move-result p1
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    if-eqz p1, :cond_7

    goto :goto_6

    :cond_7
    move v2, v5

    :goto_6
    move v1, v2

    :catch_0
    :cond_8
    if-eqz v1, :cond_9

    .line 163
    const-string v1, "rota77"
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-nez v1, :cond_9
    invoke-direct {p0}, Lbr/com/corridacerta/CopilotService;->markAccepted()V

    :cond_9
    if-nez v0, :cond_a

    .line 166
    iget-object p1, p0, Lbr/com/corridacerta/CopilotService;->overlay:Lbr/com/corridacerta/Overlay;

    if-eqz p1, :cond_b

    invoke-virtual {p1}, Lbr/com/corridacerta/Overlay;->isShowing()Z

    move-result p1

    if-nez p1, :cond_a

    iget-object p1, p0, Lbr/com/corridacerta/CopilotService;->overlay:Lbr/com/corridacerta/Overlay;

    invoke-virtual {p1}, Lbr/com/corridacerta/Overlay;->isBubbleShowing()Z

    move-result p1

    if-eqz p1, :cond_b

    .line 167
    :cond_a
    invoke-direct {p0}, Lbr/com/corridacerta/CopilotService;->requestScan()V

    :cond_b
    return-void
.end method

.method public onDestroy()V
    .locals 2

    invoke-static {}, Lbr/com/corridacerta/TagPanel99;->stop()V

    invoke-static {p0}, Lbr/com/corridacerta/Rota77Acceptor;->stop(Lbr/com/corridacerta/CopilotService;)V

    .line 494
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService;->overlay:Lbr/com/corridacerta/Overlay;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Lbr/com/corridacerta/Overlay;->hide()V

    iget-object v0, p0, Lbr/com/corridacerta/CopilotService;->overlay:Lbr/com/corridacerta/Overlay;

    invoke-virtual {v0}, Lbr/com/corridacerta/Overlay;->hideBubble()V

    .line 495
    :cond_0
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService;->tts:Landroid/speech/tts/TextToSpeech;

    if-eqz v0, :cond_1

    invoke-virtual {v0}, Landroid/speech/tts/TextToSpeech;->shutdown()V

    .line 496
    :cond_1
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService;->recognizer:Lcom/google/mlkit/vision/text/TextRecognizer;

    if-eqz v0, :cond_2

    invoke-interface {v0}, Lcom/google/mlkit/vision/text/TextRecognizer;->close()V

    .line 497
    :cond_2
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService;->handler:Landroid/os/Handler;

    const/4 v1, 0x0

    invoke-virtual {v0, v1}, Landroid/os/Handler;->removeCallbacksAndMessages(Ljava/lang/Object;)V

    .line 498
    sput-object v1, Lbr/com/corridacerta/CopilotService;->instance:Lbr/com/corridacerta/CopilotService;

    .line 499
    invoke-super {p0}, Landroid/accessibilityservice/AccessibilityService;->onDestroy()V

    return-void
.end method

.method public onInterrupt()V
    .locals 0

    return-void
.end method

.method protected onServiceConnected()V
    .locals 3

    .line 119
    invoke-super {p0}, Landroid/accessibilityservice/AccessibilityService;->onServiceConnected()V

    .line 120
    sput-object p0, Lbr/com/corridacerta/CopilotService;->instance:Lbr/com/corridacerta/CopilotService;

    .line 121
    new-instance v0, Lbr/com/corridacerta/Overlay;

    invoke-direct {v0, p0}, Lbr/com/corridacerta/Overlay;-><init>(Landroid/accessibilityservice/AccessibilityService;)V

    iput-object v0, p0, Lbr/com/corridacerta/CopilotService;->overlay:Lbr/com/corridacerta/Overlay;

    .line 123
    :try_start_0
    sget-object v0, Lcom/google/mlkit/vision/text/latin/TextRecognizerOptions;->DEFAULT_OPTIONS:Lcom/google/mlkit/vision/text/latin/TextRecognizerOptions;

    invoke-static {v0}, Lcom/google/mlkit/vision/text/TextRecognition;->getClient(Lcom/google/mlkit/vision/text/TextRecognizerOptionsInterface;)Lcom/google/mlkit/vision/text/TextRecognizer;

    move-result-object v0

    iput-object v0, p0, Lbr/com/corridacerta/CopilotService;->recognizer:Lcom/google/mlkit/vision/text/TextRecognizer;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception v0

    .line 125
    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "OCR indispon\u00edvel: "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/CopilotService;->lastOcrError:Ljava/lang/String;

    .line 127
    :goto_0
    new-instance v0, Landroid/speech/tts/TextToSpeech;

    new-instance v1, Lbr/com/corridacerta/CopilotService$$ExternalSyntheticLambda1;

    invoke-direct {v1, p0}, Lbr/com/corridacerta/CopilotService$$ExternalSyntheticLambda1;-><init>(Lbr/com/corridacerta/CopilotService;)V

    invoke-direct {v0, p0, v1}, Landroid/speech/tts/TextToSpeech;-><init>(Landroid/content/Context;Landroid/speech/tts/TextToSpeech$OnInitListener;)V

    iput-object v0, p0, Lbr/com/corridacerta/CopilotService;->tts:Landroid/speech/tts/TextToSpeech;

    invoke-static {p0}, Lbr/com/corridacerta/Rota77Acceptor;->start(Lbr/com/corridacerta/CopilotService;)V

    return-void
.end method

.method public showTest()V
    .locals 4

    const/4 v0, 0x6

    .line 478
    new-array v0, v0, [Ljava/lang/String;

    const/4 v1, 0x0

    const-string v2, "99Pop"

    aput-object v2, v0, v1

    const/4 v1, 0x1

    const-string v2, "R$ 18,40"

    aput-object v2, v0, v1

    const/4 v1, 0x2

    const-string v2, "\u2605 4,92"

    aput-object v2, v0, v1

    const/4 v1, 0x3

    const-string v2, "4 min \u00b7 1,6 km"

    aput-object v2, v0, v1

    const/4 v1, 0x4

    const-string v2, "16 min \u00b7 8,4 km"

    aput-object v2, v0, v1

    const/4 v1, 0x5

    const-string v2, "Aceitar"

    aput-object v2, v0, v1

    invoke-static {v0}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    move-result-object v0

    const-string v1, "99"

    invoke-static {v1, v0}, Lbr/com/corridacerta/core/OfferParser;->parse(Ljava/lang/String;Ljava/util/List;)Lbr/com/corridacerta/core/Offer;

    move-result-object v0

    if-nez v0, :cond_0

    return-void

    .line 481
    :cond_0
    invoke-static {p0}, Lbr/com/corridacerta/Store;->rules(Landroid/content/Context;)Lbr/com/corridacerta/core/Analyzer$Rules;

    move-result-object v1

    invoke-static {v0, v1}, Lbr/com/corridacerta/core/Analyzer;->analyze(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Rules;)Lbr/com/corridacerta/core/Analyzer$Result;

    move-result-object v1

    .line 482
    iget-object v2, p0, Lbr/com/corridacerta/CopilotService;->overlay:Lbr/com/corridacerta/Overlay;

    invoke-virtual {v2, v0, v1}, Lbr/com/corridacerta/Overlay;->show(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;)V

    .line 483
    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/CopilotService;->speak(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Result;)V

    .line 484
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService;->handler:Landroid/os/Handler;

    iget-object v1, p0, Lbr/com/corridacerta/CopilotService;->autoHide:Ljava/lang/Runnable;

    invoke-virtual {v0, v1}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 485
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService;->handler:Landroid/os/Handler;

    iget-object v1, p0, Lbr/com/corridacerta/CopilotService;->autoHide:Ljava/lang/Runnable;

    const-wide/16 v2, 0x1f40

    invoke-virtual {v0, v1, v2, v3}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    return-void
.end method

.method private maybeRota77AutoAccept()V
    .locals 0
    invoke-static {p0}, Lbr/com/corridacerta/Rota77Acceptor;->scan(Lbr/com/corridacerta/CopilotService;)V
    return-void
.end method


.method public rotaObserve(Ljava/util/List;)Lbr/com/corridacerta/core/Offer;
    .locals 3
    const-string v0, "rota77"
    invoke-static {v0, p1}, Lbr/com/corridacerta/core/OfferParser;->parse(Ljava/lang/String;Ljava/util/List;)Lbr/com/corridacerta/core/Offer;
    move-result-object v0
    if-eqz v0, :observe_return
    # 4.21: busca "(3,22 km)" sem minutos + viagem "6 min (2,73 km)"
    invoke-static {v0, p1}, Lbr/com/corridacerta/RotaLegs;->fix(Lbr/com/corridacerta/core/Offer;Ljava/util/List;)V
    invoke-static {p1}, Lbr/com/corridacerta/Rota77App;->orderFromList(Ljava/util/List;)Ljava/lang/String;
    move-result-object v1
    iput-object v1, v0, Lbr/com/corridacerta/core/Offer;->rotaOrder:Ljava/lang/String;
    const/4 v1, 0x1
    iput-boolean v1, p0, Lbr/com/corridacerta/CopilotService;->rotaObserving:Z
    const/4 v1, 0x0
    :observe_try_start
    invoke-direct {p0, v0, v1}, Lbr/com/corridacerta/CopilotService;->onOffer(Lbr/com/corridacerta/core/Offer;Z)V
    :observe_try_end
    .catchall {:observe_try_start .. :observe_try_end} :observe_failed
    iput-boolean v1, p0, Lbr/com/corridacerta/CopilotService;->rotaObserving:Z
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService;->current:Lbr/com/corridacerta/core/Offer;
    :observe_return
    return-object v0
    :observe_failed
    move-exception v2
    const/4 v1, 0x0
    iput-boolean v1, p0, Lbr/com/corridacerta/CopilotService;->rotaObserving:Z
    throw v2
.end method

.method public rotaConfirm(Lbr/com/corridacerta/core/Offer;)V
    .locals 1
    if-eqz p1, :confirm_return
    const/4 v0, 0x1
    iput-boolean v0, p1, Lbr/com/corridacerta/core/Offer;->accepted:Z
    invoke-static {p0}, Lbr/com/corridacerta/Store;->save(Landroid/content/Context;)V
    :confirm_return
    return-void
.end method

.method public rotaRecognizer()Lcom/google/mlkit/vision/text/TextRecognizer;
    .locals 1
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService;->recognizer:Lcom/google/mlkit/vision/text/TextRecognizer;
    return-object v0
.end method

.method public rotaVerdict(Lbr/com/corridacerta/core/Offer;)I
    .locals 1
    invoke-static {p0}, Lbr/com/corridacerta/Store;->rules(Landroid/content/Context;)Lbr/com/corridacerta/core/Analyzer$Rules;
    move-result-object v0
    invoke-static {p1, v0}, Lbr/com/corridacerta/core/Analyzer;->analyze(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Rules;)Lbr/com/corridacerta/core/Analyzer$Result;
    move-result-object v0
    iget v0, v0, Lbr/com/corridacerta/core/Analyzer$Result;->verdict:I
    return v0
.end method

.method public rotaLastOcrAt()J
    .locals 2
    iget-wide v0, p0, Lbr/com/corridacerta/CopilotService;->lastOcrAt:J
    return-wide v0
.end method

.method public clear99Panel()V
    .locals 2
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService;->current:Lbr/com/corridacerta/core/Offer;
    if-eqz v0, :done_clear99
    iget-object v0, v0, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;
    const-string v1, "99"
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :done_clear99
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService;->overlay:Lbr/com/corridacerta/Overlay;
    if-eqz v0, :done_clear99
    invoke-virtual {v0}, Lbr/com/corridacerta/Overlay;->hide()V
    :done_clear99
    return-void
.end method

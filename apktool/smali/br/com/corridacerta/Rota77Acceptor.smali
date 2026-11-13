.class public final Lbr/com/corridacerta/Rota77Acceptor;
.super Ljava/lang/Object;
.source "Rota77Acceptor.java"

# interfaces
.implements Ljava/lang/Runnable;


# static fields
.field private static final LOG:Ljava/lang/String; = "rota77_events.jsonl"

.field private static instance:Lbr/com/corridacerta/Rota77Acceptor;


# instance fields
.field private captureFailures:I

.field private final captureGate:Lbr/com/corridacerta/Rota77Policy$CaptureGate;

.field private captureSuccessAt:J

.field private captureWindow:I

.field private foregroundPackage:Ljava/lang/String;

.field private final gate:Lbr/com/corridacerta/Rota77Policy$Gate;

.field private final handler:Landroid/os/Handler;

.field private lastCaptureError:I

.field private lastMessage:Ljava/lang/String;

.field private lastOcr:J

.field private lastOcrAgeMs:J

.field private lastReadingImage:J

.field private lastReadingNative:J

.field private lastTextAt:J

.field private final ledger:Lbr/com/corridacerta/Rota77Ledger;

.field private ocrBusy:Z

.field private ocrButtons:I

.field private ocrError:Ljava/lang/String;

.field private ocrErrors:I

.field private ocrLines:I

.field private ocrResults:I

.field private offerId:Ljava/lang/String;

.field private offerKey:Ljava/lang/String;

.field private final pulse:Ljava/lang/Runnable;

.field private pulseQueued:Z

.field private readStage:Ljava/lang/String;

.field private final readingSamples:Lorg/json/JSONArray;

.field private resultWindow:I

.field private savedOffer:Lbr/com/corridacerta/core/Offer;

.field private scanning:Z

.field private sentId:Ljava/lang/String;

.field private sentOffer:Lbr/com/corridacerta/core/Offer;

.field private final service:Lbr/com/corridacerta/CopilotService;

.field private staleResults:I

.field private stopped:Z

.field private windowDrops:I


# direct methods
.method private constructor <init>(Lbr/com/corridacerta/CopilotService;)V
    .locals 2

    .line 60
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 39
    new-instance v0, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v1

    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->handler:Landroid/os/Handler;

    .line 40
    new-instance v0, Lbr/com/corridacerta/Rota77Policy$Gate;

    invoke-direct {v0}, Lbr/com/corridacerta/Rota77Policy$Gate;-><init>()V

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->gate:Lbr/com/corridacerta/Rota77Policy$Gate;

    .line 43
    new-instance v0, Lbr/com/corridacerta/Rota77Policy$CaptureGate;

    invoke-direct {v0}, Lbr/com/corridacerta/Rota77Policy$CaptureGate;-><init>()V

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->captureGate:Lbr/com/corridacerta/Rota77Policy$CaptureGate;

    .line 44
    const/4 v0, -0x1

    iput v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->captureWindow:I

    iput v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->resultWindow:I

    .line 47
    new-instance v0, Lorg/json/JSONArray;

    invoke-direct {v0}, Lorg/json/JSONArray;-><init>()V

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->readingSamples:Lorg/json/JSONArray;

    .line 49
    const-string v0, ""

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->foregroundPackage:Ljava/lang/String;

    .line 50
    const-string v1, "aguardando captura"

    iput-object v1, p0, Lbr/com/corridacerta/Rota77Acceptor;->readStage:Ljava/lang/String;

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->ocrError:Ljava/lang/String;

    .line 54
    new-instance v1, Lbr/com/corridacerta/Rota77Acceptor$1;

    invoke-direct {v1, p0}, Lbr/com/corridacerta/Rota77Acceptor$1;-><init>(Lbr/com/corridacerta/Rota77Acceptor;)V

    iput-object v1, p0, Lbr/com/corridacerta/Rota77Acceptor;->pulse:Ljava/lang/Runnable;

    .line 55
    iput-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->offerKey:Ljava/lang/String;

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->sentId:Ljava/lang/String;

    .line 57
    const-string v0, "Aguardando oferta do Rota 77"

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->lastMessage:Ljava/lang/String;

    .line 60
    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-static {p1}, Lbr/com/corridacerta/Rota77App;->ledger(Landroid/content/Context;)Lbr/com/corridacerta/Rota77Ledger;

    move-result-object p1

    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    return-void
.end method

.method private acceptSound(Ljava/lang/String;)V
    .locals 3

    .line 310
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-static {v0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v0

    const-string v1, "rota77AcceptSound"

    const/4 v2, 0x1

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v0

    if-eqz v0, :cond_0

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v1

    invoke-virtual {v0, p1, v1, v2}, Lbr/com/corridacerta/Rota77Ledger;->claimAcceptSound(Ljava/lang/String;J)Z

    move-result p1

    if-eqz p1, :cond_0

    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-static {p1}, Lbr/com/corridacerta/Rota77Acceptor;->testSound(Landroid/content/Context;)V

    :cond_0
    return-void
.end method

.method static synthetic access$0(Lbr/com/corridacerta/Rota77Acceptor;Z)V
    .locals 0

    .line 53
    iput-boolean p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->pulseQueued:Z

    return-void
.end method

.method static synthetic access$1(Lbr/com/corridacerta/Rota77Acceptor;)Z
    .locals 0

    .line 41
    iget-boolean p0, p0, Lbr/com/corridacerta/Rota77Acceptor;->stopped:Z

    return p0
.end method

.method static synthetic access$10(Lbr/com/corridacerta/Rota77Acceptor;J)V
    .locals 0

    .line 51
    iput-wide p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->captureSuccessAt:J

    return-void
.end method

.method static synthetic access$11(Lbr/com/corridacerta/Rota77Acceptor;)Lbr/com/corridacerta/CopilotService;
    .locals 0

    .line 37
    iget-object p0, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    return-object p0
.end method

.method static synthetic access$12(Lbr/com/corridacerta/Rota77Acceptor;Lcom/google/mlkit/vision/text/Text;FFIJLjava/util/List;)V
    .locals 0

    .line 374
    invoke-direct/range {p0 .. p7}, Lbr/com/corridacerta/Rota77Acceptor;->onOcr(Lcom/google/mlkit/vision/text/Text;FFIJLjava/util/List;)V

    return-void
.end method

.method static synthetic access$13(Lbr/com/corridacerta/Rota77Acceptor;Ljava/lang/Exception;)V
    .locals 0

    .line 373
    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Acceptor;->ocrFailed(Ljava/lang/Exception;)V

    return-void
.end method

.method static synthetic access$2(Lbr/com/corridacerta/Rota77Acceptor;)V
    .locals 0

    .line 137
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Acceptor;->tick()V

    return-void
.end method

.method static synthetic access$3(Lbr/com/corridacerta/Rota77Acceptor;)Lbr/com/corridacerta/Rota77Ledger;
    .locals 0

    .line 38
    iget-object p0, p0, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    return-object p0
.end method

.method static synthetic access$4(Lbr/com/corridacerta/Rota77Acceptor;Z)V
    .locals 0

    .line 41
    iput-boolean p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->ocrBusy:Z

    return-void
.end method

.method static synthetic access$5(Lbr/com/corridacerta/Rota77Acceptor;)I
    .locals 0

    .line 44
    iget p0, p0, Lbr/com/corridacerta/Rota77Acceptor;->captureFailures:I

    return p0
.end method

.method static synthetic access$6(Lbr/com/corridacerta/Rota77Acceptor;I)V
    .locals 0

    .line 44
    iput p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->captureFailures:I

    return-void
.end method

.method static synthetic access$7(Lbr/com/corridacerta/Rota77Acceptor;I)V
    .locals 0

    .line 44
    iput p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->lastCaptureError:I

    return-void
.end method

.method static synthetic access$8(Lbr/com/corridacerta/Rota77Acceptor;)Lbr/com/corridacerta/Rota77Policy$CaptureGate;
    .locals 0

    .line 43
    iget-object p0, p0, Lbr/com/corridacerta/Rota77Acceptor;->captureGate:Lbr/com/corridacerta/Rota77Policy$CaptureGate;

    return-object p0
.end method

.method static synthetic access$9(Lbr/com/corridacerta/Rota77Acceptor;Ljava/lang/String;)V
    .locals 0

    .line 57
    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->lastMessage:Ljava/lang/String;

    return-void
.end method

.method private areaGuard(Ljava/lang/String;)Z
    .locals 2

    .line 260
    invoke-static {p1}, Lbr/com/corridacerta/Rota77Policy;->manualArea(Ljava/lang/CharSequence;)Z

    move-result v0

    if-nez v0, :cond_1

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    invoke-virtual {v0, v1}, Lbr/com/corridacerta/Rota77Ledger;->specialArea(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_0

    goto :goto_0

    .line 265
    :cond_0
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    invoke-virtual {p1, v0}, Lbr/com/corridacerta/Rota77Ledger;->areaBlocked(Ljava/lang/String;)Z

    move-result p1

    return p1

    .line 261
    :cond_1
    :goto_0
    const-string v0, "\n"

    invoke-virtual {p1, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    move-result-object p1

    invoke-static {p1}, Lbr/com/corridacerta/Rota77Policy;->uniqueRate(Ljava/util/List;)D

    move-result-wide v0

    .line 262
    invoke-static {v0, v1}, Lbr/com/corridacerta/Rota77Policy;->areaRateAllowed(D)Z

    move-result p1

    if-eqz p1, :cond_2

    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    invoke-virtual {p1, v0}, Lbr/com/corridacerta/Rota77Ledger;->allowArea(Ljava/lang/String;)V

    const/4 p1, 0x0

    return p1

    .line 263
    :cond_2
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    invoke-virtual {p1, v0}, Lbr/com/corridacerta/Rota77Ledger;->blockArea(Ljava/lang/String;)V

    const-string p1, "Manual \u2022 bairro exige acima de R$2,20/km"

    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->lastMessage:Ljava/lang/String;

    const/4 p1, 0x1

    return p1
.end method

.method public static captureDiagnostic()Lorg/json/JSONObject;
    .locals 9

    .line 52
    sget-object v0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    new-instance v1, Lorg/json/JSONObject;

    invoke-direct {v1}, Lorg/json/JSONObject;-><init>()V

    const/4 v2, 0x0

    if-nez v0, :cond_0

    move v3, v2

    goto :goto_0

    :cond_0
    iget v3, v0, Lbr/com/corridacerta/Rota77Acceptor;->captureFailures:I

    :goto_0
    const-string v4, "failures"

    invoke-virtual {v1, v4, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v1

    if-nez v0, :cond_1

    move v3, v2

    goto :goto_1

    :cond_1
    iget v3, v0, Lbr/com/corridacerta/Rota77Acceptor;->lastCaptureError:I

    :goto_1
    const-string v4, "last_error"

    invoke-virtual {v1, v4, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v1

    const-wide/16 v3, 0x0

    if-nez v0, :cond_2

    move-wide v5, v3

    goto :goto_2

    :cond_2
    iget-wide v5, v0, Lbr/com/corridacerta/Rota77Acceptor;->captureSuccessAt:J

    :goto_2
    const-string v7, "last_success_at"

    invoke-virtual {v1, v7, v5, v6}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v1

    if-nez v0, :cond_3

    move v5, v2

    goto :goto_3

    :cond_3
    iget v5, v0, Lbr/com/corridacerta/Rota77Acceptor;->ocrResults:I

    :goto_3
    const-string v6, "ocr_results"

    invoke-virtual {v1, v6, v5}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v1

    if-nez v0, :cond_4

    move v5, v2

    goto :goto_4

    :cond_4
    iget v5, v0, Lbr/com/corridacerta/Rota77Acceptor;->ocrLines:I

    :goto_4
    const-string v6, "last_ocr_lines"

    invoke-virtual {v1, v6, v5}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v1

    if-nez v0, :cond_5

    move v5, v2

    goto :goto_5

    :cond_5
    iget v5, v0, Lbr/com/corridacerta/Rota77Acceptor;->ocrButtons:I

    :goto_5
    const-string v6, "last_accept_buttons"

    invoke-virtual {v1, v6, v5}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v1

    if-nez v0, :cond_6

    move v5, v2

    goto :goto_6

    :cond_6
    iget v5, v0, Lbr/com/corridacerta/Rota77Acceptor;->ocrErrors:I

    :goto_6
    const-string v6, "ocr_errors"

    invoke-virtual {v1, v6, v5}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v1

    if-nez v0, :cond_7

    move-wide v5, v3

    goto :goto_7

    :cond_7
    iget-wide v5, v0, Lbr/com/corridacerta/Rota77Acceptor;->lastTextAt:J

    :goto_7
    const-string v7, "last_text_at"

    invoke-virtual {v1, v7, v5, v6}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v1

    if-nez v0, :cond_8

    const-string v5, "servi\u00e7o desconectado"

    goto :goto_8

    :cond_8
    iget-object v5, v0, Lbr/com/corridacerta/Rota77Acceptor;->readStage:Ljava/lang/String;

    :goto_8
    const-string v6, "stage"

    invoke-virtual {v1, v6, v5}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v1

    const-string v5, ""

    if-nez v0, :cond_9

    move-object v6, v5

    goto :goto_9

    :cond_9
    iget-object v6, v0, Lbr/com/corridacerta/Rota77Acceptor;->ocrError:Ljava/lang/String;

    :goto_9
    const-string v7, "ocr_error"

    invoke-virtual {v1, v7, v6}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v1

    const/4 v6, -0x1

    if-nez v0, :cond_a

    move v7, v6

    goto :goto_a

    :cond_a
    iget v7, v0, Lbr/com/corridacerta/Rota77Acceptor;->captureWindow:I

    :goto_a
    const-string v8, "capture_window"

    invoke-virtual {v1, v8, v7}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v1

    if-nez v0, :cond_b

    goto :goto_b

    :cond_b
    iget v6, v0, Lbr/com/corridacerta/Rota77Acceptor;->resultWindow:I

    :goto_b
    const-string v7, "result_window"

    invoke-virtual {v1, v7, v6}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v1

    if-nez v0, :cond_c

    move v6, v2

    goto :goto_c

    :cond_c
    iget v6, v0, Lbr/com/corridacerta/Rota77Acceptor;->windowDrops:I

    :goto_c
    const-string v7, "window_drops"

    invoke-virtual {v1, v7, v6}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v1

    if-nez v0, :cond_d

    goto :goto_d

    :cond_d
    iget-object v5, v0, Lbr/com/corridacerta/Rota77Acceptor;->foregroundPackage:Ljava/lang/String;

    :goto_d
    const-string v6, "foreground_package"

    invoke-virtual {v1, v6, v5}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v1

    if-nez v0, :cond_e

    goto :goto_e

    :cond_e
    iget-wide v3, v0, Lbr/com/corridacerta/Rota77Acceptor;->lastOcrAgeMs:J

    :goto_e
    const-string v5, "last_ocr_age_ms"

    invoke-virtual {v1, v5, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v1

    if-nez v0, :cond_f

    goto :goto_f

    :cond_f
    iget v2, v0, Lbr/com/corridacerta/Rota77Acceptor;->staleResults:I

    :goto_f
    const-string v3, "stale_results"

    invoke-virtual {v1, v3, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v1

    if-nez v0, :cond_10

    new-instance v0, Lorg/json/JSONArray;

    invoke-direct {v0}, Lorg/json/JSONArray;-><init>()V

    goto :goto_10

    :cond_10
    iget-object v0, v0, Lbr/com/corridacerta/Rota77Acceptor;->readingSamples:Lorg/json/JSONArray;

    :goto_10
    const-string v2, "reading_samples"

    invoke-virtual {v1, v2, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v0

    const-string v2, "rota_negociacao_status"
    invoke-static {}, Lbr/com/corridacerta/RotaNegociator;->status()Ljava/lang/String;
    move-result-object v3
    invoke-virtual {v0, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
    return-object v0
.end method

.method private click(Landroid/view/accessibility/AccessibilityNodeInfo;)Z
    .locals 11

    .line 270
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Acceptor;->enabled()Z

    move-result v0

    const/4 v1, 0x0

    if-eqz v0, :cond_9

    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->refresh()Z

    move-result v0

    if-eqz v0, :cond_9

    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->isVisibleToUser()Z

    move-result v0

    if-eqz v0, :cond_9

    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->isEnabled()Z

    move-result v0

    if-nez v0, :cond_0

    goto/16 :goto_3

    .line 271
    :cond_0
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Acceptor;->nativeAreaGuard()Z

    move-result v0

    if-eqz v0, :cond_1

    return v1

    .line 272
    :cond_1
    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Acceptor;->readOfferCents(Landroid/view/accessibility/AccessibilityNodeInfo;)J

    move-result-wide v6

    .line 273
    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Acceptor;->readOfferRate(Landroid/view/accessibility/AccessibilityNodeInfo;)D

    move-result-wide v8

    .line 274
    invoke-direct {p0, v6, v7, v8, v9}, Lbr/com/corridacerta/Rota77Acceptor;->eligible(JD)Z

    move-result v0

    if-nez v0, :cond_2

    return v1

    .line 275
    :cond_2
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    iget-object v2, p0, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    invoke-virtual {v0, v2}, Lbr/com/corridacerta/Rota77Ledger;->canAttempt(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_8

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->gate:Lbr/com/corridacerta/Rota77Policy$Gate;

    iget-object v2, p0, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v3

    invoke-virtual {v0, v2, v3, v4}, Lbr/com/corridacerta/Rota77Policy$Gate;->allows(Ljava/lang/String;J)Z

    move-result v0

    if-nez v0, :cond_3

    goto/16 :goto_2

    .line 276
    :cond_3
    iget-object v2, p0, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    iget-object v3, p0, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v4

    const-string v10, "accessibility"

    invoke-virtual/range {v2 .. v10}, Lbr/com/corridacerta/Rota77Ledger;->attempt(Ljava/lang/String;JJDLjava/lang/String;)V

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->gate:Lbr/com/corridacerta/Rota77Policy$Gate;

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v2

    invoke-virtual {v0, v2, v3}, Lbr/com/corridacerta/Rota77Policy$Gate;->attempted(J)V

    .line 278
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    iget-object v2, p0, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    invoke-virtual {v0, v2}, Lbr/com/corridacerta/Rota77Ledger;->attempts(Ljava/lang/String;)I

    move-result v0

    const/4 v2, 0x1

    if-le v0, v2, :cond_4

    new-instance v0, Landroid/graphics/Rect;

    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    invoke-virtual {p1, v0}, Landroid/view/accessibility/AccessibilityNodeInfo;->getBoundsInScreen(Landroid/graphics/Rect;)V

    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getWindowId()I

    move-result p1

    invoke-direct {p0, v0, p1}, Lbr/com/corridacerta/Rota77Acceptor;->tap(Landroid/graphics/Rect;I)Z

    move-result p1

    return p1

    .line 279
    :cond_4
    nop

    .line 280
    move-object v0, p1

    :goto_0
    const/4 v3, 0x5

    if-ge v1, v3, :cond_7

    if-nez v0, :cond_5

    goto :goto_1

    .line 281
    :cond_5
    invoke-virtual {v0}, Landroid/view/accessibility/AccessibilityNodeInfo;->isClickable()Z

    move-result v3

    if-eqz v3, :cond_6

    invoke-virtual {v0}, Landroid/view/accessibility/AccessibilityNodeInfo;->isEnabled()Z

    move-result v3

    if-eqz v3, :cond_6

    invoke-virtual {v0}, Landroid/view/accessibility/AccessibilityNodeInfo;->isVisibleToUser()Z

    move-result v3

    if-eqz v3, :cond_6

    const/16 v3, 0x10

    invoke-virtual {v0, v3}, Landroid/view/accessibility/AccessibilityNodeInfo;->performAction(I)Z

    move-result v3

    if-eqz v3, :cond_6

    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v3

    const-string v1, "accessibility_action_accepted"

    invoke-virtual {p1, v0, v3, v4, v1}, Lbr/com/corridacerta/Rota77Ledger;->actionResult(Ljava/lang/String;JLjava/lang/String;)V

    return v2

    .line 280
    :cond_6
    add-int/lit8 v1, v1, 0x1

    invoke-virtual {v0}, Landroid/view/accessibility/AccessibilityNodeInfo;->getParent()Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v0

    goto :goto_0

    .line 283
    :cond_7
    :goto_1
    new-instance v0, Landroid/graphics/Rect;

    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    invoke-virtual {p1, v0}, Landroid/view/accessibility/AccessibilityNodeInfo;->getBoundsInScreen(Landroid/graphics/Rect;)V

    .line 284
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getWindowId()I

    move-result p1

    invoke-direct {p0, v0, p1}, Lbr/com/corridacerta/Rota77Acceptor;->tap(Landroid/graphics/Rect;I)Z

    move-result p1

    return p1

    .line 275
    :cond_8
    :goto_2
    return v1

    .line 270
    :cond_9
    :goto_3
    return v1
.end method

.method private collect(Landroid/view/accessibility/AccessibilityNodeInfo;Ljava/util/List;Ljava/util/List;[I)V
    .locals 4
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Landroid/view/accessibility/AccessibilityNodeInfo;",
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;",
            "Ljava/util/List<",
            "Landroid/view/accessibility/AccessibilityNodeInfo;",
            ">;[I)V"
        }
    .end annotation

    .line 207
    if-eqz p1, :cond_6

    const/4 v0, 0x0

    aget v1, p4, v0

    add-int/lit8 v2, v1, 0x1

    aput v2, p4, v0

    const/16 v2, 0x320

    if-le v1, v2, :cond_0

    goto :goto_1

    .line 208
    :cond_0
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->isVisibleToUser()Z

    move-result v1

    if-eqz v1, :cond_4

    .line 209
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getText()Ljava/lang/CharSequence;

    move-result-object v1

    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getContentDescription()Ljava/lang/CharSequence;

    move-result-object v2

    .line 210
    if-eqz v1, :cond_1

    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-interface {p2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 211
    :cond_1
    if-eqz v2, :cond_2

    invoke-virtual {v2, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_2

    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v3

    invoke-interface {p2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 212
    :cond_2
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->isEnabled()Z

    move-result v3

    if-eqz v3, :cond_4

    invoke-static {v1}, Lbr/com/corridacerta/Rota77Policy;->isAccept(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_3

    invoke-static {v2}, Lbr/com/corridacerta/Rota77Policy;->isAccept(Ljava/lang/CharSequence;)Z

    move-result v1

    if-eqz v1, :cond_4

    :cond_3
    invoke-interface {p3, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 214
    :cond_4
    nop

    :goto_0
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getChildCount()I

    move-result v1

    if-lt v0, v1, :cond_5

    .line 215
    return-void

    .line 214
    :cond_5
    invoke-virtual {p1, v0}, Landroid/view/accessibility/AccessibilityNodeInfo;->getChild(I)Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v1

    invoke-direct {p0, v1, p2, p3, p4}, Lbr/com/corridacerta/Rota77Acceptor;->collect(Landroid/view/accessibility/AccessibilityNodeInfo;Ljava/util/List;Ljava/util/List;[I)V

    add-int/lit8 v0, v0, 0x1

    goto :goto_0

    .line 207
    :cond_6
    :goto_1
    return-void
.end method

.method private confirm()V
    .locals 4

    .line 312
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->sentId:Ljava/lang/String;

    const-string v1, "trip_screen"

    iget-object v2, p0, Lbr/com/corridacerta/Rota77Acceptor;->sentOffer:Lbr/com/corridacerta/core/Offer;

    const-string v3, "trip_state_observed"

    invoke-direct {p0, v3, v0, v1, v2}, Lbr/com/corridacerta/Rota77Acceptor;->log(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lbr/com/corridacerta/core/Offer;)V

    .line 313
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->sentOffer:Lbr/com/corridacerta/core/Offer;

    if-eqz v0, :cond_0

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Acceptor;->sentOffer:Lbr/com/corridacerta/core/Offer;

    invoke-virtual {v0, v1}, Lbr/com/corridacerta/CopilotService;->rotaConfirm(Lbr/com/corridacerta/core/Offer;)V

    .line 314
    :cond_0
    const-string v0, ""

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->sentId:Ljava/lang/String;

    .line 315
    const-string v0, "Rota77: aceite identificado na tela da corrida"

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->lastMessage:Ljava/lang/String;

    .line 316
    return-void
.end method

.method public static currentPlatform(Lbr/com/corridacerta/CopilotService;Ljava/lang/CharSequence;)Ljava/lang/String;
    .locals 0

    .line 105
    invoke-static {p0, p1}, Lbr/com/corridacerta/Store;->platformFor(Landroid/content/Context;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p1

    .line 106
    invoke-static {p0, p1}, Lbr/com/corridacerta/Rota77Acceptor;->isForegroundPlatform(Lbr/com/corridacerta/CopilotService;Ljava/lang/String;)Z

    move-result p0

    if-eqz p0, :cond_0

    goto :goto_0

    :cond_0
    const/4 p1, 0x0

    :goto_0
    return-object p1
.end method

.method private eligible(JD)Z
    .locals 9

    .line 243
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-static {v0}, Lbr/com/corridacerta/Rota77App;->minimum(Landroid/content/Context;)J

    move-result-wide v3

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-static {v0}, Lbr/com/corridacerta/Rota77App;->rateMinimum(Landroid/content/Context;)J

    move-result-wide v7

    move-wide v1, p1

    move-wide v5, p3

    invoke-static/range {v1 .. v8}, Lbr/com/corridacerta/Rota77Policy;->eligible(JJDJ)Z

    move-result p1

    return p1
.end method

.method private enabled()Z
    .locals 4

    .line 97
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-static {v0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v0

    .line 98
    iget-boolean v1, p0, Lbr/com/corridacerta/Rota77Acceptor;->stopped:Z

    const/4 v2, 0x0

    if-nez v1, :cond_0

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    const-string v3, "rota77"

    invoke-static {v1, v3}, Lbr/com/corridacerta/Store;->platformEnabled(Landroid/content/Context;Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_0

    const-string v1, "autoAcceptRota77"

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v0

    if-eqz v0, :cond_0

    const/4 v0, 0x1

    return v0

    :cond_0
    return v2
.end method

.method public static event(Lbr/com/corridacerta/CopilotService;Landroid/view/accessibility/AccessibilityEvent;)V
    .locals 7

    .line 84
    sget-object v0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    if-eqz v0, :cond_7

    if-eqz p1, :cond_7

    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityEvent;->getPackageName()Ljava/lang/CharSequence;

    move-result-object v0

    invoke-static {p0, v0}, Lbr/com/corridacerta/Store;->platformFor(Landroid/content/Context;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v0

    const-string v1, "rota77"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_0

    goto :goto_2

    .line 85
    :cond_0
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityEvent;->getEventType()I

    move-result v0

    .line 86
    const/16 v2, 0x800

    const/4 v3, 0x1

    if-eq v0, v2, :cond_1

    const/16 v2, 0x20

    if-eq v0, v2, :cond_1

    if-ne v0, v3, :cond_2

    :cond_1
    sget-object v2, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    iget-boolean v2, v2, Lbr/com/corridacerta/Rota77Acceptor;->pulseQueued:Z

    if-nez v2, :cond_2

    sget-object v2, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    iput-boolean v3, v2, Lbr/com/corridacerta/Rota77Acceptor;->pulseQueued:Z

    sget-object v2, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    iget-object v2, v2, Lbr/com/corridacerta/Rota77Acceptor;->handler:Landroid/os/Handler;

    sget-object v4, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    iget-object v4, v4, Lbr/com/corridacerta/Rota77Acceptor;->pulse:Ljava/lang/Runnable;

    const-wide/16 v5, 0x28

    invoke-virtual {v2, v4, v5, v6}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 87
    :cond_2
    if-ne v0, v3, :cond_6

    invoke-static {p0, v1}, Lbr/com/corridacerta/Rota77Acceptor;->isForegroundPlatform(Lbr/com/corridacerta/CopilotService;Ljava/lang/String;)Z

    move-result p0

    if-nez p0, :cond_3

    goto :goto_1

    .line 88
    :cond_3
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityEvent;->getText()Ljava/util/List;

    move-result-object p0

    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p0

    :cond_4
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    move-result p1

    if-nez p1, :cond_5

    goto :goto_0

    :cond_5
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Ljava/lang/CharSequence;

    invoke-static {p1}, Lbr/com/corridacerta/Rota77Policy;->isFinishAction(Ljava/lang/CharSequence;)Z

    move-result p1

    if-eqz p1, :cond_4

    sget-object p0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    iget-object p0, p0, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    invoke-virtual {p0, v0, v1}, Lbr/com/corridacerta/Rota77Ledger;->finishRequested(J)V

    sget-object p0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    const-string p1, "Finaliza\u00e7\u00e3o acionada; aguardando avalia\u00e7\u00e3o do cliente"

    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->lastMessage:Ljava/lang/String;

    .line 89
    :goto_0
    return-void

    .line 87
    :cond_6
    :goto_1
    return-void

    .line 84
    :cond_7
    :goto_2
    return-void
.end method

.method private finalScreen(Ljava/lang/String;Ljava/lang/String;)Z
    .locals 3

    .line 90
    invoke-static {p1}, Lbr/com/corridacerta/Rota77Policy;->isFinishScreen(Ljava/lang/CharSequence;)Z

    move-result v0

    if-nez v0, :cond_0

    const/4 p1, 0x0

    return p1

    :cond_0
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-static {p1}, Lbr/com/corridacerta/Rota77App;->order(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v1

    invoke-virtual {v0, p1, v1, v2, p2}, Lbr/com/corridacerta/Rota77Ledger;->finishScreen(Ljava/lang/String;JLjava/lang/String;)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    move-result p1

    if-eqz p1, :cond_1

    const-string p1, "Etapa final sem v\u00ednculo seguro; aguardando identifica\u00e7\u00e3o da corrida"

    goto :goto_0

    :cond_1
    const-string p1, "Corrida finalizada \u2022 contabilizada na meta"

    :goto_0
    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->lastMessage:Ljava/lang/String;

    const/4 p1, 0x1

    return p1
.end method

.method public static isForegroundPlatform(Lbr/com/corridacerta/CopilotService;Ljava/lang/String;)Z
    .locals 1

    .line 101
    invoke-static {p0}, Lbr/com/corridacerta/Rota77Acceptor;->visibleRoot(Lbr/com/corridacerta/CopilotService;)Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v0

    .line 102
    if-eqz v0, :cond_0

    invoke-virtual {v0}, Landroid/view/accessibility/AccessibilityNodeInfo;->getPackageName()Ljava/lang/CharSequence;

    move-result-object v0

    invoke-static {p0, v0}, Lbr/com/corridacerta/Store;->platformFor(Landroid/content/Context;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    invoke-static {p0, p1}, Lbr/com/corridacerta/Rota77Policy;->livePlatform(Ljava/lang/String;Ljava/lang/String;)Z

    move-result p0

    if-eqz p0, :cond_0

    const/4 p0, 0x1

    return p0

    :cond_0
    const/4 p0, 0x0

    return p0
.end method

.method private log(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lbr/com/corridacerta/core/Offer;)V
    .locals 2

    .line 458
    :try_start_0
    new-instance v0, Lorg/json/JSONObject;

    invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V

    const-string v1, "event"

    invoke-virtual {v0, v1, p1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object p1

    const-string v0, "offer_id"

    invoke-virtual {p1, v0, p2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object p1

    const-string p2, "time"

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    invoke-virtual {p1, p2, v0, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object p1

    const-string p2, "source"

    invoke-virtual {p1, p2, p3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object p1

    .line 459
    if-eqz p4, :cond_1

    .line 460
    const-string p2, "flag"

    iget-object p3, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-virtual {p3, p4}, Lbr/com/corridacerta/CopilotService;->rotaVerdict(Lbr/com/corridacerta/core/Offer;)I

    move-result p3

    invoke-virtual {p1, p2, p3}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    .line 461
    iget-wide p2, p4, Lbr/com/corridacerta/core/Offer;->price:D

    invoke-static {p2, p3}, Ljava/lang/Double;->isNaN(D)Z

    move-result p2

    if-nez p2, :cond_0

    iget-wide p2, p4, Lbr/com/corridacerta/core/Offer;->price:D

    invoke-static {p2, p3}, Ljava/lang/Double;->isInfinite(D)Z

    move-result p2

    if-nez p2, :cond_0

    const-string p2, "price"

    iget-wide v0, p4, Lbr/com/corridacerta/core/Offer;->price:D

    invoke-virtual {p1, p2, v0, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;

    .line 462
    :cond_0
    invoke-virtual {p4}, Lbr/com/corridacerta/core/Offer;->totalKm()D

    move-result-wide p2

    iget-boolean p4, p4, Lbr/com/corridacerta/core/Offer;->partial:Z

    if-nez p4, :cond_1

    const-wide/16 v0, 0x0

    cmpl-double p4, p2, v0

    if-lez p4, :cond_1

    invoke-static {p2, p3}, Ljava/lang/Double;->isInfinite(D)Z

    move-result p4

    if-nez p4, :cond_1

    const-string p4, "km"

    invoke-virtual {p1, p4, p2, p3}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 464
    :cond_1
    const/4 p2, 0x0

    :try_start_1
    new-instance p3, Ljava/io/FileWriter;

    new-instance p4, Ljava/io/File;

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-virtual {v0}, Lbr/com/corridacerta/CopilotService;->getFilesDir()Ljava/io/File;

    move-result-object v0

    const-string v1, "rota77_events.jsonl"

    invoke-direct {p4, v0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    const/4 v0, 0x1

    invoke-direct {p3, p4, v0}, Ljava/io/FileWriter;-><init>(Ljava/io/File;Z)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    :try_start_2
    invoke-virtual {p1}, Lorg/json/JSONObject;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p3, p1}, Ljava/io/FileWriter;->write(Ljava/lang/String;)V

    const/16 p1, 0xa

    invoke-virtual {p3, p1}, Ljava/io/FileWriter;->write(I)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    :try_start_3
    invoke-virtual {p3}, Ljava/io/FileWriter;->close()V

    goto :goto_0

    :catchall_0
    move-exception p1

    move-object p2, p1

    invoke-virtual {p3}, Ljava/io/FileWriter;->close()V

    throw p2
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    :catchall_1
    move-exception p1

    if-eqz p2, :cond_3

    if-eq p2, p1, :cond_2

    :try_start_4
    invoke-virtual {p2, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :cond_2
    move-object p1, p2

    :cond_3
    throw p1
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0

    .line 465
    :catch_0
    move-exception p1

    const-string p1, "Rota77: registro local indispon\u00edvel"

    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->lastMessage:Ljava/lang/String;

    .line 466
    :goto_0
    return-void
.end method

.method private manualReason(JD)Ljava/lang/String;
    .locals 2

    .line 245
    const-wide/16 v0, 0x0

    cmp-long v0, p1, v0

    if-gez v0, :cond_0

    const-string p1, "pre\u00e7o n\u00e3o confirmado"

    return-object p1

    .line 246
    :cond_0
    invoke-static {p3, p4}, Ljava/lang/Double;->isNaN(D)Z

    move-result v0

    if-nez v0, :cond_4

    invoke-static {p3, p4}, Ljava/lang/Double;->isInfinite(D)Z

    move-result v0

    if-eqz v0, :cond_1

    goto :goto_1

    .line 247
    :cond_1
    const-wide/high16 v0, 0x3ff8000000000000L    # 1.5

    cmpg-double p3, p3, v0

    if-gez p3, :cond_2

    const-string p1, "abaixo do piso obrigat\u00f3rio de R$1,50/km"

    return-object p1

    .line 248
    :cond_2
    iget-object p3, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-static {p3}, Lbr/com/corridacerta/Rota77App;->minimum(Landroid/content/Context;)J

    move-result-wide p3

    cmp-long p1, p1, p3

    if-gez p1, :cond_3

    const-string p1, "valor abaixo do m\u00ednimo autom\u00e1tico"

    goto :goto_0

    :cond_3
    const-string p1, "taxa abaixo do m\u00ednimo autom\u00e1tico"

    :goto_0
    return-object p1

    .line 246
    :cond_4
    :goto_1
    const-string p1, "R$/km n\u00e3o confirmado; piso obrigat\u00f3rio de R$1,50/km"

    return-object p1
.end method

.method private nativeAreaGuard()Z
    .locals 4

    .line 268
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-static {v0}, Lbr/com/corridacerta/Rota77Acceptor;->visibleRoot(Lbr/com/corridacerta/CopilotService;)Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v0

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77Acceptor;->target(Landroid/view/accessibility/AccessibilityNodeInfo;)Z

    move-result v1

    const/4 v2, 0x1

    if-nez v1, :cond_0

    return v2

    :cond_0
    new-instance v1, Ljava/util/ArrayList;

    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    new-instance v3, Ljava/util/ArrayList;

    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    new-array v2, v2, [I

    invoke-direct {p0, v0, v1, v3, v2}, Lbr/com/corridacerta/Rota77Acceptor;->collect(Landroid/view/accessibility/AccessibilityNodeInfo;Ljava/util/List;Ljava/util/List;[I)V

    const-string v0, "\n"

    invoke-static {v0, v1}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v0

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77Acceptor;->areaGuard(Ljava/lang/String;)Z

    move-result v0

    return v0
.end method

.method private observe(Ljava/lang/String;Ljava/util/List;Ljava/lang/String;J)V
    .locals 8
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/lang/String;",
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;",
            "Ljava/lang/String;",
            "J)V"
        }
    .end annotation

    .line 217
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->offerKey:Ljava/lang/String;

    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_0

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->savedOffer:Lbr/com/corridacerta/core/Offer;

    if-nez v0, :cond_1

    :cond_0
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-virtual {v0, p2}, Lbr/com/corridacerta/CopilotService;->rotaObserve(Ljava/util/List;)Lbr/com/corridacerta/core/Offer;

    move-result-object v0

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->savedOffer:Lbr/com/corridacerta/core/Offer;

    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->offerKey:Ljava/lang/String;

    .line 218
    :cond_1
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->savedOffer:Lbr/com/corridacerta/core/Offer;

    if-nez p1, :cond_2

    const/4 p1, -0x1

    goto :goto_0

    :cond_2
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->savedOffer:Lbr/com/corridacerta/core/Offer;

    invoke-virtual {p1, v0}, Lbr/com/corridacerta/CopilotService;->rotaVerdict(Lbr/com/corridacerta/core/Offer;)I

    move-result p1

    :goto_0
    move v7, p1

    .line 219
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    const-string p1, "\n"

    invoke-static {p1, p2}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Lbr/com/corridacerta/Rota77App;->order(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-static {p1, p2}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v2

    invoke-static {v2}, Lbr/com/corridacerta/Rota77Policy;->fingerprint(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v3

    move-wide v5, p4

    invoke-virtual/range {v0 .. v7}, Lbr/com/corridacerta/Rota77Ledger;->observe(Ljava/lang/String;Ljava/lang/String;JJI)Ljava/lang/String;

    move-result-object p4

    .line 220
    invoke-static {p1, p2}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Lbr/com/corridacerta/Rota77Policy;->manualArea(Ljava/lang/CharSequence;)Z

    move-result p1

    if-eqz p1, :cond_3

    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-virtual {p1, p4}, Lbr/com/corridacerta/Rota77Ledger;->blockArea(Ljava/lang/String;)V

    .line 221
    :cond_3
    const-string p1, "accessibility"

    invoke-virtual {p1, p3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-eqz p1, :cond_4

    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-static {p2}, Lbr/com/corridacerta/Rota77Policy;->uniqueRate(Ljava/util/List;)D

    move-result-wide v0

    invoke-virtual {p1, p4, v0, v1}, Lbr/com/corridacerta/Rota77Ledger;->rate(Ljava/lang/String;D)V

    .line 222
    :cond_4
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    invoke-virtual {p4, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-nez p1, :cond_5

    iput-object p4, p0, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    iget-object p2, p0, Lbr/com/corridacerta/Rota77Acceptor;->savedOffer:Lbr/com/corridacerta/core/Offer;

    const-string p4, "offer_seen"

    invoke-direct {p0, p4, p1, p3, p2}, Lbr/com/corridacerta/Rota77Acceptor;->log(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lbr/com/corridacerta/core/Offer;)V

    .line 223
    :cond_5
    return-void
.end method

.method public static ocrAllowed(Lbr/com/corridacerta/CopilotService;Ljava/lang/String;)Z
    .locals 2

    .line 114
    invoke-static {p0, p1}, Lbr/com/corridacerta/Rota77Acceptor;->isForegroundPlatform(Lbr/com/corridacerta/CopilotService;Ljava/lang/String;)Z

    move-result p1

    if-eqz p1, :cond_0

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v0

    invoke-virtual {p0}, Lbr/com/corridacerta/CopilotService;->rotaLastOcrAt()J

    move-result-wide p0

    sub-long/2addr v0, p0

    const-wide/16 p0, 0x708

    cmp-long p0, v0, p0

    if-gez p0, :cond_0

    const/4 p0, 0x1

    return p0

    :cond_0
    const/4 p0, 0x0

    return p0
.end method

.method private ocrFailed(Ljava/lang/Exception;)V
    .locals 2

    .line 373
    iget v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->ocrErrors:I

    add-int/lit8 v0, v0, 0x1

    iput v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->ocrErrors:I

    new-instance v0, Ljava/lang/StringBuilder;

    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v1, ": "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {p1}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->ocrError:Ljava/lang/String;

    const-string p1, "falha no reconhecimento"

    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->readStage:Ljava/lang/String;

    const-string p1, "Falha de leitura visual; confira diagn\u00f3stico"

    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->lastMessage:Ljava/lang/String;

    return-void
.end method

.method private onOcr(Lcom/google/mlkit/vision/text/Text;FFIJLjava/util/List;)V
    .locals 31
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Lcom/google/mlkit/vision/text/Text;",
            "FFIJ",
            "Ljava/util/List<",
            "Landroid/graphics/Rect;",
            ">;)V"
        }
    .end annotation

    invoke-static {}, Lbr/com/corridacerta/RotaNegociator;->blocksAcceptance()Z
    move-result v0
    if-eqz v0, :normal_rota_ocr
    return-void
    :normal_rota_ocr
    .line 375
    move-object/from16 v6, p0

    move/from16 v7, p2

    move/from16 v8, p3

    move/from16 v9, p4

    iget v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->ocrResults:I

    const/4 v10, 0x1

    add-int/2addr v0, v10

    iput v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->ocrResults:I

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    iput-wide v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->lastTextAt:J

    const-string v0, "texto reconhecido"

    iput-object v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->readStage:Ljava/lang/String;

    .line 376
    iget-boolean v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->stopped:Z

    if-nez v0, :cond_33

    iget-object v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    const-string v1, "rota77"

    invoke-static {v0, v1}, Lbr/com/corridacerta/Store;->platformEnabled(Landroid/content/Context;Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_0

    goto/16 :goto_13

    .line 377
    :cond_0
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v0

    sub-long v0, v0, p5

    iput-wide v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->lastOcrAgeMs:J

    .line 378
    iget-wide v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->lastOcrAgeMs:J

    const-wide/16 v2, 0x708

    cmp-long v0, v0, v2

    if-lez v0, :cond_1

    move v0, v10

    goto :goto_0

    :cond_1
    const/4 v0, 0x0

    .line 379
    :goto_0
    iget-object v1, v6, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-static {v1}, Lbr/com/corridacerta/Rota77Acceptor;->visibleRoot(Lbr/com/corridacerta/CopilotService;)Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v12

    .line 380
    const-string v1, ""

    if-nez v12, :cond_2

    move-object v2, v1

    goto :goto_1

    :cond_2
    invoke-virtual {v12}, Landroid/view/accessibility/AccessibilityNodeInfo;->getPackageName()Ljava/lang/CharSequence;

    move-result-object v2

    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v2

    :goto_1
    iput-object v2, v6, Lbr/com/corridacerta/Rota77Acceptor;->foregroundPackage:Ljava/lang/String;

    .line 381
    if-nez v12, :cond_3

    const/4 v2, -0x1

    goto :goto_2

    :cond_3
    invoke-virtual {v12}, Landroid/view/accessibility/AccessibilityNodeInfo;->getWindowId()I

    move-result v2

    :goto_2
    iput v2, v6, Lbr/com/corridacerta/Rota77Acceptor;->resultWindow:I

    .line 382
    invoke-direct {v6, v12}, Lbr/com/corridacerta/Rota77Acceptor;->target(Landroid/view/accessibility/AccessibilityNodeInfo;)Z

    move-result v2

    if-nez v2, :cond_4

    iget v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->windowDrops:I

    add-int/2addr v0, v10

    iput v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->windowDrops:I

    const-string v0, "Rota fora de primeiro plano"

    iput-object v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->readStage:Ljava/lang/String;

    return-void

    .line 383
    :cond_4
    invoke-virtual {v12}, Landroid/view/accessibility/AccessibilityNodeInfo;->getWindowId()I

    move-result v2

    if-eq v2, v9, :cond_5

    move v13, v10

    goto :goto_3

    :cond_5
    const/4 v13, 0x0

    .line 384
    :goto_3
    if-eqz v13, :cond_6

    iget v2, v6, Lbr/com/corridacerta/Rota77Acceptor;->windowDrops:I

    add-int/2addr v2, v10

    iput v2, v6, Lbr/com/corridacerta/Rota77Acceptor;->windowDrops:I

    const-string v2, "janela Rota atualizada; leitura sem toque antigo"

    iput-object v2, v6, Lbr/com/corridacerta/Rota77Acceptor;->readStage:Ljava/lang/String;

    .line 385
    :cond_6
    new-instance v2, Ljava/util/ArrayList;

    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    new-instance v3, Ljava/util/ArrayList;

    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    new-array v4, v10, [I

    invoke-direct {v6, v12, v2, v3, v4}, Lbr/com/corridacerta/Rota77Acceptor;->collect(Landroid/view/accessibility/AccessibilityNodeInfo;Ljava/util/List;Ljava/util/List;[I)V

    .line 386
    const-string v14, "\n"

    invoke-static {v14, v2}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v15

    .line 387
    new-instance v4, Ljava/util/ArrayList;

    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    new-instance v5, Ljava/util/ArrayList;

    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 388
    new-instance v3, Ljava/util/ArrayList;

    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    new-instance v2, Ljava/util/ArrayList;

    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 389
    invoke-virtual/range {p1 .. p1}, Lcom/google/mlkit/vision/text/Text;->getTextBlocks()Ljava/util/List;

    move-result-object v16

    invoke-interface/range {v16 .. v16}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v16

    :goto_4
    invoke-interface/range {v16 .. v16}, Ljava/util/Iterator;->hasNext()Z

    move-result v17

    if-nez v17, :cond_2e

    .line 398
    const-string v11, "image"

    if-eqz v0, :cond_7

    const-string v16, "image_stale"

    move-object/from16 v10, v16

    goto :goto_5

    :cond_7
    move-object v10, v11

    :goto_5
    invoke-direct {v6, v4, v10}, Lbr/com/corridacerta/Rota77Acceptor;->readingSample(Ljava/util/List;Ljava/lang/String;)V

    .line 399
    invoke-interface {v4}, Ljava/util/List;->size()I

    move-result v10

    iput v10, v6, Lbr/com/corridacerta/Rota77Acceptor;->ocrLines:I

    invoke-interface {v5}, Ljava/util/List;->size()I

    move-result v10

    iput v10, v6, Lbr/com/corridacerta/Rota77Acceptor;->ocrButtons:I

    .line 400
    if-eqz v0, :cond_8

    iget v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->staleResults:I

    const/4 v1, 0x1

    add-int/2addr v0, v1

    iput v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->staleResults:I

    const-string v0, "resultado antigo descartado"

    iput-object v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->readStage:Ljava/lang/String;

    return-void

    .line 401
    :cond_8
    const-string v0, "accessibility"

    invoke-direct {v6, v15, v0}, Lbr/com/corridacerta/Rota77Acceptor;->finalScreen(Ljava/lang/String;Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_9

    return-void

    .line 402
    :cond_9
    invoke-static {v15}, Lbr/com/corridacerta/Rota77Policy;->isTrip(Ljava/lang/CharSequence;)Z

    move-result v0

    if-eqz v0, :cond_a

    iget-object v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-static {v15}, Lbr/com/corridacerta/Rota77App;->order(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v10

    move-object/from16 p6, v12

    move/from16 v18, v13

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v12

    invoke-virtual {v0, v10, v12, v13}, Lbr/com/corridacerta/Rota77Ledger;->trackTrip(Ljava/lang/String;J)V

    goto :goto_6

    :cond_a
    move-object/from16 p6, v12

    move/from16 v18, v13

    .line 404
    :goto_6
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_13

    .line 405
    const/4 v0, 0x0

    :goto_7
    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v10

    if-lt v0, v10, :cond_b

    move-object/from16 v20, v1

    move-object/from16 v21, v2

    move-object/from16 p1, v11

    move-object/from16 v22, v14

    move-object/from16 v19, v15

    goto/16 :goto_a

    .line 406
    :cond_b
    invoke-interface {v2, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Lcom/google/mlkit/vision/text/Text$Line;

    invoke-virtual {v10}, Lcom/google/mlkit/vision/text/Text$Line;->getBoundingBox()Landroid/graphics/Rect;

    move-result-object v12

    if-nez v12, :cond_c

    move-object/from16 v20, v1

    move-object/from16 v21, v2

    move-object/from16 p1, v11

    move-object/from16 v22, v14

    move-object/from16 v19, v15

    goto/16 :goto_9

    .line 407
    :cond_c
    invoke-virtual {v10}, Lcom/google/mlkit/vision/text/Text$Line;->getText()Ljava/lang/String;

    move-result-object v10

    new-instance v13, Landroid/graphics/Rect;

    invoke-direct {v13, v12}, Landroid/graphics/Rect;-><init>(Landroid/graphics/Rect;)V

    .line 408
    add-int/lit8 v16, v0, 0x1

    move/from16 v9, v16

    :goto_8
    move-object/from16 v19, v15

    add-int/lit8 v15, v0, 0x3

    move-object/from16 v20, v1

    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v1

    invoke-static {v15, v1}, Ljava/lang/Math;->min(II)I

    move-result v1

    if-lt v9, v1, :cond_d

    move-object/from16 v21, v2

    move-object/from16 p1, v11

    move-object/from16 v22, v14

    goto/16 :goto_9

    .line 409
    :cond_d
    invoke-interface {v2, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Lcom/google/mlkit/vision/text/Text$Line;

    invoke-virtual {v1}, Lcom/google/mlkit/vision/text/Text$Line;->getBoundingBox()Landroid/graphics/Rect;

    move-result-object v15

    if-eqz v15, :cond_10

    move-object/from16 v21, v2

    iget v2, v15, Landroid/graphics/Rect;->top:I

    move-object/from16 p1, v11

    iget v11, v12, Landroid/graphics/Rect;->top:I

    if-lt v2, v11, :cond_11

    iget v2, v15, Landroid/graphics/Rect;->top:I

    iget v11, v13, Landroid/graphics/Rect;->bottom:I

    sub-int/2addr v2, v11

    invoke-virtual {v12}, Landroid/graphics/Rect;->height()I

    move-result v11

    mul-int/lit8 v11, v11, 0x2

    move-object/from16 v22, v14

    const/16 v14, 0x20

    invoke-static {v14, v11}, Ljava/lang/Math;->max(II)I

    move-result v11

    if-gt v2, v11, :cond_12

    invoke-virtual {v15}, Landroid/graphics/Rect;->centerX()I

    move-result v2

    invoke-virtual {v12}, Landroid/graphics/Rect;->centerX()I

    move-result v11

    sub-int/2addr v2, v11

    invoke-static {v2}, Ljava/lang/Math;->abs(I)I

    move-result v2

    invoke-virtual {v12}, Landroid/graphics/Rect;->width()I

    move-result v11

    invoke-virtual {v15}, Landroid/graphics/Rect;->width()I

    move-result v14

    invoke-static {v11, v14}, Ljava/lang/Math;->max(II)I

    move-result v11

    if-le v2, v11, :cond_e

    goto :goto_9

    .line 410
    :cond_e
    new-instance v2, Ljava/lang/StringBuilder;

    invoke-static {v10}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v10

    invoke-direct {v2, v10}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v10, " "

    invoke-virtual {v2, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v1}, Lcom/google/mlkit/vision/text/Text$Line;->getText()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v10

    invoke-virtual {v13, v15}, Landroid/graphics/Rect;->union(Landroid/graphics/Rect;)V

    .line 411
    invoke-static {v10}, Lbr/com/corridacerta/Rota77Policy;->isAccept(Ljava/lang/CharSequence;)Z

    move-result v1

    if-eqz v1, :cond_f

    new-instance v1, Landroid/graphics/Rect;

    iget v2, v13, Landroid/graphics/Rect;->left:I

    int-to-float v2, v2

    mul-float/2addr v2, v7

    invoke-static {v2}, Ljava/lang/Math;->round(F)I

    move-result v2

    iget v9, v13, Landroid/graphics/Rect;->top:I

    int-to-float v9, v9

    mul-float/2addr v9, v8

    invoke-static {v9}, Ljava/lang/Math;->round(F)I

    move-result v9

    iget v11, v13, Landroid/graphics/Rect;->right:I

    int-to-float v11, v11

    mul-float/2addr v11, v7

    invoke-static {v11}, Ljava/lang/Math;->round(F)I

    move-result v11

    iget v12, v13, Landroid/graphics/Rect;->bottom:I

    int-to-float v12, v12

    mul-float/2addr v12, v8

    invoke-static {v12}, Ljava/lang/Math;->round(F)I

    move-result v12

    invoke-direct {v1, v2, v9, v11, v12}, Landroid/graphics/Rect;-><init>(IIII)V

    invoke-interface {v5, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    invoke-interface {v3, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_9

    .line 408
    :cond_f
    add-int/lit8 v9, v9, 0x1

    move-object/from16 v11, p1

    move-object/from16 v15, v19

    move-object/from16 v1, v20

    move-object/from16 v2, v21

    move-object/from16 v14, v22

    goto/16 :goto_8

    .line 409
    :cond_10
    move-object/from16 v21, v2

    move-object/from16 p1, v11

    :cond_11
    move-object/from16 v22, v14

    .line 405
    :cond_12
    :goto_9
    add-int/lit8 v0, v0, 0x1

    move-object/from16 v11, p1

    move/from16 v9, p4

    move-object/from16 v15, v19

    move-object/from16 v1, v20

    move-object/from16 v2, v21

    move-object/from16 v14, v22

    goto/16 :goto_7

    .line 404
    :cond_13
    move-object/from16 v20, v1

    move-object/from16 v21, v2

    move-object/from16 p1, v11

    move-object/from16 v22, v14

    move-object/from16 v19, v15

    .line 415
    :goto_a
    invoke-interface {v4}, Ljava/util/List;->size()I

    move-result v0

    iput v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->ocrLines:I

    invoke-interface {v5}, Ljava/util/List;->size()I

    move-result v0

    iput v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->ocrButtons:I

    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_14

    const-string v0, "sem bot\u00e3o de aceite na imagem"

    goto :goto_b

    :cond_14
    const-string v0, "bot\u00e3o localizado"

    :goto_b
    iput-object v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->readStage:Ljava/lang/String;

    .line 416
    move-object/from16 v9, v22

    invoke-static {v9, v4}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v10

    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_15

    move-object/from16 v11, p1

    invoke-direct {v6, v10, v11}, Lbr/com/corridacerta/Rota77Acceptor;->finalScreen(Ljava/lang/String;Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_16

    return-void

    :cond_15
    move-object/from16 v11, p1

    .line 417
    :cond_16
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_17

    invoke-static {v10}, Lbr/com/corridacerta/Rota77Policy;->isTrip(Ljava/lang/CharSequence;)Z

    move-result v0

    if-eqz v0, :cond_17

    iget-object v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-static {v10}, Lbr/com/corridacerta/Rota77App;->order(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v12

    invoke-virtual {v0, v1, v12, v13}, Lbr/com/corridacerta/Rota77Ledger;->trackTrip(Ljava/lang/String;J)V

    .line 418
    :cond_17
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    move-result v0

    const-string v12, "ocr:"

    if-eqz v0, :cond_1a

    iget-object v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->gate:Lbr/com/corridacerta/Rota77Policy$Gate;

    invoke-virtual {v0}, Lbr/com/corridacerta/Rota77Policy$Gate;->gone()V

    iget-object v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->offerKey:Ljava/lang/String;

    invoke-virtual {v0, v12}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_18

    move-object/from16 v1, v20

    iput-object v1, v6, Lbr/com/corridacerta/Rota77Acceptor;->offerKey:Ljava/lang/String;

    :cond_18
    invoke-static {v9, v4}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Lbr/com/corridacerta/Rota77Policy;->isTrip(Ljava/lang/CharSequence;)Z

    move-result v0

    if-eqz v0, :cond_19

    iget-object v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-static {v9, v4}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Lbr/com/corridacerta/Rota77App;->order(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v13

    invoke-virtual {v0, v1, v13, v14}, Lbr/com/corridacerta/Rota77Ledger;->confirm(Ljava/lang/String;J)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    move-result v1

    if-nez v1, :cond_19

    invoke-direct {v6, v0}, Lbr/com/corridacerta/Rota77Acceptor;->acceptSound(Ljava/lang/String;)V

    iget-object v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->sentId:Ljava/lang/String;

    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    move-result v0

    if-nez v0, :cond_19

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Acceptor;->confirm()V

    :cond_19
    iget-object v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v1

    invoke-virtual {v0, v1, v2}, Lbr/com/corridacerta/Rota77Ledger;->gone(J)V

    .line 419
    :cond_1a
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_1b

    invoke-static {v4}, Lbr/com/corridacerta/Rota77Policy;->liveOffer(Ljava/util/List;)Z

    move-result v0

    if-eqz v0, :cond_1b

    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0, v12}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-static {v10}, Lbr/com/corridacerta/Rota77Policy;->fingerprint(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    const-string v13, "image"

    const-wide/16 v14, -0x1

    move-object/from16 v0, p0

    move-object/from16 p1, v21

    move-object v2, v4

    move-object/from16 v16, v11

    move-object v11, v3

    move-object v3, v13

    move-object v13, v4

    move-object/from16 v20, v5

    move-wide v4, v14

    invoke-direct/range {v0 .. v5}, Lbr/com/corridacerta/Rota77Acceptor;->observe(Ljava/lang/String;Ljava/util/List;Ljava/lang/String;J)V

    invoke-direct {v6, v10}, Lbr/com/corridacerta/Rota77Acceptor;->areaGuard(Ljava/lang/String;)Z

    const-string v0, "Oferta lida; bot\u00e3o ainda n\u00e3o localizado"

    iput-object v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->lastMessage:Ljava/lang/String;

    goto :goto_c

    :cond_1b
    move-object v13, v4

    move-object/from16 v20, v5

    move-object/from16 v16, v11

    move-object/from16 p1, v21

    move-object v11, v3

    .line 420
    :goto_c
    invoke-interface/range {v20 .. v20}, Ljava/util/List;->size()I

    move-result v0

    const/4 v2, 0x1

    if-eq v0, v2, :cond_1c

    return-void

    .line 421
    :cond_1c
    invoke-static/range {v19 .. v19}, Lbr/com/corridacerta/Rota77App;->order(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    invoke-static {v9, v13}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Lbr/com/corridacerta/Rota77App;->order(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 422
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_1d

    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_1d

    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_1d

    return-void

    .line 423
    :cond_1d
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0, v12}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-static {v9, v13}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Lbr/com/corridacerta/Rota77Policy;->fingerprint(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v9

    .line 424
    const/4 v0, 0x0

    invoke-interface {v11, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/String;

    invoke-static {v1}, Lbr/com/corridacerta/Rota77Policy;->buttonFareCents(Ljava/lang/String;)J

    move-result-wide v0

    .line 425
    const-wide/16 v2, 0x0

    cmp-long v2, v0, v2

    if-gez v2, :cond_22

    .line 426
    new-instance v2, Landroid/graphics/Rect;

    invoke-direct {v2}, Landroid/graphics/Rect;-><init>()V

    move-object/from16 v14, p6

    invoke-virtual {v14, v2}, Landroid/view/accessibility/AccessibilityNodeInfo;->getBoundsInScreen(Landroid/graphics/Rect;)V

    .line 427
    new-instance v3, Ljava/util/ArrayList;

    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 428
    invoke-interface/range {p1 .. p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v4

    :goto_d
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v0

    if-nez v0, :cond_1e

    .line 432
    invoke-static {v3}, Lbr/com/corridacerta/Rota77Policy;->uniqueFareCents(Ljava/util/List;)J

    move-result-wide v0

    move-wide v7, v0

    move-object/from16 v21, v14

    move-object/from16 v15, v20

    move-object/from16 v20, v13

    goto/16 :goto_f

    .line 428
    :cond_1e
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lcom/google/mlkit/vision/text/Text$Line;

    .line 429
    invoke-virtual {v0}, Lcom/google/mlkit/vision/text/Text$Line;->getBoundingBox()Landroid/graphics/Rect;

    move-result-object v1

    if-nez v1, :cond_1f

    goto :goto_d

    .line 430
    :cond_1f
    iget v5, v1, Landroid/graphics/Rect;->bottom:I

    int-to-float v5, v5

    mul-float/2addr v5, v8

    move-object/from16 v15, v20

    const/4 v11, 0x0

    invoke-interface {v15, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v12

    check-cast v12, Landroid/graphics/Rect;

    iget v11, v12, Landroid/graphics/Rect;->top:I

    int-to-float v11, v11

    cmpg-float v5, v5, v11

    if-gez v5, :cond_21

    invoke-virtual {v1}, Landroid/graphics/Rect;->centerY()I

    move-result v5

    int-to-float v5, v5

    mul-float/2addr v5, v8

    float-to-double v11, v5

    iget v5, v2, Landroid/graphics/Rect;->top:I

    move-object/from16 v17, v4

    int-to-double v4, v5

    invoke-virtual {v2}, Landroid/graphics/Rect;->height()I

    move-result v8

    move-object/from16 v20, v13

    move-object/from16 v21, v14

    int-to-double v13, v8

    const-wide v22, 0x3fd3333333333333L    # 0.3

    mul-double v13, v13, v22

    add-double/2addr v4, v13

    cmpl-double v4, v11, v4

    if-lez v4, :cond_20

    iget v1, v1, Landroid/graphics/Rect;->left:I

    int-to-float v1, v1

    mul-float/2addr v1, v7

    const/4 v4, 0x0

    invoke-interface {v15, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Landroid/graphics/Rect;

    invoke-virtual {v5}, Landroid/graphics/Rect;->centerX()I

    move-result v4

    int-to-float v4, v4

    cmpg-float v1, v1, v4

    if-gez v1, :cond_20

    invoke-virtual {v0}, Lcom/google/mlkit/vision/text/Text$Line;->getText()Ljava/lang/String;

    move-result-object v0

    invoke-interface {v3, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_20
    move/from16 v8, p3

    move-object/from16 v4, v17

    move-object/from16 v13, v20

    move-object/from16 v14, v21

    goto :goto_e

    :cond_21
    move-object/from16 v17, v4

    move-object/from16 v20, v13

    move-object/from16 v21, v14

    move/from16 v8, p3

    :goto_e
    move-object/from16 v20, v15

    goto/16 :goto_d

    .line 425
    :cond_22
    move-object/from16 v21, p6

    move-object/from16 v15, v20

    move-object/from16 v20, v13

    move-wide v7, v0

    .line 434
    :goto_f
    const-string v3, "image"

    move-object/from16 v0, p0

    move-object v1, v9

    move-object/from16 v2, v20

    move-wide v4, v7

    invoke-direct/range {v0 .. v5}, Lbr/com/corridacerta/Rota77Acceptor;->observe(Ljava/lang/String;Ljava/util/List;Ljava/lang/String;J)V

    .line 435
    invoke-direct {v6, v10}, Lbr/com/corridacerta/Rota77Acceptor;->areaGuard(Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_2d

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Acceptor;->nativeAreaGuard()Z

    move-result v0

    if-eqz v0, :cond_23

    goto/16 :goto_11

    .line 436
    :cond_23
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Acceptor;->enabled()Z

    move-result v0

    if-nez v0, :cond_24

    iget-object v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    iget-object v1, v6, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    const-string v2, "autom\u00e1tico pausado"

    invoke-virtual {v0, v1, v2}, Lbr/com/corridacerta/Rota77Ledger;->manual(Ljava/lang/String;Ljava/lang/String;)V

    const-string v0, "Manual \u2022 autom\u00e1tico pausado"

    iput-object v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->lastMessage:Ljava/lang/String;

    return-void

    .line 437
    :cond_24
    iget-object v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    iget-object v1, v6, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    invoke-virtual {v0, v1}, Lbr/com/corridacerta/Rota77Ledger;->canAttempt(Ljava/lang/String;)Z

    move-result v0

    if-nez v0, :cond_25

    return-void

    .line 438
    :cond_25
    new-instance v0, Landroid/graphics/Rect;

    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    move-object/from16 v3, v21

    invoke-virtual {v3, v0}, Landroid/view/accessibility/AccessibilityNodeInfo;->getBoundsInScreen(Landroid/graphics/Rect;)V

    .line 439
    new-instance v1, Ljava/util/ArrayList;

    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 440
    invoke-interface/range {p1 .. p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_10
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-nez v3, :cond_29

    .line 443
    invoke-static {v1}, Lbr/com/corridacerta/Rota77Policy;->uniqueRate(Ljava/util/List;)D

    move-result-wide v0

    .line 444
    iget-object v2, v6, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    iget-object v3, v6, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    invoke-virtual {v2, v3, v0, v1}, Lbr/com/corridacerta/Rota77Ledger;->rate(Ljava/lang/String;D)V

    .line 445
    invoke-direct {v6, v7, v8, v0, v1}, Lbr/com/corridacerta/Rota77Acceptor;->eligible(JD)Z

    move-result v2

    if-nez v2, :cond_26

    .line 446
    iget-object v2, v6, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    iget-object v3, v6, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    invoke-direct {v6, v7, v8, v0, v1}, Lbr/com/corridacerta/Rota77Acceptor;->manualReason(JD)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v2, v3, v4}, Lbr/com/corridacerta/Rota77Ledger;->manual(Ljava/lang/String;Ljava/lang/String;)V

    .line 447
    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "Manual \u2022 "

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-direct {v6, v7, v8, v0, v1}, Lbr/com/corridacerta/Rota77Acceptor;->manualReason(JD)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    iput-object v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->lastMessage:Ljava/lang/String;

    .line 448
    return-void

    .line 450
    :cond_26
    if-eqz v18, :cond_27

    const-string v0, "Oferta lida; atualizando imagem antes do aceite"

    iput-object v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->lastMessage:Ljava/lang/String;

    return-void

    .line 451
    :cond_27
    iget-object v2, v6, Lbr/com/corridacerta/Rota77Acceptor;->gate:Lbr/com/corridacerta/Rota77Policy$Gate;

    iget-object v3, v6, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v4

    invoke-virtual {v2, v3, v4, v5}, Lbr/com/corridacerta/Rota77Policy$Gate;->allows(Ljava/lang/String;J)Z

    move-result v2

    if-eqz v2, :cond_28

    .line 452
    iget-object v2, v6, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    iget-object v3, v6, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v24

    const-string v30, "image"

    move-object/from16 v22, v2

    move-object/from16 v23, v3

    move-wide/from16 v26, v7

    move-wide/from16 v28, v0

    invoke-virtual/range {v22 .. v30}, Lbr/com/corridacerta/Rota77Ledger;->attempt(Ljava/lang/String;JJDLjava/lang/String;)V

    iget-object v0, v6, Lbr/com/corridacerta/Rota77Acceptor;->gate:Lbr/com/corridacerta/Rota77Policy$Gate;

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v1

    invoke-virtual {v0, v1, v2}, Lbr/com/corridacerta/Rota77Policy$Gate;->attempted(J)V

    .line 453
    const/4 v0, 0x0

    invoke-interface {v15, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/graphics/Rect;

    move/from16 v4, p4

    invoke-direct {v6, v0, v4}, Lbr/com/corridacerta/Rota77Acceptor;->tap(Landroid/graphics/Rect;I)Z

    move-result v0

    if-eqz v0, :cond_28

    move-object/from16 v3, v16

    invoke-direct {v6, v9, v3}, Lbr/com/corridacerta/Rota77Acceptor;->sent(Ljava/lang/String;Ljava/lang/String;)V

    .line 455
    :cond_28
    return-void

    .line 440
    :cond_29
    move/from16 v4, p4

    move-object/from16 v3, v16

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Lcom/google/mlkit/vision/text/Text$Line;

    invoke-virtual {v5}, Lcom/google/mlkit/vision/text/Text$Line;->getBoundingBox()Landroid/graphics/Rect;

    move-result-object v10

    if-nez v10, :cond_2a

    move-object/from16 v16, v3

    goto/16 :goto_10

    .line 441
    :cond_2a
    iget v11, v10, Landroid/graphics/Rect;->bottom:I

    int-to-float v11, v11

    move/from16 v12, p3

    mul-float/2addr v11, v12

    const/4 v13, 0x0

    invoke-interface {v15, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v14

    check-cast v14, Landroid/graphics/Rect;

    iget v14, v14, Landroid/graphics/Rect;->top:I

    int-to-float v14, v14

    cmpg-float v11, v11, v14

    if-gez v11, :cond_2c

    invoke-virtual {v10}, Landroid/graphics/Rect;->centerY()I

    move-result v10

    int-to-float v10, v10

    mul-float/2addr v10, v12

    float-to-double v10, v10

    iget v14, v0, Landroid/graphics/Rect;->top:I

    int-to-double v13, v14

    move-object/from16 p1, v2

    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    move-result v2

    move-object/from16 v16, v3

    int-to-double v2, v2

    const-wide v19, 0x3fd3333333333333L    # 0.3

    mul-double v2, v2, v19

    add-double/2addr v13, v2

    cmpl-double v2, v10, v13

    if-lez v2, :cond_2b

    invoke-virtual {v5}, Lcom/google/mlkit/vision/text/Text$Line;->getText()Ljava/lang/String;

    move-result-object v2

    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    :cond_2b
    move-object/from16 v2, p1

    goto/16 :goto_10

    :cond_2c
    move-object/from16 p1, v2

    move-object/from16 v16, v3

    const-wide v19, 0x3fd3333333333333L    # 0.3

    goto/16 :goto_10

    .line 435
    :cond_2d
    :goto_11
    return-void

    .line 389
    :cond_2e
    move-object/from16 p1, v2

    move-object v11, v3

    move-object/from16 v20, v4

    move v4, v9

    move v2, v10

    move-object v3, v12

    move/from16 v18, v13

    move-object v9, v14

    move-object/from16 v19, v15

    move-object v15, v5

    move v12, v8

    invoke-interface/range {v16 .. v16}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Lcom/google/mlkit/vision/text/Text$TextBlock;

    invoke-virtual {v5}, Lcom/google/mlkit/vision/text/Text$TextBlock;->getLines()Ljava/util/List;

    move-result-object v5

    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v5

    :goto_12
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v8

    if-nez v8, :cond_2f

    move v10, v2

    move-object v14, v9

    move v8, v12

    move-object v5, v15

    move/from16 v13, v18

    move-object/from16 v15, v19

    move-object/from16 v2, p1

    move-object v12, v3

    move v9, v4

    move-object v3, v11

    move-object/from16 v4, v20

    goto/16 :goto_4

    :cond_2f
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Lcom/google/mlkit/vision/text/Text$Line;

    .line 390
    invoke-virtual {v8}, Lcom/google/mlkit/vision/text/Text$Line;->getBoundingBox()Landroid/graphics/Rect;

    move-result-object v10

    if-eqz v10, :cond_30

    invoke-virtual {v8}, Lcom/google/mlkit/vision/text/Text$Line;->getBoundingBox()Landroid/graphics/Rect;

    move-result-object v10

    move-object/from16 v13, p7

    invoke-direct {v6, v10, v7, v12, v13}, Lbr/com/corridacerta/Rota77Acceptor;->overlayLine(Landroid/graphics/Rect;FFLjava/util/List;)Z

    move-result v10

    if-eqz v10, :cond_31

    goto :goto_12

    :cond_30
    move-object/from16 v13, p7

    .line 391
    :cond_31
    invoke-virtual {v8}, Lcom/google/mlkit/vision/text/Text$Line;->getText()Ljava/lang/String;

    move-result-object v10

    move-object/from16 v14, v20

    invoke-interface {v14, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    move-object/from16 v10, p1

    invoke-interface {v10, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 392
    invoke-virtual {v8}, Lcom/google/mlkit/vision/text/Text$Line;->getText()Ljava/lang/String;

    move-result-object v17

    invoke-static/range {v17 .. v17}, Lbr/com/corridacerta/Rota77Policy;->isAccept(Ljava/lang/CharSequence;)Z

    move-result v17

    if-eqz v17, :cond_32

    invoke-virtual {v8}, Lcom/google/mlkit/vision/text/Text$Line;->getBoundingBox()Landroid/graphics/Rect;

    move-result-object v17

    if-eqz v17, :cond_32

    .line 393
    invoke-virtual {v8}, Lcom/google/mlkit/vision/text/Text$Line;->getBoundingBox()Landroid/graphics/Rect;

    move-result-object v2

    .line 394
    move/from16 p6, v0

    new-instance v0, Landroid/graphics/Rect;

    move-object/from16 v20, v1

    iget v1, v2, Landroid/graphics/Rect;->left:I

    int-to-float v1, v1

    mul-float/2addr v1, v7

    invoke-static {v1}, Ljava/lang/Math;->round(F)I

    move-result v1

    move-object/from16 v21, v3

    iget v3, v2, Landroid/graphics/Rect;->top:I

    int-to-float v3, v3

    mul-float/2addr v3, v12

    invoke-static {v3}, Ljava/lang/Math;->round(F)I

    move-result v3

    iget v4, v2, Landroid/graphics/Rect;->right:I

    int-to-float v4, v4

    mul-float/2addr v4, v7

    invoke-static {v4}, Ljava/lang/Math;->round(F)I

    move-result v4

    iget v2, v2, Landroid/graphics/Rect;->bottom:I

    int-to-float v2, v2

    mul-float/2addr v2, v12

    invoke-static {v2}, Ljava/lang/Math;->round(F)I

    move-result v2

    invoke-direct {v0, v1, v3, v4, v2}, Landroid/graphics/Rect;-><init>(IIII)V

    invoke-interface {v15, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 395
    invoke-virtual {v8}, Lcom/google/mlkit/vision/text/Text$Line;->getText()Ljava/lang/String;

    move-result-object v0

    invoke-interface {v11, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    move/from16 v4, p4

    move/from16 v0, p6

    move-object/from16 p1, v10

    move-object/from16 v1, v20

    move-object/from16 v3, v21

    const/4 v2, 0x1

    move-object/from16 v20, v14

    goto/16 :goto_12

    .line 392
    :cond_32
    move/from16 p6, v0

    move-object/from16 v20, v1

    move-object/from16 v21, v3

    move/from16 v4, p4

    move-object/from16 p1, v10

    const/4 v2, 0x1

    move-object/from16 v20, v14

    goto/16 :goto_12

    .line 376
    :cond_33
    :goto_13
    return-void
.end method

.method private overlayLine(Landroid/graphics/Rect;FFLjava/util/List;)Z
    .locals 4
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Landroid/graphics/Rect;",
            "FF",
            "Ljava/util/List<",
            "Landroid/graphics/Rect;",
            ">;)Z"
        }
    .end annotation

    .line 323
    new-instance v0, Landroid/graphics/Rect;

    iget v1, p1, Landroid/graphics/Rect;->left:I

    int-to-float v1, v1

    mul-float/2addr v1, p2

    invoke-static {v1}, Ljava/lang/Math;->round(F)I

    move-result v1

    iget v2, p1, Landroid/graphics/Rect;->top:I

    int-to-float v2, v2

    mul-float/2addr v2, p3

    invoke-static {v2}, Ljava/lang/Math;->round(F)I

    move-result v2

    iget v3, p1, Landroid/graphics/Rect;->right:I

    int-to-float v3, v3

    mul-float/2addr v3, p2

    invoke-static {v3}, Ljava/lang/Math;->round(F)I

    move-result p2

    iget p1, p1, Landroid/graphics/Rect;->bottom:I

    int-to-float p1, p1

    mul-float/2addr p1, p3

    invoke-static {p1}, Ljava/lang/Math;->round(F)I

    move-result p1

    invoke-direct {v0, v1, v2, p2, p1}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 324
    invoke-interface {p4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p1

    :cond_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    move-result p2

    if-nez p2, :cond_1

    .line 325
    const/4 p1, 0x0

    return p1

    .line 324
    :cond_1
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object p2

    check-cast p2, Landroid/graphics/Rect;

    invoke-static {v0, p2}, Landroid/graphics/Rect;->intersects(Landroid/graphics/Rect;Landroid/graphics/Rect;)Z

    move-result p2

    if-eqz p2, :cond_0

    const/4 p1, 0x1

    return p1
.end method

.method private overlayMasks()Ljava/util/List;
    .locals 5
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Ljava/util/List<",
            "Landroid/graphics/Rect;",
            ">;"
        }
    .end annotation

    .line 318
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 319
    :try_start_0
    iget-object v1, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-virtual {v1}, Lbr/com/corridacerta/CopilotService;->getWindows()Ljava/util/List;

    move-result-object v1

    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :cond_0
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-nez v2, :cond_1

    goto :goto_1

    :cond_1
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Landroid/view/accessibility/AccessibilityWindowInfo;

    invoke-virtual {v2}, Landroid/view/accessibility/AccessibilityWindowInfo;->getType()I

    move-result v3

    const/4 v4, 0x4

    if-ne v3, v4, :cond_0

    invoke-virtual {v2}, Landroid/view/accessibility/AccessibilityWindowInfo;->getRoot()Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v3

    if-eqz v3, :cond_0

    invoke-virtual {v2}, Landroid/view/accessibility/AccessibilityWindowInfo;->getRoot()Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v3

    invoke-virtual {v3}, Landroid/view/accessibility/AccessibilityNodeInfo;->getPackageName()Ljava/lang/CharSequence;

    move-result-object v3

    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v3

    iget-object v4, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-virtual {v4}, Lbr/com/corridacerta/CopilotService;->getPackageName()Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_0

    new-instance v3, Landroid/graphics/Rect;

    invoke-direct {v3}, Landroid/graphics/Rect;-><init>()V

    invoke-virtual {v2, v3}, Landroid/view/accessibility/AccessibilityWindowInfo;->getBoundsInScreen(Landroid/graphics/Rect;)V

    invoke-virtual {v3}, Landroid/graphics/Rect;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_0

    invoke-interface {v0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception v1

    .line 320
    :goto_1
    return-object v0
.end method

.method private readOfferCents(Landroid/view/accessibility/AccessibilityNodeInfo;)J
    .locals 12

    .line 225
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getText()Ljava/lang/CharSequence;

    move-result-object v0

    if-eqz v0, :cond_0

    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getText()Ljava/lang/CharSequence;

    move-result-object v0

    goto :goto_0

    :cond_0
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getContentDescription()Ljava/lang/CharSequence;

    move-result-object v0

    .line 226
    :goto_0
    if-nez v0, :cond_1

    const-string v0, ""

    goto :goto_1

    :cond_1
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v0

    :goto_1
    invoke-static {v0}, Lbr/com/corridacerta/Rota77Policy;->buttonFareCents(Ljava/lang/String;)J

    move-result-wide v0

    .line 227
    const-wide/16 v2, 0x0

    cmp-long v4, v0, v2

    if-gez v4, :cond_2

    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getContentDescription()Ljava/lang/CharSequence;

    move-result-object v4

    if-eqz v4, :cond_2

    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getContentDescription()Ljava/lang/CharSequence;

    move-result-object v0

    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Lbr/com/corridacerta/Rota77Policy;->buttonFareCents(Ljava/lang/String;)J

    move-result-wide v0

    .line 228
    :cond_2
    cmp-long v4, v0, v2

    if-ltz v4, :cond_3

    return-wide v0

    .line 229
    :cond_3
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-static {v0}, Lbr/com/corridacerta/Rota77Acceptor;->visibleRoot(Lbr/com/corridacerta/CopilotService;)Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v0

    new-instance v1, Landroid/graphics/Rect;

    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    if-eqz v0, :cond_4

    invoke-virtual {v0, v1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getBoundsInScreen(Landroid/graphics/Rect;)V

    .line 230
    :cond_4
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getParent()Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object p1

    .line 231
    const/4 v0, 0x0

    :goto_2
    const/4 v4, 0x5

    if-ge v0, v4, :cond_9

    if-nez p1, :cond_5

    goto :goto_4

    .line 233
    :cond_5
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getParent()Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v4

    if-nez v4, :cond_6

    goto :goto_4

    .line 234
    :cond_6
    new-instance v4, Landroid/graphics/Rect;

    invoke-direct {v4}, Landroid/graphics/Rect;-><init>()V

    invoke-virtual {p1, v4}, Landroid/view/accessibility/AccessibilityNodeInfo;->getBoundsInScreen(Landroid/graphics/Rect;)V

    .line 235
    invoke-virtual {v1}, Landroid/graphics/Rect;->isEmpty()Z

    move-result v5

    if-nez v5, :cond_7

    iget v4, v4, Landroid/graphics/Rect;->top:I

    int-to-double v4, v4

    iget v6, v1, Landroid/graphics/Rect;->top:I

    int-to-double v6, v6

    invoke-virtual {v1}, Landroid/graphics/Rect;->height()I

    move-result v8

    int-to-double v8, v8

    const-wide v10, 0x3fc3333333333333L    # 0.15

    mul-double/2addr v8, v10

    add-double/2addr v6, v8

    cmpg-double v4, v4, v6

    if-gez v4, :cond_7

    goto :goto_3

    .line 236
    :cond_7
    new-instance v4, Ljava/util/ArrayList;

    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 237
    new-instance v5, Ljava/util/ArrayList;

    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    const/4 v6, 0x1

    new-array v6, v6, [I

    invoke-direct {p0, p1, v4, v5, v6}, Lbr/com/corridacerta/Rota77Acceptor;->collect(Landroid/view/accessibility/AccessibilityNodeInfo;Ljava/util/List;Ljava/util/List;[I)V

    .line 238
    invoke-static {v4}, Lbr/com/corridacerta/Rota77Policy;->uniqueFareCents(Ljava/util/List;)J

    move-result-wide v4

    .line 239
    cmp-long v6, v4, v2

    if-ltz v6, :cond_8

    return-wide v4

    .line 231
    :cond_8
    :goto_3
    add-int/lit8 v0, v0, 0x1

    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getParent()Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object p1

    goto :goto_2

    .line 241
    :cond_9
    :goto_4
    const-wide/16 v0, -0x1

    return-wide v0
.end method

.method private readOfferRate(Landroid/view/accessibility/AccessibilityNodeInfo;)D
    .locals 5

    .line 251
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-static {v0}, Lbr/com/corridacerta/Rota77Acceptor;->visibleRoot(Lbr/com/corridacerta/CopilotService;)Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v0

    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77Acceptor;->target(Landroid/view/accessibility/AccessibilityNodeInfo;)Z

    move-result v1

    const/4 v2, 0x1

    if-eqz v1, :cond_0

    new-instance v1, Ljava/util/ArrayList;

    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    new-instance v3, Ljava/util/ArrayList;

    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    new-array v4, v2, [I

    invoke-direct {p0, v0, v1, v3, v4}, Lbr/com/corridacerta/Rota77Acceptor;->collect(Landroid/view/accessibility/AccessibilityNodeInfo;Ljava/util/List;Ljava/util/List;[I)V

    invoke-static {v1}, Lbr/com/corridacerta/Rota77Policy;->hasRate(Ljava/util/List;)Z

    move-result v0

    if-eqz v0, :cond_0

    invoke-static {v1}, Lbr/com/corridacerta/Rota77Policy;->uniqueRate(Ljava/util/List;)D

    move-result-wide v0

    return-wide v0

    .line 252
    :cond_0
    nop

    .line 253
    const/4 v0, 0x0

    :goto_0
    const/4 v1, 0x7

    if-ge v0, v1, :cond_3

    if-nez p1, :cond_1

    goto :goto_1

    .line 254
    :cond_1
    new-instance v1, Ljava/util/ArrayList;

    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    new-instance v3, Ljava/util/ArrayList;

    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    new-array v4, v2, [I

    invoke-direct {p0, p1, v1, v3, v4}, Lbr/com/corridacerta/Rota77Acceptor;->collect(Landroid/view/accessibility/AccessibilityNodeInfo;Ljava/util/List;Ljava/util/List;[I)V

    .line 255
    invoke-static {v1}, Lbr/com/corridacerta/Rota77Policy;->hasRate(Ljava/util/List;)Z

    move-result v3

    if-eqz v3, :cond_2

    invoke-static {v1}, Lbr/com/corridacerta/Rota77Policy;->uniqueRate(Ljava/util/List;)D

    move-result-wide v0

    return-wide v0

    .line 253
    :cond_2
    add-int/lit8 v0, v0, 0x1

    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getParent()Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object p1

    goto :goto_0

    .line 257
    :cond_3
    :goto_1
    const-wide/high16 v0, 0x7ff8000000000000L    # Double.NaN

    return-wide v0
.end method

.method private readingSample(Ljava/util/List;Ljava/lang/String;)V
    .locals 8
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;",
            "Ljava/lang/String;",
            ")V"
        }
    .end annotation

    .line 133
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    const-string v2, "accessibility"

    invoke-virtual {v2, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :cond_0

    iget-wide v3, p0, Lbr/com/corridacerta/Rota77Acceptor;->lastReadingNative:J

    goto :goto_0

    :cond_0
    iget-wide v3, p0, Lbr/com/corridacerta/Rota77Acceptor;->lastReadingImage:J

    :goto_0
    sub-long v3, v0, v3

    const-wide/16 v5, 0x3e8

    cmp-long v3, v3, v5

    if-gez v3, :cond_1

    return-void

    :cond_1
    invoke-static {p1}, Lbr/com/corridacerta/Rota77Policy;->offerEvidence(Ljava/util/List;)Z

    move-result v3

    if-nez v3, :cond_2

    return-void

    :cond_2
    new-instance v3, Lorg/json/JSONArray;

    invoke-direct {v3}, Lorg/json/JSONArray;-><init>()V

    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p1

    :cond_3
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    move-result v4

    const/4 v5, 0x0

    if-nez v4, :cond_4

    :goto_1
    goto :goto_2

    :cond_4
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/String;

    invoke-static {v4}, Lbr/com/corridacerta/Rota77Policy;->normalize(Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v6

    const-string v7, "r$"

    invoke-virtual {v6, v7}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v7

    if-nez v7, :cond_5

    invoke-static {v6}, Lbr/com/corridacerta/Rota77Policy;->isAccept(Ljava/lang/CharSequence;)Z

    move-result v7

    if-nez v7, :cond_5

    const-string v7, "recusar(?: corrida)?"

    invoke-virtual {v6, v7}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result v7

    if-nez v7, :cond_5

    invoke-static {v6}, Lbr/com/corridacerta/Rota77Policy;->manualArea(Ljava/lang/CharSequence;)Z

    move-result v7

    if-nez v7, :cond_5

    const-string v7, ".*\\b(?:embarque|destino|negocia|km)\\b.*"

    invoke-virtual {v6, v7}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result v6

    if-eqz v6, :cond_3

    :cond_5
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    move-result v6

    const/16 v7, 0xb4

    if-le v6, v7, :cond_6

    invoke-virtual {v4, v5, v7}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v4

    :cond_6
    invoke-virtual {v3, v4}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;

    invoke-virtual {v3}, Lorg/json/JSONArray;->length()I

    move-result v4

    const/16 v6, 0x14

    if-lt v4, v6, :cond_3

    goto :goto_1

    :goto_2
    invoke-virtual {v3}, Lorg/json/JSONArray;->length()I

    move-result p1

    if-nez p1, :cond_7

    return-void

    :cond_7
    if-eqz v2, :cond_8

    iput-wide v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->lastReadingNative:J

    goto :goto_3

    :cond_8
    iput-wide v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->lastReadingImage:J

    :goto_3
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->readingSamples:Lorg/json/JSONArray;

    invoke-virtual {p1}, Lorg/json/JSONArray;->length()I

    move-result p1

    const/16 v2, 0xa

    if-lt p1, v2, :cond_9

    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->readingSamples:Lorg/json/JSONArray;

    invoke-virtual {p1, v5}, Lorg/json/JSONArray;->remove(I)Ljava/lang/Object;

    :cond_9
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->readingSamples:Lorg/json/JSONArray;

    new-instance v2, Lorg/json/JSONObject;

    invoke-direct {v2}, Lorg/json/JSONObject;-><init>()V

    const-string v4, "at"

    invoke-virtual {v2, v4, v0, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v1, "source"

    invoke-virtual {v0, v1, p2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object p2

    const-string v0, "hints"

    invoke-virtual {p2, v0, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object p2

    invoke-virtual {p1, p2}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;

    return-void
.end method

.method public static rideForeground(Lbr/com/corridacerta/CopilotService;)Z
    .locals 1

    .line 109
    invoke-static {p0}, Lbr/com/corridacerta/Rota77Acceptor;->visibleRoot(Lbr/com/corridacerta/CopilotService;)Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v0

    .line 110
    if-nez v0, :cond_0

    const/4 v0, 0x0

    goto :goto_0

    :cond_0
    invoke-virtual {v0}, Landroid/view/accessibility/AccessibilityNodeInfo;->getPackageName()Ljava/lang/CharSequence;

    move-result-object v0

    invoke-static {p0, v0}, Lbr/com/corridacerta/Store;->platformFor(Landroid/content/Context;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v0

    .line 111
    :goto_0
    if-eqz v0, :cond_1

    invoke-static {p0, v0}, Lbr/com/corridacerta/Store;->platformEnabled(Landroid/content/Context;Ljava/lang/String;)Z

    move-result p0

    if-eqz p0, :cond_1

    const/4 p0, 0x1

    return p0

    :cond_1
    const/4 p0, 0x0

    return p0
.end method

.method public static scan(Lbr/com/corridacerta/CopilotService;)V
    .locals 1

    .line 81
    sget-object v0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    if-eqz v0, :cond_0

    sget-object v0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    iget-object v0, v0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    if-ne v0, p0, :cond_0

    sget-object p0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Acceptor;->tick()V

    .line 82
    :cond_0
    return-void
.end method

.method private screenshot(I)V
    .locals 10

    .line 328
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-static {p1}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p1

    const-string v0, "ocr"

    const/4 v1, 0x1

    invoke-interface {p1, v0, v1}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result p1

    if-eqz p1, :cond_4

    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v0, 0x1e

    if-lt p1, v0, :cond_4

    iget-boolean p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->ocrBusy:Z

    if-eqz p1, :cond_0

    goto :goto_1

    .line 329
    :cond_0
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-virtual {p1}, Lbr/com/corridacerta/CopilotService;->rotaRecognizer()Lcom/google/mlkit/vision/text/TextRecognizer;

    move-result-object v4

    .line 330
    if-nez v4, :cond_1

    return-void

    .line 331
    :cond_1
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-static {p1}, Lbr/com/corridacerta/Rota77Acceptor;->visibleRoot(Lbr/com/corridacerta/CopilotService;)Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object p1

    invoke-direct {p0, p1}, Lbr/com/corridacerta/Rota77Acceptor;->target(Landroid/view/accessibility/AccessibilityNodeInfo;)Z

    move-result v0

    if-nez v0, :cond_2

    return-void

    .line 332
    :cond_2
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getWindowId()I

    move-result v5

    iput v5, p0, Lbr/com/corridacerta/Rota77Acceptor;->captureWindow:I

    .line 333
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->captureGate:Lbr/com/corridacerta/Rota77Policy$CaptureGate;

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v2

    invoke-virtual {p1, v2, v3}, Lbr/com/corridacerta/Rota77Policy$CaptureGate;->reserve(J)Z

    move-result p1

    if-nez p1, :cond_3

    return-void

    .line 334
    :cond_3
    iput-boolean v1, p0, Lbr/com/corridacerta/Rota77Acceptor;->ocrBusy:Z

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v0

    iput-wide v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->lastOcr:J

    .line 335
    iget-wide v6, p0, Lbr/com/corridacerta/Rota77Acceptor;->lastOcr:J

    .line 336
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Acceptor;->overlayMasks()Ljava/util/List;

    move-result-object v8

    .line 338
    const/4 p1, 0x0

    :try_start_0
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-virtual {v1}, Lbr/com/corridacerta/CopilotService;->getMainExecutor()Ljava/util/concurrent/Executor;

    move-result-object v1

    new-instance v9, Lbr/com/corridacerta/Rota77Acceptor$4;

    move-object v2, v9

    move-object v3, p0

    invoke-direct/range {v2 .. v8}, Lbr/com/corridacerta/Rota77Acceptor$4;-><init>(Lbr/com/corridacerta/Rota77Acceptor;Lcom/google/mlkit/vision/text/TextRecognizer;IJLjava/util/List;)V

    invoke-virtual {v0, p1, v1, v9}, Lbr/com/corridacerta/CopilotService;->takeScreenshot(ILjava/util/concurrent/Executor;Landroid/accessibilityservice/AccessibilityService$TakeScreenshotCallback;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 371
    goto :goto_0

    :catch_0
    move-exception v0

    iput-boolean p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->ocrBusy:Z

    .line 372
    :goto_0
    return-void

    .line 328
    :cond_4
    :goto_1
    return-void
.end method

.method private sent(Ljava/lang/String;Ljava/lang/String;)V
    .locals 4

    .line 302
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v1

    invoke-virtual {p1, v0, v1, v2}, Lbr/com/corridacerta/Rota77Ledger;->sent(Ljava/lang/String;J)V

    .line 303
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->sentId:Ljava/lang/String;

    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->savedOffer:Lbr/com/corridacerta/core/Offer;

    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->sentOffer:Lbr/com/corridacerta/core/Offer;

    .line 304
    sget-wide v0, Lbr/com/corridacerta/CopilotService;->autoAccepted:J

    const-wide/16 v2, 0x1

    add-long/2addr v0, v2

    sput-wide v0, Lbr/com/corridacerta/CopilotService;->autoAccepted:J

    .line 305
    new-instance p1, Ljava/lang/StringBuilder;

    const-string v0, "Rota77: toque enviado ("

    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v0, ")"

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    sput-object p1, Lbr/com/corridacerta/CopilotService;->lastAutoAccept:Ljava/lang/String;

    .line 306
    sget-object p1, Lbr/com/corridacerta/CopilotService;->lastAutoAccept:Ljava/lang/String;

    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->lastMessage:Ljava/lang/String;

    .line 307
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor;->sentId:Ljava/lang/String;

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->savedOffer:Lbr/com/corridacerta/core/Offer;

    const-string v1, "click_sent"

    invoke-direct {p0, v1, p1, p2, v0}, Lbr/com/corridacerta/Rota77Acceptor;->log(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lbr/com/corridacerta/core/Offer;)V

    .line 308
    return-void
.end method

.method public static start(Lbr/com/corridacerta/CopilotService;)V
    .locals 7

    .line 63
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v0

    .line 64
    const/4 v1, 0x0

    const-string v2, "rota77AllVersion"

    invoke-interface {v0, v2, v1}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v1

    const/4 v3, 0x1

    const/16 v4, 0x18

    if-ge v1, v4, :cond_0

    .line 65
    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    invoke-interface {v0, v2, v4}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "autoAcceptRota77"

    invoke-interface {v0, v1, v3}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    .line 66
    const-string v1, "on_rota77"

    invoke-interface {v0, v1, v3}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    const-string v1, "rota77GreenOnly"

    invoke-interface {v0, v1}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 68
    :cond_0
    sget-object v0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    if-eqz v0, :cond_1

    sget-object v0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    iput-boolean v3, v0, Lbr/com/corridacerta/Rota77Acceptor;->stopped:Z

    .line 69
    :cond_1
    new-instance v0, Lbr/com/corridacerta/Rota77Acceptor;

    invoke-direct {v0, p0}, Lbr/com/corridacerta/Rota77Acceptor;-><init>(Lbr/com/corridacerta/CopilotService;)V

    sput-object v0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    .line 70
    sget-object v0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    iget-object v1, v0, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->minimum(Landroid/content/Context;)J

    move-result-wide v2

    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->automatic(Landroid/content/Context;)Z

    move-result v4

    invoke-static {p0}, Lbr/com/corridacerta/Rota77App;->rateMinimum(Landroid/content/Context;)J

    move-result-wide v5

    invoke-virtual/range {v1 .. v6}, Lbr/com/corridacerta/Rota77Ledger;->modeChanged(JZJ)V

    .line 71
    sget-object p0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    iget-object p0, p0, Lbr/com/corridacerta/Rota77Acceptor;->handler:Landroid/os/Handler;

    sget-object v0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    invoke-virtual {p0, v0}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 72
    return-void
.end method

.method public static status()Ljava/lang/String;
    .locals 1

    .line 61
    sget-object v0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    if-nez v0, :cond_0

    const-string v0, "Servi\u00e7o n\u00e3o conectado"

    goto :goto_0

    :cond_0
    invoke-static {}, Lbr/com/corridacerta/RotaNegociator;->blocksAcceptance()Z
    move-result v0
    if-eqz v0, :normal_status411
    invoke-static {}, Lbr/com/corridacerta/RotaNegociator;->status()Ljava/lang/String;
    move-result-object v0
    return-object v0
    :normal_status411
    sget-object v0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    iget-object v0, v0, Lbr/com/corridacerta/Rota77Acceptor;->lastMessage:Ljava/lang/String;

    :goto_0
    return-object v0
.end method

.method public static stop(Lbr/com/corridacerta/CopilotService;)V
    .locals 1

    .line 74
    sget-object v0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    if-eqz v0, :cond_0

    sget-object v0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    iget-object v0, v0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    if-ne v0, p0, :cond_0

    .line 75
    sget-object p0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    const/4 v0, 0x1

    iput-boolean v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->stopped:Z

    .line 76
    sget-object p0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    iget-object p0, p0, Lbr/com/corridacerta/Rota77Acceptor;->handler:Landroid/os/Handler;

    sget-object v0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    invoke-virtual {p0, v0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 77
    const/4 p0, 0x0

    sput-object p0, Lbr/com/corridacerta/Rota77Acceptor;->instance:Lbr/com/corridacerta/Rota77Acceptor;

    .line 79
    :cond_0
    return-void
.end method

.method public static summaryButton(Landroid/content/Context;)Landroid/view/View;
    .locals 3

    .line 468
    new-instance v0, Landroid/widget/TextView;

    invoke-direct {v0, p0}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V

    const-string v1, "Abrir painel Rota 77"

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    const v1, -0xad2053

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setTextColor(I)V

    const/high16 v1, 0x41700000    # 15.0f

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setTextSize(F)V

    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    move-result-object v1

    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v1

    iget v1, v1, Landroid/util/DisplayMetrics;->density:F

    const/high16 v2, 0x41800000    # 16.0f

    mul-float/2addr v1, v2

    float-to-int v1, v1

    invoke-virtual {v0, v1, v1, v1, v1}, Landroid/widget/TextView;->setPadding(IIII)V

    .line 469
    new-instance v1, Lbr/com/corridacerta/Rota77Acceptor$5;

    invoke-direct {v1, p0}, Lbr/com/corridacerta/Rota77Acceptor$5;-><init>(Landroid/content/Context;)V

    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 470
    return-object v0
.end method

.method private tap(Landroid/graphics/Rect;I)Z
    .locals 8

    .line 287
    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Acceptor;->enabled()Z

    move-result v0

    const/4 v1, 0x0

    if-eqz v0, :cond_4

    if-eqz p1, :cond_4

    invoke-virtual {p1}, Landroid/graphics/Rect;->isEmpty()Z

    move-result v0

    if-nez v0, :cond_4

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Acceptor;->nativeAreaGuard()Z

    move-result v0

    if-eqz v0, :cond_0

    goto :goto_1

    .line 288
    :cond_0
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-static {v0}, Lbr/com/corridacerta/Rota77Acceptor;->visibleRoot(Lbr/com/corridacerta/CopilotService;)Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v0

    .line 289
    invoke-direct {p0, v0}, Lbr/com/corridacerta/Rota77Acceptor;->target(Landroid/view/accessibility/AccessibilityNodeInfo;)Z

    move-result v2

    if-eqz v2, :cond_3

    invoke-virtual {v0}, Landroid/view/accessibility/AccessibilityNodeInfo;->getWindowId()I

    move-result v2

    if-eq v2, p2, :cond_1

    goto :goto_0

    .line 290
    :cond_1
    new-instance p2, Landroid/graphics/Rect;

    invoke-direct {p2}, Landroid/graphics/Rect;-><init>()V

    invoke-virtual {v0, p2}, Landroid/view/accessibility/AccessibilityNodeInfo;->getBoundsInScreen(Landroid/graphics/Rect;)V

    .line 291
    invoke-virtual {p1}, Landroid/graphics/Rect;->centerX()I

    move-result v0

    invoke-virtual {p1}, Landroid/graphics/Rect;->centerY()I

    move-result p1

    .line 292
    invoke-virtual {p2, v0, p1}, Landroid/graphics/Rect;->contains(II)Z

    move-result p2

    if-nez p2, :cond_2

    return v1

    .line 293
    :cond_2
    new-instance v3, Landroid/graphics/Path;

    invoke-direct {v3}, Landroid/graphics/Path;-><init>()V

    int-to-float p2, v0

    int-to-float p1, p1

    invoke-virtual {v3, p2, p1}, Landroid/graphics/Path;->moveTo(FF)V

    .line 294
    new-instance p1, Landroid/accessibilityservice/GestureDescription$Builder;

    invoke-direct {p1}, Landroid/accessibilityservice/GestureDescription$Builder;-><init>()V

    new-instance p2, Landroid/accessibilityservice/GestureDescription$StrokeDescription;

    const-wide/16 v4, 0x0

    const-wide/16 v6, 0x46

    move-object v2, p2

    invoke-direct/range {v2 .. v7}, Landroid/accessibilityservice/GestureDescription$StrokeDescription;-><init>(Landroid/graphics/Path;JJ)V

    invoke-virtual {p1, p2}, Landroid/accessibilityservice/GestureDescription$Builder;->addStroke(Landroid/accessibilityservice/GestureDescription$StrokeDescription;)Landroid/accessibilityservice/GestureDescription$Builder;

    move-result-object p1

    invoke-virtual {p1}, Landroid/accessibilityservice/GestureDescription$Builder;->build()Landroid/accessibilityservice/GestureDescription;

    move-result-object p1

    .line 295
    iget-object p2, p0, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    .line 296
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    new-instance v1, Lbr/com/corridacerta/Rota77Acceptor$2;

    invoke-direct {v1, p0, p2}, Lbr/com/corridacerta/Rota77Acceptor$2;-><init>(Lbr/com/corridacerta/Rota77Acceptor;Ljava/lang/String;)V

    .line 299
    nop

    .line 296
    const/4 p2, 0x0

    invoke-virtual {v0, p1, v1, p2}, Lbr/com/corridacerta/CopilotService;->dispatchGesture(Landroid/accessibilityservice/GestureDescription;Landroid/accessibilityservice/AccessibilityService$GestureResultCallback;Landroid/os/Handler;)Z

    move-result p1

    return p1

    .line 289
    :cond_3
    :goto_0
    return v1

    .line 287
    :cond_4
    :goto_1
    return v1
.end method

.method private target(Landroid/view/accessibility/AccessibilityNodeInfo;)Z
    .locals 1

    .line 135
    if-eqz p1, :cond_0

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getPackageName()Ljava/lang/CharSequence;

    move-result-object p1

    invoke-static {v0, p1}, Lbr/com/corridacerta/Store;->platformFor(Landroid/content/Context;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p1

    const-string v0, "rota77"

    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-eqz p1, :cond_0

    const/4 p1, 0x1

    return p1

    :cond_0
    const/4 p1, 0x0

    return p1
.end method

.method public static testSound(Landroid/content/Context;)V
    .locals 4

    .line 309
    :try_start_0
    new-instance p0, Landroid/media/ToneGenerator;

    const/4 v0, 0x5

    const/16 v1, 0x5a

    invoke-direct {p0, v0, v1}, Landroid/media/ToneGenerator;-><init>(II)V

    const/16 v0, 0x19

    const/16 v1, 0x258

    invoke-virtual {p0, v0, v1}, Landroid/media/ToneGenerator;->startTone(II)Z

    new-instance v0, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v1

    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    new-instance v1, Lbr/com/corridacerta/Rota77Acceptor$3;

    invoke-direct {v1, p0}, Lbr/com/corridacerta/Rota77Acceptor$3;-><init>(Landroid/media/ToneGenerator;)V

    const-wide/16 v2, 0x384

    invoke-virtual {v0, v1, v2, v3}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception p0

    :goto_0
    return-void
.end method

.method private tick()V
    .locals 18
    move-object/from16 v0, p0
    iget-boolean v1, v0, Lbr/com/corridacerta/Rota77Acceptor;->stopped:Z
    if-eqz v1, :negotiation_not_stopped
    return-void
    :negotiation_not_stopped
    iget-object v0, v0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;
    invoke-static {v0}, Lbr/com/corridacerta/RotaNegociator;->tick(Lbr/com/corridacerta/CopilotService;)V
    invoke-static {}, Lbr/com/corridacerta/RotaNegociator;->blocksAcceptance()Z
    move-result v0
    if-eqz v0, :normal_rota_tick
    return-void
    :normal_rota_tick

    .line 138
    move-object/from16 v7, p0

    const-string v0, "\n"

    iget-boolean v1, v7, Lbr/com/corridacerta/Rota77Acceptor;->scanning:Z

    if-nez v1, :cond_1a

    iget-boolean v1, v7, Lbr/com/corridacerta/Rota77Acceptor;->stopped:Z

    if-eqz v1, :cond_0

    goto/16 :goto_9

    .line 139
    :cond_0
    const/4 v8, 0x1

    iput-boolean v8, v7, Lbr/com/corridacerta/Rota77Acceptor;->scanning:Z

    .line 141
    const/4 v9, 0x0

    :try_start_0
    iget-object v1, v7, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    const-string v2, "rota77"

    invoke-static {v1, v2}, Lbr/com/corridacerta/Store;->platformEnabled(Landroid/content/Context;Ljava/lang/String;)Z

    move-result v1
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    if-nez v1, :cond_1

    .line 204
    iput-boolean v9, v7, Lbr/com/corridacerta/Rota77Acceptor;->scanning:Z

    .line 141
    return-void

    .line 142
    :cond_1
    :try_start_1
    new-instance v10, Ljava/util/ArrayList;

    invoke-direct {v10}, Ljava/util/ArrayList;-><init>()V

    .line 143
    new-instance v1, Ljava/util/HashSet;

    invoke-direct {v1}, Ljava/util/HashSet;-><init>()V

    .line 144
    iget-object v2, v7, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-static {v2}, Lbr/com/corridacerta/Rota77Acceptor;->visibleRoot(Lbr/com/corridacerta/CopilotService;)Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v11

    .line 145
    invoke-direct {v7, v11}, Lbr/com/corridacerta/Rota77Acceptor;->target(Landroid/view/accessibility/AccessibilityNodeInfo;)Z

    move-result v2
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    if-nez v2, :cond_2

    .line 204
    iput-boolean v9, v7, Lbr/com/corridacerta/Rota77Acceptor;->scanning:Z

    .line 145
    return-void

    .line 146
    :cond_2
    :try_start_2
    invoke-direct {v7, v11}, Lbr/com/corridacerta/Rota77Acceptor;->target(Landroid/view/accessibility/AccessibilityNodeInfo;)Z

    move-result v2

    if-eqz v2, :cond_3

    invoke-interface {v10, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    invoke-virtual {v11}, Landroid/view/accessibility/AccessibilityNodeInfo;->getWindowId()I

    move-result v2

    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    invoke-interface {v1, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 147
    :cond_3
    iget-object v2, v7, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-virtual {v2}, Lbr/com/corridacerta/CopilotService;->getWindows()Ljava/util/List;

    move-result-object v2

    .line 148
    if-eqz v2, :cond_6

    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :cond_4
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-nez v3, :cond_5

    goto :goto_1

    :cond_5
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Landroid/view/accessibility/AccessibilityWindowInfo;

    .line 149
    invoke-virtual {v3}, Landroid/view/accessibility/AccessibilityWindowInfo;->getRoot()Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v3

    .line 150
    invoke-direct {v7, v3}, Lbr/com/corridacerta/Rota77Acceptor;->target(Landroid/view/accessibility/AccessibilityNodeInfo;)Z

    move-result v4

    if-eqz v4, :cond_4

    invoke-virtual {v3}, Landroid/view/accessibility/AccessibilityNodeInfo;->getWindowId()I

    move-result v4

    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v4

    invoke-interface {v1, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    move-result v4

    if-eqz v4, :cond_4

    invoke-interface {v10, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_0

    .line 152
    :cond_6
    :goto_1
    nop

    .line 153
    new-instance v12, Ljava/lang/StringBuilder;

    invoke-direct {v12}, Ljava/lang/StringBuilder;-><init>()V

    .line 154
    invoke-interface {v10}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v13

    :cond_7
    :goto_2
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    move-result v1
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    const-string v14, "accessibility"

    const-string v2, "a11y:"

    if-nez v1, :cond_d

    .line 189
    :try_start_3
    invoke-interface {v10}, Ljava/util/List;->isEmpty()Z

    move-result v0

    if-nez v0, :cond_c

    .line 190
    iget-object v0, v7, Lbr/com/corridacerta/Rota77Acceptor;->offerKey:Ljava/lang/String;

    invoke-virtual {v0, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_8

    iget-object v0, v7, Lbr/com/corridacerta/Rota77Acceptor;->gate:Lbr/com/corridacerta/Rota77Policy$Gate;

    invoke-virtual {v0}, Lbr/com/corridacerta/Rota77Policy$Gate;->gone()V

    const-string v0, ""

    iput-object v0, v7, Lbr/com/corridacerta/Rota77Acceptor;->offerKey:Ljava/lang/String;

    .line 191
    :cond_8
    invoke-virtual {v12}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-direct {v7, v0, v14}, Lbr/com/corridacerta/Rota77Acceptor;->finalScreen(Ljava/lang/String;Ljava/lang/String;)Z

    move-result v0
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    if-eqz v0, :cond_9

    .line 204
    iput-boolean v9, v7, Lbr/com/corridacerta/Rota77Acceptor;->scanning:Z

    .line 191
    return-void

    .line 192
    :cond_9
    :try_start_4
    invoke-static {v12}, Lbr/com/corridacerta/Rota77Policy;->isTrip(Ljava/lang/CharSequence;)Z

    move-result v0

    if-eqz v0, :cond_b

    .line 193
    iget-object v0, v7, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-virtual {v12}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Lbr/com/corridacerta/Rota77App;->order(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v2

    invoke-virtual {v0, v1, v2, v3}, Lbr/com/corridacerta/Rota77Ledger;->trackTrip(Ljava/lang/String;J)V

    .line 194
    iget-object v0, v7, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-virtual {v12}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Lbr/com/corridacerta/Rota77App;->order(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v2

    invoke-virtual {v0, v1, v2, v3}, Lbr/com/corridacerta/Rota77Ledger;->confirm(Ljava/lang/String;J)Ljava/lang/String;

    move-result-object v0

    .line 195
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    move-result v1

    if-nez v1, :cond_b

    invoke-direct {v7, v0}, Lbr/com/corridacerta/Rota77Acceptor;->acceptSound(Ljava/lang/String;)V

    iget-object v0, v7, Lbr/com/corridacerta/Rota77Acceptor;->sentId:Ljava/lang/String;

    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    move-result v0

    if-nez v0, :cond_a

    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Acceptor;->confirm()V

    :cond_a
    const-string v0, "Aceite identificado na tela \u2022 conclus\u00e3o ainda n\u00e3o informada"

    iput-object v0, v7, Lbr/com/corridacerta/Rota77Acceptor;->lastMessage:Ljava/lang/String;

    .line 197
    :cond_b
    iget-object v0, v7, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v1

    invoke-virtual {v0, v1, v2}, Lbr/com/corridacerta/Rota77Ledger;->gone(J)V

    .line 201
    :cond_c
    invoke-direct {v7, v11}, Lbr/com/corridacerta/Rota77Acceptor;->target(Landroid/view/accessibility/AccessibilityNodeInfo;)Z

    move-result v0

    if-eqz v0, :cond_19

    invoke-virtual {v11}, Landroid/view/accessibility/AccessibilityNodeInfo;->getWindowId()I

    move-result v0

    invoke-direct {v7, v0}, Lbr/com/corridacerta/Rota77Acceptor;->screenshot(I)V

    .line 202
    goto/16 :goto_7

    .line 154
    :cond_d
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    move-object v15, v1

    check-cast v15, Landroid/view/accessibility/AccessibilityNodeInfo;

    .line 155
    new-instance v3, Ljava/util/ArrayList;

    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 156
    new-instance v5, Ljava/util/ArrayList;

    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 157
    new-array v1, v8, [I

    invoke-direct {v7, v15, v3, v5, v1}, Lbr/com/corridacerta/Rota77Acceptor;->collect(Landroid/view/accessibility/AccessibilityNodeInfo;Ljava/util/List;Ljava/util/List;[I)V

    .line 158
    invoke-direct {v7, v3, v14}, Lbr/com/corridacerta/Rota77Acceptor;->readingSample(Ljava/util/List;Ljava/lang/String;)V

    .line 159
    invoke-static {v0, v3}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v12, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const/16 v4, 0xa

    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 160
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    move-result v1

    if-eqz v1, :cond_f

    .line 161
    invoke-static {v3}, Lbr/com/corridacerta/Rota77Policy;->liveOffer(Ljava/util/List;)Z

    move-result v1

    if-eqz v1, :cond_7

    invoke-static {v0, v3}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v14

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-static {v14}, Lbr/com/corridacerta/Rota77Policy;->fingerprint(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    const-string v4, "accessibility"

    const-wide/16 v5, -0x1

    move-object/from16 v1, p0

    invoke-direct/range {v1 .. v6}, Lbr/com/corridacerta/Rota77Acceptor;->observe(Ljava/lang/String;Ljava/util/List;Ljava/lang/String;J)V

    invoke-direct {v7, v14}, Lbr/com/corridacerta/Rota77Acceptor;->areaGuard(Ljava/lang/String;)Z

    move-result v1
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    if-eqz v1, :cond_e

    .line 204
    iput-boolean v9, v7, Lbr/com/corridacerta/Rota77Acceptor;->scanning:Z

    .line 161
    return-void

    :cond_e
    :try_start_5
    const-string v1, "Oferta lida; localizando bot\u00e3o pela imagem"

    iput-object v1, v7, Lbr/com/corridacerta/Rota77Acceptor;->lastMessage:Ljava/lang/String;

    .line 162
    goto/16 :goto_2

    .line 164
    :cond_f
    nop

    .line 165
    invoke-static {v0, v3}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v0

    .line 166
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-static {v0}, Lbr/com/corridacerta/Rota77Policy;->fingerprint(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v10

    .line 167
    const-string v4, "accessibility"

    invoke-interface {v5, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Landroid/view/accessibility/AccessibilityNodeInfo;

    invoke-direct {v7, v1}, Lbr/com/corridacerta/Rota77Acceptor;->readOfferCents(Landroid/view/accessibility/AccessibilityNodeInfo;)J

    move-result-wide v11

    move-object/from16 v1, p0

    move-object v2, v10

    move-object v13, v5

    move-wide v5, v11

    invoke-direct/range {v1 .. v6}, Lbr/com/corridacerta/Rota77Acceptor;->observe(Ljava/lang/String;Ljava/util/List;Ljava/lang/String;J)V

    .line 168
    invoke-direct {v7, v0}, Lbr/com/corridacerta/Rota77Acceptor;->areaGuard(Ljava/lang/String;)Z

    move-result v0
    :try_end_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_0
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    if-eqz v0, :cond_10

    .line 204
    iput-boolean v9, v7, Lbr/com/corridacerta/Rota77Acceptor;->scanning:Z

    .line 168
    return-void

    .line 170
    :cond_10
    :try_start_6
    invoke-direct/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Acceptor;->enabled()Z

    move-result v0

    if-nez v0, :cond_11

    iget-object v0, v7, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    iget-object v1, v7, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    const-string v2, "autom\u00e1tico pausado"

    invoke-virtual {v0, v1, v2}, Lbr/com/corridacerta/Rota77Ledger;->manual(Ljava/lang/String;Ljava/lang/String;)V

    const-string v0, "Manual \u2022 autom\u00e1tico pausado"

    iput-object v0, v7, Lbr/com/corridacerta/Rota77Acceptor;->lastMessage:Ljava/lang/String;
    :try_end_6
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_0
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 204
    iput-boolean v9, v7, Lbr/com/corridacerta/Rota77Acceptor;->scanning:Z

    .line 170
    return-void

    .line 171
    :cond_11
    :try_start_7
    iget-object v0, v7, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    iget-object v1, v7, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    invoke-virtual {v0, v1}, Lbr/com/corridacerta/Rota77Ledger;->canAttempt(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_18

    iget-object v0, v7, Lbr/com/corridacerta/Rota77Acceptor;->gate:Lbr/com/corridacerta/Rota77Policy$Gate;

    iget-object v1, v7, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v2

    invoke-virtual {v0, v1, v2, v3}, Lbr/com/corridacerta/Rota77Policy$Gate;->allows(Ljava/lang/String;J)Z

    move-result v0

    if-nez v0, :cond_12

    goto/16 :goto_6

    .line 172
    :cond_12
    nop

    .line 173
    invoke-interface {v13}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v0

    move v1, v9

    move v2, v1

    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-nez v3, :cond_13

    move v8, v2

    move v0, v9

    goto :goto_5

    :cond_13
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Landroid/view/accessibility/AccessibilityNodeInfo;

    .line 174
    invoke-direct {v7, v3}, Lbr/com/corridacerta/Rota77Acceptor;->readOfferCents(Landroid/view/accessibility/AccessibilityNodeInfo;)J

    move-result-wide v4

    .line 175
    invoke-direct {v7, v3}, Lbr/com/corridacerta/Rota77Acceptor;->readOfferRate(Landroid/view/accessibility/AccessibilityNodeInfo;)D

    move-result-wide v11

    .line 176
    invoke-direct {v7, v4, v5, v11, v12}, Lbr/com/corridacerta/Rota77Acceptor;->eligible(JD)Z

    move-result v6

    if-nez v6, :cond_15

    .line 177
    const-wide/16 v16, 0x0

    cmp-long v3, v4, v16

    if-ltz v3, :cond_14

    invoke-static {v11, v12}, Ljava/lang/Double;->isNaN(D)Z

    move-result v3

    if-nez v3, :cond_14

    move v3, v9

    goto :goto_4

    :cond_14
    move v3, v8

    :goto_4
    or-int/2addr v1, v3

    .line 178
    iget-object v3, v7, Lbr/com/corridacerta/Rota77Acceptor;->ledger:Lbr/com/corridacerta/Rota77Ledger;

    iget-object v6, v7, Lbr/com/corridacerta/Rota77Acceptor;->offerId:Ljava/lang/String;

    invoke-direct {v7, v4, v5, v11, v12}, Lbr/com/corridacerta/Rota77Acceptor;->manualReason(JD)Ljava/lang/String;

    move-result-object v13

    invoke-virtual {v3, v6, v13}, Lbr/com/corridacerta/Rota77Ledger;->manual(Ljava/lang/String;Ljava/lang/String;)V

    .line 179
    new-instance v3, Ljava/lang/StringBuilder;

    const-string v6, "Manual \u2022 "

    invoke-direct {v3, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-direct {v7, v4, v5, v11, v12}, Lbr/com/corridacerta/Rota77Acceptor;->manualReason(JD)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v3

    iput-object v3, v7, Lbr/com/corridacerta/Rota77Acceptor;->lastMessage:Ljava/lang/String;

    .line 180
    goto :goto_3

    .line 182
    :cond_15
    nop

    .line 183
    invoke-direct {v7, v3}, Lbr/com/corridacerta/Rota77Acceptor;->click(Landroid/view/accessibility/AccessibilityNodeInfo;)Z

    move-result v2

    if-eqz v2, :cond_17

    invoke-direct {v7, v10, v14}, Lbr/com/corridacerta/Rota77Acceptor;->sent(Ljava/lang/String;Ljava/lang/String;)V

    move v0, v8

    .line 185
    :goto_5
    invoke-static {v1, v8, v0}, Lbr/com/corridacerta/Rota77Policy;->needsImageFallback(ZZZ)Z

    move-result v0

    if-eqz v0, :cond_16

    invoke-virtual {v15}, Landroid/view/accessibility/AccessibilityNodeInfo;->getWindowId()I

    move-result v0

    invoke-direct {v7, v0}, Lbr/com/corridacerta/Rota77Acceptor;->screenshot(I)V
    :try_end_7
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_0
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 204
    :cond_16
    iput-boolean v9, v7, Lbr/com/corridacerta/Rota77Acceptor;->scanning:Z

    .line 187
    return-void

    .line 183
    :cond_17
    move v2, v8

    goto :goto_3

    .line 204
    :cond_18
    :goto_6
    iput-boolean v9, v7, Lbr/com/corridacerta/Rota77Acceptor;->scanning:Z

    .line 171
    return-void

    .line 204
    :catchall_0
    move-exception v0

    goto :goto_8

    .line 202
    :catch_0
    move-exception v0

    .line 203
    :try_start_8
    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "Rota77: "

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    move-result-object v0

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    iput-object v0, v7, Lbr/com/corridacerta/Rota77Acceptor;->lastMessage:Ljava/lang/String;
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 204
    :cond_19
    :goto_7
    iput-boolean v9, v7, Lbr/com/corridacerta/Rota77Acceptor;->scanning:Z

    .line 205
    return-void

    .line 204
    :goto_8
    iput-boolean v9, v7, Lbr/com/corridacerta/Rota77Acceptor;->scanning:Z

    throw v0

    .line 138
    :cond_1a
    :goto_9
    return-void
.end method

.method private static visibleRoot(Lbr/com/corridacerta/CopilotService;)Landroid/view/accessibility/AccessibilityNodeInfo;
    .locals 7

    .line 117
    invoke-virtual {p0}, Lbr/com/corridacerta/CopilotService;->getRootInActiveWindow()Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v0

    .line 118
    invoke-virtual {p0}, Lbr/com/corridacerta/CopilotService;->getWindows()Ljava/util/List;

    move-result-object v1

    .line 119
    nop

    .line 120
    const/4 v2, 0x0

    if-eqz v1, :cond_7

    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :cond_0
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-nez v3, :cond_1

    goto/16 :goto_1

    :cond_1
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Landroid/view/accessibility/AccessibilityWindowInfo;

    .line 121
    invoke-virtual {v3}, Landroid/view/accessibility/AccessibilityWindowInfo;->getRoot()Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v4

    if-nez v4, :cond_2

    goto :goto_0

    .line 124
    :cond_2
    invoke-virtual {v3}, Landroid/view/accessibility/AccessibilityWindowInfo;->getType()I

    move-result v5

    const/4 v6, 0x4

    if-ne v5, v6, :cond_3

    invoke-virtual {v4}, Landroid/view/accessibility/AccessibilityNodeInfo;->getPackageName()Ljava/lang/CharSequence;

    move-result-object v5

    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {p0}, Lbr/com/corridacerta/CopilotService;->getPackageName()Ljava/lang/String;

    move-result-object v6

    invoke-virtual {v5, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v5

    if-eqz v5, :cond_3

    goto :goto_0

    .line 125
    :cond_3
    invoke-virtual {v4}, Landroid/view/accessibility/AccessibilityNodeInfo;->getPackageName()Ljava/lang/CharSequence;

    move-result-object v4

    invoke-static {p0, v4}, Lbr/com/corridacerta/Store;->platformFor(Landroid/content/Context;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object v4

    const-string v5, "rota77"

    invoke-virtual {v5, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v4

    .line 126
    invoke-virtual {v3}, Landroid/view/accessibility/AccessibilityWindowInfo;->getType()I

    move-result v5

    const/4 v6, 0x1

    if-eq v5, v6, :cond_4

    if-nez v4, :cond_4

    invoke-virtual {v3}, Landroid/view/accessibility/AccessibilityWindowInfo;->isActive()Z

    move-result v4

    if-nez v4, :cond_4

    invoke-virtual {v3}, Landroid/view/accessibility/AccessibilityWindowInfo;->isFocused()Z

    move-result v4

    if-nez v4, :cond_4

    goto :goto_0

    .line 127
    :cond_4
    new-instance v4, Landroid/graphics/Rect;

    invoke-direct {v4}, Landroid/graphics/Rect;-><init>()V

    invoke-virtual {v3, v4}, Landroid/view/accessibility/AccessibilityWindowInfo;->getBoundsInScreen(Landroid/graphics/Rect;)V

    invoke-virtual {v4}, Landroid/graphics/Rect;->isEmpty()Z

    move-result v4

    if-eqz v4, :cond_5

    goto :goto_0

    .line 128
    :cond_5
    if-eqz v2, :cond_6

    invoke-virtual {v3}, Landroid/view/accessibility/AccessibilityWindowInfo;->getLayer()I

    move-result v4

    invoke-virtual {v2}, Landroid/view/accessibility/AccessibilityWindowInfo;->getLayer()I

    move-result v5

    if-le v4, v5, :cond_0

    :cond_6
    move-object v2, v3

    goto :goto_0

    .line 130
    :cond_7
    :goto_1
    if-nez v2, :cond_8

    goto :goto_2

    :cond_8
    invoke-virtual {v2}, Landroid/view/accessibility/AccessibilityWindowInfo;->getRoot()Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v0

    :goto_2
    return-object v0
.end method


# virtual methods
.method public run()V
    .locals 3

    .line 92
    iget-boolean v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->stopped:Z

    if-eqz v0, :cond_0

    return-void

    .line 93
    :cond_0
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->service:Lbr/com/corridacerta/CopilotService;

    invoke-direct {p0}, Lbr/com/corridacerta/Rota77Acceptor;->tick()V

    .line 94
    iget-boolean v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->stopped:Z

    if-nez v0, :cond_1

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor;->handler:Landroid/os/Handler;

    const-wide/16 v1, 0xc8

    invoke-virtual {v0, p0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 95
    :cond_1
    return-void
.end method

.method public static negotiationRoot(Lbr/com/corridacerta/CopilotService;)Landroid/view/accessibility/AccessibilityNodeInfo;
    .locals 1
    invoke-static {p0}, Lbr/com/corridacerta/Rota77Acceptor;->visibleRoot(Lbr/com/corridacerta/CopilotService;)Landroid/view/accessibility/AccessibilityNodeInfo;
    move-result-object v0
    return-object v0
.end method

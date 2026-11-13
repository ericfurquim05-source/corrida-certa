.class Lbr/com/corridacerta/CopilotService$3;
.super Ljava/lang/Object;
.source "CopilotService.java"

# interfaces
.implements Landroid/accessibilityservice/AccessibilityService$TakeScreenshotCallback;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lbr/com/corridacerta/CopilotService;->maybeOcr(Ljava/lang/String;Z)V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Lbr/com/corridacerta/CopilotService;

.field final synthetic val$platform:Ljava/lang/String;


# direct methods
.method public static synthetic $r8$lambda$S8oIu8kzT7WqCLV2TJrpOJrlVs0(Lbr/com/corridacerta/CopilotService$3;Ljava/lang/String;Lcom/google/mlkit/vision/text/Text;)V
    .locals 0

    invoke-direct {p0, p1, p2}, Lbr/com/corridacerta/CopilotService$3;->lambda$onSuccess$0(Ljava/lang/String;Lcom/google/mlkit/vision/text/Text;)V

    return-void
.end method

.method public static synthetic $r8$lambda$wzfe9GbTidSP8t2zunhg91u4njk(Lbr/com/corridacerta/CopilotService$3;Ljava/lang/Exception;)V
    .locals 0

    invoke-direct {p0, p1}, Lbr/com/corridacerta/CopilotService$3;->lambda$onSuccess$1(Ljava/lang/Exception;)V

    return-void
.end method

.method constructor <init>(Lbr/com/corridacerta/CopilotService;Ljava/lang/String;)V
    .locals 0
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()V"
        }
    .end annotation

    .line 372
    iput-object p1, p0, Lbr/com/corridacerta/CopilotService$3;->this$0:Lbr/com/corridacerta/CopilotService;

    iput-object p2, p0, Lbr/com/corridacerta/CopilotService$3;->val$platform:Ljava/lang/String;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method private synthetic lambda$onSuccess$0(Ljava/lang/String;Lcom/google/mlkit/vision/text/Text;)V
    .locals 4

    .line 401
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService$3;->this$0:Lbr/com/corridacerta/CopilotService;

    const/4 v1, 0x0

    invoke-static {v0, v1}, Lbr/com/corridacerta/CopilotService;->-$$Nest$fputocrBusy(Lbr/com/corridacerta/CopilotService;Z)V

    invoke-static {v0, p1}, Lbr/com/corridacerta/Rota77Acceptor;->ocrAllowed(Lbr/com/corridacerta/CopilotService;Ljava/lang/String;)Z
    move-result v1
    if-nez v1, :ocr_result_current
    return-void
    :ocr_result_current
    .line 402
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 403
    invoke-virtual {p2}, Lcom/google/mlkit/vision/text/Text;->getTextBlocks()Ljava/util/List;

    move-result-object p2

    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p2

    :cond_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-eqz v1, :cond_2

    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Lcom/google/mlkit/vision/text/Text$TextBlock;

    .line 404
    invoke-virtual {v1}, Lcom/google/mlkit/vision/text/Text$TextBlock;->getLines()Ljava/util/List;

    move-result-object v1

    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_0

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lcom/google/mlkit/vision/text/Text$Line;

    .line 405
    invoke-virtual {v2}, Lcom/google/mlkit/vision/text/Text$Line;->getText()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v2

    .line 406
    const-string v3, "(?i)R\\$?S?"

    invoke-virtual {v2, v3}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result v3

    if-eqz v3, :cond_1

    goto :goto_0

    .line 407
    :cond_1
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_0

    .line 410
    :cond_2
    const-string p2, "\n"

    invoke-static {p2, v0}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object p2

    sput-object p2, Lbr/com/corridacerta/CopilotService;->lastOcrText:Ljava/lang/String;

    .line 411
    invoke-static {p1, v0}, Lbr/com/corridacerta/core/OfferParser;->parse(Ljava/lang/String;Ljava/util/List;)Lbr/com/corridacerta/core/Offer;

    move-result-object p2

    if-eqz p2, :cond_3

    .line 412
    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "["

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v0, " \u00b7 imagem]\n"

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    sget-object v0, Lbr/com/corridacerta/CopilotService;->lastOcrText:Ljava/lang/String;

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    sput-object p1, Lbr/com/corridacerta/CopilotService;->lastOfferRaw:Ljava/lang/String;

    :cond_3
    if-eqz p2, :cond_4

    .line 413
    iget-object p1, p0, Lbr/com/corridacerta/CopilotService$3;->this$0:Lbr/com/corridacerta/CopilotService;

    invoke-static {p1}, Lbr/com/corridacerta/CopilotService;->-$$Nest$fgetoverlay(Lbr/com/corridacerta/CopilotService;)Lbr/com/corridacerta/Overlay;

    move-result-object p1

    invoke-virtual {p1}, Lbr/com/corridacerta/Overlay;->isShowing()Z

    move-result p1

    if-nez p1, :cond_4

    .line 414
    sget-wide v0, Lbr/com/corridacerta/CopilotService;->ocrOffers:J

    const-wide/16 v2, 0x1

    add-long/2addr v0, v2

    sput-wide v0, Lbr/com/corridacerta/CopilotService;->ocrOffers:J

    .line 415
    iget-object p1, p0, Lbr/com/corridacerta/CopilotService$3;->this$0:Lbr/com/corridacerta/CopilotService;

    const/4 v0, 0x1

    invoke-static {p1, p2, v0}, Lbr/com/corridacerta/CopilotService;->-$$Nest$monOffer(Lbr/com/corridacerta/CopilotService;Lbr/com/corridacerta/core/Offer;Z)V

    :cond_4
    return-void
.end method

.method private synthetic lambda$onSuccess$1(Ljava/lang/Exception;)V
    .locals 2

    .line 419
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService$3;->this$0:Lbr/com/corridacerta/CopilotService;

    const/4 v1, 0x0

    invoke-static {v0, v1}, Lbr/com/corridacerta/CopilotService;->-$$Nest$fputocrBusy(Lbr/com/corridacerta/CopilotService;Z)V

    .line 420
    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "OCR: "

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p1}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    sput-object p1, Lbr/com/corridacerta/CopilotService;->lastOcrError:Ljava/lang/String;

    return-void
.end method


# virtual methods
.method public onFailure(I)V
    .locals 2

    .line 426
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService$3;->this$0:Lbr/com/corridacerta/CopilotService;

    const/4 v1, 0x0

    invoke-static {v0, v1}, Lbr/com/corridacerta/CopilotService;->-$$Nest$fputocrBusy(Lbr/com/corridacerta/CopilotService;Z)V

    .line 427
    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "captura de tela falhou (c\u00f3digo "

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v0, ")"

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    sput-object p1, Lbr/com/corridacerta/CopilotService;->lastOcrError:Ljava/lang/String;

    return-void
.end method

.method public onSuccess(Landroid/accessibilityservice/AccessibilityService$ScreenshotResult;)V
    .locals 9

    const/4 v0, 0x0

    const/4 v1, 0x0

    .line 377
    :try_start_0
    invoke-virtual {p1}, Landroid/accessibilityservice/AccessibilityService$ScreenshotResult;->getHardwareBuffer()Landroid/hardware/HardwareBuffer;

    move-result-object v2

    .line 378
    invoke-virtual {p1}, Landroid/accessibilityservice/AccessibilityService$ScreenshotResult;->getColorSpace()Landroid/graphics/ColorSpace;

    move-result-object p1

    invoke-static {v2, p1}, Landroid/graphics/Bitmap;->wrapHardwareBuffer(Landroid/hardware/HardwareBuffer;Landroid/graphics/ColorSpace;)Landroid/graphics/Bitmap;

    move-result-object p1

    if-eqz p1, :cond_1

    .line 381
    invoke-virtual {p1}, Landroid/graphics/Bitmap;->getWidth()I

    move-result v3

    invoke-virtual {p1}, Landroid/graphics/Bitmap;->getHeight()I

    move-result v4

    int-to-double v5, v4

    const-wide v7, 0x3fd6666666666666L    # 0.35

    mul-double/2addr v5, v7

    double-to-int v5, v5

    .line 383
    sget-object v6, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    invoke-virtual {p1, v6, v0}, Landroid/graphics/Bitmap;->copy(Landroid/graphics/Bitmap$Config;Z)Landroid/graphics/Bitmap;

    move-result-object p1

    sub-int/2addr v4, v5

    .line 384
    invoke-static {p1, v0, v5, v3, v4}, Landroid/graphics/Bitmap;->createBitmap(Landroid/graphics/Bitmap;IIII)Landroid/graphics/Bitmap;

    move-result-object p1

    const/16 v5, 0x438

    if-le v3, v5, :cond_0

    const/high16 v6, 0x44870000    # 1080.0f

    int-to-float v3, v3

    div-float/2addr v6, v3

    int-to-float v3, v4

    mul-float/2addr v3, v6

    .line 387
    invoke-static {v3}, Ljava/lang/Math;->round(F)I

    move-result v3

    const/4 v4, 0x1

    invoke-static {p1, v5, v3, v4}, Landroid/graphics/Bitmap;->createScaledBitmap(Landroid/graphics/Bitmap;IIZ)Landroid/graphics/Bitmap;

    move-result-object p1

    :cond_0
    move-object v1, p1

    .line 391
    :cond_1
    invoke-virtual {v2}, Landroid/hardware/HardwareBuffer;->close()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception p1

    .line 393
    new-instance v2, Ljava/lang/StringBuilder;

    const-string v3, "imagem: "

    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    sput-object p1, Lbr/com/corridacerta/CopilotService;->lastOcrError:Ljava/lang/String;

    :goto_0
    if-nez v1, :cond_2

    .line 396
    iget-object p1, p0, Lbr/com/corridacerta/CopilotService$3;->this$0:Lbr/com/corridacerta/CopilotService;

    invoke-static {p1, v0}, Lbr/com/corridacerta/CopilotService;->-$$Nest$fputocrBusy(Lbr/com/corridacerta/CopilotService;Z)V

    return-void

    .line 399
    :cond_2
    iget-object p1, p0, Lbr/com/corridacerta/CopilotService$3;->this$0:Lbr/com/corridacerta/CopilotService;

    invoke-static {p1}, Lbr/com/corridacerta/CopilotService;->-$$Nest$fgetrecognizer(Lbr/com/corridacerta/CopilotService;)Lcom/google/mlkit/vision/text/TextRecognizer;

    move-result-object p1

    invoke-static {v1, v0}, Lcom/google/mlkit/vision/common/InputImage;->fromBitmap(Landroid/graphics/Bitmap;I)Lcom/google/mlkit/vision/common/InputImage;

    move-result-object v0

    invoke-interface {p1, v0}, Lcom/google/mlkit/vision/text/TextRecognizer;->process(Lcom/google/mlkit/vision/common/InputImage;)Lcom/google/android/gms/tasks/Task;

    move-result-object p1

    iget-object v0, p0, Lbr/com/corridacerta/CopilotService$3;->val$platform:Ljava/lang/String;

    new-instance v1, Lbr/com/corridacerta/CopilotService$3$$ExternalSyntheticLambda0;

    invoke-direct {v1, p0, v0}, Lbr/com/corridacerta/CopilotService$3$$ExternalSyntheticLambda0;-><init>(Lbr/com/corridacerta/CopilotService$3;Ljava/lang/String;)V

    .line 400
    invoke-virtual {p1, v1}, Lcom/google/android/gms/tasks/Task;->addOnSuccessListener(Lcom/google/android/gms/tasks/OnSuccessListener;)Lcom/google/android/gms/tasks/Task;

    move-result-object p1

    new-instance v0, Lbr/com/corridacerta/CopilotService$3$$ExternalSyntheticLambda1;

    invoke-direct {v0, p0}, Lbr/com/corridacerta/CopilotService$3$$ExternalSyntheticLambda1;-><init>(Lbr/com/corridacerta/CopilotService$3;)V

    .line 418
    invoke-virtual {p1, v0}, Lcom/google/android/gms/tasks/Task;->addOnFailureListener(Lcom/google/android/gms/tasks/OnFailureListener;)Lcom/google/android/gms/tasks/Task;

    return-void
.end method

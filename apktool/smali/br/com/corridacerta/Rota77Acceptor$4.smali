.class Lbr/com/corridacerta/Rota77Acceptor$4;
.super Ljava/lang/Object;
.source "Rota77Acceptor.java"

# interfaces
.implements Landroid/accessibilityservice/AccessibilityService$TakeScreenshotCallback;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lbr/com/corridacerta/Rota77Acceptor;->screenshot(I)V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Lbr/com/corridacerta/Rota77Acceptor;

.field private final synthetic val$actualWindow:I

.field private final synthetic val$captureAt:J

.field private final synthetic val$masks:Ljava/util/List;

.field private final synthetic val$recognizer:Lcom/google/mlkit/vision/text/TextRecognizer;


# direct methods
.method constructor <init>(Lbr/com/corridacerta/Rota77Acceptor;Lcom/google/mlkit/vision/text/TextRecognizer;IJLjava/util/List;)V
    .locals 0

    .line 338
    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor$4;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    iput-object p2, p0, Lbr/com/corridacerta/Rota77Acceptor$4;->val$recognizer:Lcom/google/mlkit/vision/text/TextRecognizer;

    iput p3, p0, Lbr/com/corridacerta/Rota77Acceptor$4;->val$actualWindow:I

    iput-wide p4, p0, Lbr/com/corridacerta/Rota77Acceptor$4;->val$captureAt:J

    iput-object p6, p0, Lbr/com/corridacerta/Rota77Acceptor$4;->val$masks:Ljava/util/List;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method static synthetic access$0(Lbr/com/corridacerta/Rota77Acceptor$4;)Lbr/com/corridacerta/Rota77Acceptor;
    .locals 0

    .line 338
    iget-object p0, p0, Lbr/com/corridacerta/Rota77Acceptor$4;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    return-object p0
.end method


# virtual methods
.method public onFailure(I)V
    .locals 3

    .line 339
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor$4;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    const/4 v1, 0x0

    invoke-static {v0, v1}, Lbr/com/corridacerta/Rota77Acceptor;->access$4(Lbr/com/corridacerta/Rota77Acceptor;Z)V

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor$4;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    invoke-static {v0}, Lbr/com/corridacerta/Rota77Acceptor;->access$5(Lbr/com/corridacerta/Rota77Acceptor;)I

    move-result v1

    add-int/lit8 v1, v1, 0x1

    invoke-static {v0, v1}, Lbr/com/corridacerta/Rota77Acceptor;->access$6(Lbr/com/corridacerta/Rota77Acceptor;I)V

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor$4;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    invoke-static {v0, p1}, Lbr/com/corridacerta/Rota77Acceptor;->access$7(Lbr/com/corridacerta/Rota77Acceptor;I)V

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor$4;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    invoke-static {v0}, Lbr/com/corridacerta/Rota77Acceptor;->access$8(Lbr/com/corridacerta/Rota77Acceptor;)Lbr/com/corridacerta/Rota77Policy$CaptureGate;

    move-result-object v0

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v1

    invoke-virtual {v0, p1, v1, v2}, Lbr/com/corridacerta/Rota77Policy$CaptureGate;->failed(IJ)V

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor$4;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    const/4 v1, 0x3

    if-ne p1, v1, :cond_0

    const-string p1, "Leitura visual aguardando intervalo do Android; leitura direta ativa"

    goto :goto_0

    :cond_0
    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "Captura visual indispon\u00edvel ("

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v1, "); leitura direta ativa"

    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    :goto_0
    invoke-static {v0, p1}, Lbr/com/corridacerta/Rota77Acceptor;->access$9(Lbr/com/corridacerta/Rota77Acceptor;Ljava/lang/String;)V

    return-void
.end method

.method public onSuccess(Landroid/accessibilityservice/AccessibilityService$ScreenshotResult;)V
    .locals 17

    .line 341
    move-object/from16 v10, p0

    iget-object v0, v10, Lbr/com/corridacerta/Rota77Acceptor$4;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    invoke-static {v0}, Lbr/com/corridacerta/Rota77Acceptor;->access$8(Lbr/com/corridacerta/Rota77Acceptor;)Lbr/com/corridacerta/Rota77Policy$CaptureGate;

    move-result-object v0

    invoke-virtual {v0}, Lbr/com/corridacerta/Rota77Policy$CaptureGate;->succeeded()V

    iget-object v0, v10, Lbr/com/corridacerta/Rota77Acceptor$4;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v1

    invoke-static {v0, v1, v2}, Lbr/com/corridacerta/Rota77Acceptor;->access$10(Lbr/com/corridacerta/Rota77Acceptor;J)V

    .line 342
    nop

    .line 343
    invoke-virtual/range {p1 .. p1}, Landroid/accessibilityservice/AccessibilityService$ScreenshotResult;->getHardwareBuffer()Landroid/hardware/HardwareBuffer;

    move-result-object v11

    .line 345
    const/4 v12, 0x0

    const/4 v1, 0x0

    :try_start_0
    invoke-virtual/range {p1 .. p1}, Landroid/accessibilityservice/AccessibilityService$ScreenshotResult;->getColorSpace()Landroid/graphics/ColorSpace;

    move-result-object v0

    invoke-static {v11, v0}, Landroid/graphics/Bitmap;->wrapHardwareBuffer(Landroid/hardware/HardwareBuffer;Landroid/graphics/ColorSpace;)Landroid/graphics/Bitmap;

    move-result-object v13
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_2
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 346
    if-nez v13, :cond_1

    :try_start_1
    iget-object v0, v10, Lbr/com/corridacerta/Rota77Acceptor$4;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    invoke-static {v0, v12}, Lbr/com/corridacerta/Rota77Acceptor;->access$4(Lbr/com/corridacerta/Rota77Acceptor;Z)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 368
    if-eqz v13, :cond_0

    invoke-virtual {v13}, Landroid/graphics/Bitmap;->recycle()V

    :cond_0
    invoke-virtual {v11}, Landroid/hardware/HardwareBuffer;->close()V

    .line 346
    return-void

    .line 347
    :cond_1
    :try_start_2
    invoke-virtual {v13}, Landroid/graphics/Bitmap;->getWidth()I

    move-result v0

    invoke-virtual {v13}, Landroid/graphics/Bitmap;->getHeight()I

    move-result v2

    .line 348
    sget-object v3, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    invoke-virtual {v13, v3, v12}, Landroid/graphics/Bitmap;->copy(Landroid/graphics/Bitmap$Config;Z)Landroid/graphics/Bitmap;

    move-result-object v1

    .line 349
    if-nez v1, :cond_3

    iget-object v0, v10, Lbr/com/corridacerta/Rota77Acceptor$4;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    invoke-static {v0, v12}, Lbr/com/corridacerta/Rota77Acceptor;->access$4(Lbr/com/corridacerta/Rota77Acceptor;Z)V
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 368
    if-eqz v13, :cond_2

    invoke-virtual {v13}, Landroid/graphics/Bitmap;->recycle()V

    :cond_2
    invoke-virtual {v11}, Landroid/hardware/HardwareBuffer;->close()V

    .line 349
    return-void

    .line 350
    :cond_3
    :try_start_3
    invoke-virtual {v1}, Landroid/graphics/Bitmap;->getWidth()I

    move-result v3

    const/16 v4, 0x438

    if-le v3, v4, :cond_5

    .line 351
    int-to-float v3, v2

    const/high16 v5, 0x44870000    # 1080.0f

    mul-float/2addr v3, v5

    int-to-float v5, v0

    div-float/2addr v3, v5

    invoke-static {v3}, Ljava/lang/Math;->round(F)I

    move-result v3

    const/4 v5, 0x1

    invoke-static {v1, v4, v3, v5}, Landroid/graphics/Bitmap;->createScaledBitmap(Landroid/graphics/Bitmap;IIZ)Landroid/graphics/Bitmap;

    move-result-object v3

    .line 352
    if-eq v3, v1, :cond_4

    invoke-virtual {v1}, Landroid/graphics/Bitmap;->recycle()V
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    :cond_4
    move-object v14, v3

    goto :goto_0

    .line 350
    :cond_5
    move-object v14, v1

    .line 354
    :goto_0
    nop

    .line 355
    int-to-float v0, v0

    :try_start_4
    invoke-virtual {v14}, Landroid/graphics/Bitmap;->getWidth()I

    move-result v1

    int-to-float v1, v1

    div-float v4, v0, v1

    int-to-float v0, v2

    invoke-virtual {v14}, Landroid/graphics/Bitmap;->getHeight()I

    move-result v1

    int-to-float v1, v1

    div-float v5, v0, v1

    .line 356
    iget-object v0, v10, Lbr/com/corridacerta/Rota77Acceptor$4;->val$recognizer:Lcom/google/mlkit/vision/text/TextRecognizer;

    invoke-static {v14, v12}, Lcom/google/mlkit/vision/common/InputImage;->fromBitmap(Landroid/graphics/Bitmap;I)Lcom/google/mlkit/vision/common/InputImage;

    move-result-object v1

    invoke-interface {v0, v1}, Lcom/google/mlkit/vision/text/TextRecognizer;->process(Lcom/google/mlkit/vision/common/InputImage;)Lcom/google/android/gms/tasks/Task;

    move-result-object v0

    .line 357
    iget-object v1, v10, Lbr/com/corridacerta/Rota77Acceptor$4;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    invoke-static {v1}, Lbr/com/corridacerta/Rota77Acceptor;->access$11(Lbr/com/corridacerta/Rota77Acceptor;)Lbr/com/corridacerta/CopilotService;

    move-result-object v1

    invoke-virtual {v1}, Lbr/com/corridacerta/CopilotService;->getMainExecutor()Ljava/util/concurrent/Executor;

    move-result-object v15

    new-instance v9, Lbr/com/corridacerta/Rota77Acceptor$4$1;

    iget v6, v10, Lbr/com/corridacerta/Rota77Acceptor$4;->val$actualWindow:I

    iget-wide v7, v10, Lbr/com/corridacerta/Rota77Acceptor$4;->val$captureAt:J

    iget-object v3, v10, Lbr/com/corridacerta/Rota77Acceptor$4;->val$masks:Ljava/util/List;

    move-object v1, v9

    move-object/from16 v2, p0

    move-object/from16 v16, v3

    move-object v3, v14

    move-object v12, v9

    move-object/from16 v9, v16

    invoke-direct/range {v1 .. v9}, Lbr/com/corridacerta/Rota77Acceptor$4$1;-><init>(Lbr/com/corridacerta/Rota77Acceptor$4;Landroid/graphics/Bitmap;FFIJLjava/util/List;)V

    invoke-virtual {v0, v15, v12}, Lcom/google/android/gms/tasks/Task;->addOnSuccessListener(Ljava/util/concurrent/Executor;Lcom/google/android/gms/tasks/OnSuccessListener;)Lcom/google/android/gms/tasks/Task;

    move-result-object v0

    .line 363
    iget-object v1, v10, Lbr/com/corridacerta/Rota77Acceptor$4;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    invoke-static {v1}, Lbr/com/corridacerta/Rota77Acceptor;->access$11(Lbr/com/corridacerta/Rota77Acceptor;)Lbr/com/corridacerta/CopilotService;

    move-result-object v1

    invoke-virtual {v1}, Lbr/com/corridacerta/CopilotService;->getMainExecutor()Ljava/util/concurrent/Executor;

    move-result-object v1

    new-instance v2, Lbr/com/corridacerta/Rota77Acceptor$4$2;

    invoke-direct {v2, v10, v14}, Lbr/com/corridacerta/Rota77Acceptor$4$2;-><init>(Lbr/com/corridacerta/Rota77Acceptor$4;Landroid/graphics/Bitmap;)V

    invoke-virtual {v0, v1, v2}, Lcom/google/android/gms/tasks/Task;->addOnFailureListener(Ljava/util/concurrent/Executor;Lcom/google/android/gms/tasks/OnFailureListener;)Lcom/google/android/gms/tasks/Task;
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 366
    nop

    .line 367
    nop

    .line 368
    if-eqz v13, :cond_7

    goto :goto_2

    .line 367
    :catch_0
    move-exception v0

    move-object v1, v14

    goto :goto_1

    :catch_1
    move-exception v0

    goto :goto_1

    .line 368
    :catchall_0
    move-exception v0

    goto :goto_3

    .line 367
    :catch_2
    move-exception v0

    move-object v13, v1

    :goto_1
    :try_start_5
    iget-object v2, v10, Lbr/com/corridacerta/Rota77Acceptor$4;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    const/4 v3, 0x0

    invoke-static {v2, v3}, Lbr/com/corridacerta/Rota77Acceptor;->access$4(Lbr/com/corridacerta/Rota77Acceptor;Z)V

    if-eqz v1, :cond_6

    invoke-virtual {v1}, Landroid/graphics/Bitmap;->recycle()V

    :cond_6
    iget-object v1, v10, Lbr/com/corridacerta/Rota77Acceptor$4;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    invoke-static {v1, v0}, Lbr/com/corridacerta/Rota77Acceptor;->access$13(Lbr/com/corridacerta/Rota77Acceptor;Ljava/lang/Exception;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 368
    if-eqz v13, :cond_7

    :goto_2
    invoke-virtual {v13}, Landroid/graphics/Bitmap;->recycle()V

    :cond_7
    invoke-virtual {v11}, Landroid/hardware/HardwareBuffer;->close()V

    .line 369
    return-void

    .line 368
    :catchall_1
    move-exception v0

    move-object v1, v13

    :goto_3
    if-eqz v1, :cond_8

    invoke-virtual {v1}, Landroid/graphics/Bitmap;->recycle()V

    :cond_8
    invoke-virtual {v11}, Landroid/hardware/HardwareBuffer;->close()V

    throw v0
.end method

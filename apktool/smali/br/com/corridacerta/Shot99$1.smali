.class Lbr/com/corridacerta/Shot99$1;
.super Ljava/lang/Object;
.source "Shot99.java"

# interfaces
.implements Landroid/accessibilityservice/AccessibilityService$TakeScreenshotCallback;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lbr/com/corridacerta/Shot99;->request(Lbr/com/corridacerta/CopilotService;ILjava/lang/String;Ljava/util/List;J)V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field private final synthetic val$now:J

.field private final synthetic val$period:Ljava/lang/String;

.field private final synthetic val$service:Lbr/com/corridacerta/CopilotService;

.field private final synthetic val$window:I


# direct methods
.method constructor <init>(Lbr/com/corridacerta/CopilotService;IJLjava/lang/String;)V
    .locals 0

    .line 9
    iput-object p1, p0, Lbr/com/corridacerta/Shot99$1;->val$service:Lbr/com/corridacerta/CopilotService;

    iput p2, p0, Lbr/com/corridacerta/Shot99$1;->val$window:I

    iput-wide p3, p0, Lbr/com/corridacerta/Shot99$1;->val$now:J

    iput-object p5, p0, Lbr/com/corridacerta/Shot99$1;->val$period:Ljava/lang/String;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method static synthetic lambda$0(Landroid/graphics/Bitmap;JLbr/com/corridacerta/CopilotService;ILjava/lang/String;Lcom/google/mlkit/vision/text/Text;)V
    .locals 5

    .line 12
    const/4 v0, 0x0

    :try_start_0
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v1

    sub-long/2addr v1, p1

    const-wide/16 v3, 0xfa0

    cmp-long v1, v1, v3

    if-gtz v1, :cond_2

    invoke-static {p3, p4}, Lbr/com/corridacerta/Shot99;->access$1(Lbr/com/corridacerta/CopilotService;I)Z

    move-result p4

    if-eqz p4, :cond_2

    new-instance p4, Ljava/util/ArrayList;

    invoke-direct {p4}, Ljava/util/ArrayList;-><init>()V

    invoke-virtual {p6}, Lcom/google/mlkit/vision/text/Text;->getTextBlocks()Ljava/util/List;

    move-result-object p6

    invoke-interface {p6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p6

    :goto_0
    invoke-interface {p6}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-nez v1, :cond_0

    invoke-static {p3, p4, p1, p2}, Lbr/com/corridacerta/TagPanel99;->read(Lbr/com/corridacerta/CopilotService;Ljava/util/List;J)V

    invoke-virtual {p3}, Lbr/com/corridacerta/CopilotService;->getFilesDir()Ljava/io/File;

    move-result-object p3

    invoke-static {p3, p4, p5, p1, p2}, Lbr/com/corridacerta/Receipt99Reader;->submit(Ljava/io/File;Ljava/util/List;Ljava/lang/String;J)V

    goto :goto_2

    :cond_0
    invoke-interface {p6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Lcom/google/mlkit/vision/text/Text$TextBlock;

    invoke-virtual {v1}, Lcom/google/mlkit/vision/text/Text$TextBlock;->getLines()Ljava/util/List;

    move-result-object v1

    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-nez v2, :cond_1

    goto :goto_0

    :cond_1
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lcom/google/mlkit/vision/text/Text$Line;

    invoke-virtual {v2}, Lcom/google/mlkit/vision/text/Text$Line;->getText()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {p4, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    goto :goto_1

    :cond_2
    :goto_2
    invoke-virtual {p0}, Landroid/graphics/Bitmap;->recycle()V

    invoke-static {v0}, Lbr/com/corridacerta/Shot99;->access$0(Z)V

    return-void

    :catchall_0
    move-exception p1

    invoke-virtual {p0}, Landroid/graphics/Bitmap;->recycle()V

    invoke-static {v0}, Lbr/com/corridacerta/Shot99;->access$0(Z)V

    throw p1
.end method

.method static synthetic lambda$1(Landroid/graphics/Bitmap;Ljava/lang/Exception;)V
    .locals 0

    .line 12
    invoke-virtual {p0}, Landroid/graphics/Bitmap;->recycle()V

    const/4 p0, 0x0

    invoke-static {p0}, Lbr/com/corridacerta/Shot99;->access$0(Z)V

    const-string p0, "99: erro na leitura da imagem"

    invoke-static {p0}, Lbr/com/corridacerta/Receipt99Reader;->failure(Ljava/lang/String;)V

    return-void
.end method


# virtual methods
.method public onFailure(I)V
    .locals 2

    .line 9
    const/4 v0, 0x0

    invoke-static {v0}, Lbr/com/corridacerta/Shot99;->access$0(Z)V

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "99: captura indispon\u00edvel ("

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v0, ")"

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Lbr/com/corridacerta/Receipt99Reader;->failure(Ljava/lang/String;)V

    return-void
.end method

.method public onSuccess(Landroid/accessibilityservice/AccessibilityService$ScreenshotResult;)V
    .locals 11

    .line 10
    const/4 v0, 0x0

    const/4 v1, 0x0

    :try_start_0
    iget-object v2, p0, Lbr/com/corridacerta/Shot99$1;->val$service:Lbr/com/corridacerta/CopilotService;

    iget v3, p0, Lbr/com/corridacerta/Shot99$1;->val$window:I

    invoke-static {v2, v3}, Lbr/com/corridacerta/Shot99;->access$1(Lbr/com/corridacerta/CopilotService;I)Z

    move-result v2

    if-nez v2, :cond_0

    invoke-virtual {p1}, Landroid/accessibilityservice/AccessibilityService$ScreenshotResult;->getHardwareBuffer()Landroid/hardware/HardwareBuffer;

    move-result-object p1

    invoke-virtual {p1}, Landroid/hardware/HardwareBuffer;->close()V

    invoke-static {v0}, Lbr/com/corridacerta/Shot99;->access$0(Z)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_2

    return-void

    :cond_0
    :try_start_1
    invoke-virtual {p1}, Landroid/accessibilityservice/AccessibilityService$ScreenshotResult;->getHardwareBuffer()Landroid/hardware/HardwareBuffer;

    move-result-object v2

    invoke-virtual {p1}, Landroid/accessibilityservice/AccessibilityService$ScreenshotResult;->getColorSpace()Landroid/graphics/ColorSpace;

    move-result-object v3

    invoke-static {v2, v3}, Landroid/graphics/Bitmap;->wrapHardwareBuffer(Landroid/hardware/HardwareBuffer;Landroid/graphics/ColorSpace;)Landroid/graphics/Bitmap;

    move-result-object v2

    if-eqz v2, :cond_1

    sget-object v3, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    invoke-virtual {v2, v3, v0}, Landroid/graphics/Bitmap;->copy(Landroid/graphics/Bitmap$Config;Z)Landroid/graphics/Bitmap;

    move-result-object v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    :try_start_2
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->recycle()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    move-object v2, v3

    goto :goto_0

    :catchall_0
    move-exception v1

    goto/16 :goto_1

    :cond_1
    move-object v2, v1

    :goto_0
    :try_start_3
    invoke-virtual {p1}, Landroid/accessibilityservice/AccessibilityService$ScreenshotResult;->getHardwareBuffer()Landroid/hardware/HardwareBuffer;

    move-result-object p1

    invoke-virtual {p1}, Landroid/hardware/HardwareBuffer;->close()V

    if-eqz v2, :cond_3

    .line 11
    invoke-static {}, Lbr/com/corridacerta/Shot99;->access$2()Lcom/google/mlkit/vision/text/TextRecognizer;

    move-result-object p1

    if-nez p1, :cond_2

    const-string p1, "com.google.mlkit.vision.text.latin.TextRecognizerOptions"

    invoke-static {p1}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    move-result-object p1

    const-string v3, "DEFAULT_OPTIONS"

    invoke-virtual {p1, v3}, Ljava/lang/Class;->getField(Ljava/lang/String;)Ljava/lang/reflect/Field;

    move-result-object p1

    invoke-virtual {p1, v1}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p1

    const-string v3, "com.google.mlkit.vision.text.TextRecognition"

    invoke-static {v3}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    move-result-object v3

    const-string v4, "getClient"

    const/4 v5, 0x1

    new-array v5, v5, [Ljava/lang/Class;

    const-string v6, "com.google.mlkit.vision.text.TextRecognizerOptionsInterface"

    invoke-static {v6}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    move-result-object v6

    aput-object v6, v5, v0

    invoke-virtual {v3, v4, v5}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    move-result-object v3

    filled-new-array {p1}, [Ljava/lang/Object;

    move-result-object p1

    invoke-virtual {v3, v1, p1}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Lcom/google/mlkit/vision/text/TextRecognizer;

    invoke-static {p1}, Lbr/com/corridacerta/Shot99;->access$3(Lcom/google/mlkit/vision/text/TextRecognizer;)V

    .line 12
    :cond_2
    invoke-static {}, Lbr/com/corridacerta/Shot99;->access$2()Lcom/google/mlkit/vision/text/TextRecognizer;

    move-result-object p1

    invoke-static {v2, v0}, Lcom/google/mlkit/vision/common/InputImage;->fromBitmap(Landroid/graphics/Bitmap;I)Lcom/google/mlkit/vision/common/InputImage;

    move-result-object v1

    invoke-interface {p1, v1}, Lcom/google/mlkit/vision/text/TextRecognizer;->process(Lcom/google/mlkit/vision/common/InputImage;)Lcom/google/android/gms/tasks/Task;

    move-result-object p1

    invoke-static {}, Lbr/com/corridacerta/Shot99;->access$4()Ljava/util/concurrent/ExecutorService;

    move-result-object v1

    iget-wide v5, p0, Lbr/com/corridacerta/Shot99$1;->val$now:J

    iget-object v7, p0, Lbr/com/corridacerta/Shot99$1;->val$service:Lbr/com/corridacerta/CopilotService;

    iget v8, p0, Lbr/com/corridacerta/Shot99$1;->val$window:I

    iget-object v9, p0, Lbr/com/corridacerta/Shot99$1;->val$period:Ljava/lang/String;

    new-instance v10, Lbr/com/corridacerta/Shot99$1$$ExternalSyntheticLambda0;

    move-object v3, v10

    move-object v4, v2

    invoke-direct/range {v3 .. v9}, Lbr/com/corridacerta/Shot99$1$$ExternalSyntheticLambda0;-><init>(Landroid/graphics/Bitmap;JLbr/com/corridacerta/CopilotService;ILjava/lang/String;)V

    invoke-virtual {p1, v1, v10}, Lcom/google/android/gms/tasks/Task;->addOnSuccessListener(Ljava/util/concurrent/Executor;Lcom/google/android/gms/tasks/OnSuccessListener;)Lcom/google/android/gms/tasks/Task;

    move-result-object p1

    invoke-static {}, Lbr/com/corridacerta/Shot99;->access$4()Ljava/util/concurrent/ExecutorService;

    move-result-object v1

    new-instance v3, Lbr/com/corridacerta/Shot99$1$$ExternalSyntheticLambda1;

    invoke-direct {v3, v2}, Lbr/com/corridacerta/Shot99$1$$ExternalSyntheticLambda1;-><init>(Landroid/graphics/Bitmap;)V

    invoke-virtual {p1, v1, v3}, Lcom/google/android/gms/tasks/Task;->addOnFailureListener(Ljava/util/concurrent/Executor;Lcom/google/android/gms/tasks/OnFailureListener;)Lcom/google/android/gms/tasks/Task;

    .line 13
    goto :goto_3

    .line 10
    :cond_3
    new-instance p1, Ljava/lang/IllegalStateException;

    const-string v1, "Imagem vazia"

    invoke-direct {p1, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw p1
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_0

    .line 13
    :catch_0
    move-exception p1

    move-object v1, v2

    goto :goto_2

    .line 10
    :catchall_1
    move-exception v2

    move-object v3, v1

    move-object v1, v2

    :goto_1
    :try_start_4
    invoke-virtual {p1}, Landroid/accessibilityservice/AccessibilityService$ScreenshotResult;->getHardwareBuffer()Landroid/hardware/HardwareBuffer;

    move-result-object p1

    invoke-virtual {p1}, Landroid/hardware/HardwareBuffer;->close()V

    throw v1
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_1

    .line 13
    :catch_1
    move-exception p1

    move-object v1, v3

    goto :goto_2

    :catch_2
    move-exception p1

    :goto_2
    if-eqz v1, :cond_4

    invoke-virtual {v1}, Landroid/graphics/Bitmap;->recycle()V

    :cond_4
    invoke-static {v0}, Lbr/com/corridacerta/Shot99;->access$0(Z)V

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "99: "

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {p1}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Lbr/com/corridacerta/Receipt99Reader;->failure(Ljava/lang/String;)V

    :goto_3
    return-void
.end method

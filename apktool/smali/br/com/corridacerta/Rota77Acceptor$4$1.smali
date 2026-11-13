.class Lbr/com/corridacerta/Rota77Acceptor$4$1;
.super Ljava/lang/Object;
.source "Rota77Acceptor.java"

# interfaces
.implements Lcom/google/android/gms/tasks/OnSuccessListener;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lbr/com/corridacerta/Rota77Acceptor$4;->onSuccess(Landroid/accessibilityservice/AccessibilityService$ScreenshotResult;)V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation

.annotation system Ldalvik/annotation/Signature;
    value = {
        "Ljava/lang/Object;",
        "Lcom/google/android/gms/tasks/OnSuccessListener<",
        "Lcom/google/mlkit/vision/text/Text;",
        ">;"
    }
.end annotation


# instance fields
.field final synthetic this$1:Lbr/com/corridacerta/Rota77Acceptor$4;

.field private final synthetic val$actualWindow:I

.field private final synthetic val$captureAt:J

.field private final synthetic val$input:Landroid/graphics/Bitmap;

.field private final synthetic val$masks:Ljava/util/List;

.field private final synthetic val$scaleX:F

.field private final synthetic val$scaleY:F


# direct methods
.method constructor <init>(Lbr/com/corridacerta/Rota77Acceptor$4;Landroid/graphics/Bitmap;FFIJLjava/util/List;)V
    .locals 0

    .line 357
    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor$4$1;->this$1:Lbr/com/corridacerta/Rota77Acceptor$4;

    iput-object p2, p0, Lbr/com/corridacerta/Rota77Acceptor$4$1;->val$input:Landroid/graphics/Bitmap;

    iput p3, p0, Lbr/com/corridacerta/Rota77Acceptor$4$1;->val$scaleX:F

    iput p4, p0, Lbr/com/corridacerta/Rota77Acceptor$4$1;->val$scaleY:F

    iput p5, p0, Lbr/com/corridacerta/Rota77Acceptor$4$1;->val$actualWindow:I

    iput-wide p6, p0, Lbr/com/corridacerta/Rota77Acceptor$4$1;->val$captureAt:J

    iput-object p8, p0, Lbr/com/corridacerta/Rota77Acceptor$4$1;->val$masks:Ljava/util/List;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public onSuccess(Lcom/google/mlkit/vision/text/Text;)V
    .locals 10

    .line 359
    const/4 v0, 0x0

    :try_start_0
    iget-object v1, p0, Lbr/com/corridacerta/Rota77Acceptor$4$1;->this$1:Lbr/com/corridacerta/Rota77Acceptor$4;

    invoke-static {v1}, Lbr/com/corridacerta/Rota77Acceptor$4;->access$0(Lbr/com/corridacerta/Rota77Acceptor$4;)Lbr/com/corridacerta/Rota77Acceptor;

    move-result-object v2

    iget v4, p0, Lbr/com/corridacerta/Rota77Acceptor$4$1;->val$scaleX:F

    iget v5, p0, Lbr/com/corridacerta/Rota77Acceptor$4$1;->val$scaleY:F

    iget v6, p0, Lbr/com/corridacerta/Rota77Acceptor$4$1;->val$actualWindow:I

    iget-wide v7, p0, Lbr/com/corridacerta/Rota77Acceptor$4$1;->val$captureAt:J

    iget-object v9, p0, Lbr/com/corridacerta/Rota77Acceptor$4$1;->val$masks:Ljava/util/List;

    move-object v3, p1

    invoke-static/range {v2 .. v9}, Lbr/com/corridacerta/Rota77Acceptor;->access$12(Lbr/com/corridacerta/Rota77Acceptor;Lcom/google/mlkit/vision/text/Text;FFIJLjava/util/List;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    goto :goto_0

    .line 361
    :catchall_0
    move-exception p1

    goto :goto_1

    .line 360
    :catch_0
    move-exception p1

    :try_start_1
    iget-object v1, p0, Lbr/com/corridacerta/Rota77Acceptor$4$1;->this$1:Lbr/com/corridacerta/Rota77Acceptor$4;

    invoke-static {v1}, Lbr/com/corridacerta/Rota77Acceptor$4;->access$0(Lbr/com/corridacerta/Rota77Acceptor$4;)Lbr/com/corridacerta/Rota77Acceptor;

    move-result-object v1

    invoke-static {v1, p1}, Lbr/com/corridacerta/Rota77Acceptor;->access$13(Lbr/com/corridacerta/Rota77Acceptor;Ljava/lang/Exception;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 361
    :goto_0
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor$4$1;->val$input:Landroid/graphics/Bitmap;

    invoke-virtual {p1}, Landroid/graphics/Bitmap;->recycle()V

    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor$4$1;->this$1:Lbr/com/corridacerta/Rota77Acceptor$4;

    invoke-static {p1}, Lbr/com/corridacerta/Rota77Acceptor$4;->access$0(Lbr/com/corridacerta/Rota77Acceptor$4;)Lbr/com/corridacerta/Rota77Acceptor;

    move-result-object p1

    invoke-static {p1, v0}, Lbr/com/corridacerta/Rota77Acceptor;->access$4(Lbr/com/corridacerta/Rota77Acceptor;Z)V

    .line 362
    return-void

    .line 361
    :goto_1
    iget-object v1, p0, Lbr/com/corridacerta/Rota77Acceptor$4$1;->val$input:Landroid/graphics/Bitmap;

    invoke-virtual {v1}, Landroid/graphics/Bitmap;->recycle()V

    iget-object v1, p0, Lbr/com/corridacerta/Rota77Acceptor$4$1;->this$1:Lbr/com/corridacerta/Rota77Acceptor$4;

    invoke-static {v1}, Lbr/com/corridacerta/Rota77Acceptor$4;->access$0(Lbr/com/corridacerta/Rota77Acceptor$4;)Lbr/com/corridacerta/Rota77Acceptor;

    move-result-object v1

    invoke-static {v1, v0}, Lbr/com/corridacerta/Rota77Acceptor;->access$4(Lbr/com/corridacerta/Rota77Acceptor;Z)V

    throw p1
.end method

.method public bridge synthetic onSuccess(Ljava/lang/Object;)V
    .locals 0

    .line 1
    check-cast p1, Lcom/google/mlkit/vision/text/Text;

    invoke-virtual {p0, p1}, Lbr/com/corridacerta/Rota77Acceptor$4$1;->onSuccess(Lcom/google/mlkit/vision/text/Text;)V

    return-void
.end method

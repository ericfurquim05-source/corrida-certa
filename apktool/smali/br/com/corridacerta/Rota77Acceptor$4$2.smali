.class Lbr/com/corridacerta/Rota77Acceptor$4$2;
.super Ljava/lang/Object;
.source "Rota77Acceptor.java"

# interfaces
.implements Lcom/google/android/gms/tasks/OnFailureListener;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lbr/com/corridacerta/Rota77Acceptor$4;->onSuccess(Landroid/accessibilityservice/AccessibilityService$ScreenshotResult;)V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$1:Lbr/com/corridacerta/Rota77Acceptor$4;

.field private final synthetic val$input:Landroid/graphics/Bitmap;


# direct methods
.method constructor <init>(Lbr/com/corridacerta/Rota77Acceptor$4;Landroid/graphics/Bitmap;)V
    .locals 0

    .line 363
    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor$4$2;->this$1:Lbr/com/corridacerta/Rota77Acceptor$4;

    iput-object p2, p0, Lbr/com/corridacerta/Rota77Acceptor$4$2;->val$input:Landroid/graphics/Bitmap;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public onFailure(Ljava/lang/Exception;)V
    .locals 2

    .line 364
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor$4$2;->val$input:Landroid/graphics/Bitmap;

    invoke-virtual {v0}, Landroid/graphics/Bitmap;->recycle()V

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor$4$2;->this$1:Lbr/com/corridacerta/Rota77Acceptor$4;

    invoke-static {v0}, Lbr/com/corridacerta/Rota77Acceptor$4;->access$0(Lbr/com/corridacerta/Rota77Acceptor$4;)Lbr/com/corridacerta/Rota77Acceptor;

    move-result-object v0

    const/4 v1, 0x0

    invoke-static {v0, v1}, Lbr/com/corridacerta/Rota77Acceptor;->access$4(Lbr/com/corridacerta/Rota77Acceptor;Z)V

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor$4$2;->this$1:Lbr/com/corridacerta/Rota77Acceptor$4;

    invoke-static {v0}, Lbr/com/corridacerta/Rota77Acceptor$4;->access$0(Lbr/com/corridacerta/Rota77Acceptor$4;)Lbr/com/corridacerta/Rota77Acceptor;

    move-result-object v0

    invoke-static {v0, p1}, Lbr/com/corridacerta/Rota77Acceptor;->access$13(Lbr/com/corridacerta/Rota77Acceptor;Ljava/lang/Exception;)V

    return-void
.end method

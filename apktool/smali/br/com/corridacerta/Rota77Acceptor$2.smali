.class Lbr/com/corridacerta/Rota77Acceptor$2;
.super Landroid/accessibilityservice/AccessibilityService$GestureResultCallback;
.source "Rota77Acceptor.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lbr/com/corridacerta/Rota77Acceptor;->tap(Landroid/graphics/Rect;I)Z
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Lbr/com/corridacerta/Rota77Acceptor;

.field private final synthetic val$gestureOffer:Ljava/lang/String;


# direct methods
.method constructor <init>(Lbr/com/corridacerta/Rota77Acceptor;Ljava/lang/String;)V
    .locals 0

    .line 296
    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor$2;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    iput-object p2, p0, Lbr/com/corridacerta/Rota77Acceptor$2;->val$gestureOffer:Ljava/lang/String;

    invoke-direct {p0}, Landroid/accessibilityservice/AccessibilityService$GestureResultCallback;-><init>()V

    return-void
.end method


# virtual methods
.method public onCancelled(Landroid/accessibilityservice/GestureDescription;)V
    .locals 4

    .line 298
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor$2;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    invoke-static {p1}, Lbr/com/corridacerta/Rota77Acceptor;->access$3(Lbr/com/corridacerta/Rota77Acceptor;)Lbr/com/corridacerta/Rota77Ledger;

    move-result-object p1

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor$2;->val$gestureOffer:Ljava/lang/String;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v1

    const-string v3, "gesture_cancelled"

    invoke-virtual {p1, v0, v1, v2, v3}, Lbr/com/corridacerta/Rota77Ledger;->actionResult(Ljava/lang/String;JLjava/lang/String;)V

    return-void
.end method

.method public onCompleted(Landroid/accessibilityservice/GestureDescription;)V
    .locals 4

    .line 297
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor$2;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    invoke-static {p1}, Lbr/com/corridacerta/Rota77Acceptor;->access$3(Lbr/com/corridacerta/Rota77Acceptor;)Lbr/com/corridacerta/Rota77Ledger;

    move-result-object p1

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor$2;->val$gestureOffer:Ljava/lang/String;

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v1

    const-string v3, "gesture_completed"

    invoke-virtual {p1, v0, v1, v2, v3}, Lbr/com/corridacerta/Rota77Ledger;->actionResult(Ljava/lang/String;JLjava/lang/String;)V

    return-void
.end method

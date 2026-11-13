.class Lbr/com/corridacerta/Rota77Acceptor$1;
.super Ljava/lang/Object;
.source "Rota77Acceptor.java"

# interfaces
.implements Ljava/lang/Runnable;


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lbr/com/corridacerta/Rota77Acceptor;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Lbr/com/corridacerta/Rota77Acceptor;


# direct methods
.method constructor <init>(Lbr/com/corridacerta/Rota77Acceptor;)V
    .locals 0

    .line 54
    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor$1;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public run()V
    .locals 2

    .line 54
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor$1;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    const/4 v1, 0x0

    invoke-static {v0, v1}, Lbr/com/corridacerta/Rota77Acceptor;->access$0(Lbr/com/corridacerta/Rota77Acceptor;Z)V

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor$1;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    invoke-static {v0}, Lbr/com/corridacerta/Rota77Acceptor;->access$1(Lbr/com/corridacerta/Rota77Acceptor;)Z

    move-result v0

    if-nez v0, :cond_0

    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor$1;->this$0:Lbr/com/corridacerta/Rota77Acceptor;

    invoke-static {v0}, Lbr/com/corridacerta/Rota77Acceptor;->access$2(Lbr/com/corridacerta/Rota77Acceptor;)V

    :cond_0
    return-void
.end method

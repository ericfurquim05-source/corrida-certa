.class Lbr/com/corridacerta/Rota77Acceptor$3;
.super Ljava/lang/Object;
.source "Rota77Acceptor.java"

# interfaces
.implements Ljava/lang/Runnable;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lbr/com/corridacerta/Rota77Acceptor;->testSound(Landroid/content/Context;)V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field private final synthetic val$tone:Landroid/media/ToneGenerator;


# direct methods
.method constructor <init>(Landroid/media/ToneGenerator;)V
    .locals 0

    .line 309
    iput-object p1, p0, Lbr/com/corridacerta/Rota77Acceptor$3;->val$tone:Landroid/media/ToneGenerator;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public run()V
    .locals 1

    .line 309
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Acceptor$3;->val$tone:Landroid/media/ToneGenerator;

    invoke-virtual {v0}, Landroid/media/ToneGenerator;->release()V

    return-void
.end method

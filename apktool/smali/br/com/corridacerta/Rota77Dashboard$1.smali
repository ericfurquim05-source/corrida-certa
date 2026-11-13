.class Lbr/com/corridacerta/Rota77Dashboard$1;
.super Ljava/lang/Object;
.source "Rota77Dashboard.java"

# interfaces
.implements Landroid/text/TextWatcher;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lbr/com/corridacerta/Rota77Dashboard;->odometerCard()V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Lbr/com/corridacerta/Rota77Dashboard;

.field private final synthetic val$update:Ljava/lang/Runnable;


# direct methods
.method constructor <init>(Lbr/com/corridacerta/Rota77Dashboard;Ljava/lang/Runnable;)V
    .locals 0

    .line 84
    iput-object p1, p0, Lbr/com/corridacerta/Rota77Dashboard$1;->this$0:Lbr/com/corridacerta/Rota77Dashboard;

    iput-object p2, p0, Lbr/com/corridacerta/Rota77Dashboard$1;->val$update:Ljava/lang/Runnable;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public afterTextChanged(Landroid/text/Editable;)V
    .locals 0

    .line 84
    return-void
.end method

.method public beforeTextChanged(Ljava/lang/CharSequence;III)V
    .locals 0

    .line 84
    return-void
.end method

.method public onTextChanged(Ljava/lang/CharSequence;III)V
    .locals 0

    .line 84
    iget-object p1, p0, Lbr/com/corridacerta/Rota77Dashboard$1;->val$update:Ljava/lang/Runnable;

    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    return-void
.end method

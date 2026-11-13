.class public final synthetic Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda32;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic f$0:Lbr/com/corridacerta/Rota77Dashboard;

.field public final synthetic f$1:I

.field public final synthetic f$2:Lorg/json/JSONArray;

.field public final synthetic f$3:Landroid/widget/LinearLayout;

.field public final synthetic f$4:I


# direct methods
.method public synthetic constructor <init>(Lbr/com/corridacerta/Rota77Dashboard;ILorg/json/JSONArray;Landroid/widget/LinearLayout;I)V
    .locals 0

    .line 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda32;->f$0:Lbr/com/corridacerta/Rota77Dashboard;

    iput p2, p0, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda32;->f$1:I

    iput-object p3, p0, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda32;->f$2:Lorg/json/JSONArray;

    iput-object p4, p0, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda32;->f$3:Landroid/widget/LinearLayout;

    iput p5, p0, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda32;->f$4:I

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 5

    .line 0
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda32;->f$0:Lbr/com/corridacerta/Rota77Dashboard;

    iget v1, p0, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda32;->f$1:I

    iget-object v2, p0, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda32;->f$2:Lorg/json/JSONArray;

    iget-object v3, p0, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda32;->f$3:Landroid/widget/LinearLayout;

    iget v4, p0, Lbr/com/corridacerta/Rota77Dashboard$$ExternalSyntheticLambda32;->f$4:I

    invoke-virtual {v0, v1, v2, v3, v4}, Lbr/com/corridacerta/Rota77Dashboard;->lambda$46$br-com-corridacerta-Rota77Dashboard(ILorg/json/JSONArray;Landroid/widget/LinearLayout;I)V

    return-void
.end method

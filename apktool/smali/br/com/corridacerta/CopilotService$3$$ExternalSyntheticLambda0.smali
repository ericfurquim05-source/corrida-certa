.class public final synthetic Lbr/com/corridacerta/CopilotService$3$$ExternalSyntheticLambda0;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Lcom/google/android/gms/tasks/OnSuccessListener;


# instance fields
.field public final synthetic f$0:Lbr/com/corridacerta/CopilotService$3;

.field public final synthetic f$1:Ljava/lang/String;


# direct methods
.method public synthetic constructor <init>(Lbr/com/corridacerta/CopilotService$3;Ljava/lang/String;)V
    .locals 0

    .line 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lbr/com/corridacerta/CopilotService$3$$ExternalSyntheticLambda0;->f$0:Lbr/com/corridacerta/CopilotService$3;

    iput-object p2, p0, Lbr/com/corridacerta/CopilotService$3$$ExternalSyntheticLambda0;->f$1:Ljava/lang/String;

    return-void
.end method


# virtual methods
.method public final onSuccess(Ljava/lang/Object;)V
    .locals 2

    .line 0
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService$3$$ExternalSyntheticLambda0;->f$0:Lbr/com/corridacerta/CopilotService$3;

    iget-object v1, p0, Lbr/com/corridacerta/CopilotService$3$$ExternalSyntheticLambda0;->f$1:Ljava/lang/String;

    check-cast p1, Lcom/google/mlkit/vision/text/Text;

    invoke-static {v0, v1, p1}, Lbr/com/corridacerta/CopilotService$3;->$r8$lambda$S8oIu8kzT7WqCLV2TJrpOJrlVs0(Lbr/com/corridacerta/CopilotService$3;Ljava/lang/String;Lcom/google/mlkit/vision/text/Text;)V

    return-void
.end method

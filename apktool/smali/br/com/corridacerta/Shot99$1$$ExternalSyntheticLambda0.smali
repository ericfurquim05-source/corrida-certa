.class public final synthetic Lbr/com/corridacerta/Shot99$1$$ExternalSyntheticLambda0;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Lcom/google/android/gms/tasks/OnSuccessListener;


# instance fields
.field public final synthetic f$0:Landroid/graphics/Bitmap;

.field public final synthetic f$1:J

.field public final synthetic f$2:Lbr/com/corridacerta/CopilotService;

.field public final synthetic f$3:I

.field public final synthetic f$4:Ljava/lang/String;


# direct methods
.method public synthetic constructor <init>(Landroid/graphics/Bitmap;JLbr/com/corridacerta/CopilotService;ILjava/lang/String;)V
    .locals 0

    .line 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lbr/com/corridacerta/Shot99$1$$ExternalSyntheticLambda0;->f$0:Landroid/graphics/Bitmap;

    iput-wide p2, p0, Lbr/com/corridacerta/Shot99$1$$ExternalSyntheticLambda0;->f$1:J

    iput-object p4, p0, Lbr/com/corridacerta/Shot99$1$$ExternalSyntheticLambda0;->f$2:Lbr/com/corridacerta/CopilotService;

    iput p5, p0, Lbr/com/corridacerta/Shot99$1$$ExternalSyntheticLambda0;->f$3:I

    iput-object p6, p0, Lbr/com/corridacerta/Shot99$1$$ExternalSyntheticLambda0;->f$4:Ljava/lang/String;

    return-void
.end method


# virtual methods
.method public final onSuccess(Ljava/lang/Object;)V
    .locals 7

    .line 0
    iget-object v0, p0, Lbr/com/corridacerta/Shot99$1$$ExternalSyntheticLambda0;->f$0:Landroid/graphics/Bitmap;

    iget-wide v1, p0, Lbr/com/corridacerta/Shot99$1$$ExternalSyntheticLambda0;->f$1:J

    iget-object v3, p0, Lbr/com/corridacerta/Shot99$1$$ExternalSyntheticLambda0;->f$2:Lbr/com/corridacerta/CopilotService;

    iget v4, p0, Lbr/com/corridacerta/Shot99$1$$ExternalSyntheticLambda0;->f$3:I

    iget-object v5, p0, Lbr/com/corridacerta/Shot99$1$$ExternalSyntheticLambda0;->f$4:Ljava/lang/String;

    move-object v6, p1

    check-cast v6, Lcom/google/mlkit/vision/text/Text;

    invoke-static/range {v0 .. v6}, Lbr/com/corridacerta/Shot99$1;->lambda$0(Landroid/graphics/Bitmap;JLbr/com/corridacerta/CopilotService;ILjava/lang/String;Lcom/google/mlkit/vision/text/Text;)V

    return-void
.end method

.class public final synthetic Lbr/com/corridacerta/TagPanel99$$ExternalSyntheticLambda0;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic f$0:J

.field public final synthetic f$1:Lbr/com/corridacerta/CopilotService;

.field public final synthetic f$2:Lbr/com/corridacerta/core/Offer;

.field public final synthetic f$3:Z


# direct methods
.method public synthetic constructor <init>(JLbr/com/corridacerta/CopilotService;Lbr/com/corridacerta/core/Offer;Z)V
    .locals 0

    .line 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-wide p1, p0, Lbr/com/corridacerta/TagPanel99$$ExternalSyntheticLambda0;->f$0:J

    iput-object p3, p0, Lbr/com/corridacerta/TagPanel99$$ExternalSyntheticLambda0;->f$1:Lbr/com/corridacerta/CopilotService;

    iput-object p4, p0, Lbr/com/corridacerta/TagPanel99$$ExternalSyntheticLambda0;->f$2:Lbr/com/corridacerta/core/Offer;

    iput-boolean p5, p0, Lbr/com/corridacerta/TagPanel99$$ExternalSyntheticLambda0;->f$3:Z

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 5

    .line 0
    iget-wide v0, p0, Lbr/com/corridacerta/TagPanel99$$ExternalSyntheticLambda0;->f$0:J

    iget-object v2, p0, Lbr/com/corridacerta/TagPanel99$$ExternalSyntheticLambda0;->f$1:Lbr/com/corridacerta/CopilotService;

    iget-object v3, p0, Lbr/com/corridacerta/TagPanel99$$ExternalSyntheticLambda0;->f$2:Lbr/com/corridacerta/core/Offer;

    iget-boolean v4, p0, Lbr/com/corridacerta/TagPanel99$$ExternalSyntheticLambda0;->f$3:Z

    invoke-static {v0, v1, v2, v3, v4}, Lbr/com/corridacerta/TagPanel99;->lambda$1(JLbr/com/corridacerta/CopilotService;Lbr/com/corridacerta/core/Offer;Z)V

    return-void
.end method

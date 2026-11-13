.class Lbr/com/corridacerta/CopilotService$2;
.super Ljava/lang/Object;
.source "CopilotService.java"

# interfaces
.implements Ljava/lang/Runnable;


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lbr/com/corridacerta/CopilotService;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field final synthetic this$0:Lbr/com/corridacerta/CopilotService;


# direct methods
.method constructor <init>(Lbr/com/corridacerta/CopilotService;)V
    .locals 0

    .line 107
    iput-object p1, p0, Lbr/com/corridacerta/CopilotService$2;->this$0:Lbr/com/corridacerta/CopilotService;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public run()V
    .locals 4

    .line 110
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService$2;->this$0:Lbr/com/corridacerta/CopilotService;

    invoke-static {v0}, Lbr/com/corridacerta/CopilotService;->-$$Nest$fgetoverlay(Lbr/com/corridacerta/CopilotService;)Lbr/com/corridacerta/Overlay;

    move-result-object v0

    if-eqz v0, :cond_0

    iget-object v0, p0, Lbr/com/corridacerta/CopilotService$2;->this$0:Lbr/com/corridacerta/CopilotService;

    invoke-static {v0}, Lbr/com/corridacerta/CopilotService;->-$$Nest$fgetoverlay(Lbr/com/corridacerta/CopilotService;)Lbr/com/corridacerta/Overlay;

    move-result-object v0

    invoke-virtual {v0}, Lbr/com/corridacerta/Overlay;->isShowing()Z

    move-result v0

    if-eqz v0, :cond_0

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v0

    iget-object v2, p0, Lbr/com/corridacerta/CopilotService$2;->this$0:Lbr/com/corridacerta/CopilotService;

    invoke-static {v2}, Lbr/com/corridacerta/CopilotService;->-$$Nest$fgetlastSeenOfferAt(Lbr/com/corridacerta/CopilotService;)J

    move-result-wide v2

    sub-long/2addr v0, v2

    const-wide/16 v2, 0x5dc

    cmp-long v0, v0, v2

    if-lez v0, :cond_0

    .line 111
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService$2;->this$0:Lbr/com/corridacerta/CopilotService;

    invoke-static {v0}, Lbr/com/corridacerta/CopilotService;->-$$Nest$fgetoverlay(Lbr/com/corridacerta/CopilotService;)Lbr/com/corridacerta/Overlay;

    move-result-object v0

    invoke-virtual {v0}, Lbr/com/corridacerta/Overlay;->hide()V

    :cond_0
    return-void
.end method

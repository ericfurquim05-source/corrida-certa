.class Lbr/com/corridacerta/CopilotService$1;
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

    .line 91
    iput-object p1, p0, Lbr/com/corridacerta/CopilotService$1;->this$0:Lbr/com/corridacerta/CopilotService;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public run()V
    .locals 3

    .line 94
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService$1;->this$0:Lbr/com/corridacerta/CopilotService;

    invoke-static {v0}, Lbr/com/corridacerta/CopilotService;->-$$Nest$fgetoverlay(Lbr/com/corridacerta/CopilotService;)Lbr/com/corridacerta/Overlay;

    move-result-object v0

    if-eqz v0, :cond_0

    iget-object v0, p0, Lbr/com/corridacerta/CopilotService$1;->this$0:Lbr/com/corridacerta/CopilotService;

    invoke-static {v0}, Lbr/com/corridacerta/CopilotService;->-$$Nest$fgetoverlay(Lbr/com/corridacerta/CopilotService;)Lbr/com/corridacerta/Overlay;

    move-result-object v0

    invoke-virtual {v0}, Lbr/com/corridacerta/Overlay;->isBubbleShowing()Z

    move-result v0

    if-eqz v0, :cond_0

    .line 95
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService$1;->this$0:Lbr/com/corridacerta/CopilotService;

    invoke-static {v0}, Lbr/com/corridacerta/CopilotService;->-$$Nest$mrequestScan(Lbr/com/corridacerta/CopilotService;)V

    .line 96
    iget-object v0, p0, Lbr/com/corridacerta/CopilotService$1;->this$0:Lbr/com/corridacerta/CopilotService;

    invoke-static {v0}, Lbr/com/corridacerta/CopilotService;->-$$Nest$fgethandler(Lbr/com/corridacerta/CopilotService;)Landroid/os/Handler;

    move-result-object v0

    const-wide/16 v1, 0x5dc

    invoke-virtual {v0, p0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    :cond_0
    return-void
.end method

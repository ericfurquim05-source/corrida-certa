.class Lbr/com/corridacerta/Overlay$1;
.super Ljava/lang/Object;
.source "Overlay.java"

# interfaces
.implements Landroid/view/View$OnTouchListener;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lbr/com/corridacerta/Overlay;->showBubble()V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field downY:F

.field startY:I

.field final synthetic this$0:Lbr/com/corridacerta/Overlay;


# direct methods
.method constructor <init>(Lbr/com/corridacerta/Overlay;)V
    .locals 0

    .line 135
    iput-object p1, p0, Lbr/com/corridacerta/Overlay$1;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 4

    .line 141
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getActionMasked()I

    move-result p1

    const/4 v0, 0x1

    if-nez p1, :cond_0

    .line 142
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawY()F

    move-result p1

    iput p1, p0, Lbr/com/corridacerta/Overlay$1;->downY:F

    .line 143
    iget-object p1, p0, Lbr/com/corridacerta/Overlay$1;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-static {p1}, Lbr/com/corridacerta/Overlay;->-$$Nest$fgetblp(Lbr/com/corridacerta/Overlay;)Landroid/view/WindowManager$LayoutParams;

    move-result-object p1

    iget p1, p1, Landroid/view/WindowManager$LayoutParams;->y:I

    iput p1, p0, Lbr/com/corridacerta/Overlay$1;->startY:I

    return v0

    .line 146
    :cond_0
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getActionMasked()I

    move-result p1

    const/4 v1, 0x2

    const/4 v2, 0x0

    if-ne p1, v1, :cond_1

    .line 147
    iget-object p1, p0, Lbr/com/corridacerta/Overlay$1;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-static {p1}, Lbr/com/corridacerta/Overlay;->-$$Nest$fgetblp(Lbr/com/corridacerta/Overlay;)Landroid/view/WindowManager$LayoutParams;

    move-result-object p1

    iget v1, p0, Lbr/com/corridacerta/Overlay$1;->startY:I

    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawY()F

    move-result p2

    iget v3, p0, Lbr/com/corridacerta/Overlay$1;->downY:F

    sub-float/2addr p2, v3

    float-to-int p2, p2

    add-int/2addr v1, p2

    invoke-static {v2, v1}, Ljava/lang/Math;->max(II)I

    move-result p2

    iput p2, p1, Landroid/view/WindowManager$LayoutParams;->y:I

    .line 148
    :try_start_0
    iget-object p1, p0, Lbr/com/corridacerta/Overlay$1;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-static {p1}, Lbr/com/corridacerta/Overlay;->-$$Nest$fgetwm(Lbr/com/corridacerta/Overlay;)Landroid/view/WindowManager;

    move-result-object p1

    iget-object p2, p0, Lbr/com/corridacerta/Overlay$1;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-static {p2}, Lbr/com/corridacerta/Overlay;->-$$Nest$fgetbubble(Lbr/com/corridacerta/Overlay;)Landroid/widget/TextView;

    move-result-object p2

    iget-object v1, p0, Lbr/com/corridacerta/Overlay$1;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-static {v1}, Lbr/com/corridacerta/Overlay;->-$$Nest$fgetblp(Lbr/com/corridacerta/Overlay;)Landroid/view/WindowManager$LayoutParams;

    move-result-object v1

    invoke-interface {p1, p2, v1}, Landroid/view/WindowManager;->updateViewLayout(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    return v0

    .line 151
    :cond_1
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getActionMasked()I

    move-result p1

    if-ne p1, v0, :cond_2

    .line 152
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawY()F
    move-result p1
    iget v1, p0, Lbr/com/corridacerta/Overlay$1;->downY:F
    sub-float/2addr p1, v1
    invoke-static {p1}, Ljava/lang/Math;->abs(F)F
    move-result p1
    const/high16 v1, 0x41200000
    cmpg-float v1, p1, v1
    if-gez v1, :bubble_drag_only
    iget-object p1, p0, Lbr/com/corridacerta/Overlay$1;->this$0:Lbr/com/corridacerta/Overlay;
    invoke-static {p1}, Lbr/com/corridacerta/Overlay;->-$$Nest$fgetctx(Lbr/com/corridacerta/Overlay;)Landroid/accessibilityservice/AccessibilityService;
    move-result-object p1
    invoke-static {p1}, Lbr/com/corridacerta/Rota77App;->bubbleToggle(Landroid/content/Context;)V
    :bubble_drag_only
    iget-object p1, p0, Lbr/com/corridacerta/Overlay$1;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-static {p1}, Lbr/com/corridacerta/Overlay;->-$$Nest$fgetctx(Lbr/com/corridacerta/Overlay;)Landroid/accessibilityservice/AccessibilityService;

    move-result-object p1

    invoke-static {p1}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    iget-object p2, p0, Lbr/com/corridacerta/Overlay$1;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-static {p2}, Lbr/com/corridacerta/Overlay;->-$$Nest$fgetblp(Lbr/com/corridacerta/Overlay;)Landroid/view/WindowManager$LayoutParams;

    move-result-object p2

    iget p2, p2, Landroid/view/WindowManager$LayoutParams;->y:I

    const-string v1, "bubbleY"

    invoke-interface {p1, v1, p2}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    return v0

    :cond_2
    return v2
.end method

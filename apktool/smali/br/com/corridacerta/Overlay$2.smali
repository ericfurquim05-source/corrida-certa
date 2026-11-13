.class Lbr/com/corridacerta/Overlay$2;
.super Ljava/lang/Object;
.source "Overlay.java"

# interfaces
.implements Landroid/view/View$OnTouchListener;


# annotations
.annotation system Ldalvik/annotation/EnclosingMethod;
    value = Lbr/com/corridacerta/Overlay;->create()V
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# instance fields
.field downX:F

.field downY:F

.field moved:Z

.field startX:I

.field startY:I

.field final synthetic this$0:Lbr/com/corridacerta/Overlay;


# direct methods
.method constructor <init>(Lbr/com/corridacerta/Overlay;)V
    .locals 0

    .line 226
    iput-object p1, p0, Lbr/com/corridacerta/Overlay$2;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 5

    .line 233
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getActionMasked()I

    move-result p1

    const/4 v0, 0x0

    const/4 v1, 0x1

    if-eqz p1, :cond_6

    if-eq p1, v1, :cond_4

    const/4 v2, 0x2

    if-eq p1, v2, :cond_0

    return v0

    .line 242
    :cond_0
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawX()F

    move-result p1

    iget v2, p0, Lbr/com/corridacerta/Overlay$2;->downX:F

    sub-float/2addr p1, v2

    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawY()F

    move-result p2

    iget v2, p0, Lbr/com/corridacerta/Overlay$2;->downY:F

    sub-float/2addr p2, v2

    .line 243
    invoke-static {p1}, Ljava/lang/Math;->abs(F)F

    move-result v2

    iget-object v3, p0, Lbr/com/corridacerta/Overlay$2;->this$0:Lbr/com/corridacerta/Overlay;

    const/high16 v4, 0x40c00000    # 6.0f

    invoke-static {v3, v4}, Lbr/com/corridacerta/Overlay;->-$$Nest$mdp(Lbr/com/corridacerta/Overlay;F)I

    move-result v3

    int-to-float v3, v3

    cmpl-float v2, v2, v3

    if-gtz v2, :cond_1

    invoke-static {p2}, Ljava/lang/Math;->abs(F)F

    move-result v2

    iget-object v3, p0, Lbr/com/corridacerta/Overlay$2;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-static {v3, v4}, Lbr/com/corridacerta/Overlay;->-$$Nest$mdp(Lbr/com/corridacerta/Overlay;F)I

    move-result v3

    int-to-float v3, v3

    cmpl-float v2, v2, v3

    if-lez v2, :cond_2

    :cond_1
    iput-boolean v1, p0, Lbr/com/corridacerta/Overlay$2;->moved:Z

    .line 244
    :cond_2
    iget-boolean v2, p0, Lbr/com/corridacerta/Overlay$2;->moved:Z

    if-eqz v2, :cond_3

    .line 245
    iget-object v2, p0, Lbr/com/corridacerta/Overlay$2;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-static {v2}, Lbr/com/corridacerta/Overlay;->-$$Nest$fgetlp(Lbr/com/corridacerta/Overlay;)Landroid/view/WindowManager$LayoutParams;

    move-result-object v2

    iget v3, p0, Lbr/com/corridacerta/Overlay$2;->startX:I

    float-to-int p1, p1

    add-int/2addr v3, p1

    invoke-static {v0, v3}, Ljava/lang/Math;->max(II)I

    move-result p1

    iput p1, v2, Landroid/view/WindowManager$LayoutParams;->x:I

    .line 246
    iget-object p1, p0, Lbr/com/corridacerta/Overlay$2;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-static {p1}, Lbr/com/corridacerta/Overlay;->-$$Nest$fgetlp(Lbr/com/corridacerta/Overlay;)Landroid/view/WindowManager$LayoutParams;

    move-result-object p1

    iget v2, p0, Lbr/com/corridacerta/Overlay$2;->startY:I

    float-to-int p2, p2

    add-int/2addr v2, p2

    invoke-static {v0, v2}, Ljava/lang/Math;->max(II)I

    move-result p2

    iput p2, p1, Landroid/view/WindowManager$LayoutParams;->y:I

    .line 248
    :try_start_0
    iget-object p1, p0, Lbr/com/corridacerta/Overlay$2;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-static {p1}, Lbr/com/corridacerta/Overlay;->-$$Nest$fgetwm(Lbr/com/corridacerta/Overlay;)Landroid/view/WindowManager;

    move-result-object p1

    iget-object p2, p0, Lbr/com/corridacerta/Overlay$2;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-static {p2}, Lbr/com/corridacerta/Overlay;->-$$Nest$fgetroot(Lbr/com/corridacerta/Overlay;)Landroid/widget/LinearLayout;

    move-result-object p2

    iget-object v0, p0, Lbr/com/corridacerta/Overlay$2;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-static {v0}, Lbr/com/corridacerta/Overlay;->-$$Nest$fgetlp(Lbr/com/corridacerta/Overlay;)Landroid/view/WindowManager$LayoutParams;

    move-result-object v0

    invoke-interface {p1, p2, v0}, Landroid/view/WindowManager;->updateViewLayout(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    :cond_3
    return v1

    .line 254
    :cond_4
    iget-boolean p1, p0, Lbr/com/corridacerta/Overlay$2;->moved:Z

    if-eqz p1, :cond_5

    .line 255
    iget-object p1, p0, Lbr/com/corridacerta/Overlay$2;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-static {p1}, Lbr/com/corridacerta/Overlay;->-$$Nest$fgetctx(Lbr/com/corridacerta/Overlay;)Landroid/accessibilityservice/AccessibilityService;

    move-result-object p1

    invoke-static {p1}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    iget-object p2, p0, Lbr/com/corridacerta/Overlay$2;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-static {p2}, Lbr/com/corridacerta/Overlay;->-$$Nest$fgetlp(Lbr/com/corridacerta/Overlay;)Landroid/view/WindowManager$LayoutParams;

    move-result-object p2

    iget p2, p2, Landroid/view/WindowManager$LayoutParams;->x:I

    const-string v0, "overlayX2"

    invoke-interface {p1, v0, p2}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    iget-object p2, p0, Lbr/com/corridacerta/Overlay$2;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-static {p2}, Lbr/com/corridacerta/Overlay;->-$$Nest$fgetlp(Lbr/com/corridacerta/Overlay;)Landroid/view/WindowManager$LayoutParams;

    move-result-object p2

    iget p2, p2, Landroid/view/WindowManager$LayoutParams;->y:I

    const-string v0, "overlayY2"

    invoke-interface {p1, v0, p2}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p1

    invoke-interface {p1}, Landroid/content/SharedPreferences$Editor;->apply()V

    goto :goto_0

    .line 257
    :cond_5
    iget-object p1, p0, Lbr/com/corridacerta/Overlay$2;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-virtual {p1}, Lbr/com/corridacerta/Overlay;->hide()V

    :goto_0
    return v1

    .line 235
    :cond_6
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawX()F

    move-result p1

    iput p1, p0, Lbr/com/corridacerta/Overlay$2;->downX:F

    .line 236
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getRawY()F

    move-result p1

    iput p1, p0, Lbr/com/corridacerta/Overlay$2;->downY:F

    .line 237
    iget-object p1, p0, Lbr/com/corridacerta/Overlay$2;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-static {p1}, Lbr/com/corridacerta/Overlay;->-$$Nest$fgetlp(Lbr/com/corridacerta/Overlay;)Landroid/view/WindowManager$LayoutParams;

    move-result-object p1

    iget p1, p1, Landroid/view/WindowManager$LayoutParams;->x:I

    iput p1, p0, Lbr/com/corridacerta/Overlay$2;->startX:I

    .line 238
    iget-object p1, p0, Lbr/com/corridacerta/Overlay$2;->this$0:Lbr/com/corridacerta/Overlay;

    invoke-static {p1}, Lbr/com/corridacerta/Overlay;->-$$Nest$fgetlp(Lbr/com/corridacerta/Overlay;)Landroid/view/WindowManager$LayoutParams;

    move-result-object p1

    iget p1, p1, Landroid/view/WindowManager$LayoutParams;->y:I

    iput p1, p0, Lbr/com/corridacerta/Overlay$2;->startY:I

    .line 239
    iput-boolean v0, p0, Lbr/com/corridacerta/Overlay$2;->moved:Z

    return v1
.end method

.class public final Lbr/com/corridacerta/Shot99;
.super Ljava/lang/Object;
.source "Shot99.java"


# static fields
.field private static volatile busy:Z

.field private static last:J

.field private static recognizer:Lcom/google/mlkit/vision/text/TextRecognizer;

.field private static final worker:Ljava/util/concurrent/ExecutorService;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 5
    invoke-static {}, Ljava/util/concurrent/Executors;->newSingleThreadExecutor()Ljava/util/concurrent/ExecutorService;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/Shot99;->worker:Ljava/util/concurrent/ExecutorService;

    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 4
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method static synthetic access$0(Z)V
    .locals 0

    .line 5
    sput-boolean p0, Lbr/com/corridacerta/Shot99;->busy:Z

    return-void
.end method

.method static synthetic access$1(Lbr/com/corridacerta/CopilotService;I)Z
    .locals 0

    .line 6
    invoke-static {p0, p1}, Lbr/com/corridacerta/Shot99;->same(Lbr/com/corridacerta/CopilotService;I)Z

    move-result p0

    return p0
.end method

.method static synthetic access$2()Lcom/google/mlkit/vision/text/TextRecognizer;
    .locals 1

    .line 5
    sget-object v0, Lbr/com/corridacerta/Shot99;->recognizer:Lcom/google/mlkit/vision/text/TextRecognizer;

    return-object v0
.end method

.method static synthetic access$3(Lcom/google/mlkit/vision/text/TextRecognizer;)V
    .locals 0

    .line 5
    sput-object p0, Lbr/com/corridacerta/Shot99;->recognizer:Lcom/google/mlkit/vision/text/TextRecognizer;

    return-void
.end method

.method static synthetic access$4()Ljava/util/concurrent/ExecutorService;
    .locals 1

    .line 5
    sget-object v0, Lbr/com/corridacerta/Shot99;->worker:Ljava/util/concurrent/ExecutorService;

    return-object v0
.end method

.method public static declared-synchronized request(Lbr/com/corridacerta/CopilotService;ILjava/lang/String;Ljava/util/List;J)V
    .locals 10
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Lbr/com/corridacerta/CopilotService;",
            "I",
            "Ljava/lang/String;",
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;J)V"
        }
    .end annotation

    const-class v7, Lbr/com/corridacerta/Shot99;

    monitor-enter v7

    .line 7
    :try_start_0
    const-string v0, " "

    invoke-static {v0, p3}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Lbr/com/corridacerta/Receipt99;->normalized(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v3, 0x1e

    if-lt v2, v3, :cond_3

    sget-boolean v2, Lbr/com/corridacerta/Shot99;->busy:Z

    if-nez v2, :cond_3

    sget-wide v2, Lbr/com/corridacerta/Shot99;->last:J

    sub-long v2, p4, v2

    const-wide/16 v4, 0x9c4

    cmp-long v2, v2, v4

    if-gez v2, :cond_0

    goto :goto_2

    .line 8
    :cond_0
    invoke-interface {p3}, Ljava/util/List;->size()I

    move-result v1

    const/4 v2, 0x6

    const/4 v3, 0x1

    const/4 v8, 0x0

    if-lt v1, v2, :cond_1

    const-string v1, "seus ganhos"

    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_1

    const-string v1, "como foi sua corrida"

    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_1

    const-string v1, "avaliar como anonimo"

    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_1

    const-string v1, "aceitar por"

    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_1

    const-string v1, "aceitar corrida"

    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    if-nez v0, :cond_1

    move v0, v8

    goto :goto_0

    :cond_1
    move v0, v3

    :goto_0
    if-nez v0, :cond_2

    monitor-exit v7

    return-void

    :cond_2
    :try_start_1
    sput-wide p4, Lbr/com/corridacerta/Shot99;->last:J

    sput-boolean v3, Lbr/com/corridacerta/Shot99;->busy:Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 9
    :try_start_2
    sget-object v0, Lbr/com/corridacerta/Shot99;->worker:Ljava/util/concurrent/ExecutorService;

    new-instance v9, Lbr/com/corridacerta/Shot99$1;

    move-object v1, v9

    move-object v2, p0

    move v3, p1

    move-wide v4, p4

    move-object v6, p2

    invoke-direct/range {v1 .. v6}, Lbr/com/corridacerta/Shot99$1;-><init>(Lbr/com/corridacerta/CopilotService;IJLjava/lang/String;)V

    invoke-virtual {p0, v8, v0, v9}, Lbr/com/corridacerta/CopilotService;->takeScreenshot(ILjava/util/concurrent/Executor;Landroid/accessibilityservice/AccessibilityService$TakeScreenshotCallback;)V
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    goto :goto_1

    .line 14
    :catch_0
    move-exception v0

    :try_start_3
    sput-boolean v8, Lbr/com/corridacerta/Shot99;->busy:Z

    const-string v0, "99: captura indispon\u00edvel"

    invoke-static {v0}, Lbr/com/corridacerta/Receipt99Reader;->failure(Ljava/lang/String;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    :goto_1
    nop

    .line 15
    monitor-exit v7

    return-void

    .line 7
    :cond_3
    :goto_2
    monitor-exit v7

    return-void

    .line 6
    :catchall_0
    move-exception v0

    monitor-exit v7

    throw v0
.end method

.method private static same(Lbr/com/corridacerta/CopilotService;I)Z
    .locals 2

    .line 6
    const/4 v0, 0x0

    const/4 v1, 0x0

    :try_start_0
    invoke-virtual {p0}, Lbr/com/corridacerta/CopilotService;->getRootInActiveWindow()Landroid/view/accessibility/AccessibilityNodeInfo;

    move-result-object v1

    if-eqz v1, :cond_0

    invoke-virtual {v1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getPackageName()Ljava/lang/CharSequence;

    move-result-object p0

    invoke-static {p0}, Lbr/com/corridacerta/Receipt99Reader;->is99(Ljava/lang/CharSequence;)Z

    move-result p0

    if-eqz p0, :cond_0

    invoke-virtual {v1}, Landroid/view/accessibility/AccessibilityNodeInfo;->getWindowId()I

    move-result p0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    if-ne p0, p1, :cond_0

    const/4 v0, 0x1

    :cond_0
    if-eqz v1, :cond_1

    invoke-virtual {v1}, Landroid/view/accessibility/AccessibilityNodeInfo;->recycle()V

    :cond_1
    return v0

    :catchall_0
    move-exception p0

    if-eqz v1, :cond_2

    invoke-virtual {v1}, Landroid/view/accessibility/AccessibilityNodeInfo;->recycle()V

    :cond_2
    throw p0

    :catch_0
    move-exception p0

    if-eqz v1, :cond_3

    invoke-virtual {v1}, Landroid/view/accessibility/AccessibilityNodeInfo;->recycle()V

    :cond_3
    return v0
.end method

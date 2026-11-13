.class public final Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;
.super Lcom/google/android/gms/internal/mlkit_vision_text_bundled_common/zbuf;
.source "com.google.mlkit:text-recognition-bundled-common@@17.0.0"

# interfaces
.implements Lcom/google/android/gms/internal/mlkit_vision_text_bundled_common/zbvn;


# static fields
.field private static final zbb:Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;


# instance fields
.field private zbd:I

.field private zbe:I

.field private zbf:Z


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;

    invoke-direct {v0}, Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;-><init>()V

    sput-object v0, Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;->zbb:Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;

    const-class v1, Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;

    invoke-static {v1, v0}, Lcom/google/android/gms/internal/mlkit_vision_text_bundled_common/zbuf;->zbD(Ljava/lang/Class;Lcom/google/android/gms/internal/mlkit_vision_text_bundled_common/zbuf;)V

    return-void
.end method

.method private constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lcom/google/android/gms/internal/mlkit_vision_text_bundled_common/zbuf;-><init>()V

    const/4 v0, 0x1

    iput v0, p0, Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;->zbe:I

    return-void
.end method

.method public static zba()Lcom/google/android/libraries/vision/visionkit/pipeline/zbfb;
    .locals 1

    .line 1
    sget-object v0, Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;->zbb:Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;

    invoke-virtual {v0}, Lcom/google/android/gms/internal/mlkit_vision_text_bundled_common/zbuf;->zbq()Lcom/google/android/gms/internal/mlkit_vision_text_bundled_common/zbtz;

    move-result-object v0

    check-cast v0, Lcom/google/android/libraries/vision/visionkit/pipeline/zbfb;

    return-object v0
.end method

.method static synthetic zbc()Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;
    .locals 1

    sget-object v0, Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;->zbb:Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;

    return-object v0
.end method

.method static synthetic zbd(Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;I)V
    .locals 1

    const/4 p1, 0x1

    iput p1, p0, Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;->zbe:I

    iget v0, p0, Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;->zbd:I

    or-int/2addr p1, v0

    iput p1, p0, Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;->zbd:I

    return-void
.end method


# virtual methods
.method protected final zbb(ILjava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    add-int/lit8 p1, p1, -0x1

    if-eqz p1, :cond_4

    const/4 p2, 0x2

    if-eq p1, p2, :cond_3

    const/4 p2, 0x3

    if-eq p1, p2, :cond_2

    const/4 p2, 0x4

    const/4 p3, 0x0

    if-eq p1, p2, :cond_1

    const/4 p2, 0x5

    if-eq p1, p2, :cond_0

    return-object p3

    .line 1
    :cond_0
    sget-object p1, Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;->zbb:Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;

    return-object p1

    :cond_1
    new-instance p1, Lcom/google/android/libraries/vision/visionkit/pipeline/zbfb;

    .line 3
    invoke-direct {p1, p3}, Lcom/google/android/libraries/vision/visionkit/pipeline/zbfb;-><init>(Lcom/google/android/libraries/vision/visionkit/pipeline/zbfa;)V

    return-object p1

    :cond_2
    new-instance p1, Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;

    invoke-direct {p1}, Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;-><init>()V

    return-object p1

    .line 2
    :cond_3
    sget-object p1, Lcom/google/android/libraries/vision/visionkit/pipeline/zbk;->zba:Lcom/google/android/gms/internal/mlkit_vision_text_bundled_common/zbuj;

    const-string p2, "zbf"

    const-string p3, "zbd"

    const-string v0, "zbe"

    filled-new-array {p3, v0, p1, p2}, [Ljava/lang/Object;

    move-result-object p1

    sget-object p2, Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;->zbb:Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;

    const-string p3, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0000\u0001\u180c\u0000\u0002\u1007\u0001"

    invoke-static {p2, p3, p1}, Lcom/google/android/libraries/vision/visionkit/pipeline/zbfc;->zbA(Lcom/google/android/gms/internal/mlkit_vision_text_bundled_common/zbvm;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p1

    return-object p1

    :cond_4
    const/4 p1, 0x1

    .line 1
    invoke-static {p1}, Ljava/lang/Byte;->valueOf(B)Ljava/lang/Byte;

    move-result-object p1

    return-object p1
.end method

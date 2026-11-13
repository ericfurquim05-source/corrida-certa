.class public final Lbr/com/corridacerta/Rota77Policy$CaptureGate;
.super Ljava/lang/Object;
.source "Rota77Policy.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lbr/com/corridacerta/Rota77Policy;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x19
    name = "CaptureGate"
.end annotation


# instance fields
.field private next:J

.field private shortFailures:I


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 82
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public failed(IJ)V
    .locals 4

    .line 86
    const/4 v0, 0x3

    if-ne p1, v0, :cond_0

    iget v1, p0, Lbr/com/corridacerta/Rota77Policy$CaptureGate;->shortFailures:I

    add-int/lit8 v1, v1, 0x1

    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I

    move-result v1

    iput v1, p0, Lbr/com/corridacerta/Rota77Policy$CaptureGate;->shortFailures:I

    :cond_0
    if-ne p1, v0, :cond_1

    const-wide/16 v0, 0x1

    iget p1, p0, Lbr/com/corridacerta/Rota77Policy$CaptureGate;->shortFailures:I

    shl-long/2addr v0, p1

    const-wide/16 v2, 0x258

    mul-long/2addr v0, v2

    goto :goto_0

    :cond_1
    const-wide/16 v0, 0x7d0

    :goto_0
    add-long/2addr p2, v0

    iput-wide p2, p0, Lbr/com/corridacerta/Rota77Policy$CaptureGate;->next:J

    return-void
.end method

.method public reserve(J)Z
    .locals 2

    .line 85
    iget-wide v0, p0, Lbr/com/corridacerta/Rota77Policy$CaptureGate;->next:J

    cmp-long v0, p1, v0

    if-gez v0, :cond_0

    const/4 p1, 0x0

    return p1

    :cond_0
    const-wide/16 v0, 0x258

    add-long/2addr p1, v0

    iput-wide p1, p0, Lbr/com/corridacerta/Rota77Policy$CaptureGate;->next:J

    const/4 p1, 0x1

    return p1
.end method

.method public succeeded()V
    .locals 1

    .line 87
    const/4 v0, 0x0

    iput v0, p0, Lbr/com/corridacerta/Rota77Policy$CaptureGate;->shortFailures:I

    return-void
.end method
